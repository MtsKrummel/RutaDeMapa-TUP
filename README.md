<img width="1672" height="941" alt="El Peor GPS del Mundo" src="https://github.com/user-attachments/assets/23a30a02-f372-4643-a775-a979a09170df" />

# El Peor GPS del Mundo — Game Jam Java II

Juego 2D en Java (solo librería estándar, Java 11+) construido sobre el **kit de la cátedra**
([jmgoya/Game-Java](https://github.com/jmgoya/Game-Java)). El jugador maneja un Ford Falcon por Resistencia, Chaco,
**escribe** a qué lugar quiere ir, el GPS le ofrece varias rutas y carga **la nafta justa para la más corta**. Si elige mal, se
queda sin nafta y pierde una vida. Si acierta, **el mapa crece**: aparecen lugares nuevos y se duplican las rutas.

## Compilar, jugar y probar

| Windows | Linux / macOS |
|---|---|
| `compilar.bat` (compila kit + juego en `out/`) | `sh compilar.sh` |
| `ejecutar.bat` (o `ejecutar.bat paquete.Clase`, ej. `demo.Main`) | `sh ejecutar.sh` |
| `probar.bat` (verificador del kit + 90 comprobaciones propias) | `sh probar.sh` |

Siempre ejecutar desde esta carpeta (el juego lee y escribe en `datos/`).
Para regenerar los datos iniciales: `ejecutar.bat persistencia.CrearDatosIniciales`.

> El `compilar.bat` del kit original falla si la ruta tiene espacios (usa `dir /s /b` sin comillas); el de este
> proyecto compila con rutas relativas y `--release 11`.

## Controles

- **Menú:** Enter jugar · R ranking · M laboratorio de Markov · Esc salir.
- **Destino:** escribir (ej.: `llevame a la catedral`) · **→ (flecha derecha)** autocompleta · Enter confirma · click en un lugar.
- **Rutas:** la letra de la ruta (A, B, C… hasta L) o 1-9 · ↑ ↓ para resaltar y Enter para elegir · click · P pista (tacha un tercio de las rutas, −30 puntos).
- **Resultado y expansión:** Enter continúa (o saltea la animación) · Esc vuelve al menú.

## Un solo mapa que crece

Hay **un solo mapa** (`datos/mapa.txt`, 30 lugares). Cada lugar dice en qué **fase** aparece. La partida arranca viendo solo el
Microcentro; cada acierto agranda la ciudad con una animación (la cámara se aleja y los lugares nuevos aparecen por capas de un BFS).

| Fase | Se ve | Lugares | Rutas para elegir | Tiempo | Puntos |
|---|---|---|---|---|---|
| 1 | Microcentro (alrededor de la Plaza 25 de Mayo) | 6 | 3 | 30 s | x1 |
| 2 | Resistencia (centro y alrededores) | 12 | 6 | 20 s | x2 |
| 3 | Gran Resistencia (de Puerto Vilelas al Aeropuerto) — la última | 30 | 12 | 10 s | x3 |

- **Acertar** → hijo derecho del árbol de campaña: el mapa pasa a la fase siguiente. Acertar en la fase 3 gana la partida.
- **Fallar o quedarse sin tiempo** → hijo izquierdo: se pierde una vida y se juega una ronda de revancha **en la misma fase**.
- **3 vidas.** La campaña tiene 19 rondas posibles; cada partida es un camino de la raíz a una hoja (3 a 5 rondas).

Los nombres son lugares reales de Resistencia y alrededores; las posiciones son aproximadas (no están a escala).

## Sprites del auto

El jugador maneja un **Ford Falcon verde** en pixel art: 4 direcciones × 6 cuadros, en
`recursos/sprites/ford_falcon_verde/` (nombres `falcon_verde_<direccion>_<cuadro>.png`).
Se cargan con `javax.swing.ImageIcon` en `juego.pantallas.SpritesAuto`; si falta alguno, el menú lo avisa y se dibuja un
auto simple. Se regeneran con `python herramientas/generar_sprites_falcon.py`.

> Para la entrega, comprimir también la carpeta `recursos/` (además de `src/` y `datos/`).

## Paquetes

| Paquete | Origen | Contenido |
|---|---|---|
| `motor`, `contratos`, `ui`, `entidades`, `fisica`, `provisorio`, `demo` | **Kit** (sin modificar) | Ventana, bucle, escenas, entrada, temporizador, texto |
| `verificador` | **Kit** | Solo se completó `PruebaMisEstructuras` con nuestras clases (lo permite el kit) |
| `estructuras` | **Kit** (interfaces `Lista`, `Pila`, `Cola`, `ListaBase`) + **propio** | `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada`, `ColaPrioridad`, `Iterador` |
| `arboles` | propio | `ArbolBinario<T>`, `ArbolBinarioBusqueda<T>`, `NodoBinario` |
| `tokens` | propio | `Trie`, `Token`, `Normalizador` |
| `grafos` | propio | `Grafo<T>` (dirigido, ponderado, lista de adyacencia), `Arista<T>` |
| `markov` | propio | `ModeloMarkov` (orden k), `EntradaMarkov`, `ResultadoGeneracion` |
| `juego.reglas` | propio | `Partida`, `Barrio`, `Etapa`, `Expansion`, `Ruta`, `Puntaje`, `Ranking`, `InterpreteDestino`, `GeneradorRuta` + `GeneradorRutaBase` + 5 estrategias, excepciones |
| `persistencia` | propio | `ArchivoTexto<D>` (abstracta) + 4 archivos, `Repositorio`, `CrearDatosIniciales` |
| `juego.pantallas` | propio | `EscenaJuego` (adaptador al motor del kit), 5 escenas, `DatosJuego`, `Boton`, `Pincel`, `Paleta` |
| `pruebas` | propio | `PruebaEstructuras` |

### Único cambio al kit: interfaz `estructuras.Lista`

El kit publicado **no compila**: `ListaBase` hace `@Override` de `contiene`, `quitar` e `iterator`, y `motor.Mundo` recorre una
`Lista` con for-each, pero la interfaz `Lista` no declara esos métodos. Se agregaron solo `extends Iterable<T>`,
`boolean contiene(T)` y `boolean quitar(T)` (está comentado en el archivo). **Consultarlo con el docente** por si publica
una versión corregida.

Documentación: [docs/INFORME_TECNICO.md](docs/INFORME_TECNICO.md) · [docs/DIAGRAMA_CLASES.md](docs/DIAGRAMA_CLASES.md) ·
[docs/ACTA_CONTRATO.md](docs/ACTA_CONTRATO.md) · [docs/Presentacion-juego/](docs/Presentacion-juego/)
