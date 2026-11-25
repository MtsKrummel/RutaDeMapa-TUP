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
 *   nombre;segundos;multiplicador;niebla   un nodo (una Etapa)
 *   #                                      hijo vacío (null)
 *
 * Ejemplo (raíz con dos hojas):
 *   Primer viaje;60;1;0
 *   Paseo tranquilo;75;1;0
 *   #
 *   #
 *   Hora pico;45;2;15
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
        if (campos.length != 4) {
            throw new LineaDanadaException("se esperaban 4 campos y hay " + campos.length);
        }
        preOrden.agregar(new Etapa(campos[0], entero(campos[1], "segundos"),
                entero(campos[2], "multiplicador"), entero(campos[3], "niebla")));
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
        l.agregar("Árbol de campaña en PRE-ORDEN. Acertar -> hijo derecho, fallar -> hijo izquierdo.");
        l.agregar("nombre;segundos;multiplicador;niebla  -> una etapa");
        l.agregar("#                                     -> hijo vacío");
        return l;
    }

    @Override
    protected ListaEnlazada<String> aLineas(ArbolBinario<Etapa> arbol) {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        Iterador<Etapa> it = arbol.preOrdenConNulos().iterador();
        while (it.hayMas()) {
            Etapa e = it.siguiente();
            l.agregar(e == null ? VACIO
                    : e.getNombre() + ";" + e.getSegundos() + ";" + e.getMultiplicador() + ";" + e.getNiebla());
        }
        return l;
    }
}
