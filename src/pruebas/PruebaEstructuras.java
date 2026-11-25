package pruebas;

import arboles.ArbolBinario;
import arboles.ArbolBinarioBusqueda;
import estructuras.ColaEnlazada;
import estructuras.ColaPrioridad;
import estructuras.EstructuraVaciaException;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;
import juego.reglas.DestinoInvalidoException;
import juego.reglas.Etapa;
import juego.reglas.InterpreteDestino;
import juego.reglas.JuegoException;
import juego.reglas.Nivel;
import juego.reglas.Partida;
import juego.reglas.Puntaje;
import juego.reglas.Ranking;
import juego.reglas.ResultadoRonda;
import juego.reglas.Ruta;
import markov.ModeloMarkov;
import markov.ResultadoGeneracion;
import persistencia.Repositorio;
import tokens.Token;
import tokens.Trie;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Batería de pruebas de las estructuras y reglas (sin JUnit, solo la librería estándar).
 * Ejecutar: java -cp bin pruebas.PruebaEstructuras   (termina con código 1 si alguna falla)
 *
 * Cubre los casos pedidos: árbol vacío, árbol de un nodo, grafo sin aristas, camino inexistente,
 * Markov sin sucesores y trie sin coincidencias; más ABB con eliminación, recorridos, Pila, Cola,
 * Dijkstra, persistencia con archivos ausentes y dañados, y una ronda completa del juego.
 */
public class PruebaEstructuras {

    private static int pasadas;
    private static int fallidas;

    public static void main(String[] args) {
        System.out.println("=== Prueba de estructuras: Ruta en Mapa Mágico ===");
        probarLista();
        probarPilaYCola();
        probarArbolBinario();
        probarABB();
        probarTrie();
        probarGrafo();
        probarMarkov();
        probarReglas();
        probarNiveles();
        probarPersistencia();
        System.out.println();
        System.out.println("Resultado: " + pasadas + " pasaron, " + fallidas + " fallaron ("
                + (pasadas + fallidas) + " comprobaciones).");
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static void comprobar(String descripcion, boolean condicion) {
        if (condicion) {
            pasadas++;
            System.out.println("  OK    " + descripcion);
        } else {
            fallidas++;
            System.out.println("  FALLA " + descripcion);
        }
    }

    private static void seccion(String nombre) {
        System.out.println();
        System.out.println("[" + nombre + "]");
    }

    // ------------------------------------------------------------------ TADs lineales

    private static void probarLista() {
        seccion("Lista");
        ListaEnlazada<Integer> l = new ListaEnlazada<>();
        comprobar("lista nueva está vacía", l.estaVacia() && l.tamanio() == 0);
        l.agregar(2);
        l.agregar(3);
        l.agregarAlInicio(1);
        l.insertar(3, 4);
        comprobar("agregar/insertar mantiene el orden [1, 2, 3, 4]", l.toString().equals("[1, 2, 3, 4]"));
        comprobar("eliminar(1) devuelve 2 y deja [1, 3, 4]", l.eliminar(1) == 2 && l.toString().equals("[1, 3, 4]"));
        comprobar("indiceDe de un elemento ausente es -1", l.indiceDe(99) == -1);
        boolean lanzo = false;
        try {
            new ListaEnlazada<String>().primero();
        } catch (EstructuraVaciaException e) {
            lanzo = true;
        }
        comprobar("primero() de una lista vacía lanza EstructuraVaciaException", lanzo);
    }

    private static void probarPilaYCola() {
        seccion("Pila y Cola");
        PilaEnlazada<String> p = new PilaEnlazada<>();
        p.apilar("a");
        p.apilar("b");
        p.apilar("c");
        comprobar("la pila es LIFO (c, b, a)", p.desapilar().equals("c") && p.desapilar().equals("b") && p.tope().equals("a"));
        ColaEnlazada<String> c = new ColaEnlazada<>();
        c.encolar("a");
        c.encolar("b");
        c.encolar("c");
        comprobar("la cola es FIFO (a, b, c)", c.desencolar().equals("a") && c.desencolar().equals("b") && c.tamanio() == 1);
        boolean lanzo = false;
        try {
            new ColaEnlazada<Integer>().desencolar();
        } catch (EstructuraVaciaException e) {
            lanzo = true;
        }
        comprobar("desencolar una cola vacía lanza excepción", lanzo);
        ColaPrioridad<String> cp = new ColaPrioridad<>();
        cp.insertar("lejos", 9);
        cp.insertar("cerca", 1);
        cp.insertar("medio", 5);
        comprobar("la cola de prioridad saca primero el mínimo", cp.extraerMinimo().equals("cerca") && cp.extraerMinimo().equals("medio"));
    }

    // ------------------------------------------------------------------ árboles

    private static void probarArbolBinario() {
        seccion("Árbol binario genérico");
        ArbolBinario<Integer> vacio = new ArbolBinario<>();
        comprobar("árbol vacío: altura 0, 0 nodos, 0 hojas",
                vacio.altura() == 0 && vacio.cantidadNodos() == 0 && vacio.cantidadHojas() == 0);
        comprobar("árbol vacío: los cuatro recorridos devuelven listas vacías",
                vacio.preOrden().estaVacia() && vacio.inOrden().estaVacia()
                        && vacio.postOrden().estaVacia() && vacio.porNiveles().estaVacia());

        ArbolBinario<Integer> uno = new ArbolBinario<>();
        uno.insertar(7);
        comprobar("árbol de un nodo: altura 1, 1 nodo, 1 hoja",
                uno.altura() == 1 && uno.cantidadNodos() == 1 && uno.cantidadHojas() == 1);

        ArbolBinario<Integer> a = new ArbolBinario<>();
        for (int i = 1; i <= 7; i++) {
            a.insertar(i);
        }
        comprobar("pre-orden de 1..7 por niveles = [1, 2, 4, 5, 3, 6, 7]", a.preOrden().toString().equals("[1, 2, 4, 5, 3, 6, 7]"));
        comprobar("in-orden = [4, 2, 5, 1, 6, 3, 7]", a.inOrden().toString().equals("[4, 2, 5, 1, 6, 3, 7]"));
        comprobar("post-orden = [4, 5, 2, 6, 7, 3, 1]", a.postOrden().toString().equals("[4, 5, 2, 6, 7, 3, 1]"));
        comprobar("por niveles = [1, 2, 3, 4, 5, 6, 7]", a.porNiveles().toString().equals("[1, 2, 3, 4, 5, 6, 7]"));
        comprobar("altura 3, 4 hojas, buscar(6) y no buscar(9)",
                a.altura() == 3 && a.cantidadHojas() == 4 && a.buscar(6) && !a.buscar(9));
        ArbolBinario<Integer> copia = ArbolBinario.desdePreOrden(a.preOrdenConNulos());
        comprobar("reconstruir desde pre-orden con nulos da el mismo árbol",
                copia.preOrden().equals(a.preOrden()) && copia.inOrden().equals(a.inOrden()));
        boolean lanzo = false;
        ListaEnlazada<Integer> roto = a.preOrdenConNulos();
        roto.eliminar(roto.tamanio() - 1);
        try {
            ArbolBinario.desdePreOrden(roto);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("un pre-orden incompleto se rechaza", lanzo);
    }

    private static void probarABB() {
        seccion("Árbol binario de búsqueda");
        ArbolBinarioBusqueda<Integer> abb = new ArbolBinarioBusqueda<>();
        comprobar("ABB vacío: in-orden iterativo vacío", abb.inOrdenIterativo().estaVacia());
        abb.insertar(50);
        abb.insertar(30);
        abb.insertar(70);
        abb.insertar(20);
        abb.insertar(40);
        abb.insertar(60);
        abb.insertar(80);
        abb.insertar(35);
        comprobar("in-orden recursivo ordena", abb.inOrden().toString().equals("[20, 30, 35, 40, 50, 60, 70, 80]"));
        comprobar("in-orden iterativo (Pila) = in-orden recursivo", abb.inOrdenIterativo().equals(abb.inOrden()));
        comprobar("un repetido no se inserta", !abb.insertar(40) && abb.tamanio() == 8);
        abb.eliminar(20);
        comprobar("eliminar una hoja (20)", !abb.contiene(20) && abb.inOrden().toString().equals("[30, 35, 40, 50, 60, 70, 80]"));
        abb.eliminar(40);
        comprobar("eliminar un nodo con un hijo (40)", !abb.contiene(40) && abb.contiene(35));
        abb.eliminar(50);
        comprobar("eliminar la raíz con dos hijos (50)",
                !abb.contiene(50) && abb.inOrden().toString().equals("[30, 35, 60, 70, 80]") && abb.tamanio() == 5);
        comprobar("eliminar algo que no está devuelve false", !abb.eliminar(999));
        comprobar("mínimo 30 y máximo 80", abb.minimo() == 30 && abb.maximo() == 80);
    }

    // ------------------------------------------------------------------ trie

    private static void probarTrie() {
        seccion("Trie y tokenización");
        Trie t = new Trie();
        t.insertar("puerto");
        t.insertar("Puerto Viejo");
        t.insertar("al");
        t.insertar("ir");
        comprobar("búsqueda exacta con y sin tildes/mayúsculas", t.contiene("PUERTO viejo") && t.contiene("puerto") && !t.contiene("puer"));
        comprobar("búsqueda por prefijo 'pue' da 2 palabras", t.conPrefijo("pue").tamanio() == 2);
        ListaEnlazada<Token> tk = t.tokenizar("ir al puerto viejo");
        comprobar("coincidencia más larga: 'puerto viejo' gana sobre 'puerto'",
                tk.tamanio() == 3 && tk.ultimo().getTexto().equals("puerto viejo") && tk.ultimo().isReconocido());
        ListaEnlazada<Token> nada = t.tokenizar("zzz qqq");
        comprobar("trie sin coincidencias: todos los tokens quedan no reconocidos",
                nada.tamanio() == 2 && !nada.primero().isReconocido() && !nada.ultimo().isReconocido());
        comprobar("texto vacío no produce tokens", t.tokenizar("   ").estaVacia());
        comprobar("prefijo inexistente devuelve lista vacía", t.conPrefijo("xyz").estaVacia());
    }

    // ------------------------------------------------------------------ grafo

    private static void probarGrafo() {
        seccion("Grafo dirigido y ponderado");
        Grafo<String> sin = new Grafo<>();
        sin.agregarVertice("A");
        sin.agregarVertice("B");
        comprobar("grafo sin aristas: BFS desde A solo visita A", sin.bfs("A").toString().equals("[A]"));
        comprobar("grafo sin aristas: camino inexistente da lista vacía",
                sin.caminoMinimo("A", "B").estaVacia() && sin.caminoMenosAristas("A", "B").estaVacia());
        comprobar("grafo sin aristas no tiene ciclos", !sin.tieneCiclo());

        Grafo<Integer> g = new Grafo<>();
        for (int i = 0; i < 5; i++) {
            g.agregarVertice(i);
        }
        // Ejemplo de la guía: la directa 0->1 (4) es peor que 0->2->1 (1+2)
        g.agregarArista(0, 1, 4);
        g.agregarArista(0, 2, 1);
        g.agregarArista(2, 1, 2);
        g.agregarArista(1, 3, 1);
        g.agregarArista(2, 3, 5);
        g.agregarArista(3, 4, 3);
        comprobar("Dijkstra 0->4 = [0, 2, 1, 3, 4] con costo 7",
                g.caminoMinimo(0, 4).toString().equals("[0, 2, 1, 3, 4]") && g.costo(g.caminoMinimo(0, 4)) == 7);
        comprobar("BFS: camino con menos aristas 0->3 tiene 2 aristas", g.caminoMenosAristas(0, 3).tamanio() == 3);
        comprobar("DFS alcanza todo desde 0 y nada vuelve a 0 (grafo dirigido)",
                g.dfs(0).tamanio() == 5 && !g.esAlcanzable(4, 0));
        comprobar("sin ciclos hasta agregar 4->0", !g.tieneCiclo());
        g.agregarArista(4, 0, 1);
        comprobar("con 4->0 se detecta el ciclo", g.tieneCiclo());
        ListaEnlazada<Integer> azar = g.caminoAleatorio(0, 4, 10, new Random(1));
        comprobar("camino aleatorio válido de 0 a 4", azar.primero() == 0 && azar.ultimo() == 4 && g.costo(azar) > 0);
        boolean lanzo = false;
        try {
            g.agregarArista(0, 1, -3);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("peso negativo rechazado", lanzo);
    }

    // ------------------------------------------------------------------ Markov

    private static void probarMarkov() {
        seccion("Modelo de Markov");
        Random azar = new Random(42);
        ModeloMarkov vacio = new ModeloMarkov(2);
        ResultadoGeneracion r = vacio.generar(azar);
        comprobar("Markov sin sucesores (sin entrenar): no devuelve vacío y lo avisa",
                !r.getTexto().isEmpty() && r.isRespaldo() && r.tieneAvisos());

        ModeloMarkov chico = new ModeloMarkov(3);
        chico.entrenarNombre("ab");
        ResultadoGeneracion corto = chico.generar(azar);
        comprobar("Markov con un corpus que solo genera nombres cortos: reinicia y avisa",
                !corpusVacio(corto) && corto.getReinicios() > 0 && corto.tieneAvisos());

        for (int k = 1; k <= 4; k++) {
            ModeloMarkov m = new ModeloMarkov(k);
            m.entrenar(DatosIniciales.corpus());
            boolean ok = true;
            for (int i = 0; i < 30; i++) {
                String t = m.generar(azar).getTexto();
                ok = ok && t.length() >= ModeloMarkov.LARGO_MINIMO && t.length() <= ModeloMarkov.LARGO_MAXIMO;
            }
            comprobar("k=" + k + ": 30 nombres con largo entre " + ModeloMarkov.LARGO_MINIMO + " y "
                    + ModeloMarkov.LARGO_MAXIMO + " (" + m.cantidadContextos() + " contextos)", ok);
        }
        boolean lanzo = false;
        try {
            new ModeloMarkov(0);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("orden k fuera de rango rechazado", lanzo);
    }

    private static boolean corpusVacio(ResultadoGeneracion r) {
        return r.getTexto() == null || r.getTexto().isEmpty();
    }

    // ------------------------------------------------------------------ reglas

    private static void probarReglas() {
        seccion("Reglas del juego");
        Ranking ranking = new Ranking(3);
        ranking.agregar(new Puntaje("Ana", 300, 3));
        ranking.agregar(new Puntaje("Beto", 500, 4));
        ranking.agregar(new Puntaje("Caro", 100, 1));
        ranking.agregar(new Puntaje("Dani", 400, 2));
        comprobar("el ranking queda ordenado y elimina al peor al pasarse de capacidad",
                ranking.tamanio() == 3 && ranking.mejores().primero().getNombre().equals("Beto")
                        && ranking.posicionDe(new Puntaje("Caro", 100, 1)) == -1);

        Grafo<Barrio> mapa = DatosIniciales.mapa(2);
        InterpreteDestino interprete = new InterpreteDestino(mapa);
        try {
            comprobar("el intérprete entiende 'llevame a la plaza 25 de mayo'",
                    interprete.interpretar("llevame a la plaza 25 de mayo").getNombre().equals("Plaza 25 de Mayo"));
            comprobar("y entiende 'quiero ir a la laguna arguello' (sin diéresis)",
                    interprete.interpretar("quiero ir a la laguna arguello").getNombre().equals("Laguna Argüello"));
        } catch (DestinoInvalidoException e) {
            comprobar("el intérprete entiende destinos válidos (" + e.getMessage() + ")", false);
        }
        boolean lanzo = false;
        try {
            interprete.interpretar("quiero ir a la luna");
        } catch (DestinoInvalidoException e) {
            lanzo = true;
        }
        comprobar("un destino que no existe lanza DestinoInvalidoException", lanzo);
        comprobar("autocompletar 'llevame al domo d' -> 'llevame al Domo del Centenario'",
                interprete.autocompletar("llevame al domo d").equals("llevame al Domo del Centenario"));

        try {
            ModeloMarkov modelo = new ModeloMarkov(3);
            modelo.entrenar(DatosIniciales.corpus());
            Partida p = new Partida(mapa, DatosIniciales.campania(), modelo, new Random(7));
            Barrio destino = p.interpretarDestino("llevame a la unne");
            p.prepararRonda(destino);
            ListaEnlazada<Ruta> opciones = p.getOpciones();
            boolean distintas = !opciones.obtener(0).equals(opciones.obtener(1))
                    && !opciones.obtener(1).equals(opciones.obtener(2))
                    && !opciones.obtener(0).equals(opciones.obtener(2));
            comprobar("una ronda ofrece 3 rutas distintas y la nafta es la de Dijkstra",
                    opciones.tamanio() == 3 && distintas && p.getNafta() == p.getRutaOptima().getLitros());
            int correcta = opciones.indiceDe(p.getRutaOptima());
            ResultadoRonda res = p.elegirRuta(correcta, 10);
            comprobar("elegir la más corta es acierto y suma puntos", res.isAcierto() && p.getPuntos() > 0);
            p.avanzarEtapa();
            comprobar("acertar mueve el auto al destino y avanza al hijo derecho del árbol",
                    p.getPosicion().equals(destino) && p.getEtapa().getNombre().equals("Hora pico"));
            p.prepararRonda(p.interpretarDestino("a la catedral"));
            int incorrecta = correcta == 0 ? 1 : 0;
            if (p.getOpciones().obtener(incorrecta).equals(p.getRutaOptima())) {
                incorrecta = 2;
            }
            ResultadoRonda mal = p.elegirRuta(incorrecta, 10);
            comprobar("elegir una ruta más larga deja sin nafta y quita una vida",
                    !mal.isAcierto() && p.getVidas() == Partida.VIDAS_INICIALES - 1);
            boolean yaEsta = false;
            try {
                p.avanzarEtapa();
                p.prepararRonda(p.getPosicion());
            } catch (DestinoInvalidoException e) {
                yaEsta = true;
            }
            comprobar("no se puede elegir como destino el barrio donde ya estás", yaEsta);
        } catch (JuegoException e) {
            comprobar("ronda completa del juego (" + e.getMessage() + ")", false);
        }

        Grafo<Barrio> manoUnica = new Grafo<>();
        Barrio a = new Barrio("Alfa", 10, 10);
        Barrio b = new Barrio("Beta", 50, 50);
        manoUnica.agregarVertice(a);
        manoUnica.agregarVertice(b);
        manoUnica.agregarArista(a, b, 3);
        try {
            ModeloMarkov m = new ModeloMarkov(2);
            Partida p = new Partida(manoUnica, DatosIniciales.campania(), m, new Random(1));
            comprobar("inicio = barrio desde el que se alcanza más (DFS)", p.getPosicion().equals(a));
            boolean sinCaminos = false;
            try {
                p.prepararRonda(b);
            } catch (JuegoException e) {
                sinCaminos = true;
            }
            comprobar("si no hay 3 caminos distintos, la ronda se rechaza con un aviso", sinCaminos);
        } catch (JuegoException e) {
            comprobar("partida con mapa mínimo (" + e.getMessage() + ")", false);
        }
    }

    // ------------------------------------------------------------------ niveles

    private static void probarNiveles() {
        seccion("Niveles (ciudades de Resistencia)");
        comprobar("hay 3 niveles con 6, 12 y 30 lugares",
                DatosIniciales.mapa(1).cantidadVertices() == 6 && DatosIniciales.mapa(2).cantidadVertices() == 12
                        && DatosIniciales.mapa(3).cantidadVertices() == 30);
        boolean conexos = true;
        boolean conCiclos = true;
        for (int n = 1; n <= DatosIniciales.CANTIDAD_NIVELES; n++) {
            Grafo<Barrio> g = DatosIniciales.mapa(n);
            ListaEnlazada<Barrio> lugares = g.vertices();
            for (int i = 0; i < lugares.tamanio(); i++) {
                conexos = conexos && g.dfs(lugares.obtener(i)).tamanio() == lugares.tamanio();
            }
            conCiclos = conCiclos && g.tieneCiclo();
        }
        comprobar("en los 3 mapas, desde cualquier lugar se llega a todos los demás (DFS)", conexos);
        comprobar("los 3 mapas tienen circuitos (detección de ciclos)", conCiclos);
        boolean lanzo = false;
        try {
            DatosIniciales.mapa(4);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("pedir un nivel que no existe lanza excepción", lanzo);
        try {
            ModeloMarkov modelo = new ModeloMarkov(3);
            modelo.entrenar(DatosIniciales.corpus());
            Partida p1 = new Partida(new Nivel(1, "Chica", "", DatosIniciales.mapa(1)), DatosIniciales.campania(), modelo, new Random(3));
            Partida p3 = new Partida(new Nivel(3, "Chica x3", "", DatosIniciales.mapa(1)), DatosIniciales.campania(), modelo, new Random(3));
            p1.prepararRonda(p1.interpretarDestino("a la catedral"));
            p3.prepararRonda(p3.interpretarDestino("a la catedral"));
            p1.elegirRuta(p1.getOpciones().indiceDe(p1.getRutaOptima()), 10);
            p3.elegirRuta(p3.getOpciones().indiceDe(p3.getRutaOptima()), 10);
            comprobar("en el nivel 3 los puntos se multiplican por 3", p3.getPuntos() == 3 * p1.getPuntos() && p1.getPuntos() > 0);
        } catch (JuegoException e) {
            comprobar("ronda en distintos niveles (" + e.getMessage() + ")", false);
        }
    }

    // ------------------------------------------------------------------ persistencia

    private static void probarPersistencia() {
        seccion("Persistencia");
        File carpeta = new File("datos_prueba");
        borrarCarpeta(carpeta);
        Repositorio repo = new Repositorio(carpeta.getPath());
        Grafo<Barrio> mapa = repo.cargarMapa(2);
        comprobar("archivo de mapa ausente: arranca con datos iniciales y lo crea",
                mapa.cantidadVertices() == 12 && new File(carpeta, "mapa_mediana.txt").exists());
        repo.cargarMapa(1);
        repo.cargarMapa(3);
        comprobar("hay un archivo de mapa por nivel (chica, mediana, enorme)",
                new File(carpeta, "mapa_chica.txt").exists() && new File(carpeta, "mapa_enorme.txt").exists());
        Grafo<Barrio> releido = new Repositorio(carpeta.getPath()).cargarMapa(3);
        comprobar("el mapa enorme se guarda y se vuelve a leer igual (30 lugares, mismas calles)",
                releido.cantidadVertices() == 30 && releido.cantidadAristas() == DatosIniciales.mapa(3).cantidadAristas());
        ArbolBinario<Etapa> campania = repo.cargarCampania();
        Repositorio repo2 = new Repositorio(carpeta.getPath());
        ArbolBinario<Etapa> releida = repo2.cargarCampania();
        comprobar("el árbol de campaña se guarda en pre-orden y se reconstruye igual",
                releida.preOrden().equals(campania.preOrden()) && releida.cantidadNodos() == 15);

        escribir(new File(carpeta, "ranking.txt"), "// comentario\nAna;300;3;2\nesto esta roto\nBeto;abc;2\nCaro;150;1\n");
        Repositorio repo3 = new Repositorio(carpeta.getPath());
        Ranking r = repo3.cargarRanking();
        comprobar("ranking con 2 líneas dañadas: carga las válidas y avisa 2 veces",
                r.tamanio() == 2 && repo3.getAvisos().tamanio() == 2);
        r.agregar(new Puntaje("Dani", 900, 4));
        repo3.guardarRanking(r);
        comprobar("al guardar se hace copia de seguridad .bak", new File(carpeta, "ranking.txt.bak").exists());
        comprobar("el ranking guardado se vuelve a leer con Dani primero",
                new Repositorio(carpeta.getPath()).cargarRanking().mejores().primero().getNombre().equals("Dani"));

        escribir(new File(carpeta, "campania.txt"), "Primer viaje;60;1;0\nRota;xx;1;0\n#\n#\n#\n");
        Repositorio repo4 = new Repositorio(carpeta.getPath());
        ArbolBinario<Etapa> reparada = repo4.cargarCampania();
        comprobar("línea dañada del árbol: se reemplaza por etapa estándar y mantiene la forma",
                reparada.cantidadNodos() == 2 && reparada.getRaiz().getIzquierdo().getDato().getNombre().equals("Etapa reparada"));
        escribir(new File(carpeta, "campania.txt"), "Primer viaje;60;1;0\n#\n");
        ArbolBinario<Etapa> incompleta = new Repositorio(carpeta.getPath()).cargarCampania();
        comprobar("árbol con forma incompleta: se usa la campaña inicial", incompleta.cantidadNodos() == 15);
        Ranking viejo = new Repositorio(carpeta.getPath()).cargarRanking();
        comprobar("una línea vieja del ranking (sin nivel) se lee como nivel 1; una nueva conserva su nivel",
                viejo.posicionDe(new Puntaje("Caro", 150, 1, 1)) > 0 && viejo.posicionDe(new Puntaje("Ana", 300, 3, 2)) > 0);
        escribir(new File(carpeta, "mapa_mediana.txt"), "V;Alfa;10;10\nA;Alfa;Nadie;3\n");
        comprobar("mapa casi vacío o con lugares desconocidos: se usan datos iniciales",
                new Repositorio(carpeta.getPath()).cargarMapa(2).cantidadVertices() == 12);
        borrarCarpeta(carpeta);
    }

    private static void escribir(File archivo, String contenido) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(archivo))) {
            w.write(contenido);
        } catch (IOException e) {
            System.out.println("No se pudo escribir " + archivo + ": " + e.getMessage());
        }
    }

    /** Borra los archivos que crean las pruebas (sin listFiles, que devuelve un arreglo). */
    private static void borrarCarpeta(File carpeta) {
        ListaEnlazada<String> nombres = new ListaEnlazada<>();
        nombres.agregar("mapa_chica.txt");
        nombres.agregar("mapa_mediana.txt");
        nombres.agregar("mapa_enorme.txt");
        nombres.agregar("campania.txt");
        nombres.agregar("ranking.txt");
        nombres.agregar("corpus_ciudades.txt");
        for (int i = 0; i < nombres.tamanio(); i++) {
            new File(carpeta, nombres.obtener(i)).delete();
            new File(carpeta, nombres.obtener(i) + ".bak").delete();
        }
        carpeta.delete();
    }
}
