"""Cuca (modelo GeckoLib, texturas por fase, brilho, animações).

Uso: python3 art/gen_cuca.py
Bruxa velha e corcunda com traços de jacaré, de ~2,9 blocos: saia em camadas com a barra em farrapos, xale de crochê,
corcova com placas, colar de ossos, cabeça de jacaré com dentes de fora e cabelo amarelado e ralo, garras, rabo em três
gomos e um cajado torto com uma brasa presa na ponta. Frente = -Z.
Ossos: root, body > (head > jaw, arm_left > forearm_left, arm_right > forearm_right > staff, tail > tail2 > tail3).
Texturas: cuca.png (dormindo: olhos fechados, nada aceso) e cuca_<fogo|água|mata|ar>.png, cada uma com a sua máscara
de brilho; o que acende (olhos, goela, pulseiras e a brasa do cajado) muda de cor com a fase. O CucaRenderer escolhe.
"""
from pathlib import Path

from modelkit import CLEAR, Kit, hold, ramp, sway, write_json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

SCALE = ramp("#0b1509", "#12210d", "#1b3212", "#264518", "#335a1f", "#447228", "#5b8a34", "#7aa548")
BELLY = ramp("#3e3a1e", "#5a5329", "#766e38", "#93894a", "#b0a662", "#c8c080")
SKIRT = ramp("#0a070c", "#130d16", "#1d1422", "#291c30", "#36263e", "#45324e")
SHAWL = ramp("#1c0a0c", "#2e1114", "#441a1c", "#5c2526", "#743232", "#8c4440")
RAG = ramp("#1a1208", "#2a1e0d", "#3c2c15", "#50401f", "#66532b", "#7d6838")
HAIR = ramp("#4a4220", "#6b6130", "#8c8044", "#aa9e5c", "#c6bc7c", "#ddd6a0")
WOOD = ramp("#150c06", "#22140a", "#32200f", "#462d16", "#5c3d1f", "#74502b")
BONE = ramp("#5e5743", "#888064", "#b0a888", "#d0c9aa", "#e8e3ca", "#f8f5e6")
CLAW = ramp("#0c0b09", "#1c1a15", "#302c22", "#4a4434", "#6c644c", "#948a6a")
DIM = ramp("#0c120c", "#121a12", "#182218", "#1e2a1e", "#243224")
GLOWS = {
    "": None,
    "fire": ramp("#8a2a04", "#c84c08", "#f07a14", "#ffa83a", "#ffe08a"),
    "water": ramp("#0c3a7a", "#1660b4", "#2a8ce0", "#5cb8f8", "#b8e6ff"),
    "mata": ramp("#1c6a10", "#34a018", "#5cd02a", "#98f05a", "#dcffb0"),
    "air": ramp("#6c7c8c", "#98aaba", "#c2d2de", "#e4eef4", "#ffffff"),
}


def build(variant):
    glow = GLOWS[variant]
    awake = glow is not None
    k = Kit(256, 256)
    px = k.px

    def p_scale(u, v, w, h, f):
        sd = k.shade(u, v, w, h, f, SCALE, 4)
        for y in range(0, h, 3):                                  # fileiras de escamas desencontradas
            for x in range((y // 3) % 2 * 2, w, 4):
                if k.noise(x, y, sd, 2.0) > -0.3:
                    k.shift(u, v, x, y, SCALE, -2)
                    if x + 1 < w and y + 1 < h:
                        k.shift(u, v, x + 1, y + 1, SCALE, 1)

    def p_scute(u, v, w, h, f):
        k.shade(u, v, w, h, f, SCALE, 2, grain=0.4)
        if f == "up" and w > 1 and h > 1:
            k.shift(u, v, w // 2, h // 2, SCALE, 3)

    def p_belly(u, v, w, h, f):
        k.shade(u, v, w, h, f, BELLY, 3, grain=0.35)
        for y in range(2, h, 3):                                  # placas do papo
            for x in range(w):
                k.shift(u, v, x, y, BELLY, -2)

    def p_skirt(u, v, w, h, f):
        sd = k.shade(u, v, w, h, f, SKIRT, 3, contrast=1.2)
        if f in ("up", "down"):
            return
        for x in range(w):
            if x % 5 == 2 and h > 4:                              # dobras
                for y in range(h):
                    k.shift(u, v, x, y, SKIRT, -1)
            if x % 5 == 3 and h > 4:
                for y in range(h):
                    k.shift(u, v, x, y, SKIRT, 1)
        if w >= 10 and h >= 8:                                    # um remendo costurado
            x0, y0 = 3 + int((k.noise(1, 1, sd) + 1) * (w - 9) / 2), 2
            for y in range(4):
                for x in range(5):
                    edge = x in (0, 4) or y in (0, 3)
                    px[u + x0 + x, v + y0 + y] = RAG[1] if edge and (x + y) % 2 else RAG[3]

    def p_hem(u, v, w, h, f):
        p_skirt(u, v, w, h, f)
        if f in ("up", "down"):
            return
        for x in range(w):                                        # barra em farrapos, com buracos
            n = k.noise(x, 7, w * 31 + h, 1.6)
            cut = 3 if n > 0.45 else 2 if n > 0.1 else 1 if n > -0.3 else 0
            for y in range(h - cut, h):
                px[u + x, v + y] = CLEAR
            if cut < h:
                px[u + x, v + h - cut - 1] = RAG[2]

    def p_shawl(u, v, w, h, f):
        k.shade(u, v, w, h, f, SHAWL, 3, grain=0.5)
        for y in range(h):                                        # crochê em losangos
            for x in range(w):
                if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                    k.shift(u, v, x, y, SHAWL, -2)
        if f not in ("up", "down") and h > 4:                     # franja
            for x in range(w):
                if x % 2:
                    px[u + x, v + h - 1] = CLEAR
                else:
                    px[u + x, v + h - 1] = SHAWL[5]

    def p_rag(u, v, w, h, f):
        k.shade(u, v, w, h, f, RAG, 3)
        if f not in ("up", "down") and h > 4:
            for x in range(w):
                if k.noise(x, 3, u + v, 1.3) > 0.1:
                    px[u + x, v + h - 1] = CLEAR

    def p_hair(u, v, w, h, f):
        sd = k.shade(u, v, w, h, f, HAIR, 3, grain=0.3)
        if f in ("up", "down"):
            return
        for x in range(w):                                        # fios; ralo nas pontas
            if x % 2:
                for y in range(h):
                    k.shift(u, v, x, y, HAIR, -2)
            cut = int((k.noise(x, 5, sd, 1.2) + 1) * h * 0.28)
            for y in range(h - cut, h):
                px[u + x, v + y] = CLEAR

    def p_wood(u, v, w, h, f):
        sd = k.shade(u, v, w, h, f, WOOD, 3, grain=0.9)
        if f not in ("up", "down"):
            for x in range(w):
                if k.noise(x, 0, sd, 1.4) > 0.2:
                    for y in range(h):
                        k.shift(u, v, x, y, WOOD, -1)

    def p_bone(u, v, w, h, f):
        k.shade(u, v, w, h, f, BONE, 3, grain=0.3)

    def p_tooth(u, v, w, h, f):
        k.shade(u, v, w, h, f, BONE, 4, contrast=0.6, grain=0.2)

    def p_claw(u, v, w, h, f):
        k.shade(u, v, w, h, f, CLAW, 2, contrast=-1.2, grain=0.3)  # a ponta (embaixo) é a parte clara

    def p_skull(u, v, w, h, f):
        k.shade(u, v, w, h, f, BONE, 3, grain=0.3)
        if f == "north" and w >= 5 and h >= 5:                    # caveirinha: órbitas e dentes
            for ex in (1, w - 3):
                for dy in (1, 2):
                    for dx in (0, 1):
                        px[u + ex + dx, v + dy] = CLAW[0]
            for x in range(1, w - 1, 2):
                px[u + x, v + h - 1] = CLAW[1]

    def p_glow(u, v, w, h, f):
        if awake:
            k.shade(u, v, w, h, f, glow, 3, grain=0.6)
            k.emit(u, v, w, h)
        else:
            k.shade(u, v, w, h, f, DIM, 2, grain=0.4)             # dormindo, nada aceso

    def p_eye(u, v, w, h, f):
        if not awake:                                             # pálpebra fechada
            k.shade(u, v, w, h, f, SCALE, 3, grain=0.3)
            if f == "north":
                for x in range(w):
                    px[u + x, v + h - 1] = SCALE[0]
            return
        k.fill(u, v, w, h, glow[3])
        if f == "north":
            for y in range(h):
                px[u + 0, v + y] = glow[1]
                px[u + w - 1, v + y] = glow[1]
                px[u + w // 2, v + y] = SKIRT[0]                  # pupila em fenda
            px[u + 1, v] = glow[4]
        k.emit(u, v, w, h)
        if f == "north":
            for y in range(h):
                k.gpx[u + w // 2, v + y] = (0, 0, 0, 0)

    def p_face(u, v, w, h, f):
        p_scale(u, v, w, h, f)
        if f == "north":                                          # rugas debaixo dos olhos
            for x in range(2, w - 2):
                if x % 3:
                    k.shift(u, v, x, 5, SCALE, -2)

    def p_snout(u, v, w, h, f):
        p_scale(u, v, w, h, f)
        if f in ("east", "west", "north") and h >= 3:             # gengiva escura na beira de baixo
            for x in range(w):
                px[u + x, v + h - 1] = SHAWL[1]

    c, P = k.cube, k.pair
    HUNCH = dict(rot=(22, 0, 0), pivot=(0, 16, 0))
    HUMP = dict(rot=(38, 0, 0), pivot=(0, 24, 4))

    # ---------- corpo: saia em camadas, tronco curvado, xale, corcova ----------
    body = [
        c((-10, 0, -8), (20, 6, 16), p_hem),
        c((-9, 6, -7.5), (18, 5, 15), p_skirt),
        c((-8, 11, -7), (16, 5, 14), p_skirt),
        *[c((x, 0.5, -8.7), (3, 5, 0.6), p_rag, rot=(-9, 0, 0), pivot=(x, 5.5, -8.4)) for x in (-8, -2, 4.5)],
        *[c((x, 0.5, 8.1), (3, 4.5, 0.6), p_rag, rot=(9, 0, 0), pivot=(x, 5, 8.4)) for x in (-6.5, 2)],
        *P((9.9, 0.5, -5), (0.6, 5, 3), p_rag, rot=(0, 0, -9), pivot=(10.2, 5.5, -3.5)),
        *P((9.9, 0.5, 2), (0.6, 4, 3), p_rag, rot=(0, 0, -9), pivot=(10.2, 4.5, 3.5)),
        c((-8.5, 15, -7.5), (17, 2, 15), p_rag),                                  # cinto de corda
        c((3, 13.2, -8.6), (3, 3.2, 1.6), p_rag),                                 # nó do cinto
        c((-7.5, 10.5, -8.9), (4, 5, 2), p_wood),                                 # bolsa de couro
        c((5.6, 10, -8.5), (1, 4.5, 1), p_bone, rot=(0, 0, 10)),
        c((7.2, 11, -8.5), (1, 3.5, 1), p_bone, rot=(0, 0, -12)),
        c((-2.2, 11.3, -9.2), (3, 3, 2.2), p_skull),                              # caveirinha pendurada
        c((-7.5, 16, -6.5), (15, 13, 11), p_skirt, **HUNCH),                      # tronco
        c((-3.5, 17, -7.7), (7, 8, 1.3), p_belly, **HUNCH),                       # papo
        c((-9.5, 24, -7.5), (19, 6, 14), p_shawl, **HUNCH),                       # xale nos ombros
        *P((3, 17, -8.5), (4.5, 8, 1), p_shawl, **HUNCH),                         # pontas do xale na frente
        c((-6.5, 24, 2), (13, 10, 8), p_shawl, **HUMP),                           # corcova
        *[c((-1, 34, 3 + i * 2.2), (2, 2, 1.5), p_scute, **HUMP) for i in range(3)],
        *[c((-1, 26 + i * 2.8, 10), (2, 1.6, 2), p_scute, **HUMP) for i in range(3)],
        *[c((x, 21.8 + abs(i - 2) * 1.0, -8.4), (1.1, 3.4 if i == 2 else 2.4, 1), p_tooth, **HUNCH)
          for i, x in enumerate((-5, -2.9, -0.55, 1.8, 3.9))],                    # colar de dentes
        c((-4, 26, -11), (8, 6, 7), p_scale, rot=(35, 0, 0), pivot=(0, 28, -8)),  # pescoço
    ]
    for cubes in (P((2.5, 0, -12.5), (5, 2, 5.5), p_scale),                        # pés de jacaré saindo da saia
                  *[P((2.6 + i * 1.75, 0, -14.2), (1.2, 1.5, 2.2), p_claw) for i in range(3)]):
        body.extend(cubes)
    k.bone("body", "root", (0, 16, 0), body)

    # ---------- cabeça de jacaré ----------
    head = [
        c((-5, 28, -15), (10, 8, 9), p_face),
        *P((4.6, 28, -14), (1.4, 4, 6), p_scale),                                 # bochechas
        *P((1.4, 36, -15.6), (3.8, 1.5, 3.2), p_scute, rot=(0, 0, -10)),          # arcos dos olhos
        *P((1.9, 34.1, -15.5), (2.6, 1.6, 0.7), p_eye),
        c((-4, 31, -27), (8, 3, 12), p_snout),                                    # focinho
        c((-4.5, 31, -28.6), (9, 3.5, 3.6), p_snout),                             # ponta do focinho, mais larga
        *P((1.4, 34.3, -28.2), (2, 1.2, 2), p_scute),                             # narinas
        *[c((-1, 34, z), (2, 1, 2), p_scute) for z in (-24.5, -21, -17.5)],
        *[cube for z in (-27.2, -24.6, -22, -19.4, -16.8) for cube in P((3.3, 29.5, z), (0.8, 1.6, 0.8), p_tooth)],
        *P((1.6, 29.1, -28.7), (1, 2.1, 1), p_tooth),                             # presas da frente
        *[c((x, 36 - n, -6.6), (2.5, n, 1), p_hair, rot=(-7, 0, 0), pivot=(x, 36, -6)) for x, n in
          ((-5.6, 12), (-2.8, 15), (0.2, 13), (3, 10))],                          # cabelo ralo nas costas
        *P((5.3, 27, -10.5), (0.8, 8.5, 3.5), p_hair),
        c((-3.2, 36, -11.5), (6.4, 1, 5.5), p_hair),
        c((-3.6, 36, -14), (1.5, 1, 1.5), p_scute),                               # verrugas
        c((2.3, 36, -12.4), (1.2, 0.8, 1.2), p_scute),
    ]
    k.bone("head", "body", (0, 31, -8), head)
    jaw = [
        c((-3.5, 28.5, -26.5), (7, 2.5, 12), p_snout),
        c((-3, 27.6, -18.5), (6, 1.5, 4.5), p_belly),
        *[cube for z in (-26, -23.2, -20.4, -17.6) for cube in P((2.5, 31, z), (0.8, 1.4, 0.8), p_tooth)],
        c((-3, 29.7, -25.5), (6, 1, 10), p_glow, faces=("up",)),                  # goela
        c((-2.5, 25.4, -15), (5, 3.2, 4), p_belly),                               # papada
    ]
    k.bone("jaw", "head", (0, 30, -15), jaw)

    # ---------- braços: manga do xale, antebraço escamoso, garras e a pulseira acesa ----------
    for side, s in (("left", 1), ("right", -1)):
        x0 = 8 if s == 1 else -12
        k.bone(f"arm_{side}", "body", (s * 9, 28, -4), [
            c((x0, 18, -6), (4, 11, 4), p_shawl),
            c((x0 - 0.3, 16.6, -6.3), (4.6, 3, 4.6), p_rag),
        ], rotation=(-25, 0, 0))
        hand = [
            c((x0, 6.4, -6), (4, 3.2, 4), p_scale),                               # mão livre, de garras abertas
            *[c((x0 + 0.2 + i * 1.4, 4, -6.3), (1, 2.8, 1), p_claw) for i in range(3)],
            c((x0 + 1.5, 4.8, -2.4), (1, 2, 1), p_claw),
        ] if s == 1 else [c((x0 + 0.2, 7, -5.8), (3.6, 2.8, 3.6), p_scale)]       # só o pulso: o punho vai no cajado
        k.bone(f"forearm_{side}", f"arm_{side}", (s * 10, 18, -4), [
            c((x0 + 0.5, 9, -5.5), (3, 9, 3), p_scale),
            c((x0 + 1.5, 16.5, -2.9), (1, 2, 1.6), p_scute),                      # espora do cotovelo
            c((x0 - 0.2, 9.6, -6.2), (4.4, 1.2, 4.4), p_glow),                    # pulseira
            *hand,
        ], rotation=(-35, 0, 0))

    # ---------- cajado torto, com a brasa presa em três garras de madeira ----------
    # O punho fechado é deste osso, e o pivô é o meio dele: os dedos abraçam a madeira em qualquer pose.
    k.bone("staff", "forearm_right", (-10, 7, -4), [
        c((-12.2, 4.9, -3), (4.4, 4.5, 2.2), p_scale),                            # palma, atrás da madeira
        *[cube for i in range(3) for cube in (
            c((-12.3, 5 + i * 1.45, -5), (1.3, 1.3, 2.4), p_scale),               # dedo: lado de fora,
            c((-12.3, 5 + i * 1.45, -6.3), (3.6, 1.3, 1.3), p_scale),             # frente
            c((-8.9, 5.15 + i * 1.45, -6.1), (1.1, 1, 2.4), p_claw))],            # e a garra fechando por dentro
        c((-9, 9.3, -5), (1.3, 1.3, 3.2), p_scale),                               # polegar
        c((-11, 9.45, -6), (3.2, 1, 1), p_claw),
        c((-11, -6.2, -5), (2, 24.2, 2), p_wood),
        c((-11, 17, -5), (2, 14, 2), p_wood, rot=(0, 0, -7), pivot=(-10, 17, -4)),
        c((-12.7, 30.4, -5), (2, 12, 2), p_wood, rot=(0, 0, 8), pivot=(-11.7, 30.4, -4)),
        c((-12.5, 41.4, -6.5), (5, 2, 5), p_wood),
        c((-12, 43.4, -6), (4, 4, 4), p_glow),                                    # a brasa
        c((-13.2, 42.4, -5), (1, 5.2, 2), p_wood, rot=(0, 0, 12)),
        c((-7.8, 42.4, -5), (1, 5.2, 2), p_wood, rot=(0, 0, -12)),
        c((-11, 42.4, -2.4), (2, 5.2, 1), p_wood, rot=(-12, 0, 0)),
        c((-11.3, 20, -5.3), (2.6, 1.5, 2.6), p_rag),                             # amarras
        c((-12.2, 33, -5.3), (2.6, 1.2, 2.6), p_rag),
        c((-13.6, 36, -5.5), (1, 4, 1), p_bone, rot=(0, 0, 8)),                   # osso pendurado
        c((-8.6, 34, -4.5), (0.5, 6, 2), p_hair),                                 # pena
        c((-12.6, 24.6, -6.9), (3, 3, 2.5), p_skull),                             # caveirinha amarrada
    ], rotation=(60, 0, 0))

    # ---------- rabo em três gomos, com duas fileiras de placas ----------
    k.bone("tail", "body", (0, 8, 7), [
        c((-4, 3, 6), (8, 7, 10), p_scale),
        c((-3, 2.5, 6.5), (6, 1, 9), p_belly),
        *[cube for z in (7, 10.2, 13.4) for cube in P((0.6, 10, z), (1.5, 1.5, 2), p_scute)],
    ], rotation=(-12, 0, 0))
    k.bone("tail2", "tail", (0, 6, 16), [
        c((-3, 3, 15), (6, 5, 10), p_scale),
        *[c((-0.75, 8, z), (1.5, 1.5, 2), p_scute) for z in (16, 19.2, 22.4)],
    ], rotation=(-10, 0, 0))
    k.bone("tail3", "tail2", (0, 5, 25), [
        c((-2, 3, 24), (4, 4, 8), p_scale),
        c((-1, 3.4, 31), (2, 2.6, 5), p_scale),
        c((-0.5, 7, 25), (1, 1.4, 6), p_scute),
    ], rotation=(-8, 0, 0))

    return k, k.finish("geometry.cuca", 5, 5, 1.5)


BREATH = {"scale": {"0.0": [1, f"1 + {sway(120, 0.015)}", 1]}}
anims = {"format_version": "1.8.0", "animations": {
    # dorme encolhida, de cabeça baixa, o rabo enrolado em volta do corpo
    "sleep": {"loop": True, "animation_length": 4.0, "bones": {
        "body": dict(BREATH, rotation={"0.0": [28, 0, 0]}, position={"0.0": [0, -3, 0]}),
        "head": {"rotation": {"0.0": [f"30 + {sway(90, 2)}", 14, 0]}},
        "jaw": {"rotation": {"0.0": [f"3 + {sway(90, 3)}", 0, 0]}},
        "arm_left": {"rotation": {"0.0": [20, 0, 0]}},
        "arm_right": {"rotation": {"0.0": [17, 0, 0]}}, "forearm_right": {"rotation": {"0.0": [-80, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 40, 0]}}, "tail2": {"rotation": {"0.0": [0, 50, 0]}},
        "tail3": {"rotation": {"0.0": [0, f"45 + {sway(90, 6)}", 0]}},
    }},
    # acorda: joga a cabeça para trás, goela aberta, braços abertos
    "wake": {"animation_length": 1.5, "bones": {
        "body": {"rotation": {"0.0": [28, 0, 0], "0.6": [-14, 0, 0], "1.5": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [30, 14, 0], "0.6": [-35, 0, 0], "1.2": [-35, 0, 0], "1.5": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.6": [38, 0, 0], "1.2": [38, 0, 0], "1.5": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [20, 0, 0], "0.6": [-110, 0, 0], "1.5": [0, 0, 0]}},
        "arm_right": {"rotation": {"0.0": [17, 0, 0], "0.6": [-60, 0, 0], "1.5": [0, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [-80, 0, 0], "0.6": [0, 0, 0], "1.5": [0, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 40, 0], "0.6": [-10, 0, 0], "1.5": [0, 0, 0]}},
        "tail2": {"rotation": {"0.0": [0, 50, 0], "0.6": [-14, 0, 0], "1.5": [0, 0, 0]}},
    }},
    "idle": {"loop": True, "animation_length": 3.0, "bones": {
        "body": dict(BREATH, rotation={"0.0": [sway(120, 1.5), 0, 0]}),
        "head": {"rotation": {"0.0": [sway(120, 3), sway(60, 10), 0]}},
        "jaw": {"rotation": {"0.0": [f"5 + {sway(120, 4)}", 0, 0]}},
        "tail": {"rotation": {"0.0": [0, sway(120, 14), 0]}},
        "tail2": {"rotation": {"0.0": [0, sway(120, 20, -60), 0]}},
        "tail3": {"rotation": {"0.0": [0, sway(120, 24, -120), 0]}},
        "arm_left": {"rotation": {"0.0": [sway(120, 4), 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [sway(120, 5, 40), 0, 0]}},
    }},
    # golpe de cajado: ergue e desce
    "staff": {"animation_length": 0.7, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.25": [-75, 0, 0], "0.4": [-15, 0, 0], "0.7": [0, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 0, 0], "0.4": [20, 0, 0], "0.7": [0, 0, 0]}},
        "body": {"rotation": {"0.0": [0, 0, 0], "0.25": [-10, 0, 0], "0.4": [16, 0, 0], "0.7": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.3": [30, 0, 0], "0.7": [0, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 0, 0], "0.4": [0, -25, 0], "0.7": [0, 0, 0]}},
    }},
    # cantiga: cabeça para o alto, goela aberta, os dois braços erguidos, balançando
    "sing": {"loop": True, "animation_length": 2.0, "bones": {
        "head": {"rotation": {"0.0": [-40, sway(180, 12), 0]}},
        "jaw": {"rotation": {"0.0": [f"34 + {sway(720, 6)}", 0, 0]}},
        "arm_left": {"rotation": {"0.0": [f"-80 + {sway(180, 12)}", 0, 0]}},
        "arm_right": {"rotation": {"0.0": [f"-80 - {sway(180, 12)}", 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [-25, 0, 0]}}, "forearm_right": {"rotation": {"0.0": [15, 0, 0]}},
        "body": {"rotation": {"0.0": [-8, sway(180, 6), 0]}},
        "tail": {"rotation": {"0.0": [0, sway(180, 20), 0]}},
        "tail2": {"rotation": {"0.0": [0, sway(180, 26, -60), 0]}},
    }},
    # reaparece depois de sumir: cresce do nada, encolhida, e se abre
    "appear": {"animation_length": 0.5, "bones": {
        "body": {"scale": {"0.0": [0.1, 0.1, 0.1], "0.25": [1.12, 1.12, 1.12], "0.5": [1, 1, 1]},
                 "rotation": {"0.0": [30, 0, 0], "0.5": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [25, 0, 0], "0.5": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.25": [26, 0, 0], "0.5": [0, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 60, 0], "0.5": [0, 0, 0]}},
    }},
    # gesto dos ataques de fase: cajado no alto, a outra mão estendida
    "cast": {"animation_length": 1.2, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.3": [-100, 0, 0], "0.9": [-100, 0, 0], "1.2": [0, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [0, 0, 0], "0.3": [20, 0, 0], "0.9": [20, 0, 0], "1.2": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.3": [-60, 0, 0], "0.9": [-60, 0, 0], "1.2": [0, 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [0, 0, 0], "0.3": [-30, 0, 0], "0.9": [-30, 0, 0], "1.2": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.3": [-20, 0, 0], "0.9": [-20, 0, 0], "1.2": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.3": [28, 0, 0], "0.9": [28, 0, 0], "1.2": [0, 0, 0]}},
    }},
    # a morte: joga a cabeça para trás num grito, cambaleia, desaba para a frente e encolhe até sumir na fumaça
    "death": {"animation_length": 2.5, "bones": {
        "body": {"rotation": {"0.0": [0, 0, 0], "0.4": [-16, 0, 0], "0.9": [-10, 0, -8], "1.4": [22, 0, 9], "2.0": [62, 0, 12], "2.5": [70, 0, 12]},
                 "scale": {"0.0": [1, 1, 1], "1.7": [1, 1, 1], "2.2": [0.6, 0.5, 0.6], "2.5": [0.05, 0.05, 0.05]}},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.4": [-38, 0, 0], "0.9": [-30, 12, 0], "1.4": [10, -14, 0], "2.0": [28, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.3": [44, 0, 0], "1.3": [40, 0, 0], "2.0": [14, 0, 0]}},
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.4": [-130, 0, -24], "0.9": [-90, 0, -40], "1.4": [-30, 0, -20], "2.0": [20, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.4": [-110, 0, 24], "0.9": [-70, 0, 42], "1.4": [-20, 0, 20], "2.0": [24, 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [0, 0, 0], "0.4": [-40, 0, 0], "1.4": [-10, 0, 0]}},
        "tail": {"rotation": {"0.0": [0, 0, 0], "0.3": [0, 40, 0], "0.6": [0, -40, 0], "0.9": [0, 34, 0], "1.2": [0, -30, 0], "1.6": [0, 14, 0], "2.0": [0, 0, 0]}},
    }},
}}

# inclinação do cajado em cada animação (0 = em pé, positivo = ponta para a frente)
for name, lean in {
    "sleep": 0, "idle": 0, "sing": 0, "appear": 0,
    "wake": {"0.0": 0, "0.6": -10, "1.5": 0},
    "staff": {"0.0": 0, "0.25": -35, "0.4": 80, "0.7": 0},
    "cast": {"0.0": 0, "0.3": -5, "0.9": -5, "1.2": 0},
    "death": {"0.0": 0, "0.4": -20, "0.9": 10, "1.4": 30, "2.0": 75, "2.5": 80},
}.items():
    hold(anims["animations"][name]["bones"], ("body", "arm_right", "forearm_right"), 0, lean)

if __name__ == "__main__":
    geo = None
    for variant in GLOWS:
        kit, g = build(variant)
        geo = geo or g
        assert g == geo, "as variantes têm de dividir o mesmo modelo"
        name = "cuca" + ("_" + variant if variant else "")
        kit.tex.save(ASSETS / f"textures/entity/{name}.png")
        kit.glow.save(ASSETS / f"textures/entity/{name}_glowmask.png")
        print("escrito", name, "|", kit.used())
    write_json(ASSETS / "geckolib/models/entity/cuca.geo.json", geo)
    write_json(ASSETS / "geckolib/animations/entity/cuca.animation.json", anims)
