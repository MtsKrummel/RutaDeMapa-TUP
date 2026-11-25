package verificador;

import estructuras.ColaEnlazada;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;

public class PruebaMisEstructuras {

    // Punto de entrada
    public static void main(String[] args) {

        // Lista: implementación propia del equipo
        boolean lista = VerificadorEstructuras.verificarLista(new ListaEnlazada<Integer>());

        // Pila: implementación propia del equipo
        boolean pila = VerificadorEstructuras.verificarPila(new PilaEnlazada<Integer>());

        // Cola: implementación propia del equipo
        boolean cola = VerificadorEstructuras.verificarCola(new ColaEnlazada<Integer>());

        if (!(lista && pila && cola)) {
            System.exit(1);
        }
    }
}
