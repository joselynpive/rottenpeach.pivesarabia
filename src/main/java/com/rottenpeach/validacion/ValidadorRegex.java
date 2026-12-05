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
                    "^https?://[A-Za-z0-9.-]+(?:\\.[A-Za-z]{2,})"
                    + "(?:[:/][\\w\\-./?%&=+#'!*(),;:@~]*)?$"
            );

    private static final Pattern RUTA_POSTER_LOCAL_PATTERN =
            Pattern.compile(
                    "^posters/[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*"
                    + "\\.(?i:jpg|jpeg|png|webp)$"
            );

    private ValidadorRegex() {
    }

    public static boolean validarCodigoCatalogo(String codigo) {
        return coincide(CODIGO_PATTERN, codigo);
    }

    public static boolean validarAnio(String anio) {
        return coincide(ANIO_PATTERN, anio);
    }

    public static boolean validarCorreo(String correo) {
        return coincide(CORREO_PATTERN, correo);
    }

    public static boolean validarFecha(String fecha) {
        return coincide(FECHA_PATTERN, fecha);
    }

    public static boolean validarCalificacion(String calificacion) {
        return coincide(CALIFICACION_PATTERN, calificacion);
    }

    public static boolean validarUrl(String url) {
        return coincide(URL_PATTERN, url);
    }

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

    public static String normalizarEspacios(String texto) {
        if (texto == null) {
            return "";
        }

        String normalizado = texto.replaceAll("\\s+", " ");
        return normalizado.replaceFirst("^\\s+", "").trim();
    }

    private static boolean coincide(Pattern patron, String valor) {
        Matcher matcher = patron.matcher(valor == null ? "" : valor);
        return matcher.matches();
    }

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

    /**
     * Acepta una URL web o una ruta local bajo la carpeta posters/.
     */
    public static boolean validarRutaOUrlPoster(String valor) {
        return validarUrl(valor)
                || coincide(RUTA_POSTER_LOCAL_PATTERN, valor);
    }}
