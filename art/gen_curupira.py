"""Gera o modelo GeckoLib do Curupira (Fatia 6): geometria, textura, glowmask, animações e o ícone do ovo.

Uso: python3 art/gen_curupira.py
Referência: conceito da Higgsfield (Z Image, estilo blocado): espírito da mata baixinho, cabelo laranja em chamas,
olhos amarelos, túnica de folhas grandes, colar de contas de madeira, bermuda de casca. Do folclore (e não do
conceito): pele morena e PÉS VIRADOS PARA TRÁS — o pé sai para +Z (as costas), o calcanhar fica na frente.
O modelo olha para o norte (-Z); 1 unidade = 1/16 de bloco; chão em y=0; ~22 de altura (cabelo incluso).
Sinais no jogo (GeckoLib): rotação X negativa leva o braço/perna para a FRENTE (conferido na Iara).
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX_W, TEX_H = 64, 64

# ---------------- paleta ----------------
SKIN = ["#9a5c34", "#7e4826", "#62361a"]           # morena: claro, médio, sombra
LEAF = ["#5fbf3a", "#3f9a2a", "#2c7a22", "#a6e36a"]  # túnica: claro, médio, escuro, nervura
BARK = ["#7a4e2a", "#5e3a1e", "#432812"]
FIRE = ["#ffe066", "#ffa020", "#f26414", "#c8380c"]  # do miolo à ponta
BEAD = ["#8a5a2b", "#5e3a1e"]
EYE = "#ffe84a"
MOUTH = "#4a2412"


def rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


# ---------------- geometria ----------------
class Packer:
    def __init__(self):
        self.x = self.y = self.row_h = 0

    def take(self, w, h):
        w, h = max(1, int(w)), max(1, int(h))
        if self.x + w > TEX_W:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        self.x += w
        self.row_h = max(self.row_h, h)
        assert self.y + h <= TEX_H, "textura cheia"
        return u, v, w, h


packer = Packer()
paint_jobs = []


def face_dims(size, face):
    sx, sy, sz = size
    return {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}[face]


def cube(origin, size, kind):
    uv = {}
    for f in ("north", "south", "east", "west", "up", "down"):
        w, h = face_dims(size, f)
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u, v], "uv_size": [w, h]}
        paint_jobs.append((kind, u, v, pw, ph, f))
    return {"origin": list(origin), "size": list(size), "uv": uv}


def bone(name, parent, pivot, cubes=()):
    b = {"name": name, "pivot": list(pivot)}
    if parent:
        b["parent"] = parent
    if cubes:
        b["cubes"] = list(cubes)
    return b


bones = [
    bone("root", None, [0, 0, 0]),
    # pernas: canela de pele, bermuda de casca em cima, PÉ VIRADO PARA TRÁS (sai para +Z)
    bone("leg_left", "root", [1.5, 7, 0], [cube([0.5, 1, -1], [2, 4, 2], "skin"), cube([0.25, 5, -1.25], [2.5, 2, 2.5], "bark"),
                                           cube([0.5, 0, -1], [2, 1, 4], "foot")]),
    bone("leg_right", "root", [-1.5, 7, 0], [cube([-2.5, 1, -1], [2, 4, 2], "skin"), cube([-2.75, 5, -1.25], [2.5, 2, 2.5], "bark"),
                                             cube([-2.5, 0, -1], [2, 1, 4], "foot")]),
    # tronco: túnica de folhas (com barra mais larga) e colar de contas na frente
    bone("body", "root", [0, 7, 0], [cube([-3, 8, -2], [6, 6, 4], "leaf"), cube([-3.5, 6.5, -2.5], [7, 2, 5], "leaf_hem"),
                                     cube([-2, 12, -2.5], [4, 1, 1], "beads")]),
    bone("head", "body", [0, 14, 0], [cube([-3, 14, -3], [6, 6, 6], "head")]),
    # cabelo de fogo: capa, nuca e chamas que sobem
    bone("hair", "head", [0, 20, 0], [
        cube([-3.5, 18, -3.5], [7, 3, 7], "fire_cap"),
        cube([-3.5, 14.5, 2.5], [7, 4, 1.5], "fire_cap"),
        cube([-2.5, 21, -2.5], [2, 2, 2], "flame"),
        cube([0.5, 21, -1], [2, 3, 2], "flame"),
        cube([-1, 21, 1], [2, 2, 2], "flame"),
        cube([-0.5, 23, -0.5], [1, 2, 1], "flame_tip"),
        cube([1, 24, -0.5], [1, 1, 1], "flame_tip"),
    ]),
    bone("arm_left", "body", [4, 13.5, 0], [cube([3, 8, -1], [2, 6, 2], "skin"), cube([2.75, 11.5, -1.25], [2.5, 2.5, 2.5], "leaf")]),
    bone("arm_right", "body", [-4, 13.5, 0], [cube([-5, 8, -1], [2, 6, 2], "skin"), cube([-5.25, 11.5, -1.25], [2.5, 2.5, 2.5], "leaf")]),
]

geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.curupira", "texture_width": TEX_W, "texture_height": TEX_H,
                        "visible_bounds_width": 2, "visible_bounds_height": 2.5, "visible_bounds_offset": [0, 1, 0]},
        "bones": bones,
    }],
}

# ---------------- textura ----------------
tex = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
glow = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
px, gx = tex.load(), glow.load()


def put(x, y, color, glowing=False):
    px[x, y] = rgba(color)
    if glowing:
        gx[x, y] = rgba(color)


def paint_skin(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, SKIN[2] if face == "down" else (SKIN[1] if x == 0 else SKIN[0]))


def paint_foot(u, v, w, h, face):
    # pé de pele com dedos escuros na ponta de TRÁS (face sul = os dedos)
    for y in range(h):
        for x in range(w):
            c = SKIN[1]
            if face == "south" or (face == "up" and y == h - 1):
                c = SKIN[2] if x % 2 == 0 else SKIN[0]
            put(u + x, v + y, c)


def paint_bark(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, BARK[(x * 3 + y) % 3])


def paint_leaf(u, v, w, h, face, hem=False):
    for y in range(h):
        for x in range(w):
            c = LEAF[(x + y * 2) % 3]
            if x % 3 == 1 and face in ("north", "south"):
                c = LEAF[3] if y % 2 == 0 else LEAF[1]  # nervuras das folhas
            if hem and y == h - 1 and x % 2 == 0:
                c = LEAF[2]  # barra recortada
            put(u + x, v + y, c)


def paint_beads(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, BEAD[x % 2])


def paint_head(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, SKIN[0] if y < 4 else SKIN[1])
    if face == "north":
        for x in range(w):
            put(u + x, v, FIRE[2], True)  # franja de fogo
        put(u + 1, v + 2, EYE, True); put(u + 4, v + 2, EYE, True)
        put(u + 1, v + 1, SKIN[2]); put(u + 4, v + 1, SKIN[2])  # sobrancelhas arteiras
        put(u + 2, v + 4, MOUTH); put(u + 3, v + 4, MOUTH)
    elif face in ("south", "up"):
        for y in range(h):
            for x in range(w):
                put(u + x, v + y, FIRE[(x + y) % 3 + 1], True)


def paint_fire(u, v, w, h, face, tip=False):
    for y in range(h):
        for x in range(w):
            if tip:
                c = FIRE[0] if (x + y) % 2 == 0 else FIRE[1]
            else:
                c = FIRE[min(3, (y + (x % 2)) % 4)] if face != "up" else FIRE[(x + y) % 2]
            put(u + x, v + y, c, True)


for kind, u, v, w, h, face in paint_jobs:
    if kind == "skin":
        paint_skin(u, v, w, h, face)
    elif kind == "foot":
        paint_foot(u, v, w, h, face)
    elif kind == "bark":
        paint_bark(u, v, w, h, face)
    elif kind == "leaf":
        paint_leaf(u, v, w, h, face)
    elif kind == "leaf_hem":
        paint_leaf(u, v, w, h, face, hem=True)
    elif kind == "beads":
        paint_beads(u, v, w, h, face)
    elif kind == "head":
        paint_head(u, v, w, h, face)
    elif kind in ("fire_cap", "flame"):
        paint_fire(u, v, w, h, face)
    elif kind == "flame_tip":
        paint_fire(u, v, w, h, face, tip=True)


# ---------------- animações ----------------
def sway(period_deg, amp, phase=0):
    return f"math.sin(query.anim_time*{period_deg} + {phase})*{amp}"


FLAMES = {"hair": {"scale": {"0.0": [1, f"1 + {sway(720, 0.08)}", 1]}}}

anims = {
    "format_version": "1.8.0",
    "animations": {
        "idle": {"loop": True, "animation_length": 2.0, "bones": dict(FLAMES, **{
            "head": {"rotation": {"0.0": [sway(180, 3), sway(90, 8), 0]}},
            "arm_left": {"rotation": {"0.0": [0, 0, f"-4 + {sway(180, 2)}"]}},
            "arm_right": {"rotation": {"0.0": [0, 0, f"4 - {sway(180, 2)}"]}},
        })},
        "walk": {"loop": True, "animation_length": 0.6, "bones": dict(FLAMES, **{
            "leg_left": {"rotation": {"0.0": [sway(600, 35), 0, 0]}},
            "leg_right": {"rotation": {"0.0": [sway(600, 35, 180), 0, 0]}},
            "arm_left": {"rotation": {"0.0": [sway(600, 30, 180), 0, 0]}},
            "arm_right": {"rotation": {"0.0": [sway(600, 30), 0, 0]}},
        })},
        "run": {"loop": True, "animation_length": 0.4, "bones": dict(FLAMES, **{
            "body": {"rotation": {"0.0": [-12, 0, 0]}},
            "leg_left": {"rotation": {"0.0": [sway(900, 55), 0, 0]}},
            "leg_right": {"rotation": {"0.0": [sway(900, 55, 180), 0, 0]}},
            "arm_left": {"rotation": {"0.0": [sway(900, 50, 180), 0, -10]}},
            "arm_right": {"rotation": {"0.0": [sway(900, 50), 0, 10]}},
        })},
        # arranhão com as duas mãos para a frente (X negativo = para a frente)
        "attack": {"animation_length": 0.5, "bones": {
            "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-140, 0, 20], "0.3": [-40, 0, -10], "0.5": [0, 0, 0]}},
            "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.1": [0, 0, 0], "0.25": [-140, 0, -20], "0.4": [-40, 0, 10],
                                      "0.5": [0, 0, 0]}}}},
        # chama os bichos: braços para o alto, cabeça para trás
        "summon": {"animation_length": 1.0, "bones": {
            "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.3": [-170, 0, 25], "0.8": [-170, 0, 25], "1.0": [0, 0, 0]}},
            "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.3": [-170, 0, -25], "0.8": [-170, 0, -25], "1.0": [0, 0, 0]}},
            "head": {"rotation": {"0.0": [0, 0, 0], "0.3": [-25, 0, 0], "0.8": [-25, 0, 0], "1.0": [0, 0, 0]}}}},
        # aceita a oferenda: estende os braços e balança a cabeça contente
        "accept_offering": {"animation_length": 1.0, "bones": {
            "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.25": [-70, 0, 0], "0.75": [-70, 0, 0], "1.0": [0, 0, 0]}},
            "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.25": [-70, 0, 0], "0.75": [-70, 0, 0], "1.0": [0, 0, 0]}},
            "head": {"rotation": {"0.0": [0, 0, 0], "0.4": [15, 0, 0], "0.55": [0, 0, 0], "0.7": [15, 0, 0], "1.0": [0, 0, 0]}}}},
    },
}


# ---------------- ícone do ovo ----------------
EGG = [
    "................",
    "......FFF.......",
    ".....FfFfF......",
    "....ffffff......",
    "....ssssss......",
    "...sseesees.....",
    "...ssssssss.....",
    "...gggggggg.....",
    "...gGggGggg.....",
    "...gggggggg.....",
    "...ggGgggGg.....",
    "....gggggg......",
    "....bbbbbb......",
    ".....ssss.......",
    "................",
    "................",
]
EGG_P = {"F": FIRE[0], "f": FIRE[2], "s": SKIN[0], "e": EYE, "g": LEAF[1], "G": LEAF[3], "b": BARK[0]}


def egg_icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = img.load()
    for y, row in enumerate(EGG):
        for x, ch in enumerate(row):
            if ch != ".":
                p[x, y] = rgba(EGG_P[ch])
    return img


if __name__ == "__main__":
    out = {
        ASSETS / "geckolib/models/entity/curupira.geo.json": geo,
        ASSETS / "geckolib/animations/entity/curupira.animation.json": anims,
    }
    for path, data in out.items():
        path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")
        print("escrito", path.relative_to(ROOT))
    for img, rel in ((tex, "textures/entity/curupira.png"), (glow, "textures/entity/curupira_glowmask.png"),
                     (egg_icon(), "textures/item/curupira_spawn_egg.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
