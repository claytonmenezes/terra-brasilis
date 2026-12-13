"""Gera os modelos PROVISÓRIOS da Matinta Pereira (pássaro e velha), suas texturas, as animações e o ícone do ovo.

Uso: python3 art/gen_matinta_placeholder.py
Caixas simples em cores escuras, só para a entidade existir no jogo; a arte final (Task 15) substitui estes arquivos
MANTENDO os nomes dos ossos (o código e as animações dependem deles):
  pássaro: root, body, head, wing_left, wing_right, tail
  velha:   root, body, head, jaw, hair, arm_left, forearm_left, arm_right, forearm_right, wing_left, wing_right,
           leg_left, leg_right, staff
As animações das duas formas ficam no mesmo arquivo (matinta.animation.json), com nomes próprios por forma
(idle_bird, idle_crone): cada uma só mexe nos ossos do seu modelo.
Convenções em art/modelkit.py: olha para o norte (-Z), "left" é o lado +X, sem Y/Z em ossos na pose de descanso.
"""
from pathlib import Path

from PIL import Image

from modelkit import Kit, hx, ramp, sway, write_json, CLEAR

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

FEATHER = ramp("#08070a", "#121016", "#1c1922", "#272330", "#35303f", "#463f52")
SKIN = ramp("#2e2320", "#43332d", "#5a463d", "#72594c", "#8a6e5d")
HAIR = ramp("#4a4a4e", "#6a6a70", "#8c8c92", "#b0b0b4", "#d0d0d2")
WOOD = ramp("#24160c", "#352112", "#4a2f1a", "#5f3e24")
BEAK = ramp("#2a2a2a", "#3e3e3e", "#575757")
EYE = hx("#e8c020")


def painter(rmp, base=None, contrast=0.7, grain=0.6):
    def p(u, v, w, h, f, k):
        k.shade(u, v, w, h, f, rmp, base, contrast=contrast, grain=grain)
    return p


def eyes(k, rmp, ex, ey):
    """Cabeça com dois olhos amarelos na face da frente (norte)."""
    def p(u, v, w, h, f):
        k.shade(u, v, w, h, f, rmp, None, contrast=0.6, grain=0.4)
        if f == "north" and w >= 4 and h >= 4:
            for x in (ex, w - 1 - ex):
                k.px[u + x, v + ey] = EYE
    return p


def bind(k, p):
    return lambda u, v, w, h, f: p(u, v, w, h, f, k)


# ---------------- pássaro (~8 px de altura) ----------------
def bird():
    k = Kit(64, 32)
    dark = bind(k, painter(FEATHER, 3))
    wing = bind(k, painter(FEATHER, 2, contrast=0.4))
    beak = bind(k, painter(BEAK, 1, grain=0.2))
    k.bone("body", "root", (0, 3, 0), [
        k.cube((-1.5, 2, -2.5), (3, 3, 5), dark),
        k.cube((-1, 0, -0.5), (0.5, 2, 0.5), beak),          # pernas finas
        k.cube((0.5, 0, -0.5), (0.5, 2, 0.5), beak),
    ])
    k.bone("head", "body", (0, 4.5, -2), [
        k.cube((-1.5, 4, -4.5), (3, 3, 3), eyes(k, FEATHER, 1, 2)),
        k.cube((-0.5, 4.5, -6), (1, 1, 1.5), beak),           # bico
    ])
    k.bone("wing_left", "body", (1.5, 4.5, -1.5), [k.cube((1.5, 2.5, -2), (0.5, 2.5, 4.5), wing)])
    k.bone("wing_right", "body", (-1.5, 4.5, -1.5), [k.cube((-2, 2.5, -2), (0.5, 2.5, 4.5), wing)])
    k.bone("tail", "body", (0, 3.5, 2.5), [k.cube((-1, 3, 2.5), (2, 0.5, 3.5), wing)])
    return k, k.finish("geometry.matinta_bird", 1, 1, 0.3)


# ---------------- velha (~28 px de altura, encurvada) ----------------
def crone():
    k = Kit(128, 64)
    shawl = bind(k, painter(FEATHER, 3))
    wing = bind(k, painter(FEATHER, 2, contrast=0.4))
    skin = bind(k, painter(SKIN, 2))
    hair = bind(k, painter(HAIR, 2, contrast=0.5, grain=0.9))
    wood = bind(k, painter(WOOD, 2, grain=0.4))
    for side, sx in (("left", 1), ("right", -1)):
        o = (0.5, 0, -1) if sx > 0 else (-2.5, 0, -1)
        k.bone("leg_" + side, "root", (1.5 * sx, 10, 0), [k.cube(o, (2, 10, 2), skin)])
    k.bone("body", "root", (0, 10, 0), [
        k.cube((-4, 10, -2.5), (8, 11, 5), shawl, rot=(25, 0, 0), pivot=(0, 10, 0)),   # tronco curvado para a frente
        k.cube((-4.5, 4, -3), (9, 7, 6), shawl),                                        # saia
    ])
    k.bone("head", "body", (0, 20, -5), [k.cube((-3, 20, -10), (6, 6, 6), eyes(k, SKIN, 2, 4)),
                                         k.cube((-0.5, 21.5, -11.5), (1, 2.5, 1.5), skin)])   # nariz adunco
    k.bone("jaw", "head", (0, 20.5, -6), [k.cube((-2.5, 19, -9.5), (5, 1.5, 4), skin)])
    k.bone("hair", "head", (0, 26, -7), [k.cube((-3.5, 18, -6), (7, 8.5, 3), hair),
                                         k.cube((-3.5, 26, -10.5), (7, 1.5, 7), hair)])
    for side, sx in (("left", 1), ("right", -1)):
        ox = 4 if sx > 0 else -6
        k.bone("arm_" + side, "body", (5 * sx, 18, -5), [k.cube((ox, 12, -6), (2, 7, 2), shawl)])
        k.bone("forearm_" + side, "arm_" + side, (5 * sx, 12, -5), [k.cube((ox, 6, -6), (2, 6, 2), skin)])
        k.bone("wing_" + side, "body", (2 * sx, 19, 2), [
            k.cube((1, 7, 2.5) if sx > 0 else (-8, 7, 2.5), (7, 12, 0.5), wing)])
    k.bone("staff", "forearm_right", (-5, 7, -5), [k.cube((-5.5, 0, -5.5), (1, 22, 1), wood)])
    return k, k.finish("geometry.matinta_crone", 2, 2.5, 0.9)


anims = {"format_version": "1.8.0", "animations": {
    "idle_bird": {"loop": True, "animation_length": 2.0, "bones": {
        "head": {"rotation": {"0.0": [sway(180, 6), sway(90, 15), 0]}},
        "tail": {"rotation": {"0.0": [f"-10 + {sway(360, 6)}", 0, 0]}},
        "wing_left": {"rotation": {"0.0": [0, 0, 0]}},
        "wing_right": {"rotation": {"0.0": [0, 0, 0]}},
    }},
    "idle_crone": {"loop": True, "animation_length": 3.0, "bones": {
        "body": {"rotation": {"0.0": [sway(120, 2), 0, 0]}},
        "head": {"rotation": {"0.0": [sway(120, 3), sway(60, 10), 0]}},
        "jaw": {"rotation": {"0.0": [f"4 + {sway(240, 4)}", 0, 0]}},
        "arm_left": {"rotation": {"0.0": [f"-10 + {sway(120, 3)}", 0, 0]}},
        "arm_right": {"rotation": {"0.0": [-25, 0, 0]}},
        "wing_left": {"rotation": {"0.0": [sway(120, 2), 0, 0]}},
        "wing_right": {"rotation": {"0.0": [sway(120, 2), 0, 0]}},
    }},
}}

# ---------------- ícone do ovo gerador ----------------
EGG = [
    "................",
    "......oooo......",
    ".....oddddo.....",
    "....oddddddo....",
    "...oddbbbdddo...",
    "...odbbYbbddo...",
    "..oddbbbbBBddo..",
    "..odddbbbdddddo.",
    "..odbbbbbbbddo..",
    "..obbbbbbbbbdo..",
    "..oddbbbbbbddo..",
    "..odddbbbbdddo..",
    "...oddbdbddddo..",
    "....oddddddo....",
    ".....oooooo.....",
    "................",
]
EGG_P = {"o": hx("#050407"), "d": FEATHER[4], "b": FEATHER[1], "B": BEAK[2], "Y": EYE}


def egg_icon():
    img = Image.new("RGBA", (16, 16), CLEAR)
    p = img.load()
    for y, row in enumerate(EGG):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != ".":
                p[x, y] = EGG_P[ch]
    return img


if __name__ == "__main__":
    for name, (k, geo) in (("matinta_bird", bird()), ("matinta_crone", crone())):
        write_json(ASSETS / f"geckolib/models/entity/{name}.geo.json", geo)
        k.tex.save(ASSETS / f"textures/entity/{name}.png")
        print("escrito", name, "—", k.used())
    write_json(ASSETS / "geckolib/animations/entity/matinta.animation.json", anims)
    egg_icon().save(ASSETS / "textures/item/matinta_spawn_egg.png")
    print("escrito matinta.animation.json e matinta_spawn_egg.png")
