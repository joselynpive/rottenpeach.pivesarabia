/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.persistencia;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 *Administra los archivos y carpetas de datos de Rotten Peach.
 * @author Alex Pyve
 */
public class GestorArchivos {
  
    /** Carpeta raíz de datos. */
    private final Path raiz;

    /**
     * Crea el gestor y prepara la estructura de carpetas de la aplicación.
     *
     * @param carpetaRaiz ubicación de RottenPeachData
     * @throws IOException si no se pueden crear las carpetas
     * @throws IllegalArgumentException si la ruta es null
     */
    public GestorArchivos(File carpetaRaiz) throws IOException {
        if (carpetaRaiz == null) {
            throw new IllegalArgumentException(
                    "La carpeta raíz no puede ser null."
            );
        }

        raiz = carpetaRaiz.toPath().toAbsolutePath().normalize();
        Files.createDirectories(raiz);
        Files.createDirectories(raiz.resolve("respaldos"));
        Files.createDirectories(raiz.resolve("reportes"));
        Files.createDirectories(raiz.resolve("importaciones"));
    }

    /**
     * Obtiene la carpeta raíz administrada.
     *
     * @return carpeta raíz normalizada
     */
    public File getCarpetaRaiz() {
        return raiz.toFile();
    }

    /**
     * Crea una carpeta dentro de la raíz de datos.
     *
     * @param rutaRelativa ruta relativa de la nueva carpeta
     * @return carpeta creada o existente
     * @throws IOException si no se puede crear la carpeta
     * @throws IllegalArgumentException si la ruta está vacía o sale de la raíz
     */
    public synchronized File crearCarpeta(String rutaRelativa)
            throws IOException {
        Path destino = resolverDentroDeRaiz(rutaRelativa);
        Files.createDirectories(destino);
        return destino.toFile();
    }

    /**
     * Copia un archivo a una ruta dentro de la raíz de datos.
     *
     * @param origen archivo que se va a copiar
     * @param rutaRelativaDestino ubicación destino relativa a la raíz
     * @return archivo copiado
     * @throws IOException si el origen no existe, el destino ya existe
     *         o falla la copia
     * @throws IllegalArgumentException si algún argumento no es válido
     */
    public synchronized File copiarArchivo(
            File origen,
            String rutaRelativaDestino
    ) throws IOException {
        if (origen == null || !origen.isFile()) {
            throw new IllegalArgumentException(
                    "El origen debe ser un archivo existente."
            );
        }

        Path destino = resolverDentroDeRaiz(rutaRelativaDestino);

        if (!Files.isDirectory(destino.getParent())) {
            throw new IOException(
                    "La carpeta destino no existe. Créala primero."
            );
        }

        Files.copy(origen.toPath(), destino);
        return destino.toFile();
    }

    /**
     * Mueve o renombra un archivo dentro de la raíz de datos.
     *
     * @param rutaRelativaOrigen ubicación actual relativa a la raíz
     * @param rutaRelativaDestino nueva ubicación relativa a la raíz
     * @return archivo en su nueva ubicación
     * @throws IOException si el origen no existe, el destino ya existe
     *         o falla el movimiento
     * @throws IllegalArgumentException si alguna ruta está vacía o fuera
     *         de la raíz
     */
    public synchronized File moverArchivo(
            String rutaRelativaOrigen,
            String rutaRelativaDestino
    ) throws IOException {
        Path origen = resolverDentroDeRaiz(rutaRelativaOrigen);
        Path destino = resolverDentroDeRaiz(rutaRelativaDestino);

        if (!Files.exists(origen)) {
            throw new IOException("No existe el archivo o carpeta de origen.");
        }
        if (!Files.isDirectory(destino.getParent())) {
            throw new IOException(
                    "La carpeta destino no existe. Créala primero."
            );
        }

        Files.move(origen, destino);
        return destino.toFile();
    }

    /**
     * Elimina un archivo o una carpeta vacía dentro de la raíz.
     *
     * @param rutaRelativa ruta del elemento que se quiere eliminar
     * @throws IOException si el elemento no existe o una carpeta no está vacía
     * @throws IllegalArgumentException si la ruta es inválida o corresponde
     *         a la raíz
     */
    public synchronized void eliminar(String rutaRelativa)
            throws IOException {
        Path destino = resolverDentroDeRaiz(rutaRelativa);

        if (destino.equals(raiz)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la carpeta raíz de datos."
            );
        }
        if (!Files.exists(destino)) {
            throw new IOException("El archivo o carpeta no existe.");
        }

        Files.delete(destino);
    }

    /**
     * Lista el contenido inmediato de una carpeta administrada.
     *
     * @param rutaRelativa ruta relativa de la carpeta; use una cadena vacía
     *                     para listar la raíz
     * @return lista de archivos y carpetas
     * @throws IOException si la ruta no es una carpeta o no se puede listar
     * @throws IllegalArgumentException si la ruta sale de la raíz
     */
    public synchronized List<File> listar(String rutaRelativa)
            throws IOException {
        Path carpeta = rutaRelativa == null || rutaRelativa.trim().isEmpty()
                ? raiz
                : resolverDentroDeRaiz(rutaRelativa);

        if (!Files.isDirectory(carpeta)) {
            throw new IOException("La ruta indicada no es una carpeta.");
        }

        File[] elementos = carpeta.toFile().listFiles();
        if (elementos == null) {
            throw new IOException(
                    "No se pudo leer el contenido de la carpeta."
            );
        }

        List<File> resultado = new ArrayList<File>();

        for (File elemento : elementos) {
            resultado.add(elemento);
        }

        return resultado;
    }

    /**
     * Resuelve una ruta relativa y comprueba que permanezca dentro de la raíz.
     *
     * @param rutaRelativa ruta por resolver
     * @return ruta normalizada dentro de la carpeta raíz
     * @throws IllegalArgumentException si la ruta es null, vacía o externa
     */
    private Path resolverDentroDeRaiz(String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La ruta relativa es obligatoria."
            );
        }

        Path destino = raiz.resolve(rutaRelativa).normalize();

        if (!destino.startsWith(raiz) || destino.equals(raiz)) {
            throw new IllegalArgumentException(
                    "La operación debe permanecer dentro de RottenPeachData."
            );
        }

        return destino;
    }  
}
