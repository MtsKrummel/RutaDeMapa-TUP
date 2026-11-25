package arboles;

import estructuras.EstructuraVaciaException;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;

/**
 * Árbol binario de búsqueda genérico (Paso 2 de la Guía Nº 4, ampliado con eliminación).
 * Regla: para todo nodo, los menores van a la izquierda y los mayores a la derecha (según compareTo).
 *
 * Uso en el juego:
 *  - RANKING: ABB de Puntaje. El in-orden (iterativo, con Pila) da los puntajes de mejor a peor.
 *    Cuando hay más de 10, se ELIMINA el peor (el máximo según compareTo).
 *  - Tabla de transiciones de MARKOV: ABB de EntradaMarkov con clave = contexto.
 *
 * Valores repetidos: un dato igual (compareTo == 0) a uno existente NO se inserta; insertar devuelve false.
 * Costos: insertar, buscar y eliminar son O(h). h = O(log n) si está balanceado, O(n) si degenera.
 */
public class ArbolBinarioBusqueda<T extends Comparable<T>> {

    private NodoBinario<T> raiz;
    private int tamanio;

    public NodoBinario<T> getRaiz() {
        return raiz;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    /** Inserta respetando la regla del ABB. Devuelve false si ya había uno igual. */
    public boolean insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El ABB no admite datos nulos");
        }
        if (buscar(dato) != null) {
            return false;
        }
        raiz = insertar(raiz, dato);
        tamanio++;
        return true;
    }

    private NodoBinario<T> insertar(NodoBinario<T> nodo, T dato) {
        if (nodo == null) {
            return new NodoBinario<>(dato); // caso base: hueco donde va el nuevo
        }
        if (dato.compareTo(nodo.getDato()) < 0) {
            nodo.setIzquierdo(insertar(nodo.getIzquierdo(), dato));
        } else {
            nodo.setDerecho(insertar(nodo.getDerecho(), dato));
        }
        return nodo;
    }

    /**
     * Busca un elemento igual a la clave (compareTo == 0) y devuelve el que está guardado, o null.
     * Devolver el guardado permite usar una "clave de búsqueda" (ej.: EntradaMarkov solo con el contexto).
     */
    public T buscar(T clave) {
        return buscar(raiz, clave);
    }

    private T buscar(NodoBinario<T> nodo, T clave) {
        if (nodo == null) {
            return null; // caso base: no está
        }
        int cmp = clave.compareTo(nodo.getDato());
        if (cmp == 0) {
            return nodo.getDato(); // caso base: encontrado
        }
        return cmp < 0 ? buscar(nodo.getIzquierdo(), clave) : buscar(nodo.getDerecho(), clave);
    }

    public boolean contiene(T clave) {
        return buscar(clave) != null;
    }

    /** Elimina el elemento igual a la clave. Devuelve false si no estaba. */
    public boolean eliminar(T clave) {
        if (clave == null || buscar(clave) == null) {
            return false;
        }
        raiz = eliminar(raiz, clave);
        tamanio--;
        return true;
    }

    /*
     * Tres casos:
     *  1) Hoja: se reemplaza por null.
     *  2) Un solo hijo: se reemplaza por ese hijo.
     *  3) Dos hijos: se copia el sucesor in-orden (mínimo del subárbol derecho) y se lo elimina de ahí.
     */
    private NodoBinario<T> eliminar(NodoBinario<T> nodo, T clave) {
        if (nodo == null) {
            return null; // caso base
        }
        int cmp = clave.compareTo(nodo.getDato());
        if (cmp < 0) {
            nodo.setIzquierdo(eliminar(nodo.getIzquierdo(), clave));
        } else if (cmp > 0) {
            nodo.setDerecho(eliminar(nodo.getDerecho(), clave));
        } else {
            if (nodo.getIzquierdo() == null) {
                return nodo.getDerecho();
            }
            if (nodo.getDerecho() == null) {
                return nodo.getIzquierdo();
            }
            NodoBinario<T> sucesor = nodo.getDerecho();
            while (sucesor.getIzquierdo() != null) {
                sucesor = sucesor.getIzquierdo();
            }
            nodo.setDato(sucesor.getDato());
            nodo.setDerecho(eliminar(nodo.getDerecho(), sucesor.getDato()));
        }
        return nodo;
    }

    /** Menor elemento (el de más a la izquierda). O(h). */
    public T minimo() {
        if (raiz == null) {
            throw new EstructuraVaciaException("El ABB está vacío");
        }
        NodoBinario<T> actual = raiz;
        while (actual.getIzquierdo() != null) {
            actual = actual.getIzquierdo();
        }
        return actual.getDato();
    }

    /** Mayor elemento (el de más a la derecha). O(h). */
    public T maximo() {
        if (raiz == null) {
            throw new EstructuraVaciaException("El ABB está vacío");
        }
        NodoBinario<T> actual = raiz;
        while (actual.getDerecho() != null) {
            actual = actual.getDerecho();
        }
        return actual.getDato();
    }

    /** In-orden recursivo: devuelve los elementos ordenados de menor a mayor. O(n). */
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

    /**
     * In-orden ITERATIVO con la Pila propia (reemplaza la pila de llamadas de la recursión).
     * Se baja todo a la izquierda apilando; al desapilar se visita y se pasa al hijo derecho. O(n).
     */
    public ListaEnlazada<T> inOrdenIterativo() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        PilaEnlazada<NodoBinario<T>> pila = new PilaEnlazada<>();
        NodoBinario<T> actual = raiz;
        while (actual != null || !pila.estaVacia()) {
            while (actual != null) {
                pila.apilar(actual);
                actual = actual.getIzquierdo();
            }
            actual = pila.desapilar();
            resultado.agregar(actual.getDato());
            actual = actual.getDerecho();
        }
        return resultado;
    }

    /** Pre-orden: útil para guardar un ABB y reconstruirlo con la misma forma. */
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

    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoBinario<T> nodo) {
        if (nodo == null) {
            return 0; // caso base
        }
        return 1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho()));
    }
}
