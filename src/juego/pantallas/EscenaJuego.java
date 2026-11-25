package juego.pantallas;

import motor.Entrada;
import motor.Escena;
import motor.Temporizador;

import java.awt.event.KeyEvent;

/**
 * Adaptador entre el motor del KIT y nuestras escenas.
 *
 * El kit trabaja por consulta ("polling"): en cada paso la escena pregunta a Entrada qué teclas se presionaron.
 * Nuestras escenas, en cambio, reaccionan a eventos (tecla presionada, carácter escrito, click, mouse movido).
 * Esta clase abstracta hace la traducción una sola vez y después llama a actualizarEscena(dt).
 *
 * Como Entrada solo da códigos de tecla (no caracteres), el texto se arma a partir de VK_A..VK_Z, dígitos y espacio.
 * Tab no llega (Swing lo usa para mover el foco en el panel del kit), por eso el autocompletado usa la flecha derecha.
 */
public abstract class EscenaJuego extends Escena {

    private final Temporizador parpadeo = new Temporizador(0.5);
    private boolean cursorVisible = true;
    private int ultimoMouseX = -1;
    private int ultimoMouseY = -1;

    @Override
    public final void actualizar(double dt) {
        Entrada entrada = getEntrada();
        boolean mayuscula = entrada.estaPresionada(KeyEvent.VK_SHIFT);
        for (int codigo = KeyEvent.VK_A; codigo <= KeyEvent.VK_Z; codigo++) {
            if (entrada.fuePresionada(codigo)) {
                teclaPresionada(codigo);
                caracterEscrito((char) ((mayuscula ? 'A' : 'a') + (codigo - KeyEvent.VK_A)));
            }
        }
        for (int codigo = KeyEvent.VK_0; codigo <= KeyEvent.VK_9; codigo++) {
            if (entrada.fuePresionada(codigo)) {
                teclaPresionada(codigo);
                caracterEscrito((char) ('0' + (codigo - KeyEvent.VK_0)));
            }
        }
        for (int codigo = KeyEvent.VK_NUMPAD0; codigo <= KeyEvent.VK_NUMPAD9; codigo++) {
            if (entrada.fuePresionada(codigo)) {
                teclaPresionada(codigo);
                caracterEscrito((char) ('0' + (codigo - KeyEvent.VK_NUMPAD0)));
            }
        }
        if (entrada.fuePresionada(KeyEvent.VK_SPACE)) {
            teclaPresionada(KeyEvent.VK_SPACE);
            caracterEscrito(' ');
        }
        avisarSiFuePresionada(entrada, KeyEvent.VK_ENTER);
        avisarSiFuePresionada(entrada, KeyEvent.VK_ESCAPE);
        avisarSiFuePresionada(entrada, KeyEvent.VK_BACK_SPACE);
        avisarSiFuePresionada(entrada, KeyEvent.VK_TAB);
        avisarSiFuePresionada(entrada, KeyEvent.VK_RIGHT);
        avisarSiFuePresionada(entrada, KeyEvent.VK_LEFT);
        avisarSiFuePresionada(entrada, KeyEvent.VK_UP);
        avisarSiFuePresionada(entrada, KeyEvent.VK_DOWN);

        int x = entrada.getMouseX();
        int y = entrada.getMouseY();
        if (x != ultimoMouseX || y != ultimoMouseY) {
            ultimoMouseX = x;
            ultimoMouseY = y;
            mouseMovido(x, y);
        }
        if (entrada.huboClick()) {
            click(x, y);
        }
        if (parpadeo.avanzar(dt)) {
            cursorVisible = !cursorVisible;
        }
        actualizarEscena(dt);
    }

    private void avisarSiFuePresionada(Entrada entrada, int codigo) {
        if (entrada.fuePresionada(codigo)) {
            teclaPresionada(codigo);
        }
    }

    /** Lógica propia de cada escena, después de procesar la entrada. dt = segundos del paso. */
    protected abstract void actualizarEscena(double dt);

    /** Tecla presionada (códigos de java.awt.event.KeyEvent). */
    public void teclaPresionada(int codigo) {
    }

    /** Carácter escrito (letras, dígitos y espacio). */
    public void caracterEscrito(char c) {
    }

    public void click(int x, int y) {
    }

    public void mouseMovido(int x, int y) {
    }

    /** Parpadeo del cursor de texto (Temporizador del kit, cada medio segundo). */
    protected boolean isCursorVisible() {
        return cursorVisible;
    }

    protected void irA(Escena escena) {
        getContexto().irA(escena);
    }

    protected void salir() {
        getContexto().salir();
    }

    protected int ancho() {
        return getContexto().getAncho();
    }

    protected int alto() {
        return getContexto().getAlto();
    }
}
