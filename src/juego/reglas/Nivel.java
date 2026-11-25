package juego.reglas;

import grafos.Grafo;

/**
 * Un nivel del juego = una ciudad (un grafo) de distinto tamaño.
 *  1. Microcentro (6 lugares)  2. Resistencia (12 lugares)  3. Gran Resistencia (30 lugares).
 * El número de nivel también multiplica los puntos: una ciudad más grande es más difícil.
 */
public class Nivel {

    private final int numero;
    private final String nombre;
    private final String descripcion;
    private final Grafo<Barrio> mapa;

    public Nivel(int numero, String nombre, String descripcion, Grafo<Barrio> mapa) {
        if (numero < 1) {
            throw new IllegalArgumentException("El número de nivel debe ser 1 o más: " + numero);
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel necesita un nombre");
        }
        if (mapa == null) {
            throw new IllegalArgumentException("El nivel necesita un mapa");
        }
        this.numero = numero;
        this.nombre = nombre.trim();
        this.descripcion = descripcion == null ? "" : descripcion;
        this.mapa = mapa;
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Grafo<Barrio> getMapa() {
        return mapa;
    }

    /** Multiplicador de puntos del nivel (igual a su número). */
    public int getMultiplicador() {
        return numero;
    }

    @Override
    public String toString() {
        return "Nivel " + numero + ": " + nombre + " (" + mapa.cantidadVertices() + " lugares)";
    }
}
