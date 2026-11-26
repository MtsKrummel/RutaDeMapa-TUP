# El Peor GPS del Mundo — Game Jam Java II

Juego 2D en Java (solo librería estándar, Java 11+) construido sobre el **kit de la cátedra**
([jmgoya/Game-Java](https://github.com/jmgoya/Game-Java)). El jugador elige una de **tres ciudades** (lugares reales de
Resistencia, Chaco), **escribe** a qué lugar quiere ir, el GPS le ofrece **3 rutas** y carga **la nafta justa para la más corta**. Si elige mal, se queda sin nafta.

## Compilar, jugar y probar

| Windows | Linux / macOS |
|---|---|
| `compilar.bat` (compila kit + juego en `out/`) | `sh compilar.sh` |
| `ejecutar.bat` (o `ejecutar.bat paquete.Clase`, ej. `demo.Main`) | `sh ejecutar.sh` |
| `probar.bat` (verificador del kit + 79 comprobaciones propias) | `sh probar.sh` |

Siempre ejecutar desde esta carpeta (el juego lee y escribe en `datos/`).
Para regenerar los datos iniciales: `ejecutar.bat persistencia.CrearDatosIniciales`.

> El `compilar.bat` del kit original falla si la ruta tiene espacios (usa `dir /s /b` sin comillas); el de este
> proyecto compila con rutas relativas y `--release 11`.

## Controles

- **Menú:** 1 / 2 / 3 eligen el nivel · Enter jugar · R ranking · M laboratorio de Markov · Esc salir.
- **Destino:** escribir (ej.: `llevame a la catedral`) · **→ (flecha derecha)** autocompleta · Enter confirma · click en un lugar.
- **Rutas:** 1, 2, 3 o click · P pista (descarta una ruta, −30 puntos).
- **Resultado:** Enter continúa · Esc vuelve al menú.

## Niveles

| Nivel | Ciudad | Lugares | Archivo | Puntos |
|---|---|---|---|---|
| 1 | Microcentro (alrededor de la Plaza 25 de Mayo) | 6 | `datos/mapa_chica.txt` | x1 |
| 2 | Resistencia (centro y alrededores) | 12 | `datos/mapa_mediana.txt` | x2 |
| 3 | Gran Resistencia (de Puerto Vilelas al Aeropuerto) | 30 | `datos/mapa_enorme.txt` | x3 |

Los nombres son lugares reales de Resistencia y alrededores; las posiciones son aproximadas (no están a escala).

## Sprites del auto

El jugador maneja un **Ford Falcon verde** en pixel art: 4 direcciones × 6 cuadros, en
`recursos/sprites/ford_falcon_verde/` (nombres `falcon_verde_<direccion>_<cuadro>.png`, ver el `LEEME.md` de esa carpeta).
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
| `juego.reglas` | propio | `Partida`, `Barrio`, `Etapa`, `Ruta`, `Puntaje`, `Ranking`, `InterpreteDestino`, `GeneradorRuta` + `GeneradorRutaBase` + 4 estrategias, excepciones |
| `persistencia` | propio | `ArchivoTexto<D>` (abstracta) + 4 archivos, `Repositorio`, `CrearDatosIniciales` |
| `juego.pantallas` | propio | `EscenaJuego` (adaptador al motor del kit), 5 escenas, `DatosJuego`, `Boton`, `Pincel`, `Paleta` |
| `pruebas` | propio | `PruebaEstructuras` |

### Único cambio al kit: interfaz `estructuras.Lista`

El kit publicado **no compila**: `ListaBase` hace `@Override` de `contiene`, `quitar` e `iterator`, y `motor.Mundo` recorre una
`Lista` con for-each, pero la interfaz `Lista` no declara esos métodos. Se agregaron solo `extends Iterable<T>`,
`boolean contiene(T)` y `boolean quitar(T)` (está comentado en el archivo). **Consultarlo con el docente** por si publica
una versión corregida.

Documentación: [docs/INFORME_TECNICO.md](docs/INFORME_TECNICO.md) · [docs/DIAGRAMA_CLASES.md](docs/DIAGRAMA_CLASES.md) ·
[docs/ACTA_CONTRATO.md](docs/ACTA_CONTRATO.md) · [docs/GUIA_PASO_A_PASO.md](docs/GUIA_PASO_A_PASO.md)
