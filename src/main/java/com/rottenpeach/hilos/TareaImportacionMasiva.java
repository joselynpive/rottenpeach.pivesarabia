/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.hilos;

import com.rottenpeach.persistencia.GestorCatalogoCSV;
import com.rottenpeach.persistencia.GestorPeliculasRAF;
import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;


/**
 *
 * @author Alex Pyve
 */
public class TareaImportacionMasiva implements Runnable {
        /** Archivo CSV que se va a importar. */
    private final File archivoCsv;

    /** Importador y sincronizador del catálogo CSV. */
    private final GestorCatalogoCSV importador;

    /** Gestor del archivo binario de películas. */
    private final GestorPeliculasRAF gestorPeliculas;

    /** Barra que muestra el avance de la importación. */
    private final JProgressBar barraProgreso;

    /**
     * Crea la tarea de importación masiva.
     *
     * @param archivoCsv archivo CSV de origen
     * @param importador gestor que valida e importa el CSV
     * @param gestorPeliculas gestor de peliculas.dat
     * @param barraProgreso barra de avance de Swing
     * @throws IllegalArgumentException si alguno de los argumentos es null
     */
    public TareaImportacionMasiva(
            File archivoCsv,
            GestorCatalogoCSV importador,
            GestorPeliculasRAF gestorPeliculas,
            JProgressBar barraProgreso
    ) {
        if (archivoCsv == null
                || importador == null
                || gestorPeliculas == null
                || barraProgreso == null) {
            throw new IllegalArgumentException(
                    "El archivo, gestores y barra de progreso son obligatorios."
            );
        }

        this.archivoCsv = archivoCsv;
        this.importador = importador;
        this.gestorPeliculas = gestorPeliculas;
        this.barraProgreso = barraProgreso;
    }

    /**
     * Importa el archivo en el hilo actual y envía las actualizaciones
     * de Swing al EDT.
     */
    @Override
    public void run() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                barraProgreso.setIndeterminate(false);
                barraProgreso.setMinimum(0);
                barraProgreso.setMaximum(1);
                barraProgreso.setValue(0);
                barraProgreso.setString("Preparando importación...");
                barraProgreso.setStringPainted(true);
            }
        });

        GestorCatalogoCSV.ProgresoImportacion progreso =
                new GestorCatalogoCSV.ProgresoImportacion() {
            @Override
            public void actualizar(final int procesadas, final int total) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        int maximo = Math.max(1, total);
                        barraProgreso.setMaximum(maximo);
                        barraProgreso.setValue(
                                Math.min(procesadas, maximo)
                        );
                        barraProgreso.setString(
                                "Importando " + procesadas + " de "
                                + total + " películas"
                        );
                    }
                });
            }
        };

        try {
            final int procesadas = importador.importarYActualizar(
                    archivoCsv,
                    gestorPeliculas,
                    progreso
            );

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    barraProgreso.setValue(barraProgreso.getMaximum());
                    barraProgreso.setString("Importación terminada");

                    JOptionPane.showMessageDialog(
                            null,
                            "Filas sincronizadas: " + procesadas,
                            "Importación completada",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            });
        } catch (final IOException excepcion) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    barraProgreso.setString("Error en la importación");

                    JOptionPane.showMessageDialog(
                            null,
                            excepcion.getMessage(),
                            "Error de importación",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            });
        }
    }
}
