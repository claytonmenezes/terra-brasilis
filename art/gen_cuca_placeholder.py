"""Cuca PROVISÓRIA (modelo GeckoLib, textura, brilho, animações) para a lógica da luta poder ser vista no jogo.

Uso: python3 art/gen_cuca_placeholder.py
A arte final é a Tarefa 15 (art/gen_cuca.py). Bruxa-jacaré corcunda de ~3 blocos: manto escuro até o chão, corcova,
cabeça de jacaré com focinho comprido e mandíbula, rabo em três gomos, cajado na mão direita. Frente = -Z.
Ossos: root, body > (head > jaw, arm_left > forearm_left, arm_right > forearm_right > staff, tail > tail2).
"""
from pathlib import Path

from modelkit import Kit, ramp, sway, write_json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

SCALE = ramp("#0e1a0c", "#16280f", "#203a14", "#2c4f1a", "#3b6622", "#4f802c", "#69993a", "#8ab554")
BELLY = ramp("#4a4424", "#6a6232", "#8a8244", "#a8a05a", "#c4bc78")
ROBE = ramp("#07060a", "#0f0c14", "#19141f", "#241d2c", "#31283a", "#40354a")
RAG = ramp("#1c1408", "#2c200e", "#3e2e16", "#524020", "#68542c")
WOOD = ramp("#1a0f08", "#2a190c", "#3c2512", "#52341a", "#6a4624")
BONE = ramp("#6e6650", "#9a9274", "#c4bc9c", "#e2dcc0", "#f6f2e0")
GLOW = ramp("#3a7a10", "#5cae18", "#86d82a", "#b8f25a", "#e6ffb0")

k = Kit(256, 128)
px = k.px


def p_scale(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, SCALE, 4)
    for y in range(0, h, 3):                                  # fileiras de escamas
        for x in range((y // 3) % 2, w, 3):
            if k.noise(x, y, sd, 2.0) > -0.2:
                k.shift(u, v, x, y, SCALE, -2)


def p_belly(u, v, w, h, f):
    k.shade(u, v, w, h, f, BELLY, 2, grain=0.4)


def p_robe(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, ROBE, 3, contrast=1.3)
    if f not in ("up", "down"):
        for x in range(w):                                    # barra esfarrapada
            if k.noise(x, 0, sd, 1.5) > 0:
                px[u + x, v + h - 1] = RAG[1]
            if h > 6 and x % 5 == 2:                          # dobras do pano
                for y in range(2, h - 1):
                    k.shift(u, v, x, y, ROBE, -1)


def p_rag(u, v, w, h, f):
    k.shade(u, v, w, h, f, RAG, 2)


def p_wood(u, v, w, h, f):
    k.shade(u, v, w, h, f, WOOD, 2, grain=1.0)


def p_bone(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 2, grain=0.3)


def p_glow(u, v, w, h, f):
    k.shade(u, v, w, h, f, GLOW, 3, grain=0.5)
    k.emit(u, v, w, h)


def p_snout(u, v, w, h, f):
    p_scale(u, v, w, h, f)
    if f in ("east", "west", "north") and h >= 3:             # dentes na beira de baixo
        for x in range(0, w, 2):
            px[u + x, v + h - 1] = BONE[3]


def p_face(u, v, w, h, f):
    p_scale(u, v, w, h, f)
    if f == "north" and w >= 8:                               # olhos acesos em fenda
        for ex in (1, w - 4):
            for dx in range(3):
                px[u + ex + dx, v + 2] = GLOW[3]
                k.gpx[u + ex + dx, v + 2] = GLOW[3]
            px[u + ex + 1, v + 2] = ROBE[0]
            k.gpx[u + ex + 1, v + 2] = (0, 0, 0, 0)


c = k.cube
# manto até o chão (esconde as pernas) e o tronco curvado para a frente
k.bone("body", "root", (0, 16, 0), [
    c((-9, 0, -7), (18, 16, 14), p_robe),
    c((-8, 16, -7), (16, 14, 12), p_robe, rot=(22, 0, 0), pivot=(0, 16, 0)),
    c((-6, 24, 2), (12, 10, 8), p_robe, rot=(38, 0, 0), pivot=(0, 24, 4)),      # corcova
    c((-7, 15, -8), (14, 3, 15), p_rag),                                          # cinto de trapo
    c((-3, 17, -9.2), (6, 9, 1), p_belly, rot=(22, 0, 0), pivot=(0, 16, 0)),      # papo claro
])
k.bone("head", "body", (0, 31, -8), [
    c((-5, 28, -15), (10, 8, 9), p_face),
    c((-4, 31, -26), (8, 3, 11), p_snout),                                        # focinho
    c((-3.5, 34, -25), (2, 1.5, 2), p_scale), c((1.5, 34, -25), (2, 1.5, 2), p_scale),   # narinas
    c((-5, 36, -13), (3, 2, 3), p_scale), c((2, 36, -13), (3, 2, 3), p_scale),    # arcos dos olhos
    c((-6, 30, -8), (12, 9, 6), p_robe),                                          # capuz
])
k.bone("jaw", "head", (0, 30, -15), [
    c((-3.5, 28.5, -25.5), (7, 2.5, 11), p_snout),
    c((-3, 29.5, -25), (6, 1, 9), p_glow, faces=("up",)),                         # goela acesa
])
for side, s in (("left", 1), ("right", -1)):
    x0 = 8 if s == 1 else -12
    k.bone(f"arm_{side}", "body", (s * 9, 28, -4), [c((x0, 18, -6), (4, 11, 4), p_robe)], rotation=(-25, 0, 0))
    cubes = [c((x0 + 0.5, 9, -5.5), (3, 9, 3), p_scale),
             c((x0 + 0.2, 7.5, -6), (1, 2, 1), p_bone), c((x0 + 2.8, 7.5, -6), (1, 2, 1), p_bone)]
    k.bone(f"forearm_{side}", f"arm_{side}", (s * 10, 18, -4), cubes, rotation=(-35, 0, 0))
k.bone("staff", "forearm_right", (-10, 10, -4), [
    c((-11, -2, -5), (2, 44, 2), p_wood),
    c((-12.5, 42, -6.5), (5, 2, 5), p_wood),
    c((-12, 44, -6), (4, 4, 4), p_glow),                                          # a brasa do cajado
    c((-11.5, 39, -7), (1, 3, 1), p_bone), c((-9.5, 38, -4), (1, 4, 1), p_bone),  # ossos pendurados
], rotation=(35, 0, 0))
k.bone("tail", "body", (0, 8, 7), [c((-4, 3, 6), (8, 7, 10), p_scale)], rotation=(-12, 0, 0))
k.bone("tail2", "tail", (0, 6, 16), [
    c((-3, 3, 15), (6, 5, 10), p_scale),
    c((-2, 3, 24), (4, 4, 8), p_scale),
    c((-0.5, 8, 16), (1, 2, 7), p_bone),                                          # crista
], rotation=(-10, 0, 0))

geo = k.finish("geometry.cuca", 5, 5, 1.5)

BREATH = {"body": {"scale": {"0.0": [1, f"1 + {sway(120, 0.015)}", 1]}}}
anims = {"format_version": "1.8.0", "animations": {
    # dorme encolhida, de cabeça baixa, o rabo enrolado
    "sleep": {"loop": True, "animation_length": 4.0, "bones": dict(BREATH, **{
        "body": {"rotation": {"0.0": [28, 0, 0]}, "position": {"0.0": [0, -3, 0]}},
        "head": {"rotation": {"0.0": [f"30 + {sway(90, 2)}", 14, 0]}},
        "arm_left": {"rotation": {"0.0": [20, 0, 0]}}, "arm_right": {"rotation": {"0.0": [20, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 40, 0]}}, "tail2": {"rotation": {"0.0": [0, 50, 0]}},
    })},
    "wake": {"animation_length": 1.5, "bones": {
        "body": {"rotation": {"0.0": [28, 0, 0], "0.6": [-14, 0, 0], "1.5": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [30, 14, 0], "0.6": [-35, 0, 0], "1.2": [-35, 0, 0], "1.5": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.6": [38, 0, 0], "1.2": [38, 0, 0], "1.5": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [20, 0, 0], "0.6": [-120, 0, -20], "1.5": [0, 0, 0]}},
        "arm_right": {"rotation": {"0.0": [20, 0, 0], "0.6": [-120, 0, 20], "1.5": [0, 0, 0]}},
    }},
    "idle": {"loop": True, "animation_length": 3.0, "bones": dict(BREATH, **{
        "head": {"rotation": {"0.0": [sway(120, 3), sway(60, 10), 0]}},
        "jaw": {"rotation": {"0.0": [f"4 + {sway(120, 4)}", 0, 0]}},
        "tail": {"rotation": {"0.0": [0, sway(120, 14), 0]}},
        "tail2": {"rotation": {"0.0": [0, sway(120, 20, -60), 0]}},
        "arm_left": {"rotation": {"0.0": [sway(120, 4), 0, 0]}},
    })},
    # golpe de cajado: ergue e desce
    "staff": {"animation_length": 0.7, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.25": [-110, 0, 0], "0.4": [30, 0, 0], "0.7": [0, 0, 0]}},
        "body": {"rotation": {"0.0": [0, 0, 0], "0.25": [-10, 0, 0], "0.4": [16, 0, 0], "0.7": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.3": [30, 0, 0], "0.7": [0, 0, 0]}},
    }},
    # cantiga: cabeça para o alto, goela aberta, braços abertos, balançando
    "sing": {"loop": True, "animation_length": 2.0, "bones": {
        "head": {"rotation": {"0.0": [-40, sway(180, 12), 0]}},
        "jaw": {"rotation": {"0.0": [f"34 + {sway(720, 6)}", 0, 0]}},
        "arm_left": {"rotation": {"0.0": [-70, 0, f"-40 + {sway(180, 10)}"]}},
        "arm_right": {"rotation": {"0.0": [-70, 0, f"40 - {sway(180, 10)}"]}},
        "body": {"rotation": {"0.0": [-8, sway(180, 6), 0]}},
    }},
    # gesto dos ataques de fase: cajado no alto
    "cast": {"animation_length": 1.2, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.3": [-150, 0, 0], "0.9": [-150, 0, 0], "1.2": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.3": [-60, 0, -30], "0.9": [-60, 0, -30], "1.2": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.3": [-20, 0, 0], "0.9": [-20, 0, 0], "1.2": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.3": [28, 0, 0], "0.9": [28, 0, 0], "1.2": [0, 0, 0]}},
    }},
}}

if __name__ == "__main__":
    write_json(ASSETS / "geckolib/models/entity/cuca.geo.json", geo)
    write_json(ASSETS / "geckolib/animations/entity/cuca.animation.json", anims)
    for img, rel in ((k.tex, "textures/entity/cuca.png"), (k.glow, "textures/entity/cuca_glowmask.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
    print(k.used())
