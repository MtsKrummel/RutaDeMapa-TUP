package juego;

import juego.pantallas.DatosJuego;
import juego.pantallas.MenuEscena;
import motor.Ventana;

/**
 * Punto de entrada. Usa la Ventana del kit de la cátedra.
 * Ejecutar desde la carpeta del proyecto (donde está datos/): ejecutar.bat
 */
public class Main {

    public static void main(String[] args) {
        Ventana.abrir("El Peor GPS del Mundo", 1000, 700, new MenuEscena(new DatosJuego()));
    }
}
