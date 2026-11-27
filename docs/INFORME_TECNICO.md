# Informe técnico — El Peor GPS del Mundo

**Programación II · TUP · UTN FRRe — Game Jam Java II**
**Equipo:** ____________________ **Fecha de entrega:** ___ / ___ / 2026

---

## 1. El juego en una frase

El jugador maneja un Ford Falcon por Resistencia (Chaco). **Escribe** a qué lugar quiere ir; el GPS le ofrece varias rutas
y carga **exactamente la nafta de la más corta**. Si elige otra (o se le acaba el tiempo), pierde una vida.
Hay **un solo mapa que crece**: arranca en el Microcentro (6 lugares, 3 rutas, 30 s); cada acierto lo agranda a Resistencia
(12 lugares, 6 rutas, 20 s) y después a Gran Resistencia (30 lugares, 12 rutas, 10 s), la última fase. Fallar repite la fase.

| Estructura | Qué decide en el juego |
|---|---|
| **Grafo** dirigido y ponderado | El mapa. Dijkstra da la ruta correcta y la nafta; BFS y DFS generan las rutas trampa; el DFS marca qué lugares son alcanzables (los demás se ven grises y no se aceptan como destino). Lo que se ve en cada fase es un **subgrafo inducido**, y la animación de crecimiento es un **BFS por capas**. |
| **Árbol binario** genérico | La campaña: acertar → hijo derecho (el mapa crece), fallar → hijo izquierdo (revancha en la misma fase). Cada partida es un camino de la raíz a una hoja. |
| **ABB** | El ranking (in-orden iterativo con Pila; se elimina el peor al pasar de 10) y la tabla de transiciones de Markov. |
| **Trie** | Interpreta lo que escribe el jugador (coincidencia más larga: *"plaza 25 de mayo"* se reconoce entera aunque contenga la palabra de comando *"de"*) y autocompleta con la flecha →. |
| **Markov** orden k | Genera el nombre de cada ruta ofrecida ("Senda…", "Vía…") y el nombre de muestra del menú. |
| **Lista / Pila / Cola** | `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada`: implementaciones propias de las interfaces del kit. Ver sección 6. |

**Kit de la cátedra.** El juego usa el motor del kit sin modificarlo (`motor.Ventana`, `Motor`, `Escena`, `Entrada`, `Temporizador`). La clase abstracta `juego.pantallas.EscenaJuego` adapta la entrada por consulta del kit a eventos (tecla, carácter, click). Único cambio al kit: a la interfaz `estructuras.Lista` se le agregaron `contiene`, `quitar` y `extends Iterable<T>`, porque sin eso el kit publicado no compila (`ListaBase` y `motor.Mundo` ya los usaban).

**Fases: un mapa que crece.** Hay un solo grafo de 30 lugares reales de Resistencia (Plaza 25 de Mayo, Catedral, UTN, Domo
del Centenario, Parque 2 de Febrero, Puerto Vilelas, etc.) con posiciones aproximadas en una grilla de 6×5. Cada `Barrio`
guarda la **fase** en la que aparece (1, 2 o 3). `Partida` muestra el **subgrafo inducido** por los lugares de la fase actual y
las anteriores (`Grafo.subgrafo`: esos vértices y todas las aristas entre ellos). Cuando el jugador acierta y la ronda
siguiente es de otra fase, `Expansion.calcular` ordena los lugares nuevos en **capas con un BFS de varios orígenes** (arranca
con todos los lugares viejos en la cola): la pantalla aleja la cámara y hace aparecer cada capa por turno. Los litros de cada
calle salen de la distancia en pantalla más un “tráfico” fijo por calle (0 a 4), y hay avenidas de mano única que cuestan
1,5 veces más (trampas para la ruta de menos calles). Los puntos se multiplican por la fase.

**Campaña (árbol de 19 rondas).** `DatosIniciales.campania()` arma el árbol con una **recursión**: cada nodo es una ronda de la
fase `aciertos + 1`; el hijo izquierdo es "falló" (`errores + 1`) y el derecho "acertó" (`aciertos + 1`). Casos base: 3
aciertos (ganó) o 3 errores (sin vidas) → hijo vacío. La recursión anota el pre-orden con `null` y `ArbolBinario.desdePreOrden`
lo reconstruye. Altura 5: una partida dura de 3 rondas (todo bien o todo mal) a 5 (dos errores y tres aciertos).

---

## 2. Archivos de datos (carpeta `datos/`)

Todos se leen y escriben con `java.io` + **try-with-resources** en `ArchivoTexto<D>`. Antes de sobrescribir se copia el
archivo a `*.txt.bak`. Las líneas que empiezan con `//` son comentarios con el formato. Si un archivo **falta**, se arranca con
los datos iniciales (`juego.reglas.DatosIniciales`) y se vuelve a crear; si una línea está **dañada**, se avisa en el menú
(archivo + número de línea + motivo) y se sigue con las demás.

| Archivo | Tipo de dato | Formato de una línea | Ejemplo | Línea dañada |
|---|---|---|---|---|
| `mapa.txt` | Grafo (una arista por línea) | `V;nombre;x;y;fase` (lugar) · `A;origen;destino;litros` (calle de mano única). Una `V` vieja sin fase es fase 1. | `V;UNNE;507;425;2` | Se ignora. Si el Microcentro queda con < 4 lugares o el mapa con < 4 calles, mapa inicial. |
| `campania.txt` | Árbol en **pre-orden** | `nombre;fase;segundos;multiplicador;niebla` o `#` (hijo vacío) | `Resistencia: revancha;2;20;2;10` | Se reemplaza por una "Etapa reparada" para no romper la forma. Si sobran o faltan `#`, campaña inicial. |
| `ranking.txt` | Ranking | `nombre;puntos;aciertos;fase` (fase más alta alcanzada; una línea vieja sin fase se lee como 1) | `Ana;640;4;2` | Se ignora. |
| `corpus_ciudades.txt` | Corpus de Markov | un nombre por línea (solo letras y espacios) | `Valdoria` | Se ignora. Si quedan < 5, corpus inicial. |

**Reconstrucción del árbol.** `ArbolBinario.preOrdenConNulos()` escribe raíz, subárbol izquierdo y subárbol derecho, con `#`
en cada hijo vacío. `ArbolBinario.desdePreOrden()` lee esa secuencia recursivamente: cada llamada consume una línea; si es `#`
devuelve `null` (caso base), si no crea el nodo y construye su izquierdo y su derecho. Las marcas `#` hacen que el pre-orden
alcance para recuperar la **forma exacta** (sin ellas haría falta también el in-orden). Formato documentado en el comentario
de `persistencia.ArchivoCampania`.

---

## 3. Análisis de costo (Big-O)

*n* = elementos, *h* = altura del árbol, *V* = lugares (vértices), *E* = calles (aristas), *L* = largo de una palabra, *σ* = hijos de un nodo del trie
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
| `caminoMinimo` (Dijkstra) | O(E²) peor caso | Hasta E inserciones en la cola de prioridad ordenada, cada una O(tamaño de la cola). Con un montículo binario sería O((V+E)·log V). Con el mapa completo (V=30, E=108) sigue siendo menos de un milisegundo. |
| `caminoAleatorio` (DFS con retroceso) | exponencial en el peor caso | Se acota con `maxAristas` (calles mínimas + 4) y 25 intentos. |
| Memoria | O(V + E) | Una matriz usaría O(V²) = 900 celdas para 108 calles. |

**¿Por qué lista de adyacencia y no matriz?** El mapa es disperso (en el mapa completo cada lugar tiene de 3 a 6 calles salientes; E = 108 ≈ 3,6·V). La lista ocupa
O(V+E) y recorre los vecinos de un lugar en O(grado), que es lo que hacen BFS, DFS y Dijkstra. La matriz ocupa O(V²) y
recorrer vecinos cuesta O(V). La matriz solo gana en "¿existe la calle u→v?" (O(1) vs. O(grado)).

### 3.5 Markov

| Operación | Costo | Domina |
|---|---|---|
| `entrenar` | O(N·L·k·h) | Por cada letra de cada nombre se actualizan k contextos, cada uno con una búsqueda en el ABB de altura h. |
| `generar` | O(LARGO_MAX·k·h) por intento | Por cada letra se buscan hasta k contextos (retroceso). Como mucho 20 intentos. |
| `EntradaMarkov.elegir` | O(s) | `obtener(i)` en la Lista de s sucesores (se guardan repetidos). Con contadores sería O(distintos). |

### 3.6 Partida (una ronda)

`prepararRonda` = DFS O(V+E) + Dijkstra + una pasada de las 3 estrategias "trampa" + hasta 30·(N−1) caminos al azar (DFS
acotado), hasta juntar 2·(N−1) candidatas; después la `ColaPrioridad` deja las N−1 más baratas (las más parecidas a la
correcta). Domina `RutaConParada` (O(V·E²) en el peor caso). Con el mapa de 30 lugares y 12 rutas: 2 ms en el peor par.

`Expansion.calcular` = BFS de varios orígenes O(V+E), más O(V) por cada `contiene` de la lista de visitados (O(V²) en total,
con V = 30). `Grafo.subgrafo` = O(V·k + E·V).

---

## 4. Comparación de salidas de Markov con distinto k

Se entrenó un modelo por cada k con el mismo corpus (71 nombres) y se generaron **200 nombres por modelo con la semilla 2026**
(`new Random(2026)`), así que se puede reproducir. `*` = el nombre ya está en el corpus; `(c)` = cortado por largo máximo.
(La pantalla **Laboratorio** muestra lo mismo pero con azar sin semilla, así que sus ejemplos cambian cada vez.)

| k | Contextos (nodos del ABB) | Altura del ABB | Copiados del corpus | Cortados / reinicios | Ejemplos generados |
|---|---|---|---|---|---|
| 1 | 26 | 10 | 0 de 200 (0 %) | 48 (24 %) / 81 | Rola, Scalbelvarcell (c), Cana, Cerbrquznoruza (c), Oruce, Steguclar |
| 2 | 198 | 21 | 1 de 200 (0,5 %) | 41 (20,5 %) / 49 | Rosadia, Vanegralmerbel (c), Cedrandelmara, Romedra |
| 3 | 568 | 32 | 51 de 200 (25,5 %) | 12 (6 %) / 4 | Rosa, Saleda, Tamaria, Bruma, Doria, Centesol |
| 4 | 1032 | 41 | 176 de 200 (88 %) | 2 (1 %) / 0 | Rosaleda\*, Piedralba\*, Cristalina\*, Encina\*, Magnolia\*, Ocaso\* |

**Interpretación.**
- **k = 1**: solo mira la letra anterior. Respeta qué letras suelen seguir a cuáles, pero no arma sílabas: aparecen grupos
  imposibles ("rbrqzn") y uno de cada cuatro nombres no termina y lo corta el largo máximo.
- **k = 2**: ya forma sílabas del español ("ce-dran-del-ma-ra") y casi nunca copia el corpus: es el más "creativo".
- **k = 3**: los nombres suenan a ciudades y son verosímiles (Tamaria, Centesol); copia uno de cada cuatro.
  **Es el k que usa el juego por defecto.**
- **k = 4**: con un corpus chico casi cada contexto de 4 letras tiene un único sucesor, así que el modelo **copia** el corpus (88 %).
- El tamaño de la tabla crece casi linealmente con k (cada letra agrega un contexto de cada largo 1..k).
- En las 800 generaciones el **retroceso de contexto nunca se activó** (0 retrocesos): queda como red de seguridad.

---|---|---|---|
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
- Ranking: `Puntaje` se ordena por puntos (desc.), luego aciertos (desc.), luego fase (desc.), luego nombre. Dos partidas con
  mismo nombre, puntos, aciertos y fase cuentan una vez. Si el ranking pasa de 10, se elimina el **máximo** del ABB (el peor puntaje).
- Grafo: un vértice repetido no se agrega; una arista repetida **actualiza** el peso; no se admiten bucles ni pesos ≤ 0.
- Trie: insertar una palabra que ya está no cambia nada.
- Markov: los sucesores se guardan **con repetición** (así elegir al azar respeta la frecuencia).

**Empates.**
- Si hay dos caminos mínimos con el mismo costo, cualquiera es correcto (se acierta si `litros ≤ nafta`). Para que haya una
  sola respuesta correcta, las alternativas que se ofrecen deben costar **estrictamente más** que el mínimo.
- Cola de prioridad: a igual distancia sale primero el que entró antes (FIFO).
- Inicio de la partida: el lugar desde el que se alcanzan más lugares (DFS); si empatan, el primero del archivo (la Plaza 25 de Mayo).

**Grafo en las decisiones del juego.** Solo se aceptan destinos **alcanzables** (DFS) y que ya aparecieron en el mapa. Si no
hay N caminos distintos (3, 6 o 12), se pide un destino más lejos. Si el auto queda en un lugar sin salida, la "grúa mágica" lo lleva al inicio. Al cargar, si el mapa **no tiene
ciclos** (detección con DFS de 3 colores) se avisa: habría lugares sin retorno.

**`instanceof`.** Solo aparece dentro de los `equals` (uso estándar). La lógica del juego no lo usa.

**`java.util.Iterator`.** Aparece solo en `ListaEnlazada.iterator()`: es la interfaz que exige `ListaBase` del kit para el for-each, no una colección. Fuera de eso, de `java.util` solo se usa `Random`.

---

## 6. Lista, Pila y Cola: función real y por qué esa estructura

Las tres implementan las interfaces del kit y pasan su verificador (`verificador.PruebaMisEstructuras`): Lista 36/36, Pila 23/23, Cola 22/22.

| TAD | Dónde | ¿Por qué esa y no otra? |
|---|---|---|
| **Lista** (`ListaEnlazada`) | Adyacencia del grafo, rutas, resultados de recorridos, sucesores de Markov, tokens, avisos, y las tiras de 6 cuadros de cada dirección del sprite del auto (`SpritesAuto`). | Tamaño variable y recorrido secuencial; agregar al final es O(1). |
| **Pila** (`PilaEnlazada`) | (1) Reconstruir el camino de Dijkstra/BFS: los predecesores se apilan desde el destino y salen en orden origen→destino. (2) In-orden **iterativo** del ABB del ranking. (3) Camino parcial del DFS aleatorio, con retroceso (desapilar = deshacer el último paso). | Hace falta invertir el orden / recordar "de dónde vengo" (LIFO). |
| **Cola** (`ColaEnlazada`) | (1) BFS del grafo. (2) Recorrido e inserción por niveles del árbol. (3) **Simulación del viaje**: los lugares que faltan se encolan y el auto los desencola al llegar a cada uno. (4) **Crecimiento del mapa**: BFS de varios orígenes que reparte los lugares nuevos en capas. | Se procesa en el orden de llegada (FIFO): primero los más cercanos en BFS, y los lugares del viaje en su orden. |
| **ColaPrioridad** | (1) Dijkstra. (2) Elegir, entre las rutas candidatas, las N−1 más baratas. | Hay que sacar siempre el de menor distancia acumulada / menor costo. |

---

## 7. Pruebas

`probar.bat` corre primero el **verificador del kit** (Lista 36/36, Pila 23/23, Cola 22/22, todo OK) y después `pruebas.PruebaEstructuras`: **90 comprobaciones, todas en verde**. Incluyen las pedidas: árbol vacío, árbol de
un nodo, grafo sin aristas, camino inexistente, Markov sin sucesores y trie sin coincidencias. También: los 4 recorridos,
reconstrucción del árbol desde pre-orden, los 3 casos de eliminación del ABB, Dijkstra con el ejemplo de la guía, detección
de ciclos, tokenización con coincidencia más larga, una ronda completa de juego, las fases (subgrafo inducido, capas del BFS,
3/6/12 rutas, árbol de 19 rondas, partida ganada de punta a punta con 750 puntos) y persistencia con archivo ausente, líneas
dañadas, copia `.bak` y árbol con forma incompleta.

Además se probaron **todos los pares origen–destino de cada fase**: fase 1, 30/30 con 3 rutas distintas; fase 2, 132/132 con 6;
fase 3, 870/870 con 12 (peor caso: 2 ms).

---

## 8. Integrantes

| Integrante | Paquetes que programó | Clases que puede explicar |
|---|---|---|
| A. ____________ | `arboles`, `tokens` | ArbolBinario, ArbolBinarioBusqueda, NodoBinario, Trie, Token, Normalizador |
| B. ____________ | `grafos`, `persistencia` | Grafo, Arista, ArchivoTexto y sus 4 subclases, Repositorio |
| C. ____________ | `markov`, `tokens` | ModeloMarkov, EntradaMarkov, ResultadoGeneracion, InterpreteDestino |
| D. ____________ | `juego.reglas`, `juego.pantallas`, `estructuras` | ListaEnlazada, PilaEnlazada, ColaEnlazada, ColaPrioridad, Partida, generadores de ruta, EscenaJuego y escenas |
