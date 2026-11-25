package juego.reglas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;

/** Una de las rutas ofrecidas al jugador: secuencia de barrios, litros totales y qué estrategia la generó. */
public class Ruta {

    private final ListaEnlazada<Barrio> barrios;
    private final double litros;
    private final String estrategia;
    private String nombre;

    public Ruta(ListaEnlazada<Barrio> barrios, double litros, String estrategia) {
        if (barrios == null || barrios.tamanio() < 2) {
            throw new IllegalArgumentException("Una ruta necesita al menos dos barrios");
        }
        if (litros <= 0) {
            throw new IllegalArgumentException("Los litros de una ruta deben ser positivos");
        }
        this.barrios = barrios.copia();
        this.litros = litros;
        this.estrategia = estrategia == null ? "?" : estrategia;
        this.nombre = "Ruta";
    }

    public ListaEnlazada<Barrio> getBarrios() {
        return barrios.copia();
    }

    public double getLitros() {
        return litros;
    }

    public int getCantidadCalles() {
        return barrios.tamanio() - 1;
    }

    public String getEstrategia() {
        return estrategia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la ruta no puede ser vacío");
        }
        this.nombre = nombre.trim();
    }

    public Barrio getOrigen() {
        return barrios.primero();
    }

    public Barrio getDestino() {
        return barrios.ultimo();
    }

    /** "Plaza Mayor > Mercado > Puerto" */
    public String recorridoTexto() {
        StringBuilder sb = new StringBuilder();
        Iterador<Barrio> it = barrios.iterador();
        while (it.hayMas()) {
            sb.append(it.siguiente().getNombre());
            if (it.hayMas()) {
                sb.append(" > ");
            }
        }
        return sb.toString();
    }

    /** Dos rutas son iguales si pasan por los mismos barrios en el mismo orden. */
    @Override
    public boolean equals(Object o) {
        return o instanceof Ruta && ((Ruta) o).barrios.equals(barrios);
    }

    @Override
    public int hashCode() {
        return barrios.hashCode();
    }

    @Override
    public String toString() {
        return nombre + ": " + recorridoTexto() + " (" + litros + " L, " + estrategia + ")";
    }
}
