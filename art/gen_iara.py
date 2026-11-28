"""Gera o modelo GeckoLib da Iara (Fatia 4): geometria, textura, animações e os ícones do Pente e do ovo.

Uso: python3 art/gen_iara.py
Referência: conceito da Higgsfield aprovado pelo usuário (estilo blocado): mulher indígena com cauda de peixe,
cabelo preto liso muito longo caindo sobre os ombros, escamas verde-água no tronco e na cauda (verde → azul),
nadadeira verde-água clara, pulseiras de conchas, pente dourado na mão direita, pintura vermelha no rosto.
Visual para todas as idades: as escamas cobrem o tronco.
O modelo olha para o norte (-Z); 1 unidade = 1/16 de bloco; chão em y=0 (o renderer desenha a 80%).
Ossos: root → tail_1 → tail_2 → tail_3 → fin; root → body → head → hair; body → arm_right (→ comb), arm_left.
Animações: sit_comb e sing (sentada na pedra, cauda caindo para a frente, penteando), swim, grab, attack, dive.
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX_W, TEX_H = 128, 128

# ---------------- paleta (a da folha de referência) ----------------
SKIN = ["#c27a4e", "#a8633c", "#8a4e2e"]          # claro, médio, sombra
HAIR = ["#1c1c20", "#121214", "#0a0a0c"]
SCALE_TOP = ["#3fe0a0", "#22b98a", "#178f6c"]     # verde-água (tronco, quadril)
SCALE_MID = ["#2ab0c8", "#1a86b8", "#14629a"]     # azul (meio da cauda)
SCALE_FIN = ["#9ff5d8", "#5fe0b8", "#37b894"]     # nadadeira verde-água clara
SHELL = ["#f2e6c8", "#d8c49a", "#a8916a"]
GOLD = ["#ffd54a", "#f2b52a", "#b88418"]
FACE_PAINT = "#c0281e"
EYE = "#2a1810"
MOUTH = "#6e3420"


def rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


# ---------------- geometria ----------------
class Packer:
    """Empacota retângulos de UV em prateleiras."""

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
paint_jobs = []  # (kind, u, v, w, h, face, extra)


def face_dims(size, face):
    sx, sy, sz = size
    return {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}[face]


def cube(origin, size, kind, extra=None):
    uv = {}
    for f in ("north", "south", "east", "west", "up", "down"):
        w, h = face_dims(size, f)
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u, v], "uv_size": [w, h]}
        paint_jobs.append((kind, u, v, pw, ph, f, extra))
    return {"origin": list(origin), "size": list(size), "uv": uv}


def bone(name, parent, pivot, cubes=()):
    b = {"name": name, "pivot": list(pivot)}
    if parent:
        b["parent"] = parent
    if cubes:
        b["cubes"] = list(cubes)
    return b


bones = [
    bone("root", None, [0, 15, 0]),
    # cauda: quadril largo → afinando → nadadeira em leque
    bone("tail_1", "root", [0, 15, 0], [cube([-4, 10, -2], [8, 5, 5], "tail", 0)]),
    bone("tail_2", "tail_1", [0, 10, 0], [cube([-3, 6, -2], [6, 4, 4], "tail", 1)]),
    bone("tail_3", "tail_2", [0, 6, 0], [cube([-2, 3, -1], [4, 3, 3], "tail", 2)]),
    bone("fin", "tail_3", [0, 3, 0], [cube([-6, 0, 0], [5, 3, 1], "fin"), cube([1, 0, 0], [5, 3, 1], "fin"),
                                       cube([-1, 1, -1], [2, 2, 3], "fin")]),
    # tronco coberto de escamas
    bone("body", "root", [0, 15, 0], [cube([-4, 15, -2], [8, 9, 4], "torso")]),
    bone("head", "body", [0, 24, 0], [cube([-4, 24, -4], [8, 8, 8], "head")]),
    # cabelo: capa no alto, cortina nas costas até a cintura, mechas na frente dos ombros
    bone("hair", "head", [0, 32, 0], [
        cube([-5, 31, -5], [10, 2, 10], "hair"),
        cube([-5, 13, 3], [10, 18, 2], "hair"),
        cube([-5, 17, -3], [1, 14, 6], "hair"),
        cube([4, 17, -3], [1, 14, 6], "hair"),
    ]),
    bone("arm_right", "body", [-5, 23, 0], [cube([-7, 14, -1], [3, 9, 3], "skin"),
                                            cube([-8, 15, -2], [5, 2, 5], "shell")]),
    bone("comb", "arm_right", [-6, 14, 0], [cube([-7, 13, -5], [1, 2, 5], "comb"), cube([-7, 11, -5], [1, 2, 4], "comb_teeth")]),
    bone("arm_left", "body", [5, 23, 0], [cube([4, 14, -1], [3, 9, 3], "skin"),
                                          cube([3, 15, -2], [5, 2, 5], "shell")]),
]

geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.iara", "texture_width": TEX_W, "texture_height": TEX_H,
                        "visible_bounds_width": 3, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]},
        "bones": bones,
    }],
}

# ---------------- textura ----------------
tex = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
px = tex.load()


def put(x, y, color):
    px[x, y] = rgba(color)


def scales(u, v, w, h, ramp, face):
    """Escamas em fileiras desencontradas de 2 px: o pé de cada escama mais escuro; a parte de baixo, mais funda."""
    for y in range(h):
        for x in range(w):
            row = y // 2
            cell = (x + (row % 2)) // 2
            shade = 1 if y % 2 == 1 else 0
            if face == "down" or (cell + row) % 5 == 0:
                shade = min(2, shade + 1)
            if face == "up" and shade == 0 and (x + y) % 3 == 0:
                c = "#c8fff0"
            else:
                c = ramp[shade]
            put(u + x, v + y, c)


def mix(a, b, t):
    ca, cb = rgba(a), rgba(b)
    return "#" + "".join(f"{int(ca[i] + (cb[i] - ca[i]) * t):02x}" for i in range(3))


def tail_ramp(seg):
    # verde-água no quadril → azul no meio → azul profundo antes da nadadeira
    t = [0.15, 0.6, 1.0][seg]
    return [mix(SCALE_TOP[i], SCALE_MID[i], t) for i in range(3)]


def paint_head(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, SKIN[0 if y < 6 else 1])
    if face == "north":
        for x in range(w):
            put(u + x, v, HAIR[0])
            put(u + x, v + 1, HAIR[0] if x in (0, 1, 6, 7) else SKIN[0])
        for y in range(2, 8):  # cabelo emoldurando o rosto
            put(u, v + y, HAIR[1])
            put(u + 7, v + y, HAIR[1])
        put(u + 2, v + 3, HAIR[0]); put(u + 5, v + 3, HAIR[0])       # sobrancelhas
        put(u + 2, v + 4, EYE); put(u + 5, v + 4, EYE)               # olhos
        put(u + 1, v + 5, FACE_PAINT); put(u + 2, v + 5, FACE_PAINT)  # pintura vermelha
        put(u + 5, v + 5, FACE_PAINT); put(u + 6, v + 5, FACE_PAINT)
        put(u + 3, v + 6, MOUTH); put(u + 4, v + 6, MOUTH)
    elif face in ("south", "up"):
        for y in range(h):
            for x in range(w):
                put(u + x, v + y, HAIR[(x + y) % 2])
    elif face in ("east", "west"):
        for y in range(h):
            for x in range(w):
                back = x >= 4 if face == "east" else x < 4
                if y < 2 or back:
                    put(u + x, v + y, HAIR[(x + y) % 2])


def paint_hair(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            strand = (x * 7 + (y // 3)) % 5
            put(u + x, v + y, HAIR[0] if strand < 2 else (HAIR[1] if strand < 4 else HAIR[2]))
            if face in ("north", "south") and y % 9 == 4 and x % 3 == 1:
                put(u + x, v + y, "#2c2c34")  # brilho dos fios


def paint_skin(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, SKIN[2] if face == "down" else (SKIN[1] if x == 0 or face in ("east", "west") and x == w - 1 else SKIN[0]))


def paint_shell(u, v, w, h, face):
    for y in range(h):
        for x in range(w):
            put(u + x, v + y, SHELL[0] if x % 2 == 0 else (SHELL[1] if y == 0 else SHELL[2]))


def paint_gold(u, v, w, h, face, teeth=False):
    for y in range(h):
        for x in range(w):
            c = GOLD[0] if y == 0 else GOLD[1]
            if teeth and x % 2 == 1:
                c = None
            if face == "down":
                c = GOLD[2] if c else None
            if c:
                put(u + x, v + y, c)


for kind, u, v, w, h, face, extra in paint_jobs:
    if kind == "torso":
        scales(u, v, w, h, SCALE_TOP, face)
    elif kind == "tail":
        scales(u, v, w, h, tail_ramp(extra), face)
    elif kind == "fin":
        scales(u, v, w, h, SCALE_FIN, face)
    elif kind == "head":
        paint_head(u, v, w, h, face)
    elif kind == "hair":
        paint_hair(u, v, w, h, face)
    elif kind == "skin":
        paint_skin(u, v, w, h, face)
    elif kind == "shell":
        paint_shell(u, v, w, h, face)
    elif kind == "comb":
        paint_gold(u, v, w, h, face)
    elif kind == "comb_teeth":
        paint_gold(u, v, w, h, face, teeth=True)

# ---------------- animações ----------------
# Sentada na pedra: o corpo desce até o quadril encostar na pedra e a cauda cai para a frente, por cima da água.
# +X leva um membro pendurado para a frente (-Z).
SEATED = {
    "root": {"position": {"0.0": [0, -11, 0]}},
    "tail_1": {"rotation": {"0.0": [75, 0, 0]}},
    "tail_2": {"rotation": {"0.0": [25, 0, 0]}},
    "tail_3": {"rotation": {"0.0": [10, 0, 0]}},
}


def seated(extra):
    bones_ = {k: dict(v) for k, v in SEATED.items()}
    for k, v in extra.items():
        bones_.setdefault(k, {}).update(v)
    return bones_


def sway(period_deg, amp, phase=0):
    return f"math.sin(query.anim_time*{period_deg} + {phase})*{amp}"


COMB = {
    # braço direito erguido junto da cabeça, passando o pente nos cabelos
    "arm_right": {"rotation": {"0.0": [f"150 + {sway(240, 12)}", 0, f"-20 + {sway(240, 6, 90)}"]}},
    "arm_left": {"rotation": {"0.0": [20, 0, 10]}},
    "fin": {"rotation": {"0.0": [sway(120, 10), 0, 0]}},
}
SING = dict(COMB)
SING["head"] = {"rotation": {"0.0": [f"-12 + {sway(180, 4)}", sway(90, 8), 0]}}

anims = {
    "format_version": "1.8.0",
    "animations": {
        "sit_comb": {"loop": True, "animation_length": 3.0, "bones": seated(COMB)},
        "sing": {"loop": True, "animation_length": 4.0, "bones": seated(SING)},
        # deitada de bruços no nado: quem inclina o corpo inteiro é o IaraRenderer (rotação no osso raiz não
        # aparece no jogo); aqui só cauda, braços e a cabeça erguida olhando para a frente
        "swim": {"loop": True, "animation_length": 1.0, "bones": {
            "tail_1": {"rotation": {"0.0": [sway(360, 12), 0, 0]}},
            "tail_2": {"rotation": {"0.0": [sway(360, 18, -60), 0, 0]}},
            "tail_3": {"rotation": {"0.0": [sway(360, 22, -120), 0, 0]}},
            "fin": {"rotation": {"0.0": [sway(360, 25, -180), 0, 0]}},
            "arm_right": {"rotation": {"0.0": [10, 0, 15]}},
            "arm_left": {"rotation": {"0.0": [10, 0, -15]}},
            "head": {"rotation": {"0.0": [-60, 0, 0]}},
        }},
        "grab": {"loop": True, "animation_length": 1.0, "bones": {
            "arm_right": {"rotation": {"0.0": [-90, 0, 10]}},
            "arm_left": {"rotation": {"0.0": [-90, 0, -10]}},
            "tail_1": {"rotation": {"0.0": [sway(360, 15), 0, 0]}},
            "tail_2": {"rotation": {"0.0": [sway(360, 20, -60), 0, 0]}},
            "fin": {"rotation": {"0.0": [sway(360, 25, -120), 0, 0]}},
        }},
        # arranhão com as duas mãos (X negativo = braço para a frente, como no jogo; controlador próprio "strike")
        "attack": {"animation_length": 0.5, "bones": {
            "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-160, 0, 20], "0.3": [-30, 0, -10], "0.5": [0, 0, 0]}},
            "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.1": [0, 0, 0], "0.25": [-160, 0, -20], "0.4": [-30, 0, 10],
                                      "0.5": [0, 0, 0]}}}},
        "dive": {"loop": "hold_on_last_frame", "animation_length": 1.5, "bones": {
            "root": {"position": {"0.0": [0, 0, 0], "1.5": [0, -24, 0]}}}},
    },
}

# ---------------- ícones ----------------
COMB_ICON = [
    "................",
    "................",
    "..oooooooooooo..",
    ".oYYWYYYYYYYYYo.",
    ".oYyyyyyyyyyyyo.",
    ".oyyyyysTsyyyyo.",
    ".oyyyyyyyyyyyyo.",
    ".oddddddddddddo.",
    ".oy.y.y.y.y.y.o.",
    ".oy.y.y.y.y.y.o.",
    ".oy.y.y.y.y.y.o.",
    ".od.d.d.d.d.d.o.",
    "..o.o.o.o.o.o...",
    "................",
    "................",
    "................",
]
COMB_P = {"o": "#6a4a10", "Y": "#ffe27a", "W": "#fff8d8", "y": "#f2b52a", "d": "#b88418",
          "s": "#22b98a", "T": "#3fe0a0"}

# mesmo formato do ovo do Saci, recolorido: casca verde-água com manchas azuis (escamas)
EGG_RECOLOR = {(240, 122, 106): "#5fe0b8", (90, 58, 34): "#22b98a", (63, 39, 23): "#178f6c",
               (214, 58, 58): "#1a86b8", (42, 26, 16): "#14629a", (168, 28, 36): "#0b4f7e"}


def comb_icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = img.load()
    for y, row in enumerate(COMB_ICON):
        for x, ch in enumerate(row):
            if ch != ".":
                p[x, y] = rgba(COMB_P[ch])
    return img


def egg_icon():
    img = Image.open(ASSETS / "textures/item/saci_spawn_egg.png").convert("RGBA")
    p = img.load()
    for y in range(16):
        for x in range(16):
            c = p[x, y]
            if c[3] and c[:3] in EGG_RECOLOR:
                p[x, y] = rgba(EGG_RECOLOR[c[:3]])
    return img


if __name__ == "__main__":
    out = {
        ASSETS / "geckolib/models/entity/iara.geo.json": geo,
        ASSETS / "geckolib/animations/entity/iara.animation.json": anims,
    }
    for path, data in out.items():
        path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")
        print("escrito", path.relative_to(ROOT))
    for img, rel in ((tex, "textures/entity/iara.png"), (comb_icon(), "textures/item/iara_comb.png"),
                     (egg_icon(), "textures/item/iara_spawn_egg.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
