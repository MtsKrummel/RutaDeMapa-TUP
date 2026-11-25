package juego.reglas;

/** El texto del jugador no nombra un barrio válido, o el barrio no se puede alcanzar desde la posición actual. */
public class DestinoInvalidoException extends JuegoException {

    public DestinoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
