package juego.pantallas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import juego.reglas.JuegoException;
import juego.reglas.DatosIniciales;
import juego.reglas.Etapa;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Escena 1: menú principal. Muestra las 3 fases por las que crece la ciudad y los avisos de los
 * archivos (faltantes o dañados).
 */
public class MenuEscena extends EscenaJuego {

    private static final int TARJETA_Y = 178;
    private static final int TARJETA_ALTO = 76;
    private static final int TARJETA_ANCHO = 270;
    private static final int TARJETA_X0 = 75;
    private static final int TARJETA_SEPARACION = 290;
    private static final int FLECHA_ANCHO = TARJETA_SEPARACION - TARJETA_ANCHO;

    private final DatosJuego datos;
    private final Boton jugar = new Boton(140, 280, 260, 50, "Jugar  [Enter]");
    private final Boton ranking = new Boton(140, 340, 260, 50, "Ranking  [R]");
    private final Boton laboratorio = new Boton(140, 400, 260, 50, "Laboratorio  [M]");
    private final Boton botonSalir = new Boton(140, 460, 260, 50, "Salir  [Esc]");
    private final ListaEnlazada<Boton> botones = new ListaEnlazada<>();
    private String nombreDeMuestra = "";
    private String error = "";
    private double reloj;

    public MenuEscena(DatosJuego datos) {
        this.datos = datos;
        botones.agregar(jugar);
        botones.agregar(ranking);
        botones.agregar(laboratorio);
        botones.agregar(botonSalir);
    }

    @Override
    public void alEntrar() {
        nombreDeMuestra = datos.getModelo().generar(datos.getAzar()).getTexto();
    }

    @Override
    protected void actualizarEscena(double dt) {
        reloj += dt;
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, ancho(), alto());
        dibujarEstrellas(g);

        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(44, true));
        Pincel.textoCentrado(g, "El Peor GPS del Mundo", 500, 90);
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(18, false));
        Pincel.textoCentrado(g, "Recorré Resistencia por el camino más corto... con la nafta justa.", 500, 124);
        g.setFont(Paleta.fuente(14, false));
        Pincel.textoCentrado(g, "Las rutas tienen nombres mágicos inventados por Markov, como «Senda " + nombreDeMuestra
                + "» (k=" + datos.getOrdenMarkov() + ")", 500, 154);

        dibujarNiveles(g);
        Iterador<Boton> it = botones.iterador();
        while (it.hayMas()) {
            it.siguiente().dibujar(g, Paleta.PANEL, Paleta.PANEL_CLARO, Paleta.BORDE, Paleta.TEXTO);
        }
        dibujarComoSeJuega(g);
        dibujarAvisos(g);

        if (!error.isEmpty()) {
            g.setColor(Paleta.ERROR);
            g.setFont(Paleta.fuente(15, true));
            Pincel.textoCentrado(g, error, 500, 535);
        }
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(12, false));
        Pincel.textoCentrado(g, "Mapa: " + datos.getMapa().cantidadVertices() + " lugares, "
                + datos.getMapa().cantidadAristas() + " calles  ·  Campaña: "
                + datos.getCampania().cantidadNodos() + " rondas posibles, hasta " + datos.getCampania().altura()
                + " por partida  ·  Ranking: " + datos.getRanking().tamanio() + " puntajes", 500, 690);
    }

    /** Las tres fases por las que crece el mapa (solo informativas: se juegan en orden). */
    private void dibujarNiveles(Graphics2D g) {
        for (int f = 1; f <= DatosIniciales.FASES; f++) {
            int x = TARJETA_X0 + (f - 1) * TARJETA_SEPARACION;
            int lugares = DatosIniciales.lugaresHastaFase(datos.getMapa(), f).tamanio();
            g.setColor(Paleta.PANEL);
            g.fillRoundRect(x, TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO, 14, 14);
            g.setColor(f == 1 ? Paleta.DORADO : Paleta.BORDE);
            g.setStroke(new BasicStroke(f == 1 ? 3f : 1.5f));
            g.drawRoundRect(x, TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO, 14, 14);
            g.setStroke(new BasicStroke(1f));
            g.setColor(f == 1 ? Paleta.DORADO : Paleta.TEXTO);
            g.setFont(Paleta.fuente(16, true));
            g.drawString("Fase " + f + ": " + DatosIniciales.nombreFase(f), x + 14, TARJETA_Y + 25);
            g.setColor(Paleta.TEXTO);
            g.setFont(Paleta.fuente(13, false));
            g.drawString(lugares + " lugares  ·  " + Etapa.cantidadRutas(f) + " rutas", x + 14, TARJETA_Y + 46);
            g.setColor(Paleta.TEXTO_SUAVE);
            g.drawString(DatosIniciales.segundosFase(f) + " segundos  ·  puntos x" + f, x + 14, TARJETA_Y + 65);
            if (f < DatosIniciales.FASES) {
                int fx = x + TARJETA_ANCHO + FLECHA_ANCHO / 2;
                int fy = TARJETA_Y + TARJETA_ALTO / 2;
                g.setColor(Paleta.DORADO);
                g.setFont(Paleta.fuente(18, true));
                Pincel.textoCentrado(g, "›", fx, fy + 6);
            }
        }
    }

    private void dibujarEstrellas(Graphics2D g) {
        for (int i = 0; i < 60; i++) {
            int x = (i * 197) % 1000;
            int y = (i * 113) % 700;
            int brillo = 120 + (int) (100 * Math.abs(Math.sin(reloj * 1.3 + i)));
            g.setColor(new java.awt.Color(brillo, brillo, 255, 160));
            g.fillOval(x, y, 2 + i % 2, 2 + i % 2);
        }
    }

    private void dibujarComoSeJuega(Graphics2D g) {
        g.setColor(Paleta.PANEL);
        g.fillRoundRect(440, 280, 420, 230, 16, 16);
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(16, true));
        g.drawString("Cómo se juega", 460, 307);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(13, false));
        int y = 330;
        y = Pincel.parrafo(g, "1. Escribí a dónde querés ir (ej.: \"llevame a la catedral\"). La flecha → autocompleta.", 460, y, 380, 3);
        y = Pincel.parrafo(g, "2. El GPS te da varias rutas y carga la nafta JUSTA para la más corta. Elegí con su letra.", 460, y + 6, 380, 3);
        y = Pincel.parrafo(g, "3. Si acertás, la ciudad crece: más lugares, el doble de rutas y menos tiempo.", 460, y + 6, 380, 3);
        Pincel.parrafo(g, "Si fallás o se acaba el tiempo, perdés una vida y repetís la fase. Tenés 3 vidas.", 460, y + 6, 380, 3);
    }

    private void dibujarAvisos(Graphics2D g) {
        ListaEnlazada<String> avisos = datos.getAvisos();
        if (avisos.estaVacia()) {
            return;
        }
        g.setColor(Paleta.PANEL);
        g.fillRoundRect(30, 550, 940, 120, 14, 14);
        g.setColor(Paleta.AVISO);
        g.setFont(Paleta.fuente(14, true));
        g.drawString("Avisos al cargar los datos (" + avisos.tamanio() + "):", 45, 573);
        g.setFont(Paleta.fuente(12, false));
        int y = 593;
        Iterador<String> it = avisos.iterador();
        int mostrados = 0;
        while (it.hayMas() && mostrados < 4) {
            g.drawString("• " + it.siguiente(), 45, y);
            y += 18;
            mostrados++;
        }
        if (avisos.tamanio() > 4) {
            g.drawString("... y " + (avisos.tamanio() - 4) + " más", 45, y);
        }
    }

    private void iniciarPartida() {
        try {
            irA(new PartidaEscena(datos, datos.nuevaPartida()));
        } catch (JuegoException e) {
            error = "No se puede jugar: " + e.getMessage();
        }
    }

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE) {
            iniciarPartida();
        } else if (codigo == KeyEvent.VK_R) {
            irA(new RankingEscena(datos, null));
        } else if (codigo == KeyEvent.VK_M) {
            irA(new LaboratorioEscena(datos));
        } else if (codigo == KeyEvent.VK_ESCAPE) {
            salir();
        }
    }

    @Override
    public void click(int x, int y) {
        if (jugar.contiene(x, y)) {
            iniciarPartida();
        } else if (ranking.contiene(x, y)) {
            irA(new RankingEscena(datos, null));
        } else if (laboratorio.contiene(x, y)) {
            irA(new LaboratorioEscena(datos));
        } else if (botonSalir.contiene(x, y)) {
            salir();
        }
    }

    @Override
    public void mouseMovido(int x, int y) {
        Iterador<Boton> it = botones.iterador();
        while (it.hayMas()) {
            Boton b = it.siguiente();
            b.setResaltado(b.contiene(x, y));
        }
    }
}
