package juego.reglas;

import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/** La ruta CORRECTA: menor consumo de nafta, calculada con Dijkstra. */
public class RutaMasCorta extends GeneradorRutaBase {

    public RutaMasCorta() {
        super("Camino mínimo (Dijkstra)");
    }

    @Override
    protected ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) {
        return mapa.caminoMinimo(origen, destino);
    }
}
