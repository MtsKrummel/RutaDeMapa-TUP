package juego.pantallas;

import java.awt.Color;
import java.awt.Font;

/** Colores y fuentes del juego (estética "noche mágica"). */
public final class Paleta {

    public static final Color FONDO = new Color(0x14, 0x12, 0x2B);
    public static final Color FONDO_MAPA = new Color(0x1C, 0x1B, 0x3A);
    public static final Color PANEL = new Color(0x26, 0x23, 0x4D);
    public static final Color PANEL_CLARO = new Color(0x34, 0x30, 0x66);
    public static final Color BORDE = new Color(0x6E, 0x63, 0xC9);
    public static final Color TEXTO = new Color(0xEE, 0xEA, 0xFF);
    public static final Color TEXTO_SUAVE = new Color(0xA9, 0xA3, 0xD6);
    public static final Color DORADO = new Color(0xFF, 0xCC, 0x4D);
    public static final Color CALLE = new Color(0x5D, 0x58, 0x8F);
    public static final Color BARRIO = new Color(0x8E, 0x7C, 0xFF);
    public static final Color BARRIO_INACCESIBLE = new Color(0x4A, 0x47, 0x66);
    public static final Color ACIERTO = new Color(0x4C, 0xD9, 0x7B);
    public static final Color ERROR = new Color(0xFF, 0x5C, 0x7A);
    public static final Color AVISO = new Color(0xFF, 0xA9, 0x4D);
    public static final Color RUTA_1 = new Color(0xFF, 0x8A, 0x3D);
    public static final Color RUTA_2 = new Color(0x3D, 0xD6, 0xFF);
    public static final Color RUTA_3 = new Color(0xF2, 0x5C, 0xFF);

    public static final String FAMILIA = Font.SANS_SERIF;

    private Paleta() {
    }

    public static Color colorRuta(int indice) {
        switch (indice % 12) {
            case 0: return RUTA_1;
            case 1: return RUTA_2;
            case 2: return RUTA_3;
            case 3: return new Color(0xFF, 0xE1, 0x4D);
            case 4: return new Color(0x5C, 0x8B, 0xFF);
            case 5: return new Color(0xFF, 0x5C, 0x9E);
            case 6: return new Color(0xB3, 0x8C, 0xFF);
            case 7: return new Color(0x3D, 0xFF, 0xD0);
            case 8: return new Color(0xFF, 0xB3, 0x8A);
            case 9: return new Color(0x8A, 0xE0, 0xFF);
            case 10: return new Color(0xFF, 0x4D, 0x4D);
            default: return new Color(0xD9, 0xFF, 0x5C);
        }
    }

    public static Font fuente(int tamanio, boolean negrita) {
        return new Font(FAMILIA, negrita ? Font.BOLD : Font.PLAIN, tamanio);
    }
}
