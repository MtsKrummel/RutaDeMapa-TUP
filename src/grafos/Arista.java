package grafos;

/** Arista dirigida y ponderada origen → destino. En el juego: una calle de mano única y los litros que gasta. */
public class Arista<T> {

    private final T origen;
    private final T destino;
    private double peso;

    public Arista(T origen, T destino, double peso) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("La arista necesita origen y destino");
        }
        this.origen = origen;
        this.destino = destino;
        setPeso(peso);
    }

    public T getOrigen() {
        return origen;
    }

    public T getDestino() {
        return destino;
    }

    public double getPeso() {
        return peso;
    }

    void setPeso(double peso) {
        if (peso <= 0 || Double.isNaN(peso) || Double.isInfinite(peso)) {
            throw new IllegalArgumentException("El peso de una arista debe ser positivo: " + peso);
        }
        this.peso = peso;
    }

    /** Dos aristas son la misma si unen el mismo origen con el mismo destino (el peso no cuenta). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Arista)) {
            return false;
        }
        Arista<?> a = (Arista<?>) o;
        return origen.equals(a.origen) && destino.equals(a.destino);
    }

    @Override
    public int hashCode() {
        return 31 * origen.hashCode() + destino.hashCode();
    }

    @Override
    public String toString() {
        return origen + " -> " + destino + " (" + peso + ")";
    }
}
