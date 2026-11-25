package juego.pantallas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Botón rectangular clickeable con texto centrado. */
public class Boton {

    private final int x;
    private final int y;
    private final int ancho;
    private final int alto;
    private final String texto;
    private boolean resaltado;

    public Boton(int x, int y, int ancho, int alto, String texto) {
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("El botón necesita tamaño positivo");
        }
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.texto = texto == null ? "" : texto;
    }

    public boolean contiene(int px, int py) {
        return px >= x && px <= x + ancho && py >= y && py <= y + alto;
    }

    public void setResaltado(boolean resaltado) {
        this.resaltado = resaltado;
    }

    public String getTexto() {
        return texto;
    }

    public void dibujar(Graphics2D g, Color fondo, Color fondoResaltado, Color borde, Color letra) {
        g.setColor(resaltado ? fondoResaltado : fondo);
        g.fillRoundRect(x, y, ancho, alto, 14, 14);
        g.setColor(borde);
        g.setStroke(new BasicStroke(resaltado ? 3f : 1.5f));
        g.drawRoundRect(x, y, ancho, alto, 14, 14);
        g.setColor(letra);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        Pincel.textoCentrado(g, texto, x + ancho / 2, y + alto / 2 + 6);
    }
}
