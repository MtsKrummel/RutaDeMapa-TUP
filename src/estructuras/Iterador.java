package estructuras;

/**
 * Recorre los elementos de una estructura propia sin exponer sus nodos.
 * Reemplaza a java.util.Iterator para no depender de java.util.
 */
public interface Iterador<T> {

    /** true si quedan elementos por visitar. */
    boolean hayMas();

    /** Devuelve el elemento actual y avanza. */
    T siguiente();
}
