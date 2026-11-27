package grafos;

import estructuras.ColaEnlazada;
import estructuras.ColaPrioridad;
import estructuras.Iterador;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;

import java.util.Random;

/**
 * Grafo DIRIGIDO y PONDERADO genérico, con LISTA DE ADYACENCIA construida sobre la Lista propia.
 *
 * Uso en el juego: el mapa de la ciudad. Vértices = barrios; aristas = calles de mano única con los
 * litros de nafta que gastan. Una calle doble mano son dos aristas (ida y vuelta).
 *  - Dijkstra (caminoMinimo): la ruta correcta y la nafta "justa" que se carga.
 *  - BFS (caminoMenosAristas): la ruta con menos calles (una trampa típica: pocas calles pero largas).
 *  - DFS (dfs / esAlcanzable): qué barrios se pueden alcanzar desde donde está el auto.
 *  - DFS aleatorio (caminoAleatorio): rutas de desvío.
 *  - tieneCiclo: valida el mapa (si no hay circuitos, hay barrios "sin retorno").
 *
 * ¿Por qué lista y no matriz? El mapa es disperso (cada barrio tiene 2 a 5 calles): la lista usa O(V+E)
 * memoria y recorre los vecinos de un barrio en O(grado); la matriz usaría O(V²) y O(V) por barrio.
 *
 * Internamente los algoritmos usan arreglos indexados por vértice (permitido: están DENTRO del TAD).
 */
public class Grafo<T> {

    /** Enlace interno: índice del destino + la arista pública. */
    private static class Enlace<T> {
        private final int destino;
        private final Arista<T> arista;

        Enlace(int destino, Arista<T> arista) {
            this.destino = destino;
            this.arista = arista;
        }
    }

    private static class Vertice<T> {
        private final T dato;
        private final ListaEnlazada<Enlace<T>> salientes = new ListaEnlazada<>();

        Vertice(T dato) {
            this.dato = dato;
        }
    }

    private final ListaEnlazada<Vertice<T>> vertices = new ListaEnlazada<>();
    private int cantidadAristas;

    // ------------------------------------------------------------------ construcción

    /** Agrega un vértice. Devuelve false si ya existía uno igual (equals). O(V). */
    public boolean agregarVertice(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("Un vértice no puede ser null");
        }
        if (indiceDe(dato) >= 0) {
            return false;
        }
        vertices.agregar(new Vertice<>(dato));
        return true;
    }

    /**
     * Agrega la arista origen → destino. Si ya existía, actualiza el peso (no se duplican aristas).
     * @throws IllegalArgumentException si falta un vértice, si es un bucle o si el peso no es positivo.
     */
    public void agregarArista(T origen, T destino, double peso) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0) {
            throw new IllegalArgumentException("No existe el vértice " + (o < 0 ? origen : destino));
        }
        if (o == d) {
            throw new IllegalArgumentException("No se admiten bucles (" + origen + " -> " + origen + ")");
        }
        Vertice<T> vo = vertices.obtener(o);
        Enlace<T> existente = enlace(vo, d);
        if (existente != null) {
            existente.arista.setPeso(peso);
            return;
        }
        vo.salientes.agregar(new Enlace<>(d, new Arista<>(vo.dato, vertices.obtener(d).dato, peso)));
        cantidadAristas++;
    }

    public boolean eliminarArista(T origen, T destino) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0) {
            return false;
        }
        Vertice<T> vo = vertices.obtener(o);
        Enlace<T> e = enlace(vo, d);
        if (e == null) {
            return false;
        }
        vo.salientes.quitar(e);
        cantidadAristas--;
        return true;
    }

    // ------------------------------------------------------------------ consultas

    public boolean existeVertice(T dato) {
        return indiceDe(dato) >= 0;
    }

    /** Devuelve la instancia guardada que es igual al dato (útil para recuperar atributos extra). */
    public T obtenerVertice(T igual) {
        int i = indiceDe(igual);
        return i < 0 ? null : vertices.obtener(i).dato;
    }

    public boolean existeArista(T origen, T destino) {
        return peso(origen, destino) > 0;
    }

    /** Peso de la arista origen → destino, o -1 si no existe. */
    public double peso(T origen, T destino) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0) {
            return -1;
        }
        Enlace<T> e = enlace(vertices.obtener(o), d);
        return e == null ? -1 : e.arista.getPeso();
    }

    public int cantidadVertices() {
        return vertices.tamanio();
    }

    public int cantidadAristas() {
        return cantidadAristas;
    }

    public ListaEnlazada<T> vertices() {
        ListaEnlazada<T> res = new ListaEnlazada<>();
        Iterador<Vertice<T>> it = vertices.iterador();
        while (it.hayMas()) {
            res.agregar(it.siguiente().dato);
        }
        return res;
    }

    public ListaEnlazada<Arista<T>> aristas() {
        ListaEnlazada<Arista<T>> res = new ListaEnlazada<>();
        Iterador<Vertice<T>> it = vertices.iterador();
        while (it.hayMas()) {
            Iterador<Enlace<T>> ie = it.siguiente().salientes.iterador();
            while (ie.hayMas()) {
                res.agregar(ie.siguiente().arista);
            }
        }
        return res;
    }

    public ListaEnlazada<Arista<T>> aristasDe(T origen) {
        ListaEnlazada<Arista<T>> res = new ListaEnlazada<>();
        int o = indiceDe(origen);
        if (o >= 0) {
            Iterador<Enlace<T>> ie = vertices.obtener(o).salientes.iterador();
            while (ie.hayMas()) {
                res.agregar(ie.siguiente().arista);
            }
        }
        return res;
    }

    /**
     * SUBGRAFO INDUCIDO: un grafo nuevo con solo los vértices elegidos (los que existan acá) y todas las aristas
     * que unen dos de ellos. Los datos son las mismas instancias; el grafo original no cambia.
     * Lo usa el juego para mostrar solo la parte de la ciudad que ya apareció. O(V·k + E·V) con k = elegidos.
     */
    public Grafo<T> subgrafo(ListaEnlazada<T> elegidos) {
        Grafo<T> sub = new Grafo<>();
        Iterador<Vertice<T>> iv = vertices.iterador();
        while (iv.hayMas()) {
            T dato = iv.siguiente().dato;
            if (elegidos.contiene(dato)) {
                sub.agregarVertice(dato);
            }
        }
        Iterador<Arista<T>> ia = aristas().iterador();
        while (ia.hayMas()) {
            Arista<T> a = ia.siguiente();
            if (sub.existeVertice(a.getOrigen()) && sub.existeVertice(a.getDestino())) {
                sub.agregarArista(a.getOrigen(), a.getDestino(), a.getPeso());
            }
        }
        return sub;
    }

    // ------------------------------------------------------------------ recorridos

    /** BFS desde el origen con la Cola propia. Devuelve los vértices en orden de visita. O(V+E). */
    public ListaEnlazada<T> bfs(T origen) {
        ListaEnlazada<T> orden = new ListaEnlazada<>();
        int o = indiceDe(origen);
        if (o < 0) {
            return orden;
        }
        Vertice<T>[] vs = comoArreglo();
        boolean[] visitado = new boolean[vs.length];
        ColaEnlazada<Integer> cola = new ColaEnlazada<>();
        visitado[o] = true;
        cola.encolar(o);
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            orden.agregar(vs[actual].dato);
            Iterador<Enlace<T>> it = vs[actual].salientes.iterador();
            while (it.hayMas()) {
                int v = it.siguiente().destino;
                if (!visitado[v]) {
                    visitado[v] = true;
                    cola.encolar(v);
                }
            }
        }
        return orden;
    }

    /** DFS recursivo desde el origen. Devuelve los vértices alcanzables en orden de visita. O(V+E). */
    public ListaEnlazada<T> dfs(T origen) {
        ListaEnlazada<T> orden = new ListaEnlazada<>();
        int o = indiceDe(origen);
        if (o < 0) {
            return orden;
        }
        Vertice<T>[] vs = comoArreglo();
        dfs(o, vs, new boolean[vs.length], orden);
        return orden;
    }

    private void dfs(int actual, Vertice<T>[] vs, boolean[] visitado, ListaEnlazada<T> orden) {
        visitado[actual] = true;
        orden.agregar(vs[actual].dato);
        Iterador<Enlace<T>> it = vs[actual].salientes.iterador();
        while (it.hayMas()) {
            int v = it.siguiente().destino;
            if (!visitado[v]) {
                dfs(v, vs, visitado, orden); // caso recursivo
            }
        }
        // caso base implícito: todos los vecinos ya visitados → se retrocede
    }

    /** ¿Hay algún camino dirigido de origen a destino? Usa el DFS. */
    public boolean esAlcanzable(T origen, T destino) {
        return existeVertice(destino) && dfs(origen).contiene(destino);
    }

    /**
     * Camino con MENOS ARISTAS (BFS guardando el predecesor de cada vértice).
     * Devuelve la lista origen..destino, o una lista vacía si no hay camino. O(V+E).
     */
    public ListaEnlazada<T> caminoMenosAristas(T origen, T destino) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0) {
            return new ListaEnlazada<>();
        }
        Vertice<T>[] vs = comoArreglo();
        int[] previo = nuevoPrevio(vs.length);
        boolean[] visitado = new boolean[vs.length];
        ColaEnlazada<Integer> cola = new ColaEnlazada<>();
        visitado[o] = true;
        cola.encolar(o);
        while (!cola.estaVacia() && !visitado[d]) {
            int actual = cola.desencolar();
            Iterador<Enlace<T>> it = vs[actual].salientes.iterador();
            while (it.hayMas()) {
                int v = it.siguiente().destino;
                if (!visitado[v]) {
                    visitado[v] = true;
                    previo[v] = actual;
                    cola.encolar(v);
                }
            }
        }
        return visitado[d] ? reconstruir(previo, o, d, vs) : new ListaEnlazada<>();
    }

    /**
     * Camino de MENOR PESO con Dijkstra, usando la ColaPrioridad propia (lista ordenada).
     * Devuelve la lista origen..destino, o una lista vacía si no hay camino.
     * Costo: O(E) inserciones de O(tamaño de la cola) cada una → O(E²) en el peor caso
     * (con un montículo binario sería O((V+E) log V)).
     */
    public ListaEnlazada<T> caminoMinimo(T origen, T destino) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0) {
            return new ListaEnlazada<>();
        }
        Vertice<T>[] vs = comoArreglo();
        double[] distancia = new double[vs.length];
        int[] previo = nuevoPrevio(vs.length);
        boolean[] finalizado = new boolean[vs.length];
        for (int i = 0; i < distancia.length; i++) {
            distancia[i] = Double.POSITIVE_INFINITY;
        }
        distancia[o] = 0;
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();
        cola.insertar(o, 0);
        while (!cola.estaVacia()) {
            int actual = cola.extraerMinimo();
            if (finalizado[actual]) {
                continue; // entrada vieja de la cola: ya se procesó con una distancia menor
            }
            finalizado[actual] = true;
            if (actual == d) {
                break;
            }
            Iterador<Enlace<T>> it = vs[actual].salientes.iterador();
            while (it.hayMas()) {
                Enlace<T> e = it.siguiente();
                double nueva = distancia[actual] + e.arista.getPeso();
                if (nueva < distancia[e.destino]) {
                    distancia[e.destino] = nueva;
                    previo[e.destino] = actual;
                    cola.insertar(e.destino, nueva);
                }
            }
        }
        return finalizado[d] ? reconstruir(previo, o, d, vs) : new ListaEnlazada<>();
    }

    /**
     * Camino SIMPLE (sin repetir vértices) elegido al azar con un DFS recursivo con retroceso,
     * de a lo sumo maxAristas calles. Devuelve lista vacía si no encuentra.
     */
    public ListaEnlazada<T> caminoAleatorio(T origen, T destino, int maxAristas, Random azar) {
        int o = indiceDe(origen);
        int d = indiceDe(destino);
        if (o < 0 || d < 0 || maxAristas < 0) {
            return new ListaEnlazada<>();
        }
        Vertice<T>[] vs = comoArreglo();
        PilaEnlazada<Integer> camino = new PilaEnlazada<>();
        if (!dfsAleatorio(o, d, vs, new boolean[vs.length], camino, maxAristas, azar)) {
            return new ListaEnlazada<>();
        }
        ListaEnlazada<T> res = new ListaEnlazada<>();
        while (!camino.estaVacia()) {
            res.agregarAlInicio(vs[camino.desapilar()].dato);
        }
        return res;
    }

    private boolean dfsAleatorio(int actual, int destino, Vertice<T>[] vs, boolean[] enCamino,
                                 PilaEnlazada<Integer> camino, int restantes, Random azar) {
        enCamino[actual] = true;
        camino.apilar(actual);
        if (actual == destino) {
            return true; // caso base: llegamos
        }
        if (restantes > 0) {
            ListaEnlazada<Enlace<T>> opciones = vs[actual].salientes.copia();
            while (!opciones.estaVacia()) {
                Enlace<T> e = opciones.eliminar(azar.nextInt(opciones.tamanio()));
                if (!enCamino[e.destino]
                        && dfsAleatorio(e.destino, destino, vs, enCamino, camino, restantes - 1, azar)) {
                    return true;
                }
            }
        }
        camino.desapilar(); // retroceso: este vértice no lleva al destino
        enCamino[actual] = false;
        return false;
    }

    /** Suma de pesos de un camino; -1 si está vacío o si dos vértices consecutivos no tienen arista. */
    public double costo(ListaEnlazada<T> camino) {
        if (camino == null || camino.estaVacia()) {
            return -1;
        }
        double total = 0;
        Iterador<T> it = camino.iterador();
        T anterior = it.siguiente();
        while (it.hayMas()) {
            T actual = it.siguiente();
            double p = peso(anterior, actual);
            if (p < 0) {
                return -1;
            }
            total += p;
            anterior = actual;
        }
        return total;
    }

    /**
     * Detección de ciclos en el grafo dirigido: DFS con tres colores
     * (0 = sin visitar, 1 = en la pila de recursión, 2 = terminado). Un vecino "1" es una arista de retroceso.
     */
    public boolean tieneCiclo() {
        Vertice<T>[] vs = comoArreglo();
        int[] color = new int[vs.length];
        for (int i = 0; i < vs.length; i++) {
            if (color[i] == 0 && hayCicloDesde(i, vs, color)) {
                return true;
            }
        }
        return false;
    }

    private boolean hayCicloDesde(int actual, Vertice<T>[] vs, int[] color) {
        color[actual] = 1;
        Iterador<Enlace<T>> it = vs[actual].salientes.iterador();
        while (it.hayMas()) {
            int v = it.siguiente().destino;
            if (color[v] == 1) {
                return true; // arista de retroceso → ciclo
            }
            if (color[v] == 0 && hayCicloDesde(v, vs, color)) {
                return true;
            }
        }
        color[actual] = 2;
        return false;
    }

    // ------------------------------------------------------------------ auxiliares internos

    private int indiceDe(T dato) {
        if (dato == null) {
            return -1;
        }
        int i = 0;
        Iterador<Vertice<T>> it = vertices.iterador();
        while (it.hayMas()) {
            if (it.siguiente().dato.equals(dato)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    private Enlace<T> enlace(Vertice<T> desde, int destino) {
        Iterador<Enlace<T>> it = desde.salientes.iterador();
        while (it.hayMas()) {
            Enlace<T> e = it.siguiente();
            if (e.destino == destino) {
                return e;
            }
        }
        return null;
    }

    /** Copia los vértices a un arreglo para acceder por índice en O(1) durante los algoritmos. */
    @SuppressWarnings("unchecked")
    private Vertice<T>[] comoArreglo() {
        Vertice<T>[] arr = (Vertice<T>[]) new Vertice[vertices.tamanio()];
        int i = 0;
        Iterador<Vertice<T>> it = vertices.iterador();
        while (it.hayMas()) {
            arr[i++] = it.siguiente();
        }
        return arr;
    }

    private static int[] nuevoPrevio(int n) {
        int[] previo = new int[n];
        for (int i = 0; i < n; i++) {
            previo[i] = -1;
        }
        return previo;
    }

    /** Reconstruye el camino siguiendo los predecesores con la Pila propia (quedan en orden origen → destino). */
    private ListaEnlazada<T> reconstruir(int[] previo, int origen, int destino, Vertice<T>[] vs) {
        PilaEnlazada<Integer> pila = new PilaEnlazada<>();
        for (int v = destino; v != -1; v = previo[v]) {
            pila.apilar(v);
            if (v == origen) {
                break;
            }
        }
        ListaEnlazada<T> camino = new ListaEnlazada<>();
        while (!pila.estaVacia()) {
            camino.agregar(vs[pila.desapilar()].dato);
        }
        return camino;
    }
}
