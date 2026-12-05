/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.hilos;

/**
 *Ejecuta una tarea periódica en segundo plano y permite pausarla,
 * reanudarla o solicitar su detención de forma segura.
 * @author Alex Pyve
 */
public class HiloAutoGuardadoYMonitor extends Thread  {
    
    /** Monitor dedicado a la pausa, reanudación y detención. */
    private final Object monitor;

    /** Tarea periódica que se ejecutará. */
    private final Runnable tarea;

    /** Intervalo entre ejecuciones, expresado en milisegundos. */
    private final long intervaloMillis;

    /** Indica si el hilo debe seguir ejecutándose. */
    private volatile boolean activo;

    /** Indica si el hilo está en pausa. */
    private volatile boolean pausado;

    /** Mensaje de la última excepción ocurrida durante la tarea. */
    private volatile String ultimoError;

    /**
     * Crea un hilo que ejecuta una tarea con el intervalo indicado.
     *
     * @param tarea trabajo que se ejecutará en cada ciclo
     * @param intervaloMillis tiempo entre ejecuciones, en milisegundos
     * @throws IllegalArgumentException si la tarea es null o el intervalo
     *         no es positivo
     */
    public HiloAutoGuardadoYMonitor(
            Runnable tarea,
            long intervaloMillis
    ) {
        if (tarea == null) {
            throw new IllegalArgumentException(
                    "La tarea periódica no puede ser null."
            );
        }
        if (intervaloMillis <= 0) {
            throw new IllegalArgumentException(
                    "El intervalo debe ser mayor que cero."
            );
        }

        this.tarea = tarea;
        this.intervaloMillis = intervaloMillis;
        this.monitor = new Object();
        this.activo = true;
        this.pausado = false;
        this.ultimoError = null;

        setName("RottenPeach-HiloMonitor");
        setDaemon(true);
    }

    /**
     * Solicita pausar el hilo al terminar la tarea que esté ejecutándose.
     */
    public void pausar() {
        synchronized (monitor) {
            pausado = true;
            monitor.notifyAll();
        }
    }

    /**
     * Reanuda un hilo previamente pausado.
     */
    public void reanudarHilo() {
        synchronized (monitor) {
            pausado = false;
            monitor.notifyAll();
        }
    }

    /**
     * Solicita la detención segura del hilo.
     */
    public void detenerHilo() {
        synchronized (monitor) {
            activo = false;
            pausado = false;
            monitor.notifyAll();
        }
    }

    /**
     * Indica si el hilo tiene permitido seguir ejecutándose.
     *
     * @return {@code true} si no se ha solicitado detenerlo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Indica si el hilo se encuentra en pausa.
     *
     * @return {@code true} si está pausado
     */
    public boolean isPausado() {
        return pausado;
    }

    /**
     * Obtiene el mensaje de la última excepción ocurrida en la tarea.
     *
     * @return mensaje del error, o {@code null} si la última ejecución
     *         terminó correctamente
     */
    public String getUltimoError() {
        return ultimoError;
    }

    /**
     * Ejecuta la tarea periódicamente hasta que se solicite la detención.
     */
    @Override
    public void run() {
        while (activo) {
            synchronized (monitor) {
                while (pausado && activo) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException excepcion) {
                        Thread.currentThread().interrupt();
                        detenerHilo();
                        return;
                    }
                }
            }

            if (!activo) {
                break;
            }

            try {
                tarea.run();
                ultimoError = null;
            } catch (RuntimeException excepcion) {
                ultimoError = excepcion.getMessage();

                if (ultimoError == null || ultimoError.trim().isEmpty()) {
                    ultimoError = excepcion.getClass().getSimpleName();
                }
            }

            synchronized (monitor) {
                if (activo && !pausado) {
                    try {
                        monitor.wait(intervaloMillis);
                    } catch (InterruptedException excepcion) {
                        Thread.currentThread().interrupt();
                        detenerHilo();
                        return;
                    }
                }
            }
        }
    }
}
