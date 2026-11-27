# Guía paso a paso — de la idea al proyecto final

Esta guía cuenta **en qué orden se construyó** "El Peor GPS del Mundo" y qué hay que entender en cada paso para poder
defenderlo. Cada paso dice qué archivos toca y cómo comprobar que quedó bien.

---

## Paso 0 — Entender qué se pide (antes de programar)

El enunciado no evalúa "un juego lindo": evalúa que **árbol, grafo, Markov y trie decidan algo del juego**, que haya
**persistencia real** y que **no se use** `java.util` (salvo `Random`), `java.nio` ni serialización.
65 de los 100 puntos son estructuras + persistencia. Regla de oro: *si el juego funcionaría sin esa estructura, no suma*.

Checklist del enunciado → dónde se cumple:

| Requisito | Dónde |
|---|---|
| Árbol binario genérico + 4 recorridos que devuelven Lista | `arboles/ArbolBinario.java` |
| ABB genérico con eliminación + in-orden iterativo con Pila | `arboles/ArbolBinarioBusqueda.java` |
| Trie con exacta, prefijo y coincidencia más larga | `tokens/Trie.java` |
| Grafo dirigido ponderado con lista de adyacencia | `grafos/Grafo.java` |
| BFS (Cola), DFS (recursivo), Dijkstra (prioridad propia), ciclos | `grafos/Grafo.java` + `estructuras/ColaPrioridad.java` |
| Markov orden k parametrizable, entrenado desde archivo, visible | `markov/ModeloMarkov.java` + pantalla Laboratorio + HUD |
| 4 archivos, árbol reconstruido, ausentes/dañados, `.bak` | `persistencia/*` |
| Clase abstracta + interfaz con 2+ implementaciones | `ArchivoTexto`, `GeneradorRutaBase`, `GeneradorRuta` |
| equals/hashCode, excepciones propias | `Barrio`, `Ruta`, `Puntaje`, `Etapa` · `JuegoException` y derivadas |
| 3+ escenas | Menú, Partida, Fin (+ Ranking y Laboratorio) |
| PruebaEstructuras con 15+ comprobaciones | `pruebas/PruebaEstructuras.java` (90) |

---

## Paso 1 — Diseño del juego (día 1, todo el equipo)

### 1.1 La mecánica central
1. El auto está en un barrio. El jugador **escribe** a dónde quiere ir.
2. El juego calcula **N rutas distintas**: la más corta (Dijkstra) y N−1 trampas creíbles (N = 3, 6 o 12 según la fase).
3. Carga **la nafta justa** para la más corta. El jugador tiene 30, 20 o 10 segundos para elegir.
4. Si elige otra ruta, el auto se queda sin nafta a mitad de camino (se ve la animación) y pierde una vida.
5. Acertar o fallar define la ronda siguiente en un **árbol de campaña**: acertar agranda el mapa (fase 1 → 2 → 3),
   fallar repite la fase. Hay un solo mapa de 30 lugares; cada lugar sabe en qué fase aparece.

### 1.2 Asignar a cada estructura una decisión del juego
Preguntarse para cada una: *¿qué pasaría si la saco?*

| Estructura | Decisión | Si la saco... |
|---|---|---|
| Grafo | Mapa, rutas, nafta, barrios alcanzables | no hay juego |
| Árbol binario | Ronda siguiente (fase, tiempo, niebla, multiplicador) | no hay progresión |
| ABB | Ranking ordenado / tabla de Markov | no hay ranking |
| Trie | Entender el destino escrito | no se puede elegir destino |
| Markov | Nombres de las rutas | se pierde la "magia" visible |

### 1.3 Diseñar los archivos (formato de una línea)
Escribir un ejemplo de línea de cada archivo **antes** de programar (ver `ACTA_CONTRATO.md`). Para el árbol,
decidir pre-orden con `#` para hijos vacíos: es lo que permite reconstruir la forma.

### 1.4 Paquetes y dependencias
Dibujar el diagrama de paquetes (ver `DIAGRAMA_CLASES.md`). Regla: las flechas solo bajan
(`pantallas → reglas → estructuras de datos → estructuras`). `reglas` no puede importar `persistencia` ni `pantallas`.

### 1.5 Acta de contrato
Completar y firmar `ACTA_CONTRATO.md` y mandarla al docente.
**Comprobación del día 1:** menú → partida → fin navegables y un dato que se guarda y se vuelve a cargar (el ranking).

---

## Paso 2 — TADs lineales (día 1–2, rol D)

El kit trae las **interfaces** `estructuras.Lista<T>`, `Pila<T>`, `Cola<T>` y la clase `ListaBase<T>`: no se tocan.
Nosotros escribimos las **implementaciones**: `ListaEnlazada.java`, `PilaEnlazada.java`, `ColaEnlazada.java`
(+ `ColaPrioridad.java`, `Iterador.java`, `EstructuraVaciaException.java`).

1. **`ListaEnlazada<T> extends ListaBase<T>`** con `primero`, `ultimo` y `tamanio` → `agregar` en O(1).
   Implementa `agregar`, `insertar`, `obtener`, `eliminar(int)`, `tamanio`, `vaciar`.
2. Redefinir `iterator()` (y `indiceDe`) para seguir los enlaces: el de `ListaBase` usa `obtener(i)` y en una lista
   enlazada eso hace O(n²) cada for-each.
3. **`PilaEnlazada<T> implements Pila<T>`** (tope) y **`ColaEnlazada<T> implements Cola<T>`** (frente y fin): todo O(1).
   Vacías lanzan `EstructuraVaciaException` (es `RuntimeException`, lo que pide el verificador).
4. **ColaPrioridad**: lista ordenada por prioridad (insertar O(n), sacar mínimo O(1)). La necesita Dijkstra.
5. `equals`/`hashCode` en `ListaEnlazada` (para comparar rutas).
6. Completar `verificador/PruebaMisEstructuras.java` (el único archivo del kit que se edita) con nuestras tres clases.

Comprobar: `probar.bat` → el **verificador del kit** tiene que decir `OK` en Lista, Pila y Cola, y las secciones
`[Lista]` y `[Pila y Cola]` de nuestras pruebas en verde.

> **Ojo:** el kit publicado no compilaba porque a la interfaz `Lista` le faltaban `contiene`, `quitar` y
> `extends Iterable<T>` (los usan `ListaBase` y `motor.Mundo`). Se agregaron esas tres líneas y nada más; consultarlo con el docente.

---

## Paso 3 — Árboles (día 2–3, rol A)

Archivos: `arboles/NodoBinario.java`, `ArbolBinario.java`, `ArbolBinarioBusqueda.java`.

1. Partir del Paso 1 de la Guía Nº 4, pero:
   - genérico `<T>`;
   - cada recorrido **devuelve `Lista<T>`** en vez de imprimir (método público + método privado recursivo que recibe la lista);
   - `insertar` y `porNiveles` usan **nuestra** `Cola`.
2. `altura`, `cantidadNodos`, `cantidadHojas` recursivos, con el **caso base explícito** `if (nodo == null) return 0;`.
3. `preOrdenConNulos()` y `desdePreOrden(lista)` para guardar/reconstruir (ver informe, sección 2).
4. ABB genérico `T extends Comparable<T>`: `insertar`, `buscar` (devuelve el elemento guardado), y **`eliminar`** con los
   3 casos (hoja, un hijo, dos hijos → sucesor in-orden).
5. `inOrdenIterativo()` con **nuestra** `Pila`.

Comprobar: `[Árbol binario genérico]` y `[Árbol binario de búsqueda]` en las pruebas.

---

## Paso 4 — Markov (día 3, rol C)

Archivos: `markov/EntradaMarkov.java`, `ResultadoGeneracion.java`, `ModeloMarkov.java`, `datos/corpus_ciudades.txt`.

1. Armar el corpus: un nombre inventado de ciudad por línea (70 aprox.).
2. `EntradaMarkov` = contexto + `Lista<Character>` de sucesores (con repetidos → la frecuencia sale sola). Es `Comparable`
   por contexto para vivir en el **ABB** del paso 3.
3. Entrenar: cada nombre se marca `"^^^nombre$"` y por cada letra se suma el sucesor a los contextos de largo 1..k.
4. Generar con **control de calidad** (retroceso, fin forzado, reinicio, corte, respaldo) y devolver los avisos.
5. Mostrarlo en pantalla: un nombre de ruta de muestra en el menú, los nombres de las rutas en la partida y la
   **pantalla Laboratorio** con k = 1..4 lado a lado.

Comprobar: `[Modelo de Markov]` en las pruebas y tecla **M** en el menú.

---

## Paso 5 — Grafo (día 4, rol B)

Archivos: `grafos/Arista.java`, `grafos/Grafo.java`.

1. Vértices en una `Lista`; cada vértice tiene su `Lista` de enlaces salientes (**lista de adyacencia**).
2. `agregarArista` **dirigida** (calles de mano única). Una calle doble mano = 2 aristas.
3. **BFS** con `Cola` + vector de predecesores → `caminoMenosAristas`.
4. **DFS** recursivo con `visitado[]` → `dfs`, `esAlcanzable`.
5. **Dijkstra** con `ColaPrioridad`; el camino se reconstruye con una **Pila** (predecesores al revés).
6. **DFS aleatorio con retroceso** (`caminoAleatorio`) para rutas de desvío.
7. **Detección de ciclos** (DFS con 3 colores).
   Los arreglos `visitado[]`, `previo[]`, `distancia[]` están permitidos porque viven **dentro** del TAD.

Comprobar: `[Grafo dirigido y ponderado]`. El ejemplo de la guía (0→4 = 7) tiene que dar igual.

---

## Paso 6 — Trie y tokenización (día 4, roles A y C)

Archivos: `tokens/Trie.java`, `Token.java`, `Normalizador.java`, `juego/reglas/InterpreteDestino.java`.

1. Trie de caracteres; los hijos de cada nodo en una `Lista` propia.
2. `contiene` (exacta), `conPrefijo` (autocompletar), `tokenizar` (**coincidencia más larga**, respetando espacios).
3. `Normalizador`: minúsculas y sin tildes ("Estación" = "estacion").
4. `InterpreteDestino`: vocabulario = nombres de los lugares visibles + palabras de comando ("quiero", "ir", "al", "llevame"...).
   El destino es el **último token reconocido que sea un lugar del mapa**.

Comprobar: `[Trie y tokenización]` y, en el juego, escribir `llevame al fogon de` + flecha →.

---

## Paso 7 — Reglas del juego (día 4–5, rol D)

Archivos en `juego/reglas/`.

1. Clases de dominio con **atributos `private` y validación** en constructor y setters: `Barrio`, `Etapa`, `Puntaje`, `Ruta`.
2. `equals`/`hashCode`: `Barrio` (por nombre normalizado), `Ruta` (por secuencia de barrios), `Puntaje`, `Etapa`.
3. **Interfaz `GeneradorRuta`** + **abstracta `GeneradorRutaBase`** (Template Method) + 5 estrategias:
   `RutaMasCorta` (Dijkstra), `RutaMenosCalles` (BFS), `RutaConParada` (2 Dijkstra), `RutaDesvio` y `RutaAleatoria` (DFS aleatorio).
4. `Partida`: posición (vértice del grafo), etapa (nodo del árbol) y fase. Muestra el **subgrafo** de la fase
   (`Grafo.subgrafo`). `prepararRonda` arma N rutas **distintas** y con costo **mayor** que la óptima (se queda con las más
   baratas usando la `ColaPrioridad`); `elegirRuta` decide si alcanzó la nafta; `avanzarEtapa` baja por el árbol y, si cambia
   de fase, calcula la `Expansion` (BFS por capas de los lugares nuevos).
5. Excepciones propias: `JuegoException` → `DestinoInvalidoException`, `RutaInexistenteException`.
6. `Ranking` sobre el ABB (se elimina el peor al pasar de 10).

Comprobar: `[Reglas del juego]` (incluye una ronda completa sin ventana).

---

## Paso 8 — Persistencia (día 5, rol B)

Archivos en `persistencia/`.

1. **`ArchivoTexto<D>` abstracta** con `cargar()` y `guardar()`:
   - `try (BufferedReader ...)` y `try (BufferedWriter ...)` → **try-with-resources**;
   - archivo ausente → datos iniciales + aviso + se recrea;
   - línea dañada → aviso con número de línea y se sigue;
   - `guardar` hace **copia `.bak`** antes de sobrescribir.
2. Una subclase por archivo con su formato: `ArchivoMapa`, `ArchivoCampania` (pre-orden), `ArchivoRanking`, `ArchivoCorpus`.
3. `Repositorio` junta los 4 y sus avisos (se muestran en el menú).
4. `CrearDatosIniciales` regenera la carpeta `datos/`.

Comprobar: `[Persistencia]` en las pruebas, y a mano: borrar `datos/ranking.txt`, romper una línea de `datos/mapa.txt`
(ej. `A;Plaza 25 de Mayo;Narnia;3`) y abrir el juego → el menú muestra los avisos y se puede jugar igual.

---

## Paso 9 — Motor y pantallas (día 1 esqueleto, días 5–6 completas, rol D)

Archivos: `juego/pantallas/*` y `juego/Main.java`. El motor es el del **kit** (`motor.Ventana`, `Motor`, `Escena`,
`Entrada`, `Temporizador`) y **no se modifica**.

1. `Main`: `Ventana.abrir("El Peor GPS del Mundo", 1000, 700, new MenuEscena(new DatosJuego()))`.
2. **`EscenaJuego`** (abstracta, extiende `motor.Escena`): el kit trabaja por consulta (en cada paso se pregunta
   `getEntrada().fuePresionada(tecla)`), y nuestras escenas reaccionan a eventos. Esta clase traduce una sola vez:
   letras A–Z, dígitos y espacio → `caracterEscrito(c)`; Enter, Esc, Backspace, flechas → `teclaPresionada(codigo)`;
   `huboClick()` → `click(x, y)`. Después llama a `actualizarEscena(dt)`. Usa el `Temporizador` del kit para el cursor.
   Tab no llega (Swing lo usa para el foco), por eso se autocompleta con la flecha →.
3. Cambiar de escena: `getContexto().irA(nuevaEscena)`; salir: `getContexto().salir()`.
4. `MenuEscena` → `PartidaEscena` → `FinEscena` → `RankingEscena`; y `LaboratorioEscena` desde el menú.
   `DatosJuego` guarda lo cargado de los archivos (no se llama `Contexto` para no confundirla con `motor.Contexto`).
5. `PartidaEscena` dibuja **el grafo** (nodos, aristas con flecha, litros; bonus del enunciado) y tiene 5 momentos
   (`enum Momento`): destino (trie), rutas (cuenta regresiva), viaje (**Cola** de lugares pendientes), resultado y
   expansión (el mapa crece por capas).
6. `FinEscena` dibuja **el árbol de campaña** con el camino recorrido.

Comprobar: `ejecutar.bat` y jugar una partida completa.

---

## Paso 10 — Pruebas, informe y diagrama (día 6: congelamiento de código)

1. `probar.bat` → el verificador del kit dice `OK` tres veces y nuestras pruebas `90 pasaron, 0 fallaron`.
2. Completar los nombres en `docs/INFORME_TECNICO.md` (sección 8) y revisar que todos entiendan el Big-O (sección 3).
3. Exportar `docs/DIAGRAMA_CLASES.md` a imagen en <https://mermaid.live>.
4. Pasar el informe a Word/PDF si el docente lo pide así (máximo 6 páginas).
5. **Compilar de cero** en otra PC o carpeta: `compilar.bat` → `ejecutar.bat`.
6. Buscar prohibidos en NUESTRO código (no debe aparecer nada salvo `Random`, y `Iterator` en `ListaEnlazada`,
   que es la interfaz que exige `ListaBase` del kit, no una colección):
   ```powershell
   Select-String -Path src\arboles\*.java, src\grafos\*.java, src\markov\*.java, src\tokens\*.java, src\persistencia\*.java, src\juego\*\*.java -Pattern "import java.util" | Where-Object { $_.Line -notmatch "Random" }
   ```

---

## Paso 11 — Entrega (día 7)

1. Regenerar datos limpios y después borrar `out/` y los `.bak` de `datos/`:
   ```powershell
   .\ejecutar.bat persistencia.CrearDatosIniciales
   Remove-Item -Recurse out, datos\*.bak
   ```
2. Comprimir **con el nombre del equipo**: `src/`, `datos/`, `recursos/` (sprites del auto), `compilar.bat`, `compilar.sh`, `ejecutar.*`, `probar.*`, `docs/`, `README.md`:
   ```powershell
   Compress-Archive -Path src, datos, recursos, herramientas, docs, *.bat, *.sh, README.md -DestinationPath NombreDelEquipo.zip
   ```

---

## Paso 12 — Guion de la demo (5 minutos) y defensa

1. `compilar.bat` en vivo (compila de cero).
2. Menú: mostrar el nombre de ruta de muestra generado por Markov. Tecla **M**: comparar k = 1..4.
3. Jugar: escribir `quiero ir al fogon de` → **flecha →** → Enter. Señalar los **tokens** en el panel.
4. Elegir una ruta incorrecta a propósito → el auto se queda **sin nafta** → la verde es la de Dijkstra.
5. Terminar y guardar el puntaje → ranking (ABB).
6. **Cerrar y volver a abrir**: el ranking sigue.
7. Dejar que el docente **borre o edite** un archivo → abrir → mostrar el aviso en el menú y que se juega igual.

**Preguntas probables y respuesta corta**

- *¿Caso base de `inOrden`?* `nodo == null` → return. Sin él, `NullPointerException` al llegar a una hoja.
- *¿Altura del ABB en el peor caso?* n (claves en orden → lista). Buscar cuesta O(n). Lo evita un árbol balanceado (AVL / rojinegro).
- *¿Por qué lista de adyacencia?* Mapa disperso: O(V+E) de memoria y vecinos en O(grado).
- *¿Markov sin sucesores?* Retrocede de contexto; si no alcanza, fin forzado; si quedó corto, reinicia; todo se avisa.
- *¿Costo de tokenizar n caracteres?* O(n·Lmax·σ) peor caso; en la práctica ≈ n pasos (se muestra en pantalla).
- *¿Archivo inexistente o línea rota?* Datos iniciales / se ignora la línea, aviso en el menú. Mostrarlo.
- *¿Por qué `ArchivoMapa` está en persistencia y no en reglas?* Porque sabe de archivos y formatos; las reglas solo usan el grafo ya armado y así se pueden probar sin disco.
