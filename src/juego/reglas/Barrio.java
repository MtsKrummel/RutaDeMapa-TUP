package juego.reglas;

import tokens.Normalizador;

/**
 * Vértice del mapa: un barrio de la ciudad con su posición en pantalla.
 * Dos barrios son iguales si su nombre normalizado coincide ("Estación Lunar" == "estacion lunar").
 */
public class Barrio {

    public static final int LARGO_MAXIMO_NOMBRE = 30;
    public static final int X_MAXIMO = 1000;
    public static final int Y_MAXIMO = 700;

    private final String nombre;
    private final String clave;
    private int x;
    private int y;

    public Barrio(String nombre, int x, int y) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El barrio necesita un nombre");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("Nombre de barrio demasiado largo: " + limpio);
        }
        if (limpio.indexOf(';') >= 0) {
            throw new IllegalArgumentException("El nombre no puede contener ';'");
        }
        this.nombre = limpio;
        this.clave = Normalizador.normalizar(limpio);
        setX(x);
        setY(y);
    }

    /** Barrio "de búsqueda": solo importa el nombre (para preguntarle al grafo por un barrio). */
    public Barrio(String nombre) {
        this(nombre, 0, 0);
    }

    public String getNombre() {
        return nombre;
    }

    /** Nombre normalizado: minúsculas, sin tildes. Es lo que se guarda en el trie. */
    public String getClave() {
        return clave;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        if (x < 0 || x > X_MAXIMO) {
            throw new IllegalArgumentException("x fuera de pantalla: " + x);
        }
        this.x = x;
    }

    public void setY(int y) {
        if (y < 0 || y > Y_MAXIMO) {
            throw new IllegalArgumentException("y fuera de pantalla: " + y);
        }
        this.y = y;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Barrio && ((Barrio) o).clave.equals(clave));
    }

    @Override
    public int hashCode() {
        return clave.hashCode();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
