/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.persistencia;
import com.rottenpeach.modelo.Pelicula;
import com.rottenpeach.validacion.ValidadorRegex;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
/**
 *
 * Lee, valida y sincroniza las películas de catalogo_base.csv
 * con peliculas.dat.
 * @author Alex Pyve
 */
public class GestorCatalogoCSV {
    
    /**
     * Importa las películas del CSV y agrega o actualiza sus datos en el RAF.
     *
     * <p>El archivo completo se valida antes de aplicar cambios, así una fila
     * incorrecta no deja una importación parcialmente aplicada.</p>
     *
     * @param archivoCsv archivo catalogo_base.csv
     * @param gestorPeliculas gestor que escribe en peliculas.dat
     * @return cantidad de filas de película procesadas correctamente
     * @throws IOException si no se puede leer el CSV, una fila no es válida
     *         o falla la persistencia
     * @throws IllegalArgumentException si el archivo o el gestor son null
     */
    public int importarYActualizar(
            File archivoCsv,
            GestorPeliculasRAF gestorPeliculas
    ) throws IOException {
        if (archivoCsv == null) {
            throw new IllegalArgumentException(
                    "El archivo CSV no puede ser null."
            );
        }
        if (gestorPeliculas == null) {
            throw new IllegalArgumentException(
                    "El gestor de películas no puede ser null."
            );
        }

        List<Pelicula> importadas = new ArrayList<Pelicula>();

        try (BufferedReader lector =
                new BufferedReader(new FileReader(archivoCsv))) {
            String linea;
            int numeroLinea = 0;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;

                if (linea.trim().isEmpty()) {
                    continue;
                }

                if (numeroLinea == 1 && esEncabezado(linea)) {
                    continue;
                }

                importadas.add(convertirFila(linea, numeroLinea));
            }
        }

        List<Pelicula> existentes = gestorPeliculas.listarActivas();
        int procesadas = 0;

        for (Pelicula importada : importadas) {
            Pelicula existente = buscarCoincidencia(
                    existentes,
                    importada
            );

            if (existente == null) {
                gestorPeliculas.agregar(importada);
                existentes.add(importada);
            } else {
                existente.setDirector(importada.getDirector());
                existente.setGenero(importada.getGenero());
                existente.setUrlPoster(importada.getUrlPoster());
                existente.setUrlTrailer(importada.getUrlTrailer());

                gestorPeliculas.modificar(existente);
            }

            procesadas++;
        }

        return procesadas;
    }

    /**
     * Comprueba si la primera línea es el encabezado esperado.
     *
     * @param linea primera línea del archivo
     * @return {@code true} si comienza con el nombre de la primera columna
     */
    private boolean esEncabezado(String linea) {
        String texto = linea.replace("\uFEFF", "").trim().toLowerCase(
                Locale.ROOT
        );
        return texto.startsWith("titulo,");
    }

    /**
     * Valida una fila y la convierte en una entidad Pelicula.
     *
     * @param linea texto de la fila CSV
     * @param numeroLinea número de línea para identificar errores
     * @return película creada con los datos de la fila
     * @throws IOException si la fila no tiene el formato esperado o algún campo
     *         no cumple sus reglas de validación
     */
    private Pelicula convertirFila(String linea, int numeroLinea)
            throws IOException {
        String[] campos = linea.split(",", -1);

        if (campos.length != 6) {
            throw errorFila(
                    numeroLinea,
                    "se esperaban 6 columnas: título, director, año, "
                    + "URL del póster, género y URL del tráiler"
            );
        }

        for (int indice = 0; indice < campos.length; indice++) {
            campos[indice] = campos[indice].trim();
        }

        campos[0] = campos[0].replace("\uFEFF", "");

        String titulo = ValidadorRegex.normalizarEspacios(campos[0]);
        String director = ValidadorRegex.normalizarEspacios(campos[1]);
        String anioTexto = campos[2];
        String urlPoster = campos[3];
        String genero = ValidadorRegex.normalizarEspacios(campos[4]);
        String urlTrailer = campos[5];

        if (!ValidadorRegex.validarTextoObligatorio(
                titulo, Pelicula.LONGITUD_TITULO)) {
            throw errorFila(
                    numeroLinea,
                    "Título: es obligatorio y admite hasta 50 caracteres."
            );
        }

        if (!ValidadorRegex.validarTextoObligatorio(
                director, Pelicula.LONGITUD_DIRECTOR)) {
            throw errorFila(
                    numeroLinea,
                    "Director: es obligatorio y admite hasta 40 caracteres."
            );
        }

        if (!ValidadorRegex.validarAnio(anioTexto)) {
            throw errorFila(
                    numeroLinea,
                    "Año: debe estar entre 1895 y 2029."
            );
        }

        if (!ValidadorRegex.validarUrl(urlPoster)
                || urlPoster.length() > Pelicula.LONGITUD_URL_POSTER) {
            throw errorFila(
                    numeroLinea,
                    "URL del póster: debe ser HTTP/HTTPS y tener máximo "
                    + Pelicula.LONGITUD_URL_POSTER + " caracteres."
            );
        }

        if (!ValidadorRegex.validarTextoObligatorio(
                genero, Pelicula.LONGITUD_GENERO)) {
            throw errorFila(
                    numeroLinea,
                    "Género: es obligatorio y admite hasta 20 caracteres."
            );
        }

        if (!ValidadorRegex.validarUrl(urlTrailer)
                || urlTrailer.length() > Pelicula.LONGITUD_URL_TRAILER) {
            throw errorFila(
                    numeroLinea,
                    "URL del tráiler: debe ser HTTP/HTTPS y tener máximo "
                    + Pelicula.LONGITUD_URL_TRAILER + " caracteres."
            );
        }

        return new Pelicula(
                0,
                titulo,
                director,
                Integer.parseInt(anioTexto),
                genero,
                urlPoster,
                urlTrailer
        );
    }

    /**
     * Busca una película con el mismo título y año.
     *
     * @param peliculas catálogo activo
     * @param buscada película importada
     * @return coincidencia encontrada o {@code null}
     */
    private Pelicula buscarCoincidencia(
            List<Pelicula> peliculas,
            Pelicula buscada
    ) {
        for (Pelicula actual : peliculas) {
            boolean mismoTitulo = actual.getTitulo()
                    .equalsIgnoreCase(buscada.getTitulo());
            boolean mismoAnio = actual.getAnio() == buscada.getAnio();

            if (mismoTitulo && mismoAnio) {
                return actual;
            }
        }

        return null;
    }

    /**
     * Crea una excepción de importación que identifica la fila defectuosa.
     *
     * @param numeroLinea número de línea del CSV
     * @param detalle explicación del error
     * @return excepción con el número de línea y la causa
     */
    private IOException errorFila(int numeroLinea, String detalle) {
        return new IOException(
                "Error en la línea " + numeroLinea + ": " + detalle
        );
    }
}
