package tokens;

/**
 * Normaliza texto para comparar lo que escribe el jugador con el vocabulario:
 * minúsculas y sin tildes ("Estación Lunar" y "estacion lunar" valen lo mismo).
 */
public final class Normalizador {

    private Normalizador() {
    }

    /**
     * Pasa a minúsculas y quita tildes SIN cambiar la longitud del texto
     * (así una posición del texto normalizado corresponde a la misma posición del original).
     */
    public static String normalizarLetras(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            sb.append(sinTilde(Character.toLowerCase(texto.charAt(i))));
        }
        return sb.toString();
    }

    /** normalizarLetras + espacios repetidos colapsados + recorte de extremos. */
    public static String normalizar(String texto) {
        String letras = normalizarLetras(texto);
        StringBuilder sb = new StringBuilder(letras.length());
        boolean espacioPendiente = false;
        for (int i = 0; i < letras.length(); i++) {
            char c = letras.charAt(i);
            if (Character.isWhitespace(c)) {
                espacioPendiente = sb.length() > 0;
            } else {
                if (espacioPendiente) {
                    sb.append(' ');
                    espacioPendiente = false;
                }
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static char sinTilde(char c) {
        switch (c) {
            case 'á': case 'à': case 'ä': return 'a';
            case 'é': case 'è': case 'ë': return 'e';
            case 'í': case 'ì': case 'ï': return 'i';
            case 'ó': case 'ò': case 'ö': return 'o';
            case 'ú': case 'ù': case 'ü': return 'u';
            default: return c;
        }
    }
}
