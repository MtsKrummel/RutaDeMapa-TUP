package juego.reglas;

/**
 * Nodo del árbol de campaña: una etapa con su dificultad.
 *  - segundos: tiempo para elegir la ruta.
 *  - multiplicador: multiplica los puntos.
 *  - niebla: porcentaje de calles cuyo consumo NO se muestra en el mapa (se ve "?").
 */
public class Etapa {

    public static final int SEGUNDOS_MIN = 10;
    public static final int SEGUNDOS_MAX = 180;
    public static final int MULTIPLICADOR_MAX = 5;

    private final String nombre;
    private int segundos;
    private int multiplicador;
    private int niebla;

    public Etapa(String nombre, int segundos, int multiplicador, int niebla) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.indexOf(';') >= 0) {
            throw new IllegalArgumentException("Nombre de etapa inválido: " + nombre);
        }
        this.nombre = nombre.trim();
        setSegundos(segundos);
        setMultiplicador(multiplicador);
        setNiebla(niebla);
    }

    public String getNombre() {
        return nombre;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getMultiplicador() {
        return multiplicador;
    }

    public int getNiebla() {
        return niebla;
    }

    public void setSegundos(int segundos) {
        if (segundos < SEGUNDOS_MIN || segundos > SEGUNDOS_MAX) {
            throw new IllegalArgumentException("Segundos fuera de rango (" + SEGUNDOS_MIN + "-" + SEGUNDOS_MAX + "): " + segundos);
        }
        this.segundos = segundos;
    }

    public void setMultiplicador(int multiplicador) {
        if (multiplicador < 1 || multiplicador > MULTIPLICADOR_MAX) {
            throw new IllegalArgumentException("Multiplicador fuera de rango (1-" + MULTIPLICADOR_MAX + "): " + multiplicador);
        }
        this.multiplicador = multiplicador;
    }

    public void setNiebla(int niebla) {
        if (niebla < 0 || niebla > 100) {
            throw new IllegalArgumentException("Niebla fuera de rango (0-100): " + niebla);
        }
        this.niebla = niebla;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Etapa)) {
            return false;
        }
        Etapa e = (Etapa) o;
        return nombre.equals(e.nombre) && segundos == e.segundos && multiplicador == e.multiplicador && niebla == e.niebla;
    }

    @Override
    public int hashCode() {
        return ((nombre.hashCode() * 31 + segundos) * 31 + multiplicador) * 31 + niebla;
    }

    @Override
    public String toString() {
        return nombre + " (x" + multiplicador + ", " + segundos + " s, niebla " + niebla + "%)";
    }
}
