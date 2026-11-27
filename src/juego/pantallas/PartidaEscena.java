package juego.pantallas;

import estructuras.ColaEnlazada;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.Etapa;
import juego.reglas.Expansion;
import juego.reglas.JuegoException;
import juego.reglas.Partida;
import juego.reglas.ResultadoRonda;
import juego.reglas.Ruta;
import tokens.Token;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;

/**
 * Escena 2: la partida. Cinco momentos:
 *  DESTINO    el jugador escribe a dónde ir (trie: tokens y autocompletado). Lugares inalcanzables en gris (DFS).
 *  RUTAS      3, 6 o 12 rutas (según la fase), nafta justa para la más corta (Dijkstra), cuenta regresiva.
 *  VIAJE      el auto recorre la ruta elegida; los lugares pendientes están en una Cola. Si se acaba la nafta, se frena.
 *  RESULTADO  se muestra la ruta correcta y los puntos; Enter pasa a la ronda siguiente del árbol de campaña.
 *  EXPANSION  si acertó y cambió de fase: la cámara se aleja y los lugares nuevos aparecen por capas (BFS).
 *
 * Coordenadas: los lugares tienen una posición fija en el "mundo" (la grilla de 30 lugares). Una CÁMARA
 * (centro + escala) la pasa a la pantalla, así en la fase 1 se ve el Microcentro de cerca y después se aleja.
 */
public class PartidaEscena extends EscenaJuego {

    private enum Momento { DESTINO, RUTAS, VIAJE, RESULTADO, EXPANSION }

    private static final int MAPA_ANCHO = 680;
    private static final int HUD_ALTO = 50;
    private static final int BARRA_Y = 615;
    private static final int PANEL_X = 690;
    private static final int PANEL_ANCHO = 300;
    private static final double MAPA_CX = MAPA_ANCHO / 2.0;
    private static final double MAPA_CY = (HUD_ALTO + BARRA_Y) / 2.0;
    /** Espacio libre alrededor de los lugares al encuadrar la cámara. */
    private static final int MARGEN_CAMARA = 60;
    private static final double ESCALA_MAXIMA = 2.2;
    /** Con más de este número de lugares, los círculos y los textos se dibujan más chicos. */
    private static final int LUGARES_MAPA_GRANDE = 20;
    private static final int TARJETAS_Y = 160;
    private static final int TARJETAS_FIN = 552;
    private static final int TARJETA_SEPARACION_MAXIMA = 122;
    private static final double VELOCIDAD = 170; // píxeles por segundo
    private static final int LARGO_MAXIMO_ENTRADA = 40;
    // animación de expansión (segundos)
    private static final double DURACION_CAMARA = 1.2;
    private static final double ENTRE_CAPAS = 0.55;
    private static final double DURACION_APARICION = 0.5;
    private static final double PAUSA_FINAL = 0.9;

    private final DatosJuego datos;
    private final Partida partida;
    private Grafo<Barrio> mapa;
    private int radio;
    private int fuenteLugar;
    private int fuenteLitros;

    // cámara: centro (en coordenadas del mundo) y escala. "desde" y "hasta" son para la animación.
    private double camX;
    private double camY;
    private double camEscala = 1;
    private double desdeX;
    private double desdeY;
    private double desdeEscala;
    private double hastaX;
    private double hastaY;
    private double hastaEscala;

    private Momento momento = Momento.DESTINO;
    private String entrada = "";
    private String mensaje = "";
    private boolean mensajeEsError;
    private String banner = "";
    private double bannerTiempo;
    private double reloj;
    private double tiempoRestante;
    private int resaltada = -1;
    private int elegida = -1;
    private ResultadoRonda resultado;
    private ListaEnlazada<Barrio> alcanzables = new ListaEnlazada<>();

    // estado de la expansión
    private Expansion expansion;
    private double tiempoExpansion;
    private String mensajeExpansion = "";

    // estado del viaje (posiciones en coordenadas del mundo)
    private ColaEnlazada<Barrio> pendientes = new ColaEnlazada<>();
    private Barrio tramoDesde;
    private Barrio tramoHasta;
    private double tramoLitros;
    private double progreso;
    private double combustible;
    private boolean sinNafta;
    private double pausa;
    private double autoX;
    private double autoY;
    private double autoAngulo;
    /** Hacia dónde mira el Falcon y cuánto tiempo lleva andando (para elegir el cuadro de la animación). */
    private DireccionAuto direccion = DireccionAuto.DERECHA;
    private double tiempoAnimacion;

    public PartidaEscena(DatosJuego datos, Partida partida) {
        this.datos = datos;
        this.partida = partida;
        usarMapa(partida.getMapa());
        camX = hastaX;
        camY = hastaY;
        camEscala = hastaEscala;
    }

    /** Toma la parte visible del mapa: ajusta tamaños y calcula el encuadre de la cámara ("hasta"). */
    private void usarMapa(Grafo<Barrio> nuevo) {
        this.mapa = nuevo;
        boolean grande = mapa.cantidadVertices() > LUGARES_MAPA_GRANDE;
        this.radio = grande ? 10 : 14;
        this.fuenteLugar = grande ? 10 : 12;
        this.fuenteLitros = grande ? 9 : 11;
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            minX = Math.min(minX, b.getX());
            maxX = Math.max(maxX, b.getX());
            minY = Math.min(minY, b.getY());
            maxY = Math.max(maxY, b.getY());
        }
        double anchoUtil = MAPA_ANCHO - 2.0 * MARGEN_CAMARA;
        double altoUtil = BARRA_Y - HUD_ALTO - 2.0 * MARGEN_CAMARA;
        hastaEscala = Math.min(ESCALA_MAXIMA, Math.min(anchoUtil / Math.max(1, maxX - minX),
                altoUtil / Math.max(1, maxY - minY)));
        hastaX = (minX + maxX) / 2;
        hastaY = (minY + maxY) / 2;
    }

    // ------------------------------------------------------------------ cámara

    private double sx(double x) {
        return MAPA_CX + (x - camX) * camEscala;
    }

    private double sy(double y) {
        return MAPA_CY + (y - camY) * camEscala;
    }

    private int px(Barrio b) {
        return (int) Math.round(sx(b.getX()));
    }

    private int py(Barrio b) {
        return (int) Math.round(sy(b.getY()));
    }

    @Override
    public void alEntrar() {
        empezarDestino("");
    }

    private void empezarDestino(String extra) {
        momento = Momento.DESTINO;
        entrada = "";
        resultado = null;
        elegida = -1;
        resaltada = -1;
        alcanzables = partida.destinosPosibles();
        Etapa e = partida.getEtapa();
        banner = "Ronda " + partida.getNumeroEtapa() + ": " + e.getNombre() + "  ·  " + e.getCantidadRutas()
                + " rutas  ·  " + e.getSegundos() + " s  ·  x" + e.getMultiplicador()
                + (e.getNiebla() > 0 ? "  ·  niebla " + e.getNiebla() + "%" : "");
        bannerTiempo = 3.5;
        mostrarMensaje(extra.isEmpty() ? "¿A qué parte de la ciudad querés ir?" : extra, false);
        ubicarAutoEn(partida.getPosicion());
    }

    private void mostrarMensaje(String texto, boolean esError) {
        mensaje = texto;
        mensajeEsError = esError;
    }

    // ================================================================== lógica

    @Override
    protected void actualizarEscena(double dt) {
        reloj += dt;
        if (bannerTiempo > 0) {
            bannerTiempo -= dt;
        }
        if (momento == Momento.RUTAS) {
            tiempoRestante -= dt;
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                elegirRuta(-1);
            }
        } else if (momento == Momento.VIAJE) {
            avanzarViaje(dt);
        } else if (momento == Momento.EXPANSION) {
            tiempoExpansion += dt;
            double t = suave(Math.min(1, tiempoExpansion / DURACION_CAMARA));
            camX = desdeX + (hastaX - desdeX) * t;
            camY = desdeY + (hastaY - desdeY) * t;
            camEscala = desdeEscala + (hastaEscala - desdeEscala) * t;
            if (tiempoExpansion >= duracionExpansion()) {
                terminarExpansion();
            }
        }
    }

    private void confirmarDestino() {
        try {
            Barrio destino = partida.interpretarDestino(entrada);
            partida.prepararRonda(destino);
            momento = Momento.RUTAS;
            tiempoRestante = partida.getEtapa().getSegundos();
            resaltada = -1;
            mostrarMensaje("¿Cuál gasta menos nafta? Elegí con su letra (A-" + letra(partida.getCantidadRutas() - 1)
                    + "), con ↑ ↓ y Enter, o con un click.", false);
        } catch (JuegoException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void elegirRuta(int indice) {
        if (momento != Momento.RUTAS) {
            return;
        }
        if (indice >= 0 && partida.isDescartada(indice)) {
            mostrarMensaje("Esa ruta ya la descartó la pista: elegí otra.", true);
            return;
        }
        elegida = indice;
        resultado = partida.elegirRuta(indice, tiempoRestante);
        if (resultado.isTiempoAgotado()) {
            combustible = resultado.getNafta(); // no arrancó: el tanque sigue lleno
            sinNafta = false;
            momento = Momento.RESULTADO;
            mostrarMensaje(resultado.mensaje() + " Perdiste una vida.", true);
            return;
        }
        // Simulación del viaje: los lugares que faltan visitar van a una Cola (FIFO)
        pendientes = new ColaEnlazada<>();
        Iterador<Barrio> it = resultado.getElegida().getBarrios().iterador();
        tramoHasta = it.siguiente();
        while (it.hayMas()) {
            pendientes.encolar(it.siguiente());
        }
        combustible = resultado.getNafta();
        sinNafta = false;
        pausa = 0;
        siguienteTramo();
        momento = Momento.VIAJE;
        mostrarMensaje("En viaje... (Enter para saltar la animación)", false);
    }

    private void siguienteTramo() {
        tramoDesde = tramoHasta;
        tramoHasta = pendientes.desencolar();
        tramoLitros = mapa.peso(tramoDesde, tramoHasta);
        progreso = 0;
        autoAngulo = Math.atan2(tramoHasta.getY() - tramoDesde.getY(), tramoHasta.getX() - tramoDesde.getX());
        direccion = DireccionAuto.segun(tramoHasta.getX() - tramoDesde.getX(), tramoHasta.getY() - tramoDesde.getY());
    }

    private void avanzarViaje(double dt) {
        if (pausa > 0) {
            pausa -= dt;
            if (pausa <= 0) {
                terminarViaje();
            }
            return;
        }
        tiempoAnimacion += dt; // solo avanza mientras el auto se mueve: estacionado queda en el cuadro 0
        double largo = Math.max(1, distancia(tramoDesde, tramoHasta) * camEscala);
        double avance = Math.min(VELOCIDAD * dt / largo, 1 - progreso);
        double gasto = avance * tramoLitros;
        if (gasto > combustible + 1e-9) {
            progreso += combustible / tramoLitros;
            combustible = 0;
            sinNafta = true;
            pausa = 1.2;
        } else {
            combustible -= gasto;
            progreso += avance;
        }
        autoX = tramoDesde.getX() + (tramoHasta.getX() - tramoDesde.getX()) * progreso;
        autoY = tramoDesde.getY() + (tramoHasta.getY() - tramoDesde.getY()) * progreso;
        if (!sinNafta && progreso >= 1 - 1e-9) {
            if (pendientes.estaVacia()) {
                pausa = 0.8;
            } else {
                siguienteTramo();
            }
        }
    }

    private void terminarViaje() {
        momento = Momento.RESULTADO;
        mostrarMensaje(resultado.mensaje() + (resultado.isAcierto() ? "" : " Perdiste una vida."), !resultado.isAcierto());
    }

    private void continuar() {
        String extra = partida.avanzarEtapa();
        if (partida.isTerminada()) {
            irA(new FinEscena(datos, partida, extra));
        } else if (partida.getUltimaExpansion() != null) {
            empezarExpansion(partida.getUltimaExpansion(), extra);
        } else {
            empezarDestino(extra);
        }
    }

    // ------------------------------------------------------------------ expansión del mapa

    private void empezarExpansion(Expansion e, String texto) {
        expansion = e;
        mensajeExpansion = texto;
        desdeX = camX;
        desdeY = camY;
        desdeEscala = camEscala;
        usarMapa(partida.getMapa());
        tiempoExpansion = 0;
        momento = Momento.EXPANSION;
        ubicarAutoEn(partida.getPosicion());
        mostrarMensaje("La ciudad crece... (Enter para saltar)", false);
    }

    private double duracionExpansion() {
        return DURACION_CAMARA + Math.max(0, expansion.cantidadCapas() - 1) * ENTRE_CAPAS + DURACION_APARICION + PAUSA_FINAL;
    }

    private void terminarExpansion() {
        camX = hastaX;
        camY = hastaY;
        camEscala = hastaEscala;
        expansion = null;
        empezarDestino(mensajeExpansion);
        banner = "Fase " + partida.getFase() + ": " + partida.getNombreFase() + "  ·  " + mapa.cantidadVertices()
                + " lugares  ·  " + partida.getCantidadRutas() + " rutas  ·  " + partida.getEtapa().getSegundos() + " s";
        bannerTiempo = 4;
    }

    /** Cuánto apareció un lugar en la animación: 0 = todavía no, 1 = completo. Los viejos siempre valen 1. */
    private double aparicion(Barrio b) {
        if (momento != Momento.EXPANSION || expansion == null) {
            return 1;
        }
        int capa = expansion.capaDe(b);
        if (capa < 0) {
            return 1;
        }
        double inicio = DURACION_CAMARA + capa * ENTRE_CAPAS;
        return Math.max(0, Math.min(1, (tiempoExpansion - inicio) / DURACION_APARICION));
    }

    /** Curva suave (empieza y termina despacio). */
    private static double suave(double t) {
        return t * t * (3 - 2 * t);
    }

    /** Crece un poco de más y vuelve: efecto "pop" al aparecer un lugar. */
    private static double rebote(double t) {
        double c = 1.7;
        double u = t - 1;
        return 1 + (c + 1) * u * u * u + c * u * u;
    }

    private void ubicarAutoEn(Barrio b) {
        autoX = b.getX();
        autoY = b.getY();
    }

    private static double distancia(Barrio a, Barrio b) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    private static char letra(int indice) {
        return (char) ('A' + indice);
    }

    // ================================================================== entrada

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_ESCAPE) {
            irA(new MenuEscena(datos));
            return;
        }
        switch (momento) {
            case DESTINO:
                if (codigo == KeyEvent.VK_ENTER) {
                    confirmarDestino();
                } else if (codigo == KeyEvent.VK_BACK_SPACE && !entrada.isEmpty()) {
                    entrada = entrada.substring(0, entrada.length() - 1);
                } else if (codigo == KeyEvent.VK_RIGHT || codigo == KeyEvent.VK_TAB) {
                    entrada = partida.getInterprete().autocompletar(entrada);
                }
                break;
            case RUTAS:
                teclaEnRutas(codigo);
                break;
            case VIAJE:
                if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
                    terminarViaje();
                    ubicarAutoEn(resultado.isAcierto() ? resultado.getElegida().getDestino()
                            : resultado.getUltimoBarrioAlcanzado());
                }
                break;
            case EXPANSION:
                if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
                    terminarExpansion();
                }
                break;
            default:
                if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
                    continuar();
                }
        }
    }

    /** Letras A..L eligen la ruta; 1..9 también sirven; ↑ ↓ mueven el resaltado y Enter lo elige; P = pista. */
    private void teclaEnRutas(int codigo) {
        int cantidad = partida.getCantidadRutas();
        if (codigo == KeyEvent.VK_P) {
            int descartadas = partida.usarPista();
            if (descartadas > 0) {
                mostrarMensaje("Pista: " + (descartadas == 1 ? "se tachó 1 ruta que NO es" : "se tacharon " + descartadas
                        + " rutas que NO son") + " la más corta (-" + Partida.COSTO_PISTA + " puntos si acertás).", false);
            }
        } else if (codigo >= KeyEvent.VK_A && codigo < KeyEvent.VK_A + cantidad) {
            elegirRuta(codigo - KeyEvent.VK_A);
        } else if (codigo >= KeyEvent.VK_1 && codigo <= KeyEvent.VK_9 && codigo - KeyEvent.VK_1 < cantidad) {
            elegirRuta(codigo - KeyEvent.VK_1);
        } else if (codigo >= KeyEvent.VK_NUMPAD1 && codigo <= KeyEvent.VK_NUMPAD9 && codigo - KeyEvent.VK_NUMPAD1 < cantidad) {
            elegirRuta(codigo - KeyEvent.VK_NUMPAD1);
        } else if (codigo == KeyEvent.VK_DOWN) {
            resaltada = (resaltada + 1) % cantidad;
        } else if (codigo == KeyEvent.VK_UP) {
            resaltada = resaltada <= 0 ? cantidad - 1 : resaltada - 1;
        } else if (codigo == KeyEvent.VK_ENTER && resaltada >= 0) {
            elegirRuta(resaltada);
        }
    }

    @Override
    public void caracterEscrito(char c) {
        if (momento == Momento.DESTINO && (Character.isLetterOrDigit(c) || c == ' ') && entrada.length() < LARGO_MAXIMO_ENTRADA) {
            entrada += c;
        }
    }

    @Override
    public void click(int x, int y) {
        if (momento == Momento.DESTINO) {
            Barrio b = barrioEn(x, y);
            if (b != null) {
                entrada = "llevame a " + b.getNombre();
                confirmarDestino();
            }
        } else if (momento == Momento.RUTAS) {
            int i = tarjetaEn(x, y);
            if (i >= 0) {
                elegirRuta(i);
            }
        } else if (momento == Momento.RESULTADO) {
            continuar();
        } else if (momento == Momento.EXPANSION) {
            terminarExpansion();
        }
    }

    @Override
    public void mouseMovido(int x, int y) {
        if (momento == Momento.RUTAS) {
            int i = tarjetaEn(x, y);
            if (i >= 0) {
                resaltada = i;
            }
        }
    }

    private Barrio barrioEn(int x, int y) {
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            int dx = px(b) - x;
            int dy = py(b) - y;
            if (dx * dx + dy * dy <= (radio + 6) * (radio + 6)) {
                return b;
            }
        }
        return null;
    }

    /** Distancia vertical entre tarjetas: entran todas en el panel (3 grandes, 6 medianas, 12 de una línea). */
    private int separacionTarjetas() {
        int cantidad = Math.max(1, partida.getCantidadRutas());
        return Math.min(TARJETA_SEPARACION_MAXIMA, (TARJETAS_FIN - TARJETAS_Y) / cantidad);
    }

    private int tarjetaEn(int x, int y) {
        if (x < PANEL_X || x > PANEL_X + PANEL_ANCHO) {
            return -1;
        }
        int sep = separacionTarjetas();
        for (int i = 0; i < partida.getOpciones().tamanio(); i++) {
            int ty = TARJETAS_Y + i * sep;
            if (y >= ty && y <= ty + sep - 4) {
                return i;
            }
        }
        return -1;
    }

    // ================================================================== dibujo

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, ancho(), alto());
        dibujarMapa(g);
        dibujarHud(g);
        dibujarPanel(g);
        dibujarBarraInferior(g);
        if (bannerTiempo > 0 && momento != Momento.EXPANSION) {
            dibujarBanner(g);
        }
    }

    private void dibujarHud(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRect(0, 0, ancho(), HUD_ALTO);
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(18, true));
        g.drawString("Fase " + partida.getFase() + " · " + partida.getNombreFase(), 16, 32);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(15, false));
        Etapa e = partida.getEtapa();
        Pincel.textoCentrado(g, "Ronda " + partida.getNumeroEtapa() + ": " + e.getNombre() + "  ·  "
                + e.getCantidadRutas() + " rutas", 520, 32);
        g.setFont(Paleta.fuente(16, true));
        Pincel.textoDerecha(g, "Puntos: " + partida.getPuntos(), 860, 32);
        for (int i = 0; i < Partida.VIDAS_INICIALES; i++) {
            g.setColor(i < partida.getVidas() ? Paleta.ERROR : Paleta.BARRIO_INACCESIBLE);
            dibujarCorazon(g, 885 + i * 33, 18);
        }
    }

    private void dibujarCorazon(Graphics2D g, int x, int y) {
        g.fillOval(x, y, 13, 13);
        g.fillOval(x + 11, y, 13, 13);
        for (int i = 0; i < 12; i++) {
            g.drawLine(x + 1 + i, y + 9 + i, x + 23 - i, y + 9 + i);
        }
    }

    private void dibujarBanner(Graphics2D g) {
        int alfa = (int) (Math.min(1, bannerTiempo) * 220);
        g.setColor(new Color(0x26, 0x23, 0x4D, alfa));
        g.fillRoundRect(40, 55, 600, 26, 12, 12);
        g.setColor(new Color(Paleta.DORADO.getRed(), Paleta.DORADO.getGreen(), Paleta.DORADO.getBlue(), Math.min(255, alfa + 35)));
        g.setFont(Paleta.fuente(14, true));
        Pincel.textoCentrado(g, banner, 340, 73);
    }

    // ------------------------------------------------------------------ mapa

    private void dibujarMapa(Graphics2D g) {
        g.setColor(Paleta.FONDO_MAPA);
        g.fillRect(0, HUD_ALTO, MAPA_ANCHO, BARRA_Y - HUD_ALTO);
        java.awt.Shape recorteAnterior = g.getClip();
        g.clipRect(0, HUD_ALTO, MAPA_ANCHO, BARRA_Y - HUD_ALTO);
        // cuadrícula de fondo: se mueve y se escala con la cámara
        g.setColor(new Color(255, 255, 255, 10));
        double paso = 40 * camEscala;
        double x0 = sx(0) % paso;
        for (double x = x0; x < MAPA_ANCHO; x += paso) {
            g.drawLine((int) x, HUD_ALTO, (int) x, BARRA_Y);
        }
        double y0 = HUD_ALTO + ((sy(0) - HUD_ALTO) % paso + paso) % paso;
        for (double y = y0; y < BARRA_Y; y += paso) {
            g.drawLine(0, (int) y, MAPA_ANCHO, (int) y);
        }
        dibujarCalles(g, false);
        dibujarRutas(g);
        dibujarCalles(g, true); // las etiquetas van encima de las rutas para que se lean
        dibujarBarrios(g);
        dibujarAuto(g);
        g.setClip(recorteAnterior);
    }

    /** Dibuja las calles (soloEtiquetas = false) o solo los litros de cada calle (soloEtiquetas = true). */
    private void dibujarCalles(Graphics2D g, boolean soloEtiquetas) {
        Iterador<Arista<Barrio>> it = mapa.aristas().iterador();
        while (it.hayMas()) {
            Arista<Barrio> a = it.siguiente();
            Barrio o = a.getOrigen();
            Barrio d = a.getDestino();
            boolean dobleManoIgual = mapa.peso(d, o) == a.getPeso();
            if (dobleManoIgual && o.getClave().compareTo(d.getClave()) > 0) {
                continue; // la calle doble mano con igual consumo se dibuja una sola vez
            }
            double ao = aparicion(o);
            double ad = aparicion(d);
            double crecida = Math.min(ao, ad);
            if (crecida <= 0) {
                continue;
            }
            if (!soloEtiquetas) {
                g.setColor(crecida < 1 ? Paleta.DORADO : Paleta.CALLE);
                g.setStroke(new BasicStroke(2.2f));
                if (crecida < 1) {
                    // la calle nueva "crece" desde el lugar que ya estaba hacia el nuevo
                    boolean desdeOrigen = ao >= ad;
                    dibujarSegmentoParcial(g, desdeOrigen ? o : d, desdeOrigen ? d : o, crecida);
                } else {
                    dibujarSegmento(g, o, d, dobleManoIgual ? 0 : 5, !dobleManoIgual);
                }
                continue;
            }
            if (crecida < 1) {
                continue;
            }
            String etiqueta = partida.tieneNiebla(a) ? "?" : numero(a.getPeso());
            double mx = (px(o) + px(d)) / 2.0;
            double my = (py(o) + py(d)) / 2.0;
            double largo = Math.max(1, Math.hypot(px(d) - px(o), py(d) - py(o)));
            double nx = -(py(d) - py(o)) / largo;
            double ny = (px(d) - px(o)) / largo;
            double sep = dobleManoIgual ? 0 : 13;
            dibujarEtiqueta(g, etiqueta, (int) (mx + nx * sep), (int) (my + ny * sep), partida.tieneNiebla(a));
        }
    }

    private void dibujarSegmentoParcial(Graphics2D g, Barrio desde, Barrio hacia, double fraccion) {
        double x1 = px(desde);
        double y1 = py(desde);
        double x2 = x1 + (px(hacia) - x1) * fraccion;
        double y2 = y1 + (py(hacia) - y1) * fraccion;
        g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
    }

    /** Dibuja un segmento entre dos lugares, desplazado hacia su derecha y, si corresponde, con punta de flecha. */
    private void dibujarSegmento(Graphics2D g, Barrio o, Barrio d, double desplazamiento, boolean flecha) {
        double ox = px(o);
        double oy = py(o);
        double dx = px(d);
        double dy = py(d);
        double largo = Math.max(1, Math.hypot(dx - ox, dy - oy));
        double ux = (dx - ox) / largo;
        double uy = (dy - oy) / largo;
        double nx = -uy * desplazamiento;
        double ny = ux * desplazamiento;
        double x1 = ox + ux * (radio + 2) + nx;
        double y1 = oy + uy * (radio + 2) + ny;
        double x2 = dx - ux * (radio + 3) + nx;
        double y2 = dy - uy * (radio + 3) + ny;
        g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        if (flecha) {
            double ang = Math.atan2(uy, ux);
            int largoPunta = 10;
            g.drawLine((int) x2, (int) y2, (int) (x2 - largoPunta * Math.cos(ang - 0.45)), (int) (y2 - largoPunta * Math.sin(ang - 0.45)));
            g.drawLine((int) x2, (int) y2, (int) (x2 - largoPunta * Math.cos(ang + 0.45)), (int) (y2 - largoPunta * Math.sin(ang + 0.45)));
        }
    }

    private void dibujarEtiqueta(Graphics2D g, String texto, int x, int y, boolean niebla) {
        g.setFont(Paleta.fuente(fuenteLitros, true));
        int ancho = g.getFontMetrics().stringWidth(texto) + 8;
        g.setColor(niebla ? new Color(0x55, 0x55, 0x77) : new Color(0x10, 0x10, 0x24));
        g.fillRoundRect(x - ancho / 2, y - 8, ancho, 16, 8, 8);
        g.setColor(niebla ? Paleta.TEXTO_SUAVE : Paleta.DORADO);
        Pincel.textoCentrado(g, texto, x, y + 4);
    }

    /**
     * Rutas en el mapa. Con 3 se dibujan todas gruesas; con 6 o 12 se dibujan finas y la resaltada (mouse o ↑ ↓)
     * va encima y gruesa, para que se pueda seguir una por una.
     */
    private void dibujarRutas(Graphics2D g) {
        if (momento == Momento.RUTAS) {
            ListaEnlazada<Ruta> opciones = partida.getOpciones();
            int cantidad = opciones.tamanio();
            boolean pocas = cantidad <= 3;
            for (int i = 0; i < cantidad; i++) {
                if (partida.isDescartada(i) || (i == resaltada && !pocas)) {
                    continue;
                }
                double desplazamiento = pocas ? (i - 1) * 4.5 : (i - (cantidad - 1) / 2.0) * 1.6;
                float grosor = pocas ? (i == resaltada ? 6f : 3.5f) : 2f;
                int alfa = pocas || resaltada < 0 ? 215 : 90;
                dibujarRuta(g, opciones.obtener(i), Paleta.colorRuta(i), grosor, desplazamiento, alfa);
            }
            if (!pocas && resaltada >= 0 && !partida.isDescartada(resaltada)) {
                dibujarRuta(g, opciones.obtener(resaltada), Paleta.colorRuta(resaltada), 6f, 0, 235);
            }
        } else if (momento == Momento.VIAJE || momento == Momento.RESULTADO) {
            if (momento == Momento.RESULTADO) {
                dibujarRuta(g, resultado.getOptima(), Paleta.ACIERTO, 7f, 0, 215);
            }
            if (resultado.getElegida() != null) {
                dibujarRuta(g, resultado.getElegida(), Paleta.colorRuta(elegida), 3.5f, momento == Momento.RESULTADO ? 6 : 0, 215);
            }
        }
    }

    private void dibujarRuta(Graphics2D g, Ruta ruta, Color color, float grosor, double desplazamiento, int alfa) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa));
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Iterador<Barrio> it = ruta.getBarrios().iterador();
        Barrio anterior = it.siguiente();
        while (it.hayMas()) {
            Barrio actual = it.siguiente();
            dibujarSegmento(g, anterior, actual, desplazamiento, !it.hayMas());
            anterior = actual;
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void dibujarBarrios(Graphics2D g) {
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            double a = aparicion(b);
            if (a <= 0) {
                continue;
            }
            int x = px(b);
            int y = py(b);
            boolean nuevo = momento == Momento.EXPANSION && expansion != null && expansion.capaDe(b) >= 0;
            boolean esPosicion = b.equals(partida.getPosicion());
            boolean esDestino = (momento == Momento.RUTAS || momento == Momento.VIAJE || momento == Momento.RESULTADO)
                    && b.equals(partida.getDestino());
            boolean inaccesible = momento == Momento.DESTINO && !esPosicion && !alcanzables.contiene(b);
            Color relleno = esPosicion ? Paleta.DORADO : inaccesible ? Paleta.BARRIO_INACCESIBLE : Paleta.BARRIO;
            if (esDestino) {
                double pulso = 4 + 3 * Math.sin(reloj * 5);
                g.setColor(Paleta.RUTA_3);
                g.setStroke(new BasicStroke(3f));
                int r = (int) (radio + pulso);
                g.drawOval(x - r, y - r, r * 2, r * 2);
            }
            if (nuevo && a < 1) {
                // onda que se expande al aparecer
                int onda = (int) (radio + 26 * a);
                g.setColor(new Color(0xFF, 0xCC, 0x4D, (int) (200 * (1 - a))));
                g.setStroke(new BasicStroke(2.5f));
                g.drawOval(x - onda, y - onda, onda * 2, onda * 2);
            }
            int r = (int) Math.round(radio * (a < 1 ? rebote(a) : 1));
            g.setColor(nuevo ? Paleta.DORADO : relleno);
            g.fillOval(x - r, y - r, r * 2, r * 2);
            g.setColor(Paleta.FONDO);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(x - r, y - r, r * 2, r * 2);
            if (a < 1) {
                continue; // el nombre aparece cuando el lugar terminó de aparecer
            }
            g.setFont(Paleta.fuente(fuenteLugar, true));
            int ancho = g.getFontMetrics().stringWidth(b.getNombre());
            // si el nombre chocaría con el del vecino de la izquierda, va arriba del círculo
            int yCaja = etiquetaArriba(g, b, 0) ? y - radio - fuenteLugar - 7 : y + radio + 3;
            g.setColor(new Color(0x14, 0x12, 0x2B, 190));
            g.fillRoundRect(x - ancho / 2 - 4, yCaja, ancho + 8, fuenteLugar + 4, 8, 8);
            g.setColor(inaccesible ? Paleta.TEXTO_SUAVE : nuevo ? Paleta.DORADO : Paleta.TEXTO);
            Pincel.textoCentrado(g, b.getNombre(), x, yCaja + fuenteLugar);
        }
        g.setStroke(new BasicStroke(1f));
    }

    /**
     * El nombre de un lugar va arriba si a su izquierda, en la misma fila, hay otro lugar tan cerca que los nombres
     * se tocarían y ese otro tiene el nombre abajo. Así, en una fila apretada, los nombres se alternan abajo/arriba.
     * Es recursivo: mira al vecino de la izquierda (caso base: no hay vecino que choque).
     */
    private boolean etiquetaArriba(Graphics2D g, Barrio b, int profundidad) {
        if (profundidad > 8) {
            return false;
        }
        int anchoB = g.getFontMetrics().stringWidth(b.getNombre());
        Barrio izquierda = null;
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio c = it.siguiente();
            boolean mismaFila = Math.abs(c.getY() - b.getY()) < 5;
            if (mismaFila && c.getX() < b.getX() && (izquierda == null || c.getX() > izquierda.getX())) {
                izquierda = c;
            }
        }
        if (izquierda == null || aparicion(izquierda) < 1) {
            return false;
        }
        int anchoC = g.getFontMetrics().stringWidth(izquierda.getNombre());
        boolean chocan = px(b) - px(izquierda) < (anchoB + anchoC) / 2 + 12;
        return chocan && !etiquetaArriba(g, izquierda, profundidad + 1);
    }

    private void dibujarAuto(Graphics2D g) {
        boolean estacionado = momento == Momento.DESTINO || momento == Momento.RUTAS || momento == Momento.EXPANSION
                || (momento == Momento.RESULTADO && resultado.isTiempoAgotado());
        SpritesAuto sprites = datos.getSprites();
        if (sprites.isDisponible()) {
            dibujarFalcon(g, sprites, estacionado);
        } else {
            dibujarAutoSimple(g, estacionado);
        }
        if (sinNafta && (momento == Momento.VIAJE || momento == Momento.RESULTADO)) {
            int x = (int) sx(autoX);
            int y = (int) sy(autoY);
            g.setFont(Paleta.fuente(13, true));
            int ancho = g.getFontMetrics().stringWidth("¡Sin nafta!") + 10;
            g.setColor(new Color(0x14, 0x12, 0x2B, 220));
            g.fillRoundRect(x - ancho / 2, y - 52, ancho, 20, 8, 8);
            g.setColor(Paleta.ERROR);
            Pincel.textoCentrado(g, "¡Sin nafta!", x, y - 37);
        }
    }

    /**
     * Ford Falcon en pixel art: elige la tira según la dirección del tramo y el cuadro según el tiempo andando
     * (12 cuadros por segundo). Estacionado se dibuja sobre el lugar; andando, centrado sobre la calle.
     * Con la cámara cerca (fase 1) se dibuja al doble de tamaño.
     */
    private void dibujarFalcon(Graphics2D g, SpritesAuto sprites, boolean estacionado) {
        int escala = camEscala >= 1.6 ? 2 : 1;
        DireccionAuto d = estacionado ? DireccionAuto.ABAJO : direccion;
        int cuadro = (momento == Momento.VIAJE && !sinNafta && pausa <= 0)
                ? (int) (tiempoAnimacion * SpritesAuto.CUADROS_POR_SEGUNDO) : 0;
        int alto = sprites.cuadro(d, 0).getHeight(null) * escala;
        int x = (int) sx(autoX);
        int y = (int) sy(autoY);
        int base = estacionado ? y - radio + 4 : y + alto / 2;
        sprites.dibujar(g, d, cuadro, x, base, escala);
    }

    /** Auto de respaldo (rectángulo) por si faltan los archivos de sprites. */
    private void dibujarAutoSimple(Graphics2D g, boolean estacionado) {
        AffineTransform original = g.getTransform();
        g.translate(sx(autoX), sy(autoY) - (estacionado ? 22 : 0));
        g.rotate(estacionado ? 0 : autoAngulo);
        g.setColor(Color.BLACK);
        g.fillOval(-11, -10, 7, 5);
        g.fillOval(4, -10, 7, 5);
        g.fillOval(-11, 5, 7, 5);
        g.fillOval(4, 5, 7, 5);
        g.setColor(new Color(0xE8, 0x3F, 0x5B));
        g.fillRoundRect(-14, -8, 28, 16, 8, 8);
        g.setColor(new Color(0xBF, 0xE9, 0xFF));
        g.fillRoundRect(1, -6, 8, 12, 4, 4);
        g.setColor(Color.WHITE);
        g.drawRoundRect(-14, -8, 28, 16, 8, 8);
        g.setTransform(original);
    }

    // ------------------------------------------------------------------ panel lateral

    private void dibujarPanel(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRoundRect(PANEL_X, HUD_ALTO + 8, PANEL_ANCHO, BARRA_Y - HUD_ALTO - 14, 16, 16);
        switch (momento) {
            case DESTINO:
                dibujarPanelDestino(g);
                break;
            case RUTAS:
                dibujarPanelRutas(g);
                break;
            case EXPANSION:
                dibujarPanelExpansion(g);
                break;
            default:
                dibujarPanelResultado(g);
        }
    }

    private int titulo(Graphics2D g, String texto) {
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(19, true));
        g.drawString(recortar(g, texto, PANEL_ANCHO - 30), PANEL_X + 16, HUD_ALTO + 38);
        return HUD_ALTO + 64;
    }

    private void dibujarPanelDestino(Graphics2D g) {
        int x = PANEL_X + 16;
        int ancho = PANEL_ANCHO - 32;
        int y = titulo(g, "¿A dónde vamos?");
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, false));
        g.drawString("Estás en: " + partida.getPosicion().getNombre(), x, y);
        y += 22;
        g.drawString("Lugares alcanzables (DFS): " + alcanzables.tamanio(), x, y);
        y += 22;
        g.setColor(Paleta.DORADO);
        g.drawString("Esta ronda: " + partida.getCantidadRutas() + " rutas, " + partida.getEtapa().getSegundos() + " s", x, y);
        y += 26;
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(13, false));
        y = Pincel.parrafo(g, "Escribí abajo a dónde vas, por ejemplo \"llevame a la catedral\", "
                + "o hacé click en un lugar. La flecha → autocompleta. Los lugares grises no tienen calles que lleguen.", x, y, ancho, 6);
        y += 14;
        ListaEnlazada<Token> tokens = partida.getInterprete().getUltimosTokens();
        if (!tokens.estaVacia()) {
            g.setColor(Paleta.DORADO);
            g.setFont(Paleta.fuente(14, true));
            g.drawString("Tokens (trie, coincidencia más larga):", x, y);
            y += 20;
            g.setColor(Paleta.TEXTO);
            g.setFont(Paleta.fuente(13, false));
            StringBuilder sb = new StringBuilder();
            Iterador<Token> it = tokens.iterador();
            while (it.hayMas()) {
                sb.append(it.siguiente()).append(' ');
            }
            y = Pincel.parrafo(g, sb.toString(), x, y, ancho, 4);
            g.setColor(Paleta.TEXTO_SUAVE);
            g.drawString("Pasos en el trie: " + partida.getInterprete().getPasosUltimaTokenizacion(), x, y + 4);
            y += 30;
        }
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(12, false));
        Pincel.parrafo(g, "Vocabulario del trie: " + partida.getInterprete().tamanioVocabulario()
                + " palabras.  Mapa con circuitos: " + (partida.mapaTieneCircuitos() ? "sí" : "no") + ".", x, Math.max(y, 530), ancho, 3);
    }

    private void dibujarPanelRutas(Graphics2D g) {
        int x = PANEL_X + 16;
        int y = titulo(g, "Rumbo a " + partida.getDestino().getNombre());
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString("Nafta cargada: " + numero(partida.getNafta()) + " L (la justa)", x, y);
        y += 12;
        dibujarTanque(g, x, y, PANEL_ANCHO - 32, 1.0);
        ListaEnlazada<Ruta> opciones = partida.getOpciones();
        int sep = separacionTarjetas();
        for (int i = 0; i < opciones.tamanio(); i++) {
            dibujarTarjeta(g, i, opciones.obtener(i), TARJETAS_Y + i * sep, sep - 4);
        }
        int yTiempo = TARJETAS_FIN + 22;
        double fraccion = tiempoRestante / partida.getEtapa().getSegundos();
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(13, true));
        g.drawString("Tiempo: " + (int) Math.ceil(tiempoRestante) + " s", x, yTiempo);
        g.setColor(Paleta.PANEL_CLARO);
        g.fillRoundRect(x + 90, yTiempo - 11, PANEL_ANCHO - 122, 12, 6, 6);
        g.setColor(fraccion > 0.3 ? Paleta.ACIERTO : Paleta.ERROR);
        g.fillRoundRect(x + 90, yTiempo - 11, (int) ((PANEL_ANCHO - 122) * fraccion), 12, 6, 6);
        g.setColor(partida.isPistaUsada() ? Paleta.TEXTO_SUAVE : Paleta.DORADO);
        g.setFont(Paleta.fuente(12, false));
        g.drawString(partida.isPistaUsada() ? "Pista usada." : "P: pista (tacha " + partida.rutasQueDescartaLaPista()
                + (partida.rutasQueDescartaLaPista() == 1 ? " ruta" : " rutas") + ", -" + Partida.COSTO_PISTA + " pts)", x, yTiempo + 18);
    }

    /** Tarjeta de una ruta. Según el alto disponible muestra el recorrido completo, solo los datos o una sola línea. */
    private void dibujarTarjeta(Graphics2D g, int i, Ruta ruta, int y, int alto) {
        int x = PANEL_X + 10;
        int ancho = PANEL_ANCHO - 20;
        boolean descartada = partida.isDescartada(i);
        Color color = descartada ? Paleta.BARRIO_INACCESIBLE : Paleta.colorRuta(i);
        g.setColor(i == resaltada ? Paleta.PANEL_CLARO : Paleta.FONDO_MAPA);
        g.fillRoundRect(x, y, ancho, alto, 10, 10);
        g.setColor(color);
        g.setStroke(new BasicStroke(i == resaltada ? 3f : 1.5f));
        g.drawRoundRect(x, y, ancho, alto, 10, 10);
        g.setStroke(new BasicStroke(1f));
        String calles = ruta.getCantidadCalles() + (ruta.getCantidadCalles() == 1 ? " calle" : " calles");
        if (alto < 40) {
            // una sola línea (12 rutas)
            int d = alto - 8;
            g.fillOval(x + 6, y + 4, d, d);
            g.setColor(Paleta.FONDO);
            g.setFont(Paleta.fuente(12, true));
            Pincel.textoCentrado(g, String.valueOf(letra(i)), x + 6 + d / 2, y + 4 + d / 2 + 5);
            g.setColor(descartada ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
            g.setFont(Paleta.fuente(12, true));
            g.drawString(recortar(g, ruta.getNombre(), ancho - 110), x + d + 14, y + alto / 2 + 5);
            g.setColor(Paleta.TEXTO_SUAVE);
            g.setFont(Paleta.fuente(11, false));
            Pincel.textoDerecha(g, descartada ? "tachada" : calles, x + ancho - 8, y + alto / 2 + 5);
            if (descartada) {
                g.drawLine(x + d + 12, y + alto / 2, x + ancho - 70, y + alto / 2);
            }
            return;
        }
        g.fillOval(x + 10, y + 8, 26, 26);
        g.setColor(Paleta.FONDO);
        g.setFont(Paleta.fuente(16, true));
        Pincel.textoCentrado(g, String.valueOf(letra(i)), x + 23, y + 27);
        g.setColor(descartada ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString(recortar(g, ruta.getNombre(), ancho - 54), x + 44, y + 22);
        g.setFont(Paleta.fuente(12, false));
        g.setColor(Paleta.TEXTO_SUAVE);
        g.drawString(descartada ? "Tachada por la pista" : calles, x + 44, y + 38);
        if (alto >= 90) {
            g.setColor(descartada ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
            g.setFont(Paleta.fuente(11, false));
            Pincel.parrafo(g, ruta.recorridoTexto(), x + 10, y + 58, ancho - 20, 4);
        }
    }

    /** Corta el texto con "..." si no entra en el ancho dado. */
    private static String recortar(Graphics2D g, String texto, int anchoMaximo) {
        if (g.getFontMetrics().stringWidth(texto) <= anchoMaximo) {
            return texto;
        }
        String t = texto;
        while (t.length() > 1 && g.getFontMetrics().stringWidth(t + "...") > anchoMaximo) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "...";
    }

    private void dibujarTanque(Graphics2D g, int x, int y, int ancho, double fraccion) {
        g.setColor(Paleta.PANEL_CLARO);
        g.fillRoundRect(x, y, ancho, 14, 7, 7);
        g.setColor(fraccion > 0.15 ? Paleta.DORADO : Paleta.ERROR);
        g.fillRoundRect(x, y, (int) (ancho * Math.max(0, Math.min(1, fraccion))), 14, 7, 7);
    }

    /** Mientras crece el mapa: explica que los lugares nuevos salen por capas de un BFS. */
    private void dibujarPanelExpansion(Graphics2D g) {
        int x = PANEL_X + 16;
        int ancho = PANEL_ANCHO - 32;
        int y = titulo(g, "¡La ciudad crece!");
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString("Fase " + expansion.getFaseNueva() + ": " + partida.getNombreFase(), x, y);
        y += 20;
        g.setFont(Paleta.fuente(13, false));
        g.drawString("+" + expansion.getCantidadNuevos() + " lugares  ·  " + partida.getCantidadRutas() + " rutas  ·  "
                + partida.getEtapa().getSegundos() + " s", x, y);
        y += 24;
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(12, false));
        y = Pincel.parrafo(g, "Los lugares nuevos aparecen por CAPAS de un BFS que arranca desde todo el mapa anterior "
                + "a la vez: primero los que están a una calle, después los que están a dos...", x, y, ancho, 5) + 10;
        for (int c = 0; c < expansion.cantidadCapas(); c++) {
            boolean visible = tiempoExpansion >= DURACION_CAMARA + c * ENTRE_CAPAS;
            g.setColor(visible ? Paleta.DORADO : Paleta.BARRIO_INACCESIBLE);
            g.setFont(Paleta.fuente(13, true));
            ListaEnlazada<Barrio> capa = expansion.getCapa(c);
            g.drawString("Capa " + (c + 1) + " (" + capa.tamanio() + ")", x, y);
            y += 16;
            if (visible) {
                StringBuilder sb = new StringBuilder();
                Iterador<Barrio> it = capa.iterador();
                while (it.hayMas()) {
                    sb.append(it.siguiente().getNombre());
                    if (it.hayMas()) {
                        sb.append(", ");
                    }
                }
                g.setColor(Paleta.TEXTO);
                g.setFont(Paleta.fuente(11, false));
                y = Pincel.parrafo(g, sb.toString(), x, y, ancho, 3);
            }
            y += 8;
        }
    }

    private void dibujarPanelResultado(Graphics2D g) {
        int x = PANEL_X + 16;
        int ancho = PANEL_ANCHO - 32;
        int y;
        if (momento == Momento.VIAJE) {
            y = titulo(g, "En viaje...");
        } else if (resultado.isAcierto()) {
            y = titulo(g, "¡Correcto!");
        } else {
            y = titulo(g, resultado.isTiempoAgotado() ? "Tiempo agotado" : "¡Sin nafta!");
        }
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        double fraccion = resultado.getNafta() <= 0 ? 0 : combustible / resultado.getNafta();
        g.drawString("Tanque: " + numero(Math.max(0, Math.round(combustible * 10) / 10.0)) + " / "
                + numero(resultado.getNafta()) + " L", x, y);
        y += 10;
        dibujarTanque(g, x, y, ancho, momento == Momento.RESULTADO && resultado.isTiempoAgotado() ? 1 : fraccion);
        y += 40;
        if (momento == Momento.VIAJE) {
            g.setColor(Paleta.TEXTO_SUAVE);
            g.setFont(Paleta.fuente(13, false));
            Pincel.parrafo(g, "Los lugares que faltan están en una Cola: el auto los visita en orden (FIFO). Quedan "
                    + pendientes.tamanio() + ".", x, y, ancho, 4);
            return;
        }
        g.setFont(Paleta.fuente(14, false));
        g.setColor(resultado.isAcierto() ? Paleta.ACIERTO : Paleta.ERROR);
        y = Pincel.parrafo(g, resultado.mensaje(), x, y, ancho, 3) + 10;
        if (resultado.getElegida() != null) {
            g.setColor(Paleta.colorRuta(elegida));
            g.setFont(Paleta.fuente(13, true));
            g.drawString("Tu ruta (" + letra(elegida) + "): " + numero(resultado.getElegida().getLitros()) + " L", x, y);
            g.setFont(Paleta.fuente(12, false));
            g.setColor(Paleta.TEXTO_SUAVE);
            g.drawString("Estrategia: " + resultado.getElegida().getEstrategia(), x, y + 17);
            y += 44;
        }
        g.setColor(Paleta.ACIERTO);
        g.setFont(Paleta.fuente(13, true));
        g.drawString("La más corta: " + numero(resultado.getOptima().getLitros()) + " L (en verde)", x, y);
        g.setFont(Paleta.fuente(12, false));
        g.setColor(Paleta.TEXTO);
        y = Pincel.parrafo(g, resultado.getOptima().recorridoTexto(), x, y + 18, ancho, 4);
        g.setColor(Paleta.TEXTO_SUAVE);
        g.drawString("Calculada con Dijkstra.", x, y + 2);
        y += 34;
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString("Puntos de la ronda: +" + resultado.getPuntosGanados(), x, y);
        y += 22;
        g.drawString("Vidas: " + partida.getVidas(), x, y);
        y += 22;
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(13, false));
        String siguiente = resultado.isAcierto()
                ? (partida.getFase() < juego.reglas.DatosIniciales.FASES ? "Al continuar, la ciudad crece." : "¡Era la última fase!")
                : (partida.getVidas() > 0 ? "Vas a repetir la fase." : "No quedan vidas.");
        g.drawString(siguiente, x, y);
        g.setFont(Paleta.fuente(15, true));
        Pincel.textoCentrado(g, "Enter para continuar", PANEL_X + PANEL_ANCHO / 2, BARRA_Y - 24);
    }

    // ------------------------------------------------------------------ barra inferior

    private void dibujarBarraInferior(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRect(0, BARRA_Y, ancho(), alto() - BARRA_Y);
        if (momento == Momento.DESTINO) {
            g.setColor(Paleta.FONDO);
            g.fillRoundRect(16, BARRA_Y + 12, 560, 38, 10, 10);
            g.setColor(Paleta.BORDE);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(16, BARRA_Y + 12, 560, 38, 10, 10);
            g.setStroke(new BasicStroke(1f));
            g.setFont(Paleta.fuente(17, false));
            boolean cursor = isCursorVisible();
            if (entrada.isEmpty()) {
                g.setColor(Paleta.TEXTO_SUAVE);
                g.drawString("llevame a ...", 28, BARRA_Y + 37);
            } else {
                g.setColor(Paleta.TEXTO);
                g.drawString(entrada + (cursor ? "|" : ""), 28, BARRA_Y + 37);
            }
            ListaEnlazada<String> sugerencias = partida.getInterprete().sugerencias(entrada, 3);
            g.setFont(Paleta.fuente(13, false));
            g.setColor(Paleta.TEXTO_SUAVE);
            if (!sugerencias.estaVacia()) {
                StringBuilder sb = new StringBuilder("→ completa: ");
                Iterador<String> it = sugerencias.iterador();
                while (it.hayMas()) {
                    sb.append(it.siguiente());
                    if (it.hayMas()) {
                        sb.append(" · ");
                    }
                }
                g.setColor(Paleta.DORADO);
                Pincel.parrafo(g, sb.toString(), 592, BARRA_Y + 28, 390, 2);
            } else {
                g.drawString("Enter: confirmar  ·  Esc: menú", 592, BARRA_Y + 36);
            }
        }
        g.setFont(Paleta.fuente(14, mensajeEsError));
        g.setColor(mensajeEsError ? Paleta.ERROR : Paleta.TEXTO);
        g.drawString(mensaje, 20, momento == Momento.DESTINO ? BARRA_Y + 74 : BARRA_Y + 40);
    }

    private static String numero(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }
}
