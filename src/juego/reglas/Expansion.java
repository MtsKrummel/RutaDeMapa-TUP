package juego.reglas;

import estructuras.ColaEnlazada;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;

/**
 * Cómo creció el mapa al pasar de fase: los lugares NUEVOS ordenados en CAPAS con un BFS de varios orígenes.
 *
 *  - Capa 0: los lugares nuevos que tienen una calle directa a un lugar viejo.
 *  - Capa 1: los nuevos que están a una calle de la capa 0, y así sucesivamente.
 *
 * Es el mismo BFS de siempre, pero arranca con TODOS los lugares viejos en la cola a la vez. La pantalla usa las capas
 * para la animación: primero aparecen los vecinos del mapa viejo, después los vecinos de los vecinos.
 */
public class Expansion {

    private final int faseAnterior;
    private final int faseNueva;
    private final ListaEnlazada<ListaEnlazada<Barrio>> capas = new ListaEnlazada<>();
    private int cantidadNuevos;

    private Expansion(int faseAnterior, int faseNueva) {
        this.faseAnterior = faseAnterior;
        this.faseNueva = faseNueva;
    }

    /**
     * @param nuevo  el mapa ya agrandado
     * @param viejos los lugares que ya estaban antes de crecer
     */
    public static Expansion calcular(Grafo<Barrio> nuevo, ListaEnlazada<Barrio> viejos, int faseAnterior, int faseNueva) {
        Expansion e = new Expansion(faseAnterior, faseNueva);
        ListaEnlazada<Barrio> visitados = viejos.copia();
        // En la cola van pares (lugar, número de capa); los viejos entran con capa -1
        ColaEnlazada<Barrio> cola = new ColaEnlazada<>();
        ColaEnlazada<Integer> capaEnCola = new ColaEnlazada<>();
        Iterador<Barrio> iv = viejos.iterador();
        while (iv.hayMas()) {
            cola.encolar(iv.siguiente());
            capaEnCola.encolar(-1);
        }
        while (!cola.estaVacia()) {
            Barrio actual = cola.desencolar();
            int capa = capaEnCola.desencolar();
            Iterador<Arista<Barrio>> ia = nuevo.aristasDe(actual).iterador();
            while (ia.hayMas()) {
                Barrio vecino = ia.siguiente().getDestino();
                if (!visitados.contiene(vecino)) {
                    visitados.agregar(vecino);
                    e.agregarEnCapa(vecino, capa + 1);
                    cola.encolar(vecino);
                    capaEnCola.encolar(capa + 1);
                }
            }
        }
        // Lugares nuevos a los que no se llega por calles desde lo viejo: aparecen al final
        Iterador<Barrio> it = nuevo.vertices().iterador();
        int ultima = e.capas.tamanio();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            if (!visitados.contiene(b)) {
                visitados.agregar(b);
                e.agregarEnCapa(b, ultima);
            }
        }
        return e;
    }

    private void agregarEnCapa(Barrio b, int capa) {
        while (capas.tamanio() <= capa) {
            capas.agregar(new ListaEnlazada<>());
        }
        capas.obtener(capa).agregar(b);
        cantidadNuevos++;
    }

    /** En qué capa apareció el lugar, o -1 si ya estaba antes de crecer. */
    public int capaDe(Barrio b) {
        for (int i = 0; i < capas.tamanio(); i++) {
            if (capas.obtener(i).contiene(b)) {
                return i;
            }
        }
        return -1;
    }

    public int cantidadCapas() {
        return capas.tamanio();
    }

    public ListaEnlazada<Barrio> getCapa(int i) {
        return capas.obtener(i).copia();
    }

    public int getCantidadNuevos() {
        return cantidadNuevos;
    }

    public int getFaseAnterior() {
        return faseAnterior;
    }

    public int getFaseNueva() {
        return faseNueva;
    }
}
