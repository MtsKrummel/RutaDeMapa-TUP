package persistencia;

import juego.reglas.DatosIniciales;
import juego.reglas.Ranking;

/**
 * Herramienta: regenera la carpeta datos/ con los datos iniciales (hace copia .bak de lo que hubiera).
 * Uso: ejecutar.bat persistencia.CrearDatosIniciales
 */
public class CrearDatosIniciales {

    public static void main(String[] args) {
        Repositorio repo = new Repositorio();
        for (int nivel = 1; nivel <= DatosIniciales.CANTIDAD_NIVELES; nivel++) {
            repo.guardarMapa(nivel, DatosIniciales.mapa(nivel));
        }
        repo.guardarTodo(DatosIniciales.campania(), new Ranking(), DatosIniciales.corpus());
        System.out.println("Datos iniciales escritos en la carpeta " + Repositorio.CARPETA + "/");
    }
}
