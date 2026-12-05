/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.modelo;

/**
 *Ajusta cadenas para campos de longitud fija.
 * @author Alex Pyve
 */
public class CadenaFija {
       /**
     * Impide crear instancias de esta clase de utilidades.
     */
    private CadenaFija() {
    }

    /**
     * Rellena con espacios o trunca el texto para alcanzar una longitud exacta.
     *
     * @param valor texto original; si es {@code null}, se trata como vacío
     * @param longitud cantidad exacta de caracteres que debe tener el resultado
     * @return texto rellenado o truncado a la longitud solicitada
     * @throws IllegalArgumentException si la longitud es negativa
     */
    public static String ajustar(String valor, int longitud) {
        if (longitud < 0) {
            throw new IllegalArgumentException(
                    "La longitud no puede ser negativa."
            );
        }

        String texto = valor == null ? "" : valor.trim();
        StringBuilder resultado = new StringBuilder(texto);

        while (resultado.length() < longitud) {
            resultado.append(' ');
        }

        if (resultado.length() > longitud) {
            resultado.setLength(longitud);
        }

        return resultado.toString();
    }

    /**
     * Elimina los espacios de relleno al final de una cadena fija.
     *
     * @param valor texto leído del registro; si es {@code null}, se trata como vacío
     * @return texto sin espacios finales de relleno
     */
    public static String quitarRelleno(String valor) {
        if (valor == null) {
            return "";
        }

        int finalTexto = valor.length();

        while (finalTexto > 0 && valor.charAt(finalTexto - 1) == ' ') {
            finalTexto--;
        }

        return valor.substring(0, finalTexto);
    }

    /**
     * Calcula los bytes que ocupa una cadena escrita con {@code writeChars}.
     *
     * @param cantidadCaracteres cantidad de caracteres
     * @return bytes requeridos, considerando dos bytes por carácter
     * @throws IllegalArgumentException si la cantidad es negativa o excede el límite
     *         entero al multiplicarla por dos
     */
    public static int bytesParaCaracteres(int cantidadCaracteres) {
        if (cantidadCaracteres < 0
                || cantidadCaracteres > Integer.MAX_VALUE / 2) {
            throw new IllegalArgumentException(
                    "La cantidad de caracteres está fuera del rango permitido."
            );
        }

        return cantidadCaracteres * 2;
    }
}
