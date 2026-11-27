# Acta de contrato — Día 1

**Equipo:** ____________ **Juego:** El Peor GPS del Mundo **Fecha:** ___ / ___ / 2026

## 1. Reparto de módulos

| Rol | Integrante | Paquetes |
|---|---|---|
| A. Árboles y trie | ____________ | `arboles`, `tokens` (Trie) |
| B. Grafos y persistencia | ____________ | `grafos`, `persistencia` |
| C. Markov y tokens | ____________ | `markov`, `tokens` (uso del trie en `InterpreteDestino`) |
| D. Juego y TADs | ____________ | `estructuras`, `juego.reglas`, `juego.pantallas` |

## 2. Métodos públicos acordados

**Árbol (A)**
- `ArbolBinario<T>`: `insertar(T)`, `buscar(T)`, `altura()`, `cantidadNodos()`, `cantidadHojas()`,
  `preOrden()`, `inOrden()`, `postOrden()`, `porNiveles()` → `Lista<T>`, `preOrdenConNulos()`, `static desdePreOrden(Lista<T>)`, `getRaiz()`.
- `ArbolBinarioBusqueda<T extends Comparable<T>>`: `insertar(T) → boolean`, `buscar(T) → T`, `eliminar(T) → boolean`,
  `minimo()`, `maximo()`, `inOrden()`, `inOrdenIterativo()` → `Lista<T>`, `altura()`, `tamanio()`.
- `Trie`: `insertar(String)`, `contiene(String)`, `conPrefijo(String) → Lista<String>`, `tokenizar(String) → Lista<Token>`.

**Grafo (B)**
- `Grafo<T>`: `agregarVertice(T)`, `agregarArista(T, T, double)`, `peso(T, T)`, `vertices()`, `aristas()`,
  `bfs(T)`, `dfs(T)`, `esAlcanzable(T, T)`, `caminoMinimo(T, T)`, `caminoMenosAristas(T, T)`,
  `caminoAleatorio(T, T, int, Random)`, `costo(Lista<T>)`, `tieneCiclo()`. Un camino inexistente devuelve **lista vacía** (no null).

**Modelo (C)**
- `ModeloMarkov(int k)`: `entrenar(Lista<String>)`, `generar(Random) → ResultadoGeneracion` (texto nunca vacío + avisos).

**Persistencia (B)**
- `Repositorio`: `cargarMapa()`, `cargarCampania()`, `cargarRanking()`, `cargarCorpus()`, `guardarRanking(Ranking)`, `getAvisos()`.
  Nunca lanzan excepción: ante problemas devuelven datos iniciales y dejan un aviso.

## 3. Qué entrega cada módulo a los demás

- A → D: el árbol de campaña (`NodoBinario<Etapa>` para navegar) y el ABB para el ranking. A → C: el ABB para la tabla de Markov.
- A/C → D: `InterpreteDestino.interpretar(texto) → Barrio` usando el trie.
- B → D: el grafo del mapa y los caminos (Dijkstra, BFS, DFS) como `Lista<Barrio>`.
- C → D: nombres generados para las rutas (y uno de muestra para el menú).
- D → todos: `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada` (implementan las interfaces `Lista`, `Pila`, `Cola` del kit, verificadas con `verificador.PruebaMisEstructuras`) y `ColaPrioridad`, primer día.
- Motor, escenas, entrada y temporizador: los del **kit** (no se modifican). Las listas que se pasan entre módulos son `ListaEnlazada<T>`.

## 4. Formato de una línea de cada archivo

| Archivo | Línea |
|---|---|
| `datos/mapa.txt` (un solo mapa; cada lugar con su fase) | `V;Plaza 25 de Mayo;394;315;1` · `A;Plaza 25 de Mayo;Catedral;2` |
| `datos/campania.txt` | `Resistencia: revancha;2;20;2;10` (nombre;fase;segundos;multiplicador;niebla) · `#` (hijo vacío). Pre-orden. |
| `datos/ranking.txt` | `Ana;640;4;2` (nombre;puntos;aciertos;fase) |
| `datos/corpus_ciudades.txt` | `Valdoria` |

Comentarios con `//`. Codificación UTF-8.

## 5. Valores repetidos

- ABB: no se insertan repetidos (`compareTo == 0`).
- Ranking: mismo nombre + puntos + aciertos + fase = un solo registro. Máximo 10: se elimina el peor.
- Grafo: arista repetida actualiza el peso.

## 6. Estados sin sucesores (Markov)

Retroceso de contexto (k → k−1 → … → 1) → token de fin forzado → reinicio si quedó corto (máx. 20) → corte avisado al
llegar a 14 letras → nombre de respaldo si el modelo está vacío.

Firmas: ____________ ____________ ____________ ____________
