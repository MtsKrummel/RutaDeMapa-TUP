package juego.reglas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/**
 * Ruta de DESVÍO: prueba varios caminos simples al azar con DFS (con retroceso) y, entre los que cuestan
 * MÁS que el mínimo pero no demasiado (hasta MARGEN litros por encima del más barato de ellos),
 * elige uno al azar. Así la alternativa es creíble y además varía entre intentos.
 * El largo se limita a "menos calles + 4".
 */
public class RutaDesvio extends GeneradorRutaBase {

    public static final int INTENTOS = 25;
    public static final int CALLES_EXTRA = 4;
    public static final double MARGEN = 4;

    public RutaDesvio() {
        super("Desvío (DFS aleatorio)");
    }

    @Override
    protected ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) {
        ListaEnlazada<Barrio> minimo = mapa.caminoMinimo(origen, destino);
        if (minimo.estaVacia()) {
            return minimo;
        }
        int maxCalles = mapa.caminoMenosAristas(origen, destino).tamanio() - 1 + CALLES_EXTRA;
        double costoMinimo = mapa.costo(minimo);
        ListaEnlazada<ListaEnlazada<Barrio>> candidatos = new ListaEnlazada<>();
        double masBarato = Double.POSITIVE_INFINITY;
        for (int i = 0; i < INTENTOS; i++) {
            ListaEnlazada<Barrio> camino = mapa.caminoAleatorio(origen, destino, maxCalles, azar);
            double costo = mapa.costo(camino);
            // Empates: un camino que cuesta lo mismo que el mínimo también sería correcto, no sirve de alternativa
            if (costo > costoMinimo + 1e-9 && !candidatos.contiene(camino)) {
                candidatos.agregar(camino);
                masBarato = Math.min(masBarato, costo);
            }
        }
        ListaEnlazada<ListaEnlazada<Barrio>> creibles = new ListaEnlazada<>();
        Iterador<ListaEnlazada<Barrio>> it = candidatos.iterador();
        while (it.hayMas()) {
            ListaEnlazada<Barrio> c = it.siguiente();
            if (mapa.costo(c) <= masBarato + MARGEN) {
                creibles.agregar(c);
            }
        }
        return creibles.estaVacia() ? new ListaEnlazada<>() : creibles.obtener(azar.nextInt(creibles.tamanio()));
    }
}
