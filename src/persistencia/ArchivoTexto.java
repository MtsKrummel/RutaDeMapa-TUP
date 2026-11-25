package persistencia;

import estructuras.Iterador;
import estructuras.ListaEnlazada;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * Clase ABSTRACTA de persistencia (patrón Template Method). Resuelve lo común a los cuatro archivos:
 *  - Lectura y escritura con java.io y try-with-resources, en UTF-8.
 *  - Si el archivo NO EXISTE: arranca con los datos iniciales, lo avisa y crea el archivo.
 *  - Si una línea está DAÑADA: la informa (archivo y número de línea) y sigue con las demás.
 *  - Antes de sobrescribir, hace una COPIA DE SEGURIDAD (archivo.txt.bak).
 *  - Las líneas que empiezan con "//" son comentarios (documentan el formato dentro del propio archivo).
 * Cada subclase decide solo el formato de SUS líneas.
 *
 * @param <D> tipo de dato que se guarda (grafo, árbol, ranking, corpus).
 */
public abstract class ArchivoTexto<D> {

    public static final String COMENTARIO = "//";
    public static final String CODIFICACION = "UTF-8";

    private final String ruta;
    private final ListaEnlazada<String> avisos = new ListaEnlazada<>();

    protected ArchivoTexto(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser vacía");
        }
        this.ruta = ruta;
    }

    public String getRuta() {
        return ruta;
    }

    /** Avisos de la última carga o guardado (archivo ausente, líneas dañadas, errores de E/S). */
    public ListaEnlazada<String> getAvisos() {
        return avisos.copia();
    }

    protected void avisar(String mensaje) {
        avisos.agregar(new File(ruta).getName() + ": " + mensaje);
    }

    /** Carga el archivo. Nunca falla: ante cualquier problema devuelve datos iniciales y lo avisa. */
    public D cargar() {
        avisos.vaciar();
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            avisar("no existe, se usan los datos iniciales y se crea de nuevo");
            D iniciales = datosIniciales();
            guardar(iniciales);
            return iniciales;
        }
        D datos = crearVacio();
        int numero = 0;
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), CODIFICACION))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numero++;
                linea = linea.trim();
                if (numero == 1 && !linea.isEmpty() && linea.charAt(0) == '﻿') {
                    linea = linea.substring(1); // marca BOM que agregan algunos editores
                }
                if (linea.isEmpty() || linea.startsWith(COMENTARIO)) {
                    continue;
                }
                try {
                    procesarLinea(linea, datos);
                } catch (LineaDanadaException | RuntimeException e) {
                    lineaDanada(numero, linea, datos, e.getMessage());
                }
            }
        } catch (IOException e) {
            avisar("no se pudo leer (" + e.getMessage() + "), se usan los datos iniciales");
            return datosIniciales();
        }
        try {
            datos = finalizarCarga(datos);
        } catch (LineaDanadaException e) {
            avisar(e.getMessage() + " → se usan los datos iniciales");
            return datosIniciales();
        }
        if (!esValido(datos)) {
            avisar("no tiene datos suficientes, se usan los datos iniciales");
            return datosIniciales();
        }
        return datos;
    }

    /** Guarda los datos (con copia de seguridad previa). Devuelve false si falló. */
    public boolean guardar(D datos) {
        File archivo = new File(ruta);
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            avisar("no se pudo crear la carpeta " + carpeta.getPath());
            return false;
        }
        if (archivo.exists() && !copiaDeSeguridad(archivo)) {
            avisar("no se pudo hacer la copia de seguridad; no se sobrescribe");
            return false;
        }
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), CODIFICACION))) {
            Iterador<String> enc = encabezado().iterador();
            while (enc.hayMas()) {
                escritor.write(COMENTARIO + " " + enc.siguiente());
                escritor.newLine();
            }
            Iterador<String> it = aLineas(datos).iterador();
            while (it.hayMas()) {
                escritor.write(it.siguiente());
                escritor.newLine();
            }
            return true;
        } catch (IOException e) {
            avisar("no se pudo guardar (" + e.getMessage() + ")");
            return false;
        }
    }

    /** Copia el archivo actual a ruta + ".bak", línea por línea. */
    private boolean copiaDeSeguridad(File archivo) {
        File copia = new File(archivo.getPath() + ".bak");
        try (BufferedReader lector = new BufferedReader(
                     new InputStreamReader(new FileInputStream(archivo), CODIFICACION));
             BufferedWriter escritor = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(copia), CODIFICACION))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                escritor.write(linea);
                escritor.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Qué hacer con una línea dañada. Por defecto: avisar y seguir. */
    protected void lineaDanada(int numero, String linea, D datos, String motivo) {
        avisar("línea " + numero + " dañada (" + motivo + "), se ignora");
    }

    /** Convierte un texto a entero o lanza LineaDanadaException con un mensaje claro. */
    protected static int entero(String texto, String campo) throws LineaDanadaException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new LineaDanadaException(campo + " no es un número: \"" + texto.trim() + "\"");
        }
    }

    protected static double decimal(String texto, String campo) throws LineaDanadaException {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new LineaDanadaException(campo + " no es un número: \"" + texto.trim() + "\"");
        }
    }

    /** Escribe 4.0 como "4" y 4.5 como "4.5". */
    protected static String numero(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }

    // ------------------------------------------------------------------ pasos que define cada subclase

    /** Estructura vacía donde se van agregando las líneas leídas. */
    protected abstract D crearVacio();

    /** Interpreta una línea (que no es comentario ni está vacía) y la agrega a los datos. */
    protected abstract void procesarLinea(String linea, D datos) throws LineaDanadaException;

    /** Último paso de la carga (por ejemplo, armar el árbol). Por defecto no hace nada. */
    protected D finalizarCarga(D datos) throws LineaDanadaException {
        return datos;
    }

    /** ¿Alcanza lo leído para jugar? */
    protected abstract boolean esValido(D datos);

    protected abstract D datosIniciales();

    /** Líneas de comentario que documentan el formato (se escriben al principio del archivo). */
    protected abstract ListaEnlazada<String> encabezado();

    /** Una línea de texto por cada elemento a guardar. */
    protected abstract ListaEnlazada<String> aLineas(D datos);
}
