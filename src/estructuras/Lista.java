package estructuras;

/*
 * Interfaz del KIT de la cátedra.
 * ARREGLO MÍNIMO: la versión publicada no compilaba porque ListaBase (@Override de contiene, quitar e iterator)
 * y motor.Mundo (for-each sobre una Lista) usan tres métodos que esta interfaz no declaraba.
 * Solo se agregaron "extends Iterable<T>", "contiene" y "quitar", sin cambiar nada más.
 */
public interface Lista<T> extends Iterable<T> {

    // Altas
    void agregar(T elemento);

    void insertar(int indice, T elemento);

    // Consultas
    T obtener(int indice);

    int indiceDe(T elemento);

    boolean contiene(T elemento);

    int tamanio();

    boolean estaVacia();

    // Bajas
    T eliminar(int indice);

    boolean quitar(T elemento);

    void vaciar();
}
