package persistencia;

import arboles.ArbolBinario;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.Etapa;
import juego.reglas.Ranking;

/**
 * Punto único de acceso a los archivos de la carpeta datos/: el mapa, la campaña, el ranking y el corpus.
 * Junta los avisos de todos para mostrarlos en el menú.
 */
public class Repositorio {

    public static final String CARPETA = "datos";

    public static final String ARCHIVO_MAPA = "mapa.txt";

    private final ArchivoMapa archivoMapa;
    private final ArchivoCampania archivoCampania;
    private final ArchivoRanking archivoRanking;
    private final ArchivoCorpus archivoCorpus;
    private final ListaEnlazada<String> avisos = new ListaEnlazada<>();

    public Repositorio() {
        this(CARPETA);
    }

    public Repositorio(String carpeta) {
        archivoMapa = new ArchivoMapa(carpeta + "/" + ARCHIVO_MAPA);
        archivoCampania = new ArchivoCampania(carpeta + "/campania.txt");
        archivoRanking = new ArchivoRanking(carpeta + "/ranking.txt");
        archivoCorpus = new ArchivoCorpus(carpeta + "/corpus_ciudades.txt");
    }

    /** El mapa completo (las 3 fases). */
    public Grafo<Barrio> cargarMapa() {
        Grafo<Barrio> g = archivoMapa.cargar();
        avisos.agregarTodos(archivoMapa.getAvisos());
        return g;
    }

    public boolean guardarMapa(Grafo<Barrio> mapa) {
        return archivoMapa.guardar(mapa);
    }

    public ArbolBinario<Etapa> cargarCampania() {
        ArbolBinario<Etapa> a = archivoCampania.cargar();
        avisos.agregarTodos(archivoCampania.getAvisos());
        return a;
    }

    public Ranking cargarRanking() {
        Ranking r = archivoRanking.cargar();
        avisos.agregarTodos(archivoRanking.getAvisos());
        return r;
    }

    public ListaEnlazada<String> cargarCorpus() {
        ListaEnlazada<String> c = archivoCorpus.cargar();
        avisos.agregarTodos(archivoCorpus.getAvisos());
        return c;
    }

    public boolean guardarRanking(Ranking ranking) {
        boolean ok = archivoRanking.guardar(ranking);
        if (!ok) {
            avisos.agregarTodos(archivoRanking.getAvisos());
        }
        return ok;
    }

    public void guardarTodo(ArbolBinario<Etapa> campania, Ranking ranking, ListaEnlazada<String> corpus) {
        archivoCampania.guardar(campania);
        archivoRanking.guardar(ranking);
        archivoCorpus.guardar(corpus);
    }

    public ListaEnlazada<String> getAvisos() {
        return avisos.copia();
    }
}
