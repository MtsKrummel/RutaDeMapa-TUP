package persistencia;

import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;

/**
 * Archivo del GRAFO de la ciudad (datos/mapa.txt). Es un solo mapa: cada lugar dice en qué fase aparece.
 * Formato, una cosa por línea, separada por ';':
 *
 *   V;nombre;x;y;fase         un lugar (vértice), su posición en pantalla y la fase en que aparece (1, 2 o 3)
 *   A;origen;destino;litros   una calle de mano única (arista dirigida) y su consumo
 *
 * Ejemplo:  V;Plaza 25 de Mayo;394;315;1
 *           A;Plaza 25 de Mayo;Catedral;3
 *
 * Los lugares deben aparecer antes que las calles que los usan. Una calle doble mano son dos líneas A.
 * Una línea V vieja sin fase (4 campos) se toma como fase 1.
 * Línea dañada: lugar desconocido, número inválido, campos de más o de menos → se avisa y se ignora.
 */
public class ArchivoMapa extends ArchivoTexto<Grafo<Barrio>> {

    /** Lugares de la fase 1 que hacen falta como mínimo para poder jugar. */
    public static final int MINIMO_LUGARES_FASE_1 = 4;

    public ArchivoMapa(String ruta) {
        super(ruta);
    }

    @Override
    protected Grafo<Barrio> crearVacio() {
        return new Grafo<>();
    }

    @Override
    protected void procesarLinea(String linea, Grafo<Barrio> mapa) throws LineaDanadaException {
        String[] campos = linea.split(";");
        String tipo = campos[0].trim().toUpperCase();
        if (tipo.equals("V")) {
            if (campos.length != 4 && campos.length != 5) {
                throw new LineaDanadaException("un lugar lleva 5 campos y hay " + campos.length);
            }
            int fase = campos.length == 5 ? entero(campos[4], "fase") : 1;
            Barrio b = new Barrio(campos[1].trim(), entero(campos[2], "x"), entero(campos[3], "y"), fase);
            if (!mapa.agregarVertice(b)) {
                throw new LineaDanadaException("lugar repetido: " + b.getNombre());
            }
        } else if (tipo.equals("A")) {
            if (campos.length != 4) {
                throw new LineaDanadaException("una calle lleva 4 campos y hay " + campos.length);
            }
            Barrio origen = new Barrio(campos[1].trim());
            Barrio destino = new Barrio(campos[2].trim());
            if (!mapa.existeVertice(origen) || !mapa.existeVertice(destino)) {
                throw new LineaDanadaException("calle con un lugar desconocido: "
                        + (mapa.existeVertice(origen) ? destino : origen));
            }
            mapa.agregarArista(origen, destino, decimal(campos[3], "litros"));
        } else {
            throw new LineaDanadaException("tipo de línea desconocido \"" + campos[0] + "\" (usar V o A)");
        }
    }

    /** Sirve si el Microcentro (fase 1) tiene al menos 4 lugares y el mapa al menos 4 calles. */
    @Override
    protected boolean esValido(Grafo<Barrio> mapa) {
        return DatosIniciales.lugaresHastaFase(mapa, 1).tamanio() >= MINIMO_LUGARES_FASE_1
                && mapa.cantidadAristas() >= 4;
    }

    @Override
    protected Grafo<Barrio> datosIniciales() {
        return DatosIniciales.mapa();
    }

    @Override
    protected ListaEnlazada<String> encabezado() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("Mapa de Gran Resistencia (grafo dirigido y ponderado). Una línea por lugar o por calle.");
        l.agregar("V;nombre;x;y;fase        -> lugar, posición y fase en que aparece (1 Microcentro, 2 Resistencia, 3 Gran Resistencia)");
        l.agregar("A;origen;destino;litros  -> calle de mano única y la nafta que consume");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(Grafo<Barrio> mapa) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<Barrio> iv = mapa.vertices().iterador();
        while (iv.hayMas()) {
            Barrio b = iv.siguiente();
            l.agregar("V;" + b.getNombre() + ";" + b.getX() + ";" + b.getY() + ";" + b.getFase());
        }
        Iterador<Arista<Barrio>> ia = mapa.aristas().iterador();
        while (ia.hayMas()) {
            Arista<Barrio> a = ia.siguiente();
            l.agregar("A;" + a.getOrigen().getNombre() + ";" + a.getDestino().getNombre() + ";" + numero(a.getPeso()));
        }
        return l;
    }
}
