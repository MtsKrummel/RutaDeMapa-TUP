package tokens;

import estructuras.Iterador;
import estructuras.ListaEnlazada;

/**
 * Trie (árbol de prefijos) de caracteres. Cada arista es una letra; un camino desde la raíz es un prefijo.
 * Los hijos de cada nodo se guardan en una Lista propia (no hay HashMap).
 *
 * Uso en el juego: el jugador ESCRIBE a dónde quiere ir ("llevame al puerto viejo").
 *  - tokenizar(): separa la frase con COINCIDENCIA MÁS LARGA. Así "puerto viejo" gana sobre "puerto".
 *  - conPrefijo(): autocompletado mientras escribe (tecla Tab).
 *
 * Todo se guarda normalizado (minúsculas y sin tildes).
 * Costos (L = largo de la palabra, σ = hijos por nodo, como máximo el alfabeto):
 *  insertar / contiene: O(L·σ). tokenizar un texto de n letras: O(n·Lmax·σ) en el peor caso.
 */
public class Trie {

    private static class NodoTrie {
        private final char letra;
        private final ListaEnlazada<NodoTrie> hijos = new ListaEnlazada<>();
        private boolean finDePalabra;

        NodoTrie(char letra) {
            this.letra = letra;
        }

        NodoTrie hijo(char c) {
            Iterador<NodoTrie> it = hijos.iterador();
            while (it.hayMas()) {
                NodoTrie h = it.siguiente();
                if (h.letra == c) {
                    return h;
                }
            }
            return null;
        }

        NodoTrie obtenerOCrearHijo(char c) {
            NodoTrie h = hijo(c);
            if (h == null) {
                h = new NodoTrie(c);
                hijos.agregar(h);
            }
            return h;
        }
    }

    private final NodoTrie raiz = new NodoTrie('\0');
    private int cantidadPalabras;
    private int pasosUltimaTokenizacion;

    /** Inserta una palabra (o frase). Devuelve false si estaba vacía o ya existía. */
    public boolean insertar(String palabra) {
        String p = Normalizador.normalizar(palabra);
        if (p.isEmpty()) {
            return false;
        }
        NodoTrie actual = raiz;
        for (int i = 0; i < p.length(); i++) {
            actual = actual.obtenerOCrearHijo(p.charAt(i));
        }
        if (actual.finDePalabra) {
            return false;
        }
        actual.finDePalabra = true;
        cantidadPalabras++;
        return true;
    }

    /** Búsqueda exacta. */
    public boolean contiene(String palabra) {
        NodoTrie nodo = nodoDe(Normalizador.normalizar(palabra));
        return nodo != null && nodo.finDePalabra;
    }

    /** true si alguna palabra empieza con ese prefijo. */
    public boolean esPrefijo(String prefijo) {
        return nodoDe(Normalizador.normalizar(prefijo)) != null;
    }

    /** Todas las palabras que empiezan con el prefijo (búsqueda por prefijo). */
    public ListaEnlazada<String> conPrefijo(String prefijo) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        String p = Normalizador.normalizarLetras(prefijo);
        NodoTrie nodo = nodoDe(p);
        if (nodo != null) {
            recolectar(nodo, new StringBuilder(p), resultado);
        }
        return resultado;
    }

    private void recolectar(NodoTrie nodo, StringBuilder actual, ListaEnlazada<String> resultado) {
        if (nodo.finDePalabra) {
            resultado.agregar(actual.toString());
        }
        Iterador<NodoTrie> it = nodo.hijos.iterador();
        while (it.hayMas()) {
            NodoTrie h = it.siguiente();
            actual.append(h.letra);
            recolectar(h, actual, resultado);
            actual.deleteCharAt(actual.length() - 1);
        }
        // caso base implícito: nodo sin hijos
    }

    /**
     * Tokeniza por COINCIDENCIA MÁS LARGA.
     * En cada comienzo de palabra se baja por el trie todo lo posible y se recuerda el último fin de palabra
     * que coincide con un límite (espacio o fin de texto). Si no hubo coincidencia, la palabra entera
     * se devuelve como token NO reconocido y se sigue.
     */
    public ListaEnlazada<Token> tokenizar(String texto) {
        String t = Normalizador.normalizar(texto);
        ListaEnlazada<Token> tokens = new ListaEnlazada<>();
        pasosUltimaTokenizacion = 0;
        int i = 0;
        int n = t.length();
        while (i < n) {
            if (t.charAt(i) == ' ') {
                i++;
                continue;
            }
            NodoTrie nodo = raiz;
            int j = i;
            int finValido = -1;
            while (j < n) {
                pasosUltimaTokenizacion++;
                nodo = nodo.hijo(t.charAt(j));
                if (nodo == null) {
                    break;
                }
                j++;
                if (nodo.finDePalabra && (j == n || t.charAt(j) == ' ')) {
                    finValido = j;
                }
            }
            if (finValido > 0) {
                tokens.agregar(new Token(t.substring(i, finValido), true));
                i = finValido;
            } else {
                int k = i;
                while (k < n && t.charAt(k) != ' ') {
                    k++;
                }
                tokens.agregar(new Token(t.substring(i, k), false));
                i = k;
            }
        }
        return tokens;
    }

    /** Pasos (consultas de hijo) que hizo la última tokenización: sirve para mostrar el costo en pantalla. */
    public int getPasosUltimaTokenizacion() {
        return pasosUltimaTokenizacion;
    }

    public int cantidadPalabras() {
        return cantidadPalabras;
    }

    private NodoTrie nodoDe(String prefijo) {
        NodoTrie actual = raiz;
        for (int i = 0; i < prefijo.length() && actual != null; i++) {
            actual = actual.hijo(prefijo.charAt(i));
        }
        return actual;
    }
}
