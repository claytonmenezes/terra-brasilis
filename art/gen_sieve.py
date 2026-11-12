"""Gera a Peneira: ícone 2D (inventário) e modelo 3D na mão/no chão/arremessada.

Uso: python3 art/gen_sieve.py
Peneira de taquara: aro redondo de madeira clara amarrado com cipó, fundo trançado de palha (trama em xadrez).
- textures/item/sieve.png      ícone 16x16 em 3/4 (aro com espessura à vista, trama dentro)
- textures/item/sieve_3d.png   textura 32x32 do modelo 3D (trama redonda + faixa do aro)
- models/item/sieve_in_hand.json  aro octogonal de 8 ripas + fundo trançado (plano com recorte redondo)
"""
import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

OUT = "#2a1a0c"                                  # contorno
RIM = ["#4a2612", "#6a3518", "#8a4a22", "#a8622e"]  # aro: sombra → luz
LASH = "#4a5a22"                                 # amarração de cipó
STRAW = ["#6e5226", "#a8843e", "#d2b066", "#ecd496"]  # palha: fresta → brilho
HOLE = "#3a2812"                                 # furinho da trama


def rgba(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def weave(x, y, light=0.0, step=4):
    """Treliça diagonal de palha: fitas em X (mais escuras), furinho escuro no cruzamento, palha clara no vão."""
    a, b = (x + y) % step == 0, (x - y) % step == 0
    if a and b:
        return HOLE
    if a or b:
        return STRAW[0] if light < 0.5 else STRAW[1]
    return STRAW[3] if light > -0.5 else STRAW[2]


# ---------------- ícone 16x16: peneira inclinada em 3/4 ----------------
def icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    cx, cy, rx, ry, depth = 7.5, 7.0, 7.4, 5.2, 2  # elipse do topo do aro; depth = espessura à vista
    inside = lambda x, y, a, b, dy=0: ((x - cx) / a) ** 2 + ((y - cy - dy) / b) ** 2 <= 1.0
    # 1) lateral do aro (faixa de baixo), do fundo para cima
    for y in range(16):
        for x in range(16):
            for d in range(depth, -1, -1):
                if inside(x, y, rx, ry, d) and not inside(x, y, rx, ry, 0):
                    shade = 0 if x < 3 or x > 12 else 1
                    px[x, y] = rgba(RIM[shade if d < depth else 0])
                    break
    # amarrações de cipó na lateral
    for x in (4, 11):
        for y in range(16):
            if px[x, y][3] and not inside(x, y, rx, ry):
                px[x, y] = rgba(LASH)
    # 2) topo do aro e a trama dentro
    for y in range(16):
        for x in range(16):
            if inside(x, y, rx, ry):
                if inside(x, y, rx - 1.5, ry - 1.2):
                    light = 1.0 if (x - cx) + (y - cy) * 1.4 < -4 else -1.0 if (x - cx) + (y - cy) * 1.4 > 5 else 0.0
                    px[x, y] = rgba(weave(x, y, light))
                else:
                    px[x, y] = rgba(RIM[3] if y < cy else RIM[2])
    # 3) contorno escuro em volta de tudo
    solid = {(x, y) for y in range(16) for x in range(16) if px[x, y][3]}
    for x, y in solid:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (x + dx, y + dy) not in solid and 0 <= x + dx < 16 and 0 <= y + dy < 16:
                px[x + dx, y + dy] = rgba(OUT)
    return img


# ---------------- textura do modelo 3D (32x32; 1 unidade de UV = 2 px) ----------------
MESH_UV = 13   # a trama ocupa [0,0]–[13,13] em UV
RIM_V0 = 13    # a faixa do aro ocupa [0,13]–[16,16]


def texture_3d():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = img.load()
    n = MESH_UV * 2
    c = (n - 1) / 2
    for y in range(n):
        for x in range(n):
            r = math.hypot(x - c, y - c)
            if r <= n / 2:
                light = 1.0 if (x + y) < n * 0.55 else 0.0
                px[x, y] = rgba(weave(x, y, light, step=5) if r < n / 2 - 1 else STRAW[0])
    for y in range(RIM_V0 * 2, 32):
        for x in range(32):
            row = y - RIM_V0 * 2
            col = RIM[3] if row == 0 else RIM[0] if row == 5 else RIM[2 if (x // 3) % 2 else 1]
            if x % 8 in (6, 7) and 1 <= row <= 4:
                col = LASH  # amarração de cipó
            px[x, y] = rgba(col)
    return img


# ---------------- modelo 3D ----------------
R_IN = 6.0       # distância do centro até o lado de dentro do aro
T = 1.0          # espessura da ripa
H = 2.5          # altura do aro
SIDE = 2 * (R_IN + T) * math.tan(math.radians(22.5)) + 0.6  # lado do octógono (+ folga para fechar os cantos)
RIM_FACE = {"uv": [0, RIM_V0, 16, 16], "texture": "#0"}


def rim_bar(angle):
    """Ripa do aro centrada no lado do octógono em `angle` graus (0 = norte), girada em torno do Y."""
    a = math.radians(angle)
    mid = R_IN + T / 2
    cx, cz = 8 + math.sin(a) * mid, 8 - math.cos(a) * mid
    el = {
        "from": [round(cx - SIDE / 2, 3), 0, round(cz - T / 2, 3)],
        "to": [round(cx + SIDE / 2, 3), H, round(cz + T / 2, 3)],
        "faces": {f: dict(RIM_FACE) for f in ("north", "south", "east", "west", "up", "down")},
    }
    rot = (-angle) % 180
    if rot:
        if rot == 90:  # lados leste/oeste: troca as dimensões em vez de girar
            el["from"] = [round(cx - T / 2, 3), 0, round(cz - SIDE / 2, 3)]
            el["to"] = [round(cx + T / 2, 3), H, round(cz + SIDE / 2, 3)]
        else:
            el["rotation"] = {"angle": -45 if rot == 135 else 45, "axis": "y", "origin": [round(cx, 3), H / 2, round(cz, 3)]}
    return el


def model():
    lo, hi = 8 - MESH_UV / 2, 8 + MESH_UV / 2
    mesh = {"from": [lo, 0.6, lo], "to": [hi, 0.6, hi], "faces": {
        "up": {"uv": [0, 0, MESH_UV, MESH_UV], "texture": "#0"},
        "down": {"uv": [0, 0, MESH_UV, MESH_UV], "texture": "#0"}}}
    display = {
        "thirdperson_righthand": {"rotation": [70, 0, 0], "translation": [0, 3, 1], "scale": [0.6, 0.6, 0.6]},
        "thirdperson_lefthand": {"rotation": [70, 0, 0], "translation": [0, 3, 1], "scale": [0.6, 0.6, 0.6]},
        "firstperson_righthand": {"rotation": [40, -20, 0], "translation": [2, 3, 0], "scale": [0.6, 0.6, 0.6]},
        "firstperson_lefthand": {"rotation": [40, 20, 0], "translation": [2, 3, 0], "scale": [0.6, 0.6, 0.6]},
        "ground": {"rotation": [60, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
        "head": {"rotation": [0, 0, 0], "translation": [0, 14, 0], "scale": [1, 1, 1]},
    }
    return {
        "texture_size": [32, 32],
        "textures": {"0": "terrabrasilis:item/sieve_3d", "particle": "terrabrasilis:item/sieve_3d"},
        "elements": [mesh] + [rim_bar(a) for a in range(0, 360, 45)],
        "display": display,
    }


if __name__ == "__main__":
    for img, rel in ((icon(), "textures/item/sieve.png"), (texture_3d(), "textures/item/sieve_3d.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
    path = ASSETS / "models/item/sieve_in_hand.json"
    path.write_text(json.dumps(model(), indent=2) + "\n")
    print("escrito", path.relative_to(ROOT))
