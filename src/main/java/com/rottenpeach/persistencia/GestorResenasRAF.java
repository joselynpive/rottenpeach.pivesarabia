/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.persistencia;
import com.rottenpeach.modelo.CadenaFija;
import com.rottenpeach.modelo.Resena;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
/**
 *Administra reseñas en un archivo binario de acceso aleatorio.
 * @author Alex Pyve
 */
public class GestorResenasRAF {
    /** Tamaño fijo de cada registro de reseña, en bytes. */
    public static final int TAMANO_REGISTRO_BYTES =
            4
            + 4
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_AUTOR)
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_CORREO)
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_FECHA)
            + 4
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_COMENTARIO)
            + 1
            + 1;

    /** Archivo binario que contiene las reseñas. */
    private final File archivo;

    /**
     * Crea el gestor para el archivo indicado.
     *
     * @param archivo ubicación de resenas.dat
     * @throws IOException si no se pueden crear los directorios necesarios
     * @throws IllegalArgumentException si el archivo es {@code null}
     */
    public GestorResenasRAF(File archivo) throws IOException {
    if (archivo == null) {
        throw new IllegalArgumentException(
                "El archivo de reseñas no puede ser null."
        );
    }

    this.archivo = archivo;

    File directorio = archivo.getAbsoluteFile().getParentFile();

    if (directorio != null
            && !directorio.exists()
            && !directorio.mkdirs()) {
        throw new IOException(
                "No se pudo crear la carpeta de datos de reseñas."
        );
    }

    try (RandomAccessFile raf =
            new RandomAccessFile(archivo, "rw")) {
        // Crea resenas.dat si todavía no existe.
    }

    if (archivo.length() % TAMANO_REGISTRO_BYTES != 0) {
        throw new IOException(
                "resenas.dat tiene un tamaño incompatible "
                + "con los registros actuales."
        );
    }
    }

    /**
     * Agrega una reseña y le asigna un identificador.
     *
     * @param resena reseña que se va a guardar
     * @return identificador asignado
     * @throws IOException si ocurre un error al escribir el archivo
     * @throws IllegalArgumentException si la reseña es {@code null}
     */
    public synchronized int agregar(Resena resena) throws IOException {
        if (resena == null) {
            throw new IllegalArgumentException(
                    "La reseña no puede ser null."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            int id = siguienteId(raf);
            resena.setIdResena(id);
            resena.setActivo(true);

            raf.seek(raf.length());
            escribirRegistro(raf, resena);

            return id;
        }
    }

    /**
     * Busca una reseña por su identificador.
     *
     * <p>Puede devolver reseñas inactivas para que la capa superior pueda
     * consultar su estado.</p>
     *
     * @param idResena identificador que se va a buscar
     * @return reseña encontrada o {@code null} si no existe
     * @throws IOException si ocurre un error al leer el archivo
     * @throws IllegalArgumentException si el identificador no es positivo
     */
    public synchronized Resena consultar(int idResena) throws IOException {
        if (idResena <= 0) {
            throw new IllegalArgumentException(
                    "El ID de reseña debe ser positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "r")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                Resena resena = leerRegistro(raf);
                if (resena.getIdResena() == idResena) {
                    return resena;
                }
            }
        }

        return null;
    }

    /**
     * Lista las reseñas activas asociadas a una película.
     *
     * @param idPelicula identificador de la película
     * @return lista de reseñas activas de esa película
     * @throws IOException si ocurre un error al leer el archivo
     * @throws IllegalArgumentException si el identificador no es positivo
     */
    public synchronized List<Resena> listarActivasPorPelicula(
            int idPelicula
    ) throws IOException {
        if (idPelicula <= 0) {
            throw new IllegalArgumentException(
                    "El ID de película debe ser positivo."
            );
        }

        List<Resena> resenas = new ArrayList<Resena>();

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "r")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                Resena resena = leerRegistro(raf);

                if (resena.getIdPelicula() == idPelicula
                        && resena.isActivo()) {
                    resenas.add(resena);
                }
            }
        }

        return resenas;
    }

    /**
     * Modifica una reseña activa existente.
     *
     * <p>El ID de la reseña se conserva. El identificador de película también
     * se conserva para impedir que una edición la reasigne accidentalmente.</p>
     *
     * @param resena reseña con los datos editados
     * @return {@code true} si se encontró y modificó el registro
     * @throws IOException si ocurre un error al leer o escribir el archivo
     * @throws IllegalArgumentException si la reseña es {@code null} o su ID
     *         no es positivo
     */
    public synchronized boolean modificar(Resena resena)
            throws IOException {
        if (resena == null) {
            throw new IllegalArgumentException(
                    "La reseña no puede ser null."
            );
        }
        if (resena.getIdResena() <= 0) {
            throw new IllegalArgumentException(
                    "El ID de reseña debe ser positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                long posicion = raf.getFilePointer();
                Resena actual = leerRegistro(raf);

                if (actual.getIdResena() == resena.getIdResena()) {
                    if (!actual.isActivo()) {
                        return false;
                    }

                    resena.setIdPelicula(actual.getIdPelicula());
                    resena.setActivo(true);

                    raf.seek(posicion);
                    escribirRegistro(raf, resena);
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Da de baja lógicamente una reseña sin eliminar su registro.
     *
     * @param idResena identificador de la reseña
     * @return {@code true} si se encontró y dio de baja
     * @throws IOException si ocurre un error al leer o escribir el archivo
     * @throws IllegalArgumentException si el identificador no es positivo
     */
    public synchronized boolean bajaLogica(int idResena) throws IOException {
        if (idResena <= 0) {
            throw new IllegalArgumentException(
                    "El ID de reseña debe ser positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                long posicion = raf.getFilePointer();
                int idActual = raf.readInt();

                if (idActual == idResena) {
                    raf.seek(posicion + TAMANO_REGISTRO_BYTES - 1);
                    raf.writeBoolean(false);
                    return true;
                }

                raf.seek(posicion + TAMANO_REGISTRO_BYTES);
            }
        }

        return false;
    }

    /**
     * Serializa una reseña con el orden fijo de resenas.dat.
     *
     * @param raf archivo abierto para escritura
     * @param resena reseña que se va a escribir
     * @throws IOException si falla una escritura
     */
    private void escribirRegistro(
            RandomAccessFile raf,
            Resena resena
    ) throws IOException {
        raf.writeInt(resena.getIdResena());
        raf.writeInt(resena.getIdPelicula());

        escribirCadena(
                raf,
                resena.getAutorUsuario(),
                Resena.LONGITUD_AUTOR
        );
        escribirCadena(
                raf,
                resena.getCorreoAutor(),
                Resena.LONGITUD_CORREO
        );
        escribirCadena(
                raf,
                resena.getFecha(),
                Resena.LONGITUD_FECHA
        );

        raf.writeInt(resena.getPuntuacion());

        escribirCadena(
                raf,
                resena.getComentario(),
                Resena.LONGITUD_COMENTARIO
        );

        raf.writeBoolean(resena.isContieneSpoilers());
        raf.writeBoolean(resena.isActivo());
    }

    /**
     * Lee una reseña desde la posición actual del archivo.
     *
     * @param raf archivo abierto para lectura
     * @return reseña leída
     * @throws IOException si falla una lectura
     */
    private Resena leerRegistro(RandomAccessFile raf) throws IOException {
        int idResena = raf.readInt();
        int idPelicula = raf.readInt();

        String autor = leerCadena(raf, Resena.LONGITUD_AUTOR);
        String correo = leerCadena(raf, Resena.LONGITUD_CORREO);
        String fecha = leerCadena(raf, Resena.LONGITUD_FECHA);

        int puntuacion = raf.readInt();

        String comentario = leerCadena(
                raf,
                Resena.LONGITUD_COMENTARIO
        );

        boolean contieneSpoilers = raf.readBoolean();
        boolean activo = raf.readBoolean();

        Resena resena = new Resena(
                idResena,
                idPelicula,
                autor,
                correo,
                fecha,
                puntuacion,
                comentario,
                contieneSpoilers
        );
        resena.setActivo(activo);

        return resena;
    }

    /**
     * Escribe una cadena con longitud fija.
     *
     * @param raf archivo abierto para escritura
     * @param valor texto que se va a escribir
     * @param longitud cantidad fija de caracteres
     * @throws IOException si falla la escritura
     */
    private void escribirCadena(
            RandomAccessFile raf,
            String valor,
            int longitud
    ) throws IOException {
        raf.writeChars(CadenaFija.ajustar(valor, longitud));
    }

    /**
     * Lee una cadena de longitud fija desde el archivo.
     *
     * @param raf archivo abierto para lectura
     * @param longitud cantidad de caracteres que se debe leer
     * @return cadena sin espacios finales de relleno
     * @throws IOException si el archivo termina antes de completar la cadena
     */
    private String leerCadena(RandomAccessFile raf, int longitud)
            throws IOException {
        StringBuilder texto = new StringBuilder(longitud);

        for (int indice = 0; indice < longitud; indice++) {
            texto.append(raf.readChar());
        }

        return CadenaFija.quitarRelleno(texto.toString());
    }

    /**
     * Busca el siguiente ID usando el mayor ID ya almacenado.
     *
     * @param raf archivo abierto para lectura
     * @return siguiente identificador disponible
     * @throws IOException si falla una lectura
     */
    private int siguienteId(RandomAccessFile raf) throws IOException {
        int mayorId = 0;
        raf.seek(0);

        while (raf.getFilePointer() < raf.length()) {
            int idActual = raf.readInt();

            if (idActual > mayorId) {
                mayorId = idActual;
            }

            raf.seek(raf.getFilePointer() + TAMANO_REGISTRO_BYTES - 4);
        }

        return mayorId + 1;
    }

    /**
     * Comprueba que el archivo termine en el límite de un registro completo.
     *
     * @param raf archivo abierto
     * @throws IOException si existe un registro incompleto
     */
    private void comprobarLongitud(RandomAccessFile raf) throws IOException {
        if (raf.length() % TAMANO_REGISTRO_BYTES != 0) {
            throw new IOException(
                    "resenas.dat contiene un registro incompleto."
            );
        }
    }   
}
