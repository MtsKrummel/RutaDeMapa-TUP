package tokens;

/** Unidad que produce el tokenizador: el texto y si pertenece al vocabulario del trie. */
public class Token {

    private final String texto;
    private final boolean reconocido;

    public Token(String texto, boolean reconocido) {
        if (texto == null || texto.isEmpty()) {
            throw new IllegalArgumentException("Un token no puede ser vacío");
        }
        this.texto = texto;
        this.reconocido = reconocido;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isReconocido() {
        return reconocido;
    }

    @Override
    public String toString() {
        return reconocido ? "[" + texto + "]" : "¿" + texto + "?";
    }
}
