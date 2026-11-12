"""Gera o modelo GeckoLib do Saci (geometria + textura), redesenhado a partir do conceito do Higgsfield.

Uso: python3 art/gen_saci.py
Mantém os ossos usados pelas animações (root, leg, body, arm_right, arm_left, head, hat, hat_tip, pipe),
então geckolib/animations/entity/saci.animation.json continua valendo.
Novidades: gorro pontudo de ponta caída, cabelo, rosto maroto (sobrancelhas, sorriso com dentes),
bermudão vermelho, perna com pé, cachimbo.
O modelo olha para o norte (-Z); 1 unidade = 1 pixel de textura; chão em y=0.
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX_W, TEX_H = 128, 128
rng = random.Random(1111)

SKIN = ["#5e301c", "#6e3a22", "#7a4128", "#8a4b2e", "#995534"]  # escuro → claro
RED = ["#7a0a0e", "#a00e14", "#c8131a", "#e01b22", "#ff3a3a"]
HAIR = ["#140c08", "#1e140e", "#2a1c12"]
WOOD = ["#4a2a12", "#6b3e1c", "#8a5426", "#b07a3a"]
P = {"W": "#f4f2ea", "K": "#1a0f0a", "M": "#4a0c0c", "T": "#ffffff", "R": "#c0404a", "S": "#d8d8d8"}


def rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


# ---------------- geometria (UV por face) ----------------
class Packer:
    def __init__(self):
        self.x = self.y = self.row_h = 0

    def take(self, w, h):
        w, h = max(1, round(w)), max(1, round(h))
        if self.x + w > TEX_W:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        self.x += w
        self.row_h = max(self.row_h, h)
        assert self.y + h <= TEX_H, "textura cheia"
        return u, v, w, h


packer = Packer()
jobs = []  # (pintor, u, v, w, h, face)
ALL = ("north", "south", "east", "west", "up", "down")


def face_dims(size, face):
    sx, sy, sz = size
    return {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}[face]


def cube(origin, size, painter, faces=ALL, **extra):
    uv = {}
    for f in faces:
        w, h = face_dims(size, f)
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u, v], "uv_size": [w, h]}
        jobs.append((painter, u, v, pw, ph, f))
    c = {"origin": list(origin), "size": list(size), "uv": uv}
    c.update(extra)
    return c


# ---------------- pintores ----------------
tex = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
px = tex.load()


def put(x, y, color):
    px[x, y] = rgba(color) if isinstance(color, str) else color


def mottled(u, v, w, h, ramp, weights=(1, 3, 4, 2, 0), shade_bottom=True):
    """Pele/tecido "em pixels" como no conceito: tons sorteados, mais escuro embaixo."""
    for y in range(h):
        for x in range(w):
            k = rng.choices(range(len(ramp)), weights=weights[:len(ramp)])[0]
            if shade_bottom and y >= h - 1 and h > 2:
                k = max(0, k - 1)
            put(u + x, v + y, ramp[k])


def skin(u, v, w, h, face):
    mottled(u, v, w, h, SKIN, weights=(0, 2, 10, 2, 1) if face != "down" else (4, 3, 1, 0, 0))


def red(u, v, w, h, face):
    mottled(u, v, w, h, RED, weights=(0, 1, 10, 2, 1) if face != "down" else (3, 4, 1, 0, 0))


def hair(u, v, w, h, face):
    mottled(u, v, w, h, HAIR, weights=(2, 4, 2), shade_bottom=False)
    if face in ("east", "west", "south"):  # pontas do cabelo irregulares embaixo
        for x in range(w):
            if rng.random() < 0.45:
                px[u + x, v + h - 1] = (0, 0, 0, 0)


def wood(u, v, w, h, face):
    mottled(u, v, w, h, WOOD, weights=(1, 3, 3, 1), shade_bottom=False)
    if face == "up" and w >= 2 and h >= 2:  # boca do fornilho: brasa
        put(u + w // 2, v + h // 2, "#ff8a2a")


FACE = [  # frente da cabeça (8x8), de cima para baixo
    "HHHHHHHH",
    "HsHHHsHH",
    "KKKssKKK",  # sobrancelhas marotas
    "sWKssKWs",
    "ssssssss",
    "sMssssMs",  # cantos do sorriso para cima
    "sMTTTTMs",
    "ssMMMMss",
]


def head(u, v, w, h, face):
    skin(u, v, w, h, face)
    if face == "north":
        for y, row in enumerate(FACE):
            for x, ch in enumerate(row):
                if ch == "H":
                    put(u + x, v + y, rng.choice(HAIR))
                elif ch != "s":
                    put(u + x, v + y, P[ch])
        put(u + 4, v + 4, SKIN[0])  # sombra do nariz
    elif face in ("east", "west"):
        for x in range(w):
            put(u + x, v, rng.choice(HAIR))
            put(u + x, v + 1, rng.choice(HAIR))
        for x in range(w // 2, w):  # costeleta e nuca
            put(u + x, v + 2, rng.choice(HAIR))
        put(u + w // 2 - 1, v + 4, SKIN[0])  # orelha
    elif face == "south":
        for y in range(4):
            for x in range(w):
                put(u + x, v + y, rng.choice(HAIR))


def torso(u, v, w, h, face):
    skin(u, v, w, h, face)
    if face == "north":  # peito e umbigo
        for x in (2, 5):
            put(u + x, v + 3, SKIN[1])
        put(u + w // 2, v + 3, SKIN[0])
        put(u + w // 2 - 1, v + h - 2, SKIN[0])


def shorts(u, v, w, h, face):
    red(u, v, w, h, face)
    if face in ("north", "south", "east", "west"):
        for x in range(w):  # cós mais claro
            put(u + x, v, RED[4] if x % 2 else RED[3])
        if face == "north" and w > 4:  # dobra do meio
            for y in range(2, h):
                put(u + w // 2, v + y, RED[1])


def hat(u, v, w, h, face):
    red(u, v, w, h, face)
    if face in ("north", "south", "east", "west") and h >= 2:
        for x in range(w):  # aba dobrada mais escura embaixo
            put(u + x, v + h - 1, RED[1])


def foot(u, v, w, h, face):
    mottled(u, v, w, h, SKIN, weights=(3, 4, 2, 0, 0), shade_bottom=False)


# ---------------- modelo ----------------
bones = [{"name": "root", "pivot": [0, 0, 0]}]

# perna única: coxa dentro do bermudão, canela e pé virado para a frente
bones.append({"name": "leg", "parent": "root", "pivot": [0, 8, 0], "cubes": [
    cube((-1.5, 1, -1.5), (3, 7, 3), skin),
    cube((-1.5, 0, -3.5), (3, 1.5, 5), foot),
    cube((-2.2, 5, -2.2), (4.4, 3, 4.4), shorts),  # boca do bermudão
]})

bones.append({"name": "body", "parent": "root", "pivot": [0, 8, 0], "cubes": [
    cube((-4, 7.5, -2.5), (8, 5, 5), shorts),     # bermudão
    cube((-3.5, 12, -2), (7, 10, 4), torso),      # tronco de moleque, mais estreito que a cabeça
]})

# braços abertos no ombro (~12°; no GeckoLib o Z é o inverso do preview do Blockbench) para a mão não grudar no bermudão; as animações somam em cima dessa pose
for side, x0, px_, roll in (("arm_right", 3.8, 5, -12), ("arm_left", -6.3, -5, 12)):
    bones.append({"name": side, "parent": "body", "pivot": [px_, 21, 0], "rotation": [0, 0, roll], "cubes": [
        cube((x0, 11.5, -1.25), (2.5, 10, 2.5), skin),
    ]})

bones.append({"name": "head", "parent": "body", "pivot": [0, 22, 0], "cubes": [
    cube((-4, 22, -4), (8, 8, 8), head),
    cube((-4.3, 25, -3), (8.6, 3.5, 7.4), hair, faces=("east", "west", "south")),
    cube((-0.5, 25.5, -4.6), (1, 1, 0.6), skin),  # nariz
]})

# gorro: aba enrolada + copa; a ponta sobe para trás e cai de lado (como no conceito)
bones.append({"name": "hat", "parent": "head", "pivot": [0, 30, 0], "cubes": [
    cube((-4.6, 28, -4.6), (9.2, 2.6, 9.2), hat),
    cube((-4, 30.6, -3.8), (8, 2.6, 7.8), red),
]})
bones.append({"name": "hat_tip", "parent": "hat", "pivot": [0, 33, 0], "cubes": [
    cube((-3.2, 33, -2.8), (6.4, 2, 5.6), red),
    cube((-4.8, 34.6, -2), (4.6, 2, 4.2), red),
    cube((-7, 35.6, -1.5), (3.6, 1.8, 3.2), red),
    cube((-8.4, 33.4, -1.2), (2.6, 2.6, 2.6), red),
    cube((-8.6, 31.4, -0.8), (1.8, 2, 1.8), red),
]})

# cachimbo no canto da boca (a fumaça fica para as partículas do jogo)
bones.append({"name": "pipe", "parent": "head", "pivot": [3, 23.8, -4], "cubes": [
    cube((2.6, 23.4, -7), (0.8, 0.8, 3.1), wood),
    cube((2.2, 22.6, -8.6), (1.6, 2, 1.6), wood),
]})

geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.saci", "texture_width": TEX_W, "texture_height": TEX_H,
                        "visible_bounds_width": 2, "visible_bounds_height": 3.5,
                        "visible_bounds_offset": [0, 1.25, 0]},
        "bones": bones,
    }],
}

for painter, u, v, w, h, face in jobs:
    painter(u, v, w, h, face)

if __name__ == "__main__":
    p = ASSETS / "geckolib/models/entity/saci.geo.json"
    p.write_text(json.dumps(geo, indent=2, ensure_ascii=False) + "\n")
    print("escrito", p.relative_to(ROOT))
    t = ASSETS / "textures/entity/saci.png"
    tex.save(t)
    print("escrito", t.relative_to(ROOT))
