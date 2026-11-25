package juego.pantallas;

import arboles.ArbolBinario;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;
import juego.reglas.Etapa;
import juego.reglas.JuegoException;
import juego.reglas.Nivel;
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
    /** Los tres niveles (ciudades). Posición 0 = nivel 1. */
    private final ListaEnlazada<Nivel> niveles = new ListaEnlazada<>();
    private int nivelElegido = 1;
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
        for (int n = 1; n <= DatosIniciales.CANTIDAD_NIVELES; n++) {
            niveles.agregar(new Nivel(n, DatosIniciales.nombreNivel(n), DatosIniciales.descripcionNivel(n),
                    repositorio.cargarMapa(n)));
        }
        this.campania = repositorio.cargarCampania();
        this.ranking = repositorio.cargarRanking();
        this.corpus = repositorio.cargarCorpus();
        avisos.agregarTodos(repositorio.getAvisos());
        for (int n = 1; n <= niveles.tamanio(); n++) {
            if (!getNivel(n).getMapa().tieneCiclo()) {
                avisos.agregar(Repositorio.nombreArchivoMapa(n)
                        + ": no tiene circuitos (detección de ciclos): hay lugares sin retorno.");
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
        return new Partida(getNivelElegido(), campania, modelo, azar);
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

    public Nivel getNivel(int numero) {
        if (numero < 1 || numero > niveles.tamanio()) {
            throw new IllegalArgumentException("Nivel inexistente: " + numero);
        }
        return niveles.obtener(numero - 1);
    }

    public int cantidadNiveles() {
        return niveles.tamanio();
    }

    public Nivel getNivelElegido() {
        return getNivel(nivelElegido);
    }

    public void elegirNivel(int numero) {
        getNivel(numero); // valida
        this.nivelElegido = numero;
    }

    public Grafo<Barrio> getMapa() {
        return getNivelElegido().getMapa();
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
