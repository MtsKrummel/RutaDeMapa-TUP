package juego.reglas;

import arboles.ArbolBinario;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import grafos.Grafo;

/**
 * Datos con los que arranca el juego cuando falta un archivo (o está tan dañado que no sirve).
 * También los usa persistencia.CrearDatosIniciales para regenerar la carpeta datos/.
 */
public final class DatosIniciales {

    private static final String CORPUS =
            "Valdoria,Mirandela,Arcanova,Lunaria,Brumalia,Castelmar,Solvera,Nimbaluz,Rocaverde,Piedralba,"
            + "Fuentesol,Villaencanto,Torrealta,Aguaclara,Montebruma,Ventisca,Estrellada,Marisol,Cardonia,"
            + "Velmora,Orenda,Galandra,Serafina,Tamarisco,Almenara,Brisalda,Corvina,Doradilla,Esmeralda,"
            + "Granadilla,Hechizada,Isadora,Lirena,Malvarosa,Nebulosa,Olivenza,Palmira,Quimera,Rosaleda,"
            + "Sauceda,Umbría,Valquiria,Yerbabuena,Zafira,Belladona,Candela,Duraznal,Encina,Fresnal,Girasol,"
            + "Hortensia,Lavanda,Magnolia,Naranjal,Orquídea,Peñalba,Romero,Salvia,Verbena,Arrebol,Centella,"
            + "Lucerna,Alborada,Medianoche,Ocaso,Aurora,Celeste,Cristalina,Brumanegra,Solmayor,Lunaclara";

    private DatosIniciales() {
    }

    /** Cantidad de fases del mapa: cada acierto lo agranda hasta la fase 3. */
    public static final int FASES = Barrio.FASE_MAXIMA;

    /** Nombre de la parte de la ciudad que se ve en cada fase. */
    public static String nombreFase(int fase) {
        switch (fase) {
            case 1: return "Microcentro";
            case 2: return "Resistencia";
            case 3: return "Gran Resistencia";
            default: throw new IllegalArgumentException("Fase inexistente: " + fase);
        }
    }

    /** Segundos para elegir la ruta en cada fase: 30, 20 y 10. */
    public static int segundosFase(int fase) {
        switch (fase) {
            case 1: return 30;
            case 2: return 20;
            case 3: return 10;
            default: throw new IllegalArgumentException("Fase inexistente: " + fase);
        }
    }

    /** Niebla (porcentaje de calles con el consumo oculto) en cada fase: 0, 10 y 20. */
    public static int nieblaFase(int fase) {
        return (fase - 1) * 10;
    }

    /**
     * El ÚNICO mapa del juego: 30 lugares de Gran Resistencia en una grilla de 6 columnas por 5 filas.
     * Cada lugar dice en qué fase aparece:
     *  - fase 1 (6 lugares): el Microcentro, el bloque del medio (2 filas x 3 columnas).
     *  - fase 2 (+6 = 12):   una fila arriba y otra abajo del Microcentro.
     *  - fase 3 (+18 = 30):  todo el borde de la ciudad.
     * Las posiciones son aproximadas: respetan más o menos dónde queda cada lugar, no la escala real.
     * El orden importa: los lugares se agregan fase por fase y la Plaza 25 de Mayo va primero (es el inicio).
     */
    public static Grafo<Barrio> mapa() {
        Grafo<Barrio> g = new Grafo<>();
        // Fase 1: Microcentro (filas 2 y 3, columnas 3 a 5)
        lugar(g, "Plaza 25 de Mayo", 394, 315, 1);
        lugar(g, "UTN", 281, 205, 1);
        lugar(g, "Catedral", 394, 205, 1);
        lugar(g, "Casa de Gobierno", 507, 205, 1);
        lugar(g, "Hospital Perrando", 281, 315, 1);
        lugar(g, "Fogón de los Arrieros", 507, 315, 1);
        // Fase 2: Resistencia (fila de arriba y fila de abajo del Microcentro)
        lugar(g, "Laguna Argüello", 281, 95, 2);
        lugar(g, "Villa Río Negro", 394, 95, 2);
        lugar(g, "Domo del Centenario", 507, 95, 2);
        lugar(g, "Terminal de Ómnibus", 281, 425, 2);
        lugar(g, "Parque 2 de Febrero", 394, 425, 2);
        lugar(g, "UNNE", 507, 425, 2);
        // Fase 3: Gran Resistencia (todo el borde)
        lugar(g, "Golf Club", 62, 95, 3);
        lugar(g, "Barrio Toba", 168, 95, 3);
        lugar(g, "Villa Don Enrique", 620, 95, 3);
        lugar(g, "Villa Prosperidad", 62, 205, 3);
        lugar(g, "Villa San Martín", 168, 205, 3);
        lugar(g, "Club For Ever", 620, 205, 3);
        lugar(g, "Villa Libertad", 62, 315, 3);
        lugar(g, "Barrio Güiraldes", 168, 315, 3);
        lugar(g, "Museo de las Esculturas", 620, 315, 3);
        lugar(g, "Villa Alvear", 62, 425, 3);
        lugar(g, "Parque de la Democracia", 168, 425, 3);
        lugar(g, "Estadio Centenario", 620, 425, 3);
        lugar(g, "Aeropuerto", 62, 535, 3);
        lugar(g, "Santa Inés", 168, 535, 3);
        lugar(g, "Villa Luzuriaga", 281, 535, 3);
        lugar(g, "Provincias Unidas", 394, 535, 3);
        lugar(g, "Barrio Emerenciano", 507, 535, 3);
        lugar(g, "Puerto Vilelas", 620, 535, 3);

        // --- Calles de la fase 1 (las dos puntas están en el Microcentro)
        calle(g, "UTN", "Catedral");
        calle(g, "Catedral", "Casa de Gobierno");
        calle(g, "Hospital Perrando", "Plaza 25 de Mayo");
        calle(g, "Plaza 25 de Mayo", "Fogón de los Arrieros");
        calle(g, "UTN", "Hospital Perrando");
        calle(g, "Catedral", "Plaza 25 de Mayo");
        calle(g, "Casa de Gobierno", "Fogón de los Arrieros");
        calle(g, "Catedral", "Hospital Perrando");
        calle(g, "Catedral", "Fogón de los Arrieros");

        // --- Calles que aparecen en la fase 2
        calle(g, "Laguna Argüello", "Villa Río Negro");
        calle(g, "Villa Río Negro", "Domo del Centenario");
        calle(g, "Terminal de Ómnibus", "Parque 2 de Febrero");
        calle(g, "Parque 2 de Febrero", "UNNE");
        calle(g, "Laguna Argüello", "UTN");
        calle(g, "Villa Río Negro", "Catedral");
        calle(g, "Domo del Centenario", "Casa de Gobierno");
        calle(g, "Hospital Perrando", "Terminal de Ómnibus");
        calle(g, "Plaza 25 de Mayo", "Parque 2 de Febrero");
        calle(g, "Fogón de los Arrieros", "UNNE");
        // Avenidas de mano única: una sola calle, pero gastan 1,5 veces más (trampa para la ruta con menos calles)
        atajo(g, "Terminal de Ómnibus", "Plaza 25 de Mayo");
        atajo(g, "Domo del Centenario", "Catedral");

        // --- Calles que aparecen en la fase 3: este-oeste
        calle(g, "Golf Club", "Barrio Toba");
        calle(g, "Barrio Toba", "Laguna Argüello");
        calle(g, "Domo del Centenario", "Villa Don Enrique");
        calle(g, "Villa Prosperidad", "Villa San Martín");
        calle(g, "Villa San Martín", "UTN");
        calle(g, "Casa de Gobierno", "Club For Ever");
        calle(g, "Villa Libertad", "Barrio Güiraldes");
        calle(g, "Barrio Güiraldes", "Hospital Perrando");
        calle(g, "Fogón de los Arrieros", "Museo de las Esculturas");
        calle(g, "Villa Alvear", "Parque de la Democracia");
        calle(g, "Parque de la Democracia", "Terminal de Ómnibus");
        calle(g, "UNNE", "Estadio Centenario");
        calle(g, "Aeropuerto", "Santa Inés");
        calle(g, "Santa Inés", "Villa Luzuriaga");
        calle(g, "Villa Luzuriaga", "Provincias Unidas");
        calle(g, "Provincias Unidas", "Barrio Emerenciano");
        calle(g, "Barrio Emerenciano", "Puerto Vilelas");
        // norte-sur
        calle(g, "Golf Club", "Villa Prosperidad");
        calle(g, "Villa Prosperidad", "Villa Libertad");
        calle(g, "Villa Libertad", "Villa Alvear");
        calle(g, "Villa Alvear", "Aeropuerto");
        calle(g, "Barrio Toba", "Villa San Martín");
        calle(g, "Villa San Martín", "Barrio Güiraldes");
        calle(g, "Barrio Güiraldes", "Parque de la Democracia");
        calle(g, "Parque de la Democracia", "Santa Inés");
        calle(g, "Terminal de Ómnibus", "Villa Luzuriaga");
        calle(g, "Parque 2 de Febrero", "Provincias Unidas");
        calle(g, "UNNE", "Barrio Emerenciano");
        calle(g, "Villa Don Enrique", "Club For Ever");
        calle(g, "Club For Ever", "Museo de las Esculturas");
        calle(g, "Museo de las Esculturas", "Estadio Centenario");
        calle(g, "Estadio Centenario", "Puerto Vilelas");
        // avenidas de mano única en las esquinas de la ciudad
        atajo(g, "Golf Club", "Villa San Martín");
        atajo(g, "Villa Don Enrique", "Casa de Gobierno");
        atajo(g, "Aeropuerto", "Parque de la Democracia");
        atajo(g, "Puerto Vilelas", "UNNE");
        return g;
    }

    /** Los lugares del mapa que se ven en una fase: los de esa fase y los de las anteriores. */
    public static ListaEnlazada<Barrio> lugaresHastaFase(Grafo<Barrio> mapa, int fase) {
        ListaEnlazada<Barrio> res = new ListaEnlazada<>();
        Iterador<Barrio> it = mapa.vertices().iterador();
        while (it.hayMas()) {
            Barrio b = it.siguiente();
            if (b.getFase() <= fase) {
                res.agregar(b);
            }
        }
        return res;
    }

    private static void lugar(Grafo<Barrio> g, String nombre, int x, int y, int fase) {
        g.agregarVertice(new Barrio(nombre, x, y, fase));
    }

    /**
     * Calle doble mano. Los litros salen de la distancia en pantalla más un "tráfico" fijo de 0 a 4
     * (calculado con el hashCode de los nombres, que siempre da lo mismo). Así no todas las calles cuestan igual
     * y la ruta con menos calles no siempre es la más barata.
     */
    private static void calle(Grafo<Barrio> g, String a, String b) {
        double litros = litrosBase(g, a, b);
        manoUnica(g, a, b, litros);
        manoUnica(g, b, a, litros);
    }

    /** Avenida de mano única: un solo tramo, pero gasta 1,5 veces lo que una calle normal de ese largo. */
    private static void atajo(Grafo<Barrio> g, String a, String b) {
        manoUnica(g, a, b, Math.round(litrosBase(g, a, b) * 1.5));
    }

    private static double litrosBase(Grafo<Barrio> g, String a, String b) {
        Barrio ba = g.obtenerVertice(new Barrio(a));
        Barrio bb = g.obtenerVertice(new Barrio(b));
        if (ba == null || bb == null) {
            throw new IllegalArgumentException("Lugar desconocido en el mapa inicial: " + (ba == null ? a : b));
        }
        double distancia = Math.hypot(ba.getX() - bb.getX(), ba.getY() - bb.getY());
        String clave = a.compareTo(b) < 0 ? a + b : b + a;
        int trafico = Math.abs(clave.hashCode() % 5);
        return Math.max(2, Math.round(distancia / 45.0) + trafico - 1);
    }

    private static void manoUnica(Grafo<Barrio> g, String a, String b, double litros) {
        g.agregarArista(new Barrio(a), new Barrio(b), litros);
    }

    /**
     * Campaña: un ÁRBOL BINARIO de decisiones. Cada nodo es una ronda; hijo derecho = lo que viene si acertás
     * (el mapa crece a la fase siguiente), hijo izquierdo = lo que viene si fallás (ronda de rescate en la misma
     * fase, con una vida menos). Cada partida es un camino desde la raíz hasta una hoja.
     *
     * Se arma con una RECURSIÓN que va anotando el pre-orden (null = hijo vacío) y después
     * ArbolBinario.desdePreOrden reconstruye el árbol. Casos base: ganaste las 3 fases o perdiste las 3 vidas.
     * Resultado: 19 rondas posibles (todas las combinaciones de hasta 2 aciertos y hasta 2 errores).
     */
    public static ArbolBinario<Etapa> campania() {
        ListaEnlazada<Etapa> preOrden = new ListaEnlazada<>();
        agregarCampania(preOrden, 0, 0);
        return ArbolBinario.desdePreOrden(preOrden);
    }

    private static void agregarCampania(ListaEnlazada<Etapa> preOrden, int aciertos, int errores) {
        if (aciertos == FASES || errores == Partida.VIDAS_INICIALES) {
            preOrden.agregar(null); // caso base: la partida terminó (ganó o perdió), no hay más rondas
            return;
        }
        preOrden.agregar(etapa(aciertos + 1, errores));
        agregarCampania(preOrden, aciertos, errores + 1); // izquierdo: falló
        agregarCampania(preOrden, aciertos + 1, errores); // derecho: acertó
    }

    /** La ronda de una fase después de 'errores' fallos. */
    private static Etapa etapa(int fase, int errores) {
        String nombre = nombreFase(fase);
        if (errores == 1) {
            nombre += ": revancha";
        } else if (errores >= 2) {
            nombre += ": última vida";
        }
        return new Etapa(nombre, fase, segundosFase(fase), fase, nieblaFase(fase));
    }

    /** Etapa estándar que reemplaza una línea dañada del archivo de campaña. */
    public static Etapa etapaDeReemplazo() {
        return new Etapa("Etapa reparada", 1, segundosFase(1), 1, 0);
    }

    /** Corpus de nombres de ciudades para entrenar el modelo de Markov. */
    public static ListaEnlazada<String> corpus() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        int desde = 0;
        for (int i = 0; i <= CORPUS.length(); i++) {
            if (i == CORPUS.length() || CORPUS.charAt(i) == ',') {
                String nombre = CORPUS.substring(desde, i).trim();
                if (!nombre.isEmpty()) {
                    lista.agregar(nombre);
                }
                desde = i + 1;
            }
        }
        return lista;
    }
}
