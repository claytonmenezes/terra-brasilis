"""Gera o Curupira (modelo GeckoLib, textura, máscara de brilho, animações) e o ícone do ovo gerador.

Uso: python3 art/gen_curupira.py
Estilo: cubos com muito detalhe (art/modelkit.py), 2 px por unidade. Guardião da mata baixinho e feroz:
cabelo de fogo em labaredas, olhos amarelos que brilham, presas, pintura de urucum, orelhas de folha, túnica e
saiote de folhas, colar de contas com presa, garras e — do folclore — os PÉS VIRADOS PARA TRÁS (o pé sai para
+Z, as costas; o calcanhar fica na frente).
Ossos: root, leg_* > shin_*, body, arm_* > forearm_*, head > jaw, head > hair. "left" é o lado +X.
Rotações: +X leva a ponta de baixo para TRÁS (braço para a frente = X negativo).
"""
from pathlib import Path

from PIL import Image

from modelkit import Kit, hx, keys, mirror, ramp, sway, write_json, CLEAR

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

SKIN = ramp("#2a1408", "#3d1f0e", "#553016", "#6e421f", "#8a572b", "#a66e3a", "#c0894e")
LEAF = ramp("#0c2412", "#143a1a", "#1f5422", "#2c7a22", "#3f9a2a", "#5fbf3a", "#8cd94e", "#bff07a")
BARK = ramp("#1e120a", "#2f1c0e", "#432812", "#5e3a1e", "#7a4e2a", "#96683c")
FIRE = ramp("#7a1408", "#b3260a", "#e0460c", "#f26414", "#ff8c1a", "#ffb52e", "#ffe066", "#fff6c0")
BONE = ramp("#6e6650", "#9a9274", "#c4bc9c", "#e2dcc0", "#f6f2e0")
VINE = ramp("#16300e", "#234a16", "#356b1e", "#4d8f2a", "#6fb53c")
DARK = ramp("#0a0403", "#180a06", "#2a120a")
URUCUM = hx("#c4301c")

k = Kit(128, 64)
px = k.px


# ---------------- pintores ----------------
def p_skin(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 4)


def p_limb(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, SKIN, 4, contrast=0.6)
    if f not in ("up", "down") and w >= 4:
        for y in range(1, h - 1):
            if k.noise(1, y, sd, 2.5) > -0.3:
                k.shift(u, v, w // 2 - 1, y, SKIN, 1)
        if h >= 6:                                         # risco de urucum no braço/perna
            for x in range(w):
                px[u + x, v + h // 2] = URUCUM


def p_claw(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 2, grain=0.2)
    if f not in ("up", "down") and h > 2:
        for x in range(w):
            px[u + x, v] = SKIN[2]
            px[u + x, v + h - 1] = BONE[0]


def p_toe(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 3, grain=0.3)
    if f == "south":
        k.fill(u, v, w, h, BONE[2])


def p_tunic(u, v, w, h, f):
    """Túnica de folhas sobrepostas (escamas) com um cipó atravessado no peito."""
    k.shade(u, v, w, h, f, LEAF, 4, contrast=0.8, grain=0.4)
    if f in ("up", "down"):
        return
    for y in range(h):
        for x in range(w):
            row, off = y // 3, (y // 3 % 2) * 2
            cx = (x + off) % 4
            if y % 3 == 2 and cx in (0, 3):
                k.shift(u, v, x, y, LEAF, -2)             # sombra embaixo de cada folha
            elif y % 3 == 0 and cx in (1, 2):
                k.shift(u, v, x, y, LEAF, 1)              # luz no topo
            elif cx == 1 and y % 3 == 1:
                k.shift(u, v, x, y, LEAF, 2)              # nervura
    if f == "north":
        for x in range(w):
            y = 1 + x * (h - 3) // max(1, w - 1)
            px[u + x, v + y] = VINE[1 if x % 3 else 3]
            if y + 1 < h:
                px[u + x, v + y + 1] = LEAF[0]


def p_leafdark(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, LEAF, 2, contrast=0.6)
    if f == "up":
        for y in range(h):
            for x in range(w):
                if (x + y * 2) % 5 == 0:
                    k.shift(u, v, x, y, LEAF, 2)


def p_leaf(u, v, w, h, f):
    """Folha solta (saiote, ombreira): nervura no meio e ponta afilada embaixo."""
    k.shade(u, v, w, h, f, LEAF, 4, contrast=1.0)
    if f in ("up", "down"):
        return
    c = (w - 1) / 2
    for y in range(h):
        for x in range(w):
            if abs(x - c) < 0.6:
                k.shift(u, v, x, y, LEAF, 2)
            elif (x + y) % 3 == 0:
                k.shift(u, v, x, y, LEAF, -1)
    for i, keep in enumerate((0.9, 1.9)):                  # ponta: as duas últimas linhas afinam
        y = h - 1 - i
        if y < 2 or w < 3:
            break
        for x in range(w):
            if abs(x - c) > keep:
                px[u + x, v + y] = CLEAR


def p_leaf_flat(u, v, w, h, f):
    """Folha deitada (ombreira): a nervura corre no topo."""
    k.shade(u, v, w, h, f, LEAF, 4)
    if f == "up":
        for y in range(h):
            for x in range(w):
                if y == h // 2:
                    k.shift(u, v, x, y, LEAF, 2)
                elif (x + abs(y - h // 2)) % 3 == 0:
                    k.shift(u, v, x, y, LEAF, -1)


def p_bark(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, BARK, 3, contrast=0.6)
    if f not in ("up", "down"):
        for x in range(w):
            if k.noise(x, 0, sd + 3, 1.4) > 0.2:
                for y in range(h):
                    k.shift(u, v, x, y, BARK, -1)


def p_bark_hem(u, v, w, h, f):
    p_bark(u, v, w, h, f)
    if f not in ("up", "down"):
        for x in range(w):
            if (x * 7) % 3 == 0:
                px[u + x, v + h - 1] = CLEAR


def p_vine(u, v, w, h, f):
    k.shade(u, v, w, h, f, VINE, 2, grain=0.4)
    for y in range(h):
        for x in range(w):
            if (x + y) % 4 == 0:
                px[u + x, v + y] = VINE[4]


def p_beads(u, v, w, h, f):
    k.fill(u, v, w, h, CLEAR)
    if f != "north":
        return
    cols = (BARK[4], URUCUM, BONE[3], BARK[5])
    for x in range(w):
        y = 0 if x in (0, w - 1) else 1
        px[u + x, v + y] = cols[x % 4] if x % 2 == 0 else BARK[1]


def p_fang(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 3, grain=0.2)


def p_fire(u, v, w, h, f, hot=0.0, span=5.5):
    """Fogo: mais quente (amarelo) embaixo, vermelho nas pontas. Tudo brilha."""
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            if f == "up":
                i = 2.5 + hot
            elif f == "down":
                i = 6.5
            else:
                i = 1.5 + span * (y / max(1, h - 1)) + hot
            i += k.noise(x, y, sd, 1.6) * 1.3
            if f not in ("up", "down") and (x in (0, w - 1)) and w > 2:
                i -= 0.8
            px[u + x, v + y] = FIRE[max(0, min(len(FIRE) - 1, round(i)))]
    k.emit(u, v, w, h)


def p_firecap(u, v, w, h, f):
    p_fire(u, v, w, h, f, hot=1.2, span=2.5)


def p_firehair(u, v, w, h, f):
    """Cabelo de fogo que desce pela nuca e costeletas: pontas irregulares embaixo."""
    p_fire(u, v, w, h, f, hot=0.6, span=2.2)
    if f not in ("up", "down"):
        for x in range(w):
            if (x * 5 + 1) % 3 == 0:
                px[u + x, v + h - 1] = CLEAR
                k.gpx[u + x, v + h - 1] = CLEAR


def p_flametip(u, v, w, h, f):
    p_fire(u, v, w, h, f, hot=-1.5)


def p_brow(u, v, w, h, f):
    p_fire(u, v, w, h, f, hot=0.8, span=1.5)
    if f == "down":
        k.fill(u, v, w, h, DARK[0])
        for y in range(h):
            for x in range(w):
                k.gpx[u + x, v + y] = CLEAR


def p_mouth(u, v, w, h, f):
    for y in range(h):
        for x in range(w):
            px[u + x, v + y] = DARK[1 if (x + y) % 4 else 2]


def p_teeth(u, v, w, h, f):
    k.fill(u, v, w, h, CLEAR)
    for x in range(w):
        if x % 3 != 2:
            px[u + x, v] = BONE[4 if x % 3 == 0 else 2]
            if h > 1 and x % 3 == 0:
                px[u + x, v + 1] = BONE[3]


def p_nose(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 5, contrast=0.6, grain=0.3)
    if f == "north":
        px[u, v + h - 1] = DARK[1]
        px[u + w - 1, v + h - 1] = DARK[1]
    if f == "down":
        k.fill(u, v, w, h, SKIN[0])


def p_ear(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 4, contrast=0.5, grain=0.3)
    if f in ("east", "west"):                              # orelha em forma de folha: ponta para cima
        c = (w - 1) / 2
        for x in range(w):
            if abs(x - c) > 0.6:
                px[u + x, v] = CLEAR
            if abs(x - c) > 1.6 and h > 2:
                px[u + x, v + 1] = CLEAR
        for y in range(2, h - 1):
            px[u + int(c), v + y] = SKIN[1]


FACE = [
    "..............",
    "..............",
    "..............",
    "..............",
    "..............",
    ".kkkkk..kkkkk.",
    ".KKKKK..KKKKK.",
    ".KGYWK..KWYGK.",
    ".kKGYK..KYGKk.",
    ".PkKKk..kKKkP.",
    ".PPwP....PwPP.",
    "kdddddddddddkk",
]
FACE_PAL = {"k": SKIN[1], "K": DARK[0], "d": DARK[1], "Y": hx("#ffe84a"), "W": hx("#fffbd0"), "G": hx("#c8ff3a"),
            "P": URUCUM, "w": BONE[4]}


def p_skull(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 4, contrast=0.7)
    if f == "north":
        k.stamp(u, v, FACE, FACE_PAL, glow_keys="YWG")
    elif f in ("east", "west"):
        for y in (8, 10):                                  # riscos de urucum na bochecha
            for x in range(1, 5):
                px[u + (x if f == "east" else w - 1 - x), v + y] = URUCUM
        for x in range(2, w - 5):
            px[u + (x if f == "east" else w - 1 - x), v + h - 1] = DARK[1]


def p_jaw(u, v, w, h, f):
    k.shade(u, v, w, h, f, SKIN, 3, contrast=0.6)
    if f in ("north", "east", "west"):
        for x in range(w):
            px[u + x, v] = DARK[2]
    if f == "north":                                       # risco de urucum no queixo
        for y in range(1, h):
            px[u + w // 2 - 1, v + y] = URUCUM
            px[u + w // 2, v + y] = URUCUM
    if f == "up":
        k.fill(u, v, w, h, DARK[1])


# ---------------- pernas (pés virados para trás) ----------------
for name, s in (("left", 1), ("right", -1)):
    def X(o, sz):
        return o if s == 1 else mirror(o, sz)

    def P(p):
        return (p[0] * s, p[1], p[2])

    k.bone("leg_" + name, "root", P((1.5, 7, 0)), [
        k.cube(X((0.5, 3.5, -1), (2, 3.5, 2)), (2, 3.5, 2), p_limb, rot=(-8, 0, 0), pivot=P((1.5, 7, 0))),
        k.cube(X((0.25, 5, -1.25), (2.5, 2, 2.5)), (2.5, 2, 2.5), p_bark_hem),
    ])
    k.bone("shin_" + name, "leg_" + name, P((1.5, 3.75, -0.5)), [
        k.cube(X((0.5, 0.75, -1.5), (2, 3.25, 2)), (2, 3.25, 2), p_skin, rot=(8, 0, 0), pivot=P((1.5, 3.75, -0.5))),
        k.cube(X((0.25, 1.5, -1.5), (2.5, 0.5, 2.5)), (2.5, 0.5, 2.5), p_vine),
        k.cube(X((0.25, 0, -1.25), (2.5, 1, 4)), (2.5, 1, 4), p_skin),                 # pé: sai para trás
        k.cube(X((0.75, 0, -1.75), (1.5, 0.75, 0.5)), (1.5, 0.75, 0.5), p_skin),       # calcanhar na frente
        k.cube(X((0.25, 0, 2.75), (0.5, 0.5, 1)), (0.5, 0.5, 1), p_toe),
        k.cube(X((1.25, 0, 2.75), (0.5, 0.75, 1.25)), (0.5, 0.75, 1.25), p_toe),
        k.cube(X((2.25, 0, 2.75), (0.5, 0.5, 1)), (0.5, 0.5, 1), p_toe),
    ])

# ---------------- tronco ----------------
body = [
    k.cube((-3, 6.5, -2), (6, 2, 4), p_bark),                                          # tanga de casca
    k.cube((-3, 8.5, -2), (6, 5.5, 4), p_tunic),                                       # túnica de folhas
    k.cube((-3.5, 12.5, -2.5), (7, 1.5, 5), p_leafdark),                               # gola de folhas
    k.cube((-2.5, 11.75, -2.75), (5, 1, 0.5), p_beads, faces=("north",)),              # colar de contas
    k.cube((-0.5, 10.25, -2.75), (1, 1.5, 0.5), p_fang),                               # presa no colar
    *k.pair((3, 4.75, -1.5), (0.5, 3.75, 3), p_leaf, rot=(0, 0, 16), pivot=(3, 8.5, 0)),   # folhas do lado
    *k.pair((2.5, 13.5, -2), (3, 0.5, 4), p_leaf_flat, rot=(0, 0, 20), pivot=(2.5, 13.75, 0)),  # ombreiras
]
for x in (-3.1, -1, 1.1):                                                              # saiote: frente e costas
    body.append(k.cube((x, 4.75, -2.75), (2, 3.75, 0.5), p_leaf, rot=(-16, 0, 0), pivot=(x + 1, 8.5, -2.5)))
    body.append(k.cube((x, 4.75, 2.25), (2, 3.75, 0.5), p_leaf, rot=(16, 0, 0), pivot=(x + 1, 8.5, 2.5)))
k.bone("body", "root", (0, 7, 0), body)

# ---------------- braços com garras ----------------
for name, s_ in (("left", 1), ("right", -1)):
    def X(o, sz, s_=s_):
        return o if s_ == 1 else mirror(o, sz)

    def P(p, s_=s_):
        return (p[0] * s_, p[1], p[2])

    k.bone("arm_" + name, "body", P((4.5, 13.5, 0)), [
        k.cube(X((3.5, 10, -1), (2, 4, 2)), (2, 4, 2), p_skin),
        k.cube(X((3.25, 12, -1.25), (2.5, 2, 2.5)), (2.5, 2, 2.5), p_leafdark),
    ])
    k.bone("forearm_" + name, "arm_" + name, P((4.5, 10, 0)), [
        k.cube(X((3.5, 6.5, -1), (2, 3.5, 2)), (2, 3.5, 2), p_limb),
        k.cube(X((3.25, 7.5, -1.25), (2.5, 0.75, 2.5)), (2.5, 0.75, 2.5), p_vine),
        k.cube(X((3.25, 5.5, -1.25), (2.5, 1.25, 2.5)), (2.5, 1.25, 2.5), p_skin),     # mão
        k.cube(X((3.25, 4, -1.4), (0.5, 1.75, 0.5)), (0.5, 1.75, 0.5), p_claw),
        k.cube(X((4.25, 3.75, -1.4), (0.5, 2, 0.5)), (0.5, 2, 0.5), p_claw),
        k.cube(X((5.25, 4, -1.4), (0.5, 1.75, 0.5)), (0.5, 1.75, 0.5), p_claw),
    ], rotation=(-22, 0, 0))

# ---------------- cabeça ----------------
k.bone("head", "body", (0, 14, 0), [
    k.cube((-3.5, 15, -3.5), (7, 6, 7), p_skull),
    k.cube((-2.5, 14, -3.25), (5, 1.25, 4), p_mouth, faces=("north", "east", "west", "down")),
    k.cube((-2.75, 14.25, -3.6), (5.5, 0.75, 0.25), p_teeth, faces=("north",)),
    k.cube((-0.75, 16, -4.25), (1.5, 1.5, 1), p_nose),
    *k.pair((0.2, 18.5, -4.25), (3.4, 1, 1.25), p_brow, rot=(0, 0, 18)),               # sobrancelhas de fogo em V
    *k.pair((3.25, 16.5, -0.5), (0.5, 3.5, 2), p_ear, rot=(0, -25, -30), pivot=(3.5, 16.5, 0)),
])
k.bone("jaw", "head", (0, 14.75, 1.5), [
    k.cube((-3, 13, -3.75), (6, 1.25, 5.25), p_jaw),
    *k.pair((1.75, 14, -3.9), (0.5, 1.5, 0.5), p_fang),                                # presas para cima
], rotation=(4, 0, 0))

# cabelo de fogo: a escala Y do osso "hair" pulsa nas animações
hair = [
    k.cube((-3.75, 20, -3.75), (7.5, 1.5, 7.5), p_firecap),
    k.cube((-3.75, 15.5, 3), (7.5, 5, 1.25), p_firehair),
    *k.pair((3.25, 17, 0.5), (0.75, 3.5, 3), p_firehair),
]
FLAMES = [  # (x, z, largura, altura, rot X, rot Z)
    (-2.75, -3, 2, 2.5, -14, 14), (0.75, -3.25, 2, 3, -20, -10), (-1.25, -1, 2.5, 3.5, 0, 0),
    (1.75, 0, 2, 2.5, 6, -22), (-3.5, 0.25, 2, 2.5, 8, 24), (-0.75, 1.5, 2, 3, 22, 4),
    (2, 2, 1.5, 2.5, 20, -18), (-3, 2.25, 1.5, 2.5, 24, 18),
]
for x, z, w, h, rx, rz in FLAMES:
    piv = (x + w / 2, 21.25, z + w / 2)
    hair.append(k.cube((x, 21.25, z), (w, h, w), p_fire, rot=(rx, 0, rz), pivot=piv))
    t = max(0.5, w - 1)
    hair.append(k.cube((x + (w - t) / 2, 21.25 + h, z + (w - t) / 2), (t, round(h * 0.8 * 2) / 2, t), p_flametip,
                       rot=(rx, 0, rz), pivot=piv))
k.bone("hair", "head", (0, 20, 0), hair)

geo = k.finish("geometry.curupira", 2.5, 2.5, 0.9)

# ---------------- animações ----------------
FLICKER = {"hair": {"scale": {"0.0": [1, f"1 + {sway(720, 0.1)}", 1]}}}


def knee(speed, phase, amp):
    """A canela dobra enquanto a perna volta para a frente."""
    return [f"math.max(0, math.sin(query.anim_time*{speed} + {phase - 90}))*{amp}", 0, 0]


def hold(a, b, v, end=1.0):
    return {"0.0": [0, 0, 0], str(a): v, str(b): v, str(end): [0, 0, 0]}


anims = {"format_version": "1.8.0", "animations": {
    "idle": {"loop": True, "animation_length": 2.0, "bones": dict(FLICKER, **{
        "head": {"rotation": {"0.0": [sway(180, 3), sway(90, 8), 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, f"-4 + {sway(180, 2)}"]}},
        "arm_right": {"rotation": {"0.0": [0, 0, f"4 - {sway(180, 2)}"]}},
        "forearm_left": {"rotation": {"0.0": [sway(180, 5), 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [sway(180, 5, 180), 0, 0]}},
    })},
    "walk": {"loop": True, "animation_length": 0.6, "bones": dict(FLICKER, **{
        "root": {"position": {"0.0": [0, "math.abs(math.sin(query.anim_time*600))*0.5", 0]}},
        "leg_left": {"rotation": {"0.0": [sway(600, 35), 0, 0]}},
        "leg_right": {"rotation": {"0.0": [sway(600, 35, 180), 0, 0]}},
        "shin_left": {"rotation": {"0.0": knee(600, 0, 40)}},
        "shin_right": {"rotation": {"0.0": knee(600, 180, 40)}},
        "arm_left": {"rotation": {"0.0": [sway(600, 30, 180), 0, 0]}},
        "arm_right": {"rotation": {"0.0": [sway(600, 30), 0, 0]}},
    })},
    # corrida de bicho: tronco para a frente, garras varridas para trás
    "run": {"loop": True, "animation_length": 0.4, "bones": dict(FLICKER, **{
        "root": {"position": {"0.0": [0, "math.abs(math.sin(query.anim_time*900))*0.9", 0]}},
        "body": {"rotation": {"0.0": [16, 0, 0]}},
        "head": {"rotation": {"0.0": [-12, 0, 0]}},
        "leg_left": {"rotation": {"0.0": [sway(900, 55), 0, 0]}},
        "leg_right": {"rotation": {"0.0": [sway(900, 55, 180), 0, 0]}},
        "shin_left": {"rotation": {"0.0": knee(900, 0, 65)}},
        "shin_right": {"rotation": {"0.0": knee(900, 180, 65)}},
        "arm_left": {"rotation": {"0.0": [f"38 + {sway(900, 16, 180)}", 0, -12]}},
        "arm_right": {"rotation": {"0.0": [f"38 + {sway(900, 16)}", 0, 12]}},
        "forearm_left": {"rotation": {"0.0": [-20, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [-20, 0, 0]}},
    })},
    # arranhão com as duas mãos, uma depois da outra, de boca aberta
    "attack": {"animation_length": 0.5, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-145, 0, 0], "0.3": [-35, 0, 0], "0.5": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.1": [0, 0, 0], "0.25": [-145, 0, 0], "0.4": [-35, 0, 0],
                                  "0.5": [0, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-30, 0, 0], "0.3": [18, 0, 0], "0.5": [0, 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [0, 0, 0], "0.25": [-30, 0, 0], "0.4": [18, 0, 0], "0.5": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.15": [26, 0, 0], "0.4": [26, 0, 0], "0.5": [0, 0, 0]}},
    }},
    # chama os bichos: braços para o alto, cabeça para trás, urro. Sem Z: com o braço virado para cima o Z
    # inverte e as mãos entram na cabeça
    "summon": {"animation_length": 1.0, "bones": {
        "arm_right": {"rotation": hold(0.3, 0.8, [-150, 0, 0])},
        "arm_left": {"rotation": hold(0.3, 0.8, [-150, 0, 0])},
        "forearm_right": {"rotation": hold(0.3, 0.8, [20, 0, 0])},
        "forearm_left": {"rotation": hold(0.3, 0.8, [20, 0, 0])},
        "head": {"rotation": hold(0.3, 0.8, [-25, 0, 0])},
        "jaw": {"rotation": hold(0.3, 0.8, [30, 0, 0])},
    }},
    # aceita a oferenda: estende as mãos e balança a cabeça contente, mastigando
    "accept_offering": {"animation_length": 1.0, "bones": {
        "arm_right": {"rotation": hold(0.25, 0.75, [-70, 0, 0])},
        "arm_left": {"rotation": hold(0.25, 0.75, [-70, 0, 0])},
        "forearm_right": {"rotation": hold(0.25, 0.75, [-25, 0, 0])},
        "forearm_left": {"rotation": hold(0.25, 0.75, [-25, 0, 0])},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.4": [15, 0, 0], "0.55": [0, 0, 0], "0.7": [15, 0, 0], "1.0": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.4": [14, 0, 0], "0.55": [0, 0, 0], "0.7": [14, 0, 0], "1.0": [0, 0, 0]}},
    }},
}}

# ---------------- ícone do ovo gerador ----------------
EGG = [
    "................",
    "......F..F......",
    ".....FfFFfF.....",
    "....offyyffo....",
    "...offyyyyffo...",
    "...osssssssso...",
    "..oskYksskYkso..",
    "..ospssssssspo..",
    "..ossWssssWsso..",
    "..ogggggggggGo..",
    "..ogGgggGggggo..",
    "..oggggGggggdo..",
    "...ogGggggGdo...",
    "....oddddddo....",
    ".....oooooo.....",
    "................",
]
EGG_P = {"F": FIRE[3], "f": FIRE[4], "y": FIRE[6], "o": hx("#1a0d06"), "s": SKIN[4], "k": DARK[0], "Y": hx("#ffe84a"),
         "p": URUCUM, "W": BONE[4], "g": LEAF[4], "G": LEAF[6], "d": LEAF[2]}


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
    write_json(ASSETS / "geckolib/models/entity/curupira.geo.json", geo)
    write_json(ASSETS / "geckolib/animations/entity/curupira.animation.json", anims)
    for img, rel in ((k.tex, "textures/entity/curupira.png"), (k.glow, "textures/entity/curupira_glowmask.png"),
                     (egg_icon(), "textures/item/curupira_spawn_egg.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
    print(k.used())
