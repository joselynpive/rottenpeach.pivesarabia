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
      public static final int TAMANO_REGISTRO_BYTES =
            4
            + 4
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_AUTOR)
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_RUTA_IMAGEN)
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_FECHA)
            + 4
            + CadenaFija.bytesParaCaracteres(Resena.LONGITUD_COMENTARIO)
            + 1
            + 1;

    private final File archivo;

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

        comprobarLongitudArchivo();
    }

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

    public synchronized Resena consultar(int idResena)
            throws IOException {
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

    public synchronized boolean bajaLogica(int idResena)
            throws IOException {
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
                resena.getRutaImagen(),
                Resena.LONGITUD_RUTA_IMAGEN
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

    private Resena leerRegistro(RandomAccessFile raf)
            throws IOException {
        int idResena = raf.readInt();
        int idPelicula = raf.readInt();

        String autor = leerCadena(raf, Resena.LONGITUD_AUTOR);
        String rutaImagen =
                leerCadena(raf, Resena.LONGITUD_RUTA_IMAGEN);
        String fecha = leerCadena(raf, Resena.LONGITUD_FECHA);
        int puntuacion = raf.readInt();
        String comentario =
                leerCadena(raf, Resena.LONGITUD_COMENTARIO);

        boolean contieneSpoilers = raf.readBoolean();
        boolean activo = raf.readBoolean();

        Resena resena = new Resena(
                idResena,
                idPelicula,
                autor,
                rutaImagen,
                fecha,
                puntuacion,
                comentario,
                contieneSpoilers
        );
        resena.setActivo(activo);
        return resena;
    }

    private void escribirCadena(
            RandomAccessFile raf,
            String valor,
            int longitud
    ) throws IOException {
        raf.writeChars(CadenaFija.ajustar(valor, longitud));
    }

    private String leerCadena(
            RandomAccessFile raf,
            int longitud
    ) throws IOException {
        StringBuilder texto = new StringBuilder(longitud);

        for (int indice = 0; indice < longitud; indice++) {
            texto.append(raf.readChar());
        }

        return CadenaFija.quitarRelleno(texto.toString());
    }

    private int siguienteId(RandomAccessFile raf)
            throws IOException {
        int mayorId = 0;
        raf.seek(0);

        while (raf.getFilePointer() < raf.length()) {
            int idActual = raf.readInt();

            if (idActual > mayorId) {
                mayorId = idActual;
            }

            raf.seek(
                    raf.getFilePointer()
                    + TAMANO_REGISTRO_BYTES - 4
            );
        }

        return mayorId + 1;
    }

    private void comprobarLongitudArchivo() throws IOException {
        if (archivo.length() % TAMANO_REGISTRO_BYTES != 0) {
            throw new IOException(
                    "resenas.dat tiene un tamaño incompatible "
                    + "con los registros actuales."
            );
        }
    }

    private void comprobarLongitud(RandomAccessFile raf)
            throws IOException {
        if (raf.length() % TAMANO_REGISTRO_BYTES != 0) {
            throw new IOException(
                    "resenas.dat contiene un registro incompleto."
            );
        }
    }
}
