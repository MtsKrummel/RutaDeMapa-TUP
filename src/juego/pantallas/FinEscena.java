package juego.pantallas;

import arboles.NodoBinario;
import estructuras.ListaEnlazada;
import juego.reglas.Etapa;
import juego.reglas.Partida;
import juego.reglas.Puntaje;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Escena 3: fin de la partida. Muestra el puntaje, dibuja el árbol de campaña con el camino recorrido
 * y pide el nombre para guardar en el ranking.
 */
public class FinEscena extends EscenaJuego {

    private static final int ARBOL_Y = 250;
    private static final int NIVEL_ALTO = 75;

    private final DatosJuego datos;
    private final Partida partida;
    private final String motivo;
    private final ListaEnlazada<NodoBinario<Etapa>> recorrido;
    private String nombre = "";
    private String error = "";

    public FinEscena(DatosJuego datos, Partida partida, String motivo) {
        this.datos = datos;
        this.partida = partida;
        this.motivo = motivo == null ? "" : motivo;
        this.recorrido = partida.getRecorrido();
    }

    @Override
    protected void actualizarEscena(double dt) {
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, ancho(), alto());
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(36, true));
        Pincel.textoCentrado(g, partida.isGanada() ? "¡Ganaste!"
                : "Fin del viaje en " + partida.getNombreFase(), 500, 60);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(18, false));
        Pincel.textoCentrado(g, motivo, 500, 95);
        g.setFont(Paleta.fuente(26, true));
        Pincel.textoCentrado(g, partida.getPuntos() + " puntos  ·  " + partida.getAciertos() + " de "
                + partida.getRondasJugadas() + " rutas acertadas", 500, 140);

        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(14, false));
        Pincel.textoCentrado(g, "Tu camino por el árbol de campaña (derecha = acertaste, izquierda = fallaste):", 500, 205);
        dibujarNodo(g, datos.getCampania().getRaiz(), 500, ARBOL_Y, 240);

        g.setColor(Paleta.PANEL);
        g.fillRoundRect(250, 590, 500, 90, 14, 14);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(15, true));
        g.drawString("Tu nombre para el ranking:", 270, 615);
        g.setColor(Paleta.FONDO);
        g.fillRoundRect(270, 625, 300, 34, 8, 8);
        g.setColor(Paleta.TEXTO);
        g.setFont(Paleta.fuente(17, false));
        boolean cursor = isCursorVisible();
        g.drawString(nombre + (cursor ? "|" : ""), 280, 649);
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(13, false));
        g.drawString("Enter: guardar  ·  Esc: menú", 585, 648);
        if (!error.isEmpty()) {
            g.setColor(Paleta.ERROR);
            Pincel.textoCentrado(g, error, 500, 578);
        }
    }

    /** Dibujo recursivo del árbol: cada nivel baja NIVEL_ALTO píxeles y la separación horizontal se reduce a la mitad. */
    private void dibujarNodo(Graphics2D g, NodoBinario<Etapa> nodo, int x, int y, int separacion) {
        if (nodo == null) {
            return; // caso base
        }
        g.setStroke(new BasicStroke(2f));
        if (nodo.getIzquierdo() != null) {
            g.setColor(recorrido.contiene(nodo.getIzquierdo()) && recorrido.contiene(nodo) ? Paleta.ERROR : Paleta.CALLE);
            g.drawLine(x, y, x - separacion, y + NIVEL_ALTO);
            dibujarNodo(g, nodo.getIzquierdo(), x - separacion, y + NIVEL_ALTO, separacion / 2);
        }
        if (nodo.getDerecho() != null) {
            g.setColor(recorrido.contiene(nodo.getDerecho()) && recorrido.contiene(nodo) ? Paleta.ACIERTO : Paleta.CALLE);
            g.drawLine(x, y, x + separacion, y + NIVEL_ALTO);
            dibujarNodo(g, nodo.getDerecho(), x + separacion, y + NIVEL_ALTO, separacion / 2);
        }
        boolean visitado = recorrido.contiene(nodo);
        int r = visitado ? 13 : 9;
        g.setColor(visitado ? Paleta.DORADO : Paleta.BARRIO_INACCESIBLE);
        g.fillOval(x - r, y - r, r * 2, r * 2);
        g.setColor(visitado ? Paleta.TEXTO : Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(visitado ? 12 : 10, visitado));
        // Solo se escribe el nombre de las rondas jugadas; las demás muestran su fase (F1, F2, F3)
        Pincel.textoCentrado(g, visitado ? nodo.getDato().getNombre() : "F" + nodo.getDato().getFase(), x, y + r + 14);
        g.setStroke(new BasicStroke(1f));
    }

    private void guardar() {
        String n = nombre.trim().isEmpty() ? "Jugador" : nombre.trim();
        try {
            Puntaje p = new Puntaje(n, partida.getPuntos(), partida.getAciertos(), partida.getFaseMaxima());
            datos.registrarPuntaje(p);
            irA(new RankingEscena(datos, p));
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }
    }

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_ENTER) {
            guardar();
        } else if (codigo == KeyEvent.VK_ESCAPE) {
            irA(new MenuEscena(datos));
        } else if (codigo == KeyEvent.VK_BACK_SPACE && !nombre.isEmpty()) {
            nombre = nombre.substring(0, nombre.length() - 1);
        }
    }

    @Override
    public void caracterEscrito(char c) {
        if ((Character.isLetterOrDigit(c) || c == ' ') && nombre.length() < Puntaje.LARGO_MAXIMO_NOMBRE) {
            nombre += c;
        }
    }
}
