package juego.reglas;

/** Resultado de elegir una ruta: si alcanzó la nafta, dónde se quedó el auto y cuántos puntos ganó. */
public class ResultadoRonda {

    private final boolean acierto;
    private final boolean tiempoAgotado;
    private final Ruta elegida;
    private final Ruta optima;
    private final double nafta;
    private final Barrio ultimoBarrioAlcanzado;
    private final int puntosGanados;

    public ResultadoRonda(boolean acierto, boolean tiempoAgotado, Ruta elegida, Ruta optima, double nafta,
                          Barrio ultimoBarrioAlcanzado, int puntosGanados) {
        if (optima == null) {
            throw new IllegalArgumentException("El resultado necesita la ruta óptima");
        }
        this.acierto = acierto;
        this.tiempoAgotado = tiempoAgotado;
        this.elegida = elegida;
        this.optima = optima;
        this.nafta = nafta;
        this.ultimoBarrioAlcanzado = ultimoBarrioAlcanzado;
        this.puntosGanados = puntosGanados;
    }

    public boolean isAcierto() {
        return acierto;
    }

    public boolean isTiempoAgotado() {
        return tiempoAgotado;
    }

    /** null si se agotó el tiempo. */
    public Ruta getElegida() {
        return elegida;
    }

    public Ruta getOptima() {
        return optima;
    }

    public double getNafta() {
        return nafta;
    }

    public Barrio getUltimoBarrioAlcanzado() {
        return ultimoBarrioAlcanzado;
    }

    public int getPuntosGanados() {
        return puntosGanados;
    }

    public String mensaje() {
        if (tiempoAgotado) {
            return "¡Se te hizo tarde! No elegiste ninguna ruta.";
        }
        if (acierto) {
            return "¡Llegaste justo con la nafta! +" + puntosGanados + " puntos";
        }
        return "Te quedaste sin nafta cerca de " + ultimoBarrioAlcanzado.getNombre() + ".";
    }
}
