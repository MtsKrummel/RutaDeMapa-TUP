package juego.pantallas;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import markov.ModeloMarkov;
import markov.ResultadoGeneracion;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Escena 5: laboratorio de Markov. Compara nombres generados con k = 1, 2, 3 y 4 (lo pide el informe)
 * y permite elegir el k que usa el juego.
 */
public class LaboratorioEscena extends EscenaJuego {

    private static final int ORDENES = 4;
    private static final int NOMBRES_POR_ORDEN = 7;

    private final DatosJuego datos;
    private ListaEnlazada<ModeloMarkov> modelos = new ListaEnlazada<>();
    private ListaEnlazada<ListaEnlazada<ResultadoGeneracion>> generados = new ListaEnlazada<>();

    public LaboratorioEscena(DatosJuego datos) {
        this.datos = datos;
    }

    @Override
    public void alEntrar() {
        modelos = new ListaEnlazada<>();
        for (int k = 1; k <= ORDENES; k++) {
            modelos.agregar(datos.crearModelo(k));
        }
        generar();
    }

    private void generar() {
        generados = new ListaEnlazada<>();
        Iterador<ModeloMarkov> it = modelos.iterador();
        while (it.hayMas()) {
            ModeloMarkov m = it.siguiente();
            ListaEnlazada<ResultadoGeneracion> nombres = new ListaEnlazada<>();
            for (int i = 0; i < NOMBRES_POR_ORDEN; i++) {
                nombres.agregar(m.generar(datos.getAzar()));
            }
            generados.agregar(nombres);
        }
    }

    @Override
    protected void actualizarEscena(double dt) {
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, ancho(), alto());
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(34, true));
        Pincel.textoCentrado(g, "Laboratorio de Markov", 500, 60);
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(14, false));
        Pincel.textoCentrado(g, "Nombres de ciudades generados por caracteres con distintos órdenes k (corpus: "
                + datos.getCorpus().tamanio() + " nombres de datos/corpus_ciudades.txt)", 500, 90);

        int ancho = 225;
        for (int i = 0; i < ORDENES; i++) {
            int k = i + 1;
            int x = 35 + i * (ancho + 10);
            boolean enUso = k == datos.getOrdenMarkov();
            g.setColor(enUso ? Paleta.PANEL_CLARO : Paleta.PANEL);
            g.fillRoundRect(x, 115, ancho, 470, 14, 14);
            if (enUso) {
                g.setColor(Paleta.DORADO);
                g.drawRoundRect(x, 115, ancho, 470, 14, 14);
            }
            ModeloMarkov m = modelos.obtener(i);
            g.setColor(Paleta.DORADO);
            g.setFont(Paleta.fuente(22, true));
            g.drawString("k = " + k + (enUso ? "  (en uso)" : ""), x + 14, 148);
            g.setColor(Paleta.TEXTO_SUAVE);
            g.setFont(Paleta.fuente(12, false));
            g.drawString("Contextos: " + m.cantidadContextos() + " · altura ABB: " + m.alturaTabla(), x + 14, 170);
            int y = 205;
            Iterador<ResultadoGeneracion> it = generados.obtener(i).iterador();
            while (it.hayMas()) {
                ResultadoGeneracion r = it.siguiente();
                g.setColor(r.isRespaldo() ? Paleta.ERROR : Paleta.TEXTO);
                g.setFont(Paleta.fuente(17, true));
                g.drawString(r.getTexto() + (datos.getCorpus().contiene(r.getTexto()) ? " *" : ""), x + 14, y);
                g.setColor(r.tieneAvisos() ? Paleta.AVISO : Paleta.TEXTO_SUAVE);
                g.setFont(Paleta.fuente(11, false));
                g.drawString(r.descripcionAvisos(), x + 14, y + 16);
                y += 52;
            }
        }
        g.setColor(Paleta.TEXTO_SUAVE);
        g.setFont(Paleta.fuente(13, false));
        Pincel.textoCentrado(g, "* = el nombre ya existe en el corpus (con k alto el modelo tiende a copiar; con k bajo inventa sin sentido).", 500, 610);
        g.setColor(Paleta.DORADO);
        g.setFont(Paleta.fuente(15, true));
        Pincel.textoCentrado(g, "Espacio: generar otra vez  ·  1-4: usar ese k en el juego  ·  Esc: menú", 500, 650);
    }

    @Override
    public void teclaPresionada(int codigo) {
        if (codigo == KeyEvent.VK_SPACE) {
            generar();
        } else if (codigo >= KeyEvent.VK_1 && codigo <= KeyEvent.VK_4) {
            datos.setOrdenMarkov(codigo - KeyEvent.VK_0);
        } else if (codigo == KeyEvent.VK_ESCAPE || codigo == KeyEvent.VK_ENTER) {
            irA(new MenuEscena(datos));
        }
    }
}
