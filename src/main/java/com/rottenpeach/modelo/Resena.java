/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.modelo;

/**Representa una reseña escrita por un usuario sobre una película.
 *writeChars() escribe cada carácter como dos bytes; por eso las longitudes de cadenas se multiplican por 2.
 * @author Alex Pyve
 */
public class Resena {
     /** Máximo de caracteres del nombre del autor. */
    public static final int LONGITUD_AUTOR = 30;
    /** Máximo de caracteres del correo del autor. */
    public static final int LONGITUD_CORREO = 40;
    /** Máximo de caracteres de la fecha. */
    public static final int LONGITUD_FECHA = 10;
    /** Máximo de caracteres del comentario. */
    public static final int LONGITUD_COMENTARIO = 150;

    /** Identificador de la reseña. */
    private int idResena;
    /** Identificador de la película reseñada. */
    private int idPelicula;
    /** Nombre del usuario autor. */
    private String autorUsuario;
    /** Correo del autor. */
    private String correoAutor;
    /** Fecha de la reseña, con formato DD/MM/AAAA. */
    private String fecha;
    /** Calificación asignada por el usuario. */
    private int puntuacion;
    /** Texto de la reseña. */
    private String comentario;
    /** Indica si el comentario contiene spoilers. */
    private boolean contieneSpoilers;
    /** Bandera para baja lógica. */
    private boolean activo;

    /**
     * Crea una reseña.
     *
     * @param idResena identificador de la reseña
     * @param idPelicula identificador de la película asociada
     * @param autorUsuario nombre del usuario
     * @param correoAutor correo del usuario
     * @param fecha fecha con formato DD/MM/AAAA
     * @param puntuacion calificación asignada
     * @param comentario texto de la reseña
     * @param contieneSpoilers indica si contiene spoilers
     */
    public Resena(int idResena, int idPelicula, String autorUsuario,
                  String correoAutor, String fecha, int puntuacion,
                  String comentario, boolean contieneSpoilers) {
        this.idResena = idResena;
        this.idPelicula = idPelicula;
        this.autorUsuario = autorUsuario;
        this.correoAutor = correoAutor;
        this.fecha = fecha;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.contieneSpoilers = contieneSpoilers;
        this.activo = true;
    }

    /**
     * Obtiene el identificador de la reseña.
     *
     * @return identificador de la reseña
     */
    public int getIdResena() {
        return idResena;
    }

    /**
     * Asigna el identificador de la reseña.
     *
     * @param idResena identificador de la reseña
     */
    public void setIdResena(int idResena) {
        this.idResena = idResena;
    }

    /**
     * Obtiene el identificador de la película.
     *
     * @return identificador de la película asociada
     */
    public int getIdPelicula() {
        return idPelicula;
    }

    /**
     * Asigna el identificador de la película.
     *
     * @param idPelicula identificador de la película asociada
     */
    public void setIdPelicula(int idPelicula) {
        this.idPelicula = idPelicula;
    }

    /**
     * Obtiene el nombre del autor.
     *
     * @return nombre del usuario
     */
    public String getAutorUsuario() {
        return autorUsuario;
    }

    /**
     * Asigna el nombre del autor.
     *
     * @param autorUsuario nombre del usuario
     */
    public void setAutorUsuario(String autorUsuario) {
        this.autorUsuario = autorUsuario;
    }

    /**
     * Obtiene el correo del autor.
     *
     * @return correo electrónico
     */
    public String getCorreoAutor() {
        return correoAutor;
    }

    /**
     * Asigna el correo del autor.
     *
     * @param correoAutor correo electrónico
     */
    public void setCorreoAutor(String correoAutor) {
        this.correoAutor = correoAutor;
    }

    /**
     * Obtiene la fecha de la reseña.
     *
     * @return fecha en formato DD/MM/AAAA
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Asigna la fecha de la reseña.
     *
     * @param fecha fecha en formato DD/MM/AAAA
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene la puntuación.
     *
     * @return calificación asignada
     */
    public int getPuntuacion() {
        return puntuacion;
    }

    /**
     * Asigna la puntuación.
     *
     * @param puntuacion calificación asignada
     */
    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    /**
     * Obtiene el comentario.
     *
     * @return texto de la reseña
     */
    public String getComentario() {
        return comentario;
    }

    /**
     * Asigna el comentario.
     *
     * @param comentario texto de la reseña
     */
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    /**
     * Indica si la reseña contiene spoilers.
     *
     * @return {@code true} si contiene spoilers
     */
    public boolean isContieneSpoilers() {
        return contieneSpoilers;
    }

    /**
     * Asigna la marca de spoilers.
     *
     * @param contieneSpoilers {@code true} si contiene spoilers
     */
    public void setContieneSpoilers(boolean contieneSpoilers) {
        this.contieneSpoilers = contieneSpoilers;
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
}
