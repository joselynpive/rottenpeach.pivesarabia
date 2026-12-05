/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.modelo;
/**
 * Representa una película del catálogo de Rotten Peach.
 * 
 * .
 */
/**
 *
 * @author Alex Pyve
 */
public class Pelicula {

    /** Máximo de caracteres del código interno. */
    public static final int LONGITUD_CODIGO = 10;
    /** Máximo de caracteres del título. */
    public static final int LONGITUD_TITULO = 50;
    /** Máximo de caracteres del director. */
    public static final int LONGITUD_DIRECTOR = 40;
    /** Máximo de caracteres del género. */
    public static final int LONGITUD_GENERO = 20;
    /** Máximo de caracteres de la URL del póster. */
    public static final int LONGITUD_URL_POSTER = 255;
    /** Máximo de caracteres de la URL del tráiler. */
    public static final int LONGITUD_URL_TRAILER = 255;

    /** Identificador numérico de la película. */
    private int id;
    /** Código interno generado por la aplicación. */
    private String codigoCatalogo;
    /** Título de la película. */
    private String titulo;
    /** Nombre del director. */
    private String director;
    /** Año de estreno. */
    private int anio;
    /** Género cinematográfico. */
    private String genero;
    /** URL o ruta del póster. */
    private String urlPoster;
    /** URL del tráiler. */
    private String urlTrailer;
    /** Calificación promedio calculada a partir de las reseñas. */
    private double calificacionPromedio;
    /** Indica si el usuario ya vio la película. */
    private boolean vista;
    /** Indica si el usuario marcó la película como favorita. */
    private boolean favorita;
    /** Bandera para baja lógica. */
    private boolean activo;

    /**
     * Crea una película con sus datos de catálogo.
     *
     * @param id identificador asignado por la persistencia
     * @param titulo título de la película
     * @param director nombre del director
     * @param anio año de estreno
     * @param genero género cinematográfico
     * @param urlPoster ruta o URL del póster
     * @param urlTrailer URL del tráiler
     */
    public Pelicula(int id, String titulo, String director, int anio,
                    String genero, String urlPoster, String urlTrailer) {
        this.id = id;
        this.codigoCatalogo = "";
        this.titulo = titulo;
        this.director = director;
        this.anio = anio;
        this.genero = genero;
        this.urlPoster = urlPoster;
        this.urlTrailer = urlTrailer;
        this.calificacionPromedio = 0.0;
        this.vista = false;
        this.favorita = false;
        this.activo = true;
    }

    /**
     * Obtiene el identificador.
     *
     * @return identificador de la película
     */
    public int getId() {
        return id;
    }

    /**
     * Asigna el identificador.
     *
     * @param id identificador de la película
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene el código interno.
     *
     * @return código generado por la aplicación
     */
    public String getCodigoCatalogo() {
        return codigoCatalogo;
    }

    /**
     * Asigna el código interno generado por persistencia.
     *
     * @param codigoCatalogo código interno del catálogo
     */
    public void setCodigoCatalogo(String codigoCatalogo) {
        this.codigoCatalogo = codigoCatalogo;
    }

    /**
     * Obtiene el título.
     *
     * @return título de la película
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Asigna el título.
     *
     * @param titulo título de la película
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Obtiene el director.
     *
     * @return nombre del director
     */
    public String getDirector() {
        return director;
    }

    /**
     * Asigna el director.
     *
     * @param director nombre del director
     */
    public void setDirector(String director) {
        this.director = director;
    }

    /**
     * Obtiene el año de estreno.
     *
     * @return año de estreno
     */
    public int getAnio() {
        return anio;
    }

    /**
     * Asigna el año de estreno.
     *
     * @param anio año de estreno
     */
    public void setAnio(int anio) {
        this.anio = anio;
    }

    /**
     * Obtiene el género.
     *
     * @return género cinematográfico
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Asigna el género.
     *
     * @param genero género cinematográfico
     */
    public void setGenero(String genero) {
        this.genero = genero;
    }

    /**
     * Obtiene la ruta o URL del póster.
     *
     * @return URL del póster
     */
    public String getUrlPoster() {
        return urlPoster;
    }

    /**
     * Asigna la ruta o URL del póster.
     *
     * @param urlPoster URL o ruta del póster
     */
    public void setUrlPoster(String urlPoster) {
        this.urlPoster = urlPoster;
    }

    /**
     * Obtiene la URL del tráiler.
     *
     * @return URL del tráiler
     */
    public String getUrlTrailer() {
        return urlTrailer;
    }

    /**
     * Asigna la URL del tráiler.
     *
     * @param urlTrailer URL del tráiler
     */
    public void setUrlTrailer(String urlTrailer) {
        this.urlTrailer = urlTrailer;
    }

    /**
     * Obtiene la calificación promedio.
     *
     * @return promedio actual
     */
    public double getCalificacionPromedio() {
        return calificacionPromedio;
    }

    /**
     * Asigna la calificación promedio.
     *
     * @param calificacionPromedio promedio calculado
     */
    public void setCalificacionPromedio(double calificacionPromedio) {
        this.calificacionPromedio = calificacionPromedio;
    }

    /**
     * Indica si la película ya fue vista.
     *
     * @return {@code true} si ya fue vista
     */
    public boolean isVista() {
        return vista;
    }

    /**
     * Asigna el estado de visualización.
     *
     * @param vista {@code true} si ya fue vista
     */
    public void setVista(boolean vista) {
        this.vista = vista;
    }

    /**
     * Indica si la película es favorita.
     *
     * @return {@code true} si está marcada como favorita
     */
    public boolean isFavorita() {
        return favorita;
    }

    /**
     * Asigna el estado de favorita.
     *
     * @param favorita {@code true} para marcarla como favorita
     */
    public void setFavorita(boolean favorita) {
        this.favorita = favorita;
    }

    /**
     * Indica si el registro está activo.
     *
     * @return {@code true} si no se ha dado de baja lógicamente
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Cambia la bandera de baja lógica.
     *
     * @param activo {@code true} para mantener activo el registro
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Devuelve una descripción breve de la película.
     *
     * @return título y año de estreno
     */
    @Override
    public String toString() {
        return titulo + " (" + anio + ")";
    }
}
