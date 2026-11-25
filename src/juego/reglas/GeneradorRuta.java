package juego.reglas;

import grafos.Grafo;

import java.util.Random;

/**
 * Interfaz propia: una ESTRATEGIA para proponer una ruta entre dos barrios.
 * La partida arma las tres opciones recorriendo una lista de generadores, sin saber cuál es cuál
 * (polimorfismo real: cada implementación usa un algoritmo distinto del grafo).
 *
 * Implementaciones: RutaMasCorta (Dijkstra), RutaMenosCalles (BFS),
 * RutaConParada (Dijkstra pasando por un barrio intermedio) y RutaDesvio (DFS aleatorio).
 */
public interface GeneradorRuta {

    /** Propone una ruta de origen a destino. */
    Ruta generar(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar) throws RutaInexistenteException;

    /** Nombre corto de la estrategia (se muestra al final de la ronda). */
    String getDescripcion();
}
