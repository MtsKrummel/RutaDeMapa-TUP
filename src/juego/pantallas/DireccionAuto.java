package juego.pantallas;

/**
 * Hacia dónde mira el auto. Cada dirección tiene su tira de 6 cuadros de animación
 * (archivos falcon_verde_&lt;nombre&gt;_00.png a _05.png).
 */
public enum DireccionAuto {
    DERECHA("derecha"),
    IZQUIERDA("izquierda"),
    ARRIBA("arriba"),
    ABAJO("abajo");

    private final String nombreArchivo;

    DireccionAuto(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    /**
     * Dirección según el movimiento (dx, dy) en pantalla. Si el tramo es más horizontal que vertical se usa
     * la vista de costado; si no, la de frente (bajando) o la de atrás (subiendo).
     */
    public static DireccionAuto segun(double dx, double dy) {
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx >= 0 ? DERECHA : IZQUIERDA;
        }
        return dy >= 0 ? ABAJO : ARRIBA;
    }
}
