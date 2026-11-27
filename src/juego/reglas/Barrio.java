package juego.reglas;

import tokens.Normalizador;

/**
 * Vértice del mapa: un lugar de la ciudad con su posición en el mapa y la FASE en la que aparece
 * (1 = Microcentro, 2 = Resistencia, 3 = Gran Resistencia). El mapa crece cuando el jugador acierta.
 * Dos barrios son iguales si su nombre normalizado coincide ("Plaza 25 de Mayo" == "plaza 25 de mayo").
 */
public class Barrio {

    public static final int LARGO_MAXIMO_NOMBRE = 30;
    public static final int X_MAXIMO = 1000;
    public static final int Y_MAXIMO = 700;

    private final String nombre;
    private final String clave;
    public static final int FASE_MAXIMA = 3;

    private final int fase;
    private int x;
    private int y;

    /** Lugar que está desde el principio (fase 1). */
    public Barrio(String nombre, int x, int y) {
        this(nombre, x, y, 1);
    }

    public Barrio(String nombre, int x, int y, int fase) {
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
        if (fase < 1 || fase > FASE_MAXIMA) {
            throw new IllegalArgumentException("Fase fuera de rango (1-" + FASE_MAXIMA + "): " + fase);
        }
        this.fase = fase;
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

    /** En qué fase del juego aparece este lugar en el mapa. */
    public int getFase() {
        return fase;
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
