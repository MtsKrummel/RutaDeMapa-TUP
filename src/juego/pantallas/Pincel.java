package juego.pantallas;

import java.awt.FontMetrics;
import java.awt.Graphics2D;

/** Utilidades para dibujar texto. */
public final class Pincel {

    private Pincel() {
    }

    public static void textoCentrado(Graphics2D g, String texto, int centroX, int baseY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, centroX - fm.stringWidth(texto) / 2, baseY);
    }

    public static void textoDerecha(Graphics2D g, String texto, int derechaX, int baseY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, derechaX - fm.stringWidth(texto), baseY);
    }

    /**
     * Dibuja un texto partiéndolo en renglones que no superen 'ancho' píxeles.
     * Devuelve la coordenada y del renglón siguiente. Se dibujan como máximo 'maxRenglones'.
     */
    public static int parrafo(Graphics2D g, String texto, int x, int y, int ancho, int maxRenglones) {
        FontMetrics fm = g.getFontMetrics();
        int altoRenglon = fm.getHeight();
        StringBuilder renglon = new StringBuilder();
        int renglones = 0;
        int i = 0;
        while (i < texto.length() && renglones < maxRenglones) {
            int fin = texto.indexOf(' ', i);
            if (fin < 0) {
                fin = texto.length();
            }
            String palabra = texto.substring(i, fin);
            String prueba = renglon.length() == 0 ? palabra : renglon + " " + palabra;
            if (fm.stringWidth(prueba) > ancho && renglon.length() > 0) {
                g.drawString(renglon.toString(), x, y);
                y += altoRenglon;
                renglones++;
                renglon.setLength(0);
                renglon.append(palabra);
            } else {
                renglon.setLength(0);
                renglon.append(prueba);
            }
            i = fin + 1;
        }
        if (renglon.length() > 0 && renglones < maxRenglones) {
            g.drawString(renglon.toString(), x, y);
            y += altoRenglon;
        }
        return y;
    }
}
