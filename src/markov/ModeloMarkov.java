package markov;

import arboles.ArbolBinarioBusqueda;
import estructuras.Iterador;
import estructuras.ListaEnlazada;

import java.util.Random;

/**
 * Modelo de Markov de ORDEN k (parametrizable, 1 a 6) POR CARACTERES.
 * Se entrena con un corpus de nombres de ciudades (datos/corpus_ciudades.txt) y genera
 * nombres nuevos: el nombre de la ciudad mágica de cada partida y el nombre de cada ruta ofrecida.
 *
 * Tabla de transiciones: ABB propio con clave = contexto (String) y valor = lista de sucesores.
 * Se guardan los contextos de TODOS los órdenes 1..k, para poder retroceder si falta uno.
 *
 * Marcas: cada nombre se entrena como "^^^nombre$" (k veces '^' al inicio, '$' al final).
 *
 * Control de calidad (estado sin sucesores):
 *  1) Retroceso de contexto: si el contexto de largo k no existe, se prueba con k-1, k-2... hasta 1.
 *  2) Si ni el de largo 1 existe, se fuerza el token de fin '$'.
 *  3) Si el nombre quedó más corto que LARGO_MINIMO se REINICIA (hasta MAX_INTENTOS veces).
 *  4) Si llega a LARGO_MAXIMO sin fin, se corta y se marca como "cortado".
 *  5) Si el modelo no tiene datos, devuelve un nombre de respaldo y lo marca.
 * Nunca devuelve una cadena vacía, y cada caso queda anotado en ResultadoGeneracion.
 */
public class ModeloMarkov {

    public static final char INICIO = '^';
    public static final char FIN = '$';
    public static final int ORDEN_MINIMO = 1;
    public static final int ORDEN_MAXIMO = 6;
    public static final int LARGO_MINIMO = 4;
    public static final int LARGO_MAXIMO = 14;
    public static final int MAX_INTENTOS = 20;
    public static final String NOMBRE_RESPALDO = "Villa Sin Nombre";

    private final int orden;
    private final ArbolBinarioBusqueda<EntradaMarkov> tabla = new ArbolBinarioBusqueda<>();
    private int nombresEntrenados;

    public ModeloMarkov(int orden) {
        if (orden < ORDEN_MINIMO || orden > ORDEN_MAXIMO) {
            throw new IllegalArgumentException("El orden debe estar entre " + ORDEN_MINIMO + " y " + ORDEN_MAXIMO);
        }
        this.orden = orden;
    }

    public int getOrden() {
        return orden;
    }

    public int getNombresEntrenados() {
        return nombresEntrenados;
    }

    /** Cantidad de contextos distintos (nodos del ABB). */
    public int cantidadContextos() {
        return tabla.tamanio();
    }

    public int alturaTabla() {
        return tabla.altura();
    }

    /** Entrena con todos los nombres del corpus. O(N · L · k · h). */
    public void entrenar(ListaEnlazada<String> corpus) {
        Iterador<String> it = corpus.iterador();
        while (it.hayMas()) {
            entrenarNombre(it.siguiente());
        }
    }

    /** Entrena con un nombre. Se ignoran los caracteres que no son letras ni espacios. */
    public void entrenarNombre(String nombre) {
        String limpio = limpiar(nombre);
        if (limpio.isEmpty()) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < orden; i++) {
            sb.append(INICIO);
        }
        String marcado = sb.append(limpio).append(FIN).toString();
        for (int p = orden; p < marcado.length(); p++) {
            char siguiente = marcado.charAt(p);
            for (int largo = 1; largo <= orden; largo++) {
                String contexto = marcado.substring(p - largo, p);
                EntradaMarkov entrada = tabla.buscar(new EntradaMarkov(contexto));
                if (entrada == null) {
                    entrada = new EntradaMarkov(contexto);
                    tabla.insertar(entrada);
                }
                entrada.agregarSucesor(siguiente);
            }
        }
        nombresEntrenados++;
    }

    /** Genera un nombre nuevo aplicando el control de calidad descrito arriba. */
    public ResultadoGeneracion generar(Random azar) {
        if (tabla.estaVacio()) {
            return new ResultadoGeneracion(NOMBRE_RESPALDO, 0, 0, false, true);
        }
        int retrocesos = 0;
        int reinicios = 0;
        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            StringBuilder nombre = new StringBuilder();
            StringBuilder contexto = new StringBuilder();
            for (int i = 0; i < orden; i++) {
                contexto.append(INICIO);
            }
            boolean cortado = false;
            while (true) {
                char c = FIN;
                for (int largo = orden; largo >= 1; largo--) {
                    EntradaMarkov e = tabla.buscar(new EntradaMarkov(contexto.substring(contexto.length() - largo)));
                    if (e != null && e.cantidadSucesores() > 0) {
                        c = e.elegir(azar);
                        break;
                    }
                    retrocesos++; // no había sucesores con este largo: se prueba con uno más corto
                }
                if (c == FIN) {
                    break;
                }
                nombre.append(c);
                contexto.append(c);
                contexto.deleteCharAt(0);
                if (nombre.length() >= LARGO_MAXIMO) {
                    cortado = true;
                    break;
                }
            }
            String texto = nombre.toString().trim();
            if (texto.length() >= LARGO_MINIMO) {
                return new ResultadoGeneracion(capitalizar(texto), retrocesos, reinicios, cortado, false);
            }
            reinicios++;
        }
        return new ResultadoGeneracion(NOMBRE_RESPALDO, retrocesos, reinicios, false, true);
    }

    private static String limpiar(String nombre) {
        if (nombre == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String minus = nombre.trim().toLowerCase();
        for (int i = 0; i < minus.length(); i++) {
            char c = minus.charAt(i);
            if (Character.isLetter(c) || c == ' ') {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private static String capitalizar(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        boolean mayuscula = true;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            sb.append(mayuscula ? Character.toUpperCase(c) : c);
            mayuscula = c == ' ';
        }
        return sb.toString();
    }
}
