package juego.reglas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import tokens.Normalizador;
import tokens.Token;
import tokens.Trie;

/**
 * Entiende lo que escribe el jugador ("quiero ir a puerto viejo") usando el TRIE:
 *  - Vocabulario = nombres de los barrios del mapa + palabras de comando (quiero, ir, a, al, llevame...).
 *  - interpretar(): tokeniza con coincidencia más larga y toma el ÚLTIMO token que sea un barrio.
 *  - sugerencias()/autocompletar(): búsqueda por prefijo mientras se escribe.
 */
public class InterpreteDestino {

    private final Trie trie = new Trie();
    private final Grafo<Barrio> mapa;
    private ListaEnlazada<Token> ultimosTokens = new ListaEnlazada<>();

    public InterpreteDestino(Grafo<Barrio> mapa) {
        if (mapa == null) {
            throw new IllegalArgumentException("El intérprete necesita el mapa");
        }
        this.mapa = mapa;
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            trie.insertar(it.siguiente().getNombre());
        }
        agregarComandos();
    }

    private void agregarComandos() {
        trie.insertar("quiero");
        trie.insertar("ir");
        trie.insertar("a");
        trie.insertar("al");
        trie.insertar("hasta");
        trie.insertar("hacia");
        trie.insertar("la");
        trie.insertar("el");
        trie.insertar("de");
        trie.insertar("del");
        trie.insertar("llevame");
        trie.insertar("vamos");
        trie.insertar("voy");
        trie.insertar("por");
        trie.insertar("favor");
        trie.insertar("rumbo");
    }

    /**
     * Devuelve el barrio nombrado en el texto.
     * @throws DestinoInvalidoException si no se reconoce ningún barrio.
     */
    public Barrio interpretar(String texto) throws DestinoInvalidoException {
        if (texto == null || Normalizador.normalizar(texto).isEmpty()) {
            throw new DestinoInvalidoException("Escribí a qué barrio querés ir");
        }
        ultimosTokens = trie.tokenizar(texto);
        Barrio encontrado = null;
        Iterador<Token> it = ultimosTokens.iterador();
        while (it.hayMas()) {
            Token t = it.siguiente();
            if (t.isReconocido()) {
                Barrio b = mapa.obtenerVertice(new Barrio(t.getTexto()));
                if (b != null) {
                    encontrado = b; // se queda con el último barrio nombrado
                }
            }
        }
        if (encontrado == null) {
            throw new DestinoInvalidoException("No reconozco ningún barrio en \"" + texto.trim() + "\"");
        }
        return encontrado;
    }

    /** Hasta 'maximo' nombres de barrios que completan lo que se está escribiendo. */
    public ListaEnlazada<String> sugerencias(String texto, int maximo) {
        ListaEnlazada<String> res = new ListaEnlazada<>();
        int inicio = inicioFragmento(texto);
        if (inicio < 0) {
            return res;
        }
        ListaEnlazada<String> claves = trie.conPrefijo(Normalizador.normalizarLetras(texto.substring(inicio)));
        Iterador<String> it = claves.iterador();
        String yaEscrito = Normalizador.normalizar(texto.substring(inicio));
        while (it.hayMas() && res.tamanio() < maximo) {
            String clave = it.siguiente();
            Barrio b = mapa.obtenerVertice(new Barrio(clave));
            if (b != null && !clave.equals(yaEscrito)) { // no sugerir lo que ya está escrito completo
                res.agregar(b.getNombre());
            }
        }
        return res;
    }

    /** Reemplaza el fragmento final por la primera sugerencia (tecla Tab). */
    public String autocompletar(String texto) {
        int inicio = inicioFragmento(texto);
        if (inicio < 0) {
            return texto;
        }
        ListaEnlazada<String> s = sugerencias(texto, 1);
        return s.estaVacia() ? texto : texto.substring(0, inicio) + s.primero();
    }

    /**
     * Busca, entre los comienzos de palabra, el fragmento final MÁS LARGO que sea prefijo de algún barrio.
     * Ej.: en "llevame al puerto v" prueba "llevame al puerto v", "al puerto v", "puerto v" → este sirve.
     */
    private int inicioFragmento(String texto) {
        if (texto == null || texto.isEmpty() || texto.charAt(texto.length() - 1) == ' ') {
            return -1;
        }
        String letras = Normalizador.normalizarLetras(texto);
        for (int i = 0; i < letras.length(); i++) {
            boolean comienzoDePalabra = letras.charAt(i) != ' ' && (i == 0 || letras.charAt(i - 1) == ' ');
            if (comienzoDePalabra && tieneBarrioConPrefijo(letras.substring(i))) {
                return i;
            }
        }
        return -1;
    }

    private boolean tieneBarrioConPrefijo(String prefijo) {
        Iterador<String> it = trie.conPrefijo(prefijo).iterador();
        while (it.hayMas()) {
            if (mapa.existeVertice(new Barrio(it.siguiente()))) {
                return true;
            }
        }
        return false;
    }

    /** Tokens de la última interpretación (se muestran en pantalla). */
    public ListaEnlazada<Token> getUltimosTokens() {
        return ultimosTokens.copia();
    }

    public int getPasosUltimaTokenizacion() {
        return trie.getPasosUltimaTokenizacion();
    }

    public int tamanioVocabulario() {
        return trie.cantidadPalabras();
    }
}
