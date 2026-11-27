package pruebas;

import arboles.ArbolBinario;
import arboles.ArbolBinarioBusqueda;
import arboles.NodoBinario;
import estructuras.ColaEnlazada;
import estructuras.ColaPrioridad;
import estructuras.EstructuraVaciaException;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;
import grafos.Grafo;
import juego.reglas.Barrio;
import juego.reglas.DatosIniciales;
import juego.reglas.DestinoInvalidoException;
import juego.reglas.Etapa;
import juego.reglas.InterpreteDestino;
import juego.reglas.JuegoException;
import juego.reglas.Expansion;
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
 * Dijkstra, persistencia con archivos ausentes y dañados, una ronda completa del juego y el mapa que crece por fases.
 */
public class PruebaEstructuras {

    private static int pasadas;
    private static int fallidas;

    public static void main(String[] args) {
        System.out.println("=== Prueba de estructuras: El Peor GPS del Mundo ===");
        probarLista();
        probarPilaYCola();
        probarArbolBinario();
        probarABB();
        probarTrie();
        probarGrafo();
        probarMarkov();
        probarReglas();
        probarFases();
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

        Grafo<Barrio> mapa = DatosIniciales.mapa();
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
            comprobar("la partida arranca en la fase 1 viendo solo el Microcentro (6 lugares) desde la Plaza",
                    p.getFase() == 1 && p.getMapa().cantidadVertices() == 6 && p.getPosicion().getNombre().equals("Plaza 25 de Mayo"));
            boolean noVisible = false;
            try {
                p.interpretarDestino("llevame a la unne");
            } catch (DestinoInvalidoException e) {
                noVisible = true;
            }
            comprobar("un lugar de la fase 2 todavía no se puede elegir en la fase 1", noVisible);
            Barrio destino = p.interpretarDestino("llevame al fogon de los arrieros");
            p.prepararRonda(destino);
            ListaEnlazada<Ruta> opciones = p.getOpciones();
            boolean distintas = !opciones.obtener(0).equals(opciones.obtener(1))
                    && !opciones.obtener(1).equals(opciones.obtener(2))
                    && !opciones.obtener(0).equals(opciones.obtener(2));
            comprobar("la fase 1 ofrece 3 rutas distintas y la nafta es la de Dijkstra",
                    opciones.tamanio() == 3 && distintas && p.getNafta() == p.getRutaOptima().getLitros());
            int correcta = opciones.indiceDe(p.getRutaOptima());
            ResultadoRonda res = p.elegirRuta(correcta, 10);
            comprobar("elegir la más corta es acierto y suma puntos", res.isAcierto() && p.getPuntos() > 0);
            p.avanzarEtapa();
            Expansion crecio = p.getUltimaExpansion();
            comprobar("acertar mueve el auto, va al hijo derecho y el mapa crece a la fase 2 (12 lugares, 6 rutas)",
                    p.getPosicion().equals(destino) && p.getFase() == 2 && p.getEtapa().getNombre().equals("Resistencia")
                            && p.getMapa().cantidadVertices() == 12 && p.getCantidadRutas() == 6
                            && crecio != null && crecio.getCantidadNuevos() == 6);
            p.prepararRonda(p.interpretarDestino("a la unne"));
            comprobar("la fase 2 ofrece 6 rutas, todas distintas", p.getOpciones().tamanio() == 6 && todasDistintas(p.getOpciones()));
            int incorrecta = p.getOpciones().indiceDe(p.getRutaOptima()) == 0 ? 1 : 0;
            ResultadoRonda mal = p.elegirRuta(incorrecta, 10);
            comprobar("elegir una ruta más larga deja sin nafta y quita una vida",
                    !mal.isAcierto() && p.getVidas() == Partida.VIDAS_INICIALES - 1);
            p.avanzarEtapa();
            comprobar("fallar va al hijo izquierdo: revancha en la MISMA fase y el mapa no crece",
                    p.getFase() == 2 && p.getUltimaExpansion() == null && p.getEtapa().getNombre().equals("Resistencia: revancha"));
            boolean yaEsta = false;
            try {
                p.prepararRonda(p.getPosicion());
            } catch (DestinoInvalidoException e) {
                yaEsta = true;
            }
            comprobar("no se puede elegir como destino el lugar donde ya estás", yaEsta);
            p.prepararRonda(p.interpretarDestino("a la laguna arguello"));
            ResultadoRonda tarde = p.elegirRuta(-1, 0);
            comprobar("si se acaba el tiempo también se pierde una vida", tarde.isTiempoAgotado() && p.getVidas() == 1);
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

    // ------------------------------------------------------------------ fases

    private static void probarFases() {
        seccion("Fases (el mapa de Resistencia crece)");
        Grafo<Barrio> mapa = DatosIniciales.mapa();
        comprobar("un solo mapa de 30 lugares: 6 en la fase 1, 12 hasta la fase 2, 30 hasta la fase 3",
                mapa.cantidadVertices() == 30 && DatosIniciales.lugaresHastaFase(mapa, 1).tamanio() == 6
                        && DatosIniciales.lugaresHastaFase(mapa, 2).tamanio() == 12
                        && DatosIniciales.lugaresHastaFase(mapa, 3).tamanio() == 30);
        Grafo<Barrio> micro = mapa.subgrafo(DatosIniciales.lugaresHastaFase(mapa, 1));
        boolean soloInternas = true;
        Iterador<grafos.Arista<Barrio>> ia = micro.aristas().iterador();
        while (ia.hayMas()) {
            grafos.Arista<Barrio> ar = ia.siguiente();
            soloInternas = soloInternas && ar.getOrigen().getFase() == 1 && ar.getDestino().getFase() == 1;
        }
        comprobar("subgrafo inducido: solo calles entre lugares de la fase 1 y el mapa original no cambia",
                soloInternas && micro.cantidadAristas() == 18 && mapa.cantidadVertices() == 30);
        boolean conexos = true;
        boolean conCiclos = true;
        for (int f = 1; f <= DatosIniciales.FASES; f++) {
            Grafo<Barrio> g = mapa.subgrafo(DatosIniciales.lugaresHastaFase(mapa, f));
            ListaEnlazada<Barrio> lugares = g.vertices();
            for (int i = 0; i < lugares.tamanio(); i++) {
                conexos = conexos && g.dfs(lugares.obtener(i)).tamanio() == lugares.tamanio();
            }
            conCiclos = conCiclos && g.tieneCiclo();
        }
        comprobar("en las 3 fases, desde cualquier lugar se llega a todos los demás (DFS)", conexos);
        comprobar("las 3 fases tienen circuitos (detección de ciclos)", conCiclos);
        comprobar("rutas por fase: 3, 6 y 12; segundos: 30, 20 y 10",
                Etapa.cantidadRutas(1) == 3 && Etapa.cantidadRutas(2) == 6 && Etapa.cantidadRutas(3) == 12
                        && DatosIniciales.segundosFase(1) == 30 && DatosIniciales.segundosFase(2) == 20
                        && DatosIniciales.segundosFase(3) == 10);

        ArbolBinario<Etapa> c = DatosIniciales.campania();
        NodoBinario<Etapa> n = c.getRaiz();
        String fasesDerecha = "";
        while (n != null) {
            fasesDerecha += n.getDato().getFase();
            n = n.getDerecho();
        }
        NodoBinario<Etapa> izq = c.getRaiz();
        int fallos = 0;
        while (izq != null) {
            fallos++;
            izq = izq.getIzquierdo();
        }
        comprobar("campaña: 19 rondas, altura 5; acertando siempre se pasa por las fases 1, 2 y 3",
                c.cantidadNodos() == 19 && c.altura() == 5 && fasesDerecha.equals("123"));
        comprobar("fallando siempre, la partida dura 3 rondas (una por vida)", fallos == Partida.VIDAS_INICIALES);

        Grafo<Barrio> resistencia = mapa.subgrafo(DatosIniciales.lugaresHastaFase(mapa, 2));
        Grafo<Barrio> gran = mapa.subgrafo(DatosIniciales.lugaresHastaFase(mapa, 3));
        Expansion e1 = Expansion.calcular(resistencia, micro.vertices(), 1, 2);
        Expansion e2 = Expansion.calcular(gran, resistencia.vertices(), 2, 3);
        boolean capasBien = true;
        for (int k = 1; k < e2.cantidadCapas(); k++) {
            Iterador<Barrio> it = e2.getCapa(k).iterador();
            while (it.hayMas()) {
                Barrio b = it.siguiente();
                boolean tieneVecinoAnterior = false;
                Iterador<grafos.Arista<Barrio>> iv = gran.aristasDe(b).iterador();
                while (iv.hayMas()) {
                    Barrio vecino = iv.siguiente().getDestino(); // primero se avanza: el || no debe saltear el siguiente()
                    tieneVecinoAnterior = tieneVecinoAnterior || e2.capaDe(vecino) == k - 1;
                }
                capasBien = capasBien && tieneVecinoAnterior;
            }
        }
        comprobar("expansión (BFS por capas): de la fase 1 a la 2 aparecen 6 lugares en 1 capa",
                e1.getCantidadNuevos() == 6 && e1.cantidadCapas() == 1 && e1.capaDe(new Barrio("Catedral")) == -1);
        comprobar("de la fase 2 a la 3 aparecen 18; cada lugar de una capa toca a uno de la capa anterior",
                e2.getCantidadNuevos() == 18 && e2.cantidadCapas() >= 2 && capasBien);

        try {
            ModeloMarkov modelo = new ModeloMarkov(3);
            modelo.entrenar(DatosIniciales.corpus());
            Partida p = new Partida(mapa, c, modelo, new Random(11));
            String cantidades = "";
            while (!p.isTerminada()) {
                ListaEnlazada<Barrio> destinos = p.destinosPosibles();
                boolean preparada = false;
                for (int i = destinos.tamanio() - 1; i >= 0 && !preparada; i--) {
                    try {
                        p.prepararRonda(destinos.obtener(i));
                        preparada = true;
                    } catch (JuegoException ex) {
                        // ese destino no da suficientes rutas: se prueba otro
                    }
                }
                cantidades += p.getOpciones().tamanio() + " ";
                p.elegirRuta(p.getOpciones().indiceDe(p.getRutaOptima()), 5);
                p.avanzarEtapa();
            }
            comprobar("acertando las 3 rondas se gana: rutas 3, 6 y 12, fase máxima 3, sin perder vidas",
                    cantidades.equals("3 6 12 ") && p.isGanada() && p.getFaseMaxima() == 3
                            && p.getVidas() == Partida.VIDAS_INICIALES);
            comprobar("los puntos se multiplican por la fase: 1x + 2x + 3x de (100 + 5 x 5 s) = 750",
                    p.getPuntos() == 750);
        } catch (JuegoException ex) {
            comprobar("partida ganada de punta a punta (" + ex.getMessage() + ")", false);
        }
    }

    private static boolean todasDistintas(ListaEnlazada<Ruta> rutas) {
        for (int i = 0; i < rutas.tamanio(); i++) {
            for (int j = i + 1; j < rutas.tamanio(); j++) {
                if (rutas.obtener(i).equals(rutas.obtener(j))) {
                    return false;
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ persistencia

    private static void probarPersistencia() {
        seccion("Persistencia");
        File carpeta = new File("datos_prueba");
        borrarCarpeta(carpeta);
        Repositorio repo = new Repositorio(carpeta.getPath());
        Grafo<Barrio> mapa = repo.cargarMapa();
        comprobar("archivo de mapa ausente: arranca con los datos iniciales y crea mapa.txt",
                mapa.cantidadVertices() == 30 && new File(carpeta, "mapa.txt").exists());
        Grafo<Barrio> releido = new Repositorio(carpeta.getPath()).cargarMapa();
        comprobar("el mapa se guarda y se vuelve a leer igual (30 lugares, mismas calles, misma fase)",
                releido.cantidadVertices() == 30 && releido.cantidadAristas() == DatosIniciales.mapa().cantidadAristas()
                        && releido.obtenerVertice(new Barrio("UNNE")).getFase() == 2);
        ArbolBinario<Etapa> campania = repo.cargarCampania();
        Repositorio repo2 = new Repositorio(carpeta.getPath());
        ArbolBinario<Etapa> releida = repo2.cargarCampania();
        comprobar("el árbol de campaña se guarda en pre-orden y se reconstruye igual",
                releida.preOrden().equals(campania.preOrden()) && releida.cantidadNodos() == 19);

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

        escribir(new File(carpeta, "campania.txt"), "Microcentro;1;30;1;0\nRota;1;xx;1;0\n#\n#\n#\n");
        Repositorio repo4 = new Repositorio(carpeta.getPath());
        ArbolBinario<Etapa> reparada = repo4.cargarCampania();
        comprobar("línea dañada del árbol: se reemplaza por etapa estándar y mantiene la forma",
                reparada.cantidadNodos() == 2 && reparada.getRaiz().getIzquierdo().getDato().getNombre().equals("Etapa reparada"));
        escribir(new File(carpeta, "campania.txt"), "Microcentro;1;30;1;0\n#\n");
        ArbolBinario<Etapa> incompleta = new Repositorio(carpeta.getPath()).cargarCampania();
        comprobar("árbol con forma incompleta: se usa la campaña inicial", incompleta.cantidadNodos() == 19);
        Ranking viejo = new Repositorio(carpeta.getPath()).cargarRanking();
        comprobar("una línea vieja del ranking (sin fase) se lee como fase 1; una nueva conserva su fase",
                viejo.posicionDe(new Puntaje("Caro", 150, 1, 1)) > 0 && viejo.posicionDe(new Puntaje("Ana", 300, 3, 2)) > 0);
        escribir(new File(carpeta, "mapa.txt"), "V;Alfa;10;10;1\nA;Alfa;Nadie;3\n");
        comprobar("mapa casi vacío o con lugares desconocidos: se usan datos iniciales",
                new Repositorio(carpeta.getPath()).cargarMapa().cantidadVertices() == 30);
        escribir(new File(carpeta, "mapa.txt"), "V;Alfa;10;10\nV;Beta;90;10\nV;Gama;90;90\nV;Delta;10;90\n"
                + "A;Alfa;Beta;2\nA;Beta;Gama;2\nA;Gama;Delta;2\nA;Delta;Alfa;2\nV;Lejos;50;50;3\nV;Mal;50;60;9\n");
        Repositorio repo5 = new Repositorio(carpeta.getPath());
        Grafo<Barrio> viejoMapa = repo5.cargarMapa();
        comprobar("líneas V viejas sin fase se leen como fase 1; una fase inválida (9) es línea dañada",
                viejoMapa.cantidadVertices() == 5 && viejoMapa.obtenerVertice(new Barrio("Alfa")).getFase() == 1
                        && viejoMapa.obtenerVertice(new Barrio("Lejos")).getFase() == 3 && repo5.getAvisos().tamanio() == 1);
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
        nombres.agregar("mapa.txt");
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
