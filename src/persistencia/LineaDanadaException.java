package persistencia;

/** Una línea de un archivo de datos no respeta el formato. Se informa en pantalla y la carga continúa. */
public class LineaDanadaException extends Exception {

    public LineaDanadaException(String mensaje) {
        super(mensaje);
    }
}
