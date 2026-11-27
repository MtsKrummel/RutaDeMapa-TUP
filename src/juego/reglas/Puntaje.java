package juego.reglas;

/**
 * Una fila del ranking. Se ordena de MEJOR a PEOR: más puntos primero; si empatan, más aciertos;
 * si siguen empatados, fase más alta; y por último nombre alfabético. Así el in-orden del ABB da el ranking listo.
 *
 * Repetidos: dos puntajes con el mismo nombre, puntos, aciertos y fase son iguales (compareTo == 0)
 * y el ABB guarda uno solo (no aporta información repetirlo).
 */
public class Puntaje implements Comparable<Puntaje> {

    public static final int LARGO_MAXIMO_NOMBRE = 12;

    private final String nombre;
    private final int puntos;
    private final int aciertos;
    /** La fase más alta a la que llegó (1 = Microcentro, 3 = Gran Resistencia). */
    private final int fase;

    /** Puntaje sin fase (líneas viejas del ranking): se toma como fase 1. */
    public Puntaje(String nombre, int puntos, int aciertos) {
        this(nombre, puntos, aciertos, 1);
    }

    public Puntaje(String nombre, int puntos, int aciertos, int fase) {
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
        if (fase < 1 || fase > DatosIniciales.FASES) {
            throw new IllegalArgumentException("Fase inexistente: " + fase);
        }
        this.nombre = limpio;
        this.puntos = puntos;
        this.aciertos = aciertos;
        this.fase = fase;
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

    public int getFase() {
        return fase;
    }

    @Override
    public int compareTo(Puntaje o) {
        if (puntos != o.puntos) {
            return puntos > o.puntos ? -1 : 1;
        }
        if (aciertos != o.aciertos) {
            return aciertos > o.aciertos ? -1 : 1;
        }
        if (fase != o.fase) {
            return fase > o.fase ? -1 : 1;
        }
        return nombre.compareToIgnoreCase(o.nombre);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Puntaje)) {
            return false;
        }
        Puntaje p = (Puntaje) o;
        return puntos == p.puntos && aciertos == p.aciertos && fase == p.fase && nombre.equalsIgnoreCase(p.nombre);
    }

    @Override
    public int hashCode() {
        return ((nombre.toLowerCase().hashCode() * 31 + puntos) * 31 + aciertos) * 31 + fase;
    }

    @Override
    public String toString() {
        return nombre + " - " + puntos + " pts (" + aciertos + " aciertos, fase " + fase + ")";
    }
}
