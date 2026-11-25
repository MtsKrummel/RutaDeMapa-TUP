package markov;

import estructuras.ListaEnlazada;

import java.util.Random;

/**
 * Una fila de la tabla de transiciones: un CONTEXTO (las últimas letras) y la lista de letras que lo siguieron
 * en el corpus. Las repeticiones se guardan tal cual: si después de "ar" vino 'o' tres veces y 'a' una,
 * la lista es [o, o, o, a], y elegir al azar ya respeta la proporción 3/4 – 1/4.
 *
 * Se ordena por contexto (Comparable) para vivir dentro del ABB de la tabla.
 */
public class EntradaMarkov implements Comparable<EntradaMarkov> {

    private final String contexto;
    private final ListaEnlazada<Character> sucesores = new ListaEnlazada<>();

    public EntradaMarkov(String contexto) {
        if (contexto == null || contexto.isEmpty()) {
            throw new IllegalArgumentException("El contexto no puede ser vacío");
        }
        this.contexto = contexto;
    }

    public String getContexto() {
        return contexto;
    }

    public void agregarSucesor(char c) {
        sucesores.agregar(c);
    }

    public int cantidadSucesores() {
        return sucesores.tamanio();
    }

    /** Elige un sucesor al azar respetando la frecuencia. Precondición: tiene al menos uno. */
    public char elegir(Random azar) {
        return sucesores.obtener(azar.nextInt(sucesores.tamanio()));
    }

    @Override
    public int compareTo(EntradaMarkov otra) {
        return contexto.compareTo(otra.contexto);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof EntradaMarkov && ((EntradaMarkov) o).contexto.equals(contexto);
    }

    @Override
    public int hashCode() {
        return contexto.hashCode();
    }

    @Override
    public String toString() {
        return "\"" + contexto + "\" -> " + sucesores;
    }
}
