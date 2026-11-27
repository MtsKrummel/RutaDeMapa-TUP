# Prompt para preparar la defensa

Copiá todo el bloque de abajo en un asistente de IA (o usalo como guía de estudio). Tiene el contexto del proyecto y las
preguntas típicas de la defensa.

```text
Sos un tutor de Programación II (UTN FRRe). Ayudame a preparar la defensa oral de nuestro proyecto de la Game Jam Java II.
Respondé en castellano rioplatense, con palabras simples, en 4 a 8 líneas por pregunta, y siempre nombrando la clase y el
método del proyecto donde ocurre. Si algo no está en este contexto, decí que no lo sabés en vez de inventarlo.

=== EL PROYECTO ===
Juego "El Peor GPS del Mundo", Java 11, solo librería estándar, sobre el kit de la cátedra (motor, contratos, ui, verificador).
El jugador maneja un Ford Falcon por Resistencia (Chaco), escribe a qué lugar quiere ir, el juego ofrece varias rutas y carga
la nafta JUSTA de la más corta (Dijkstra). Si elige otra ruta o se acaba el tiempo, pierde una vida (hay 3).
UN SOLO grafo de 30 lugares y 108 aristas que CRECE: cada lugar sabe en qué fase aparece. Se ve el subgrafo inducido de la fase:
fase 1 Microcentro (6 lugares, 18 aristas, 3 rutas, 30 s) → fase 2 Resistencia (12, 40, 6 rutas, 20 s)
→ fase 3 Gran Resistencia (30, 108, 12 rutas, 10 s, la última). Acertar = el mapa crece; fallar = revancha en la misma fase.

Paquetes (las dependencias solo van hacia abajo, sin ciclos):
- estructuras: ListaEnlazada, PilaEnlazada, ColaEnlazada (implementan las interfaces Lista/Pila/Cola del kit), ColaPrioridad (lista ordenada).
- arboles: ArbolBinario<T> (campaña), ArbolBinarioBusqueda<T> (ranking y tabla de Markov), NodoBinario.
- tokens: Trie (hijos de cada nodo en una ListaEnlazada), Token, Normalizador (minúsculas, sin tildes).
- grafos: Grafo<T> dirigido y ponderado con LISTA DE ADYACENCIA; bfs, dfs, caminoMinimo (Dijkstra), caminoMenosAristas (BFS), caminoAleatorio (DFS con retroceso), tieneCiclo, subgrafo (inducido).
- markov: ModeloMarkov (orden k de 1 a 6, por caracteres), EntradaMarkov, ResultadoGeneracion.
- juego.reglas: Partida, Barrio (con fase), Etapa (con fase), Expansion (BFS por capas), Ruta, Puntaje, Ranking, InterpreteDestino, GeneradorRuta (interfaz) + GeneradorRutaBase (abstracta, Template Method) + RutaMasCorta/RutaMenosCalles/RutaConParada/RutaDesvio/RutaAleatoria, excepciones propias.
- persistencia: ArchivoTexto<D> (abstracta) + ArchivoMapa, ArchivoCampania, ArchivoRanking, ArchivoCorpus; Repositorio.
- juego.pantallas: EscenaJuego (adapta la entrada del kit) y 5 escenas; SpritesAuto.
- pruebas: PruebaEstructuras (90 comprobaciones). Además el verificador del kit da OK en Lista, Pila y Cola.

=== DATOS CLAVE PARA LAS RESPUESTAS ===
1) Recorridos de árbol (ArbolBinario.preOrden/inOrden/postOrden, ABB.inOrden): método público que crea una ListaEnlazada
   y llama a uno privado recursivo. Caso base: `if (nodo == null) return;`. altura/cantidadNodos: `if (nodo == null) return 0;`.
   Sin el caso base, al llegar al hijo de una hoja (null) se llama getIzquierdo()/getDato() sobre null → NullPointerException
   (en una recursión sin ninguna salida sería StackOverflowError). porNiveles no es recursivo: usa ColaEnlazada.
   El ABB también tiene inOrdenIterativo() con PilaEnlazada (lo usa el ranking).
2) ABB: insertar/buscar/eliminar cuestan O(h). Peor caso: datos insertados ordenados → cada uno va a la derecha, el árbol
   degenera en lista, h = n, buscar = O(n). Balanceado: h ≈ log2 n. Lo evitan árboles auto-balanceados (AVL, rojinegro) o
   insertar en orden aleatorio. Nosotros no balanceamos: el ranking tiene como máximo 10 nodos; la tabla de Markov con k=4
   tiene 1032 contextos y altura 41 (el ideal sería ~11), está en el informe.
   Repetidos: compareTo == 0 → no se inserta. Eliminar: hoja / un hijo / dos hijos (se copia el sucesor in-orden).
3) Lista de adyacencia vs matriz: el mapa es disperso (en el mapa completo cada lugar tiene 3 a 6 calles salientes). Gran
   Resistencia: matriz 30×30 = 900 casillas para 108 aristas; la lista guarda solo las 108. Memoria O(V+E) vs O(V²). BFS, DFS y Dijkstra recorren los
   vecinos de cada vértice: O(grado) con lista, O(V) con matriz. La matriz solo gana en "¿existe la arista u→v?" (O(1)).
   BFS/DFS: O(V+E). Dijkstra con ColaPrioridad = lista ordenada: O(E²) peor caso (con montículo sería O((V+E) log V)).
4) Markov sin sucesores (ModeloMarkov.generar): (a) retroceso de contexto: si no existe el contexto de k letras se prueba
   con k-1, k-2... hasta 1 (por eso se entrenan todos los largos); (b) si ni con 1 hay sucesor, se fuerza el fin '$';
   (c) si el nombre quedó con menos de 4 letras, se reinicia (máximo 20 intentos); (d) si llega a 14 letras, se corta y se
   marca "cortado"; (e) modelo vacío → "Villa Sin Nombre". Nunca devuelve texto vacío; cada caso queda anotado en
   ResultadoGeneracion y se ve en la pantalla Laboratorio (tecla M). Los sucesores se guardan con repetidos para que elegir
   al azar respete la frecuencia.
5) Tokenizar con el trie (Trie.tokenizar): primero se normaliza (O(n)). En cada comienzo de palabra se baja por el trie
   todo lo posible recordando el último "fin de palabra" seguido de espacio o fin de texto (coincidencia más larga:
   "plaza 25 de mayo" se reconoce entera aunque contenga "de"). Cada paso busca el hijo en una ListaEnlazada de hasta σ
   hijos. Peor caso: O(n · Lmax · σ) comparaciones (Lmax = palabra más larga del vocabulario). En la práctica cada letra se
   mira ~1 vez; la pantalla de la partida muestra "Pasos en el trie". Con un arreglo de 27 hijos por nodo sería O(n · Lmax).
   Buscar una palabra de largo L: O(L · σ), no depende de cuántas palabras haya.
6) Archivos (datos/: mapa.txt, campania.txt, ranking.txt, corpus_ciudades.txt).
   Todo pasa por ArchivoTexto.cargar()/guardar() con try-with-resources y UTF-8:
   - Archivo que no existe → aviso en el menú, se usan los datos iniciales (DatosIniciales) y se vuelve a crear.
   - Línea rota → LineaDanadaException, aviso "archivo: línea N dañada (motivo)" y se sigue con las demás.
   - campania.txt (árbol en pre-orden con '#' = hijo vacío): una línea rota se reemplaza por "Etapa reparada" para no
     romper la forma; si faltan o sobran '#', se usa la campaña inicial.
   - Mapa con menos de 4 lugares de la fase 1 o menos de 4 calles válidas → mapa inicial. Una línea V vieja sin fase = fase 1.
   - Antes de sobrescribir se copia a archivo.txt.bak.
   Demo: cerrar el juego, borrar datos/ranking.txt o escribir "Beto;abc;2" en él, o cambiar una línea de
   datos/mapa.txt por "A;Plaza 25 de Mayo;Narnia;3" → abrir (ejecutar.bat) → el menú muestra el aviso y se juega igual.
   Para volver a los datos originales: ejecutar.bat persistencia.CrearDatosIniciales (OJO: también vacía el ranking).
7) Por qué las clases Archivo* están en persistencia y no en reglas: separación de responsabilidades. Saben de archivos,
   formatos de línea, split(";"), java.io y copias .bak; las reglas (Partida, Ranking, Expansion) solo usan el grafo, el árbol
   o el ranking ya armados. Así reglas no depende de java.io (el enunciado permite java.io solo en persistencia), se puede
   probar Partida sin disco (lo hacen las pruebas), y si mañana se guarda distinto no se toca ninguna regla. Las dependencias
   van persistencia → reglas, nunca al revés (no hay ciclos entre paquetes).

8) Mapa que crece (Partida.avanzarEtapa → cambiarFase): el árbol de campaña dice la fase de cada ronda (Etapa.getFase).
   Si la ronda nueva es de otra fase, Partida arma el SUBGRAFO INDUCIDO (Grafo.subgrafo: esos vértices y todas las aristas
   entre ellos) y Expansion.calcular hace un BFS de VARIOS ORÍGENES: mete en la ColaEnlazada todos los lugares viejos a la vez;
   capa 0 = nuevos a una calle de lo viejo, capa 1 = a dos, etc. La pantalla aleja la cámara y hace aparecer cada capa.
   De la fase 1 a la 2: 6 lugares en 1 capa. De la 2 a la 3: 18 lugares en 3 capas.
   La campaña (DatosIniciales.campania) se arma con RECURSIÓN: nodo = ronda de la fase aciertos+1; izquierdo = errores+1;
   derecho = aciertos+1. Casos base: 3 aciertos (ganó) o 3 errores (sin vidas). 19 nodos, altura 5: una partida dura de 3 a 5 rondas.
   N rutas: estrategias trampa + caminos al azar (DFS acotado) hasta juntar 2(N−1) candidatas; la ColaPrioridad deja las N−1
   más baratas (más parecidas a la correcta). Probado: todos los pares de cada fase arman sus 3/6/12 rutas (30/30, 132/132, 870/870).

=== PREGUNTAS A PRACTICAR ===
1. ¿Cuál es el caso base de este recorrido? ¿Qué pasa si lo quitan?
2. ¿Qué altura tiene el ABB en el peor caso y cuánto cuesta buscar ahí? ¿Qué lo evita?
3. ¿Por qué el grafo usa lista de adyacencia y no matriz para este caso?
4. Si el modelo de Markov llega a un estado sin sucesores, ¿qué hace el juego?
5. ¿Cuántas comparaciones cuesta tokenizar un texto de n caracteres con su trie?
6. ¿Qué pasa si este archivo no existe o tiene una línea rota? Muéstrenlo.
7. ¿Por qué esta clase está en persistencia y no en reglas?
8. ¿Cómo crece el mapa? ¿Qué estructura decide en qué orden aparecen los lugares nuevos?
9. ¿Por qué la campaña es un árbol y no una lista, si las fases van en orden?

Para cada pregunta: (a) dame la respuesta modelo; (b) después haceme la pregunta a mí, esperá mi respuesta y corregime;
(c) agregá una repregunta que podría hacer el profesor.
```
