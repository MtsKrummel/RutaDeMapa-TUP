package juego.reglas;

/** No hay camino entre dos barrios, o no hay suficientes caminos distintos para armar las tres opciones. */
public class RutaInexistenteException extends JuegoException {

    public RutaInexistenteException(String mensaje) {
        super(mensaje);
    }
}
