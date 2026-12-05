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
   
    public static final int LONGITUD_AUTOR = 30;
    public static final int LONGITUD_RUTA_IMAGEN = 40;

    /**
     * Se conserva este nombre para que los registros antiguos mantengan
     * exactamente el mismo tamaño.
     */
    public static final int LONGITUD_CORREO = LONGITUD_RUTA_IMAGEN;

    public static final int LONGITUD_FECHA = 10;
    public static final int LONGITUD_COMENTARIO = 150;

    private int idResena;
    private int idPelicula;
    private String autorUsuario;
    private String rutaImagen;
    private String fecha;
    private int puntuacion;
    private String comentario;
    private boolean contieneSpoilers;
    private boolean activo;

    public Resena(
            int idResena,
            int idPelicula,
            String autorUsuario,
            String rutaImagen,
            String fecha,
            int puntuacion,
            String comentario,
            boolean contieneSpoilers
    ) {
        this.idResena = idResena;
        this.idPelicula = idPelicula;
        this.autorUsuario = autorUsuario;
        this.rutaImagen = rutaImagen;
        this.fecha = fecha;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.contieneSpoilers = contieneSpoilers;
        this.activo = true;
    }

    public int getIdResena() {
        return idResena;
    }

    public void setIdResena(int idResena) {
        this.idResena = idResena;
    }

    public int getIdPelicula() {
        return idPelicula;
    }

    public void setIdPelicula(int idPelicula) {
        this.idPelicula = idPelicula;
    }

    public String getAutorUsuario() {
        return autorUsuario;
    }

    public void setAutorUsuario(String autorUsuario) {
        this.autorUsuario = autorUsuario;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    /**
     * Alias de compatibilidad con código anterior.
     */
    @Deprecated
    public String getCorreoAutor() {
        return rutaImagen;
    }

    /**
     * Alias de compatibilidad con código anterior.
     */
    @Deprecated
    public void setCorreoAutor(String correoAutor) {
        this.rutaImagen = correoAutor;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public boolean isContieneSpoilers() {
        return contieneSpoilers;
    }

    public void setContieneSpoilers(boolean contieneSpoilers) {
        this.contieneSpoilers = contieneSpoilers;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
