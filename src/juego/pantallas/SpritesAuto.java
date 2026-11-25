package juego.pantallas;

import estructuras.ListaEnlazada;

import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.RenderingHints;

/**
 * Sprites del Ford Falcon verde: 4 direcciones x 6 cuadros de animación.
 *
 * Carpeta: recursos/sprites/ford_falcon_verde/
 * Nombres: falcon_verde_&lt;direccion&gt;_&lt;cuadro&gt;.png   (direccion = derecha, izquierda, arriba, abajo; cuadro = 00..05)
 *
 * Cada dirección es una ListaEnlazada de imágenes (los cuadros en orden). Se cargan con ImageIcon de Swing.
 * Si falta alguna imagen, isDisponible() da false y la partida dibuja un auto simple: el juego nunca se rompe
 * por un recurso faltante (lo mismo que con los archivos de datos).
 */
public class SpritesAuto {

    public static final String CARPETA = "recursos/sprites/ford_falcon_verde";
    public static final String PREFIJO = "falcon_verde_";
    public static final int CUADROS = 6;
    /** Cuadros por segundo de la animación mientras el auto anda. */
    public static final double CUADROS_POR_SEGUNDO = 12;

    private final ListaEnlazada<Image> derecha = new ListaEnlazada<>();
    private final ListaEnlazada<Image> izquierda = new ListaEnlazada<>();
    private final ListaEnlazada<Image> arriba = new ListaEnlazada<>();
    private final ListaEnlazada<Image> abajo = new ListaEnlazada<>();
    private final String faltante;

    private SpritesAuto(String carpeta) {
        String falta = cargarTira(carpeta, DireccionAuto.DERECHA, null);
        falta = cargarTira(carpeta, DireccionAuto.IZQUIERDA, falta);
        falta = cargarTira(carpeta, DireccionAuto.ARRIBA, falta);
        falta = cargarTira(carpeta, DireccionAuto.ABAJO, falta);
        this.faltante = falta;
    }

    /** Carga los 6 cuadros de una dirección. Devuelve el primer archivo que falta (o el que ya faltaba). */
    private String cargarTira(String carpeta, DireccionAuto direccion, String faltaAntes) {
        String falta = faltaAntes;
        for (int i = 0; i < CUADROS; i++) {
            String ruta = carpeta + "/" + nombreArchivo(direccion, i);
            ImageIcon icono = new ImageIcon(ruta);
            if (icono.getImageLoadStatus() != MediaTracker.COMPLETE || icono.getIconWidth() <= 0) {
                if (falta == null) {
                    falta = ruta;
                }
            } else {
                tira(direccion).agregar(icono.getImage());
            }
        }
        return falta;
    }

    /** Carga los 24 cuadros de la carpeta. Nunca lanza excepción: si falta algo, queda "no disponible". */
    public static SpritesAuto cargar(String carpeta) {
        return new SpritesAuto(carpeta);
    }

    /** falcon_verde_derecha_00.png */
    public static String nombreArchivo(DireccionAuto direccion, int cuadro) {
        return PREFIJO + direccion.getNombreArchivo() + "_" + (cuadro < 10 ? "0" : "") + cuadro + ".png";
    }

    public boolean isDisponible() {
        return faltante == null;
    }

    /** Ruta del primer archivo que no se pudo cargar (para el aviso del menú), o null. */
    public String getFaltante() {
        return faltante;
    }

    private ListaEnlazada<Image> tira(DireccionAuto d) {
        switch (d) {
            case IZQUIERDA: return izquierda;
            case ARRIBA: return arriba;
            case ABAJO: return abajo;
            default: return derecha;
        }
    }

    public Image cuadro(DireccionAuto direccion, int numero) {
        ListaEnlazada<Image> t = tira(direccion);
        return t.obtener(Math.floorMod(numero, t.tamanio()));
    }

    /**
     * Dibuja el cuadro centrado en (x, y), apoyado sobre ese punto (las ruedas tocan y), ampliado 'escala' veces.
     * Se usa "vecino más cercano" para que los píxeles se vean nítidos y no borrosos.
     */
    public void dibujar(Graphics2D g, DireccionAuto direccion, int numero, int x, int y, int escala) {
        Image img = cuadro(direccion, numero);
        int ancho = img.getWidth(null) * escala;
        int alto = img.getHeight(null) * escala;
        Object anterior = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, x - ancho / 2, y - alto, ancho, alto, null);
        if (anterior != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, anterior);
        }
    }
}
