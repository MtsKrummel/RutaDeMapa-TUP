package persistencia;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import juego.reglas.DatosIniciales;

/**
 * Archivo del CORPUS de Markov (datos/corpus_ciudades.txt): un nombre de ciudad por línea.
 *
 *   Valdoria
 *   Mirandela
 *
 * Solo se aceptan letras y espacios (2 a 30 caracteres). Otra cosa es una línea dañada.
 * Si quedan menos de 5 nombres válidos, se usa el corpus inicial.
 */
public class ArchivoCorpus extends ArchivoTexto<ListaEnlazada<String>> {

    public static final int MINIMO_NOMBRES = 5;

    public ArchivoCorpus(String ruta) {
        super(ruta);
    }

    @Override
    protected ListaEnlazada<String> crearVacio() {
        return new ListaEnlazada<>();
    }

    @Override
    protected void procesarLinea(String linea, ListaEnlazada<String> corpus) throws LineaDanadaException {
        if (linea.length() < 2 || linea.length() > 30) {
            throw new LineaDanadaException("el nombre debe tener entre 2 y 30 caracteres");
        }
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                throw new LineaDanadaException("carácter no permitido '" + c + "'");
            }
        }
        corpus.agregar(linea);
    }

    @Override
    protected boolean esValido(ListaEnlazada<String> corpus) {
        return corpus.tamanio() >= MINIMO_NOMBRES;
    }

    @Override
    protected ListaEnlazada<String> datosIniciales() {
        return DatosIniciales.corpus();
    }

    @Override
    protected ListaEnlazada<String> encabezado() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("Corpus para el modelo de Markov: un nombre de ciudad por línea (solo letras y espacios).");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(ListaEnlazada<String> corpus) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<String> it = corpus.iterador();
        while (it.hayMas()) {
            l.agregar(it.siguiente());
        }
        return l;
    }
}
