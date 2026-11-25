package estructuras;

/**
 * Pila genérica enlazada (LIFO): implementación PROPIA de la interfaz Pila&lt;T&gt; del kit.
 * Todas las operaciones son O(1).
 *
 * Uso en el juego:
 *  - Reconstruir el camino de Dijkstra y de BFS: se apilan los predecesores desde el destino
 *    hacia el origen y al desapilar quedan en el orden correcto (origen → destino).
 *  - Recorrido in-orden iterativo del ABB del ranking (pantalla de ranking y archivo ranking.txt).
 *  - Camino parcial de la búsqueda en profundidad aleatoria (ruta de desvío), con retroceso.
 */
public class PilaEnlazada<T> implements Pila<T> {

    private static class Nodo<T> {
        private final T dato;
        private final Nodo<T> debajo;

        Nodo(T dato, Nodo<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo<T> tope;
    private int tamanio;

    @Override
    public void apilar(T elemento) {
        tope = new Nodo<>(elemento, tope);
        tamanio++;
    }

    @Override
    public T desapilar() {
        if (tope == null) {
            throw new EstructuraVaciaException("No se puede desapilar: la pila está vacía");
        }
        T dato = tope.dato;
        tope = tope.debajo;
        tamanio--;
        return dato;
    }

    @Override
    public T tope() {
        if (tope == null) {
            throw new EstructuraVaciaException("La pila está vacía");
        }
        return tope.dato;
    }

    @Override
    public boolean estaVacia() {
        return tope == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        tope = null;
        tamanio = 0;
    }
}
