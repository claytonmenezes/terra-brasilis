"""Gera a Matinta Pereira nas duas formas: o pássaro (rasga-mortalha) e a velha bruxa.

Uso: python3 art/gen_matinta.py
Escreve os dois modelos (matinta_bird, matinta_crone), as texturas com máscara de brilho (olhos) e as animações
(matinta.animation.json, as das duas formas no mesmo arquivo).

Ossos (o código e as animações dependem dos nomes):
  pássaro: root, body, head, beak, fold_left/right (asa fechada), wing_left/right (asa aberta), tail
  velha:   root, body, head, jaw, hair, arm_*, forearm_*, wing_left/right, leg_left/right, staff

As asas abertas existem no modelo o tempo todo e são escondidas por escala 0 nas animações em que ficam fechadas:
assim nenhuma pose depende de rotação Y/Z parada num osso (o GeckoLib e o Blockbench discordam do sinal). O bater de
asas é uma oscilação em Z espelhada, que fica certa com qualquer um dos sinais.
Convenções em art/modelkit.py: olha para o norte (-Z), "left" é o lado +X, +X leva a ponta de baixo para trás.
"""
from pathlib import Path

from modelkit import Kit, hold, hx, keys, ramp, sway, write_json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

FEATHER = ramp("#05060a", "#0c0e16", "#151925", "#1f2639", "#2b3753", "#3c4f78", "#5a78b0")
CHEST = ramp("#2a2622", "#40392f", "#5c5242", "#7c705a", "#a09378", "#c4b898", "#e2d9bc")
DISC = ramp("#6b6252", "#8f846e", "#b3a88e", "#d4cbb0", "#ece5cf", "#fbf7ea")
ROBE = ramp("#0e0a0e", "#191219", "#261b25", "#352733", "#463543", "#594555")
SKIN = ramp("#2c2822", "#423c32", "#5a5244", "#756b59", "#91866f", "#ada188")
HAIR = ramp("#5c5e66", "#7d7f87", "#a0a2a8", "#c4c5c9", "#e2e3e5", "#ffffff")
WOOD = ramp("#1c1109", "#2c1b0f", "#402815", "#57371e", "#70492a")
HORN = ramp("#0d0b09", "#1d1813", "#332a20", "#4d4030", "#6b5a44")
ROPE = ramp("#3a2c18", "#574224", "#775c34", "#987848")
EYE_PAL = {"e": hx("#ff9a10"), "E": hx("#fff2a0"), "k": hx("#030204"), "d": hx("#14100c")}


def shaded(k, rmp, base=None, contrast=0.8, grain=0.7):
    return lambda u, v, w, h, f: k.shade(u, v, w, h, f, rmp, base, contrast=contrast, grain=grain)


def feathered(k, rmp, base=3, rows=3):
    """Penas em fileiras: ponta escura embaixo de cada fileira e um brilho no meio de cada pena."""
    def p(u, v, w, h, f):
        k.shade(u, v, w, h, f, rmp, base, contrast=0.6, grain=0.5)
        if f in ("up", "down"):
            return
        for y in range(h):
            for x in range(w):
                off = ((y // rows) % 2) * 2
                if y % rows == rows - 1 and (x + off) % 4 != 3:
                    k.shift(u, v, x, y, rmp, -1)
                elif y % rows == 0 and (x + off) % 4 == 1:
                    k.shift(u, v, x, y, rmp, 2)
    return p


def strands(k, rmp, base=3):
    """Cabelo: fios verticais claros e escuros."""
    def p(u, v, w, h, f):
        k.shade(u, v, w, h, f, rmp, base, contrast=0.5, grain=0.4)
        if f in ("up", "down"):
            return
        for x in range(w):
            n = k.noise(x * 7, 0, 91, 2.0)
            if abs(n) > 0.25:
                for y in range(h):
                    k.shift(u, v, x, y, rmp, 1 if n > 0 else -1)
    return p


def faced(k, rmp, rows, pal, base=None):
    """Pintura normal, com o desenho `rows` carimbado na face da frente (norte); os olhos vão para o brilho."""
    def p(u, v, w, h, f):
        k.shade(u, v, w, h, f, rmp, base, contrast=0.5, grain=0.5)
        if f == "north":
            assert all(len(r) == w for r in rows) and len(rows) == h, (w, h)
            k.stamp(u, v, rows, pal, glow_keys="eE")
    return p


def mx(o, sz, sx):
    """O cubo descrito do lado esquerdo (+X) ou o seu espelho do lado direito."""
    return o if sx > 0 else (-(o[0] + sz[0]), o[1], o[2])


def mrot(rot, sx):
    return rot if sx > 0 or rot is None else (rot[0], -rot[1], -rot[2])


def mpiv(p, sx):
    return p if sx > 0 or p is None else (-p[0], p[1], p[2])


def side_cube(k, sx, o, sz, painter, rot=None, pivot=None):
    return k.cube(mx(o, sz, sx), sz, painter, mrot(rot, sx), mpiv(pivot, sx))


SIDES = (("left", 1), ("right", -1))

# ---------------------------------------------------------------------------------------------------------------
# pássaro: coruja escura de disco facial claro, olhos de brasa
# ---------------------------------------------------------------------------------------------------------------
BIRD_FACE = [
    "............",
    ".DDDDDDDDDD.",
    "DllllllllllD",
    "DlkkkllkkklD",
    "DkeEkllkEekD",
    "DkeekllkeekD",
    "DlkkkllkkklD",
    ".DllllllllD.",
    "..DDllllDD..",
    "....DDDD....",
]


def bird():
    k = Kit(96, 64)
    dark = feathered(k, FEATHER, 3)
    wing = feathered(k, FEATHER, 2, rows=4)
    chest = feathered(k, CHEST, 3, rows=2)
    horn = shaded(k, HORN, 2, grain=0.3)
    pal = dict(EYE_PAL, D=DISC[0], l=DISC[4])
    face = faced(k, FEATHER, BIRD_FACE, pal, 3)

    body = [
        k.cube((-2.5, 2, -2.5), (5, 5.5, 5), dark),
        k.cube((-2, 2.4, -2.9), (4, 4.2, 0.5), chest),                                   # peito claro pintalgado
        k.cube((-2.2, 1.5, -2), (4.4, 1, 4), dark),                                      # penugem da barriga
        k.cube((-2, 3, 2.3), (4, 3, 1), dark, rot=(-15, 0, 0), pivot=(0, 6, 2.5)),       # dorso descendo para a cauda
    ]
    for _, sx in SIDES:
        body.append(side_cube(k, sx, (0.7, 0, -0.6), (0.6, 2, 0.6), horn))               # pernas
        body.append(side_cube(k, sx, (0.3, 0, -2.1), (1.4, 0.3, 1.7), horn))             # dedos
        body.append(side_cube(k, sx, (0.6, 0, 0), (0.8, 0.3, 0.9), horn))                # esporão
    k.bone("body", "root", (0, 2, 0), body)

    head = [
        k.cube((-3, 7.2, -3.6), (6, 5, 5), face),
        k.cube((-0.5, 8.5, -4.5), (1, 1.3, 1.2), horn, rot=(20, 0, 0), pivot=(0, 9.5, -3.6)),   # bico de cima, adunco
        k.cube((-3.2, 11.4, -3.9), (6.4, 1, 1.4), dark),                                         # sobrolho carregado
    ]
    for _, sx in SIDES:
        head.append(side_cube(k, sx, (1.7, 11.8, -2.2), (1.1, 1.8, 1.2), dark, rot=(0, 0, -18), pivot=(2.2, 11.8, -1.6)))
        head.append(side_cube(k, sx, (2.8, 7.6, -3.2), (0.6, 3.6, 2.6), dark))                   # bochechas de pena
    k.bone("head", "body", (0, 7.5, -0.5), head)
    k.bone("beak", "head", (0, 8.6, -3.6), [k.cube((-0.4, 8.1, -4.4), (0.8, 0.5, 1), horn)])

    for name, sx in SIDES:
        k.bone("fold_" + name, "body", (2.5 * sx, 7, -1), [
            side_cube(k, sx, (2.4, 3.2, -2.1), (0.8, 4.2, 4), wing),
            side_cube(k, sx, (2.5, 2.2, -0.4), (0.6, 3.6, 4.4), wing),
            side_cube(k, sx, (2.4, 1.4, 1.6), (0.4, 2.4, 4.2), wing, rot=(-10, 0, 0), pivot=(2.6, 3.8, 1.6)),
        ])
        k.bone("wing_" + name, "body", (2.5 * sx, 6.5, 0), [
            side_cube(k, sx, (2.5, 6.1, -2.2), (5, 0.7, 4.6), wing),                    # braço da asa
            side_cube(k, sx, (7.3, 6.2, -1.9), (4.5, 0.5, 4.2), wing),                  # mão da asa
            side_cube(k, sx, (11.6, 6.25, -1.4), (2.4, 0.4, 3.4), wing),                # ponta
            side_cube(k, sx, (3, 5.95, 2.2), (8.5, 0.4, 2.2), dark),                    # penas de trás, em camada
        ])
    k.bone("tail", "body", (0, 3.5, 3), [
        k.cube((-0.6, 3.1, 3), (1.2, 0.5, 4), wing),
        *k.pair((0.5, 3, 3), (1.2, 0.5, 3.5), wing, rot=(0, -14, 0), pivot=(0.5, 3.2, 3)),
    ])
    return k, k.finish("geometry.matinta_bird", 2, 1.5, 0.4)


# ---------------------------------------------------------------------------------------------------------------
# velha: encurvada, cabelo branco, nariz adunco, xale de penas, cajado torto; as asas abrem na luta
# ---------------------------------------------------------------------------------------------------------------
CRONE_FACE = [
    "ssswssssswss",
    "swssswwsssws",
    "ssssssssssss",
    "kkkkksskkkkk",
    "kdddksskdddk",
    "kdeEdssdEedk",
    "kdddksskdddk",
    "lwkksssskkwl",
    "llwsssssswll",
    "swlwsssswlws",
    "sswwkkkkwwss",
    "ssswkkkkwsss",
]


def moved(k, dy, dz):
    """Um k.cube/side_cube que desloca o cubo (e o pivô da rotação dele) em Y e Z."""
    def sh(p):
        return None if p is None else (p[0], p[1] + dy, p[2] + dz)

    def c(sx, o, sz, painter, rot=None, pivot=None):
        return side_cube(k, sx, sh(o), sz, painter, rot, sh(pivot))
    return c


def crone():
    k = Kit(256, 128)
    hc = moved(k, 0.3, 2.5)   # cabeça, queixo e cabelo
    ac = moved(k, 0, 0.9)     # braços e cajado
    robe = shaded(k, ROBE, 3, grain=0.9)
    rags = shaded(k, ROBE, 2, contrast=0.5, grain=1.1)
    plume = feathered(k, FEATHER, 3)
    quill = feathered(k, FEATHER, 2, rows=5)
    skin = shaded(k, SKIN, 3, grain=0.6)
    skin_dark = shaded(k, SKIN, 1, grain=0.5)
    hair = strands(k, HAIR, 3)
    wood = shaded(k, WOOD, 2, grain=0.5)
    horn = shaded(k, HORN, 2, grain=0.3)
    rope = shaded(k, ROPE, 1, grain=0.8)
    pal = dict(EYE_PAL, s=SKIN[3], w=SKIN[1], l=SKIN[4])
    face = faced(k, SKIN, CRONE_FACE, pal, 3)

    for name, sx in SIDES:
        k.bone("leg_" + name, "root", (1.8 * sx, 8, 0), [
            side_cube(k, sx, (1.05, 1, -0.75), (1.5, 7, 1.5), skin_dark),
            side_cube(k, sx, (0.8, 0, -2.4), (2, 1, 3.2), skin_dark),
            side_cube(k, sx, (0.9, 0, -3.1), (0.5, 0.6, 0.8), horn),
            side_cube(k, sx, (2.2, 0, -3.1), (0.5, 0.6, 0.8), horn),
        ])

    body = [
        k.cube((-4, 8, -2.8), (8, 3, 5.6), robe),                                          # quadril
        k.cube((-4.5, 3.5, -3.2), (9, 4.5, 6.4), robe),                                    # saia
        k.cube((-3.5, 10.5, -2.5), (7, 5.5, 5), robe, rot=(12, 0, 0), pivot=(0, 10.5, 0)),  # tronco, curvado
        k.cube((-3.8, 15.3, -3.8), (7.6, 5, 5.2), robe, rot=(28, 0, 0), pivot=(0, 15.5, -1.2)),
        k.cube((-2.6, 16.8, -1.6), (5.2, 3.2, 3.6), plume, rot=(28, 0, 0), pivot=(0, 16.8, 0.2)),   # corcunda
        k.cube((-4.2, 18.2, -4.5), (8.4, 1.8, 5.5), plume, rot=(25, 0, 0), pivot=(0, 18.2, -1.8)),  # gola de penas
        # xale de penas descendo pelas costas, em três fileiras sobrepostas (cada uma encostada no trecho do corpo)
        k.cube((-4.2, 11, 2.3), (8.4, 6, 0.6), quill, rot=(12, 0, 0), pivot=(0, 11, 2.6)),
        k.cube((-4.6, 7, 2.9), (9.2, 5, 0.6), quill, rot=(4, 0, 0), pivot=(0, 7, 3.2)),
        k.cube((-4.2, 3.8, 3.25), (8.4, 4.2, 0.5), quill),
        k.cube((-4.1, 9.8, -2.9), (8.2, 0.8, 5.8), rope),                                  # corda na cintura
        k.cube((2.2, 7.3, -3.7), (2, 2.4, 1), wood),                                       # bolsa de fumo
        k.cube((2.9, 9.4, -3.6), (0.6, 0.6, 0.8), rope),
    ]
    # barra da saia em farrapos, de comprimentos diferentes
    for i, (x, length, tilt) in enumerate(((-4.3, 2.6, -5), (-1.3, 1.6, 4), (1.7, 3.1, -3))):
        body.append(k.cube((x, 3.6 - length, -3.35), (2.6, length, 0.4), rags, rot=(0, 0, tilt), pivot=(x + 1.3, 3.6, -3.2)))
        body.append(k.cube((x, 3.6 - length * 0.8, 2.95), (2.6, length * 0.8, 0.4), rags, rot=(0, 0, -tilt), pivot=(x + 1.3, 3.6, 3.1)))
    for _, sx in SIDES:
        body.append(side_cube(k, sx, (4.3, 3.6 - 2.2, -2.6), (0.4, 2.2, 2.4), rags))
        body.append(side_cube(k, sx, (4.3, 3.6 - 1.4, 0.2), (0.4, 1.4, 2.6), rags))
    k.bone("body", "root", (0, 8, 0), body)

    head = [
        hc(1, (-3, 19, -11), (6, 6, 6), face),
        hc(1, (-3.2, 22.6, -11.5), (6.4, 1, 1.3), skin_dark),                                    # sobrolho
        hc(1, (-0.6, 21, -12.2), (1.2, 2, 1.4), skin),                                           # dorso do nariz
        hc(1, (-0.5, 19.5, -12.9), (1, 1.9, 1.2), skin, rot=(28, 0, 0), pivot=(0, 21, -12.2)),   # ponta adunca
        hc(1, (1.3, 20, -11.35), (0.5, 0.5, 0.5), skin_dark),                                    # verruga
    ]
    for _, sx in SIDES:
        head.append(hc(sx, (1.6, 20.3, -11.35), (1.5, 1, 0.8), skin))                   # maçãs do rosto
        head.append(hc(sx, (3, 20.5, -8.6), (0.6, 2.2, 1.3), skin_dark))                # orelhas
    k.bone("head", "body", (0, 19.8, -3.5), head)
    k.bone("jaw", "head", (0, 19.9, -4), [
        hc(1, (-2.6, 17.8, -10.8), (5.2, 1.4, 4.6), skin),
        hc(1, (-1, 17, -11.5), (2, 1.3, 1.5), skin, rot=(-15, 0, 0), pivot=(0, 18, -10.8)),      # queixo pontudo
        hc(1, (-1.7, 19.1, -10.7), (0.5, 0.8, 0.4), horn),                                       # dois dentes que sobraram
        hc(1, (1, 19.1, -10.7), (0.5, 0.6, 0.4), horn),
    ])
    locks = [
        hc(1, (-3.4, 24.4, -11.3), (6.8, 1.4, 6.8), hair),                                         # topo
        hc(1, (-3.4, 13.5, -5.3), (6.8, 11.5, 0.9), hair, rot=(11, 0, 0), pivot=(0, 25, -4.9)),         # cortina das costas
        hc(1, (-2.4, 10.5, -3.1), (2, 3.5, 0.6), hair, rot=(11, 0, 4), pivot=(-1.4, 14, -2.8)),      # pontas soltas
        hc(1, (0.8, 11.5, -3.1), (1.6, 2.5, 0.6), hair, rot=(11, 0, -5), pivot=(1.6, 14, -2.8)),
    ]
    for _, sx in SIDES:
        locks.append(hc(sx, (3, 16, -7.6), (0.7, 9, 2.8), hair))                           # laterais, atrás das orelhas
        locks.append(hc(sx, (1.9, 19.5, -11.6), (1.3, 5.2, 0.5), hair, rot=(0, 0, 7), pivot=(2.5, 24.7, -11.4)))
        locks.append(hc(sx, (3.3, 13.5, -7.2), (0.5, 3, 2), hair, rot=(0, 0, 8), pivot=(3.5, 16.5, -6.2)))
    k.bone("hair", "head", (0, 25.3, -5.5), locks)

    for name, sx in SIDES:
        k.bone("arm_" + name, "body", (4.4 * sx, 18, -2.6), [
            ac(sx, (3.6, 12.5, -4.6), (1.9, 6, 2.2), robe),
            ac(sx, (3.4, 16.3, -5), (2.5, 2.4, 3), plume),                               # ombreira de penas
            ac(sx, (3.5, 11.7, -4.7), (2.1, 1.2, 2.4), rags),                            # punho rasgado
        ])
        # a mão direita é um punho fechado, e os dedos dela ficam no osso do cajado
        nails = [] if name == "right" else [
            ac(sx, (3.7, 4.5, -4.6), (0.4, 1.6, 0.4), horn, rot=(-12, 0, 0), pivot=(3.9, 6, -4.4)),
            ac(sx, (4.35, 4.3, -4.7), (0.4, 1.8, 0.4), horn, rot=(-12, 0, 0), pivot=(4.55, 6, -4.5)),
            ac(sx, (5, 4.5, -4.6), (0.4, 1.6, 0.4), horn, rot=(-12, 0, 0), pivot=(5.2, 6, -4.4)),
        ]
        k.bone("forearm_" + name, "arm_" + name, (4.5 * sx, 12.5, -2.6), [
            ac(sx, (3.85, 7, -4.3), (1.4, 5.5, 1.6), skin),
            ac(sx, (3.7, 6, -4.5), (1.7, 1.2, 2), skin_dark),
            *nails,
        ])
        # asa aberta: braço e seis penas compridas em leque, num plano de frente para quem olha
        wing = [side_cube(k, sx, (2, 18, 1.2), (14.5, 1.4, 0.8), plume)]
        for i, length in enumerate((6, 9, 11.5, 12.5, 10.5, 7.5)):
            x = 2 + i * 2.4
            wing.append(side_cube(k, sx, (x, 18.4 - length, 1.35 + 0.06 * i), (2.7, length, 0.4), quill,
                                  rot=(0, 0, 4 + i * 5), pivot=(x + 1.35, 18.4, 1.5)))
        k.bone("wing_" + name, "body", (2 * sx, 18.7, 1.6), wing)

    k.bone("staff", "forearm_right", (-4.6, 6.5, -2.6), [
        ac(1, (-5.5, 5.6, -3.1), (1.8, 2.1, 1.1), skin_dark),                                          # palma
        *[cube for i in range(3) for cube in (
            ac(1, (-5.55, 5.6 + i * 0.7, -4), (0.55, 0.6, 1.1), skin_dark),                            # dedos em volta
            ac(1, (-5.55, 5.6 + i * 0.7, -4.55), (1.5, 0.6, 0.55), skin_dark),
            ac(1, (-4.1, 5.7 + i * 0.7, -4.5), (0.4, 0.4, 1.2), horn))],
        ac(1, (-4.1, 7.7, -4), (0.55, 0.6, 1.5), skin_dark),                                           # polegar
        ac(1, (-4.95, 7.8, -4.4), (1.3, 0.4, 0.4), horn),
        ac(1, (-5, -4.1, -4), (0.9, 13.3, 0.9), wood),
        ac(1, (-5.05, 9, -4.05), (1, 8, 1), wood, rot=(5, 0, -3), pivot=(-4.55, 9, -3.55)),
        ac(1, (-5.3, 16.6, -4.6), (0.9, 6, 0.9), wood, rot=(-14, 0, -4), pivot=(-4.85, 16.6, -4.2)),   # a ponta torta
        ac(1, (-5.9, 22, -3.9), (1.6, 1.6, 1.6), wood),                                                # nó no alto
        ac(1, (-5.5, 21.3, -4.2), (1.2, 0.5, 1.2), rope),                                              # amarrado
        ac(1, (-6.4, 18.3, -3.4), (0.2, 3, 1.1), quill, rot=(0, 0, -10), pivot=(-6.3, 21.3, -2.9)),    # penas penduradas
        ac(1, (-4.3, 18.8, -3.2), (0.2, 2.5, 1), quill, rot=(0, 0, 12), pivot=(-4.2, 21.3, -2.7)),
    ])
    return k, k.finish("geometry.matinta_crone", 4, 3, 1)


# ---------------------------------------------------------------------------------------------------------------
# animações
# ---------------------------------------------------------------------------------------------------------------
HIDE = {"scale": {"0.0": [0, 0, 0]}}


def rot(x, y=0, z=0):
    return {"rotation": {"0.0": [x, y, z]}}


def flap(speed, amp, extra_x=0):
    """Asas abertas batendo: Z espelhado (certo com qualquer sinal)."""
    return {
        "wing_left": {"rotation": {"0.0": [extra_x, 0, sway(speed, amp)]}},
        "wing_right": {"rotation": {"0.0": [extra_x, 0, sway(speed, -amp)]}},
    }


CLOSED = {"wing_left": HIDE, "wing_right": HIDE}

anims = {"format_version": "1.8.0", "animations": {
    # ---- pássaro ----
    "perch": {"loop": True, "animation_length": 4.0, "bones": {
        "head": {"rotation": {"0.0": [sway(90, 5), sway(90, 22, 40), 0]}},
        "body": {"scale": {"0.0": [1, f"1 + {sway(180, 0.025)}", 1]}},
        "tail": {"rotation": {"0.0": [f"-8 + {sway(180, 5)}", 0, 0]}},
        **CLOSED,
    }},
    "whistle": {"animation_length": 1.2, "bones": {
        "head": {"rotation": keys((0, 0.25, 0.95, 1.2), ([0, 0, 0], [-32, 0, 0], [-32, 0, 0], [0, 0, 0])),
                 "position": keys((0, 0.25, 0.95, 1.2), ([0, 0, 0], [0, 0.8, 0], [0, 0.8, 0], [0, 0, 0]))},
        "beak": {"rotation": keys((0, 0.25, 0.95, 1.2), ([0, 0, 0], [30, 0, 0], [30, 0, 0], [0, 0, 0]))},
        "body": {"scale": keys((0, 0.25, 0.95, 1.2), ([1, 1, 1], [1.08, 1.08, 1.08], [1, 1, 1], [1, 1, 1]))},
    }},
    "fly": {"loop": True, "animation_length": 0.4, "bones": {
        "body": rot(25),
        "head": rot(-20),
        "tail": rot(-15),
        "fold_left": HIDE, "fold_right": HIDE,
        **flap(900, 50),
    }},
    # ---- velha ----
    "idle": {"loop": True, "animation_length": 3.0, "bones": {
        "body": {"rotation": {"0.0": [sway(120, 1.5), 0, 0]}},
        "head": {"rotation": {"0.0": [sway(120, 3), sway(60, 9), 0]}},
        "jaw": {"rotation": {"0.0": [f"5 + {sway(240, 4)}", 0, 0]}},
        "hair": {"rotation": {"0.0": [sway(120, 2, 60), 0, 0]}},
        "arm_left": {"rotation": {"0.0": [f"-12 + {sway(120, 3)}", 0, 0]}},
        "forearm_left": rot(-25),
        "arm_right": rot(-28),
        "forearm_right": rot(-37),
        **CLOSED,
    }},
    "walk": {"loop": True, "animation_length": 1.0, "bones": {
        "leg_left": {"rotation": {"0.0": [sway(360, 24), 0, 0]}},
        "leg_right": {"rotation": {"0.0": [sway(360, -24), 0, 0]}},
        "body": {"rotation": {"0.0": [f"4 + {sway(720, 2)}", 0, 0]}, "position": {"0.0": [0, sway(720, 0.3), 0]}},
        "head": {"rotation": {"0.0": [sway(720, 3), 0, 0]}},
        "hair": {"rotation": {"0.0": [sway(720, 4, 90), 0, 0]}},
        "jaw": rot(4),
        "arm_left": {"rotation": {"0.0": [f"-10 + {sway(360, -16)}", 0, 0]}},
        "forearm_left": rot(-25),
        "arm_right": {"rotation": {"0.0": [f"-30 + {sway(360, 10)}", 0, 0]}},
        "forearm_right": rot(-37),
        **CLOSED,
    }},
    "hover": {"loop": True, "animation_length": 1.0, "bones": {
        "body": {"rotation": {"0.0": [f"8 + {sway(360, 3)}", 0, 0]}, "position": {"0.0": [0, sway(360, 0.6), 0]}},
        "head": {"rotation": {"0.0": [f"-14 + {sway(360, 3, 90)}", 0, 0]}},
        "jaw": {"rotation": {"0.0": [f"12 + {sway(720, 6)}", 0, 0]}},
        "hair": {"rotation": {"0.0": [f"14 + {sway(360, 6, 120)}", 0, 0]}},
        "leg_left": {"rotation": {"0.0": [f"22 + {sway(360, 6)}", 0, 0]}},
        "leg_right": {"rotation": {"0.0": [f"30 + {sway(360, 6, 90)}", 0, 0]}},
        "arm_left": {"rotation": {"0.0": [f"-70 + {sway(360, 6)}", 0, 0]}},
        "forearm_left": rot(-35),
        "arm_right": {"rotation": {"0.0": [f"-95 + {sway(360, 5, 60)}", 0, 0]}},
        "forearm_right": rot(-20),
        **flap(360, 28),
    }},
    "gust": {"animation_length": 0.6, "bones": {
        "body": {"rotation": keys((0, 0.15, 0.3, 0.6), ([0, 0, 0], [-12, 0, 0], [18, 0, 0], [0, 0, 0]))},
        "arm_left": {"rotation": keys((0, 0.15, 0.3, 0.6), ([0, 0, 0], [50, 0, 0], [-60, 0, 0], [0, 0, 0]))},
        "arm_right": {"rotation": keys((0, 0.15, 0.3, 0.6), ([-95, 0, 0], [-60, 0, 0], [-115, 0, 0], [-95, 0, 0]))},
        "forearm_right": rot(-20),
        "jaw": {"rotation": keys((0, 0.3, 0.6), ([0, 0, 0], [22, 0, 0], [0, 0, 0]))},
        "wing_left": {"rotation": keys((0, 0.15, 0.3, 0.6), ([0, 0, 0], [-35, 0, 0], [60, 0, 0], [0, 0, 0]))},
        "wing_right": {"rotation": keys((0, 0.15, 0.3, 0.6), ([0, 0, 0], [-35, 0, 0], [60, 0, 0], [0, 0, 0]))},
    }},
    "windup": {"loop": "hold_on_last_frame", "animation_length": 1.0, "bones": {
        "body": {"rotation": keys((0, 0.8), ([8, 0, 0], [-14, 0, 0])),
                 "scale": keys((0, 0.8), ([1, 1, 1], [1.12, 1.06, 1.15]))},
        "head": {"rotation": keys((0, 0.8), ([-14, 0, 0], [-38, 0, 0]))},
        "jaw": {"rotation": keys((0, 0.6, 1.0), ([10, 0, 0], [4, 0, 0], [34, 0, 0]))},
        "hair": {"rotation": keys((0, 0.8), ([14, 0, 0], [30, 0, 0]))},
        "leg_left": rot(20), "leg_right": rot(28),
        "arm_left": {"rotation": keys((0, 0.8), ([-70, 0, 0], [-130, 0, 0]))},
        "arm_right": {"rotation": keys((0, 0.8), ([-95, 0, 0], [-140, 0, 0]))},
        "forearm_right": {"rotation": keys((0, 0.8), ([-20, 0, 0], [10, 0, 0]))},
        "wing_left": {"scale": keys((0, 0.8), ([1, 1, 1], [1.2, 1.2, 1])), "rotation": {"0.0": [0, 0, sway(2400, 4)]}},
        "wing_right": {"scale": keys((0, 0.8), ([1, 1, 1], [1.2, 1.2, 1])), "rotation": {"0.0": [0, 0, sway(2400, -4)]}},
    }},
    "dive": {"loop": True, "animation_length": 0.5, "bones": {
        "body": rot(62),
        "head": rot(-48),
        "jaw": rot(30),
        "hair": rot(40),
        "leg_left": rot(40), "leg_right": rot(48),
        "arm_left": rot(-150), "forearm_left": rot(-10),
        "arm_right": rot(-150), "forearm_right": rot(-10),
        "wing_left": {"rotation": {"0.0": [-40, 0, sway(1440, 5)]}},
        "wing_right": {"rotation": {"0.0": [-40, 0, sway(1440, -5)]}},
    }},
    "grounded": {"loop": True, "animation_length": 1.5, "bones": {
        "body": {"rotation": {"0.0": [f"30 + {sway(480, 3)}", 0, 0]}},
        "head": {"rotation": {"0.0": [f"14 + {sway(480, 2, 40)}", 0, 0]}},
        "jaw": {"rotation": {"0.0": [f"16 + {sway(480, 8)}", 0, 0]}},
        "hair": rot(-20),
        "arm_left": rot(-45), "forearm_left": rot(-20),
        "arm_right": rot(-50), "forearm_right": rot(-73),
        "wing_left": {"rotation": {"0.0": [55, 0, sway(480, 3)]}, "scale": {"0.0": [0.85, 0.85, 1]}},
        "wing_right": {"rotation": {"0.0": [55, 0, sway(480, -3)]}, "scale": {"0.0": [0.85, 0.85, 1]}},
    }},
}}

# inclinação do cajado em cada animação da velha (0 = em pé, positivo = ponta para a frente)
for name, lean in {
    "idle": 0, "walk": 4, "hover": 15, "dive": 50, "grounded": 0,
    "gust": {"0.0": 15, "0.15": -25, "0.3": 60, "0.6": 15},
    "windup": {"0.0": 15, "0.8": -25},
}.items():
    hold(anims["animations"][name]["bones"], ("body", "arm_right", "forearm_right"), 0, lean)

if __name__ == "__main__":
    for name, (k, geo) in (("matinta_bird", bird()), ("matinta_crone", crone())):
        write_json(ASSETS / f"geckolib/models/entity/{name}.geo.json", geo)
        k.tex.save(ASSETS / f"textures/entity/{name}.png")
        k.glow.save(ASSETS / f"textures/entity/{name}_glowmask.png")
        print("escrito", name, "—", k.used())
    write_json(ASSETS / "geckolib/animations/entity/matinta.animation.json", anims)
    print("escrito matinta.animation.json:", ", ".join(anims["animations"]))
