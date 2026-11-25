# Sprites: Ford Falcon verde

Pixel art del auto del jugador. 4 direcciones × 6 cuadros de animación = 24 imágenes PNG con fondo transparente.

## Nombres

```
falcon_verde_<direccion>_<cuadro>.png
```

| Parte | Valores | Significado |
|---|---|---|
| `direccion` | `derecha`, `izquierda` | vista de costado (izquierda = espejo de derecha) |
| | `arriba` | vista de atrás: el auto se aleja, sube por la pantalla |
| | `abajo` | vista de frente: el auto viene, baja por la pantalla (también es la pose "estacionado") |
| `cuadro` | `00` a `05` | orden de la animación; se repite en bucle |

## Tamaños (en píxeles, sin ampliar)

| Vista | Ancho × alto | Punto de apoyo |
|---|---|---|
| derecha / izquierda | 50 × 24 | centro de la base (donde tocan las ruedas) |
| arriba / abajo | 28 × 26 | centro de la base |

En el juego se dibujan ×2 en la ciudad chica y ×1 en las otras, con "vecino más cercano" (píxeles nítidos).

## Qué se anima en los 6 cuadros

- **Ruedas:** de costado, un rayo de la llanta gira 60° por cuadro (una vuelta completa en 6 cuadros); de frente y de atrás, el dibujo de la cubierta se desplaza una fila por cuadro.
- **Rebote:** la carrocería baja 1 píxel en los cuadros 02 y 05.
- **Escape:** un poco de humo aparece, crece y se disuelve (ciclo de 3 cuadros).

## Archivos extra

- `falcon_verde_hoja.png`: hoja de sprites (6 columnas = cuadros, 4 filas = derecha, izquierda, arriba, abajo).
- `falcon_verde_vista_previa.png`: la misma hoja ampliada ×6, para mirarla.

## Cómo regenerarlos

Los dibuja el script `herramientas/generar_sprites_falcon.py` (Python, sin librerías externas). Desde la carpeta `RutaMagica`:

```
python herramientas/generar_sprites_falcon.py
```

Para cambiar colores o formas, se editan la paleta y las funciones `costado`, `frente` y `atras` del script.
