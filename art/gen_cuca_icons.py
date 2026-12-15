"""Caldeirão da Cuca (modelo de bloco em cubos + textura) e os ícones dos efeitos Enraizado, Encantado e Sem Voo.

Uso: python3 art/gen_cuca_icons.py
"""
import json
from pathlib import Path

from PIL import Image

from modelkit import Kit, ramp

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/terrabrasilis"

IRON = ramp("#08080b", "#111116", "#1b1b22", "#272730", "#35353f", "#474752", "#5d5d69")
BREW = ramp("#0c2a10", "#14471a", "#1f6a25", "#2f9133", "#4cb848", "#7fdc6a", "#c4f7a4")
BONE = ramp("#5e5743", "#888064", "#b0a888", "#d0c9aa", "#e8e3ca")

k = Kit(128, 128)
px = k.px


def p_iron(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, IRON, 3, grain=0.9)
    for y in range(h):                                    # ferrugem e batidas
        for x in range(w):
            if k.noise(x, y, sd + 40, 2.0) > 0.6:
                k.shift(u, v, x, y, IRON, 1)


def p_belly(u, v, w, h, f):
    p_iron(u, v, w, h, f)
    if f not in ("up", "down") and h >= 10:               # runas riscadas numa faixa e o caldo que escorreu
        y0 = h // 2
        for x in range(2, w - 2):
            px[u + x, v + y0 - 3] = IRON[1]
            px[u + x, v + y0 + 3] = IRON[1]
        for i, x in enumerate(range(4, w - 4, 5)):
            for dx, dy in ((0, -1), (0, 0), (0, 1), (1, -1 if i % 2 else 1), (-1, 0 if i % 3 else 1)):
                px[u + x + dx, v + y0 + dy] = BREW[2 + i % 2]
        for x in (5, w - 8):
            for y in range(0, 3 + (x % 3)):
                px[u + x, v + y] = BREW[3]


def p_rim(u, v, w, h, f):
    k.shade(u, v, w, h, f, IRON, 4, grain=0.5)


def p_brew(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, BREW, 3, contrast=0.2, grain=1.4)
    if f == "up":
        for bx, by, r in ((6, 5, 2), (16, 9, 3), (9, 17, 2), (19, 19, 2), (13, 13, 1), (4, 12, 1)):
            for y in range(-r, r + 1):
                for x in range(-r, r + 1):
                    if 0 <= bx + x < w and 0 <= by + y < h and x * x + y * y <= r * r:
                        px[u + bx + x, v + by + y] = BREW[5] if x * x + y * y < r * r - 1 else BREW[4]
            if bx - 1 >= 0 and by - 1 >= 0:
                px[u + bx - 1, v + by - 1] = BREW[6]


def p_bone(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 3, contrast=0.6, grain=0.3)


elements = []


def box(a, b, painter):
    cube = k.cube(a, tuple(b[i] - a[i] for i in range(3)), painter)
    faces = {}
    for f, uv in cube["uv"].items():
        u1, v1 = uv["uv"][0] * 16 / k.UW, uv["uv"][1] * 16 / k.UH
        faces[f] = {"uv": [round(u1, 4), round(v1, 4), round(u1 + uv["uv_size"][0] * 16 / k.UW, 4),
                           round(v1 + uv["uv_size"][1] * 16 / k.UH, 4)], "texture": "#t"}
    elements.append({"from": list(a), "to": list(b), "faces": faces})


for x in (2, 11):                                         # quatro pés
    for z in (2, 11):
        box((x, 0, z), (x + 3, 2, z + 3), p_rim)
box((2, 1.5, 2), (14, 3.5, 14), p_iron)                   # fundo mais estreito
box((1, 3, 1), (15, 11, 15), p_belly)                     # bojo
box((0, 11, 0), (16, 13, 2), p_rim)                       # a borda, em quatro peças
box((0, 11, 14), (16, 13, 16), p_rim)
box((0, 11, 2), (2, 13, 14), p_rim)
box((14, 11, 2), (16, 13, 14), p_rim)
box((2, 11.4, 2), (14, 12.2, 14), p_brew)                 # o caldo
box((0.2, 6, 6), (1, 9, 10), p_rim)                       # argolas
box((15, 6, 6), (15.8, 9, 10), p_rim)
box((5, 12.2, 3.5), (6, 14.6, 4.5), p_bone)               # um osso espetado no caldo
box((4.5, 14.2, 3.2), (6.5, 15.2, 4.8), p_bone)


def effect(rows, pal):
    im = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                im.putpixel((x, y), pal[ch])
    return im


def hx(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


ROOTED = [      # raízes subindo e fechando em volta de um pé
    "..................",
    "..................",
    ".......bBBb.......",
    ".......bBBb.......",
    "..o....bBBb....o..",
    "..oR...bBBb...Ro..",
    "..oRr..bBBb..rRo..",
    "...oRr.bBBb.rRo...",
    "...oRRrbBBbrRRo...",
    "....oRRrrrrRRo....",
    "..o..oRRggRRo..o..",
    "..oR..oRRRRo..Ro..",
    "..oRr.oRggRo.rRo..",
    "...oRrrRRRRrrRo...",
    "....oRRRggRRRo....",
    ".oooRRgRRRRgRRooo.",
    ".oRRRRRRRRRRRRRRo.",
    ".oooooooooooooooo.",
]
ROOTED_PAL = {"o": hx("#1d1206"), "R": hx("#6b4420"), "r": hx("#8f6230"), "g": hx("#4e7a27"), "B": hx("#c9a27c"), "b": hx("#8a6a4c")}
SPELLBOUND = [  # olho fechado, cílios para baixo, e as notas da cantiga
    "..................",
    "...........nn.....",
    "...........n.n....",
    "....nn.....n......",
    "....n.n..nnn......",
    "....n....nnn......",
    "..nnn.............",
    "..nnn.............",
    "..................",
    ".pP............Pp.",
    "..pPP........PPp..",
    "...pPPPPPPPPPPp...",
    "....ppPPPPPPpp....",
    "...p..pppppp..p...",
    "..p..p..pp..p..p..",
    ".....p..pp..p.....",
    "..................",
    "..................",
]
SPELLBOUND_PAL = {"P": hx("#c9a0f2"), "p": hx("#6a3fa0"), "n": hx("#f4e27a")}
GROUNDED = [    # asa caída presa por uma corrente
    "..................",
    "..oooo............",
    ".oWWWWoo..........",
    ".oWwWWWWoo........",
    ".oWWwWWWWWoo......",
    "..oWWwwWWWWWo.....",
    "..oWwWWwwWWWWo....",
    "...oWWwWWWwWWo....",
    "...oWwWWwWWWo.....",
    "....oWWwWWoo..cc..",
    "....oWwWoo...c..c.",
    ".....oWo..cc.c..c.",
    ".....oo..c..c.cc..",
    ".........c..c.....",
    "......cc..cc......",
    ".....c..c.........",
    ".....c..c.........",
    "......cc..........",
]
GROUNDED_PAL = {"o": hx("#3a4150"), "W": hx("#e8ecf4"), "w": hx("#a9b4c8"), "c": hx("#8a8f9c")}

if __name__ == "__main__":
    for painter, u, v, w, h, f in k.jobs:
        painter(u, v, w, h, f)
    model = {"parent": "minecraft:block/block", "textures": {"t": "terrabrasilis:block/cuca_cauldron",
             "particle": "terrabrasilis:block/cuca_cauldron"}, "elements": elements}
    (ASSETS / "models/block/cuca_cauldron.json").write_text(json.dumps(model, indent=1) + "\n")
    k.tex.save(ASSETS / "textures/block/cuca_cauldron.png")
    effect(ROOTED, ROOTED_PAL).save(ASSETS / "textures/mob_effect/rooted.png")
    effect(SPELLBOUND, SPELLBOUND_PAL).save(ASSETS / "textures/mob_effect/spellbound.png")
    effect(GROUNDED, GROUNDED_PAL).save(ASSETS / "textures/mob_effect/grounded.png")
    print("caldeirão:", len(elements), "cubos |", k.used())
