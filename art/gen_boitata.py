"""Gera o modelo GeckoLib do Boitatá (Fatia 2): geometria, textura, glowmask e animações.

Uso: python3 art/gen_boitata.py
Visual "fogo vivo" (conceito 2 do Higgsfield, escolhido pelo usuário): uma cobra feita de fogo — gomos de
chama (miolo amarelo, bordas laranja/vermelhas) com um núcleo de brasa escura, labaredas tremulando em cima
de cada gomo, olhos de farol, língua bifurcada de fogo e o rabo terminando numa voluta de chama.
Tudo brilha no escuro (glowmask = textura inteira).
Serpente gigante, como na lenda (Simões Lopes Neto): 14 gomos, ~18 blocos com a escala 2 do renderer, e olhos
nos flancos — o Boitatá come os olhos dos bichos mortos e fica cheio de olhos brilhando pelo corpo.
O modelo olha para o norte (-Z); 1 unidade = 1/16 de bloco; chão em y=0.
Ossos: root → head, segment_1 → ... → segment_14 (cada gomo segue o anterior); flame_N (filho de
segment_N) só carrega as labaredas, que tremulam no controlador "flames" (animação "flicker").
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX_W, TEX_H = 256, 128

rng = random.Random(20261111)

# ---------------- paleta ----------------
FIRE = ["#fff6c8", "#ffe066", "#ffc23a", "#ff9a2a", "#ff6a1a", "#e0401a", "#b8261a"]  # centro → borda
CORE = ["#2a0a06", "#3e1008", "#5a1a0c"]                                              # brasa escura
EMBER = ["#ff6a1a", "#ffb02e"]
EYE = ["#ffffff", "#fff8d8", "#ffe680"]
SNAKE_EYE = ["#eef7ff", "#a9cfe8", "#0e1420"]  # branco-azulado, sombra azul, fenda da pupila
FLAME = ["#fff3b0", "#ffd23a", "#ff9a2a", "#ff6a1a", "#d9311a"]


def rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


# ---------------- geometria ----------------
class Packer:
    """Empacota retângulos de UV em prateleiras."""

    def __init__(self):
        self.x = self.y = self.row_h = 0

    def take(self, w, h):
        w, h = max(1, int(round(w))), max(1, int(round(h)))
        if self.x + w > TEX_W:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        self.x += w
        self.row_h = max(self.row_h, h)
        assert self.y + h <= TEX_H, "textura cheia"
        return u, v, w, h


packer = Packer()
paint_jobs = []  # (kind, u, v, w, h, face)


def face_dims(size, face):
    sx, sy, sz = size
    return {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}[face]


def cube(origin, size, kind, faces=("north", "south", "east", "west", "up", "down")):
    uv = {}
    for f in faces:
        w, h = face_dims(size, f)
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u, v], "uv_size": [w, h]}
        paint_jobs.append((kind, u, v, pw, ph, f))
    return {"origin": list(origin), "size": list(size), "uv": uv}


def flame_cross(cx, y, z0, w, length, height):
    """Duas labaredas cruzadas (planos de espessura 0) em cima de um gomo."""
    return [
        cube((cx, y, z0 + 1), (0, height, length - 2), "flame", faces=("east", "west")),
        cube((cx - (w - 2) / 2, y, z0 + length / 2), (w - 2, height * 0.8, 0), "flame", faces=("north", "south")),
    ]


bones = [{"name": "root", "pivot": [0, 0, 0]}]

# cabeça: bloco de fogo com focinho, olhos de farol, labareda no cocuruto e língua bifurcada
head = [
    cube((-7, 1, -14), (14, 10, 13), "head"),        # olhões pintados chapados na frente
    cube((-5.5, 0.5, -17.5), (11, 4.5, 4), "snout"),
    cube((0, 1.6, -22.5), (0, 3, 5), "tongue", faces=("east", "west")),
    cube((-1.5, 2.6, -22.5), (3, 0, 5), "tongue", faces=("up", "down")),
]
head += flame_cross(0, 11, -14, 14, 13, 11)
bones.append({"name": "head", "parent": "root", "pivot": [0, 6, -1], "cubes": head})

WIDTH = [15, 15, 15, 15, 14, 14, 13, 12, 11, 10, 9, 8, 7, 6]
HEIGHT = [12, 12, 12, 12, 11, 11, 10, 10, 9, 8, 7, 7, 6, 5]
LENGTH = [10, 10, 10, 10, 9, 9, 9, 9, 8, 8, 8, 7, 7, 7]
FLAME_H = [11, 11, 11, 11, 10, 10, 10, 9, 9, 8, 8, 7, 7, 6]
SEGMENTS = len(WIDTH)
GAP = 0.6  # fresta entre os gomos, como no conceito
z = -1
for i in range(SEGMENTS):
    w, h, ln = WIDTH[i], HEIGHT[i], LENGTH[i]
    seg = f"segment_{i + 1}"
    bones.append({"name": seg, "parent": "root" if i == 0 else f"segment_{i}",
                  "pivot": [0, h / 2, z], "cubes": [cube((-w / 2, 0, z + GAP / 2), (w, h, ln - GAP), "fire_core")]})
    flames = flame_cross(0, h, z, w, ln, FLAME_H[i])
    if i == SEGMENTS - 1:  # voluta de fogo na ponta do rabo
        flames.append(cube((0, 1, z + ln - 1), (0, 11, 8), "wisp", faces=("east", "west")))
    bones.append({"name": f"flame_{i + 1}", "parent": seg, "pivot": [0, h, z + ln / 2], "cubes": flames})
    z += ln

geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.boitata", "texture_width": TEX_W, "texture_height": TEX_H,
                        "visible_bounds_width": 10, "visible_bounds_height": 3,
                        "visible_bounds_offset": [0, 1, 0]},
        "bones": bones,
    }],
}

# ---------------- textura ----------------
tex = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
tp = tex.load()


def put(x, y, color):
    tp[x, y] = rgba(color) if isinstance(color, str) else color


def paint_fire(u, v, w, h, face, core=False):
    """Bloco de fogo: miolo claro, bordas laranja/vermelhas, com pixels tremidos; núcleo de brasa nos lados."""
    cx, cy = (w - 1) / 2, (h - 1) / 2
    for y in range(h):
        for x in range(w):
            d = max(abs(x - cx) / max(1, w / 2), abs(y - cy) / max(1, h / 2))  # 0 centro → 1 borda
            if face == "down":
                d = min(1.0, d + 0.35)
            k = int(d * (len(FIRE) - 1) + rng.uniform(-0.9, 0.9))
            put(u + x, v + y, FIRE[max(0, min(len(FIRE) - 1, k))])
    if core and face in ("east", "west") and h >= 8:
        # nos gomos grossos, um olho roubado no flanco, direto no fogo
        paint_flank_eye(u + int(round(cx)) - 1, v + int(round(cy)) - 2)
    elif core and face in ("east", "west") and w >= 5 and h >= 5:
        # nos gomos finos do rabo, só um núcleo de brasa escura com fagulhas
        r = min(w, h) * 0.3
        for y in range(h):
            for x in range(w):
                dd = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                if dd <= r:
                    put(u + x, v + y, rng.choice(EMBER) if rng.random() < 0.18 else CORE[0 if dd < r * 0.6 else 1])
                elif dd <= r + 1:
                    put(u + x, v + y, FIRE[6])


FLANK_EYE = [  # olho de cobra do flanco: amêndoa em pé, branco-azulada, com a fenda da pupila
    ".oo.",
    "oWWo",
    "oWko",
    "oBko",
    ".oo.",
]


def paint_flank_eye(x0, y0):
    colors = {"o": CORE[0], "W": SNAKE_EYE[0], "B": SNAKE_EYE[1], "k": SNAKE_EYE[2]}
    for y, row in enumerate(FLANK_EYE):
        for x, ch in enumerate(row):
            if ch != ".":
                put(x0 + x, y0 + y, colors[ch])


def paint_head(u, v, w, h, face):
    """Cabeça de fogo; na frente, olhos de cobra chapados: amendoados, inclinados para o meio (cara de bravo),
    brancos-azulados e com pupila em fenda — como na arte de referência do usuário."""
    paint_fire(u, v, w, h, face)
    if face != "north":
        return
    left = [  # olho da esquerda (canto de dentro mais baixo); o da direita é o espelho
        "ooo...",
        "oWWo..",
        "oWBkoo",
        ".oBkWo",
        "..oooo",
    ]
    colors = {"o": CORE[0], "W": SNAKE_EYE[0], "B": SNAKE_EYE[1], "k": SNAKE_EYE[2]}
    top = 1
    for y, row in enumerate(left):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            put(u + 1 + x, v + top + y, colors[ch])          # esquerdo
            put(u + w - 2 - x, v + top + y, colors[ch])      # direito (espelhado)

def paint_snout(u, v, w, h, face):
    paint_fire(u, v, w, h, face)
    if face == "north":
        for x in range(w):  # boca: risco de brasa escura
            put(u + x, v + h - 2, CORE[1])
        put(u + 1, v + 1, CORE[0])
        put(u + w - 2, v + 1, CORE[0])


def paint_flame(u, v, w, h, face, tips=None):
    """Labareda com transparência: 2–4 línguas de fogo, mais quente embaixo."""
    n = max(2, min(w // 2, rng.randint(2, 4)))
    tips = tips or sorted(rng.sample(range(w), n))
    for x in range(w):
        d = min(abs(x - t) for t in tips)
        col_h = int(h * (1.0 - 0.38 * d) * (0.8 + 0.2 * rng.random()))
        col_h = max(min(2, h), min(h, col_h))
        top = h - col_h
        for y in range(top, h):
            t = (y - top) / max(1, col_h - 1)  # 0 = ponta, 1 = base
            idx = 4 - min(3, int(t * 3.99))       # ponta vermelha → base amarela
            put(u + x, v + y, FLAME[idx])


def paint_tongue(u, v, w, h, face):
    # língua bifurcada: duas pontas na frente (lado do focinho fica na borda direita da face)
    for x in range(w):
        for y in range(h):
            fork = x < w * 0.35
            if fork and y == h // 2:
                continue  # o vão da forquilha
            if not fork and y not in (h // 2 - 1, h // 2, h // 2 + 1) and h > 2:
                continue
            put(u + x, v + y, FLAME[1] if x > w * 0.6 else FLAME[2 if fork else 1])


def paint_wisp(u, v, w, h, face):
    # voluta: chama alta que se curva no topo
    for y in range(h):
        bend = int(round((1 - y / h) ** 2 * (w * 0.5)))
        width = max(1, int(3 * (y / h) + 1))
        for dx in range(width):
            x = min(w - 1, bend + dx)
            put(u + x, v + y, FLAME[0 if y > h * 0.7 else 1 if y > h * 0.4 else 3])


for kind, u, v, w, h, face in paint_jobs:
    if kind == "fire":
        paint_fire(u, v, w, h, face)
    elif kind == "fire_core":
        paint_fire(u, v, w, h, face, core=True)
    elif kind == "snout":
        paint_snout(u, v, w, h, face)
    elif kind == "head":
        paint_head(u, v, w, h, face)
    elif kind == "flame":
        paint_flame(u, v, w, h, face)
    elif kind == "tongue":
        paint_tongue(u, v, w, h, face)
    elif kind == "wisp":
        paint_wisp(u, v, w, h, face)

glow = tex.copy()  # fogo vivo: o corpo inteiro brilha no escuro


# ---------------- animações ----------------
def wave(phase, amp):
    return f"math.sin((query.anim_time*360) - {phase})*{amp}"


slither = {f"segment_{i + 1}": {"rotation": {"0.0": [0, wave(30 * (i + 1), 6), 0]}} for i in range(SEGMENTS)}
slither["head"] = {"rotation": {"0.0": [0, wave(0, -6), 0]}}
flicker = {f"flame_{i + 1}": {"scale": {"0.0": [1, f"1 + math.sin(query.anim_time*720 + {i * 67})*0.18", 1]}}
           for i in range(SEGMENTS)}
anims = {
    "format_version": "1.8.0",
    "animations": {
        "slither": {"loop": True, "animation_length": 1.0, "bones": slither},
        "flicker": {"loop": True, "animation_length": 0.5, "bones": flicker},
        "raise_spit": {"animation_length": 0.5, "bones": {
            # X negativo ergue o focinho (conferido no Blockbench)
            "head": {"rotation": {"0.0": [0, 0, 0], "0.2": [-35, 0, 0], "0.3": [-30, 0, 0], "0.5": [0, 0, 0]},
                     "position": {"0.0": [0, 0, 0], "0.2": [0, 4, 0], "0.5": [0, 0, 0]}}}},
        "lunge": {"animation_length": 0.4, "bones": {
            "root": {"position": {"0.0": [0, 0, 0], "0.15": [0, 0, -8], "0.4": [0, 0, 0]}},
            "head": {"rotation": {"0.0": [0, 0, 0], "0.1": [-15, 0, 0], "0.2": [10, 0, 0], "0.4": [0, 0, 0]}}}},
        "burrow": {"loop": "hold_on_last_frame", "animation_length": 1.0, "bones": {
            "root": {"position": {"0.0": [0, 0, 0], "1.0": [0, -20, 0]}}}},
    },
}

if __name__ == "__main__":
    out = {
        ASSETS / "geckolib/models/entity/boitata.geo.json": geo,
        ASSETS / "geckolib/animations/entity/boitata.animation.json": anims,
    }
    for path, data in out.items():
        path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")
        print("escrito", path.relative_to(ROOT))
    for img, name in ((tex, "boitata.png"), (glow, "boitata_glowmask.png")):
        p = ASSETS / "textures/entity" / name
        img.save(p)
        print("escrito", p.relative_to(ROOT))


# ---------------- ícones (Olho do Boitatá e ovo gerador) ----------------
EYE_ICON = [
    "................",
    "........r.......",
    "......r.fr...r..",
    ".....rf.ffr.rf..",
    "....rfYfrfYffr..",
    "....oooooooo....",
    "..ooyyyyyyyyoo..",
    ".oyyYWyyyyyyyyo.",
    "oyyYWYyykyyyyyyo",
    "oyYYYyykKkyyyyao",
    ".oyyyyykKkyyyao.",
    "..ooayyykyyaoo..",
    "....oooooooo....",
    "................",
    "................",
    "................",
]
EYE_P = {"o": "#3a0d08", "y": "#ff9a2a", "Y": "#ffd23a", "W": "#fffbe0", "a": "#c2261a",
         "k": "#1a0604", "K": "#000000", "r": "#c2261a", "f": "#ff7a1a"}

# mesmo formato do ovo do Saci, recolorido: casca de fogo vivo com manchas de brasa escura
EGG_RECOLOR = {(240, 122, 106): "#fff6c8", (90, 58, 34): "#ffc23a", (63, 39, 23): "#ff9a2a",
               (214, 58, 58): "#3e1008", (42, 26, 16): "#e0401a", (168, 28, 36): "#5a1a0c"}


def eye_icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(EYE_ICON):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = rgba(EYE_P[ch])
    return img


def egg_icon():
    img = Image.open(ASSETS / "textures/item/saci_spawn_egg.png").convert("RGBA")
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = px[x, y]
            if c[3] and c[:3] in EGG_RECOLOR:
                px[x, y] = rgba(EGG_RECOLOR[c[:3]])
    return img


if __name__ == "__main__":
    for img, name in ((eye_icon(), "boitata_eye.png"), (egg_icon(), "boitata_spawn_egg.png")):
        p = ASSETS / "textures/item" / name
        img.save(p)
        print("escrito", p.relative_to(ROOT))
