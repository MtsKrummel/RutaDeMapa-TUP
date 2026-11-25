# Informe técnico — Ruta en Mapa Mágico

**Programación II · TUP · UTN FRRe — Game Jam Java II**
**Equipo:** ____________________ **Fecha de entrega:** ___ / ___ / 2026

---

## 1. El juego en una frase

El jugador maneja un auto por Resistencia (Chaco), en una de **tres ciudades/niveles**: Microcentro (6 lugares), Resistencia (12) y Gran Resistencia (30). **Escribe** a qué lugar quiere ir; el GPS le ofrece **tres rutas**
y carga **exactamente la nafta de la más corta**. Si elige otra, el auto se queda sin nafta en el camino.
Acertar lleva a etapas más difíciles (más puntos, menos tiempo, más "niebla" que oculta los consumos); fallar, a más fáciles.

| Estructura | Qué decide en el juego |
|---|---|
| **Grafo** dirigido y ponderado | El mapa. Dijkstra da la ruta correcta y la nafta; BFS y DFS generan las rutas trampa; el DFS marca qué barrios son alcanzables (los demás se ven grises y no se aceptan como destino). |
| **Árbol binario** genérico | La campaña: acertar → hijo derecho, fallar → hijo izquierdo. La partida termina al jugar una hoja (altura = cantidad de rondas). |
| **ABB** | El ranking (in-orden iterativo con Pila; se elimina el peor al pasar de 10) y la tabla de transiciones de Markov. |
| **Trie** | Interpreta lo que escribe el jugador (coincidencia más larga: *"plaza 25 de mayo"* se reconoce entera aunque contenga la palabra de comando *"de"*) y autocompleta con la flecha →. |
| **Markov** orden k | Genera el nombre de la ciudad de cada partida y el nombre de cada ruta ofrecida. |
| **Lista / Pila / Cola** | `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada`: implementaciones propias de las interfaces del kit. Ver sección 6. |

**Kit de la cátedra.** El juego usa el motor del kit sin modificarlo (`motor.Ventana`, `Motor`, `Escena`, `Entrada`, `Temporizador`). La clase abstracta `juego.pantallas.EscenaJuego` adapta la entrada por consulta del kit a eventos (tecla, carácter, click). Único cambio al kit: a la interfaz `estructuras.Lista` se le agregaron `contiene`, `quitar` y `extends Iterable<T>`, porque sin eso el kit publicado no compila (`ListaBase` y `motor.Mundo` ya los usaban).

**Niveles.** Cada nivel es un grafo distinto (clase `Nivel`: número, nombre y mapa). Los nombres son lugares reales de
Resistencia (Plaza 25 de Mayo, Catedral, UTN, Domo del Centenario, Parque 2 de Febrero, Puerto Vilelas, etc.) con posiciones
aproximadas. Los litros de cada calle salen de la distancia en pantalla más un “tráfico” fijo por calle (0 a 4), y hay
avenidas de mano única que cuestan 1,5 veces más (trampas para la ruta de menos calles). Los puntos se multiplican por el número de nivel.

---

## 2. Archivos de datos (carpeta `datos/`)

Todos se leen y escriben con `java.io` + **try-with-resources** en `ArchivoTexto<D>`. Antes de sobrescribir se copia el
archivo a `*.txt.bak`. Las líneas que empiezan con `//` son comentarios con el formato. Si un archivo **falta**, se arranca con
los datos iniciales (`juego.reglas.DatosIniciales`) y se vuelve a crear; si una línea está **dañada**, se avisa en el menú
(archivo + número de línea + motivo) y se sigue con las demás.

| Archivo | Tipo de dato | Formato de una línea | Ejemplo | Línea dañada |
|---|---|---|---|---|
| `mapa_chica.txt`, `mapa_mediana.txt`, `mapa_enorme.txt` (uno por nivel) | Grafo (una arista por línea) | `V;nombre;x;y` (lugar) · `A;origen;destino;litros` (calle de mano única) | `A;Plaza 25 de Mayo;Catedral;4` | Se ignora. Si quedan < 4 lugares o < 4 calles, mapa inicial de ese nivel. |
| `campania.txt` | Árbol en **pre-orden** | `nombre;segundos;multiplicador;niebla` o `#` (hijo vacío) | `Hora pico;45;2;15` | Se reemplaza por una "Etapa reparada" para no romper la forma. Si sobran o faltan `#`, campaña inicial. |
| `ranking.txt` | Ranking | `nombre;puntos;aciertos;nivel` (una línea vieja sin nivel se lee como nivel 1) | `Ana;640;4;2` | Se ignora. |
| `corpus_ciudades.txt` | Corpus de Markov | un nombre por línea (solo letras y espacios) | `Valdoria` | Se ignora. Si quedan < 5, corpus inicial. |

**Reconstrucción del árbol.** `ArbolBinario.preOrdenConNulos()` escribe raíz, subárbol izquierdo y subárbol derecho, con `#`
en cada hijo vacío. `ArbolBinario.desdePreOrden()` lee esa secuencia recursivamente: cada llamada consume una línea; si es `#`
devuelve `null` (caso base), si no crea el nodo y construye su izquierdo y su derecho. Las marcas `#` hacen que el pre-orden
alcance para recuperar la **forma exacta** (sin ellas haría falta también el in-orden). Formato documentado en el comentario
de `persistencia.ArchivoCampania`.

---

## 3. Análisis de costo (Big-O)

*n* = elementos, *h* = altura del árbol, *V* = barrios, *E* = calles, *L* = largo de una palabra, *σ* = hijos de un nodo del trie
(a lo sumo el alfabeto), *k* = orden de Markov, *N* = nombres del corpus.

### 3.1 ListaEnlazada, PilaEnlazada, ColaEnlazada (implementan las interfaces del kit) y ColaPrioridad

| Operación | Costo | Por qué |
|---|---|---|
| `ListaEnlazada.agregar` / `agregarAlInicio` | O(1) | Puntero al primero y al último. |
| `ListaEnlazada.obtener(i)` / `eliminar(i)` / `insertar(i, x)` | O(i) | Hay que caminar i nodos. Por eso `ListaEnlazada` redefine el `iterator()` de `ListaBase` (que usa `obtener(i)` y daría O(n²) por recorrido) para seguir los enlaces: O(1) por paso. |
| `ListaEnlazada.contiene` / `indiceDe` / `quitar` | O(n) | Búsqueda secuencial. |
| `PilaEnlazada.apilar/desapilar/tope`, `ColaEnlazada.encolar/desencolar/frente` | O(1) | Solo se toca el tope / el frente y el fin. |
| `ColaPrioridad.insertar` | O(n) | Lista **ordenada**: busca dónde insertar. |
| `ColaPrioridad.extraerMinimo` | O(1) | El mínimo está al frente. |

### 3.2 Árboles

| Operación | Costo | Domina |
|---|---|---|
| `ArbolBinario.insertar` (por niveles) | O(n) | Recorre con la Cola hasta el primer hueco. |
| `buscar`, `altura`, `cantidadNodos`, `cantidadHojas`, los 4 recorridos | O(n) | Visitan cada nodo una vez. Memoria extra: O(h) de pila de recursión (O(ancho) de Cola en el recorrido por niveles). |
| `desdePreOrden` / `preOrdenConNulos` | O(n) | Una visita por nodo y por hueco (hay n+1 huecos). |
| `ABB.insertar`, `buscar`, `eliminar` | O(h) | Un camino raíz-hoja. **h = O(log n)** si está balanceado, **O(n)** si degenera (claves insertadas en orden). `insertar` hace `buscar` antes: 2·O(h) = O(h). |
| `ABB.inOrden` / `inOrdenIterativo` | O(n) | El iterativo apila cada nodo una vez: n `apilar` + n `desapilar`. |
| `Ranking.agregar` | O(h) | Insertar + a lo sumo una eliminación del máximo. |

**Altura observada en el juego** (pantalla Laboratorio): la tabla de Markov tiene 26 contextos y altura 10 con k=1, y 1032 contextos y
altura 41 con k=4. El óptimo sería ⌈log₂ 1033⌉ = 11: el árbol está bastante desbalanceado porque los contextos se insertan
en el orden en que aparecen las letras. Un AVL o un rojinegro lo evitaría (ver pregunta de defensa).

### 3.3 Trie

| Operación | Costo | Domina |
|---|---|---|
| `insertar(p)` / `contiene(p)` | O(L·σ) | L niveles; en cada uno se busca el hijo en una Lista de hasta σ hijos. Con un arreglo de 27 hijos por nodo sería O(L), a costa de memoria. |
| `conPrefijo(p)` | O(L·σ + S) | Bajar el prefijo + recorrer el subárbol de S nodos. |
| `tokenizar(texto)` de *n* letras | O(n·Lmax·σ) peor caso | Desde cada comienzo de palabra se baja por el trie hasta Lmax letras. En la práctica cada letra se mira ~1 vez: la pantalla muestra los "pasos en el trie" (≈ cantidad de letras). |

### 3.4 Grafo (lista de adyacencia)

| Operación | Costo | Domina |
|---|---|---|
| `agregarVertice`, `existeVertice` | O(V) | Buscar el vértice en la Lista (no hay HashMap). |
| `agregarArista`, `peso` | O(V + grado) | Encontrar los vértices + recorrer los vecinos del origen. |
| `bfs`, `dfs`, `esAlcanzable`, `caminoMenosAristas`, `tieneCiclo` | O(V + E) | Cada vértice y cada arista se miran una vez (más O(V) para copiar los vértices a un arreglo interno). |
| `caminoMinimo` (Dijkstra) | O(E²) peor caso | Hasta E inserciones en la cola de prioridad ordenada, cada una O(tamaño de la cola). Con un montículo binario sería O((V+E)·log V). Con el mapa más grande (V=30, E=102) sigue siendo menos de un milisegundo. |
| `caminoAleatorio` (DFS con retroceso) | exponencial en el peor caso | Se acota con `maxAristas` (calles mínimas + 4) y 25 intentos. |
| Memoria | O(V + E) | Una matriz usaría O(V²) = 225 celdas para 51 calles. |

**¿Por qué lista de adyacencia y no matriz?** El mapa es disperso (cada barrio tiene 2 a 5 calles; E ≈ 3,4·V). La lista ocupa
O(V+E) y recorre los vecinos de un barrio en O(grado), que es lo que hacen BFS, DFS y Dijkstra. La matriz ocupa O(V²) y
recorrer vecinos cuesta O(V). La matriz solo gana en "¿existe la calle u→v?" (O(1) vs. O(grado)).

### 3.5 Markov

| Operación | Costo | Domina |
|---|---|---|
| `entrenar` | O(N·L·k·h) | Por cada letra de cada nombre se actualizan k contextos, cada uno con una búsqueda en el ABB de altura h. |
| `generar` | O(LARGO_MAX·k·h) por intento | Por cada letra se buscan hasta k contextos (retroceso). Como mucho 20 intentos. |
| `EntradaMarkov.elegir` | O(s) | `obtener(i)` en la Lista de s sucesores (se guardan repetidos). Con contadores sería O(distintos). |

### 3.6 Partida (una ronda)

`prepararRonda` = DFS O(V+E) + Dijkstra + hasta 6×(BFS + 2 Dijkstra × V paradas + 25 DFS acotados). Domina `RutaConParada`
(O(V·E²) en el peor caso). Con el mapa del juego: menos de 1 ms.

---

## 4. Comparación de salidas de Markov con distinto k

Salidas reales (pantalla **Laboratorio**, semilla fija, corpus de 71 nombres). `*` = el nombre ya está en el corpus.

| k | Contextos (nodos del ABB) | Altura del ABB | Ejemplos generados |
|---|---|---|---|
| 1 | 26 | 10 | Mira, **Safrbadorurcas** (cortado), Coca, **Velisalasovael** (cortado), Ayelqumisa, Fumo, Gimellba |
| 2 | 198 | 21 | Mayoraleda, Esna, Aguaclaencava, Vina, Zada, Mencinarca, Frellaverasol |
| 3 | 568 | 32 | Magnolia\*, Corvina\*, Narisol, Almena, Brisolmayor, Olia, Yerbenara |
| 4 | 1032 | 41 | Magnolia\*, Corvina\*, Nara, Zafira\*, Romero\*, Salvia\*, Piedralba\* |

**Interpretación.**
- **k = 1**: solo mira la letra anterior. Respeta qué letras suelen seguir a cuáles, pero no arma sílabas: aparecen grupos
  imposibles ("dorurc", "lqum") y nombres que no terminan (los corta el largo máximo).
- **k = 2**: ya forma sílabas del español ("ma-yo-ra-le-da"). Mezcla trozos de nombres reales: es el más "creativo".
- **k = 3**: los nombres suenan a ciudades y son verosímiles (Narisol, Brisolmayor). Empieza a copiar algunos del corpus.
  **Es el k que usa el juego por defecto.**
- **k = 4**: con un corpus chico casi cada contexto de 4 letras tiene un único sucesor, así que el modelo **copia** el corpus.
- El tamaño de la tabla crece casi linealmente con k (cada letra agrega un contexto de cada largo 1..k).

---

## 5. Decisiones de diseño

**Estado sin sucesores (Markov).** (1) **Retroceso de contexto**: si el contexto de largo k no está en la tabla, se prueba
con k−1, k−2... hasta 1 (por eso se entrenan todos los órdenes 1..k). (2) Si ni así hay sucesor, se fuerza el **token de fin** `$`.
(3) Si el nombre quedó con menos de 4 letras, se **reinicia** (hasta 20 intentos). (4) Si llega a 14 letras sin fin, se **corta**.
(5) Si el modelo está vacío, devuelve "Villa Sin Nombre". Nunca devuelve una cadena vacía y cada caso queda anotado en
`ResultadoGeneracion` (se ve en el Laboratorio).

**Valores repetidos.**
- ABB: un elemento con `compareTo == 0` no se inserta (`insertar` devuelve `false`).
- Ranking: `Puntaje` se ordena por puntos (desc.), luego aciertos (desc.), luego nombre. Dos partidas con mismo nombre,
  puntos y aciertos cuentan una vez. Si el ranking pasa de 10, se elimina el **máximo** del ABB (el peor puntaje).
- Grafo: un vértice repetido no se agrega; una arista repetida **actualiza** el peso; no se admiten bucles ni pesos ≤ 0.
- Trie: insertar una palabra que ya está no cambia nada.
- Markov: los sucesores se guardan **con repetición** (así elegir al azar respeta la frecuencia).

**Empates.**
- Si hay dos caminos mínimos con el mismo costo, cualquiera es correcto (se acierta si `litros ≤ nafta`). Para que haya una
  sola respuesta correcta, las alternativas que se ofrecen deben costar **estrictamente más** que el mínimo.
- Cola de prioridad: a igual distancia sale primero el que entró antes (FIFO).
- Inicio de la partida: el barrio desde el que se alcanzan más barrios (DFS); si empatan, el primero del archivo.

**Grafo en las decisiones del juego.** Solo se aceptan destinos **alcanzables** (DFS). Si no hay 3 caminos distintos, se pide
otro destino. Si el auto queda en un barrio sin salida, la "grúa mágica" lo lleva al inicio. Al cargar, si el mapa **no tiene
ciclos** (detección con DFS de 3 colores) se avisa: habría barrios sin retorno.

**`instanceof`.** Solo aparece dentro de los `equals` (uso estándar). La lógica del juego no lo usa.

**`java.util.Iterator`.** Aparece solo en `ListaEnlazada.iterator()`: es la interfaz que exige `ListaBase` del kit para el for-each, no una colección. Fuera de eso, de `java.util` solo se usa `Random`.

---

## 6. Lista, Pila y Cola: función real y por qué esa estructura

Las tres implementan las interfaces del kit y pasan su verificador (`verificador.PruebaMisEstructuras`): Lista 36/36, Pila 23/23, Cola 22/22.

| TAD | Dónde | ¿Por qué esa y no otra? |
|---|---|---|
| **Lista** (`ListaEnlazada`) | Adyacencia del grafo, rutas, resultados de recorridos, sucesores de Markov, tokens, avisos, y las tiras de 6 cuadros de cada dirección del sprite del auto (`SpritesAuto`). | Tamaño variable y recorrido secuencial; agregar al final es O(1). |
| **Pila** (`PilaEnlazada`) | (1) Reconstruir el camino de Dijkstra/BFS: los predecesores se apilan desde el destino y salen en orden origen→destino. (2) In-orden **iterativo** del ABB del ranking. (3) Camino parcial del DFS aleatorio, con retroceso (desapilar = deshacer el último paso). | Hace falta invertir el orden / recordar "de dónde vengo" (LIFO). |
| **Cola** (`ColaEnlazada`) | (1) BFS del grafo. (2) Recorrido e inserción por niveles del árbol. (3) **Simulación del viaje**: los barrios que faltan se encolan y el auto los desencola al llegar a cada uno. | Se procesa en el orden de llegada (FIFO): primero los más cercanos en BFS, y los barrios del viaje en su orden. |
| **ColaPrioridad** | Dijkstra. | Hay que sacar siempre el barrio de menor distancia acumulada. |

---

## 7. Pruebas

`probar.bat` corre primero el **verificador del kit** (Lista 36/36, Pila 23/23, Cola 22/22, todo OK) y después `pruebas.PruebaEstructuras`: **79 comprobaciones, todas en verde**. Incluyen las pedidas: árbol vacío, árbol de
un nodo, grafo sin aristas, camino inexistente, Markov sin sucesores y trie sin coincidencias. También: los 4 recorridos,
reconstrucción del árbol desde pre-orden, los 3 casos de eliminación del ABB, Dijkstra con el ejemplo de la guía, detección
de ciclos, tokenización con coincidencia más larga, una ronda completa de juego, y persistencia con archivo ausente, líneas
dañadas, copia `.bak` y árbol con forma incompleta.

Además se probaron **todos los pares origen–destino de los tres mapas** (×3 semillas): nivel 1, 90/90 rondas con 3 rutas distintas; nivel 2, 396/396; nivel 3, 2598/2610 (99,5 %; en los 12 casos restantes el juego avisa “probá otro destino”).

---

## 8. Integrantes

| Integrante | Paquetes que programó | Clases que puede explicar |
|---|---|---|
| A. ____________ | `arboles`, `tokens` | ArbolBinario, ArbolBinarioBusqueda, NodoBinario, Trie, Token, Normalizador |
| B. ____________ | `grafos`, `persistencia` | Grafo, Arista, ArchivoTexto y sus 4 subclases, Repositorio |
| C. ____________ | `markov`, `tokens` | ModeloMarkov, EntradaMarkov, ResultadoGeneracion, InterpreteDestino |
| D. ____________ | `juego.reglas`, `juego.pantallas`, `estructuras` | ListaEnlazada, PilaEnlazada, ColaEnlazada, ColaPrioridad, Partida, generadores de ruta, EscenaJuego y escenas |
