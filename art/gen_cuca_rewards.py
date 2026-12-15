"""Recompensas da Cuca: a Cabeça (bloco-troféu, modelo de bloco em cubos + textura) e o ícone da Escama.

Uso: python3 art/gen_cuca_rewards.py
A Cabeça é a cabeça do modelo da Cuca (art/gen_cuca.py) montada numa placa de madeira: crânio, focinho comprido de
boca aberta, dentes, arcos dos olhos, olhos cor de brasa, cabelo ralo. Frente = norte (-Z); a placa fica no fundo.
"""
import json
from pathlib import Path

from PIL import Image

from modelkit import Kit, ramp

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

SCALE = ramp("#0b1509", "#12210d", "#1b3212", "#264518", "#335a1f", "#447228", "#5b8a34", "#7aa548")
BELLY = ramp("#3e3a1e", "#5a5329", "#766e38", "#93894a", "#b0a662", "#c8c080")
HAIR = ramp("#4a4220", "#6b6130", "#8c8044", "#aa9e5c", "#c6bc7c", "#ddd6a0")
WOOD = ramp("#150c06", "#22140a", "#32200f", "#462d16", "#5c3d1f", "#74502b")
TRIM = ramp("#5a4410", "#806218", "#a88424", "#cfa838", "#f0d060")
BONE = ramp("#5e5743", "#888064", "#b0a888", "#d0c9aa", "#e8e3ca", "#f8f5e6")
MOUTH = ramp("#1c0508", "#30090d", "#4a1014", "#66191c", "#822626")
EYE = ramp("#8a2a04", "#c84c08", "#f07a14", "#ffa83a", "#ffe08a")

k = Kit(128, 128)
px = k.px


def p_scale(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, SCALE, 4)
    for y in range(0, h, 3):
        for x in range((y // 3) % 2 * 2, w, 4):
            if k.noise(x, y, sd, 2.0) > -0.3:
                k.shift(u, v, x, y, SCALE, -2)
                if x + 1 < w and y + 1 < h:
                    k.shift(u, v, x + 1, y + 1, SCALE, 1)


def p_scute(u, v, w, h, f):
    k.shade(u, v, w, h, f, SCALE, 2, grain=0.4)


def p_snout(u, v, w, h, f):
    p_scale(u, v, w, h, f)
    if f in ("east", "west", "north") and h >= 3:
        for x in range(w):
            px[u + x, v + h - 1] = MOUTH[1]


def p_belly(u, v, w, h, f):
    k.shade(u, v, w, h, f, BELLY, 3, grain=0.35)
    for y in range(2, h, 3):
        for x in range(w):
            k.shift(u, v, x, y, BELLY, -2)


def p_hair(u, v, w, h, f):
    k.shade(u, v, w, h, f, HAIR, 3, grain=0.3)
    if f not in ("up", "down"):
        for x in range(1, w, 2):
            for y in range(h):
                k.shift(u, v, x, y, HAIR, -2)


def p_wood(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, WOOD, 3, grain=0.8)
    if f in ("north", "south"):
        for y in range(h):                                        # veios na horizontal
            if k.noise(0, y, sd, 1.3) > 0.15:
                for x in range(w):
                    k.shift(u, v, x, y, WOOD, -1)


def p_trim(u, v, w, h, f):
    k.shade(u, v, w, h, f, TRIM, 2, grain=0.4)


def p_tooth(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 4, contrast=0.6, grain=0.2)


def p_mouth(u, v, w, h, f):
    k.shade(u, v, w, h, f, MOUTH, 2, grain=0.5)


def p_eye(u, v, w, h, f):
    k.fill(u, v, w, h, EYE[3])
    if f == "north":
        for y in range(h):
            px[u, v + y] = EYE[1]
            px[u + w - 1, v + y] = EYE[1]
            px[u + w // 2, v + y] = (10, 7, 12, 255)              # pupila em fenda
        px[u + 1, v] = EYE[4]


elements = []


def box(a, b, painter):
    """Um cubo de (x1, y1, z1) a (x2, y2, z2), em 16 avos de bloco."""
    size = tuple(b[i] - a[i] for i in range(3))
    cube = k.cube(a, size, painter)
    faces = {}
    for f, uv in cube["uv"].items():
        u1, v1 = uv["uv"][0] * 16 / k.UW, uv["uv"][1] * 16 / k.UH
        faces[f] = {"uv": [round(u1, 4), round(v1, 4), round(u1 + uv["uv_size"][0] * 16 / k.UW, 4),
                           round(v1 + uv["uv_size"][1] * 16 / k.UH, 4)], "texture": "#t"}
    elements.append({"from": list(a), "to": list(b), "faces": faces})


def pair(a, b, painter):
    box(a, b, painter)
    box((16 - b[0], a[1], a[2]), (16 - a[0], b[1], b[2]), painter)


# placa de madeira com friso dourado
box((2, 1, 15), (14, 15, 16), p_wood)
box((1.5, 0.5, 15.4), (14.5, 1.5, 16), p_trim)
box((1.5, 14.5, 15.4), (14.5, 15.5, 16), p_trim)
pair((1.5, 1.5, 15.4), (2.5, 14.5, 16), p_trim)
box((3.5, 2.5, 14.4), (12.5, 13.5, 15), p_wood)
# pescoço, crânio e bochechas
box((5, 4, 11.5), (11, 10.5, 14.4), p_scale)
box((4, 4.5, 6), (12, 11.5, 12), p_scale)
pair((3.4, 4.5, 7), (4, 8.5, 11), p_scale)
# arcos dos olhos e os olhos
pair((4.2, 11, 5.5), (7.4, 12.4, 8.4), p_scute)
pair((4.8, 9.6, 5.6), (6.9, 10.9, 6.1), p_eye)
# focinho (a ponta é mais larga), narinas e as placas de cima
box((5, 7, 0.5), (11, 9.4, 6.2), p_snout)
box((4.5, 7, -1.5), (11.5, 9.8, 1.2), p_snout)
pair((5.3, 9.8, -1.1), (7, 10.6, 0.5), p_scute)
for z in (2, 4.1):
    box((7.2, 9.4, z), (8.8, 10, z + 1.5), p_scute)
# dentes de cima, de fora, e as presas da frente
for z in (-0.6, 1.3, 2.9, 4.5):
    pair((4.6 if z < 1 else 5, 5.9, z), (5.3 if z < 1 else 5.7, 7, z + 0.7), p_tooth)
pair((5.8, 5.5, -1.7), (6.7, 7, -1), p_tooth)
# boca aberta: a goela, a mandíbula caída e os dentes de baixo
box((5.6, 5.2, 1), (10.4, 7, 6.5), p_mouth)
box((5.2, 3.2, -0.8), (10.8, 4.9, 7), p_snout)
box((5.8, 4.9, 0), (10.2, 5.3, 6.5), p_mouth)
for z in (0, 1.8, 3.6):
    pair((5.3, 4.9, z), (6, 5.9, z + 0.7), p_tooth)
box((5.5, 2.6, 6.2), (10.5, 4.6, 11.5), p_belly)
# cabelo ralo: topo, laterais e a cortina de trás
box((4.6, 11.5, 8.4), (11.4, 12.3, 12.6), p_hair)
pair((3.1, 3, 10.2), (4, 11.6, 12.8), p_hair)
box((3.8, 2.6, 12.6), (12.2, 12, 14.4), p_hair)
# verrugas
box((5, 11.5, 6.4), (6.2, 12.2, 7.6), p_scute)

for painter, u, v, w, h, f in k.jobs:
    painter(u, v, w, h, f)

DISPLAY = {
    "gui": {"rotation": [20, 205, 0], "translation": [0.5, -1, 0], "scale": [0.72, 0.72, 0.72]},
    "ground": {"translation": [0, 3, 0], "scale": [0.35, 0.35, 0.35]},
    "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, -5], "scale": [0.9, 0.9, 0.9]},
    "thirdperson_righthand": {"rotation": [75, 180, 0], "translation": [0, 3, 1], "scale": [0.45, 0.45, 0.45]},
    "thirdperson_lefthand": {"rotation": [75, 180, 0], "translation": [0, 3, 1], "scale": [0.45, 0.45, 0.45]},
    "firstperson_righthand": {"rotation": [0, 200, 0], "translation": [1, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "firstperson_lefthand": {"rotation": [0, 200, 0], "translation": [1, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "head": {"rotation": [0, 180, 0], "translation": [0, 6, 0], "scale": [1.2, 1.2, 1.2]},
}


def scale_icon():
    """Escama da Cuca: uma placa de couro em gota, com a quilha no meio, a borda escura e um brilho de canto."""
    rows = [
        "................",
        "......oooo......",
        "....ooDDDDoo....",
        "...oDDCCCCDDo...",
        "..oDCChBBCCCDo..",
        "..oDChBBKBBCDo..",
        ".oDCCBBBKBBCCDo.",
        ".oDCBBBAKABBCDo.",
        ".oDCBBAAKAABCDo.",
        ".oDCCBAAKAABCDo.",
        "..oDCBBAKABCDo..",
        "..oEDCBBKBCDEo..",
        "...oEDCBKCDEo...",
        "....oEDCKDEo....",
        ".....ooEEoo.....",
        ".......oo.......",
    ]
    pal = {"o": SCALE[0], "E": SCALE[1], "D": SCALE[2], "C": SCALE[4], "B": SCALE[5], "A": SCALE[6], "K": SCALE[3],
           "h": (214, 240, 170, 255)}
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                im.putpixel((x, y), pal[ch])
    return im


if __name__ == "__main__":
    model = {"parent": "minecraft:block/block", "textures": {"t": "terrabrasilis:block/cuca_head",
             "particle": "terrabrasilis:block/cuca_head"}, "elements": elements, "display": DISPLAY}
    (ASSETS / "models/block/cuca_head.json").write_text(json.dumps(model, indent=1) + "\n")
    k.tex.save(ASSETS / "textures/block/cuca_head.png")
    scale_icon().save(ASSETS / "textures/item/cuca_scale.png")
    print("cabeça:", len(elements), "cubos |", k.used())
