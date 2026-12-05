/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.validacion;

import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Valida y normaliza los datos que Rotten Peach recibe antes de guardarlos.
 * @author Alex Pyve
 */
public class ValidadorRegex {
    
    private static final Pattern CODIGO_PATTERN =
            Pattern.compile("^([A-Z]{3})-(\\d{4})$");

    private static final Pattern ANIO_PATTERN =
            Pattern.compile("^(189[5-9]|19\\d{2}|20[0-2]\\d)$");

    private static final Pattern CORREO_PATTERN =
            Pattern.compile(
                    "^([a-zA-Z0-9._%+-]+)@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})$"
            );

    private static final Pattern FECHA_PATTERN =
            Pattern.compile("^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/\\d{4}$");

    private static final Pattern CALIFICACION_PATTERN =
            Pattern.compile("^(?:[1-4](?:\\.0|\\.5)?|5(?:\\.0)?)$");

    private static final Pattern URL_PATTERN =
            Pattern.compile(
                    "^https?://[\\w.-]+(?:\\.[a-zA-Z]{2,})"
                    + "(?:[:/][\\w\\-./?%&=#]*)?$"
            );

    /**
     * Impide crear instancias de esta clase de utilidades.
     */
    private ValidadorRegex() {
    }

    /**
     * Comprueba si el código interno tiene el formato AAA-0000.
     *
     * @param codigo código generado por la aplicación
     * @return {@code true} si cumple el formato
     */
    public static boolean validarCodigoCatalogo(String codigo) {
        return coincide(CODIGO_PATTERN, codigo);
    }

    /**
     * Comprueba si el año está entre 1895 y 2029.
     *
     * @param anio año representado como texto
     * @return {@code true} si tiene cuatro dígitos y está dentro del rango
     */
    public static boolean validarAnio(String anio) {
        return coincide(ANIO_PATTERN, anio);
    }

    /**
     * Comprueba el formato general de un correo electrónico.
     *
     * @param correo correo que se va a validar
     * @return {@code true} si cumple el patrón
     */
    public static boolean validarCorreo(String correo) {
        return coincide(CORREO_PATTERN, correo);
    }

    /**
     * Comprueba el formato DD/MM/AAAA.
     *
     * @param fecha fecha que se va a validar
     * @return {@code true} si cumple el formato
     */
    public static boolean validarFecha(String fecha) {
        return coincide(FECHA_PATTERN, fecha);
    }

    /**
     * Comprueba una calificación entre 1 y 5, con incrementos opcionales de 0.5.
     *
     * @param calificacion calificación representada como texto
     * @return {@code true} si está dentro del rango permitido
     */
    public static boolean validarCalificacion(String calificacion) {
        return coincide(CALIFICACION_PATTERN, calificacion);
    }

    /**
     * Comprueba que una URL use HTTP o HTTPS y tenga un dominio.
     *
     * @param url URL del póster o del tráiler
     * @return {@code true} si cumple el patrón
     */
    public static boolean validarUrl(String url) {
        return coincide(URL_PATTERN, url);
    }

    /**
     * Extrae el año de un código interno válido, usando grupos de captura.
     *
     * @param codigo código con formato AAA-0000
     * @return año extraído, o {@code -1} si el código no es válido
     */
    public static int extraerAnioDeCodigo(String codigo) {
        Matcher matcher = CODIGO_PATTERN.matcher(
                codigo == null ? "" : codigo
        );

        if (!matcher.matches()) {
            return -1;
        }

        MatchResult resultado = matcher.toMatchResult();
        return Integer.parseInt(resultado.group(2));
    }

    /**
     * Reduce grupos de espacios y elimina espacios al principio del texto.
     *
     * @param texto texto que se va a normalizar
     * @return texto con espacios consecutivos reducidos a uno
     */
    public static String normalizarEspacios(String texto) {
        if (texto == null) {
            return "";
        }

        String normalizado = texto.replaceAll("\\s+", " ");
        return normalizado.replaceFirst("^\\s+", "").trim();
    }

    /**
     * Comprueba un patrón compilado con Matcher.
     *
     * @param patron expresión regular compilada
     * @param valor texto que se va a comprobar
     * @return {@code true} si el texto coincide completamente
     */
    private static boolean coincide(Pattern patron, String valor) {
        Matcher matcher = patron.matcher(valor == null ? "" : valor);
        return matcher.matches();
    }
    /**
 * Comprueba que el texto no esté vacío y no exceda el límite indicado.
 *
 * @param valor texto que se va a comprobar
 * @param longitudMaxima máximo de caracteres permitido
 * @return {@code true} si el texto normalizado no está vacío y cabe en el límite
 */
public static boolean validarTextoObligatorio(
        String valor,
        int longitudMaxima
) {
    if (valor == null || longitudMaxima < 0) {
        return false;
    }

    String normalizado = normalizarEspacios(valor);
    return !normalizado.isEmpty()
            && normalizado.length() <= longitudMaxima;
}
}
