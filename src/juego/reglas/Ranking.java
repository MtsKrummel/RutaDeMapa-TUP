package juego.reglas;

import arboles.ArbolBinarioBusqueda;
import estructuras.ListaEnlazada;

/**
 * Ranking de los mejores puntajes sobre un ABB de Puntaje.
 * Como Puntaje se ordena de mejor a peor, el MÁXIMO del ABB es el PEOR puntaje:
 * cuando se supera la capacidad, se elimina ese nodo (ejercita la eliminación del ABB).
 */
public class Ranking {

    public static final int CAPACIDAD_POR_DEFECTO = 10;

    private final ArbolBinarioBusqueda<Puntaje> arbol = new ArbolBinarioBusqueda<>();
    private final int capacidad;

    public Ranking() {
        this(CAPACIDAD_POR_DEFECTO);
    }

    public Ranking(int capacidad) {
        if (capacidad < 1) {
            throw new IllegalArgumentException("La capacidad del ranking debe ser al menos 1");
        }
        this.capacidad = capacidad;
    }

    /** Agrega un puntaje. Devuelve true si quedó dentro del ranking. */
    public boolean agregar(Puntaje puntaje) {
        boolean insertado = arbol.insertar(puntaje);
        while (arbol.tamanio() > capacidad) {
            arbol.eliminar(arbol.maximo());
        }
        return insertado && arbol.contiene(puntaje);
    }

    /** Los puntajes de mejor a peor (in-orden iterativo con Pila). */
    public ListaEnlazada<Puntaje> mejores() {
        return arbol.inOrdenIterativo();
    }

    /** Posición 1..n de un puntaje, o -1 si no está. */
    public int posicionDe(Puntaje puntaje) {
        int i = mejores().indiceDe(puntaje);
        return i < 0 ? -1 : i + 1;
    }

    public int tamanio() {
        return arbol.tamanio();
    }

    public int alturaArbol() {
        return arbol.altura();
    }

    public int getCapacidad() {
        return capacidad;
    }
}
