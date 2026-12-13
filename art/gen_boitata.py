"""Gera o Boitatá (modelo GeckoLib, textura, máscara de brilho, animações) e os ícones do Olho e do ovo gerador.

Uso: python3 art/gen_boitata.py
Estilo: cubos com muito detalhe (art/modelkit.py), 2 px por unidade. A cobra de fogo da lenda (Simões Lopes
Neto), gigante: 14 gomos, ~18 blocos com a escala 2 do renderer.
  - cabeça de víbora: crânio, focinho em dois degraus, sobrancelhas de crosta em V, olhos de farol com fenda,
    chifres carbonizados varridos para trás, juba e capuz de fogo, mandíbula articulada com fileiras de dentes,
    duas presas compridas, garganta em brasa e língua bifurcada;
  - corpo: cada gomo tem seção arredondada (barriga clara, flancos de escamas em fogo, dorso de crosta
    carbonizada com rachaduras acesas), um espinho dorsal, labaredas e um olho saltado em cada flanco — o
    Boitatá come os olhos dos bichos mortos e fica cheio de olhos pelo corpo;
  - entre os gomos aparece o miolo em brasa branca.
Só o fogo brilha no escuro (a crosta e os chifres ficam escuros e recortam a silhueta).
O modelo olha para o norte (-Z); chão em y=0.
Ossos: root > head > (jaw > tongue, mane, frill_left, frill_right); root > segment_1 > ... > segment_14;
       flame_N (filho de segment_N) só carrega as labaredas (animação "flicker").
Rotações: +X leva a ponta de baixo para TRÁS; num cubo comprido em Z, +X ergue a ponta de trás.
"""
import math
from pathlib import Path

from PIL import Image

from modelkit import Kit, hx, ramp, write_json, CLEAR

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

FIRE = ramp("#fffbe6", "#fff0a8", "#ffe066", "#ffc23a", "#ff9a2a", "#ff6a1a", "#e0401a", "#b8261a", "#7a1810",
            "#4a0e0a")                                                   # branco-quente → vermelho escuro
CRUST = ramp("#0c0404", "#160706", "#220b08", "#32100a", "#48180c", "#642410")   # crosta carbonizada
BONE = ramp("#6a5a40", "#a8946c", "#d8c89c", "#f2e8c8", "#fffdf0")
EYE_W, EYE_B, EYE_P = hx("#f4fbff"), hx("#a9cfe8"), hx("#06080e")     # olhos roubados: branco-azulados, fenda preta

k = Kit(256, 320)
px, gpx = k.px, k.gpx


def q(v):
    """Arredonda para meio (1 px de textura)."""
    return max(0.5, round(v * 2) / 2)


def fire(i):
    return FIRE[max(0, min(len(FIRE) - 1, round(i)))]


def lit(u, v, x, y, c):
    px[u + x, v + y] = c
    gpx[u + x, v + y] = c


# ---------------- pintores ----------------
def p_scales(u, v, w, h, f, hot=0.0):
    """Flanco: escamas de fogo em fileiras desencontradas, mais escuras perto do dorso e claras perto da barriga."""
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            if f == "up":
                i = 6.0
            elif f == "down":
                i = 2.5
            else:
                i = 6.6 - 3.6 * (y / max(1, h - 1))
            i += k.noise(x, y, sd, 2.2) * 0.9 - hot
            row = y // 3
            cx = (x + (row % 2) * 2) % 4
            if y % 3 == 2 and cx in (0, 3):
                i += 2.6                                   # contorno escuro da escama
            elif y % 3 == 2:
                i += 1.0
            elif y % 3 == 0 and cx in (1, 2):
                i -= 1.2                                   # brilho no meio da escama
            lit(u, v, x, y, fire(i))


def p_scales_hot(u, v, w, h, f):
    p_scales(u, v, w, h, f, hot=1.0)


def p_crust(u, v, w, h, f, cracks=0.16):
    """Crosta carbonizada com rachaduras acesas (só as rachaduras brilham)."""
    sd = k.shade(u, v, w, h, f, CRUST, 3, contrast=0.6, grain=0.9)
    for y in range(h):
        for x in range(w):
            n = k.noise(x, y, sd + 500, 2.6)
            if abs(n) < cracks:
                lit(u, v, x, y, fire(2 + abs(n) / cracks * 3))
            elif abs(n) < cracks * 1.9:
                px[u + x, v + y] = fire(8)
    if f not in ("up", "down"):                            # a crosta acende onde encosta no flanco
        for x in range(w):
            if (x * 7 + sd) % 3:
                lit(u, v, x, h - 1, fire(5))


def p_crust_dark(u, v, w, h, f):
    p_crust(u, v, w, h, f, cracks=0.07)


def p_belly(u, v, w, h, f):
    """Barriga: placas largas em brasa clara."""
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            i = 1.6 + k.noise(x, y, sd, 2.0) * 0.8
            across = y if f in ("up", "down") else x
            if across % 4 == 3:
                i += 2.5
            if f not in ("up", "down") and y == 0:
                i += 1.5
            lit(u, v, x, y, fire(i))


def p_core(u, v, w, h, f):
    """Miolo em brasa branca, que aparece nas frestas entre os gomos."""
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            lit(u, v, x, y, fire(0.6 + k.noise(x, y, sd, 1.8) * 1.2))


def p_horn(u, v, w, h, f):
    sd = k.shade(u, v, w, h, f, CRUST, 3, contrast=0.9, grain=0.8)
    for y in range(h):
        for x in range(w):
            if abs(k.noise(x, y, sd + 90, 2.0)) < 0.08:
                lit(u, v, x, y, fire(5))


def p_horn_tip(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 1, contrast=0.9, grain=0.5)


def p_flame(u, v, w, h, f, hot=0.0, base=0.35):
    """Labareda recortada: línguas de alturas diferentes, branco-quente na base e vermelho nas pontas."""
    k._seed += 1
    sd = k._seed
    k.fill(u, v, w, h, CLEAR)
    step = 5
    peaks = [(c, base + (1 - base) * (0.5 + 0.5 * k.noise(c, 0, sd, 1.0))) for c in range(-step, w + step, step)]
    for x in range(w):
        top = 0.0
        for c, p in peaks:
            d = abs(x - c - (sd * 3) % step) / (step * 0.75)
            if d < 1:
                top = max(top, p * (1 - d * d * 0.85))
        top = max(top, base * 0.5)
        col_h = max(1, round(top * h))
        for yy in range(col_h):                            # yy = altura a partir da base
            t = yy / max(1, h - 1)
            i = 0.8 + 7.5 * t / max(0.35, top) * 0.75 + k.noise(x, yy, sd, 1.7) * 1.1 - hot
            lit(u, v, x, h - 1 - yy, fire(min(i, 7.4)))


def p_flame_hot(u, v, w, h, f):
    p_flame(u, v, w, h, f, hot=1.0, base=0.45)


def p_frill(u, v, w, h, f):
    """Capuz de fogo: leque arredondado de borda recortada, com nervuras escuras, como o capuz de uma naja."""
    k._seed += 1
    sd = k._seed
    k.fill(u, v, w, h, CLEAR)
    cx, cy = (w - 1) / 2, (h - 1) * 0.55
    for y in range(h):
        for x in range(w):
            d = math.hypot((x - cx) / (w / 2), (y - cy) / (h * 0.55 if y > cy else h * 0.6))
            edge = 0.92 + k.noise(x, y, sd, 1.3) * 0.22
            if d > edge:
                continue
            i = 1.5 + 5.5 * (d / edge) + k.noise(x, y, sd + 3, 2.0) * 0.8
            if (x + y // 2) % 4 == 0:
                i += 2.2
            lit(u, v, x, y, fire(min(i, 8)))


def p_flank_eye(u, v, w, h, f):
    """Olho roubado no flanco: amêndoa branco-azulada com fenda, dentro de uma órbita de crosta."""
    k.fill(u, v, w, h, CLEAR)
    cx, cy = (w - 1) / 2, (h - 1) / 2
    for y in range(h):
        for x in range(w):
            dx, dy = abs(x - cx) / (w / 2), abs(y - cy) / (h / 2)
            d = dx ** 1.6 + dy * (1.0 + dx)                # amêndoa: pontuda nos cantos
            if d > 1.12:
                continue
            if d > 0.78:
                px[u + x, v + y] = CRUST[0 if d < 0.95 else 2]
            elif abs(x - cx) < 1.0:
                px[u + x, v + y] = EYE_P
            else:
                lit(u, v, x, y, EYE_W if d < 0.5 else EYE_B)


def p_head_eye(u, v, w, h, f):
    """Olho de farol da cabeça: branco-quente com fenda preta, numa órbita escura."""
    k.fill(u, v, w, h, CRUST[0])
    if f in ("up", "down"):
        return
    mid = (w - 1) / 2
    for y in range(1, h - 1):
        for x in range(1, w - 1):
            if abs(x - mid) < 1.0:
                px[u + x, v + y] = EYE_P
            else:
                lit(u, v, x, y, fire(0.0 + 2.6 * (y / h) + (0.8 if x in (1, w - 2) else 0)))


def p_spike(u, v, w, h, f):
    """Espinho dorsal: crosta escura com rachaduras e a base acesa."""
    p_crust(u, v, w, h, f, cracks=0.1)
    if f not in ("up", "down"):
        for x in range(w):
            lit(u, v, x, h - 1, fire(2 + (x % 3)))


def p_skull(u, v, w, h, f):
    """Cabeça: escamas nos lados, crosta rachada em cima, garganta em brasa embaixo."""
    if f == "up":
        p_crust(u, v, w, h, f, cracks=0.2)
    elif f == "down":
        p_throat(u, v, w, h, f)
    else:
        p_scales(u, v, w, h, f)


def p_throat(u, v, w, h, f):
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            edge = min(x, w - 1 - x)
            i = 1.6 + (2.5 if edge < 2 else 0) + k.noise(x, y, sd, 2.0) * 1.0
            if (x + y) % 5 == 0:
                i += 1.5
            lit(u, v, x, y, fire(i))


def p_jaw(u, v, w, h, f):
    if f == "up":
        p_throat(u, v, w, h, f)
    elif f == "down":
        p_belly(u, v, w, h, f)
    else:
        p_scales(u, v, w, h, f, hot=0.8)
        for x in range(w):                                 # lábio escuro
            px[u + x, v] = CRUST[1]
            gpx[u + x, v] = CLEAR


def p_nostril(u, v, w, h, f):
    k.fill(u, v, w, h, CRUST[1])
    if f == "north":
        for y in range(h):
            for x in range(w):
                lit(u, v, x, y, fire(1.5 if 0 < x < w - 1 else 5))


def teeth(down=True):
    def p(u, v, w, h, f):
        k.fill(u, v, w, h, CLEAR)
        for x in range(w):
            m = x % 3
            if m == 2:
                continue
            ln = h if m == 0 else max(1, h - 1)
            for i in range(ln):
                if m == 1 and i == ln - 1 and ln > 1:
                    continue
                y = i if down else h - 1 - i
                px[u + x, v + y] = BONE[4 if i == 0 else (3 if i < ln - 1 else 2)]
    return p


p_teeth_down, p_teeth_up = teeth(True), teeth(False)


def p_fang(u, v, w, h, f):
    k.shade(u, v, w, h, f, BONE, 2, contrast=1.6, grain=0.3)


def p_tongue(u, v, w, h, f):
    k._seed += 1
    for y in range(h):
        for x in range(w):
            lit(u, v, x, y, fire(1 + ((x + y) % 3)))


# ---------------- cabeça ----------------
def horn(side):
    """Chifre em três trechos, curvando para trás e para cima."""
    x = 4.25 if side > 0 else -6.75
    return [
        k.cube((x, 10.5, -6), (2.5, 2.5, 6), p_horn, rot=(26, 0, 0), pivot=(x + 1.25, 11.5, -6)),
        k.cube((x + 0.5, 13.4, -0.9), (1.5, 1.5, 5), p_horn, rot=(46, 0, 0), pivot=(x + 1.25, 14.15, -0.9)),
        k.cube((x + 0.75, 17.2, 2.6), (1, 1, 3.5), p_horn_tip, rot=(64, 0, 0), pivot=(x + 1.25, 17.7, 2.6)),
    ]


k.bone("head", "root", (0, 6, -1), [
    k.cube((-7, 3.5, -12), (14, 8.5, 11), p_skull),                                       # crânio largo
    k.cube((-4.75, 3.5, -17.5), (9.5, 5.5, 5.5), p_skull),                                # focinho estreito
    k.cube((-3.5, 3.5, -21.5), (7, 4, 4), p_skull),                                       # ponta do focinho
    k.cube((-2, 9, -17), (4, 1, 5.5), p_crust_dark),                                      # crista do nariz
    k.cube((-1.25, 7.5, -20.5), (2.5, 0.75, 3), p_crust_dark),
    *k.pair((1.5, 6.25, -21.75), (1, 0.75, 0.5), p_nostril),                              # narinas acesas
    *k.pair((3.75, 6.75, -12.75), (3.5, 4.25, 5.5), p_head_eye),                          # olhos de farol
    *k.pair((2.25, 10.75, -14), (5.75, 2, 8), p_crust_dark, rot=(0, 0, 16), pivot=(2.25, 10.75, -10)),  # sobrancelhas
    *horn(1), *horn(-1),
    *k.pair((6.5, 9.5, -3.5), (1, 1.5, 3.5), p_horn, rot=(30, 0, 0), pivot=(7, 10, -3.5)),   # chifrinhos da bochecha
    *k.pair((6.25, 5.5, -3), (1, 1.25, 3), p_horn, rot=(14, 0, 0), pivot=(6.75, 6, -3)),
    # dentes de cima: por fora da mandíbula, aparecem mesmo de boca fechada
    *k.pair((6, 2, -11.75), (0.5, 1.5, 7), p_teeth_down, faces=("east", "west")),
    *k.pair((4, 2, -17.25), (0.5, 1.5, 5.25), p_teeth_down, faces=("east", "west")),
    *k.pair((2.9, 2.25, -21.25), (0.5, 1.25, 3.75), p_teeth_down, faces=("east", "west")),
    k.cube((-1.5, 2.25, -21.4), (3, 1.25, 0.5), p_teeth_down, faces=("north", "south")),
    *k.pair((2, 0.75, -21.7), (0.75, 2.75, 0.75), p_fang),                                # presas
    *k.pair((2.1, -0.5, -21.6), (0.5, 1.25, 0.5), p_fang),
])
k.bone("jaw", "head", (0, 3.5, -2), [
    k.cube((-5.5, 1, -12), (11, 2.5, 10.5), p_jaw),
    k.cube((-3.75, 1, -17.5), (7.5, 2.5, 5.5), p_jaw),
    k.cube((-2.75, 1.25, -20.25), (5.5, 2.25, 2.75), p_jaw),
    *k.pair((4.75, 3.5, -11.5), (0.5, 1.5, 7), p_teeth_up, faces=("east", "west")),
    *k.pair((3, 3.5, -17), (0.5, 1.5, 5), p_teeth_up, faces=("east", "west")),
    k.cube((-2.25, 3.5, -20), (4.5, 1.25, 0.5), p_teeth_up, faces=("north", "south")),
    *k.pair((1.5, 3.5, -19.75), (0.75, 2, 0.75), p_fang),                                 # presas de baixo
], rotation=(5, 0, 0))
k.bone("tongue", "jaw", (0, 3.6, -12), [
    k.cube((-0.75, 3.55, -19.5), (1.5, 0.5, 9), p_tongue),
    *k.pair((0.2, 3.55, -24), (0.6, 0.5, 4.5), p_tongue),
])
k.bone("mane", "head", (0, 12, -6), [                                                      # juba de fogo
    k.cube((0, 11.5, -13), (0, 12, 14), p_flame_hot, faces=("east", "west")),
    k.cube((-6, 11.5, -5), (12, 10, 0), p_flame_hot, faces=("north", "south")),
    k.cube((-4.5, 11, -9.5), (9, 7, 0), p_flame, faces=("north", "south")),
])
for name, s in (("left", 1), ("right", -1)):                                               # capuz de fogo
    x = 6 if s > 0 else -15
    k.bone("frill_" + name, "head", (7 * s, 6, -2), [
        k.cube((x, -0.5, -2), (9, 16, 0), p_frill, faces=("north", "south")),
    ])

# ---------------- corpo ----------------
WIDTH = [15, 15, 15, 15, 14, 14, 13, 12, 11, 10, 9, 8, 7, 6]
HEIGHT = [12, 12, 12, 12, 11, 11, 10, 10, 9, 8, 7, 7, 6, 5]
LENGTH = [10, 10, 10, 10, 9, 9, 9, 9, 8, 8, 8, 7, 7, 7]          # o hitbox (PART_LAYOUT) segue estes comprimentos
FLAME_H = [13, 14, 13, 12, 12, 11, 11, 10, 10, 9, 8, 8, 7, 6]
EYE_SIZE = [4.5, 4, 3.5, 4, 3, 3.5, 3, 3, 2.5, 2.5, 2, 2]         # um olho por flanco nos 12 primeiros gomos
SEGMENTS = len(WIDTH)
GAP = 0.3
z = -1
for i in range(SEGMENTS):
    w, h, ln = WIDTH[i], HEIGHT[i], LENGTH[i]
    top, bel = q(h * 0.25), q(h * 0.13)
    mid = h - top - bel
    tw, bw = q(w * 0.7), q(w * 0.74)
    z0, zl = z + GAP / 2, ln - GAP
    cubes = [
        k.cube((-w / 2, bel, z0), (w, mid, zl), p_scales),                                 # flancos
        k.cube((-tw / 2, h - top, z0 + 0.25), (tw, top, zl - 0.5), p_crust),               # dorso de crosta
        k.cube((-bw / 2, 0, z0 + 0.25), (bw, bel, zl - 0.5), p_belly),                     # barriga
        k.cube((-w / 2 + 1.5, bel + 1, z), (w - 3, max(0.5, mid - 2), ln), p_core,         # miolo em brasa
               faces=("east", "west", "up", "down")),
        k.cube((-1, h - 0.25, z + ln * 0.2), (2, q(h * 0.2), q(ln * 0.5)), p_spike),          # espinho dorsal em dois degraus
        k.cube((-0.5, h - 0.25 + q(h * 0.2), z + ln * 0.2 + q(ln * 0.2)), (1, q(h * 0.26), q(ln * 0.3)), p_spike),
        *k.pair((tw / 2 - 0.5, h - top - 0.5, z0 + 0.5), (1.5, 1, zl - 1), p_crust_dark,   # quilha lateral
                rot=(0, 0, -20), pivot=(tw / 2, h - top, z0)),
    ]
    if i < len(EYE_SIZE):
        e = EYE_SIZE[i]
        yc = bel + mid * (0.52 + (0.1 if i % 2 else -0.08))
        zc = z + ln * (0.5 + (0.12 if i % 3 == 0 else -0.1 if i % 3 == 1 else 0.02))
        ew = q(e * 1.5)
        cubes += k.pair((w / 2 - 0.25, yc - e / 2, zc - ew / 2), (0.75, e, ew), p_flank_eye, faces=("east", "west"))
        cubes += k.pair((w / 2 - 0.25, yc + e / 2 - 0.75, zc - ew / 2 - 0.25), (1.25, 1, ew + 0.5), p_crust_dark,   # pálpebra
                        rot=(0, 0, -12), pivot=(w / 2, yc + e / 2, zc))
    seg = f"segment_{i + 1}"
    k.bone(seg, "root" if i == 0 else f"segment_{i}", (0, h / 2, z), cubes)
    fh = FLAME_H[i]
    flames = [
        k.cube((0, h - 0.5, z - 1), (0, fh, ln + 2), p_flame, faces=("east", "west")),
        k.cube((-tw / 2, h - 0.5, z + ln * 0.55), (tw, q(fh * 0.7), 0), p_flame, faces=("north", "south")),
    ]
    if i == SEGMENTS - 1:                                                                  # voluta de fogo no rabo
        flames.append(k.cube((0, 0.5, z + ln - 1), (0, 12, 9), p_flame_hot, faces=("east", "west")))
        flames.append(k.cube((-4, 1, z + ln + 1), (8, 9, 0), p_flame, faces=("north", "south")))
    k.bone(f"flame_{i + 1}", seg, (0, h, z + ln / 2), flames)
    z += ln

geo = k.finish("geometry.boitata", 10, 4, 1)


# ---------------- animações ----------------
def wave(phase, amp):
    return f"math.sin((query.anim_time*360) - {phase})*{amp}"


# Onda viajante em S: cada gomo gira PHASE graus atrasado em relação ao anterior. Só isso faria o corpo inteiro
# balançar em volta da cabeça (a soma dos giros tem um termo que não depende do gomo); o primeiro gomo desconta
# esse termo, e sobra uma onda pura de CUM graus que corre da cabeça ao rabo sem tirar o corpo do eixo do hitbox.
PHASE, CUM = 36, 22
AMP = round(CUM * 2 * math.sin(math.radians(PHASE / 2)), 2)
slither = {f"segment_{i + 1}": {"rotation": {"0.0": [0, wave(PHASE * (i + 1), AMP), 0]}} for i in range(SEGMENTS)}
slither["segment_1"] = {"rotation": {"0.0": [0, f"{wave(PHASE, AMP)} - math.cos((query.anim_time*360) - {PHASE / 2})*{CUM}", 0]}}
slither["head"] = {"rotation": {"0.0": [0, f"math.cos((query.anim_time*360) - {PHASE / 2})*{-CUM * 0.45}", 0]}}
slither["jaw"] = {"rotation": {"0.0": ["3 + math.sin(query.anim_time*360)*3", 0, 0]}}             # respira de boca entreaberta
slither["tongue"] = {"position": {"0.0": [0, 0, "math.max(0, math.sin(query.anim_time*1440))*math.max(0, math.sin(query.anim_time*360))*-3"]}}

flicker = {f"flame_{i + 1}": {"scale": {"0.0": [1, f"1 + math.sin(query.anim_time*720 + {i * 67})*0.2", 1]}}
           for i in range(SEGMENTS)}
flicker["mane"] = {"scale": {"0.0": [1, "1 + math.sin(query.anim_time*720 + 40)*0.18", 1]}}
flicker["frill_left"] = {"scale": {"0.0": ["1 + math.sin(query.anim_time*720)*0.07", 1, 1]}}
flicker["frill_right"] = {"scale": {"0.0": ["1 + math.sin(query.anim_time*720 + 180)*0.07", 1, 1]}}

FLARE = {"0.0": [1, 1, 1], "0.15": [1.5, 1.25, 1], "0.35": [1.5, 1.25, 1], "0.5": [1, 1, 1]}
anims = {"format_version": "1.8.0", "animations": {
    "slither": {"loop": True, "animation_length": 1.0, "bones": slither},
    "flicker": {"loop": True, "animation_length": 0.5, "bones": flicker},
    # ergue a cabeça, escancara a boca e abre o capuz antes de cuspir fogo (X negativo ergue o focinho)
    "raise_spit": {"animation_length": 0.5, "bones": {
        "head": {"rotation": {"0.0": [0, 0, 0], "0.2": [-35, 0, 0], "0.3": [-30, 0, 0], "0.5": [0, 0, 0]},
                 "position": {"0.0": [0, 0, 0], "0.2": [0, 4, 0], "0.5": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.15": [42, 0, 0], "0.35": [42, 0, 0], "0.5": [0, 0, 0]}},
        "frill_left": {"scale": FLARE}, "frill_right": {"scale": FLARE}}},
    # bote: avança de boca aberta e fecha a mandíbula no golpe
    "lunge": {"animation_length": 0.4, "bones": {
        "root": {"position": {"0.0": [0, 0, 0], "0.15": [0, 0, -8], "0.4": [0, 0, 0]}},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.1": [-15, 0, 0], "0.2": [10, 0, 0], "0.4": [0, 0, 0]}},
        "jaw": {"rotation": {"0.0": [0, 0, 0], "0.1": [40, 0, 0], "0.2": [-4, 0, 0], "0.4": [0, 0, 0]}}}},
    "burrow": {"loop": "hold_on_last_frame", "animation_length": 1.0, "bones": {
        "root": {"position": {"0.0": [0, 0, 0], "1.0": [0, -20, 0]}}}},
}}

# ---------------- ícone do ovo gerador ----------------
EGG = [
    "................",
    "......oooo......",
    ".....oKKKKo.....",
    "....oKrKKrKo....",
    "...oKKyrryKKo...",
    "...oKrYffYrKo...",
    "..oKryWkkWyrKo..",
    "..oKrYWkkWYrKo..",
    "..oKryfWWfyrKo..",
    "..oKKryffyrKKo..",
    "..oKrKrYYrKrKo..",
    "...oKKrrrrKKo...",
    "....oKKKKKKo....",
    ".....oooooo.....",
    "................",
    "................",
]
EGG_P = {"o": hx("#060202"), "K": CRUST[3], "r": FIRE[7], "y": FIRE[4], "Y": FIRE[2], "f": FIRE[5], "W": FIRE[0],
         "k": EYE_P}


def icon(rows, pal):
    img = Image.new("RGBA", (16, 16), CLEAR)
    p = img.load()
    for y, row in enumerate(rows):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != ".":
                p[x, y] = pal[ch]
    return img


if __name__ == "__main__":
    write_json(ASSETS / "geckolib/models/entity/boitata.geo.json", geo)
    write_json(ASSETS / "geckolib/animations/entity/boitata.animation.json", anims)
    for img, rel in ((k.tex, "textures/entity/boitata.png"), (k.glow, "textures/entity/boitata_glowmask.png"),
                     (icon(EGG, EGG_P), "textures/item/boitata_spawn_egg.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
    print(k.used())
