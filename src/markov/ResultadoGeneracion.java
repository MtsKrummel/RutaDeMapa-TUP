package markov;

/**
 * Lo que devuelve el modelo al generar: el texto y los avisos del control de calidad
 * (el modelo nunca se corta "en silencio").
 */
public class ResultadoGeneracion {

    private final String texto;
    private final int retrocesos;
    private final int reinicios;
    private final boolean cortado;
    private final boolean respaldo;

    public ResultadoGeneracion(String texto, int retrocesos, int reinicios, boolean cortado, boolean respaldo) {
        if (texto == null || texto.isEmpty()) {
            throw new IllegalArgumentException("El modelo no puede devolver un texto vacío");
        }
        this.texto = texto;
        this.retrocesos = retrocesos;
        this.reinicios = reinicios;
        this.cortado = cortado;
        this.respaldo = respaldo;
    }

    public String getTexto() {
        return texto;
    }

    /** Veces que no había sucesores para el contexto de orden k y se usó un contexto más corto. */
    public int getRetrocesos() {
        return retrocesos;
    }

    /** Veces que se descartó un intento (quedó demasiado corto) y se empezó de nuevo. */
    public int getReinicios() {
        return reinicios;
    }

    /** true si se llegó al largo máximo sin encontrar el fin y se cortó. */
    public boolean isCortado() {
        return cortado;
    }

    /** true si el modelo no tenía datos y se devolvió el nombre de respaldo. */
    public boolean isRespaldo() {
        return respaldo;
    }

    public boolean tieneAvisos() {
        return retrocesos > 0 || reinicios > 0 || cortado || respaldo;
    }

    public String descripcionAvisos() {
        if (!tieneAvisos()) {
            return "sin avisos";
        }
        StringBuilder sb = new StringBuilder();
        if (respaldo) {
            sb.append("modelo sin datos: nombre de respaldo; ");
        }
        if (retrocesos > 0) {
            sb.append(retrocesos).append(" retroceso(s) de contexto; ");
        }
        if (reinicios > 0) {
            sb.append(reinicios).append(" reinicio(s); ");
        }
        if (cortado) {
            sb.append("cortado por largo máximo; ");
        }
        return sb.substring(0, sb.length() - 2);
    }

    @Override
    public String toString() {
        return texto + " (" + descripcionAvisos() + ")";
    }
}
