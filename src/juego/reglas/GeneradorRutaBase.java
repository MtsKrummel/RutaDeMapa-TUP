package juego.reglas;

import estructuras.ListaEnlazada;
import grafos.Grafo;

import java.util.Random;

/**
 * Clase ABSTRACTA propia (patrón Template Method): fija los pasos comunes de todo generador
 * (validar, buscar el camino, calcular los litros y armar la Ruta) y deja abstracto solo
 * "cómo se busca el camino", que cada subclase resuelve con un algoritmo distinto.
 */
public abstract class GeneradorRutaBase implements GeneradorRuta {

    private final String descripcion;

    protected GeneradorRutaBase(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("El generador necesita una descripción");
        }
        this.descripcion = descripcion;
    }

    @Override
    public final Ruta generar(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar)
            throws RutaInexistenteException {
        if (mapa == null || origen == null || destino == null || azar == null) {
            throw new IllegalArgumentException("Faltan datos para generar la ruta");
        }
        if (origen.equals(destino)) {
            throw new RutaInexistenteException("El origen y el destino son el mismo barrio");
        }
        ListaEnlazada<Barrio> camino = buscarCamino(mapa, origen, destino, azar);
        double litros = mapa.costo(camino);
        if (camino.tamanio() < 2 || litros <= 0) {
            throw new RutaInexistenteException(descripcion + ": no encontró camino de " + origen + " a " + destino);
        }
        return new Ruta(camino, litros, descripcion);
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }

    /** Devuelve el camino origen..destino, o una lista vacía si no lo encuentra. */
    protected abstract ListaEnlazada<Barrio> buscarCamino(Grafo<Barrio> mapa, Barrio origen, Barrio destino, Random azar);
}
