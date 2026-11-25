package arboles;

import estructuras.ColaEnlazada;
import estructuras.Iterador;
import estructuras.ListaEnlazada;

/**
 * Árbol binario genérico SIN criterio de orden (Paso 1 de la Guía Nº 4, ampliado).
 *
 * Uso en el juego: árbol de CAMPAÑA. Cada nodo es una Etapa. Si el jugador acierta la ruta
 * avanza al hijo DERECHO (etapa más difícil); si falla, al IZQUIERDO (etapa más fácil).
 * La partida termina al jugar una hoja. Por eso la altura del árbol es la cantidad de rondas.
 *
 * Convenciones: árbol vacío tiene altura 0; un solo nodo tiene altura 1.
 * Todos los métodos recursivos tienen el caso base explícito (nodo == null).
 */
public class ArbolBinario<T> {

    private NodoBinario<T> raiz;

    public NodoBinario<T> getRaiz() {
        return raiz;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    /**
     * Inserta por niveles: ocupa el primer hueco libre (izquierdo antes que derecho), usando la Cola propia.
     * Así se arma un árbol completo. O(n).
     */
    public void insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El árbol no admite datos nulos");
        }
        NodoBinario<T> nuevo = new NodoBinario<>(dato);
        if (raiz == null) {
            raiz = nuevo;
            return;
        }
        ColaEnlazada<NodoBinario<T>> cola = new ColaEnlazada<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoBinario<T> actual = cola.desencolar();
            if (actual.getIzquierdo() == null) {
                actual.setIzquierdo(nuevo);
                return;
            }
            cola.encolar(actual.getIzquierdo());
            if (actual.getDerecho() == null) {
                actual.setDerecho(nuevo);
                return;
            }
            cola.encolar(actual.getDerecho());
        }
    }

    /** Busca un dato (por equals) recorriendo todo el árbol. O(n): no hay orden que permita descartar ramas. */
    public boolean buscar(T dato) {
        return buscar(raiz, dato);
    }

    private boolean buscar(NodoBinario<T> nodo, T dato) {
        if (nodo == null) {
            return false; // caso base: rama vacía
        }
        if (nodo.getDato().equals(dato)) {
            return true;
        }
        return buscar(nodo.getIzquierdo(), dato) || buscar(nodo.getDerecho(), dato);
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoBinario<T> nodo) {
        if (nodo == null) {
            return 0; // caso base
        }
        return 1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho()));
    }

    public int cantidadNodos() {
        return cantidadNodos(raiz);
    }

    private int cantidadNodos(NodoBinario<T> nodo) {
        if (nodo == null) {
            return 0; // caso base
        }
        return 1 + cantidadNodos(nodo.getIzquierdo()) + cantidadNodos(nodo.getDerecho());
    }

    public int cantidadHojas() {
        return cantidadHojas(raiz);
    }

    private int cantidadHojas(NodoBinario<T> nodo) {
        if (nodo == null) {
            return 0; // caso base 1: rama vacía
        }
        if (nodo.esHoja()) {
            return 1; // caso base 2: hoja
        }
        return cantidadHojas(nodo.getIzquierdo()) + cantidadHojas(nodo.getDerecho());
    }

    /** Raíz → izquierdo → derecho. */
    public ListaEnlazada<T> preOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        preOrden(raiz, resultado);
        return resultado;
    }

    private void preOrden(NodoBinario<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return; // caso base
        }
        resultado.agregar(nodo.getDato());
        preOrden(nodo.getIzquierdo(), resultado);
        preOrden(nodo.getDerecho(), resultado);
    }

    /** Izquierdo → raíz → derecho. */
    public ListaEnlazada<T> inOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        inOrden(raiz, resultado);
        return resultado;
    }

    private void inOrden(NodoBinario<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return; // caso base
        }
        inOrden(nodo.getIzquierdo(), resultado);
        resultado.agregar(nodo.getDato());
        inOrden(nodo.getDerecho(), resultado);
    }

    /** Izquierdo → derecho → raíz. */
    public ListaEnlazada<T> postOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        postOrden(raiz, resultado);
        return resultado;
    }

    private void postOrden(NodoBinario<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return; // caso base
        }
        postOrden(nodo.getIzquierdo(), resultado);
        postOrden(nodo.getDerecho(), resultado);
        resultado.agregar(nodo.getDato());
    }

    /** Por niveles (BFS del árbol), con la Cola propia. No es recursivo. */
    public ListaEnlazada<T> porNiveles() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        if (raiz == null) {
            return resultado;
        }
        ColaEnlazada<NodoBinario<T>> cola = new ColaEnlazada<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoBinario<T> actual = cola.desencolar();
            resultado.agregar(actual.getDato());
            if (actual.getIzquierdo() != null) {
                cola.encolar(actual.getIzquierdo());
            }
            if (actual.getDerecho() != null) {
                cola.encolar(actual.getDerecho());
            }
        }
        return resultado;
    }

    /**
     * Pre-orden incluyendo un null por cada hijo vacío. Con esos null marcados el pre-orden
     * alcanza para reconstruir la FORMA exacta del árbol (lo usa persistencia.ArchivoCampania).
     */
    public ListaEnlazada<T> preOrdenConNulos() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        preOrdenConNulos(raiz, resultado);
        return resultado;
    }

    private void preOrdenConNulos(NodoBinario<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            resultado.agregar(null); // caso base: se anota el hueco
            return;
        }
        resultado.agregar(nodo.getDato());
        preOrdenConNulos(nodo.getIzquierdo(), resultado);
        preOrdenConNulos(nodo.getDerecho(), resultado);
    }

    /**
     * Reconstruye un árbol a partir de su pre-orden con nulos (inversa de preOrdenConNulos). O(n).
     *
     * @throws IllegalArgumentException si la secuencia está incompleta o le sobran elementos.
     */
    public static <T> ArbolBinario<T> desdePreOrden(ListaEnlazada<T> preOrdenConNulos) {
        ArbolBinario<T> arbol = new ArbolBinario<>();
        Iterador<T> it = preOrdenConNulos.iterador();
        arbol.raiz = construir(it);
        if (it.hayMas()) {
            throw new IllegalArgumentException("Al pre-orden le sobran elementos: la forma del árbol no cierra");
        }
        return arbol;
    }

    private static <T> NodoBinario<T> construir(Iterador<T> it) {
        if (!it.hayMas()) {
            throw new IllegalArgumentException("Pre-orden incompleto: faltan hijos por describir");
        }
        T dato = it.siguiente();
        if (dato == null) {
            return null; // caso base: hueco
        }
        NodoBinario<T> nodo = new NodoBinario<>(dato);
        nodo.setIzquierdo(construir(it));
        nodo.setDerecho(construir(it));
        return nodo;
    }
}
