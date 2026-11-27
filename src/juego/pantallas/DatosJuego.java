package juego.pantallas;

import arboles.ArbolBinario;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;
import juego.reglas.Etapa;
import juego.reglas.JuegoException;
import juego.reglas.Partida;
import juego.reglas.Puntaje;
import juego.reglas.Ranking;
import markov.ModeloMarkov;
import persistencia.Repositorio;

import java.util.Random;

/**
 * Datos compartidos entre escenas (se llama DatosJuego para no confundirla con motor.Contexto del kit): lo cargado de los archivos, el modelo de Markov y el azar.
 * Es el único lugar de las pantallas que habla con persistencia.
 */
public class DatosJuego {

    public static final int ORDEN_MARKOV_INICIAL = 3;

    private final Repositorio repositorio;
    /** El mapa completo de la ciudad; cada lugar sabe en qué fase aparece. */
    private final Grafo<Barrio> mapa;
    private final ArbolBinario<Etapa> campania;
    private final Ranking ranking;
    private final ListaEnlazada<String> corpus;
    private final Random azar = new Random();
    private final ListaEnlazada<String> avisos = new ListaEnlazada<>();
    private int ordenMarkov = ORDEN_MARKOV_INICIAL;
    private ModeloMarkov modelo;
    private final SpritesAuto sprites;

    public DatosJuego() {
        this(new Repositorio());
    }

    public DatosJuego(Repositorio repositorio) {
        this.repositorio = repositorio;
        this.mapa = repositorio.cargarMapa();
        this.campania = repositorio.cargarCampania();
        this.ranking = repositorio.cargarRanking();
        this.corpus = repositorio.cargarCorpus();
        avisos.agregarTodos(repositorio.getAvisos());
        for (int f = 1; f <= DatosIniciales.FASES; f++) {
            Grafo<Barrio> parte = mapa.subgrafo(DatosIniciales.lugaresHastaFase(mapa, f));
            if (parte.cantidadVertices() > 1 && !parte.tieneCiclo()) {
                avisos.agregar(Repositorio.ARCHIVO_MAPA + ": la fase " + f
                        + " no tiene circuitos (detección de ciclos): hay lugares sin retorno.");
            }
        }
        this.modelo = crearModelo(ordenMarkov);
        this.sprites = SpritesAuto.cargar(SpritesAuto.CARPETA);
        if (!sprites.isDisponible()) {
            avisos.agregar("sprites: falta " + sprites.getFaltante() + ", se dibuja un auto simple.");
        }
    }

    /** Crea y entrena un modelo de orden k con el corpus cargado. */
    public ModeloMarkov crearModelo(int k) {
        ModeloMarkov m = new ModeloMarkov(k);
        m.entrenar(corpus);
        return m;
    }

    public Partida nuevaPartida() throws JuegoException {
        return new Partida(mapa, campania, modelo, azar);
    }

    /** Agrega el puntaje al ranking (ABB) y guarda ranking.txt. Devuelve true si entró al ranking. */
    public boolean registrarPuntaje(Puntaje puntaje) {
        boolean entro = ranking.agregar(puntaje);
        if (!repositorio.guardarRanking(ranking)) {
            avisos.agregar("ranking.txt: no se pudo guardar el ranking.");
        }
        return entro;
    }

    public void setOrdenMarkov(int k) {
        this.modelo = crearModelo(k); // valida el rango
        this.ordenMarkov = k;
    }

    public int getOrdenMarkov() {
        return ordenMarkov;
    }

    public SpritesAuto getSprites() {
        return sprites;
    }

    public ModeloMarkov getModelo() {
        return modelo;
    }

    /** El mapa completo (las 3 fases). */
    public Grafo<Barrio> getMapa() {
        return mapa;
    }

    public ArbolBinario<Etapa> getCampania() {
        return campania;
    }

    public Ranking getRanking() {
        return ranking;
    }

    public ListaEnlazada<String> getCorpus() {
        return corpus;
    }

    public Random getAzar() {
        return azar;
    }

    public ListaEnlazada<String> getAvisos() {
        return avisos.copia();
    }
}
