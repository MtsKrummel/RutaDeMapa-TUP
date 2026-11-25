package juego.reglas;

import arboles.ArbolBinario;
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

    public static final int CANTIDAD_NIVELES = 3;

    /** Nombre de cada nivel (ciudad). */
    public static String nombreNivel(int nivel) {
        switch (nivel) {
            case 1: return "Microcentro";
            case 2: return "Resistencia";
            case 3: return "Gran Resistencia";
            default: throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
    }

    public static String descripcionNivel(int nivel) {
        switch (nivel) {
            case 1: return "Alrededor de la Plaza 25 de Mayo";
            case 2: return "El centro y sus alrededores";
            case 3: return "De Puerto Vilelas al Aeropuerto";
            default: throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
    }

    /** Mapa inicial de cada nivel (1 = chica, 2 = mediana, 3 = enorme). */
    public static Grafo<Barrio> mapa(int nivel) {
        switch (nivel) {
            case 1: return mapaChico();
            case 2: return mapaMediano();
            case 3: return mapaEnorme();
            default: throw new IllegalArgumentException("Nivel inexistente: " + nivel);
        }
    }

    /**
     * Nivel 1 — Microcentro de Resistencia (6 lugares).
     * Las posiciones son aproximadas: respetan más o menos dónde queda cada lugar, no la escala real.
     */
    public static Grafo<Barrio> mapaChico() {
        Grafo<Barrio> g = new Grafo<>();
        lugar(g, "Plaza 25 de Mayo", 360, 320);
        lugar(g, "Catedral", 190, 200);
        lugar(g, "UTN", 370, 120);
        lugar(g, "Casa de Gobierno", 560, 200);
        lugar(g, "Fogón de los Arrieros", 560, 460);
        lugar(g, "Hospital Perrando", 170, 460);

        calle(g, "Plaza 25 de Mayo", "Catedral");
        calle(g, "Plaza 25 de Mayo", "UTN");
        calle(g, "Plaza 25 de Mayo", "Casa de Gobierno");
        calle(g, "Plaza 25 de Mayo", "Fogón de los Arrieros");
        calle(g, "Plaza 25 de Mayo", "Hospital Perrando");
        calle(g, "Catedral", "UTN");
        calle(g, "UTN", "Casa de Gobierno");
        calle(g, "Casa de Gobierno", "Fogón de los Arrieros");
        calle(g, "Fogón de los Arrieros", "Hospital Perrando");
        calle(g, "Hospital Perrando", "Catedral");
        atajo(g, "UTN", "Hospital Perrando");
        atajo(g, "Fogón de los Arrieros", "UTN");
        return g;
    }

    /** Nivel 2 — Resistencia (12 lugares). */
    public static Grafo<Barrio> mapaMediano() {
        Grafo<Barrio> g = new Grafo<>();
        lugar(g, "Plaza 25 de Mayo", 335, 350);
        lugar(g, "Villa Río Negro", 100, 150);
        lugar(g, "Laguna Argüello", 300, 110);
        lugar(g, "UTN", 460, 150);
        lugar(g, "Domo del Centenario", 600, 110);
        lugar(g, "Catedral", 210, 260);
        lugar(g, "Casa de Gobierno", 460, 260);
        lugar(g, "Parque 2 de Febrero", 600, 290);
        lugar(g, "Terminal de Ómnibus", 90, 430);
        lugar(g, "Hospital Perrando", 220, 480);
        lugar(g, "Fogón de los Arrieros", 450, 460);
        lugar(g, "UNNE", 610, 490);

        calle(g, "Villa Río Negro", "Laguna Argüello");
        calle(g, "Villa Río Negro", "Catedral");
        calle(g, "Villa Río Negro", "Terminal de Ómnibus");
        calle(g, "Laguna Argüello", "UTN");
        calle(g, "Laguna Argüello", "Catedral");
        calle(g, "UTN", "Domo del Centenario");
        calle(g, "UTN", "Casa de Gobierno");
        calle(g, "Domo del Centenario", "Parque 2 de Febrero");
        calle(g, "Domo del Centenario", "Casa de Gobierno");
        calle(g, "Catedral", "Plaza 25 de Mayo");
        calle(g, "Catedral", "Hospital Perrando");
        calle(g, "Casa de Gobierno", "Plaza 25 de Mayo");
        calle(g, "Casa de Gobierno", "Parque 2 de Febrero");
        calle(g, "Plaza 25 de Mayo", "Fogón de los Arrieros");
        calle(g, "Plaza 25 de Mayo", "Hospital Perrando");
        calle(g, "Parque 2 de Febrero", "UNNE");
        calle(g, "Fogón de los Arrieros", "UNNE");
        calle(g, "Fogón de los Arrieros", "Hospital Perrando");
        calle(g, "Terminal de Ómnibus", "Hospital Perrando");
        atajo(g, "Terminal de Ómnibus", "Plaza 25 de Mayo");
        atajo(g, "Laguna Argüello", "Plaza 25 de Mayo");
        atajo(g, "UNNE", "Casa de Gobierno");
        return g;
    }

    /** Nivel 3 — Gran Resistencia (30 lugares), en una grilla de 6 columnas por 5 filas. */
    public static Grafo<Barrio> mapaEnorme() {
        Grafo<Barrio> g = new Grafo<>();
        // Fila 1 (norte)
        lugar(g, "Golf Club", 62, 95);
        lugar(g, "Barrio Toba", 168, 95);
        lugar(g, "Laguna Argüello", 281, 95);
        lugar(g, "Villa Río Negro", 394, 95);
        lugar(g, "Villa Don Enrique", 507, 95);
        lugar(g, "Domo del Centenario", 620, 95);
        // Fila 2
        lugar(g, "Villa Prosperidad", 62, 205);
        lugar(g, "Villa San Martín", 168, 205);
        lugar(g, "UTN", 281, 205);
        lugar(g, "Catedral", 394, 205);
        lugar(g, "Casa de Gobierno", 507, 205);
        lugar(g, "Parque 2 de Febrero", 620, 205);
        // Fila 3 (centro)
        lugar(g, "Villa Libertad", 62, 315);
        lugar(g, "Barrio Güiraldes", 168, 315);
        lugar(g, "Hospital Perrando", 281, 315);
        lugar(g, "Plaza 25 de Mayo", 394, 315);
        lugar(g, "Fogón de los Arrieros", 507, 315);
        lugar(g, "Club For Ever", 620, 315);
        // Fila 4
        lugar(g, "Terminal de Ómnibus", 62, 425);
        lugar(g, "Villa Alvear", 168, 425);
        lugar(g, "Parque de la Democracia", 281, 425);
        lugar(g, "Estadio Centenario", 394, 425);
        lugar(g, "Museo de las Esculturas", 507, 425);
        lugar(g, "UNNE", 620, 425);
        // Fila 5 (sur)
        lugar(g, "Aeropuerto", 62, 535);
        lugar(g, "Santa Inés", 168, 535);
        lugar(g, "Villa Luzuriaga", 281, 535);
        lugar(g, "Provincias Unidas", 394, 535);
        lugar(g, "Barrio Emerenciano", 507, 535);
        lugar(g, "Puerto Vilelas", 620, 535);

        // Calles este-oeste
        calle(g, "Golf Club", "Barrio Toba");
        calle(g, "Barrio Toba", "Laguna Argüello");
        calle(g, "Laguna Argüello", "Villa Río Negro");
        calle(g, "Villa Río Negro", "Villa Don Enrique");
        calle(g, "Villa Don Enrique", "Domo del Centenario");
        calle(g, "Villa Prosperidad", "Villa San Martín");
        calle(g, "Villa San Martín", "UTN");
        calle(g, "UTN", "Catedral");
        calle(g, "Catedral", "Casa de Gobierno");
        calle(g, "Casa de Gobierno", "Parque 2 de Febrero");
        calle(g, "Villa Libertad", "Barrio Güiraldes");
        calle(g, "Barrio Güiraldes", "Hospital Perrando");
        calle(g, "Hospital Perrando", "Plaza 25 de Mayo");
        calle(g, "Plaza 25 de Mayo", "Fogón de los Arrieros");
        calle(g, "Fogón de los Arrieros", "Club For Ever");
        calle(g, "Terminal de Ómnibus", "Villa Alvear");
        calle(g, "Villa Alvear", "Parque de la Democracia");
        calle(g, "Parque de la Democracia", "Estadio Centenario");
        calle(g, "Estadio Centenario", "Museo de las Esculturas");
        calle(g, "Museo de las Esculturas", "UNNE");
        calle(g, "Aeropuerto", "Santa Inés");
        calle(g, "Santa Inés", "Villa Luzuriaga");
        calle(g, "Villa Luzuriaga", "Provincias Unidas");
        calle(g, "Provincias Unidas", "Barrio Emerenciano");
        calle(g, "Barrio Emerenciano", "Puerto Vilelas");
        // Calles norte-sur
        calle(g, "Golf Club", "Villa Prosperidad");
        calle(g, "Villa Prosperidad", "Villa Libertad");
        calle(g, "Villa Libertad", "Terminal de Ómnibus");
        calle(g, "Terminal de Ómnibus", "Aeropuerto");
        calle(g, "Barrio Toba", "Villa San Martín");
        calle(g, "Villa San Martín", "Barrio Güiraldes");
        calle(g, "Barrio Güiraldes", "Villa Alvear");
        calle(g, "Villa Alvear", "Santa Inés");
        calle(g, "Laguna Argüello", "UTN");
        calle(g, "UTN", "Hospital Perrando");
        calle(g, "Hospital Perrando", "Parque de la Democracia");
        calle(g, "Parque de la Democracia", "Villa Luzuriaga");
        calle(g, "Villa Río Negro", "Catedral");
        calle(g, "Catedral", "Plaza 25 de Mayo");
        calle(g, "Plaza 25 de Mayo", "Estadio Centenario");
        calle(g, "Estadio Centenario", "Provincias Unidas");
        calle(g, "Villa Don Enrique", "Casa de Gobierno");
        calle(g, "Casa de Gobierno", "Plaza 25 de Mayo");
        calle(g, "Fogón de los Arrieros", "Museo de las Esculturas");
        calle(g, "Museo de las Esculturas", "Barrio Emerenciano");
        calle(g, "Domo del Centenario", "Parque 2 de Febrero");
        calle(g, "Parque 2 de Febrero", "Club For Ever");
        calle(g, "Club For Ever", "UNNE");
        calle(g, "UNNE", "Puerto Vilelas");
        // Avenidas rápidas de mano única hacia la plaza: pocas calles pero caras (trampas para la ruta BFS)
        atajo(g, "Aeropuerto", "Plaza 25 de Mayo");
        atajo(g, "Puerto Vilelas", "Plaza 25 de Mayo");
        atajo(g, "Golf Club", "Plaza 25 de Mayo");
        atajo(g, "Domo del Centenario", "Plaza 25 de Mayo");
        return g;
    }

    private static void lugar(Grafo<Barrio> g, String nombre, int x, int y) {
        g.agregarVertice(new Barrio(nombre, x, y));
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
     * Campaña de 15 etapas (4 niveles). Se inserta POR NIVELES en el árbol binario:
     * hijo izquierdo = etapa más fácil (después de fallar), hijo derecho = más difícil (después de acertar).
     */
    public static ArbolBinario<Etapa> campania() {
        ArbolBinario<Etapa> a = new ArbolBinario<>();
        a.insertar(new Etapa("Primer viaje", 60, 1, 0));
        a.insertar(new Etapa("Paseo tranquilo", 75, 1, 0));
        a.insertar(new Etapa("Hora pico", 45, 2, 15));
        a.insertar(new Etapa("Vuelta a casa", 80, 1, 0));
        a.insertar(new Etapa("Segunda chance", 60, 1, 10));
        a.insertar(new Etapa("Niebla ligera", 45, 2, 25));
        a.insertar(new Etapa("Tormenta mágica", 35, 3, 35));
        a.insertar(new Etapa("Domingo", 90, 1, 0));
        a.insertar(new Etapa("Recuperación", 70, 1, 10));
        a.insertar(new Etapa("Repaso", 60, 2, 10));
        a.insertar(new Etapa("Revancha", 50, 2, 20));
        a.insertar(new Etapa("Atajo dudoso", 50, 2, 25));
        a.insertar(new Etapa("Niebla espesa", 40, 3, 40));
        a.insertar(new Etapa("Luna llena", 35, 3, 45));
        a.insertar(new Etapa("Gran final", 30, 4, 50));
        return a;
    }

    /** Etapa estándar que reemplaza una línea dañada del archivo de campaña. */
    public static Etapa etapaDeReemplazo() {
        return new Etapa("Etapa reparada", 60, 1, 0);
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
