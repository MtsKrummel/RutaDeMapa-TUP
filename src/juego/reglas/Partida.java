package juego.reglas;

import arboles.ArbolBinario;
import arboles.NodoBinario;
import estructuras.ColaPrioridad;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import markov.ModeloMarkov;

import java.util.Random;

/**
 * Estado y reglas de una partida. No sabe nada de pantallas ni de archivos.
 *
 * Hay UN SOLO mapa (grafo) que va creciendo:
 *  - fase 1: se ve el Microcentro (6 lugares) y se ofrecen 3 rutas, 30 segundos.
 *  - fase 2: aparece Resistencia (12 lugares), 6 rutas, 20 segundos.
 *  - fase 3: aparece Gran Resistencia (30 lugares), 12 rutas, 10 segundos. Es la última.
 * Lo que se ve en cada fase es un SUBGRAFO INDUCIDO del mapa completo (Grafo.subgrafo).
 *
 * La campaña es un árbol binario: acertar → hijo derecho (el mapa crece), fallar → hijo izquierdo
 * (ronda de rescate en la misma fase y una vida menos). Si se acaba el tiempo, también se pierde una vida.
 *
 * Ronda: el jugador escribe el destino (trie) → se generan N rutas distintas (Dijkstra + N-1 alternativas)
 * → se carga la nafta JUSTA para la más corta → el jugador elige → si eligió una más larga, se queda sin nafta.
 */
public class Partida {

    public static final int VIDAS_INICIALES = 3;
    public static final int COSTO_PISTA = 30;
    public static final int PUNTOS_BASE = 100;
    public static final int PUNTOS_POR_SEGUNDO = 5;
    /** Intentos de generación por cada ruta que hace falta (con 12 rutas: hasta 12 x 30 intentos). */
    private static final int INTENTOS_POR_RUTA = 30;
    private static final double EPSILON = 1e-9;

    private final Grafo<Barrio> mapaCompleto;
    private final ModeloMarkov modelo;
    private final Random azar;
    private final GeneradorRuta generadorOptimo = new RutaMasCorta();
    private final ListaEnlazada<GeneradorRuta> generadoresAlternativos = new ListaEnlazada<>();
    private final GeneradorRuta generadorAlAzar = new RutaAleatoria();
    private final ListaEnlazada<NodoBinario<Etapa>> recorrido = new ListaEnlazada<>();

    /** La parte del mapa que se ve en la fase actual. */
    private Grafo<Barrio> mapa;
    private InterpreteDestino interprete;
    private int fase;
    private int faseMaxima;
    private Expansion ultimaExpansion;
    private Barrio inicio;

    private NodoBinario<Etapa> nodoActual;
    private Barrio posicion;
    private Barrio destino;
    private ListaEnlazada<Ruta> opciones = new ListaEnlazada<>();
    private Ruta rutaOptima;
    private double nafta;
    private ListaEnlazada<Arista<Barrio>> callesConNiebla = new ListaEnlazada<>();
    private boolean rondaEnCurso;
    private boolean pistaUsada;
    private ListaEnlazada<Integer> descartadas = new ListaEnlazada<>();
    private ResultadoRonda ultimoResultado;
    private int puntos;
    private int vidas = VIDAS_INICIALES;
    private int aciertos;
    private int rondasJugadas;
    private boolean terminada;

    /**
     * @param mapaCompleto el mapa con TODOS los lugares; cada lugar sabe en qué fase aparece.
     * @param campania     árbol de rondas (la raíz es la primera ronda).
     */
    public Partida(Grafo<Barrio> mapaCompleto, ArbolBinario<Etapa> campania, ModeloMarkov modelo, Random azar)
            throws JuegoException {
        if (mapaCompleto == null || campania == null || modelo == null || azar == null) {
            throw new IllegalArgumentException("Faltan datos para crear la partida");
        }
        if (campania.estaVacio()) {
            throw new JuegoException("La campaña no tiene etapas");
        }
        this.mapaCompleto = mapaCompleto;
        this.modelo = modelo;
        this.azar = azar;
        generadoresAlternativos.agregar(new RutaMenosCalles());
        generadoresAlternativos.agregar(new RutaConParada());
        generadoresAlternativos.agregar(new RutaDesvio());
        this.nodoActual = campania.getRaiz();
        recorrido.agregar(nodoActual);
        this.fase = getEtapa().getFase();
        this.faseMaxima = fase;
        this.mapa = mapaCompleto.subgrafo(DatosIniciales.lugaresHastaFase(mapaCompleto, fase));
        if (mapa.cantidadVertices() < 2 || mapa.cantidadAristas() == 0) {
            throw new JuegoException("El mapa de la fase " + fase + " necesita al menos dos lugares y una calle");
        }
        this.interprete = new InterpreteDestino(mapa);
        this.inicio = elegirInicio();
        this.posicion = inicio;
        prepararNiebla();
    }

    /** El lugar desde el que se alcanzan más lugares (DFS). Empate: el primero del mapa. */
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

    /** Lugares a los que se puede llegar desde la posición actual (DFS), sin contar la posición. */
    public ListaEnlazada<Barrio> destinosPosibles() {
        ListaEnlazada<Barrio> res = mapa.dfs(posicion);
        res.quitar(posicion);
        return res;
    }

    public Barrio interpretarDestino(String texto) throws DestinoInvalidoException {
        return interprete.interpretar(texto);
    }

    /** Prepara las N rutas hacia el destino (3, 6 o 12 según la fase) y carga la nafta justa. */
    public void prepararRonda(Barrio elegido) throws JuegoException {
        if (terminada) {
            throw new JuegoException("La partida ya terminó");
        }
        if (elegido == null || !mapa.existeVertice(elegido)) {
            throw new DestinoInvalidoException("Ese lugar todavía no está en el mapa");
        }
        if (elegido.equals(posicion)) {
            throw new DestinoInvalidoException("¡Ya estás en " + posicion.getNombre() + "! Elegí otro destino.");
        }
        if (!mapa.esAlcanzable(posicion, elegido)) {
            throw new DestinoInvalidoException("No hay calles que lleguen de " + posicion.getNombre()
                    + " a " + elegido.getNombre() + " (manos únicas).");
        }
        int cantidad = getCantidadRutas();
        Ruta optima = generadorOptimo.generar(mapa, posicion, elegido, azar);
        ListaEnlazada<Ruta> alternativas = buscarAlternativas(optima, elegido, cantidad - 1);
        if (alternativas.tamanio() < cantidad - 1) {
            throw new RutaInexistenteException("Hacia " + elegido.getNombre() + " no hay " + cantidad
                    + " caminos distintos. Probá un lugar más lejos.");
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
        this.descartadas = new ListaEnlazada<>();
        this.ultimoResultado = null;
        this.rondaEnCurso = true;
    }

    /**
     * Junta rutas candidatas, todas distintas y ESTRICTAMENTE más caras que la óptima (así hay una sola respuesta
     * correcta). Primero prueba las tres estrategias "con trampa" (menos calles, con parada, desvío) y después
     * completa con caminos al azar. Junta el doble de las que hacen falta y se queda con las MÁS BARATAS
     * usando la ColaPrioridad: así las alternativas son parecidas a la correcta y no se descartan a ojo.
     */
    private ListaEnlazada<Ruta> buscarAlternativas(Ruta optima, Barrio elegido, int faltan) {
        ListaEnlazada<Ruta> candidatas = new ListaEnlazada<>();
        int buscadas = faltan * 2;
        ListaEnlazada<GeneradorRuta> generadores = generadoresAlternativos.copia();
        generadores.mezclar(azar);
        Iterador<GeneradorRuta> it = generadores.iterador();
        while (it.hayMas()) {
            probar(it.siguiente(), optima, elegido, candidatas);
        }
        for (int intento = 0; intento < INTENTOS_POR_RUTA * faltan && candidatas.tamanio() < buscadas; intento++) {
            probar(generadorAlAzar, optima, elegido, candidatas);
        }
        ColaPrioridad<Ruta> porLitros = new ColaPrioridad<>();
        Iterador<Ruta> ic = candidatas.iterador();
        while (ic.hayMas()) {
            Ruta r = ic.siguiente();
            porLitros.insertar(r, r.getLitros());
        }
        ListaEnlazada<Ruta> elegidas = new ListaEnlazada<>();
        while (!porLitros.estaVacia() && elegidas.tamanio() < faltan) {
            elegidas.agregar(porLitros.extraerMinimo());
        }
        return elegidas;
    }

    private void probar(GeneradorRuta generador, Ruta optima, Barrio elegido, ListaEnlazada<Ruta> candidatas) {
        try {
            Ruta r = generador.generar(mapa, posicion, elegido, azar);
            if (r.getLitros() > optima.getLitros() + EPSILON && !candidatas.contiene(r)) {
                candidatas.agregar(r);
            }
        } catch (RutaInexistenteException e) {
            // esta estrategia no encontró camino: se sigue con la próxima
        }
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

    /** Cuántas rutas descarta la pista: un tercio de las opciones (1, 2 o 4). */
    public int rutasQueDescartaLaPista() {
        return Math.max(1, getCantidadRutas() / 3);
    }

    /**
     * Descarta rutas incorrectas al azar a cambio de puntos. Devuelve cuántas descartó (0 si ya se usó).
     */
    public int usarPista() {
        if (!rondaEnCurso || pistaUsada) {
            return 0;
        }
        ListaEnlazada<Integer> incorrectas = new ListaEnlazada<>();
        for (int i = 0; i < opciones.tamanio(); i++) {
            if (!opciones.obtener(i).equals(rutaOptima)) {
                incorrectas.agregar(i);
            }
        }
        incorrectas.mezclar(azar);
        int cuantas = Math.min(rutasQueDescartaLaPista(), incorrectas.tamanio());
        for (int i = 0; i < cuantas; i++) {
            descartadas.agregar(incorrectas.obtener(i));
        }
        pistaUsada = true;
        return cuantas;
    }

    public boolean isDescartada(int indice) {
        return descartadas.contiene(indice);
    }

    /**
     * El jugador elige la ruta 'indice' (0..N-1). Con indice = -1 se considera que se agotó el tiempo.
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
            ganados = (PUNTOS_BASE + bonusTiempo) * etapa.getMultiplicador();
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

    /** Recorre la ruta gastando nafta y devuelve el último lugar al que llegó entero. */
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
     * Pasa a la ronda siguiente según el último resultado (acierto → derecha, fallo → izquierda).
     * Si la nueva ronda es de otra fase, el mapa crece (ver getUltimaExpansion()).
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
        ultimaExpansion = null;
        if (vidas <= 0 || siguiente == null) {
            terminada = true;
            if (vidas <= 0) {
                return "Te quedaste sin vidas.";
            }
            return acierto ? "¡Recorriste toda Gran Resistencia!" : "Se terminó la campaña.";
        }
        nodoActual = siguiente;
        recorrido.agregar(nodoActual);
        String mensaje = acierto ? "" : "La grúa mágica te devolvió a " + posicion.getNombre() + ".";
        int faseNueva = getEtapa().getFase();
        if (faseNueva != fase) {
            cambiarFase(faseNueva);
            if (ultimaExpansion != null) {
                mensaje = "¡La ciudad creció! Ahora hay " + mapa.cantidadVertices() + " lugares y "
                        + getCantidadRutas() + " rutas para elegir.";
            }
        }
        prepararNiebla();
        if (destinosPosibles().estaVacia()) {
            posicion = inicio;
            return "Desde ahí no sale ninguna calle: la grúa mágica te llevó a " + inicio.getNombre() + ".";
        }
        return mensaje;
    }

    /** Cambia la parte visible del mapa. Si crece, calcula las capas de lugares nuevos (BFS) para la animación. */
    private void cambiarFase(int faseNueva) {
        ListaEnlazada<Barrio> viejos = mapa.vertices();
        Grafo<Barrio> nuevo = mapaCompleto.subgrafo(DatosIniciales.lugaresHastaFase(mapaCompleto, faseNueva));
        if (nuevo.cantidadVertices() < 2 || nuevo.cantidadAristas() == 0) {
            return; // el archivo no trae lugares de esa fase: se sigue jugando en el mapa actual
        }
        if (faseNueva > fase) {
            ultimaExpansion = Expansion.calcular(nuevo, viejos, fase, faseNueva);
        }
        mapa = nuevo;
        fase = faseNueva;
        faseMaxima = Math.max(faseMaxima, fase);
        interprete = new InterpreteDestino(mapa);
        inicio = elegirInicio();
        if (!mapa.existeVertice(posicion)) {
            posicion = inicio;
        }
    }

    /** Solo para pruebas del mismo paquete: pone el auto en otro lugar del mapa visible. */
    void ubicarEn(Barrio lugar) {
        if (!mapa.existeVertice(lugar)) {
            throw new IllegalArgumentException("Ese lugar no está en el mapa visible: " + lugar);
        }
        posicion = mapa.obtenerVertice(lugar);
    }

    // ------------------------------------------------------------------ consultas

    public boolean tieneNiebla(Arista<Barrio> calle) {
        return callesConNiebla.contiene(calle);
    }

    /** La parte del mapa que se ve ahora. */
    public Grafo<Barrio> getMapa() {
        return mapa;
    }

    public Grafo<Barrio> getMapaCompleto() {
        return mapaCompleto;
    }

    public int getFase() {
        return fase;
    }

    /** La fase más alta a la que llegó el jugador (es lo que se guarda en el ranking). */
    public int getFaseMaxima() {
        return faseMaxima;
    }

    public String getNombreFase() {
        return DatosIniciales.nombreFase(fase);
    }

    /** Cuántas rutas se ofrecen en esta ronda: 3, 6 o 12. */
    public int getCantidadRutas() {
        return getEtapa().getCantidadRutas();
    }

    /** Cómo creció el mapa en el último avance, o null si no creció. */
    public Expansion getUltimaExpansion() {
        return ultimaExpansion;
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

    /** true si terminó con vidas: completó la última fase. */
    public boolean isGanada() {
        return terminada && vidas > 0;
    }

    public InterpreteDestino getInterprete() {
        return interprete;
    }

    /** Validación del mapa con detección de ciclos: sin circuitos habría lugares sin retorno. */
    public boolean mapaTieneCircuitos() {
        return mapa.tieneCiclo();
    }
}
