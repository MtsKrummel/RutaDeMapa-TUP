package juego.reglas;

import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/**
 * Ruta AL AZAR: un camino simple elegido con DFS aleatorio (con retroceso), de hasta "menos calles + 8" calles.
 * Es la que permite llenar las 6 y 12 opciones de las fases 2 y 3: cada llamada devuelve un camino distinto.
 * No filtra por costo: Partida descarta las que empatan con la más corta y las repetidas.
 */
public class RutaAleatoria extends GeneradorRutaBase {

    public static final int CALLES_EXTRA = 8;

    public RutaAleatoria() {
        super("Al azar (DFS aleatorio)");
    }

    @Override
    protected ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) {
        ListaEnlazada<Barrio> menosCalles = mapa.caminoMenosAristas(origen, destino);
        if (menosCalles.estaVacia()) {
            return menosCalles;
        }
        int maxCalles = menosCalles.tamanio() - 1 + CALLES_EXTRA;
        return mapa.caminoAleatorio(origen, destino, maxCalles, azar);
    }
}
