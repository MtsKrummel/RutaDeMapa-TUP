package juego.pantallas;

import estructuras.ColaEnlazada;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.Etapa;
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
 * Escena 2: la partida. Cuatro fases por ronda:
 *  DESTINO   el jugador escribe a dónde ir (trie: tokens y autocompletado). Barrios inalcanzables en gris (DFS).
 *  RUTAS     tres rutas en colores, nafta justa para la más corta (Dijkstra), cuenta regresiva.
 *  VIAJE     el auto recorre la ruta elegida; los barrios pendientes están en una Cola. Si se acaba la nafta, se frena.
 *  RESULTADO se muestra la ruta correcta y los puntos; Enter pasa a la etapa siguiente del árbol de campaña.
 */
public class PartidaEscena extends EscenaJuego {

    private enum Fase { DESTINO, RUTAS, VIAJE, RESULTADO }

    private static final int MAPA_ANCHO = 680;
    private static final int HUD_ALTO = 50;
    private static final int BARRA_Y = 615;
    private static final int PANEL_X = 690;
    private static final int PANEL_ANCHO = 300;
    /** Con más de este número de lugares, el mapa se dibuja más chico para que no se encimen los nombres. */
    private static final int LUGARES_MAPA_GRANDE = 20;
    private static final int TARJETA_Y = 205;
    private static final int TARJETA_ALTO = 112;
    private static final int TARJETA_SEPARACION = 122;
    private static final double VELOCIDAD = 170; // píxeles por segundo
    private static final int LARGO_MAXIMO_ENTRADA = 40;

    private final DatosJuego datos;
    private final Partida partida;
    private final Grafo<Barrio> mapa;
    private final int radio;
    private final int fuenteLugar;
    private final int fuenteLitros;

    private Fase fase = Fase.DESTINO;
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

    // estado del viaje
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
        this.mapa = partida.getMapa();
        boolean grande = mapa.cantidadVertices() > LUGARES_MAPA_GRANDE;
        this.radio = grande ? 10 : 14;
        this.fuenteLugar = grande ? 10 : 12;
        this.fuenteLitros = grande ? 9 : 11;
    }

    @Override
    public void alEntrar() {
        empezarFaseDestino("");
    }

    private void empezarFaseDestino(String extra) {
        fase = Fase.DESTINO;
        entrada = "";
        resultado = null;
        elegida = -1;
        resaltada = -1;
        alcanzables = partida.destinosPosibles();
        Etapa e = partida.getEtapa();
        banner = "Etapa " + partida.getNumeroEtapa() + ": " + e.getNombre() + "  ·  x" + e.getMultiplicador()
                + "  ·  " + e.getSegundos() + " s  ·  niebla " + e.getNiebla() + "%";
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
        if (fase == Fase.RUTAS) {
            tiempoRestante -= dt;
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                elegirRuta(-1);
            }
        } else if (fase == Fase.VIAJE) {
            avanzarViaje(dt);
        }
    }

    private void confirmarDestino() {
        try {
            Barrio destino = partida.interpretarDestino(entrada);
            partida.prepararRonda(destino);
            fase = Fase.RUTAS;
            tiempoRestante = partida.getEtapa().getSegundos();
            mostrarMensaje("¿Cuál gasta menos nafta? Elegí con 1, 2, 3 o con un click.", false);
        } catch (JuegoException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void elegirRuta(int indice) {
        if (fase != Fase.RUTAS) {
            return;
        }
        elegida = indice;
        resultado = partida.elegirRuta(indice, tiempoRestante);
        if (resultado.isTiempoAgotado()) {
            fase = Fase.RESULTADO;
            mostrarMensaje(resultado.mensaje(), true);
            return;
        }
        // Simulación del viaje: los barrios que faltan visitar van a una Cola (FIFO)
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
        fase = Fase.VIAJE;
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
        double largo = Math.max(1, distancia(tramoDesde, tramoHasta));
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
        fase = Fase.RESULTADO;
        mostrarMensaje(resultado.mensaje(), !resultado.isAcierto());
    }

    private void continuar() {
        String extra = partida.avanzarEtapa();
        if (partida.isTerminada()) {
            irA(new FinEscena(datos, partida, extra));
        } else {
            empezarFaseDestino(extra);
        }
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

    // ================================================================== entrada

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_ESCAPE) {
            irA(new MenuEscena(datos));
            return;
        }
        switch (fase) {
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
                if (codigo >= KeyEvent.VK_1 && codigo <= KeyEvent.VK_3) {
                    elegirRuta(codigo - KeyEvent.VK_1);
                } else if (codigo >= KeyEvent.VK_NUMPAD1 && codigo <= KeyEvent.VK_NUMPAD3) {
                    elegirRuta(codigo - KeyEvent.VK_NUMPAD1);
                } else if (codigo == KeyEvent.VK_P) {
                    int descartada = partida.usarPista();
                    if (descartada >= 0) {
                        mostrarMensaje("Pista: la ruta " + (descartada + 1) + " NO es la más corta (-"
                                + Partida.COSTO_PISTA + " puntos si acertás).", false);
                    }
                }
                break;
            case VIAJE:
                if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
                    terminarViaje();
                    ubicarAutoEn(resultado.isAcierto() ? resultado.getElegida().getDestino()
                            : resultado.getUltimoBarrioAlcanzado());
                }
                break;
            default:
                if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
                    continuar();
                }
        }
    }

    @Override
    public void caracterEscrito(char c) {
        if (fase == Fase.DESTINO && (Character.isLetterOrDigit(c) || c == ' ') && entrada.length() < LARGO_MAXIMO_ENTRADA) {
            entrada += c;
        }
    }

    @Override
    public void click(int x, int y) {
        if (fase == Fase.DESTINO) {
            Barrio b = barrioEn(x, y);
            if (b != null) {
                entrada = "llevame a " + b.getNombre();
                confirmarDestino();
            }
        } else if (fase == Fase.RUTAS) {
            int i = tarjetaEn(x, y);
            if (i >= 0) {
                elegirRuta(i);
            }
        } else if (fase == Fase.RESULTADO) {
            continuar();
        }
    }

    @Override
    public void mouseMovido(int x, int y) {
        resaltada = fase == Fase.RUTAS ? tarjetaEn(x, y) : -1;
    }

    private Barrio barrioEn(int x, int y) {
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            int dx = b.getX() - x;
            int dy = b.getY() - y;
            if (dx * dx + dy * dy <= (radio + 6) * (radio + 6)) {
                return b;
            }
        }
        return null;
    }

    private int tarjetaEn(int x, int y) {
        if (x < PANEL_X || x > PANEL_X + PANEL_ANCHO) {
            return -1;
        }
        for (int i = 0; i < Partida.OPCIONES; i++) {
            int ty = TARJETA_Y + i * TARJETA_SEPARACION;
            if (y >= ty && y <= ty + TARJETA_ALTO) {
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
        if (bannerTiempo > 0) {
            dibujarBanner(g);
        }
    }

    private void dibujarHud(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRect(0, 0, ancho(), HUD_ALTO);
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(18, true));
        g.drawString("Nivel " + partida.getNivel().getNumero() + " · " + partida.getNombreCiudad(), 16, 32);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(15, false));
        Etapa e = partida.getEtapa();
        Pincel.textoCentrado(g, "Etapa " + partida.getNumeroEtapa() + ": " + e.getNombre() + " (x" + e.getMultiplicador() + ")", 500, 32);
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
        g.fillRoundRect(60, 55, 560, 26, 12, 12);
        g.setColor(new Color(Paleta.DORADO.getRed(), Paleta.DORADO.getGreen(), Paleta.DORADO.getBlue(), Math.min(255, alfa + 35)));
        g.setFont(Paleta.fuente(14, true));
        Pincel.textoCentrado(g, banner, 340, 73);
    }

    // ------------------------------------------------------------------ mapa

    private void dibujarMapa(Graphics2D g) {
        g.setColor(Paleta.FONDO_MAPA);
        g.fillRect(0, HUD_ALTO, MAPA_ANCHO, BARRA_Y - HUD_ALTO);
        g.setColor(new Color(255, 255, 255, 10));
        for (int x = 0; x < MAPA_ANCHO; x += 40) {
            g.drawLine(x, HUD_ALTO, x, BARRA_Y);
        }
        for (int y = HUD_ALTO; y < BARRA_Y; y += 40) {
            g.drawLine(0, y, MAPA_ANCHO, y);
        }
        dibujarCalles(g, false);
        dibujarRutas(g);
        dibujarCalles(g, true); // las etiquetas van encima de las rutas para que se lean
        dibujarBarrios(g);
        dibujarAuto(g);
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
            if (!soloEtiquetas) {
                g.setColor(Paleta.CALLE);
                g.setStroke(new BasicStroke(2.2f));
                dibujarSegmento(g, o, d, dobleManoIgual ? 0 : 5, !dobleManoIgual);
                continue;
            }
            String etiqueta = partida.tieneNiebla(a) ? "?" : numero(a.getPeso());
            double mx = (o.getX() + d.getX()) / 2.0;
            double my = (o.getY() + d.getY()) / 2.0;
            double largo = Math.max(1, distancia(o, d));
            double nx = -(d.getY() - o.getY()) / largo;
            double ny = (d.getX() - o.getX()) / largo;
            double sep = dobleManoIgual ? 0 : 13;
            dibujarEtiqueta(g, etiqueta, (int) (mx + nx * sep), (int) (my + ny * sep), partida.tieneNiebla(a));
        }
    }

    /** Dibuja un segmento entre dos barrios, desplazado hacia su derecha y, si corresponde, con punta de flecha. */
    private void dibujarSegmento(Graphics2D g, Barrio o, Barrio d, double desplazamiento, boolean flecha) {
        double largo = Math.max(1, distancia(o, d));
        double ux = (d.getX() - o.getX()) / largo;
        double uy = (d.getY() - o.getY()) / largo;
        double nx = -uy * desplazamiento;
        double ny = ux * desplazamiento;
        double x1 = o.getX() + ux * (radio + 2) + nx;
        double y1 = o.getY() + uy * (radio + 2) + ny;
        double x2 = d.getX() - ux * (radio + 3) + nx;
        double y2 = d.getY() - uy * (radio + 3) + ny;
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

    private void dibujarRutas(Graphics2D g) {
        if (fase == Fase.RUTAS) {
            ListaEnlazada<Ruta> opciones = partida.getOpciones();
            for (int i = 0; i < opciones.tamanio(); i++) {
                if (i == partida.getRutaDescartada()) {
                    continue;
                }
                float grosor = i == resaltada ? 6f : 3.5f;
                dibujarRuta(g, opciones.obtener(i), Paleta.colorRuta(i), grosor, (i - 1) * 4.5);
            }
        } else if (fase == Fase.VIAJE || fase == Fase.RESULTADO) {
            if (fase == Fase.RESULTADO) {
                dibujarRuta(g, resultado.getOptima(), Paleta.ACIERTO, 7f, 0);
            }
            if (resultado.getElegida() != null) {
                Color c = Paleta.colorRuta(elegida);
                dibujarRuta(g, resultado.getElegida(), c, 3.5f, fase == Fase.RESULTADO ? 6 : 0);
            }
        }
    }

    private void dibujarRuta(Graphics2D g, Ruta ruta, Color color, float grosor, double desplazamiento) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 215));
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
            boolean esPosicion = b.equals(partida.getPosicion());
            boolean esDestino = fase != Fase.DESTINO && b.equals(partida.getDestino());
            boolean inaccesible = fase == Fase.DESTINO && !esPosicion && !alcanzables.contiene(b);
            Color relleno = esPosicion ? Paleta.DORADO : inaccesible ? Paleta.BARRIO_INACCESIBLE : Paleta.BARRIO;
            if (esDestino) {
                double pulso = 4 + 3 * Math.sin(reloj * 5);
                g.setColor(Paleta.RUTA_3);
                g.setStroke(new BasicStroke(3f));
                int r = (int) (radio + pulso);
                g.drawOval(b.getX() - r, b.getY() - r, r * 2, r * 2);
            }
            g.setColor(relleno);
            g.fillOval(b.getX() - radio, b.getY() - radio, radio * 2, radio * 2);
            g.setColor(Paleta.FONDO);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(b.getX() - radio, b.getY() - radio, radio * 2, radio * 2);
            g.setFont(Paleta.fuente(fuenteLugar, true));
            int ancho = g.getFontMetrics().stringWidth(b.getNombre());
            g.setColor(new Color(0x14, 0x12, 0x2B, 190));
            g.fillRoundRect(b.getX() - ancho / 2 - 4, b.getY() + radio + 3, ancho + 8, fuenteLugar + 4, 8, 8);
            g.setColor(inaccesible ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
            Pincel.textoCentrado(g, b.getNombre(), b.getX(), b.getY() + radio + fuenteLugar + 3);
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void dibujarAuto(Graphics2D g) {
        boolean estacionado = fase == Fase.DESTINO || fase == Fase.RUTAS
                || (fase == Fase.RESULTADO && resultado.isTiempoAgotado());
        SpritesAuto sprites = datos.getSprites();
        if (sprites.isDisponible()) {
            dibujarFalcon(g, sprites, estacionado);
        } else {
            dibujarAutoSimple(g, estacionado);
        }
        if (sinNafta && (fase == Fase.VIAJE || fase == Fase.RESULTADO)) {
            g.setFont(Paleta.fuente(13, true));
            int ancho = g.getFontMetrics().stringWidth("¡Sin nafta!") + 10;
            g.setColor(new Color(0x14, 0x12, 0x2B, 220));
            g.fillRoundRect((int) autoX - ancho / 2, (int) autoY - 52, ancho, 20, 8, 8);
            g.setColor(Paleta.ERROR);
            Pincel.textoCentrado(g, "¡Sin nafta!", (int) autoX, (int) autoY - 37);
        }
    }

    /**
     * Ford Falcon en pixel art: elige la tira según la dirección del tramo y el cuadro según el tiempo andando
     * (12 cuadros por segundo). Estacionado se dibuja sobre el lugar; andando, centrado sobre la calle.
     */
    private void dibujarFalcon(Graphics2D g, SpritesAuto sprites, boolean estacionado) {
        int escala = mapa.cantidadVertices() <= 8 ? 2 : 1;
        DireccionAuto d = estacionado ? DireccionAuto.ABAJO : direccion;
        int cuadro = (fase == Fase.VIAJE && !sinNafta && pausa <= 0)
                ? (int) (tiempoAnimacion * SpritesAuto.CUADROS_POR_SEGUNDO) : 0;
        int alto = sprites.cuadro(d, 0).getHeight(null) * escala;
        int base = estacionado ? (int) autoY - radio + 4 : (int) autoY + alto / 2;
        sprites.dibujar(g, d, cuadro, (int) autoX, base, escala);
    }

    /** Auto de respaldo (rectángulo) por si faltan los archivos de sprites. */
    private void dibujarAutoSimple(Graphics2D g, boolean estacionado) {
        AffineTransform original = g.getTransform();
        g.translate(autoX, autoY - (estacionado ? 22 : 0));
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
        switch (fase) {
            case DESTINO:
                dibujarPanelDestino(g);
                break;
            case RUTAS:
                dibujarPanelRutas(g);
                break;
            default:
                dibujarPanelResultado(g);
        }
    }

    private int titulo(Graphics2D g, String texto) {
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(19, true));
        g.drawString(texto, PANEL_X + 16, HUD_ALTO + 38);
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
        y += 28;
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
                + " palabras.  Mapa con circuitos: " + (partida.mapaTieneCircuitos() ? "sí" : "no") + ".", x, Math.max(y, 520), ancho, 3);
    }

    private void dibujarPanelRutas(Graphics2D g) {
        int x = PANEL_X + 16;
        int y = titulo(g, "Rumbo a " + partida.getDestino().getNombre());
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString("Nafta cargada: " + numero(partida.getNafta()) + " L (la justa)", x, y);
        y += 20;
        dibujarTanque(g, x, y, PANEL_ANCHO - 32, 1.0);
        ListaEnlazada<Ruta> opciones = partida.getOpciones();
        for (int i = 0; i < opciones.tamanio(); i++) {
            dibujarTarjeta(g, i, opciones.obtener(i), TARJETA_Y + i * TARJETA_SEPARACION);
        }
        int yTiempo = TARJETA_Y + 3 * TARJETA_SEPARACION + 4;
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
        g.drawString(partida.isPistaUsada() ? "Pista usada." : "P: pista (descarta una ruta, -" + Partida.COSTO_PISTA + " pts)", x, yTiempo + 18);
    }

    private void dibujarTarjeta(Graphics2D g, int i, Ruta ruta, int y) {
        int x = PANEL_X + 10;
        int ancho = PANEL_ANCHO - 20;
        boolean descartada = i == partida.getRutaDescartada();
        Color color = descartada ? Paleta.BARRIO_INACCESIBLE : Paleta.colorRuta(i);
        g.setColor(i == resaltada ? Paleta.PANEL_CLARO : Paleta.FONDO_MAPA);
        g.fillRoundRect(x, y, ancho, TARJETA_ALTO, 12, 12);
        g.setColor(color);
        g.setStroke(new BasicStroke(i == resaltada ? 3f : 2f));
        g.drawRoundRect(x, y, ancho, TARJETA_ALTO, 12, 12);
        g.setStroke(new BasicStroke(1f));
        g.fillOval(x + 10, y + 10, 26, 26);
        g.setColor(Paleta.FONDO);
        g.setFont(Paleta.fuente(16, true));
        Pincel.textoCentrado(g, String.valueOf(i + 1), x + 23, y + 29);
        g.setColor(descartada ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString(ruta.getNombre(), x + 44, y + 22);
        g.setFont(Paleta.fuente(12, false));
        g.setColor(Paleta.TEXTO_SUAVE);
        g.drawString(descartada ? "Descartada por la pista" : ruta.getCantidadCalles() + (ruta.getCantidadCalles() == 1 ? " calle" : " calles"), x + 44, y + 38);
        g.setColor(descartada ? Paleta.TEXTO_SUAVE : Paleta.TEXTO);
        g.setFont(Paleta.fuente(11, false));
        Pincel.parrafo(g, ruta.recorridoTexto(), x + 10, y + 58, ancho - 20, 4);
    }

    private void dibujarTanque(Graphics2D g, int x, int y, int ancho, double fraccion) {
        g.setColor(Paleta.PANEL_CLARO);
        g.fillRoundRect(x, y, ancho, 14, 7, 7);
        g.setColor(fraccion > 0.15 ? Paleta.DORADO : Paleta.ERROR);
        g.fillRoundRect(x, y, (int) (ancho * Math.max(0, Math.min(1, fraccion))), 14, 7, 7);
    }

    private void dibujarPanelResultado(Graphics2D g) {
        int x = PANEL_X + 16;
        int ancho = PANEL_ANCHO - 32;
        int y;
        if (fase == Fase.VIAJE) {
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
        dibujarTanque(g, x, y, ancho, fase == Fase.RESULTADO && resultado.isTiempoAgotado() ? 1 : fraccion);
        y += 40;
        if (fase == Fase.VIAJE) {
            g.setColor(Paleta.TEXTO_SUAVE);
            g.setFont(Paleta.fuente(13, false));
            Pincel.parrafo(g, "Los barrios que faltan están en una Cola: el auto los visita en orden (FIFO). Quedan "
                    + pendientes.tamanio() + ".", x, y, ancho, 4);
            return;
        }
        g.setFont(Paleta.fuente(14, false));
        g.setColor(resultado.isAcierto() ? Paleta.ACIERTO : Paleta.ERROR);
        y = Pincel.parrafo(g, resultado.mensaje(), x, y, ancho, 3) + 10;
        if (resultado.getElegida() != null) {
            g.setColor(Paleta.colorRuta(elegida));
            g.setFont(Paleta.fuente(13, true));
            g.drawString("Tu ruta: " + numero(resultado.getElegida().getLitros()) + " L", x, y);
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
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(15, true));
        Pincel.textoCentrado(g, "Enter para continuar", PANEL_X + PANEL_ANCHO / 2, BARRA_Y - 24);
    }

    // ------------------------------------------------------------------ barra inferior

    private void dibujarBarraInferior(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRect(0, BARRA_Y, ancho(), alto() - BARRA_Y);
        if (fase == Fase.DESTINO) {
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
        g.drawString(mensaje, 20, fase == Fase.DESTINO ? BARRA_Y + 74 : BARRA_Y + 40);
    }

    private static String numero(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }
}
