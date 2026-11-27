package persistencia;

import arboles.ArbolBinario;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import juego.reglas.DatosIniciales;
import juego.reglas.Etapa;

/**
 * Archivo del ÁRBOL de campaña (datos/campania.txt), guardado en PRE-ORDEN con marcas de hijo vacío.
 *
 * Formato: una línea por posición del pre-orden (raíz, subárbol izquierdo, subárbol derecho):
 *   nombre;fase;segundos;multiplicador;niebla   un nodo (una Etapa = una ronda)
 *   #                                      hijo vacío (null)
 *
 * Ejemplo (raíz con dos hojas):
 *   Microcentro;1;30;1;0
 *   Microcentro: revancha;1;30;1;0
 *   #
 *   #
 *   Resistencia;2;20;2;10
 *   #
 *   #
 *
 * Reconstrucción: ArbolBinario.desdePreOrden lee la secuencia recursivamente (cada nodo consume
 * su línea y luego la de sus dos subárboles). Las marcas '#' permiten recuperar la FORMA exacta.
 *
 * Línea dañada: como sacarla rompería la forma del árbol, se REEMPLAZA por una "Etapa reparada"
 * estándar y se avisa. Si la cantidad de líneas no cierra (faltan o sobran '#'), se usa la campaña inicial.
 */
public class ArchivoCampania extends ArchivoTexto<ArbolBinario<Etapa>> {

    public static final String VACIO = "#";

    /** Secuencia en pre-orden que se va leyendo (null = hijo vacío). Se reinicia en cada carga. */
    private ListaEnlazada<Etapa> preOrden = new ListaEnlazada<>();

    public ArchivoCampania(String ruta) {
        super(ruta);
    }

    @Override
    protected ArbolBinario<Etapa> crearVacio() {
        preOrden = new ListaEnlazada<>();
        return new ArbolBinario<>();
    }

    @Override
    protected void procesarLinea(String linea, ArbolBinario<Etapa> arbol) throws LineaDanadaException {
        if (linea.equals(VACIO)) {
            preOrden.agregar(null);
            return;
        }
        String[] campos = linea.split(";");
        if (campos.length != 5) {
            throw new LineaDanadaException("se esperaban 5 campos y hay " + campos.length);
        }
        preOrden.agregar(new Etapa(campos[0], entero(campos[1], "fase"), entero(campos[2], "segundos"),
                entero(campos[3], "multiplicador"), entero(campos[4], "niebla")));
    }

    @Override
    protected void lineaDanada(int numero, String linea, ArbolBinario<Etapa> arbol, String motivo) {
        avisar("línea " + numero + " dañada (" + motivo + "), se reemplaza por una etapa estándar");
        preOrden.agregar(DatosIniciales.etapaDeReemplazo());
    }

    @Override
    protected ArbolBinario<Etapa> finalizarCarga(ArbolBinario<Etapa> arbol) throws LineaDanadaException {
        try {
            return ArbolBinario.desdePreOrden(preOrden);
        } catch (IllegalArgumentException e) {
            throw new LineaDanadaException(e.getMessage());
        }
    }

    @Override
    protected boolean esValido(ArbolBinario<Etapa> arbol) {
        return !arbol.estaVacio();
    }

    @Override
    protected ArbolBinario<Etapa> datosIniciales() {
        return DatosIniciales.campania();
    }

    @Override
    protected ListaEnlazada<String> encabezado() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("Árbol de campaña en PRE-ORDEN. Acertar -> hijo derecho (el mapa crece), fallar -> hijo izquierdo.");
        l.agregar("nombre;fase;segundos;multiplicador;niebla  -> una ronda (fase 1: 3 rutas, 2: 6 rutas, 3: 12 rutas)");
        l.agregar("#                                          -> hijo vacío");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(ArbolBinario<Etapa> arbol) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<Etapa> it = arbol.preOrdenConNulos().iterador();
        while (it.hayMas()) {
            Etapa e = it.siguiente();
            l.agregar(e == null ? VACIO
                    : e.getNombre() + ";" + e.getFase() + ";" + e.getSegundos() + ";" + e.getMultiplicador() + ";" + e.getNiebla());
        }
        return l;
    }
}
