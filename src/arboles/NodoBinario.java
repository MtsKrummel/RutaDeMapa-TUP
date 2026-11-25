package arboles;

/**
 * Nodo de un árbol binario: un dato y dos hijos.
 * Los getters son públicos (el juego navega la campaña y dibuja el árbol),
 * pero solo las clases del paquete arboles pueden modificar la estructura.
 */
public class NodoBinario<T> {

    private T dato;
    private NodoBinario<T> izquierdo;
    private NodoBinario<T> derecho;

    NodoBinario(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public NodoBinario<T> getIzquierdo() {
        return izquierdo;
    }

    public NodoBinario<T> getDerecho() {
        return derecho;
    }

    public boolean esHoja() {
        return izquierdo == null && derecho == null;
    }

    void setDato(T dato) {
        this.dato = dato;
    }

    void setIzquierdo(NodoBinario<T> izquierdo) {
        this.izquierdo = izquierdo;
    }

    void setDerecho(NodoBinario<T> derecho) {
        this.derecho = derecho;
    }
}
