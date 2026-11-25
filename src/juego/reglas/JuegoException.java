package juego.reglas;

/** Error de las reglas del juego (no es un error de programación): se muestra al jugador en pantalla. */
public class JuegoException extends Exception {

    public JuegoException(String mensaje) {
        super(mensaje);
    }
}
