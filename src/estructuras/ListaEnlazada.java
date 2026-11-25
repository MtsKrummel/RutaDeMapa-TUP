package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;

/**
 * Lista simplemente enlazada genérica: implementación PROPIA de la interfaz Lista&lt;T&gt; del kit
 * (extiende ListaBase, que aporta estaVacia, indiceDe, contiene y quitar).
 *
 * Guarda un puntero al primero y otro al último, así agregar al final cuesta O(1).
 * Acepta null como dato: el árbol lo usa para marcar los hijos vacíos al guardarse en pre-orden.
 *
 * Se redefinen iterator(), indiceDe() y quitar() para recorrer los nodos directamente: la versión de ListaBase
 * usa obtener(i), que en una lista enlazada es O(i) y haría O(n²) cada recorrido.
 *
 * Uso en el juego: lista de adyacencia del grafo, caminos (rutas), resultados de los recorridos
 * de árboles, sucesores de Markov, tokens del trie y avisos de los archivos.
 */
public class ListaEnlazada<T> extends ListaBase<T> {

    private static class Nodo<T> {
        private T dato;
        private Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamanio;

    // ------------------------------------------------------------------ operaciones de la interfaz del kit

    /** Agrega al final. O(1). */
    @Override
    public void agregar(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (primero == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        tamanio++;
    }

    /** Inserta en la posición indicada (0..tamanio). O(i). */
    @Override
    public void insertar(int indice, T elemento) {
        if (indice < 0 || indice > tamanio) {
            throw new IndexOutOfBoundsException("Índice " + indice + " fuera de rango (0.." + tamanio + ")");
        }
        if (indice == 0) {
            agregarAlInicio(elemento);
        } else if (indice == tamanio) {
            agregar(elemento);
        } else {
            Nodo<T> anterior = nodoEn(indice - 1);
            Nodo<T> nuevo = new Nodo<>(elemento);
            nuevo.siguiente = anterior.siguiente;
            anterior.siguiente = nuevo;
            tamanio++;
        }
    }

    /** Devuelve el elemento de la posición indicada. O(i). */
    @Override
    public T obtener(int indice) {
        validarIndice(indice);
        return nodoEn(indice).dato;
    }

    /** Quita y devuelve el elemento de la posición indicada. O(i). */
    @Override
    public T eliminar(int indice) {
        validarIndice(indice);
        T dato;
        if (indice == 0) {
            dato = primero.dato;
            primero = primero.siguiente;
            if (primero == null) {
                ultimo = null;
            }
        } else {
            Nodo<T> anterior = nodoEn(indice - 1);
            Nodo<T> borrado = anterior.siguiente;
            dato = borrado.dato;
            anterior.siguiente = borrado.siguiente;
            if (borrado == ultimo) {
                ultimo = anterior;
            }
        }
        tamanio--;
        return dato;
    }

    /** Posición de la primera aparición del dato (según equals), o -1. O(n). */
    @Override
    public int indiceDe(T elemento) {
        int indice = 0;
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            if (iguales(n.dato, elemento)) {
                return indice;
            }
            indice++;
        }
        return -1;
    }

    /** Quita la primera aparición del dato. O(n). */
    @Override
    public boolean quitar(T elemento) {
        int indice = indiceDe(elemento);
        if (indice < 0) {
            return false;
        }
        eliminar(indice);
        return true;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        primero = null;
        ultimo = null;
        tamanio = 0;
    }

    /** Recorrido con for-each en O(1) por paso (sigue los enlaces, no usa obtener(i)). */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = primero;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }

    // ------------------------------------------------------------------ operaciones extra propias

    /** Agrega al principio. O(1). */
    public void agregarAlInicio(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        nuevo.siguiente = primero;
        primero = nuevo;
        if (ultimo == null) {
            ultimo = nuevo;
        }
        tamanio++;
    }

    /** Reemplaza el elemento de la posición indicada. O(i). */
    public void reemplazar(int indice, T elemento) {
        validarIndice(indice);
        nodoEn(indice).dato = elemento;
    }

    public T primero() {
        if (primero == null) {
            throw new EstructuraVaciaException("La lista está vacía");
        }
        return primero.dato;
    }

    public T ultimo() {
        if (ultimo == null) {
            throw new EstructuraVaciaException("La lista está vacía");
        }
        return ultimo.dato;
    }

    /** Agrega al final todos los elementos de otra lista. O(m). */
    public void agregarTodos(Lista<T> otra) {
        for (T dato : otra) {
            agregar(dato);
        }
    }

    /** Copia superficial (los datos se comparten). O(n). */
    public ListaEnlazada<T> copia() {
        ListaEnlazada<T> nueva = new ListaEnlazada<>();
        nueva.agregarTodos(this);
        return nueva;
    }

    /**
     * Desordena la lista: saca elementos al azar y los vuelve a agregar. O(n²), pensado para listas chicas
     * (las tres rutas que se ofrecen al jugador).
     */
    public void mezclar(Random azar) {
        ListaEnlazada<T> aux = copia();
        vaciar();
        while (!aux.estaVacia()) {
            agregar(aux.eliminar(azar.nextInt(aux.tamanio())));
        }
    }

    /** Recorrido con el Iterador propio (equivalente a iterator(), con nombres en castellano). */
    public Iterador<T> iterador() {
        Iterator<T> it = iterator();
        return new Iterador<T>() {
            @Override
            public boolean hayMas() {
                return it.hasNext();
            }

            @Override
            public T siguiente() {
                if (!it.hasNext()) {
                    throw new EstructuraVaciaException("No quedan elementos por recorrer");
                }
                return it.next();
            }
        };
    }

    // ------------------------------------------------------------------ auxiliares

    private Nodo<T> nodoEn(int indice) {
        Nodo<T> actual = primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Índice " + indice + " fuera de rango (tamaño " + tamanio + ")");
        }
    }

    private static boolean iguales(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /** Dos listas son iguales si tienen los mismos elementos en el mismo orden. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof ListaEnlazada)) {
            return false;
        }
        ListaEnlazada<?> o = (ListaEnlazada<?>) otro;
        if (o.tamanio != tamanio) {
            return false;
        }
        Nodo<T> a = primero;
        Nodo<?> b = o.primero;
        while (a != null) {
            if (!iguales(a.dato, b.dato)) {
                return false;
            }
            a = a.siguiente;
            b = b.siguiente;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            h = 31 * h + (n.dato == null ? 0 : n.dato.hashCode());
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            sb.append(n.dato);
            if (n.siguiente != null) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }
}
