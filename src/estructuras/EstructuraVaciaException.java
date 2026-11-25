package estructuras;

/** Se lanza al pedir un elemento a una estructura vacía (lista, pila, cola, árbol). */
public class EstructuraVaciaException extends RuntimeException {

    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }
}
