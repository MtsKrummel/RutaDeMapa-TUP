package persistencia;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import juego.reglas.Puntaje;
import juego.reglas.Ranking;

/**
 * Archivo del RANKING (datos/ranking.txt). Una línea por puntaje, de mejor a peor:
 *
 *   nombre;puntos;aciertos;fase        ej.: Ana;640;4;2   (fase = la más alta a la que llegó)
 *
 * Compatibilidad: una línea vieja de 3 campos (sin fase) se acepta como fase 1.
 *
 * Al cargar, cada línea se inserta en el ABB del ranking (si el archivo estaba desordenado, el ABB lo ordena).
 * Repetidos exactos (mismo nombre, puntos y aciertos) se guardan una sola vez.
 */
public class ArchivoRanking extends ArchivoTexto<Ranking> {

    public ArchivoRanking(String ruta) {
        super(ruta);
    }

    @Override
    protected Ranking crearVacio() {
        return new Ranking();
    }

    @Override
    protected void procesarLinea(String linea, Ranking ranking) throws LineaDanadaException {
        String[] campos = linea.split(";");
        if (campos.length != 3 && campos.length != 4) {
            throw new LineaDanadaException("se esperaban 4 campos y hay " + campos.length);
        }
        int fase = campos.length == 4 ? entero(campos[3], "fase") : 1;
        ranking.agregar(new Puntaje(campos[0], entero(campos[1], "puntos"), entero(campos[2], "aciertos"), fase));
    }

    @Override
    protected boolean esValido(Ranking ranking) {
        return true; // un ranking vacío es válido
    }

    @Override
    protected Ranking datosIniciales() {
        return new Ranking();
    }

    @Override
    protected ListaEnlazada<String> encabezado() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("Ranking (de mejor a peor). nombre;puntos;aciertos;fase");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(Ranking ranking) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<Puntaje> it = ranking.mejores().iterador();
        while (it.hayMas()) {
            Puntaje p = it.siguiente();
            l.agregar(p.getNombre() + ";" + p.getPuntos() + ";" + p.getAciertos() + ";" + p.getFase());
        }
        return l;
    }
}
