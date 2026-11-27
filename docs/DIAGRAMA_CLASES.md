# Diagrama de clases — El Peor GPS del Mundo

> Se ve como dibujo en VS Code (extensión *Markdown Preview Mermaid Support*), en GitHub o pegándolo en <https://mermaid.live>.
> Para el entregable: exportarlo como PNG/PDF desde mermaid.live.

## 1. Dependencias entre paquetes (sin ciclos)

```mermaid
flowchart TB
    Main[juego.Main] --> pantallas[juego.pantallas]
    pantallas --> motor[motor del kit]
    motor --> contratos[contratos del kit]
    pantallas --> persistencia
    pantallas --> reglas[juego.reglas]
    persistencia --> reglas
    persistencia --> arboles
    persistencia --> grafos
    reglas --> grafos
    reglas --> arboles
    reglas --> markov
    reglas --> tokens
    markov --> arboles
    tokens --> estructuras
    grafos --> estructuras
    arboles --> estructuras
    markov --> estructuras
    pruebas --> reglas
    pruebas --> persistencia
```

`estructuras` no depende de nadie. `juego.reglas` **no** conoce ni a las pantallas ni a los archivos:
por eso `Partida` se puede probar sin ventana (lo hace `PruebaEstructuras`).

## 2. Clases principales

```mermaid
classDiagram
    direction LR

    class Lista~T~ { <<interface kit>> +agregar(T) +insertar(int,T) +obtener(int) T +eliminar(int) T +quitar(T) +contiene(T) }
    class ListaBase~T~ { <<abstract kit>> +estaVacia() +indiceDe(T) +iterator() }
    class ListaEnlazada~T~ { -Nodo primero, ultimo +agregarAlInicio(T) +copia() +mezclar(Random) +iterador() }
    class Pila~T~ { <<interface kit>> +apilar(T) +desapilar() T +tope() T }
    class PilaEnlazada~T~
    class Cola~T~ { <<interface kit>> +encolar(T) +desencolar() T +frente() T }
    class ColaEnlazada~T~
    class ColaPrioridad~T~ { +insertar(T, double) +extraerMinimo() T }
    class Iterador~T~ { <<interface>> +hayMas() bool +siguiente() T }

    class NodoBinario~T~ { +getDato() +getIzquierdo() +getDerecho() +esHoja() }
    class ArbolBinario~T~ {
      +insertar(T) +buscar(T) +altura() +cantidadNodos() +cantidadHojas()
      +preOrden() +inOrden() +postOrden() +porNiveles() Lista~T~
      +preOrdenConNulos() Lista~T~ +desdePreOrden(Lista~T~)$
    }
    class ArbolBinarioBusqueda~T extends Comparable~ {
      +insertar(T) bool +buscar(T) T +eliminar(T) bool
      +minimo() +maximo() +inOrdenIterativo() Lista~T~
    }
    class Trie { +insertar(String) +contiene(String) +conPrefijo(String) +tokenizar(String) Lista~Token~ }
    class Grafo~T~ {
      +agregarVertice(T) +agregarArista(T,T,double)
      +bfs(T) +dfs(T) +esAlcanzable(T,T)
      +caminoMinimo(T,T) +caminoMenosAristas(T,T) +caminoAleatorio(...)
      +tieneCiclo() bool +costo(Lista~T~) double
    }
    class Arista~T~ { -origen -destino -peso }
    class ModeloMarkov { -orden k +entrenar(Lista~String~) +generar(Random) ResultadoGeneracion }
    class EntradaMarkov { -contexto -sucesores: Lista~Character~ }

    class GeneradorRuta { <<interface>> +generar(mapa, origen, destino, azar) Ruta }
    class GeneradorRutaBase { <<abstract>> +generar() final #buscarCamino()* }
    class RutaMasCorta
    class RutaMenosCalles
    class RutaConParada
    class RutaDesvio
    class RutaAleatoria
    class Partida {
      -mapaCompleto: Grafo~Barrio~ -mapa: Grafo~Barrio~ -fase
      -nodoActual: NodoBinario~Etapa~ -posicion: Barrio -vidas
      +prepararRonda(Barrio) +elegirRuta(int,double) ResultadoRonda +avanzarEtapa() +getUltimaExpansion()
    }
    class Expansion { +calcular(nuevo, viejos)$ +capaDe(Barrio) +getCapa(int) }
    class InterpreteDestino { +interpretar(String) Barrio +sugerencias(String,int) +autocompletar(String) }
    class Barrio { -fase  equals/hashCode por nombre normalizado }
    class Etapa { -fase -segundos -multiplicador -niebla +getCantidadRutas() }
    class Ruta
    class Puntaje { Comparable }
    class Ranking { +agregar(Puntaje) +mejores() Lista~Puntaje~ }

    class ArchivoTexto~D~ { <<abstract>> +cargar() D +guardar(D) #procesarLinea()* #aLineas()* #datosIniciales()* }
    class ArchivoMapa
    class ArchivoCampania
    class ArchivoRanking
    class ArchivoCorpus
    class Repositorio

    class Escena { <<abstract kit>> +actualizar(dt)* +dibujar(g)* +alEntrar() #getContexto() #getEntrada() }
    class EscenaJuego { <<abstract>> +actualizar(dt) final #actualizarEscena(dt)* +teclaPresionada() +caracterEscrito() +click() }
    class DatosJuego
    class MenuEscena
    class PartidaEscena
    class FinEscena
    class RankingEscena
    class LaboratorioEscena

    Lista <|.. ListaBase
    ListaBase <|-- ListaEnlazada
    Pila <|.. PilaEnlazada
    Cola <|.. ColaEnlazada
    ListaEnlazada ..> Iterador
    ArbolBinario o-- NodoBinario
    ArbolBinarioBusqueda o-- NodoBinario
    ArbolBinario ..> ColaEnlazada : por niveles
    ArbolBinarioBusqueda ..> PilaEnlazada : in-orden iterativo
    Grafo o-- Arista
    Grafo ..> ColaEnlazada : BFS
    Grafo ..> PilaEnlazada : reconstruir camino
    Grafo ..> ColaPrioridad : Dijkstra
    ModeloMarkov o-- ArbolBinarioBusqueda : tabla
    ArbolBinarioBusqueda o-- EntradaMarkov

    GeneradorRuta <|.. GeneradorRutaBase
    GeneradorRutaBase <|-- RutaMasCorta
    GeneradorRutaBase <|-- RutaMenosCalles
    GeneradorRutaBase <|-- RutaConParada
    GeneradorRutaBase <|-- RutaDesvio
    GeneradorRutaBase <|-- RutaAleatoria
    Partida o-- GeneradorRuta : 1 óptimo + 4 alternativos
    Partida --> Grafo : mapa completo y subgrafo visible
    Partida --> Expansion : cómo creció
    Expansion ..> ColaEnlazada : BFS por capas
    Partida ..> ColaPrioridad : elige las rutas más baratas
    Partida --> ArbolBinario : campaña de Etapa
    Partida --> ModeloMarkov : nombres
    Partida *-- InterpreteDestino
    InterpreteDestino *-- Trie
    Ranking *-- ArbolBinarioBusqueda : de Puntaje

    ArchivoTexto <|-- ArchivoMapa
    ArchivoTexto <|-- ArchivoCampania
    ArchivoTexto <|-- ArchivoRanking
    ArchivoTexto <|-- ArchivoCorpus
    Repositorio *-- ArchivoMapa
    Repositorio *-- ArchivoCampania
    Repositorio *-- ArchivoRanking
    Repositorio *-- ArchivoCorpus

    EscenaJuego <|-- MenuEscena
    EscenaJuego <|-- PartidaEscena
    EscenaJuego <|-- FinEscena
    EscenaJuego <|-- RankingEscena
    EscenaJuego <|-- LaboratorioEscena
    Escena <|-- EscenaJuego
    PartidaEscena --> Partida
    MenuEscena --> DatosJuego
    DatosJuego --> Repositorio
```

## 3. Jerarquías propias (requisito 3.6)

| Tipo | Implementaciones | Polimorfismo real |
|---|---|---|
| Interfaz `GeneradorRuta` | `RutaMasCorta`, `RutaMenosCalles`, `RutaConParada`, `RutaDesvio`, `RutaAleatoria` | `Partida` recorre una `Lista<GeneradorRuta>` mezclada (más la óptima y la al azar) y llama `generar()` sin saber cuál es cuál. |
| Abstracta `GeneradorRutaBase` | las cinco de arriba | Template Method: `generar()` es `final`; cada una solo redefine `buscarCamino()`. |
| Abstracta `ArchivoTexto<D>` | `ArchivoMapa`, `ArchivoCampania`, `ArchivoRanking`, `ArchivoCorpus` | `cargar()`/`guardar()` comunes (try-with-resources, `.bak`, líneas dañadas); cada archivo define su formato. |
| Abstracta `EscenaJuego` (propia, extiende `motor.Escena` del kit) | 5 escenas | `actualizar()` es `final`: traduce la entrada del kit a eventos y llama a `actualizarEscena()` de cada escena. |
| Interfaces `Lista`, `Pila`, `Cola` (kit) | `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada` | El verificador del kit las prueba solo a través de la interfaz. |
