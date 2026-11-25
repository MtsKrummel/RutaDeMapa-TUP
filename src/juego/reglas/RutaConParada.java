package juego.reglas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/**
 * Ruta "pasando por" un lugar intermedio: Dijkstra(origen → parada) + Dijkstra(parada → destino).
 *
 * Para que sea una alternativa CREÍBLE (y no una vuelta absurda por toda la ciudad):
 *  - no puede tener más de "menos calles + 4" calles (el mismo límite que el desvío),
 *  - tiene que costar más que el mínimo (si no, también sería correcta),
 *  - entre las que cumplen, se elige una al azar (así varía entre intentos).
 */
public class RutaConParada extends GeneradorRutaBase {

    public RutaConParada() {
        super("Con parada (Dijkstra x2)");
    }

    @Override
    protected ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) {
        ListaEnlazada<Barrio> minimo = mapa.caminoMinimo(origen, destino);
        if (minimo.estaVacia()) {
            return minimo;
        }
        double costoMinimo = mapa.costo(minimo);
        int maxCalles = mapa.caminoMenosAristas(origen, destino).tamanio() - 1 + RutaDesvio.CALLES_EXTRA;

        ListaEnlazada<ListaEnlazada<Barrio>> candidatos = new ListaEnlazada<>();
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio parada = it.siguiente();
            if (parada.equals(origen) || parada.equals(destino)) {
                continue;
            }
            ListaEnlazada<Barrio> ida = mapa.caminoMinimo(origen, parada);
            ListaEnlazada<Barrio> vuelta = mapa.caminoMinimo(parada, destino);
            if (ida.estaVacia() || vuelta.estaVacia()) {
                continue;
            }
            vuelta.eliminar(0); // la parada ya está al final de "ida"
            if (!sinRepetidos(ida, vuelta)) {
                continue;
            }
            ida.agregarTodos(vuelta);
            double costo = mapa.costo(ida);
            if (ida.tamanio() - 1 <= maxCalles && costo > costoMinimo + 1e-9 && !candidatos.contiene(ida)) {
                candidatos.agregar(ida);
            }
        }
        return candidatos.estaVacia() ? new ListaEnlazada<>() : candidatos.obtener(azar.nextInt(candidatos.tamanio()));
    }

    /** El camino debe ser simple: ningún lugar de la vuelta puede estar ya en la ida. */
    private boolean sinRepetidos(ListaEnlazada<Barrio> ida, ListaEnlazada<Barrio> vuelta) {
        Iterador<Barrio> it = vuelta.iterador();
        while (it.hayMas()) {
            if (ida.contiene(it.siguiente())) {
                return false;
            }
        }
        return true;
    }
}
