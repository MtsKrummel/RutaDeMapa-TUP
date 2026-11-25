package persistencia;

import arboles.ArbolBinario;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;
import juego.reglas.Etapa;
import juego.reglas.Ranking;

/**
 * Punto único de acceso a los archivos de la carpeta datos/: un mapa por nivel (3), la campaña, el ranking y el corpus.
 * Junta los avisos de todos para mostrarlos en el menú.
 */
public class Repositorio {

    public static final String CARPETA = "datos";

    /** Un archivo de mapa por nivel: posición 0 = nivel 1, etc. */
    private final ListaEnlazada<ArchivoMapa> archivosMapa = new ListaEnlazada<>();
    private final ArchivoCampania archivoCampania;
    private final ArchivoRanking archivoRanking;
    private final ArchivoCorpus archivoCorpus;
    private final ListaEnlazada<String> avisos = new ListaEnlazada<>();

    public Repositorio() {
        this(CARPETA);
    }

    public Repositorio(String carpeta) {
        for (int nivel = 1; nivel <= DatosIniciales.CANTIDAD_NIVELES; nivel++) {
            archivosMapa.agregar(new ArchivoMapa(carpeta + "/" + nombreArchivoMapa(nivel), nivel));
        }
        archivoCampania = new ArchivoCampania(carpeta + "/campania.txt");
        archivoRanking = new ArchivoRanking(carpeta + "/ranking.txt");
        archivoCorpus = new ArchivoCorpus(carpeta + "/corpus_ciudades.txt");
    }

    /** mapa_chica.txt, mapa_mediana.txt o mapa_enorme.txt. */
    public static String nombreArchivoMapa(int nivel) {
        switch (nivel) {
            case 1: return "mapa_chica.txt";
            case 2: return "mapa_mediana.txt";
            case 3: return "mapa_enorme.txt";
            default: throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
    }

    public Grafo<Barrio> cargarMapa(int nivel) {
        ArchivoMapa archivo = archivoMapa(nivel);
        Grafo<Barrio> g = archivo.cargar();
        avisos.agregarTodos(archivo.getAvisos());
        return g;
    }

    public boolean guardarMapa(int nivel, Grafo<Barrio> mapa) {
        return archivoMapa(nivel).guardar(mapa);
    }

    private ArchivoMapa archivoMapa(int nivel) {
        if (nivel < 1 || nivel > archivosMapa.tamanio()) {
            throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
        return archivosMapa.obtener(nivel - 1);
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
