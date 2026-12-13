"""Gera a armadura 3D de Aço de Nióbio (GeckoLib): o .geo.json e a textura pintada.

Uso: python3 art/gen_armor.py   (depois rode gen_fire_variants.py, gen_water_variants.py e gen_mata_variants.py)
Estilo: cubos com muito detalhe (art/modelkit.py), 2 px por unidade. Aço polido azulado em placas sobrepostas,
frisos anodizados que passam do azul ao roxo (a marca do nióbio) e gemas ciano.
  - elmo: casco, guarda-nuca, proteções de bochecha e barra nasal deixando o rosto à mostra em T, crista
    anodizada em degraus e duas aletas varridas para trás nas têmporas;
  - peitoral: placas de peito, abdômen em lâminas, gola alta, espinha anodizada nas costas, gema no esterno, cinto;
  - braços: ombreiras em três camadas com aleta e gema, manga e braçadeira;
  - pernas: coxa, escarcela (placa do quadril), joelheira com rebite; botas com biqueira, cano e aleta no tornozelo.
As variantes de elemento recolorem tudo que é azul/roxo/ciano saturado (matiz 190–300°, valor >= 0,4): os
frisos e as gemas daqui ficam sempre dentro dessa faixa; o aço e o couro ficam fora.
Ossos do GeckoLib (sem pai): armorHead, armorBody, armorRightArm, armorLeftArm, armorRightLeg, armorLeftLeg,
armorRightBoot, armorLeftBoot. Coordenadas Bedrock: o lado direito do jogador é x negativo.
"""
import colorsys
from pathlib import Path

from modelkit import Kit, hx, mirror, ramp, write_json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
GEO = ASSETS / "geckolib/models/armor/niobium_steel_armor.geo.json"
TEX = ASSETS / "textures/armor/niobium_steel_armor.png"

STEEL = ramp("#2c303b", "#434958", "#5d6577", "#7a8397", "#99a3b5", "#bac2d0", "#dbe0ea", "#f6f8fc")
DARK = ramp("#14161c", "#1e2129", "#2a2e38", "#383d49")                 # juntas e malha entre as placas
LEATHER = ramp("#2a1a10", "#3e2616", "#55351e", "#6e4728", "#8a5c36")
GEM = ramp("#1f6fd8", "#2f9ff0", "#4fd0ff", "#a8ecff", "#f0fcff")       # ciano (matiz ~200°)

k = Kit(128, 128)
px = k.px


def anod(t, level):
    """Cor anodizada: t em 0..1 vai do azul (215°) ao roxo (285°); level 0..4 é a luz (valor >= 0,45)."""
    h = (215 + 70 * max(0.0, min(1.0, t))) / 360
    v = (0.46, 0.6, 0.76, 0.9, 1.0)[max(0, min(4, level))]
    s = (0.85, 0.82, 0.76, 0.62, 0.38)[max(0, min(4, level))]
    if level >= 4:
        s = 0.46                                             # o brilho ainda precisa de saturação para ser recolorido
    r, g, b = colorsys.hsv_to_rgb(h, s, v)
    return (round(r * 255), round(g * 255), round(b * 255), 255)


# ---------------- pintores ----------------
def p_steel(u, v, w, h, f, base=4, rivets=False, band=False):
    """Placa de aço polido: reflexo em diagonal, borda chanfrada e, se pedido, rebites e friso anodizado."""
    sd = k.shade(u, v, w, h, f, STEEL, base, contrast=1.3, grain=0.12)
    for y in range(h):
        for x in range(w):
            d = (x + y * 2 + sd * 5) % 16                     # reflexo em faixa diagonal
            if d in (0, 1):
                k.shift(u, v, x, y, STEEL, 2 if d == 0 else 1)
    if w > 3 and h > 3:
        for x in range(w):                                    # chanfro: luz em cima, sombra embaixo e à direita
            k.shift(u, v, x, 0, STEEL, 1)
            k.shift(u, v, x, h - 1, STEEL, -2)
        for y in range(1, h):
            k.shift(u, v, w - 1, y, STEEL, -1)
    if rivets and w >= 6 and h >= 6:
        for cx, cy in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
            px[u + cx, v + cy] = STEEL[7]
    if band and h >= 5 and f not in ("up", "down"):
        for x in range(w):
            t = x / max(1, w - 1)
            px[u + x, v + 1] = anod(t, 3)
            px[u + x, v + 2] = anod(t, 1)


def p_plate(u, v, w, h, f):
    p_steel(u, v, w, h, f, rivets=True)


def p_plate_band(u, v, w, h, f):
    p_steel(u, v, w, h, f, band=True)


def p_plate_dark(u, v, w, h, f):
    p_steel(u, v, w, h, f, base=3)


def p_mail(u, v, w, h, f):
    """Malha escura que aparece entre as placas."""
    for y in range(h):
        for x in range(w):
            px[u + x, v + y] = DARK[1 + ((x + y) % 2) + (1 if (x % 4 == 0 and y % 2 == 0) else 0)]


def p_anod(u, v, w, h, f):
    """Friso anodizado: o matiz corre do azul ao roxo ao longo da peça, com luz em cima e sombra embaixo."""
    k._seed += 1
    sd = k._seed
    for y in range(h):
        for x in range(w):
            t = ((x / max(1, w - 1)) * 0.7 + (y / max(1, h - 1)) * 0.3 + (sd % 5) * 0.08) % 1.0
            t = 1 - abs(2 * t - 1)                              # vai e volta: azul → roxo → azul
            lvl = 2 + (1 if f == "up" else 0) - (1 if f in ("down", "west", "south") else 0)
            if f not in ("up", "down"):
                if y == 0:
                    lvl += 1
                elif y == h - 1 and h > 1:
                    lvl -= 1
            if (x + y) % 5 == 0:
                lvl += 1
            px[u + x, v + y] = anod(t, lvl)


def p_gem(u, v, w, h, f):
    for y in range(h):
        for x in range(w):
            i = 2 + (1 if x < w / 2 and y < h / 2 else 0) - (1 if x >= w - 1 or y >= h - 1 else 0)
            if x == 1 and y == 1:
                i = 4
            if f in ("down", "south", "west"):
                i -= 1
            px[u + x, v + y] = GEM[max(0, min(4, i))]


def p_leather(u, v, w, h, f):
    k.shade(u, v, w, h, f, LEATHER, 2, contrast=0.7, grain=0.6)
    if f not in ("up", "down"):
        for x in range(0, w, 4):
            px[u + x, v + h // 2] = LEATHER[0]                  # furos do cinto


# ---------------- peças ----------------
def both(cubes_right):
    """Devolve (lado direito, lado esquerdo espelhado) de uma lista de (origem, tamanho, pintor[, rot, pivô])."""
    right, left = [], []
    for c in cubes_right:
        o, sz, painter = c[0], c[1], c[2]
        rot = c[3] if len(c) > 3 else None
        piv = c[4] if len(c) > 4 else None
        right.append(k.cube(o, sz, painter, rot, piv))
        left.append(k.cube(mirror(o, sz), sz, painter, (rot[0], -rot[1], -rot[2]) if rot else None,
                           (-piv[0], piv[1], piv[2]) if piv else None))
    return right, left


k.bones.clear()

# elmo: o rosto fica à mostra numa abertura em T (olhos e nariz)
k.bone("armorHead", None, (0, 24, 0), [
    k.cube((-4.75, 29.75, -4.75), (9.5, 3, 9.5), p_plate_band),                 # casco
    k.cube((-4.75, 23.75, 3.75), (9.5, 6, 1), p_steel),                         # nuca
    *k.pair((4, 23.75, -4.75), (0.75, 6, 8.5), p_steel),                        # laterais
    k.cube((-4.75, 28.5, -4.9), (9.5, 1.5, 0.9), p_plate_dark),                 # aba sobre os olhos
    *k.pair((2, 23.5, -4.9), (2.75, 3.5, 0.9), p_plate),                        # proteções de bochecha
    k.cube((-0.5, 25.5, -5.2), (1, 4.25, 0.9), p_anod),                         # barra nasal
    k.cube((-5, 23, 3), (10, 1.5, 2), p_plate_dark),                            # guarda-nuca
    k.cube((-0.5, 32.75, -5), (1, 1.25, 10), p_anod),                           # crista em degraus
    k.cube((-0.5, 34, -3.5), (1, 1, 7.5), p_anod),
    k.cube((-0.5, 35, -1.5), (1, 0.75, 4.5), p_anod),
    k.cube((-0.75, 30, -5.25), (1.5, 1.5, 0.5), p_gem),                         # gema da testa
    *k.pair((4.75, 27.5, -2.5), (0.5, 3, 5), p_anod, rot=(24, 0, 0), pivot=(5, 28, -2.5)),     # aletas das têmporas
    *k.pair((4.75, 29.5, 0), (0.5, 2, 4.5), p_anod, rot=(40, 0, 0), pivot=(5, 30, 0)),
])

# peitoral
k.bone("armorBody", None, (0, 24, 0), [
    k.cube((-4.5, 12.25, -2.5), (9, 11.5, 5), p_mail),                          # base de malha
    *k.pair((0.15, 18.25, -3.25), (4.1, 5, 1), p_plate),                        # placas do peito
    k.cube((-3.75, 16, -3.1), (7.5, 2, 0.85), p_plate_dark),                    # abdômen em lâminas
    k.cube((-3.5, 13.75, -3), (7, 2, 0.75), p_steel),
    k.cube((-0.6, 17.5, -3.6), (1.2, 5.75, 0.6), p_anod),                       # esterno anodizado
    k.cube((-0.9, 20.25, -3.9), (1.8, 1.8, 0.5), p_gem),
    k.cube((-4.25, 23, -3), (8.5, 1.5, 6), p_plate_band),                       # gola
    k.cube((-3.5, 24.25, 2), (7, 1.5, 1), p_steel),                             # gola alta atrás
    k.cube((-4, 14.5, 2.25), (8, 8.25, 1), p_plate),                            # placa das costas
    k.cube((-0.5, 13.5, 3.1), (1, 9.5, 0.6), p_anod),                           # espinha
    *k.pair((4.25, 13, -2.6), (0.5, 9.5, 5.2), p_plate_dark),                   # flancos
    k.cube((-4.75, 11.5, -2.75), (9.5, 1.75, 5.5), p_leather),                  # cinto
    k.cube((-1, 11.4, -3.2), (2, 2, 0.6), p_anod),                              # fivela
    k.cube((-0.5, 11.9, -3.4), (1, 1, 0.4), p_gem),
])

# braços (direito = x negativo)
arm_r, arm_l = both([
    ((-8.5, 14, -2.5), (5, 8, 5), p_mail),                                      # manga de malha
    ((-9.75, 21.75, -3.25), (6.5, 3, 6.5), p_plate_band),                       # ombreira: três camadas
    ((-10.25, 20, -3), (5, 2, 6), p_plate),
    ((-10.5, 18.5, -2.75), (3.5, 1.75, 5.5), p_plate_dark),
    ((-8.75, 24.75, -0.5), (4, 1.25, 1), p_anod),                               # aleta do ombro
    ((-8.25, 25.75, -0.5), (2.5, 1, 1), p_anod),
    ((-10.6, 22.25, -1), (0.6, 2, 2), p_gem),
    ((-8.75, 13.25, -2.75), (5.5, 3.75, 5.5), p_plate),                         # braçadeira
    ((-9, 16.75, -3), (6, 0.75, 6), p_anod),
    ((-9.25, 14, -1), (0.75, 2.5, 2), p_plate_dark),                            # cotoveleira
])
k.bone("armorRightArm", None, (-5, 22, 0), arm_r)
k.bone("armorLeftArm", None, (5, 22, 0), arm_l)

# pernas
leg_r, leg_l = both([
    ((-4.4, 3.5, -2.5), (4.5, 8.5, 5), p_mail),                                 # malha
    ((-4.6, 6.5, -2.7), (4.5, 4.75, 5.4), p_steel),                             # coxa
    ((-5, 8, -2.9), (1, 4.25, 5.8), p_plate_band),                              # escarcela (quadril)
    ((-4.3, 8.75, -3.1), (3.9, 3, 0.6), p_plate),                               # placa da frente
    ((-4.15, 4.75, -3.25), (4, 2.5, 1.1), p_plate),                             # joelheira
    ((-2.65, 5.5, -3.6), (1, 1, 0.5), p_anod),                                  # rebite da joelheira
    ((-4.5, 3.25, -2.6), (4.6, 1.75, 5.2), p_plate_dark),                       # canela
])
k.bone("armorRightLeg", None, (-1.9, 12, 0), leg_r)
k.bone("armorLeftLeg", None, (1.9, 12, 0), leg_l)

# botas
boot_r, boot_l = both([
    ((-4.5, 0, -2.6), (4.6, 4.5, 5.2), p_steel),                                # cano
    ((-4.25, 0, -3.6), (4.1, 2.25, 1.25), p_plate),                             # biqueira
    ((-3.5, 2.25, -3.2), (2.6, 1, 0.75), p_plate_dark),
    ((-4.75, 4.25, -2.85), (5, 1, 5.7), p_anod),                                # punho anodizado
    ((-5, 1.5, 0), (0.5, 2.5, 3), p_anod, (22, 0, 0), (-4.75, 2, 0)),           # aleta do tornozelo
    ((-4.6, 0, 2.4), (4.7, 1.5, 0.6), p_plate_dark),                            # salto
])
k.bone("armorRightBoot", None, (-1.9, 12, 0), boot_r)
k.bone("armorLeftBoot", None, (1.9, 12, 0), boot_l)

geo = k.finish("geometry.niobium_steel_armor", 3, 3.5, 1.25)
for b in geo["minecraft:geometry"][0]["bones"]:
    b.pop("parent", None)

if __name__ == "__main__":
    write_json(GEO, geo)
    k.tex.save(TEX)
    print("escrito", GEO.relative_to(ROOT), "e", TEX.relative_to(ROOT))
    print(k.used())
