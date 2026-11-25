package persistencia;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;

/**
 * Archivo de un GRAFO (un mapa por nivel: datos/mapa_chica.txt, mapa_mediana.txt, mapa_enorme.txt).
 * Formato, una cosa por línea, separada por ';':
 *
 *   V;nombre;x;y              un barrio (vértice) y su posición en pantalla
 *   A;origen;destino;litros   una calle de mano única (arista dirigida) y su consumo
 *
 * Ejemplo:  V;Plaza 25 de Mayo;360;320
 *           A;Plaza 25 de Mayo;Catedral;4
 *
 * Los barrios deben aparecer antes que las calles que los usan. Una calle doble mano son dos líneas A.
 * Línea dañada: barrio desconocido, número inválido, campos de más o de menos → se avisa y se ignora.
 */
public class ArchivoMapa extends ArchivoTexto<Grafo<Barrio>> {

    private final int nivel;

    /** @param nivel de qué nivel es el mapa (decide los datos iniciales si el archivo falta). */
    public ArchivoMapa(String ruta, int nivel) {
        super(ruta);
        if (nivel < 1 || nivel > DatosIniciales.CANTIDAD_NIVELES) {
            throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
        this.nivel = nivel;
    }

    @Override
    protected Grafo<Barrio> crearVacio() {
        return new Grafo<>();
    }

    @Override
    protected void procesarLinea(String linea, Grafo<Barrio> mapa) throws LineaDanadaException {
        String[] campos = linea.split(";");
        if (campos.length != 4) {
            throw new LineaDanadaException("se esperaban 4 campos y hay " + campos.length);
        }
        String tipo = campos[0].trim().toUpperCase();
        if (tipo.equals("V")) {
            Barrio b = new Barrio(campos[1].trim(), entero(campos[2], "x"), entero(campos[3], "y"));
            if (!mapa.agregarVertice(b)) {
                throw new LineaDanadaException("barrio repetido: " + b.getNombre());
            }
        } else if (tipo.equals("A")) {
            Barrio origen = new Barrio(campos[1].trim());
            Barrio destino = new Barrio(campos[2].trim());
            if (!mapa.existeVertice(origen) || !mapa.existeVertice(destino)) {
                throw new LineaDanadaException("calle con un barrio desconocido: "
                        + (mapa.existeVertice(origen) ? destino : origen));
            }
            mapa.agregarArista(origen, destino, decimal(campos[3], "litros"));
        } else {
            throw new LineaDanadaException("tipo de línea desconocido \"" + campos[0] + "\" (usar V o A)");
        }
    }

    @Override
    protected boolean esValido(Grafo<Barrio> mapa) {
        return mapa.cantidadVertices() >= 4 && mapa.cantidadAristas() >= 4;
    }

    @Override
    protected Grafo<Barrio> datosIniciales() {
        return DatosIniciales.mapa(nivel);
    }

    @Override
    protected ListaEnlazada<String> encabezado() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("Mapa del nivel " + nivel + ": " + DatosIniciales.nombreNivel(nivel)
                + " (grafo dirigido y ponderado). Una línea por lugar o por calle.");
        l.agregar("V;nombre;x;y             -> lugar y su posición en pantalla");
        l.agregar("A;origen;destino;litros  -> calle de mano única y la nafta que consume");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(Grafo<Barrio> mapa) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<Barrio> iv = mapa.vertices().iterador();
        while (iv.hayMas()) {
            Barrio b = iv.siguiente();
            l.agregar("V;" + b.getNombre() + ";" + b.getX() + ";" + b.getY());
        }
        Iterador<Arista<Barrio>> ia = mapa.aristas().iterador();
        while (ia.hayMas()) {
            Arista<Barrio> a = ia.siguiente();
            l.agregar("A;" + a.getOrigen().getNombre() + ";" + a.getDestino().getNombre() + ";" + numero(a.getPeso()));
        }
        return l;
    }
}
