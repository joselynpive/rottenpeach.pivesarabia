/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.persistencia;

import com.rottenpeach.modelo.CadenaFija;
import com.rottenpeach.modelo.Pelicula;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Alex Pyve
 */
public class GestorPeliculasRAF {
    
    /** Tamaño fijo de cada registro de película, en bytes. */
    public static final int TAMANO_REGISTRO_BYTES =
            4
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_CODIGO)
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_TITULO)
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_DIRECTOR)
            + 4
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_GENERO)
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_URL_POSTER)
            + CadenaFija.bytesParaCaracteres(Pelicula.LONGITUD_URL_TRAILER)
            + 8
            + 1
            + 1
            + 1;

    /** Archivo binario que contiene los registros. */
    private final File archivo;

    /**
     * Crea el gestor para el archivo indicado.
     *
     * @param archivo ubicación de peliculas.dat
     * @throws IOException si no se pueden crear los directorios necesarios
     * @throws IllegalArgumentException si el archivo es {@code null}
     */
    public GestorPeliculasRAF(File archivo) throws IOException {
   if (archivo == null) {
        throw new IllegalArgumentException(
                "El archivo de películas no puede ser null."
        );
    }

    this.archivo = archivo;

    File directorio = archivo.getAbsoluteFile().getParentFile();

    if (directorio != null
            && !directorio.exists()
            && !directorio.mkdirs()) {
        throw new IOException(
                "No se pudo crear la carpeta de datos de películas."
        );
    }

    try (RandomAccessFile raf =
            new RandomAccessFile(archivo, "rw")) {
        // Crea peliculas.dat si todavía no existe.
    }

    if (archivo.length() % TAMANO_REGISTRO_BYTES != 0) {
        throw new IOException(
                "peliculas.dat tiene un tamaño incompatible "
                + "con los registros actuales."
        );
    }
    }

    /**
     * Agrega una película y le asigna un ID y código internos.
     *
     * @param pelicula película que se va a guardar
     * @return ID asignado al registro
     * @throws IOException si ocurre un error al escribir el archivo
     * @throws IllegalArgumentException si la película es {@code null} o se
     *         supera el límite de códigos disponibles
     */
    public synchronized int agregar(Pelicula pelicula) throws IOException {
        if (pelicula == null) {
            throw new IllegalArgumentException(
                    "La película no puede ser null."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            int id = siguienteId(raf);
            if (id > 9999) {
                throw new IllegalArgumentException(
                        "Se alcanzó el límite de códigos MOV-0001 a MOV-9999."
                );
            }

            pelicula.setId(id);
            pelicula.setCodigoCatalogo(
                    String.format(Locale.ROOT, "MOV-%04d", id)
            );

            raf.seek(raf.length());
            escribirRegistro(raf, pelicula);
            return id;
        }
    }

    /**
     * Consulta un registro por ID, incluso si tiene baja lógica.
     *
     * @param id identificador de la película
     * @return película encontrada o {@code null} si no existe
     * @throws IOException si ocurre un error al leer el archivo
     * @throws IllegalArgumentException si el ID no es positivo
     */
    public synchronized Pelicula consultar(int id) throws IOException {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "r")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                Pelicula pelicula = leerRegistro(raf);
                if (pelicula.getId() == id) {
                    return pelicula;
                }
            }
        }

        return null;
    }

    /**
     * Lista únicamente las películas activas.
     *
     * @return lista de películas sin baja lógica
     * @throws IOException si ocurre un error al leer el archivo
     */
    public synchronized List<Pelicula> listarActivas() throws IOException {
        List<Pelicula> peliculas = new ArrayList<Pelicula>();

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "r")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                Pelicula pelicula = leerRegistro(raf);
                if (pelicula.isActivo()) {
                    peliculas.add(pelicula);
                }
            }
        }

        return peliculas;
    }

    /**
     * Modifica los datos de una película existente.
     *
     * <p>El ID se conserva y el código interno se vuelve a calcular a partir
     * de ese ID.</p>
     *
     * @param pelicula película con los nuevos datos
     * @return {@code true} si se encontró y modificó el registro
     * @throws IOException si ocurre un error al leer o escribir el archivo
     * @throws IllegalArgumentException si la película es {@code null} o su ID
     *         no es positivo
     */
    public synchronized boolean modificar(Pelicula pelicula)
            throws IOException {
        if (pelicula == null) {
            throw new IllegalArgumentException(
                    "La película no puede ser null."
            );
        }
        if (pelicula.getId() <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                long posicion = raf.getFilePointer();
                int idActual = raf.readInt();

                if (idActual == pelicula.getId()) {
                    if (idActual > 9999) {
                        throw new IllegalArgumentException(
                                "El ID excede el rango del código interno."
                        );
                    }

                    pelicula.setCodigoCatalogo(
                            String.format(Locale.ROOT, "MOV-%04d", idActual)
                    );
                    raf.seek(posicion);
                    escribirRegistro(raf, pelicula);
                    return true;
                }

                raf.seek(posicion + TAMANO_REGISTRO_BYTES);
            }
        }

        return false;
    }

    /**
     * Marca una película como inactiva sin borrar físicamente el registro.
     *
     * @param id identificador de la película
     * @return {@code true} si se encontró y dio de baja
     * @throws IOException si ocurre un error al leer o escribir el archivo
     * @throws IllegalArgumentException si el ID no es positivo
     */
    public synchronized boolean bajaLogica(int id) throws IOException {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número positivo."
            );
        }

        try (RandomAccessFile raf =
                new RandomAccessFile(archivo, "rw")) {
            comprobarLongitud(raf);

            while (raf.getFilePointer() < raf.length()) {
                long posicion = raf.getFilePointer();
                int idActual = raf.readInt();

                if (idActual == id) {
                    long posicionActivo = posicion
                            + TAMANO_REGISTRO_BYTES - 1;
                    raf.seek(posicionActivo);
                    raf.writeBoolean(false);
                    return true;
                }

                raf.seek(posicion + TAMANO_REGISTRO_BYTES);
            }
        }

        return false;
    }

    /**
     * Escribe un registro con el orden y tamaño definidos para peliculas.dat.
     *
     * @param raf archivo abierto para escritura
     * @param pelicula película que se va a serializar
     * @throws IOException si falla una escritura
     */
    private void escribirRegistro(
            RandomAccessFile raf,
            Pelicula pelicula
    ) throws IOException {
        raf.writeInt(pelicula.getId());
        escribirCadena(
                raf, pelicula.getCodigoCatalogo(),
                Pelicula.LONGITUD_CODIGO
        );
        escribirCadena(
                raf, pelicula.getTitulo(),
                Pelicula.LONGITUD_TITULO
        );
        escribirCadena(
                raf, pelicula.getDirector(),
                Pelicula.LONGITUD_DIRECTOR
        );
        raf.writeInt(pelicula.getAnio());
        escribirCadena(
                raf, pelicula.getGenero(),
                Pelicula.LONGITUD_GENERO
        );
        escribirCadena(
                raf, pelicula.getUrlPoster(),
                Pelicula.LONGITUD_URL_POSTER
        );
        escribirCadena(
                raf, pelicula.getUrlTrailer(),
                Pelicula.LONGITUD_URL_TRAILER
        );
        raf.writeDouble(pelicula.getCalificacionPromedio());
        raf.writeBoolean(pelicula.isVista());
        raf.writeBoolean(pelicula.isFavorita());
        raf.writeBoolean(pelicula.isActivo());
    }

    /**
     * Lee un registro desde la posición actual del archivo.
     *
     * @param raf archivo abierto para lectura
     * @return película leída
     * @throws IOException si falla una lectura
     */
    private Pelicula leerRegistro(RandomAccessFile raf) throws IOException {
        int id = raf.readInt();
        String codigo = leerCadena(raf, Pelicula.LONGITUD_CODIGO);
        String titulo = leerCadena(raf, Pelicula.LONGITUD_TITULO);
        String director = leerCadena(raf, Pelicula.LONGITUD_DIRECTOR);
        int anio = raf.readInt();
        String genero = leerCadena(raf, Pelicula.LONGITUD_GENERO);
        String urlPoster = leerCadena(raf, Pelicula.LONGITUD_URL_POSTER);
        String urlTrailer = leerCadena(raf, Pelicula.LONGITUD_URL_TRAILER);
        double promedio = raf.readDouble();
        boolean vista = raf.readBoolean();
        boolean favorita = raf.readBoolean();
        boolean activo = raf.readBoolean();

        Pelicula pelicula = new Pelicula(
                id, titulo, director, anio, genero, urlPoster, urlTrailer
        );
        pelicula.setCodigoCatalogo(codigo);
        pelicula.setCalificacionPromedio(promedio);
        pelicula.setVista(vista);
        pelicula.setFavorita(favorita);
        pelicula.setActivo(activo);

        return pelicula;
    }
    
    

    /**
     * Escribe una cadena rellenada o truncada a una longitud fija.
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
     * Lee una cantidad fija de caracteres desde el archivo.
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
     * Comprueba que el archivo contenga registros completos.
     *
     * @param raf archivo abierto
     * @throws IOException si el archivo termina en medio de un registro
     */
    private void comprobarLongitud(RandomAccessFile raf) throws IOException {
        if (raf.length() % TAMANO_REGISTRO_BYTES != 0) {
            throw new IOException(
                    "peliculas.dat contiene un registro incompleto."
            );
        }
    }
    
}
