package juego.reglas;

import arboles.ArbolBinario;
import arboles.NodoBinario;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import markov.ModeloMarkov;

import java.util.Random;

/**
 * Estado y reglas de una partida. No sabe nada de pantallas ni de archivos.
 *
 * El estado de la partida ES el grafo y el árbol:
 *  - posición del auto = un vértice del grafo; destinos posibles = barrios alcanzables (DFS).
 *  - etapa actual = un nodo del árbol de campaña; acertar → hijo derecho, fallar → hijo izquierdo.
 *
 * Ronda: el jugador escribe el destino (trie) → se generan 3 rutas distintas (Dijkstra + 2 alternativas)
 * → se carga la nafta JUSTA para la más corta → el jugador elige → si eligió una más larga, se queda sin nafta.
 */
public class Partida {

    public static final int VIDAS_INICIALES = 3;
    public static final int COSTO_PISTA = 30;
    public static final int PUNTOS_BASE = 100;
    public static final int PUNTOS_POR_SEGUNDO = 5;
    public static final int OPCIONES = 3;
    private static final double EPSILON = 1e-9;
    private static final int INTENTOS_ALTERNATIVAS = 6;

    private final Grafo<Barrio> mapa;
    private final ModeloMarkov modelo;
    private final Random azar;
    private final InterpreteDestino interprete;
    private final GeneradorRuta generadorOptimo = new RutaMasCorta();
    private final ListaEnlazada<GeneradorRuta> generadoresAlternativos = new ListaEnlazada<>();
    private final ListaEnlazada<NodoBinario<Etapa>> recorrido = new ListaEnlazada<>();
    private final Nivel nivel;
    private final Barrio inicio;

    private NodoBinario<Etapa> nodoActual;
    private Barrio posicion;
    private Barrio destino;
    private ListaEnlazada<Ruta> opciones = new ListaEnlazada<>();
    private Ruta rutaOptima;
    private double nafta;
    private ListaEnlazada<Arista<Barrio>> callesConNiebla = new ListaEnlazada<>();
    private boolean rondaEnCurso;
    private boolean pistaUsada;
    private int rutaDescartada = -1;
    private ResultadoRonda ultimoResultado;
    private int puntos;
    private int vidas = VIDAS_INICIALES;
    private int aciertos;
    private int rondasJugadas;
    private boolean terminada;

    /** Partida sobre un mapa suelto (se lo trata como nivel 1). La usan las pruebas. */
    public Partida(Grafo<Barrio> mapa, ArbolBinario<Etapa> campania, ModeloMarkov modelo, Random azar)
            throws JuegoException {
        this(new Nivel(1, "Ciudad", "", mapa), campania, modelo, azar);
    }

    /** Partida en un nivel: la ciudad (grafo) del nivel y su multiplicador de puntos. */
    public Partida(Nivel nivel, ArbolBinario<Etapa> campania, ModeloMarkov modelo, Random azar)
            throws JuegoException {
        if (nivel == null || campania == null || modelo == null || azar == null) {
            throw new IllegalArgumentException("Faltan datos para crear la partida");
        }
        Grafo<Barrio> mapa = nivel.getMapa();
        if (mapa == null) {
            throw new IllegalArgumentException("Faltan datos para crear la partida");
        }
        if (campania.estaVacio()) {
            throw new JuegoException("La campaña no tiene etapas");
        }
        if (mapa.cantidadVertices() < 2 || mapa.cantidadAristas() == 0) {
            throw new JuegoException("El mapa necesita al menos dos barrios y una calle");
        }
        this.nivel = nivel;
        this.mapa = mapa;
        this.modelo = modelo;
        this.azar = azar;
        this.interprete = new InterpreteDestino(mapa);
        generadoresAlternativos.agregar(new RutaMenosCalles());
        generadoresAlternativos.agregar(new RutaConParada());
        generadoresAlternativos.agregar(new RutaDesvio());
        this.nodoActual = campania.getRaiz();
        recorrido.agregar(nodoActual);
        this.inicio = elegirInicio();
        this.posicion = inicio;
        prepararNiebla();
    }

    /** El barrio desde el que se alcanzan más barrios (DFS). Empate: el primero del mapa. */
    private Barrio elegirInicio() {
        Barrio mejor = null;
        int mejorCantidad = -1;
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            int alcanzables = mapa.dfs(b).tamanio();
            if (alcanzables > mejorCantidad) {
                mejor = b;
                mejorCantidad = alcanzables;
            }
        }
        return mejor;
    }

    /** Elige al azar qué calles quedan con niebla en esta etapa (según el % de la etapa). */
    private void prepararNiebla() {
        callesConNiebla = new ListaEnlazada<>();
        int porcentaje = getEtapa().getNiebla();
        Iterador<Arista<Barrio>> it = mapa.aristas().iterador();
        while (it.hayMas()) {
            Arista<Barrio> a = it.siguiente();
            if (azar.nextInt(100) < porcentaje) {
                callesConNiebla.agregar(a);
            }
        }
    }

    // ------------------------------------------------------------------ elegir destino

    /** Barrios a los que se puede llegar desde la posición actual (DFS), sin contar la posición. */
    public ListaEnlazada<Barrio> destinosPosibles() {
        ListaEnlazada<Barrio> res = mapa.dfs(posicion);
        res.quitar(posicion);
        return res;
    }

    public Barrio interpretarDestino(String texto) throws DestinoInvalidoException {
        return interprete.interpretar(texto);
    }

    /** Prepara las tres rutas hacia el destino y carga la nafta justa. */
    public void prepararRonda(Barrio elegido) throws JuegoException {
        if (terminada) {
            throw new JuegoException("La partida ya terminó");
        }
        if (elegido == null || !mapa.existeVertice(elegido)) {
            throw new DestinoInvalidoException("Ese barrio no está en el mapa");
        }
        if (elegido.equals(posicion)) {
            throw new DestinoInvalidoException("¡Ya estás en " + posicion.getNombre() + "! Elegí otro destino.");
        }
        if (!mapa.esAlcanzable(posicion, elegido)) {
            throw new DestinoInvalidoException("No hay calles que lleguen de " + posicion.getNombre()
                    + " a " + elegido.getNombre() + " (manos únicas).");
        }
        Ruta optima = generadorOptimo.generar(mapa, posicion, elegido, azar);
        ListaEnlazada<Ruta> alternativas = buscarAlternativas(optima, elegido);
        if (alternativas.tamanio() < OPCIONES - 1) {
            throw new RutaInexistenteException("Hacia " + elegido.getNombre()
                    + " no hay " + OPCIONES + " caminos distintos. Probá otro destino.");
        }
        opciones = new ListaEnlazada<>();
        opciones.agregar(optima);
        opciones.agregarTodos(alternativas);
        opciones.mezclar(azar);
        Iterador<Ruta> it = opciones.iterador();
        while (it.hayMas()) {
            it.siguiente().setNombre(prefijoRuta() + modelo.generar(azar).getTexto());
        }
        this.destino = elegido;
        this.rutaOptima = optima;
        this.nafta = optima.getLitros();
        this.pistaUsada = false;
        this.rutaDescartada = -1;
        this.ultimoResultado = null;
        this.rondaEnCurso = true;
    }

    /**
     * Pide rutas a los generadores alternativos (en orden aleatorio) hasta tener dos válidas:
     * distintas entre sí y ESTRICTAMENTE más caras que la óptima (así hay una sola respuesta correcta).
     */
    private ListaEnlazada<Ruta> buscarAlternativas(Ruta optima, Barrio elegido) {
        ListaEnlazada<Ruta> res = new ListaEnlazada<>();
        for (int intento = 0; intento < INTENTOS_ALTERNATIVAS && res.tamanio() < OPCIONES - 1; intento++) {
            ListaEnlazada<GeneradorRuta> generadores = generadoresAlternativos.copia();
            generadores.mezclar(azar);
            Iterador<GeneradorRuta> it = generadores.iterador();
            while (it.hayMas() && res.tamanio() < OPCIONES - 1) {
                try {
                    Ruta r = it.siguiente().generar(mapa, posicion, elegido, azar);
                    if (r.getLitros() > optima.getLitros() + EPSILON && !res.contiene(r)) {
                        res.agregar(r);
                    }
                } catch (RutaInexistenteException e) {
                    // esta estrategia no encontró camino: se prueba con la siguiente
                }
            }
        }
        return res;
    }

    private String prefijoRuta() {
        switch (azar.nextInt(4)) {
            case 0: return "Senda ";
            case 1: return "Camino de ";
            case 2: return "Paso ";
            default: return "Vía ";
        }
    }

    // ------------------------------------------------------------------ elegir ruta

    /** Descarta una ruta incorrecta a cambio de puntos. Devuelve el índice descartado o -1. */
    public int usarPista() {
        if (!rondaEnCurso || pistaUsada) {
            return -1;
        }
        ListaEnlazada<Integer> incorrectas = new ListaEnlazada<>();
        for (int i = 0; i < opciones.tamanio(); i++) {
            if (!opciones.obtener(i).equals(rutaOptima)) {
                incorrectas.agregar(i);
            }
        }
        rutaDescartada = incorrectas.obtener(azar.nextInt(incorrectas.tamanio()));
        pistaUsada = true;
        return rutaDescartada;
    }

    /**
     * El jugador elige la ruta 'indice' (0..2). Con indice = -1 se considera que se agotó el tiempo.
     * Acierta si la ruta gasta como mucho la nafta cargada (empates con la óptima también valen).
     */
    public ResultadoRonda elegirRuta(int indice, double segundosRestantes) {
        if (!rondaEnCurso) {
            throw new IllegalStateException("No hay una ronda en curso");
        }
        rondaEnCurso = false;
        rondasJugadas++;
        Etapa etapa = getEtapa();
        if (indice < 0 || indice >= opciones.tamanio()) {
            vidas--;
            ultimoResultado = new ResultadoRonda(false, true, null, rutaOptima, nafta, posicion, 0);
            return ultimoResultado;
        }
        Ruta elegida = opciones.obtener(indice);
        boolean acierto = elegida.getLitros() <= nafta + EPSILON;
        int ganados = 0;
        if (acierto) {
            int bonusTiempo = (int) Math.max(0, segundosRestantes) * PUNTOS_POR_SEGUNDO;
            ganados = (PUNTOS_BASE + bonusTiempo) * etapa.getMultiplicador() * nivel.getMultiplicador();
            if (pistaUsada) {
                ganados = Math.max(0, ganados - COSTO_PISTA);
            }
            puntos += ganados;
            aciertos++;
        } else {
            vidas--;
        }
        ultimoResultado = new ResultadoRonda(acierto, false, elegida, rutaOptima, nafta,
                ultimoBarrioAlcanzado(elegida), ganados);
        return ultimoResultado;
    }

    /** Recorre la ruta gastando nafta y devuelve el último barrio al que llegó entero. */
    private Barrio ultimoBarrioAlcanzado(Ruta ruta) {
        Iterador<Barrio> it = ruta.getBarrios().iterador();
        Barrio anterior = it.siguiente();
        double restante = nafta;
        while (it.hayMas()) {
            Barrio siguiente = it.siguiente();
            restante -= mapa.peso(anterior, siguiente);
            if (restante < -EPSILON) {
                return anterior;
            }
            anterior = siguiente;
        }
        return anterior;
    }

    /**
     * Pasa a la etapa siguiente según el último resultado (acierto → derecha, fallo → izquierda).
     * Devuelve un mensaje para mostrar ("" si no hay nada especial).
     */
    public String avanzarEtapa() {
        if (ultimoResultado == null) {
            throw new IllegalStateException("Primero hay que jugar la ronda");
        }
        boolean acierto = ultimoResultado.isAcierto();
        if (acierto) {
            posicion = destino;
        }
        NodoBinario<Etapa> siguiente = acierto ? nodoActual.getDerecho() : nodoActual.getIzquierdo();
        ultimoResultado = null;
        opciones = new ListaEnlazada<>();
        if (vidas <= 0 || siguiente == null) {
            terminada = true;
            return vidas <= 0 ? "Te quedaste sin vidas." : "¡Completaste la campaña!";
        }
        nodoActual = siguiente;
        recorrido.agregar(nodoActual);
        prepararNiebla();
        if (destinosPosibles().estaVacia()) {
            posicion = inicio;
            return "Desde ahí no sale ninguna calle: la grúa mágica te llevó a " + inicio.getNombre() + ".";
        }
        return acierto ? "" : "La grúa mágica te devolvió a " + posicion.getNombre() + ".";
    }

    // ------------------------------------------------------------------ consultas

    public boolean tieneNiebla(Arista<Barrio> calle) {
        return callesConNiebla.contiene(calle);
    }

    public Grafo<Barrio> getMapa() {
        return mapa;
    }

    public Etapa getEtapa() {
        return nodoActual.getDato();
    }

    public NodoBinario<Etapa> getNodoActual() {
        return nodoActual;
    }

    public ListaEnlazada<NodoBinario<Etapa>> getRecorrido() {
        return recorrido.copia();
    }

    public int getNumeroEtapa() {
        return recorrido.tamanio();
    }

    public Barrio getPosicion() {
        return posicion;
    }

    public Barrio getDestino() {
        return destino;
    }

    public ListaEnlazada<Ruta> getOpciones() {
        return opciones.copia();
    }

    public Ruta getRutaOptima() {
        return rutaOptima;
    }

    public double getNafta() {
        return nafta;
    }

    public boolean isPistaUsada() {
        return pistaUsada;
    }

    public int getRutaDescartada() {
        return rutaDescartada;
    }

    public boolean isRondaEnCurso() {
        return rondaEnCurso;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getVidas() {
        return vidas;
    }

    public int getAciertos() {
        return aciertos;
    }

    public int getRondasJugadas() {
        return rondasJugadas;
    }

    public boolean isTerminada() {
        return terminada;
    }

    /** Nombre de la ciudad del nivel (ej.: "Gran Resistencia"). */
    public String getNombreCiudad() {
        return nivel.getNombre();
    }

    public Nivel getNivel() {
        return nivel;
    }

    public InterpreteDestino getInterprete() {
        return interprete;
    }

    /** Validación del mapa con detección de ciclos: sin circuitos habría barrios sin retorno. */
    public boolean mapaTieneCircuitos() {
        return mapa.tieneCiclo();
    }
}
