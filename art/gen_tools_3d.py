"""Gera os modelos 3D na mão das ferramentas de Aço de Nióbio e a textura que eles compartilham.

Uso: python3 art/gen_tools_3d.py   (depois rode gen_fire_variants.py, gen_water_variants.py e gen_mata_variants.py)
Saída: models/item/niobium_steel_<ferramenta>_in_hand.json e textures/item/niobium_steel_3d.png.
Cada ferramenta é desenhada "em pé" (cabo embaixo, cabeça em cima) e todas as peças giram -45° em Z em volta
de (8,8,8), ficando na mesma diagonal dos ícones vanilla (handheld). As formas de BASE definem a silhueta (é
dela que saíram os ícones 2D); EXTRA acrescenta os detalhes.
A textura é um atlas de materiais pintados (aço escovado, gume, lâmina em degradê, madeira, couro, cordão,
anodizado azul→roxo, gema); cada face recorta um pedaço do material na densidade de PX pixels por unidade,
com o veio correndo no sentido do comprimento da peça. As variantes de elemento recolorem só o anodizado e a
gema (matiz 190–300°, saturação >= 0,45, valor >= 0,4): o aço, a madeira e o couro ficam fora dessa faixa.
"""
import colorsys
import json
import random
import zlib
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEXTURE = "terrabrasilis:item/niobium_steel_3d"
TILE_W, TILE_H, PX = 16, 32, 4
TILES = ["plate", "steel", "dark", "edge", "blade", "wood", "wooddark", "cord", "anod", "gem", "leather"]
COLS = 4
TEX_W, TEX_H = TILE_W * COLS, TILE_H * ((len(TILES) + COLS - 1) // COLS)

HANDHELD = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}

# ---------------- formas ----------------
# (nome, de, até, material[, {face: material}])
BASE = {
    "sword": [
        ("pomo_cristal", (7.2, -3.6, 7.2), (8.8, -2, 8.8), "gem"),
        ("pomo_tampa", (7, -2, 7), (9, -1.4, 9), "dark"),
        ("cabo", (7.35, -1.4, 7.35), (8.65, 3, 8.65), "leather"),
        ("anel0", (7.2, -0.6, 7.2), (8.8, -0.2, 8.8), "steel"),
        ("anel1", (7.2, 0.9, 7.2), (8.8, 1.3, 8.8), "steel"),
        ("anel2", (7.2, 2.3, 7.2), (8.8, 2.7, 8.8), "steel"),
        ("guarda_centro", (6, 3, 6.9), (10, 4.2, 9.1), "steel"),
        ("guarda_gema", (7.4, 3.1, 6.7), (8.6, 4.1, 9.3), "gem"),
        ("asa_e", (4.2, 3.3, 7.2), (6, 4.6, 8.8), "steel"),
        ("asa_e_ponta", (4.2, 4.2, 7.3), (5.4, 5.9, 8.7), "steel", {'up': 'edge'}),
        ("asa_d", (10, 3.3, 7.2), (11.8, 4.6, 8.8), "steel"),
        ("asa_d_ponta", (10.6, 4.2, 7.3), (11.8, 5.9, 8.7), "steel", {'up': 'edge'}),
        ("lamina_nucleo", (7.25, 4.2, 7.55), (8.75, 17, 8.45), "blade"),
        ("fio_e", (6.4, 4.2, 7.75), (7.25, 16, 8.25), "edge"),
        ("fio_d", (8.75, 4.2, 7.75), (9.6, 16, 8.25), "edge"),
        ("veio", (7.7, 5, 7.45), (8.3, 15.5, 8.55), "anod"),
        ("ponta1", (6.9, 16, 7.7), (9.1, 17.8, 8.3), "blade", {'east': 'edge', 'west': 'edge'}),
        ("ponta2", (7.4, 17.8, 7.8), (8.6, 19.2, 8.2), "blade", {'east': 'edge', 'west': 'edge'}),
        ("ponta3", (7.75, 19.2, 7.85), (8.25, 20.3, 8.15), "edge"),
    ],
    "pickaxe": [
        ("ponteira", (7.15, -3.6, 7.15), (8.85, -3, 8.85), "anod"),
        ("cabo", (7.35, -3, 7.35), (8.65, 13, 8.65), "wood", {'up': 'wooddark', 'down': 'wooddark'}),
        ("anel0", (7.2, -1.8, 7.2), (8.8, -1.35, 8.8), "steel"),
        ("anel1", (7.2, 11.8, 7.2), (8.8, 12.25, 8.8), "steel"),
        ("alvado", (6.8, 12.6, 6.8), (9.2, 16.4, 9.2), "steel"),
        ("gema", (7.4, 13.6, 6.6), (8.6, 15.2, 9.4), "gem"),
        ("gancho1", (3.6, 13.8, 7.25), (6.8, 16, 8.75), "plate", {'up': 'edge'}),
        ("gancho2", (1.6, 12.8, 7.35), (3.6, 15.6, 8.65), "plate", {'up': 'edge'}),
        ("gancho3", (0.4, 10.8, 7.45), (2, 13.4, 8.55), "plate", {'up': 'edge'}),
        ("gancho_ponta", (0.1, 9.2, 7.6), (1.2, 10.8, 8.4), "edge"),
        ("veio", (2.2, 15.6, 7.6), (6.8, 16.15, 8.4), "anod"),
        ("martelo", (9.2, 13.2, 7.1), (11.8, 16, 8.9), "plate", {'up': 'edge'}),
        ("martelo_face", (11.8, 12.8, 6.9), (12.8, 16.4, 9.1), "dark"),
    ],
    "axe": [
        ("ponteira", (7.15, -3.6, 7.15), (8.85, -3, 8.85), "anod"),
        ("cabo", (7.35, -3, 7.35), (8.65, 12, 8.65), "wood", {'up': 'wooddark', 'down': 'wooddark'}),
        ("anel0", (7.2, -1.8, 7.2), (8.8, -1.35, 8.8), "steel"),
        ("anel1", (7.2, 10.8, 7.2), (8.8, 11.25, 8.8), "steel"),
        ("alvado", (6.8, 11, 6.8), (9.2, 16, 9.2), "steel"),
        ("gema", (7.4, 12.6, 6.6), (8.6, 14.4, 9.4), "gem"),
        ("espigao", (7.5, 16, 7.5), (8.5, 17.6, 8.5), "edge"),
        ("lamina0_e", (4.8, 12.4, 7.6), (6.8, 14.8, 8.4), "plate", {'up': 'edge'}),
        ("lamina1_e", (3.4, 11.3, 7.65), (4.8, 15.8, 8.35), "plate", {'up': 'edge'}),
        ("lamina2_e", (2.4, 10.2, 7.7), (3.4, 16.9, 8.3), "plate", {'up': 'edge'}),
        ("gume_e", (1.8, 9.6, 7.8), (2.4, 17.5, 8.2), "edge"),
        ("veio_e", (3.6, 12.6, 7.6), (4.6, 14.6, 8.4), "anod"),
        ("lamina0_d", (9.2, 12.4, 7.6), (11.2, 14.8, 8.4), "plate", {'up': 'edge'}),
        ("lamina1_d", (11.2, 11.3, 7.65), (12.6, 15.8, 8.35), "plate", {'up': 'edge'}),
        ("lamina2_d", (12.6, 10.2, 7.7), (13.6, 16.9, 8.3), "plate", {'up': 'edge'}),
        ("gume_d", (13.6, 9.6, 7.8), (14.2, 17.5, 8.2), "edge"),
        ("veio_d", (11.4, 12.6, 7.6), (12.4, 14.6, 8.4), "anod"),
    ],
    "shovel": [
        ("ponteira", (7.15, -3.6, 7.15), (8.85, -3, 8.85), "anod"),
        ("cabo", (7.35, -3, 7.35), (8.65, 10, 8.65), "wood", {'up': 'wooddark', 'down': 'wooddark'}),
        ("anel0", (7.2, -1.8, 7.2), (8.8, -1.35, 8.8), "steel"),
        ("anel1", (7.2, 8.8, 7.2), (8.8, 9.25, 8.8), "steel"),
        ("pescoco", (7.2, 10, 7.2), (8.8, 11.6, 8.8), "steel"),
        ("pa1", (5, 11.6, 7.6), (11, 16, 8.4), "plate", {'up': 'edge'}),
        ("pa2", (5.8, 16, 7.65), (10.2, 17.5, 8.35), "plate", {'up': 'edge'}),
        ("pa3", (6.8, 17.5, 7.7), (9.2, 18.8, 8.3), "plate", {'up': 'edge'}),
        ("ponta", (7.5, 18.8, 7.75), (8.5, 19.8, 8.25), "edge"),
        ("fio_e", (4.6, 11.6, 7.7), (5, 16, 8.3), "edge"),
        ("fio_d", (11, 11.6, 7.7), (11.4, 16, 8.3), "edge"),
        ("veio", (7.7, 12, 7.5), (8.3, 17, 8.5), "anod"),
    ],
    "hoe": [
        ("ponteira", (7.15, -3.6, 7.15), (8.85, -3, 8.85), "anod"),
        ("cabo", (7.35, -3, 7.35), (8.65, 13, 8.65), "wood", {'up': 'wooddark', 'down': 'wooddark'}),
        ("anel0", (7.2, -1.8, 7.2), (8.8, -1.35, 8.8), "steel"),
        ("anel1", (7.2, 11.8, 7.2), (8.8, 12.25, 8.8), "steel"),
        ("alvado", (7, 12.6, 7), (9, 16, 9), "steel"),
        ("gema", (7.5, 13.4, 6.8), (8.5, 15, 9.2), "gem"),
        ("braco", (3.6, 14, 7.3), (7, 15.6, 8.7), "plate", {'up': 'edge'}),
        ("veio", (3.6, 15.6, 7.6), (7, 16.1, 8.4), "anod"),
        ("lamina", (1.4, 9.6, 7.6), (4.6, 15.6, 8.4), "plate", {'up': 'edge'}),
        ("gume", (1.4, 8.8, 7.7), (4.6, 9.6, 8.3), "edge"),
        ("talao", (9, 14, 7.4), (10.2, 15.6, 8.6), "dark"),
    ],
    "machete": [
        ("pomo", (7, -3, 7), (9, -2, 9), "dark"),
        ("cabo", (7.25, -2, 7.25), (8.75, 4, 8.75), "wood", {'up': 'wooddark', 'down': 'wooddark'}),
        ("cordao0", (7.1, -1.4, 7.1), (8.9, -0.7, 8.9), "cord"),
        ("cordao1", (7.1, 0.2, 7.1), (8.9, 0.9, 8.9), "cord"),
        ("cordao2", (7.1, 1.8, 7.1), (8.9, 2.5, 8.9), "cord"),
        ("guarda", (6.5, 4, 7), (10, 4.75, 9), "steel"),
        ("lamina0", (7.25, 4.75, 7.75), (10.5, 9, 8.25), "blade", {'east': 'edge'}),
        ("lamina1", (7.25, 9, 7.75), (11.5, 13, 8.25), "blade", {'east': 'edge'}),
        ("lamina2", (7.5, 13, 7.75), (11.25, 16, 8.25), "blade", {'east': 'edge'}),
        ("lamina3", (8.25, 16, 7.75), (10.75, 18, 8.25), "blade", {'east': 'edge'}),
        ("lamina4", (9.25, 18, 7.75), (10.5, 19.5, 8.25), "blade", {'east': 'edge'}),
        ("costas", (7.05, 4.75, 7.6), (7.6, 15, 8.4), "steel"),
        ("veio", (7.8, 5.5, 7.7), (8.3, 14, 8.3), "anod"),
    ],
}

GRIP = [("punho", (7.25, -1.2, 7.25), (8.75, 2.4, 8.75), "leather"),
        ("punho_anel", (7.15, 2.4, 7.15), (8.85, 2.8, 8.85), "steel")]
EXTRA = {
    "sword": [
        ("ricasso", (6.9, 4.2, 7.5), (9.1, 5.5, 8.5), "dark"),
        ("friso_guarda", (5.8, 2.75, 7.05), (10.2, 3.0, 8.95), "anod"),
        ("asa_e_garra", (4.1, 5.9, 7.45), (4.9, 6.8, 8.55), "anod"),
        ("asa_d_garra", (11.1, 5.9, 7.45), (11.9, 6.8, 8.55), "anod"),
        ("pomo_anel", (6.9, -2.25, 6.9), (9.1, -1.95, 9.1), "anod"),
    ],
    "pickaxe": GRIP + [
        ("tampa", (7.1, 16.4, 7.1), (8.9, 16.9, 8.9), "dark"),
        ("cunha", (7.6, 16.9, 7.6), (8.4, 17.3, 8.4), "edge"),
        ("nervura", (2.2, 13.2, 7.55), (6.8, 13.8, 8.45), "dark"),
        ("gancho_bico", (0.15, 8.2, 7.7), (0.75, 9.2, 8.3), "edge"),
        ("martelo_friso", (10.1, 13.1, 7.05), (10.7, 16.1, 8.95), "anod"),
        ("colar", (6.6, 12.9, 6.6), (9.4, 13.3, 9.4), "dark"),
    ],
    "axe": GRIP + [
        ("tampa", (7.1, 15.6, 7.1), (8.9, 16, 8.9), "dark"),
        ("nervura_e", (4.8, 13.2, 7.5), (6.8, 14, 8.5), "dark"),
        ("nervura_d", (9.2, 13.2, 7.5), (11.2, 14, 8.5), "dark"),
        ("colar", (6.6, 11.2, 6.6), (9.4, 11.6, 9.4), "dark"),
        ("friso_e", (2.4, 13.3, 7.62), (3.4, 13.9, 8.38), "anod"),
        ("friso_d", (12.6, 13.3, 7.62), (13.6, 13.9, 8.38), "anod"),
    ],
    "shovel": GRIP + [
        ("ombro", (4.8, 11.3, 7.5), (11.2, 11.7, 8.5), "dark"),
        ("colar", (7, 10.2, 7), (9, 10.6, 9), "anod"),
        ("rebite_e", (6.1, 12.4, 7.5), (6.7, 13, 8.5), "steel"),
        ("rebite_d", (9.3, 12.4, 7.5), (9.9, 13, 8.5), "steel"),
    ],
    "hoe": GRIP + [
        ("tampa", (7.2, 16, 7.2), (8.8, 16.45, 8.8), "dark"),
        ("colar", (6.8, 12.9, 6.8), (9.2, 13.3, 9.2), "dark"),
        ("nervura", (1.4, 14.2, 7.5), (4.6, 14.8, 8.5), "dark"),
        ("talao_friso", (9.4, 13.9, 7.35), (9.8, 15.7, 8.65), "anod"),
    ],
    "machete": [
        ("pomo_anel", (6.9, -2.2, 6.9), (9.1, -1.9, 9.1), "anod"),
        ("guarda_gema", (7.6, 4.05, 6.85), (8.4, 4.7, 9.15), "gem"),
        ("dente0", (6.75, 7, 7.7), (7.05, 8, 8.3), "dark"),            # serrilha nas costas da lâmina
        ("dente1", (6.75, 9, 7.7), (7.05, 10, 8.3), "dark"),
        ("dente2", (6.75, 11, 7.7), (7.05, 12, 8.3), "dark"),
        ("dente3", (6.75, 13, 7.7), (7.05, 14, 8.3), "dark"),
        ("gume0", (10.5, 5.2, 7.85), (10.8, 9, 8.15), "edge"),
        ("gume1", (11.5, 9.2, 7.85), (11.8, 13, 8.15), "edge"),
    ],
}

# ---------------- atlas de materiais ----------------
def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def metal(base, rnd, streak=10, glint=14):
    """Aço escovado no sentido do comprimento: riscos por coluna e um reflexo em diagonal."""
    cols = [rnd.randint(-streak, streak) for _ in range(TILE_W)]
    out = {}
    for y in range(TILE_H):
        for x in range(TILE_W):
            d = cols[x] + rnd.randint(-3, 3) + (glint if (x * 2 + y) % 23 in (0, 1) else 0)
            out[x, y] = tuple(max(0, min(255, c + d)) for c in base)
    return out


def paint_tile(name):
    rnd = random.Random(zlib.crc32(name.encode()))
    if name == "plate":
        return metal(hexc("#aab6ce"), rnd, 15, 26)
    if name == "steel":
        return metal(hexc("#6a7894"), rnd, 11, 20)
    if name == "dark":
        return metal(hexc("#465068"), rnd, 8, 14)
    if name == "edge":
        return metal(hexc("#e2eaf6"), rnd, 5, 8)
    if name == "blade":                                      # costas escuras → gume claro, ao longo de x
        back, mid, light = hexc("#62708c"), hexc("#98a6c0"), hexc("#d0daec")
        m = metal((0, 0, 0), rnd, 4, 8)
        out = {}
        for (x, y), d in m.items():
            t = x / (TILE_W - 1)
            c = lerp(back, mid, t * 2) if t < 0.5 else lerp(mid, light, (t - 0.5) * 2)
            out[x, y] = tuple(max(0, min(255, c[i] + d[i])) for i in range(3))
        return out
    if name in ("wood", "wooddark"):
        base, vein = (hexc("#80602f"), hexc("#553c1e")) if name == "wood" else (hexc("#3e2d17"), hexc("#251a0c"))
        veins = {x: rnd.randint(0, TILE_H) for x in range(TILE_W) if rnd.random() < 0.45}
        out = {}
        for y in range(TILE_H):
            for x in range(TILE_W):
                c = base
                if x in veins and (y + veins[x]) % 19 > 3:
                    c = vein
                d = rnd.randint(-6, 6)
                out[x, y] = tuple(max(0, min(255, v + d)) for v in c)
        return out
    if name in ("cord", "leather"):
        pal = [hexc(h) for h in (("#b8472c", "#8c2f1f", "#5a1e14") if name == "cord" else ("#6a4426", "#4c2f1a", "#2e1c10"))]
        out = {}
        for y in range(TILE_H):
            for x in range(TILE_W):
                band = (y * 2 + x) % 8                         # voltas em diagonal
                c = pal[0] if band in (1, 2) else pal[2] if band in (6, 7) else pal[1]
                d = rnd.randint(-4, 4)
                out[x, y] = tuple(max(0, min(255, v + d)) for v in c)
        return out
    if name == "anod":                                       # do roxo (em cima) ao azul (embaixo), com brilho no meio
        out = {}
        for y in range(TILE_H):
            for x in range(TILE_W):
                hue = (285 - 70 * y / (TILE_H - 1)) / 360
                edge = abs(x - (TILE_W - 1) / 2) / (TILE_W / 2)
                val = 0.95 - 0.26 * edge + (0.06 if (x + y) % 7 == 0 else 0)
                sat = 0.8 if (x * 2 + y) % 23 not in (0, 1) else 0.5
                r, g, b = colorsys.hsv_to_rgb(hue, sat, max(0.46, min(1.0, val)))
                out[x, y] = (round(r * 255), round(g * 255), round(b * 255))
        return out
    if name == "gem":
        ramp = [hexc(h) for h in ("#1f6fd8", "#2f9ff0", "#4fd0ff", "#a8ecff", "#f0fcff")]
        out = {}
        for y in range(TILE_H):
            for x in range(TILE_W):
                fx, fy = x % 4, y % 4                          # facetas de 4x4: claro em cima/esquerda
                i = 2 + (1 if fx + fy < 3 else 0) - (1 if fx + fy > 4 else 0) + (1 if (fx, fy) == (1, 1) else 0)
                out[x, y] = ramp[max(0, min(4, i))]
        return out
    raise KeyError(name)


def atlas():
    img = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
    px = img.load()
    for i, name in enumerate(TILES):
        ox, oy = (i % COLS) * TILE_W, (i // COLS) * TILE_H
        for (x, y), c in paint_tile(name).items():
            px[ox + x, oy + y] = c + (255,)
    return img


# ---------------- modelos ----------------
def face_uv(name, face, frm, to, material):
    dx, dy, dz = (to[i] - frm[i] for i in range(3))
    w, h = {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}[face]
    rot = 0
    if w > h * 1.3 and material != "gem":                    # peça deitada: o veio acompanha o comprimento
        w, h, rot = h, w, 90
    pw = max(1, min(TILE_W, round(w * PX)))
    ph = max(1, min(TILE_H, round(h * PX)))
    seed = zlib.crc32(f"{name}/{face}".encode())
    u = seed % (TILE_W - pw + 1)
    if material in ("anod", "wood", "wooddark", "leather", "cord"):
        v = round((1 - (max(-4.0, min(20.0, to[1])) + 4) / 24) * (TILE_H - ph))   # o degradê acompanha a altura na peça
    else:
        v = (seed >> 8) % (TILE_H - ph + 1)
    if material == "blade":                                  # as costas da lâmina ficam do lado de -x
        u = round((frm[0] - 7) / 5 * (TILE_W - pw)) if face in ("north", "south") else u
        u = max(0, min(TILE_W - pw, u))
    i = TILES.index(material)
    ox, oy = (i % COLS) * TILE_W + u, (i // COLS) * TILE_H + v
    sx, sy = 16 / TEX_W, 16 / TEX_H
    u0, u1 = ox * sx, (ox + pw) * sx
    if material == "blade" and face == "north":
        u0, u1 = u1, u0                                      # espelha: a face de trás vê a lâmina invertida
    out = {"uv": [round(u0, 4), round(oy * sy, 4), round(u1, 4), round((oy + ph) * sy, 4)], "texture": "#0"}
    if rot:
        out["rotation"] = rot
    return out


def model(parts):
    elements = []
    for part in parts:
        name, frm, to, material = part[:4]
        over = part[4] if len(part) > 4 else {}
        elements.append({
            "name": name, "from": list(frm), "to": list(to),
            "rotation": {"angle": -45, "axis": "z", "origin": [8, 8, 8]},
            "faces": {f: face_uv(name, f, frm, to, over.get(f, material))
                      for f in ("north", "east", "south", "west", "up", "down")},
        })
    return {"credit": "Gerado por art/gen_tools_3d.py", "texture_size": [TEX_W, TEX_H],
            "textures": {"0": TEXTURE, "particle": TEXTURE}, "elements": elements, "display": HANDHELD}


if __name__ == "__main__":
    atlas().save(ASSETS / "textures/item/niobium_steel_3d.png")
    print("escrito textures/item/niobium_steel_3d.png", (TEX_W, TEX_H))
    for tool, parts in BASE.items():
        out = ASSETS / f"models/item/niobium_steel_{tool}_in_hand.json"
        parts = parts + EXTRA.get(tool, [])
        out.write_text(json.dumps(model(parts), indent=2) + "\n")
        print("escrito", out.name, len(parts), "peças")
