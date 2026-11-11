"""Gera o modelo GeckoLib do Boitatá (Fatia 2): geometria, textura, glowmask e animações.

Uso: python3 art/gen_boitata.py
Referência: arte conceitual gerada no Higgsfield (cobra de gomos de brasa, olhos enormes, crista de fogo).
O modelo olha para o norte (-Z); 1 unidade = 1/16 de bloco; chão em y=0.
Ossos: root → head, segment_1 → segment_2 → ... → segment_8 (cada gomo segue o anterior).
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX_W, TEX_H = 128, 128

rng = random.Random(20261111)

# ---------------- paleta ----------------
SKIN = ["#1c0d0a", "#26110c", "#2f150e", "#3a1a10", "#4a2013"]  # couro carbonizado
CRACK = ["#ffe066", "#ffb02e", "#ff7a1a", "#d9411a"]            # rachaduras de fogo (centro → borda)
EYE = ["#fffbe0", "#fff1a8", "#ffd23a", "#ff9a2a", "#e0561a"]   # olho: miolo → aro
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
paint_jobs = []  # (kind, u, v, w, h, face, extra)


def face_dims(size, face):
    sx, sy, sz = size
    return {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}[face]


def cube(origin, size, kind, faces=("north", "south", "east", "west", "up", "down"), extra=None):
    uv = {}
    for f in faces:
        w, h = face_dims(size, f)
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u, v], "uv_size": [w, h]}
        paint_jobs.append((kind, u, v, pw, ph, f, extra))
    return {"origin": list(origin), "size": list(size), "uv": uv}


bones = [{"name": "root", "pivot": [0, 0, 0]}]

# cabeça: crânio largo, focinho rente ao chão, dois olhões nas quinas da frente, crista de fogo
head = [
    # crânio largo o bastante para os olhões caberem nas quinas (senão vira lagartixa)
    cube((-7, 1, -14), (14, 10, 13), "skin"),
    cube((-5.5, 0, -17.5), (11, 5.5, 4), "snout"),
    cube((3, 4.5, -15), (5, 6, 5), "eye"),
    cube((-8, 4.5, -15), (5, 6, 5), "eye"),
    cube((2, 11, -12), (0, 8, 10), "flame", faces=("east", "west")),
    cube((-2, 11, -11), (0, 7, 9), "flame", faces=("east", "west")),
]
bones.append({"name": "head", "parent": "root", "pivot": [0, 6, -1], "cubes": head})

# corpo grosso (do tamanho da cabeça) que só afina no fim: cobra grande, não lagartixa
WIDTH = [15, 15, 15, 14, 13, 11, 9, 7]
HEIGHT = [12, 12, 12, 11, 10, 9, 7, 6]
LENGTH = [11, 10, 10, 10, 9, 9, 8, 8]
z = -1
for i in range(8):
    w, h, ln = WIDTH[i], HEIGHT[i], LENGTH[i]
    cubes = [cube((-w / 2, 0, z), (w, h, ln), "skin")]
    if i == 7:  # chama na ponta do rabo (cruz de dois planos)
        cubes.append(cube((0, 1, z + ln - 2), (0, 9, 8), "flame", faces=("east", "west")))
        cubes.append(cube((-3, 1, z + ln + 2), (6, 9, 0), "flame", faces=("north", "south")))
    bones.append({"name": f"segment_{i + 1}", "parent": "root" if i == 0 else f"segment_{i}",
                  "pivot": [0, h / 2, z], "cubes": cubes})
    z += ln

geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.boitata", "texture_width": TEX_W, "texture_height": TEX_H,
                        "visible_bounds_width": 7, "visible_bounds_height": 2.5,
                        "visible_bounds_offset": [0, 0.75, 0]},
        "bones": bones,
    }],
}

# ---------------- textura ----------------
tex = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
glow = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
tp, gp = tex.load(), glow.load()


def put(x, y, color, glowing=False):
    tp[x, y] = color
    if glowing:
        gp[x, y] = color


def paint_skin(u, v, w, h, face, darker=False):
    for y in range(h):
        for x in range(w):
            k = rng.choice((0, 1, 1, 2, 2, 3) if not darker else (0, 0, 1, 1, 2))
            if face != "up" and y == h - 1:
                k = min(k + 1, 4)  # barriga um pouco mais quente
            put(u + x, v + y, rgba(SKIN[k]))
    # rachaduras: passeios aleatórios em brasa
    if face == "down":
        return
    # rachaduras: linhas que andam numa direção e às vezes viram (como no conceito)
    n = max(1, (w * h) // 45)
    for _ in range(n):
        x, y = rng.randrange(w), rng.randrange(h)
        dx, dy = rng.choice(((1, 0), (-1, 0), (0, 1), (0, -1)))
        for step in range(rng.randint(7, 14)):
            put(u + x, v + y, rgba(CRACK[0 if rng.random() < 0.3 else 1]), True)
            if rng.random() < 0.3:
                dx, dy = (dy, dx) if rng.random() < 0.5 else (-dy, -dx)
            nx, ny = x + dx, y + dy
            if not (0 <= nx < w and 0 <= ny < h):
                break
            x, y = nx, ny


def paint_eye(u, v, w, h, face):
    # olho redondo e brilhante nas faces da frente e de fora; resto é couro
    paint_skin(u, v, w, h, face, darker=True)
    if face not in ("north", "east", "west"):
        return
    cx, cy = (w - 1) / 2, (h - 1) / 2
    r = min(w, h) / 2
    for y in range(h):
        for x in range(w):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5 / r
            if d <= 1.05:
                idx = min(4, int(d * 4.6))
                put(u + x, v + y, rgba(EYE[idx]), True)


def paint_flame(u, v, w, h, face):
    # labareda com transparência: colunas de alturas aleatórias, mais quente embaixo
    # envelope em pontas: 2–3 línguas de fogo, mais altas no meio de cada uma
    tips = sorted(rng.sample(range(w), min(w, rng.randint(2, 3))))
    heights = []
    for x in range(w):
        d = min(abs(x - t) for t in tips)
        heights.append(max(1, min(h, int(h * (1.0 - 0.28 * d) * (0.8 + 0.2 * rng.random())))))
    for x in range(w):
        top = h - heights[x]
        for y in range(top, h):
            t = (y - top) / max(1, heights[x] - 1)  # 0 = ponta, 1 = base
            idx = 4 - min(4, int(t * 4.99))
            if y == top and rng.random() < 0.5:
                idx = 4
            put(u + x, v + y, rgba(FLAME[idx if t < 0.85 else 0]), True)


for kind, u, v, w, h, face, extra in paint_jobs:
    if kind == "skin":
        paint_skin(u, v, w, h, face)
    elif kind == "snout":
        paint_skin(u, v, w, h, face, darker=True)
        if face == "north":  # narinas em brasa
            put(u + 2, v + 1, rgba(CRACK[1]), True)
            put(u + w - 3, v + 1, rgba(CRACK[1]), True)
    elif kind == "eye":
        # o Bedrock espelha o X: pinta o olho nos dois lados (a face de dentro fica escondida no crânio)
        paint_eye(u, v, w, h, face)
    elif kind == "flame":
        paint_flame(u, v, w, h, face)

# ---------------- animações ----------------
def wave(phase, amp):
    return f"math.sin((query.anim_time*360) - {phase})*{amp}"


slither = {f"segment_{i + 1}": {"rotation": {"0.0": [0, wave(40 * (i + 1), 9), 0]}} for i in range(8)}
slither["head"] = {"rotation": {"0.0": [0, wave(0, -6), 0]}}
anims = {
    "format_version": "1.8.0",
    "animations": {
        "slither": {"loop": True, "animation_length": 1.0, "bones": slither},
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

# mesmo formato do ovo do Saci, recolorido: casca de brasa com manchas de fogo
EGG_RECOLOR = {(240, 122, 106): "#ffd23a", (90, 58, 34): "#4a2013", (63, 39, 23): "#26110c",
               (214, 58, 58): "#ff9a2a", (42, 26, 16): "#140806", (168, 28, 36): "#ff6a1a"}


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
