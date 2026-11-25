package juego.reglas;

import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/** Ruta con MENOS CALLES (BFS). Suele ser una trampa: pocas calles, pero largas. */
public class RutaMenosCalles extends GeneradorRutaBase {

    public RutaMenosCalles() {
        super("Menos calles (BFS)");
    }

    @Override
    protected ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) {
        return mapa.caminoMenosAristas(origen, destino);
    }
}
