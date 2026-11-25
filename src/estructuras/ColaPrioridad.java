package estructuras;

/**
 * Cola de prioridad propia implementada como lista enlazada ORDENADA por prioridad ascendente
 * (el mínimo siempre está al frente). La usa Dijkstra para elegir el barrio más cercano.
 *
 * Costos: insertar O(n) (busca la posición), extraerMinimo O(1), estaVacia O(1).
 * Empates: un elemento nuevo con la misma prioridad queda DETRÁS de los existentes (FIFO).
 */
public class ColaPrioridad<T> {

    private static class Nodo<T> {
        private final T dato;
        private final double prioridad;
        private Nodo<T> siguiente;

        Nodo(T dato, double prioridad) {
            this.dato = dato;
            this.prioridad = prioridad;
        }
    }

    private Nodo<T> frente;
    private int tamanio;

    public void insertar(T dato, double prioridad) {
        Nodo<T> nuevo = new Nodo<>(dato, prioridad);
        if (frente == null || prioridad < frente.prioridad) {
            nuevo.siguiente = frente;
            frente = nuevo;
        } else {
            Nodo<T> actual = frente;
            while (actual.siguiente != null && actual.siguiente.prioridad <= prioridad) {
                actual = actual.siguiente;
            }
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamanio++;
    }

    public T extraerMinimo() {
        if (frente == null) {
            throw new EstructuraVaciaException("La cola de prioridad está vacía");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        tamanio--;
        return dato;
    }

    public double prioridadMinima() {
        if (frente == null) {
            throw new EstructuraVaciaException("La cola de prioridad está vacía");
        }
        return frente.prioridad;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamanio() {
        return tamanio;
    }
}
