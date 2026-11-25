package juego.pantallas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import juego.reglas.Puntaje;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Escena 4: ranking. Los puntajes salen del in-orden ITERATIVO (con Pila) del ABB, ya ordenados. */
public class RankingEscena extends EscenaJuego {

    private final DatosJuego datos;
    private final Puntaje destacado;

    public RankingEscena(DatosJuego datos, Puntaje destacado) {
        this.datos = datos;
        this.destacado = destacado;
    }

    @Override
    protected void actualizarEscena(double dt) {
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, ancho(), alto());
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(38, true));
        Pincel.textoCentrado(g, "Ranking de conductores", 500, 80);

        g.setColor(Paleta.PANEL);
        g.fillRoundRect(220, 120, 560, 470, 16, 16);
        ListaEnlazada<Puntaje> mejores = datos.getRanking().mejores();
        g.setFont(Paleta.fuente(15, true));
        g.setColor(Paleta.TEXTO_SUAVE);
        g.drawString("#", 250, 155);
        g.drawString("Nombre", 300, 155);
        Pincel.textoDerecha(g, "Nivel", 545, 155);
        Pincel.textoDerecha(g, "Aciertos", 640, 155);
        Pincel.textoDerecha(g, "Puntos", 750, 155);
        if (mejores.estaVacia()) {
            g.setColor(Paleta.TEXTO);
            g.setFont(Paleta.fuente(18, false));
            Pincel.textoCentrado(g, "Todavía no hay puntajes. ¡Jugá una partida!", 500, 300);
        }
        int y = 195;
        int posicion = 1;
        Iterador<Puntaje> it = mejores.iterador();
        while (it.hayMas()) {
            Puntaje p = it.siguiente();
            boolean esDestacado = p.equals(destacado);
            if (esDestacado) {
                g.setColor(Paleta.PANEL_CLARO);
                g.fillRoundRect(235, y - 25, 530, 36, 10, 10);
            }
            g.setColor(posicion <= 3 ? Paleta.DORADO : Paleta.TEXTO);
            g.setFont(Paleta.fuente(18, esDestacado || posicion <= 3));
            g.drawString(String.valueOf(posicion), 250, y);
            g.drawString(p.getNombre(), 300, y);
            Pincel.textoDerecha(g, String.valueOf(p.getNivel()), 545, y);
            Pincel.textoDerecha(g, String.valueOf(p.getAciertos()), 640, y);
            Pincel.textoDerecha(g, String.valueOf(p.getPuntos()), 750, y);
            y += 39;
            posicion++;
        }
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(13, false));
        Pincel.textoCentrado(g, "ABB del ranking: " + datos.getRanking().tamanio() + " nodos, altura "
                + datos.getRanking().alturaArbol() + "  ·  se guardan los " + datos.getRanking().getCapacidad()
                + " mejores (el peor se elimina del ABB)", 500, 620);
        if (destacado != null && datos.getRanking().posicionDe(destacado) < 0) {
            g.setColor(Paleta.AVISO);
            Pincel.textoCentrado(g, destacado.getNombre() + ": " + destacado.getPuntos()
                    + " puntos no alcanzaron para entrar al ranking.", 500, 645);
        }
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(15, true));
        Pincel.textoCentrado(g, "Enter o Esc: volver al menú", 500, 675);
    }

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_ESCAPE || codigo == KeyEvent.VK_SPACE) {
            irA(new MenuEscena(datos));
        }
    }

    @Override
    public void click(int x, int y) {
        irA(new MenuEscena(datos));
    }
}
