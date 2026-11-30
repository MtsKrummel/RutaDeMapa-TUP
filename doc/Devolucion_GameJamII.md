# Devolución — Game Jam Java II

Programación II · Tecnicatura Universitaria en Programación · UTN FRRe

## Equipo Los Didis

- **Integrantes:** Araujo, Lautaro; Yurca, Santiago; Martinez, Francisco; Krummel, Matias
- **Compila:** Sí, de cero con javac
- **Requisitos de aprobación (sección 4):** cumplidos en el código
- **Nota sin defensa:** 0,83 (escala 0 a 1) · 76 de 92 puntos

_La nota final se completa con la defensa oral individual (8 puntos). Revisión hecha sobre el código del repositorio, compilado de cero con javac._

## Calificación por criterio

| Criterio | Puntaje | Escala 0–1 | Comentario |
|---|:-:|:-:|---|
| Árboles | 14 / 15 | 0,93 | ArbolBinario y ABB con eliminación, los cuatro recorridos. El árbol y el grafo se reconstruyen desde archivo. |
| Grafos | 12 / 12 | 1,00 | El grafo más completo del curso: BFS, DFS, camino mínimo, camino con menos aristas, subgrafo y ciclos, integrado en muchas clases del juego. |
| Markov y tokens | 12 / 13 | 0,92 | Modelo de orden k; ResultadoGeneracion informa retrocesos, reinicios y cortes, lo que cumple muy bien el control de calidad. |
| Persistencia | 11 / 12 | 0,92 | java.io con try-with-resources, respaldo y arranque con datos iniciales si falta el mapa. |
| POO y diseño | 9 / 10 | 0,90 | Buen uso de clases abstractas, interfaces y excepciones propias. |
| Lista, Pila y Cola | 4 / 5 | 0,80 | Lista, Pila y Cola presentes; la justificación de cada una podría ser más explícita. |
| Juego | 7 / 8 | 0,88 | Juego de rutas en mapa que depende del grafo. |
| Informe y pruebas | 7 / 7 | 1,00 | Documentación completa: acta de contrato, diagrama de clases, informe técnico con Big-O y presentación del juego. |
| Descuentos | 0 | 0,00 | Sin descuentos. |
| **Subtotal sin defensa** | **76 / 92** | **0,83** | Suma de los ocho criterios menos los descuentos. |
| Defensa oral individual | __ / 8 | | A completar en la defensa. |

## Lo que está bien

- El grafo es la mecánica central y está muy bien resuelto.
- Control de calidad de Markov visible e informado.
- La documentación más completa del curso.

## Lo que hay que mejorar

- Verificar y explicar que la tokenización del Trie sea por coincidencia más larga.
- Justificar el uso de Pila y Cola en el informe.

## Preguntas posibles en la defensa

- ¿Por qué usan lista de adyacencia y no matriz para este mapa?
- ¿Cuántas comparaciones cuesta tokenizar un texto de n caracteres con su Trie?
- Cada integrante: expliquen una clase de un módulo que no hayan programado.

---

Prof. Ing. Juan Manuel Goya
