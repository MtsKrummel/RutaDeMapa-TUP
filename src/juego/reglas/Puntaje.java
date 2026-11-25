package juego.reglas;

/**
 * Una fila del ranking. Se ordena de MEJOR a PEOR: más puntos primero; si empatan, más aciertos;
 * si siguen empatados, nivel más alto; y por último nombre alfabético. Así el in-orden del ABB da el ranking listo.
 *
 * Repetidos: dos puntajes con el mismo nombre, puntos, aciertos y nivel son iguales (compareTo == 0)
 * y el ABB guarda uno solo (no aporta información repetirlo).
 */
public class Puntaje implements Comparable<Puntaje> {

    public static final int LARGO_MAXIMO_NOMBRE = 12;

    private final String nombre;
    private final int puntos;
    private final int aciertos;
    private final int nivel;

    /** Puntaje sin nivel (líneas viejas del ranking): se toma como nivel 1. */
    public Puntaje(String nombre, int puntos, int aciertos) {
        this(nombre, puntos, aciertos, 1);
    }

    public Puntaje(String nombre, int puntos, int aciertos, int nivel) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre puede tener hasta " + LARGO_MAXIMO_NOMBRE + " letras");
        }
        if (limpio.indexOf(';') >= 0) {
            throw new IllegalArgumentException("El nombre no puede contener ';'");
        }
        if (puntos < 0 || aciertos < 0) {
            throw new IllegalArgumentException("Puntos y aciertos no pueden ser negativos");
        }
        if (nivel < 1 || nivel > DatosIniciales.CANTIDAD_NIVELES) {
            throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
        this.nombre = limpio;
        this.puntos = puntos;
        this.aciertos = aciertos;
        this.nivel = nivel;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getAciertos() {
        return aciertos;
    }

    public int getNivel() {
        return nivel;
    }

    @Override
    public int compareTo(Puntaje o) {
        if (puntos != o.puntos) {
            return puntos > o.puntos ? -1 : 1;
        }
        if (aciertos != o.aciertos) {
            return aciertos > o.aciertos ? -1 : 1;
        }
        if (nivel != o.nivel) {
            return nivel > o.nivel ? -1 : 1;
        }
        return nombre.compareToIgnoreCase(o.nombre);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Puntaje)) {
            return false;
        }
        Puntaje p = (Puntaje) o;
        return puntos == p.puntos && aciertos == p.aciertos && nivel == p.nivel && nombre.equalsIgnoreCase(p.nombre);
    }

    @Override
    public int hashCode() {
        return ((nombre.toLowerCase().hashCode() * 31 + puntos) * 31 + aciertos) * 31 + nivel;
    }

    @Override
    public String toString() {
        return nombre + " - " + puntos + " pts (" + aciertos + " aciertos, nivel " + nivel + ")";
    }
}
