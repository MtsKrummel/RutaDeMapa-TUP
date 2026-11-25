package estructuras;

/**
 * Cola genérica enlazada (FIFO): implementación PROPIA de la interfaz Cola&lt;T&gt; del kit.
 * Todas las operaciones son O(1).
 *
 * Uso en el juego:
 *  - BFS del grafo (ruta con menos calles) y recorrido por niveles del árbol de campaña.
 *  - Inserción por niveles en el árbol binario (primer hueco libre).
 *  - Simulación del viaje: los barrios que faltan visitar se encolan y el auto los va
 *    desencolando a medida que llega a cada uno (el primero que entra es el primero que se visita).
 */
public class ColaEnlazada<T> implements Cola<T> {

    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamanio;

    @Override
    public void encolar(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamanio++;
    }

    @Override
    public T desencolar() {
        if (frente == null) {
            throw new EstructuraVaciaException("No se puede desencolar: la cola está vacía");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    @Override
    public T frente() {
        if (frente == null) {
            throw new EstructuraVaciaException("La cola está vacía");
        }
        return frente.dato;
    }

    @Override
    public boolean estaVacia() {
        return frente == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        frente = null;
        fin = null;
        tamanio = 0;
    }
}
