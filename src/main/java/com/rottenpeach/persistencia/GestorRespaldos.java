/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 *Crea respaldos binarios de los archivos de datos de Rotten Peach.
 * @author Alex Pyve
 */
public class GestorRespaldos {
       /** Firma que identifica un respaldo de Rotten Peach. */
    private static final int FIRMA_RESPALDO = 0x52504231;

    /** Versión del formato de respaldo. */
    private static final int VERSION_RESPALDO = 1;

    /** Tamaño del buffer utilizado para copiar bytes. */
    private static final int TAMANO_BUFFER = 8192;

    /**
     * Escribe los archivos de películas y reseñas en un nuevo archivo .bak.
     *
     * <p>Formato: firma (int), versión (int), tamaño de películas (long),
     * tamaño de reseñas (long), bytes de películas y bytes de reseñas.</p>
     *
     * @param destino archivo .bak que se va a crear; no debe existir
     * @param archivoPeliculas origen peliculas.dat
     * @param archivoResenas origen resenas.dat
     * @throws IOException si falta un archivo, el formato de los archivos de
     *         origen no es válido o falla una operación de lectura/escritura
     * @throws IllegalArgumentException si alguno de los argumentos es null
     */
    public synchronized void crearRespaldo(
            File destino,
            File archivoPeliculas,
            File archivoResenas
    ) throws IOException {
        validarArgumentos(destino, archivoPeliculas, archivoResenas);

        validarOrigen(
                archivoPeliculas,
                GestorPeliculasRAF.TAMANO_REGISTRO_BYTES,
                "peliculas.dat"
        );
        validarOrigen(
                archivoResenas,
                GestorResenasRAF.TAMANO_REGISTRO_BYTES,
                "resenas.dat"
        );
        validarDestinosDiferentes(
                destino,
                archivoPeliculas,
                archivoResenas
        );

        if (destino.exists()) {
            throw new IOException(
                    "El archivo de respaldo ya existe. Elige otro nombre."
            );
        }

        File directorio = destino.getAbsoluteFile().getParentFile();
        if (directorio != null && !directorio.exists()
                && !directorio.mkdirs()) {
            throw new IOException(
                    "No se pudo crear la carpeta del respaldo."
            );
        }

        long longitudPeliculas = archivoPeliculas.length();
        long longitudResenas = archivoResenas.length();

        try (DataOutputStream salida =
                new DataOutputStream(
                        new BufferedOutputStream(
                                new FileOutputStream(destino)
                        )
                )) {
            salida.writeInt(FIRMA_RESPALDO);
            salida.writeInt(VERSION_RESPALDO);
            salida.writeLong(longitudPeliculas);
            salida.writeLong(longitudResenas);

            copiarArchivo(
                    archivoPeliculas,
                    salida,
                    longitudPeliculas
            );
            copiarArchivo(
                    archivoResenas,
                    salida,
                    longitudResenas
            );
        } catch (IOException excepcion) {
            destino.delete();
            throw excepcion;
        }
    }

    /**
     * Comprueba que los argumentos del respaldo no sean null.
     *
     * @param destino archivo de salida
     * @param archivoPeliculas archivo binario de películas
     * @param archivoResenas archivo binario de reseñas
     * @throws IllegalArgumentException si algún argumento es null
     */
    private void validarArgumentos(
            File destino,
            File archivoPeliculas,
            File archivoResenas
    ) {
        if (destino == null
                || archivoPeliculas == null
                || archivoResenas == null) {
            throw new IllegalArgumentException(
                    "Las rutas del respaldo y los archivos de origen "
                    + "son obligatorias."
            );
        }
    }

    /**
     * Comprueba que un origen exista y tenga registros completos.
     *
     * @param archivo archivo de origen
     * @param tamanoRegistro tamaño fijo del registro
     * @param nombre nombre usado en el mensaje de error
     * @throws IOException si el archivo falta o tiene registros incompletos
     */
    private void validarOrigen(
            File archivo,
            int tamanoRegistro,
            String nombre
    ) throws IOException {
        if (!archivo.isFile()) {
            throw new IOException(
                    "No se encontró el archivo " + nombre + "."
            );
        }

        if (archivo.length() % tamanoRegistro != 0) {
            throw new IOException(
                    nombre + " contiene un registro incompleto."
            );
        }
    }

    /**
     * Impide que el destino del respaldo sea también un archivo de origen.
     *
     * @param destino archivo de respaldo
     * @param archivoPeliculas origen de películas
     * @param archivoResenas origen de reseñas
     * @throws IOException si el destino coincide con un archivo de origen
     */
    private void validarDestinosDiferentes(
            File destino,
            File archivoPeliculas,
            File archivoResenas
    ) throws IOException {
        File destinoCanonico = destino.getCanonicalFile();

        if (destinoCanonico.equals(archivoPeliculas.getCanonicalFile())
                || destinoCanonico.equals(
                        archivoResenas.getCanonicalFile())) {
            throw new IOException(
                    "El respaldo debe guardarse en una ruta diferente "
                    + "a los archivos .dat."
            );
        }
    }

    /**
     * Copia exactamente una cantidad de bytes desde un archivo al respaldo.
     *
     * @param archivo archivo de origen
     * @param salida flujo de salida del respaldo
     * @param cantidadBytes cantidad de bytes por copiar
     * @throws IOException si el archivo termina antes de copiar todos los bytes
     */
    private void copiarArchivo(
            File archivo,
            OutputStream salida,
            long cantidadBytes
    ) throws IOException {
        try (InputStream entrada =
                new BufferedInputStream(
                        new FileInputStream(archivo)
                )) {
            byte[] buffer = new byte[TAMANO_BUFFER];
            long restantes = cantidadBytes;

            while (restantes > 0) {
                int cantidadSolicitada =
                        (int) Math.min(buffer.length, restantes);
                int cantidadLeida =
                        entrada.read(buffer, 0, cantidadSolicitada);

                if (cantidadLeida == -1) {
                    throw new EOFException(
                            "El archivo cambió durante la creación "
                            + "del respaldo."
                    );
                }

                salida.write(buffer, 0, cantidadLeida);
                restantes -= cantidadLeida;
            }
        }
    } 
    /**
 * Restaura peliculas.dat y resenas.dat desde un respaldo creado por
 * {@link #crearRespaldo(File, File, File)}.
 *
 * <p>Valida la firma, versión, tamaños de registros y longitud del respaldo
 * antes de reemplazar los destinos. Prepara archivos temporales junto a cada
 * destino para que el reemplazo se realice en el mismo volumen.</p>
 *
 * @param archivoBak archivo de respaldo que se va a leer
 * @param archivoPeliculas destino de peliculas.dat
 * @param archivoResenas destino de resenas.dat
 * @throws IOException si el respaldo es inválido o falla la restauración
 * @throws IllegalArgumentException si algún argumento es null
 */
public synchronized void restaurarRespaldo(
        File archivoBak,
        File archivoPeliculas,
        File archivoResenas
) throws IOException {
    if (archivoBak == null
            || archivoPeliculas == null
            || archivoResenas == null) {
        throw new IllegalArgumentException(
                "El respaldo y los archivos de destino son obligatorios."
        );
    }
    if (!archivoBak.isFile()) {
        throw new IOException("No se encontró el archivo de respaldo.");
    }

    validarDestinosRestauracion(
            archivoBak,
            archivoPeliculas,
            archivoResenas
    );
    prepararDirectorioDestino(archivoPeliculas);
    prepararDirectorioDestino(archivoResenas);

    File temporalPeliculas = null;
    File temporalResenas = null;
    File copiaAnteriorPeliculas = null;
    File copiaAnteriorResenas = null;

    boolean existiaPeliculas = archivoPeliculas.exists();
    boolean existiaResenas = archivoResenas.exists();

    try {
        temporalPeliculas = crearTemporalJuntoA(archivoPeliculas);
        temporalResenas = crearTemporalJuntoA(archivoResenas);

        try (DataInputStream entrada =
                new DataInputStream(
                        new BufferedInputStream(
                                new FileInputStream(archivoBak)
                        )
                )) {
            int firma = entrada.readInt();
            int version = entrada.readInt();
            long longitudPeliculas = entrada.readLong();
            long longitudResenas = entrada.readLong();

            if (firma != FIRMA_RESPALDO) {
                throw new IOException(
                        "El archivo no es un respaldo de Rotten Peach."
                );
            }
            if (version != VERSION_RESPALDO) {
                throw new IOException(
                        "La versión del respaldo no es compatible."
                );
            }
            if (longitudPeliculas < 0
                    || longitudPeliculas
                    % GestorPeliculasRAF.TAMANO_REGISTRO_BYTES != 0) {
                throw new IOException(
                        "El tamaño de peliculas.dat dentro del respaldo "
                        + "no es válido."
                );
            }
            if (longitudResenas < 0
                    || longitudResenas
                    % GestorResenasRAF.TAMANO_REGISTRO_BYTES != 0) {
                throw new IOException(
                        "El tamaño de resenas.dat dentro del respaldo "
                        + "no es válido."
                );
            }

            copiarContenidoRespaldo(
                    entrada,
                    temporalPeliculas,
                    longitudPeliculas
            );
            copiarContenidoRespaldo(
                    entrada,
                    temporalResenas,
                    longitudResenas
            );

            if (entrada.read() != -1) {
                throw new IOException(
                        "El respaldo contiene bytes adicionales."
                );
            }
        }

        copiaAnteriorPeliculas =
                guardarCopiaAnterior(archivoPeliculas);
        copiaAnteriorResenas =
                guardarCopiaAnterior(archivoResenas);

        try {
            Files.move(
                    temporalPeliculas.toPath(),
                    archivoPeliculas.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
            Files.move(
                    temporalResenas.toPath(),
                    archivoResenas.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException errorInstalacion) {
            try {
                restaurarCopiaAnterior(
                        archivoPeliculas,
                        copiaAnteriorPeliculas,
                        existiaPeliculas
                );
            } catch (IOException errorRollback) {
                errorInstalacion.addSuppressed(errorRollback);
            }

            try {
                restaurarCopiaAnterior(
                        archivoResenas,
                        copiaAnteriorResenas,
                        existiaResenas
                );
            } catch (IOException errorRollback) {
                errorInstalacion.addSuppressed(errorRollback);
            }

            throw errorInstalacion;
        }
    } finally {
        eliminarTemporal(temporalPeliculas);
        eliminarTemporal(temporalResenas);
        eliminarTemporal(copiaAnteriorPeliculas);
        eliminarTemporal(copiaAnteriorResenas);
    }
}

/**
 * Comprueba que el respaldo y los dos destinos sean archivos distintos.
 *
 * @param archivoBak archivo de respaldo
 * @param archivoPeliculas destino del catálogo
 * @param archivoResenas destino de reseñas
 * @throws IOException si las rutas se superponen o un destino es una carpeta
 */
private void validarDestinosRestauracion(
        File archivoBak,
        File archivoPeliculas,
        File archivoResenas
) throws IOException {
    File bakCanonico = archivoBak.getCanonicalFile();
    File peliculasCanonico = archivoPeliculas.getCanonicalFile();
    File resenasCanonico = archivoResenas.getCanonicalFile();

    if (peliculasCanonico.equals(resenasCanonico)) {
        throw new IOException(
                "Los destinos de películas y reseñas deben ser distintos."
        );
    }
    if (bakCanonico.equals(peliculasCanonico)
            || bakCanonico.equals(resenasCanonico)) {
        throw new IOException(
                "El respaldo debe estar en una ruta distinta "
                + "a los archivos de destino."
        );
    }
    if (archivoPeliculas.isDirectory() || archivoResenas.isDirectory()) {
        throw new IOException(
                "Los destinos deben ser archivos, no carpetas."
        );
    }
}

/**
 * Crea la carpeta padre de un archivo de destino si aún no existe.
 *
 * @param destino archivo que recibirá los datos restaurados
 * @throws IOException si no se puede crear la carpeta
 */
private void prepararDirectorioDestino(File destino) throws IOException {
    File directorio = destino.getAbsoluteFile().getParentFile();

    if (directorio != null
            && !directorio.exists()
            && !directorio.mkdirs()) {
        throw new IOException(
                "No se pudo preparar la carpeta de destino."
        );
    }
}

/**
 * Crea un archivo temporal en la misma carpeta que el destino.
 *
 * @param destino archivo junto al que se creará el temporal
 * @return archivo temporal creado
 * @throws IOException si no se puede crear el archivo temporal
 */
private File crearTemporalJuntoA(File destino) throws IOException {
    File directorio = destino.getAbsoluteFile().getParentFile();

    if (directorio == null) {
        directorio = new File(".").getAbsoluteFile();
    }

    return Files.createTempFile(
            directorio.toPath(),
            "rottenpeach-restore-",
            ".tmp"
    ).toFile();
}

/**
 * Copia una cantidad exacta de bytes del respaldo a un archivo temporal.
 *
 * @param entrada flujo de lectura del respaldo
 * @param destino archivo temporal que recibirá los bytes
 * @param cantidadBytes número exacto de bytes por copiar
 * @throws IOException si el respaldo termina antes de completar la copia
 */
private void copiarContenidoRespaldo(
        DataInputStream entrada,
        File destino,
        long cantidadBytes
) throws IOException {
    try (OutputStream salida =
            new BufferedOutputStream(
                    new FileOutputStream(destino)
            )) {
        byte[] buffer = new byte[TAMANO_BUFFER];
        long restantes = cantidadBytes;

        while (restantes > 0) {
            int cantidadSolicitada =
                    (int) Math.min(buffer.length, restantes);
            int cantidadLeida =
                    entrada.read(buffer, 0, cantidadSolicitada);

            if (cantidadLeida == -1) {
                throw new EOFException(
                        "El respaldo terminó antes de completar "
                        + "los archivos .dat."
                );
            }

            salida.write(buffer, 0, cantidadLeida);
            restantes -= cantidadLeida;
        }
    }
}

/**
 * Guarda el destino actual en un temporal antes de reemplazarlo.
 *
 * @param destino archivo actual que se va a proteger
 * @return copia temporal; queda vacía si el destino no existía
 * @throws IOException si falla la copia
 */
private File guardarCopiaAnterior(File destino) throws IOException {
    File temporal = crearTemporalJuntoA(destino);

    if (destino.exists()) {
        Files.copy(
                destino.toPath(),
                temporal.toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );
    }

    return temporal;
}

/**
 * Recupera la copia previa de un archivo si falla la instalación del respaldo.
 *
 * @param destino archivo que se debe recuperar
 * @param copiaAnterior copia temporal del estado anterior
 * @param existiaAntes indica si el destino existía antes de restaurar
 * @throws IOException si falla la recuperación
 */
private void restaurarCopiaAnterior(
        File destino,
        File copiaAnterior,
        boolean existiaAntes
) throws IOException {
    if (existiaAntes) {
        Files.move(
                copiaAnterior.toPath(),
                destino.toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );
    } else {
        Files.deleteIfExists(destino.toPath());
    }
}

/**
 * Elimina un archivo temporal si fue creado.
 *
 * @param temporal archivo temporal, posiblemente null
 * @throws IOException si no se puede eliminar
 */
private void eliminarTemporal(File temporal) throws IOException {
    if (temporal != null) {
        Files.deleteIfExists(temporal.toPath());
    }
}
}
