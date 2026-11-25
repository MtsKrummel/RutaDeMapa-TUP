"""
Genera los sprites en pixel art del Ford Falcon verde (24 cuadros: 6 por dirección).

No es parte del juego: es una herramienta para (re)crear las imágenes de recursos/sprites/ford_falcon_verde/.
No necesita librerías externas: escribe los PNG a mano (zlib + struct, que vienen con Python).

Uso (desde la carpeta RutaMagica):
    python herramientas/generar_sprites_falcon.py

Convención de nombres:  falcon_verde_<direccion>_<cuadro>.png
    direccion = derecha | izquierda | arriba | abajo
    cuadro    = 00 .. 05  (orden de la animación)
Además genera:
    falcon_verde_hoja.png          hoja de sprites: 6 columnas (cuadros) x 4 filas (derecha, izquierda, arriba, abajo)
    falcon_verde_vista_previa.png  la misma hoja ampliada x6, para mirarla cómoda
"""
import math
import os
import struct
import zlib

CARPETA = os.path.join("recursos", "sprites", "ford_falcon_verde")
CUADROS = 6

# ------------------------------------------------------------------ paleta (RGBA)
TRANSP = (0, 0, 0, 0)
NEGRO = (24, 26, 24, 255)
VERDE_OSC = (44, 104, 52, 255)
VERDE = (74, 156, 78, 255)
VERDE_CLARO = (116, 196, 104, 255)
VERDE_BRILLO = (156, 222, 132, 255)
VIDRIO = (196, 220, 255, 255)
VIDRIO_OSC = (146, 178, 228, 255)
CROMO = (210, 214, 218, 255)
CROMO_OSC = (130, 134, 140, 255)
CUBIERTA = (32, 32, 32, 255)
CUBIERTA_CLARA = (70, 70, 70, 255)
LLANTA = (196, 196, 196, 255)
MAZA = (96, 96, 96, 255)
TORNILLO = (52, 52, 52, 255)
FARO = (255, 246, 200, 255)
GUINIO = (255, 142, 40, 255)
STOP = (222, 40, 40, 255)
PATENTE = (240, 240, 240, 255)
PATENTE_TXT = (40, 40, 40, 255)
SOMBRA = (0, 0, 0, 110)


def humo(alfa):
    return (215, 215, 215, alfa)


# ------------------------------------------------------------------ lienzo
class Lienzo:
    def __init__(self, ancho, alto):
        self.ancho, self.alto = ancho, alto
        self.px = [[TRANSP] * ancho for _ in range(alto)]
        self.carroceria = set()  # píxeles que reciben el contorno negro

    def poner(self, x, y, color, cuerpo=False):
        if 0 <= x < self.ancho and 0 <= y < self.alto:
            self.px[y][x] = color
            if cuerpo:
                self.carroceria.add((x, y))

    def rect(self, x0, y0, x1, y1, color, cuerpo=False):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.poner(x, y, color, cuerpo)

    def contorno(self):
        """Contorno negro de 1 píxel alrededor de la carrocería (estilo de la referencia)."""
        for (x, y) in list(self.carroceria):
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if (nx, ny) not in self.carroceria and 0 <= nx < self.ancho and 0 <= ny < self.alto:
                    if self.px[ny][nx] == TRANSP or self.px[ny][nx][3] < 255:
                        self.px[ny][nx] = NEGRO

    def espejo(self):
        nuevo = Lienzo(self.ancho, self.alto)
        nuevo.px = [list(reversed(fila)) for fila in self.px]
        return nuevo


def guardar_png(lienzo, ruta, escala=1):
    ancho, alto = lienzo.ancho * escala, lienzo.alto * escala
    filas = bytearray()
    for y in range(alto):
        filas.append(0)  # filtro "ninguno"
        for x in range(ancho):
            filas.extend(lienzo.px[y // escala][x // escala])

    def bloque(tipo, datos):
        return struct.pack(">I", len(datos)) + tipo + datos + struct.pack(">I", zlib.crc32(tipo + datos) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += bloque(b"IHDR", struct.pack(">IIBBBBB", ancho, alto, 8, 6, 0, 0, 0))
    png += bloque(b"IDAT", zlib.compress(bytes(filas), 9))
    png += bloque(b"IEND", b"")
    with open(ruta, "wb") as f:
        f.write(png)


# ------------------------------------------------------------------ animación común
REBOTE = [0, 0, 1, 0, 0, 1]          # la carrocería baja 1 píxel en los cuadros 2 y 5
FASE_HUMO = [0, 1, 2, 0, 1, 2]       # el humo del escape aparece, crece y se disuelve


# ------------------------------------------------------------------ vista de costado (mirando a la derecha)
ANCHO_LADO, ALTO_LADO = 50, 24

RUEDA = [
    "...XXXX...",
    ".XXXXXXXX.",
    ".XXggggXX.",
    "XXggggggXX",
    "XXggddggXX",
    "XXggddggXX",
    "XXggggggXX",
    ".XXggggXX.",
    ".XXXXXXXX.",
    "...XXXX...",
]


def rueda_lado(l, cx, y0, cuadro):
    """Rueda de 10x10: cubierta negra, llanta gris, maza oscura y un rayo que gira 60 grados por cuadro."""
    x0 = cx - 5
    for fy, fila in enumerate(RUEDA):
        for fx, c in enumerate(fila):
            color = {"X": CUBIERTA, "g": LLANTA, "d": MAZA}.get(c)
            if color:
                l.poner(x0 + fx, y0 + fy, color)
    angulo = math.radians(cuadro * 60 - 90)  # sentido horario: el auto avanza hacia la derecha
    for radio in (1.6, 2.6):
        px = x0 + 4.5 + math.cos(angulo) * radio
        py = y0 + 4.5 + math.sin(angulo) * radio
        l.poner(int(round(px)), int(round(py)), TORNILLO)


def costado(cuadro):
    l = Lienzo(ANCHO_LADO, ALTO_LADO)
    b = REBOTE[cuadro]
    o = 4  # margen izquierdo (lugar para el humo)

    # Cabina (techo y vidrios): sedán de tres volúmenes, como el Falcon
    filas_cabina = {4: (18, 29), 5: (17, 30), 6: (16, 31), 7: (15, 32), 8: (14, 33)}
    for y, (x0, x1) in filas_cabina.items():
        l.rect(o + x0, y + b, o + x1, y + b, VERDE, cuerpo=True)
    for y in (5, 6, 7):  # vidrios
        x0, x1 = filas_cabina[y]
        l.rect(o + x0 + 1, y + b, o + x1 - 1, y + b, VIDRIO)
    l.rect(o + 17, 5 + b, o + 18, 5 + b, VIDRIO_OSC)  # reflejo
    l.rect(o + 23, 5 + b, o + 24, 8 + b, VERDE_OSC)    # parante central (entre puertas)
    l.rect(o + 18, 4 + b, o + 29, 4 + b, VERDE_CLARO)  # techo con luz

    # Carrocería baja: baúl (atrás) + puertas + capó largo (adelante)
    l.rect(o + 1, 9 + b, o + 42, 9 + b, VERDE_BRILLO, cuerpo=True)
    l.rect(o + 0, 10 + b, o + 43, 12 + b, VERDE, cuerpo=True)
    l.rect(o + 0, 13 + b, o + 43, 14 + b, VERDE_OSC, cuerpo=True)
    l.rect(o + 1, 12 + b, o + 42, 12 + b, CROMO)            # moldura lateral cromada
    for x in (15, 23, 32):                                   # costuras de las puertas
        l.rect(o + x, 9 + b, o + x, 13 + b, VERDE_OSC)
    l.poner(o + 20, 10 + b, CROMO)                           # manijas
    l.poner(o + 29, 10 + b, CROMO)

    # Paragolpes cromados, faros y luces
    l.rect(o - 1, 12 + b, o + 1, 13 + b, CROMO, cuerpo=True)   # paragolpes trasero
    l.rect(o + 42, 12 + b, o + 44, 13 + b, CROMO, cuerpo=True)  # paragolpes delantero
    l.poner(o + 44, 13 + b, CROMO_OSC)
    l.rect(o + 42, 10 + b, o + 43, 10 + b, FARO)                # faro delantero
    l.poner(o + 43, 11 + b, GUINIO)                              # guiño
    l.rect(o + 0, 10 + b, o + 1, 10 + b, STOP)                   # luz trasera
    l.poner(o + 0, 11 + b, STOP)

    l.contorno()

    # Ruedas (no rebotan: son las que tocan el piso)
    rueda_lado(l, o + 10, 12, cuadro)
    rueda_lado(l, o + 35, 12, cuadro)

    # Sombra en el piso
    l.rect(o + 1, 22, o + 43, 22, SOMBRA)

    # Humo del escape (sale hacia atrás)
    f = FASE_HUMO[cuadro]
    if f == 0:
        l.poner(o - 2, 14, humo(170))
    elif f == 1:
        l.rect(o - 4, 13, o - 3, 14, humo(140))
    else:
        l.rect(o - 4, 12, o - 4, 13, humo(80))
        l.poner(o - 3, 13, humo(60))
    return l


# ------------------------------------------------------------------ vista de frente (abajo) y de atrás (arriba)
ANCHO_FRENTE, ALTO_FRENTE = 28, 26


def cubiertas_frontales(l, cuadro, y0):
    """Ruedas vistas de frente (se dibujan ANTES que la carrocería, que las tapa arriba).
    El dibujo de la cubierta baja una fila por cuadro: da sensación de que ruedan."""
    for x0 in (3, 20):
        l.rect(x0, y0, x0 + 4, y0 + 6, CUBIERTA)
        for y in range(y0, y0 + 7):
            if (y - cuadro) % 3 == 0:
                l.rect(x0 + 1, y, x0 + 3, y, CUBIERTA_CLARA)


def cabina_frontal(l, b, vidrio_color):
    filas = {3: (8, 19), 4: (7, 20), 5: (6, 21), 6: (6, 21), 7: (5, 22), 8: (5, 22)}
    for y, (x0, x1) in filas.items():
        l.rect(x0, y + b, x1, y + b, VERDE, cuerpo=True)
    l.rect(8, 3 + b, 19, 3 + b, VERDE_CLARO)
    for y in (4, 5, 6, 7):
        x0, x1 = filas[y]
        l.rect(x0 + 1, y + b, x1 - 1, y + b, vidrio_color)
    l.rect(8, 4 + b, 10, 4 + b, VIDRIO_OSC if vidrio_color == VIDRIO else VIDRIO)  # reflejo
    l.poner(3, 8 + b, VERDE, cuerpo=True)   # espejos
    l.poner(24, 8 + b, VERDE, cuerpo=True)


def frente(cuadro):
    l = Lienzo(ANCHO_FRENTE, ALTO_FRENTE)
    b = REBOTE[cuadro]
    cubiertas_frontales(l, cuadro, 14)
    cabina_frontal(l, b, VIDRIO)
    # Capó y trompa
    l.rect(3, 9 + b, 24, 9 + b, VERDE_BRILLO, cuerpo=True)
    l.rect(3, 10 + b, 24, 13 + b, VERDE, cuerpo=True)
    l.rect(3, 14 + b, 24, 14 + b, VERDE_OSC, cuerpo=True)
    # Parrilla cromada de barras horizontales
    l.rect(9, 11 + b, 18, 11 + b, CROMO)
    l.rect(9, 12 + b, 18, 12 + b, CROMO_OSC)
    l.rect(9, 13 + b, 18, 13 + b, CROMO)
    # Faros rectangulares y guiños
    l.rect(4, 11 + b, 7, 12 + b, FARO)
    l.rect(20, 11 + b, 23, 12 + b, FARO)
    l.rect(4, 13 + b, 5, 13 + b, GUINIO)
    l.rect(22, 13 + b, 23, 13 + b, GUINIO)
    # Paragolpes con patente
    l.rect(2, 15 + b, 25, 16 + b, CROMO, cuerpo=True)
    l.rect(11, 15 + b, 16, 16 + b, PATENTE)
    for x in (12, 14, 16):
        l.poner(x - 0, 15 + b, PATENTE_TXT)
    l.contorno()
    l.rect(2, 21, 25, 21, SOMBRA)
    return l


def atras(cuadro):
    l = Lienzo(ANCHO_FRENTE, ALTO_FRENTE)
    b = REBOTE[cuadro]
    cubiertas_frontales(l, cuadro, 14)
    cabina_frontal(l, b, VIDRIO_OSC)  # luneta trasera, un poco más oscura
    # Baúl y cola
    l.rect(3, 9 + b, 24, 9 + b, VERDE_BRILLO, cuerpo=True)
    l.rect(3, 10 + b, 24, 13 + b, VERDE, cuerpo=True)
    l.rect(3, 14 + b, 24, 14 + b, VERDE_OSC, cuerpo=True)
    # Luces traseras horizontales (típicas del Falcon) con panel cromado en el medio
    l.rect(4, 11 + b, 10, 12 + b, STOP)
    l.rect(17, 11 + b, 23, 12 + b, STOP)
    l.rect(4, 12 + b, 5, 12 + b, GUINIO)
    l.rect(22, 12 + b, 23, 12 + b, GUINIO)
    l.rect(11, 11 + b, 16, 12 + b, CROMO)
    # Paragolpes con patente
    l.rect(2, 15 + b, 25, 16 + b, CROMO, cuerpo=True)
    l.rect(11, 14 + b, 16, 15 + b, PATENTE)
    for x in (12, 14, 16):
        l.poner(x, 14 + b, PATENTE_TXT)
    l.contorno()
    l.poner(9, 17 + b, NEGRO)  # caño de escape
    l.rect(2, 21, 25, 21, SOMBRA)
    # Humo hacia abajo (hacia el que mira, porque el auto se aleja)
    f = FASE_HUMO[cuadro]
    if f == 0:
        l.poner(9, 19, humo(170))
    elif f == 1:
        l.rect(9, 20, 10, 21, humo(140))
    else:
        l.rect(10, 22, 11, 23, humo(80))
        l.poner(9, 23, humo(60))
    return l


# ------------------------------------------------------------------ armado de los archivos
def main():
    os.makedirs(CARPETA, exist_ok=True)
    direcciones = [
        ("derecha", lambda c: costado(c)),
        ("izquierda", lambda c: costado(c).espejo()),
        ("arriba", atras),
        ("abajo", frente),
    ]
    celda_ancho, celda_alto = ANCHO_LADO, max(ALTO_LADO, ALTO_FRENTE)
    hoja = Lienzo(celda_ancho * CUADROS, celda_alto * len(direcciones))
    for fila, (nombre, dibujar) in enumerate(direcciones):
        for cuadro in range(CUADROS):
            img = dibujar(cuadro)
            guardar_png(img, os.path.join(CARPETA, f"falcon_verde_{nombre}_{cuadro:02d}.png"))
            dx = cuadro * celda_ancho + (celda_ancho - img.ancho) // 2
            dy = fila * celda_alto + (celda_alto - img.alto)
            for y in range(img.alto):
                for x in range(img.ancho):
                    if img.px[y][x] != TRANSP:
                        hoja.px[dy + y][dx + x] = img.px[y][x]
    guardar_png(hoja, os.path.join(CARPETA, "falcon_verde_hoja.png"))
    guardar_png(hoja, os.path.join(CARPETA, "falcon_verde_vista_previa.png"), escala=6)
    print(f"Listo: {len(direcciones) * CUADROS} cuadros en {CARPETA}")


if __name__ == "__main__":
    main()
