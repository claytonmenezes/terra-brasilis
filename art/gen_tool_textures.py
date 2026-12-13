"""Gera os ícones 16x16 das ferramentas/armas de aço de nióbio e itens do Saci (Task 13).

Uso: python3 art/gen_tool_textures.py [--preview saida.png]

As ferramentas são descritas no referencial do cabo: o cabo corre na diagonal de
baixo/esquerda para cima/direita (como no vanilla, para o modelo handheld segurar certo).
  a = x - y        -> posição AO LONGO do cabo (cresce para cima/direita)
  d = x + y - 15   -> distância ATRAVÉS do cabo (negativo = lado de cima/esquerda)
Cada forma é um predicado (a, d) -> material. Depois o script sombreia cada material
com luz vinda de cima/esquerda e desenha o contorno.
"""
import math
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/terrabrasilis/textures/item"


def hexc(h):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


OUTLINE = "#1c1d24"
# rampas: [escuro, médio, claro, brilho]
RAMPS = {
    "steel": ["#465068", "#62708c", "#8696b2", "#c4d0e6"],
    "blue": ["#27449a", "#3f6fd8", "#6fb6f0", "#a8dcff"],
    "violet": ["#3d3a9e", "#5f5ae0", "#9a9cf2", "#c8c8ff"],
    "purple": ["#4f2a8c", "#8a4fd0", "#c27ae6", "#e6b8f5"],
    "wood": ["#3a2a14", "#5e4322", "#86622f", "#a88446"],
    "cord": ["#5a1e14", "#8c2f1f", "#b8472c", "#d8704a"],
    "red": ["#6e1016", "#a81c24", "#d63a3a", "#f07a6a"],
    "brown": ["#2a1a10", "#3f2717", "#5a3a22", "#7a5434"],
    "straw": ["#6a5228", "#9a7a3c", "#c7a55a", "#e6cd86"],
}


def anod(a, a0, a1):
    """Cor anodizada ao longo de a: azul -> violeta -> roxo."""
    t = (a - a0) / max(1, a1 - a0)
    return "blue" if t < 0.4 else "violet" if t < 0.65 else "purple"


def render(shape, highlight=None):
    """shape(a, d, x, y) -> nome da rampa ou None. highlight(a, d) -> True força o tom de brilho."""
    mat = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            mat[y][x] = shape(x - y, x + y - 15, x, y)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()

    def m(x, y):
        return mat[y][x] if 0 <= x < 16 and 0 <= y < 16 else None

    for y in range(16):
        for x in range(16):
            c = mat[y][x]
            if c is None:
                if any(m(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    px[x, y] = hexc(OUTLINE)
                continue
            ramp = RAMPS[c]
            lit = m(x - 1, y) != c or m(x, y - 1) != c
            shade = m(x + 1, y) != c or m(x, y + 1) != c
            tone = 2 if lit and not shade else 0 if shade and not lit else 1
            if highlight and highlight(x - y, x + y - 15) and c == "steel":
                tone = 3
            px[x, y] = hexc(ramp[tone])
    return img


def handle(a, d, a0, a1, mat="wood"):
    return mat if a0 <= a <= a1 and d in (0, 1) else None


# ---------------- ferramentas ----------------
def sword(a, d, x, y):
    # lâmina larga com ponta; veio anodizado no centro
    if -2 <= a <= 13:
        half = 1 if a < 11 else 0
        if -half <= d - 0.5 <= half + 0.5 and abs(d - 0.5) <= (1.5 if a < 11 else 0.5):
            if d == 0 and a <= 10:
                return anod(a, -2, 10)
            return "steel"
    # guarda angular: asas em V apontando para a lâmina
    if -5 <= a <= -3 and -4 <= d <= 5:
        k = abs(d - 0.5)
        if a == -5 + (k > 2.5) + (k > 3.5) or (a == -4 and k <= 2.5):
            return "steel"
    if -11 <= a <= -6 and d in (0, 1):
        return "wood"
    if -13 <= a <= -12 and -1 <= d <= 2:
        return "steel"  # pomo
    return None


def sword_hl(a, d):
    return d == -1 and 0 <= a <= 9


def pickaxe(a, d, x, y):
    # cabeça em gancho assimétrica: lado de cima/esquerda (d<0) longo e curvado como gancho,
    # lado de baixo/direita (d>0) curto e rombudo (martelo)
    if d < 0:
        if d >= -9:
            center = 5.5 - 0.09 * d * d  # curva para baixo (em direção ao cabo)
            width = 2.0 if d > -6 else 1.2 if d > -8 else 0.5
            if abs(a - center) <= width:
                return "steel"
    else:
        if d <= 6 and 4 <= a <= 7:
            return "steel" if not (d == 6 and a in (4, 7)) else None
    if -11 <= a <= 3 and d in (0, 1):
        return "wood"
    return None


def pickaxe_hl(a, d):
    return d < -1 and abs(a - (6.5 - 0.09 * d * d)) <= 0.5


def axe(a, d, x, y):
    # machado de lâmina dupla: duas lâminas em leque, uma de cada lado do cabo
    if 2 <= a <= 9:
        for side in (-1, 1):
            dd = (d - 0.5) * side  # distância a partir do cabo, positiva para fora
            if 1 <= dd <= 6:
                spread = 0.6 * (dd - 1)  # alarga em direção ao gume
                if 5.5 - 1 - spread <= a <= 5.5 + 1 + spread and a <= 9:
                    return "steel"
        if d in (0, 1) and 3 <= a <= 8:
            return "steel"  # alvado
    if -11 <= a <= 9 and d in (0, 1):
        return "wood"
    return None


def axe_hl(a, d):
    return abs(d - 0.5) >= 5


def shovel(a, d, x, y):
    # pá com ponta triangular
    if 3 <= a <= 13:
        w = 4.0 if a <= 9 else 4.0 * (13 - a) / 4
        if abs(d - 0.5) <= w:
            return "steel"
    if a == 2 and abs(d - 0.5) <= 1.5:
        return "steel"  # colarinho
    if -11 <= a <= 1 and d in (0, 1):
        return "wood"
    return None


def shovel_hl(a, d):
    return d == 0 and 5 <= a <= 10


def hoe(a, d, x, y):
    # enxada de lâmina larga em L: braço perpendicular no topo + lâmina larga descendo
    if 5 <= a <= 7 and -7 <= d <= 1:
        return "steel"
    if -7 <= d <= -4 and -1 <= a <= 7:
        return "steel"
    if -11 <= a <= 6 and d in (0, 1):
        return "wood"
    return None


def hoe_hl(a, d):
    return d == -7 and 0 <= a <= 6


def machete(a, d, x, y):
    # facão curvo e largo: costas retas (d baixo), barriga curva para fora, ponta subindo
    if -1 <= a <= 13:
        t = (a + 1) / 14
        back = -1 + (2.2 * t * t if t > 0.6 else 0)  # costas sobem perto da ponta
        belly = 1.5 + 4.2 * math.sin(math.pi * min(t, 0.92))  # barriga larga
        if back <= d <= belly:
            return "steel"
    if a == -2 and -1 <= d <= 2:
        return "steel"  # guarda
    if -11 <= a <= -3 and d in (0, 1):
        return "cord" if a % 2 == 0 else "wood"  # cabo enrolado
    return None


def machete_hl(a, d):
    return d == -1 and 0 <= a <= 8


# ---------------- itens do Saci ----------------
def sieve_img():
    """Peneira de taquara: aro de madeira, trama de palha em xadrez."""
    cx, cy, rx, ry = 7.5, 8.5, 7.0, 5.5

    def shape(a, d, x, y):
        e = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
        if e > 1:
            return None
        if e > 0.68:
            return "wood"
        return "straw"

    img = render(shape)
    px = img.load()
    straw = RAMPS["straw"]
    straws = [hexc(c)[:3] for c in straw]
    for y in range(16):
        for x in range(16):
            if px[x, y][:3] in straws:
                # trama: fios claros a cada 2 px nas duas direções, furos escuros entre eles
                if x % 2 == 0 and y % 2 == 0:
                    px[x, y] = hexc(straw[3])
                elif x % 2 == 0 or y % 2 == 0:
                    px[x, y] = hexc(straw[2] if (x + y) % 4 < 2 else straw[1])
                else:
                    px[x, y] = hexc("#3a2c18")
    return img


HAT = [
    "................",
    "................",
    "...ooo..........",
    "..o454oooo......",
    ".o3443455oo.....",
    ".o23o34455oo....",
    ".o2o.o344555o...",
    ".oo..o3344555o..",
    ".....o23344555o.",
    "....o223344455o.",
    "...o1223344445o.",
    "..o55555555555o.",
    "..o34444444443o.",
    "..o12222222221o.",
    "...ooooooooooo..",
    "................",
]
SACI_RED = ["#3a0410", "#780b18", "#9c111b", "#bf1b1e", "#dc3324", "#f0583a"]
SACI_SKIN = ["#22100f", "#48231a", "#5d3020", "#743f27", "#8c5030"]
HAT_PAL = {"o": "#2a0308", "1": SACI_RED[1], "2": SACI_RED[2], "3": SACI_RED[3], "4": SACI_RED[4], "5": SACI_RED[5]}


def hat_img():
    """Ícone do gorro: carapuça vermelha com a ponta caindo de lado (como o modelo 3D)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(HAT):
        for x, ch in enumerate(row[:16]):
            if ch in HAT_PAL:
                px[x, y] = hexc(HAT_PAL[ch])
    return img


EGG = [
    "................",
    "......oooo......",
    ".....o4554o.....",
    "....o344554o....",
    "....o334445o....",
    "...o22333444o...",
    "...o11111111o...",
    "..okkkkkkkkkko..",
    "..oKEYksskYEKo..",
    "..osKKsSSsKKso..",
    "..ossssSSsssso..",
    "..okWkWWkWWkko..",
    "..oskkkkkkkkso..",
    "...oksssssko....",
    "....oooooooo....",
    "................",
]
EGG_PAL = {"o": "#14080a", "1": SACI_RED[0], "2": SACI_RED[1], "3": SACI_RED[3], "4": SACI_RED[4], "5": SACI_RED[5],
           "k": SACI_SKIN[1], "s": SACI_SKIN[3], "S": SACI_SKIN[4], "K": "#0a0304", "E": "#ff3a14", "Y": "#ffe066",
           "W": "#f2ecd8"}


def egg_img():
    """Ovo de spawn: a cara do Saci (gorro vermelho, olhos de brasa, sorriso de dentes) em forma de ovo."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(EGG):
        for x, ch in enumerate(row[:16]):
            if ch in EGG_PAL:
                px[x, y] = hexc(EGG_PAL[ch])
    return img


# ---------------- ícones da armadura (desenhados à mão; mesmos detalhes do modelo 3D) ----------------
ARMOR_PAL = {"o":"#1c1d24","W":"#e6e9ee","l":"#c9cdd5","s":"#a3a9b4","d":"#7a808c","k":"#111216","a":"#3f6fd8","b":"#5e4cc8","A":"#7f3fb8","g":"#7fd0ff","G":"#2f6fe0","C":"#5a3a22","c":"#3f2817"}
ARMOR_ICONS = {
"niobium_steel_helmet":[
"................",
"......oooo......",
".....oabbAo.....",
"...ooWlabAlWoo..",
"..oWlllabAlllso.",
"..oWWWWWWWWWWso.",
"..oAkkkkkkkkAso.",
"..oaAkkkkkkAbdo.",
"..olaAkkkkAbldo.",
"..ollaAkkAblldo.",
"..oslllAblllddo.",
"..osdo....oddo..",
"...oo......oo...",
"................",
"................",
"................",
],
"niobium_steel_chestplate":[
"................",
".oooo......oooo.",
"oWWWso....oWWWso",
"olgGsoooooolgGso",
"oabAAdWWWWdabAAo",
"odsssdlllldsssdo",
".ooodlaggaldooo.",
"...odlaGGaldo...",
"...oslaaaalso...",
"...oslllllldo...",
"...osssssssdo...",
"...oCCCgCCCCo...",
"...occcGcccco...",
"...oooooooooo...",
"................",
"................",
],
"niobium_steel_leggings":[
"................",
"...oooooooooo...",
"...oCCCgCCCCo...",
"...oWWWWWWWWo...",
"...ollllllllo...",
"...olllsolllo...",
"...ollso.olldo..",
"...oaGAo.oaGAo..",
"...olgso.olgso..",
"...oabAo.oabAo..",
"...ollso.ollso..",
"...ollso.ollso..",
"...osddo.osddo..",
"...ooooo.ooooo..",
"................",
"................",
],
"niobium_steel_boots":[
"................",
"................",
"................",
"................",
"................",
"...ooooo.ooooo..",
"...oabAo.oabAo..",
"...ollso.ollso..",
"...ollso.ollso..",
"...ollso.ollso..",
"..oWllso.oWllso.",
"..oWWlso.oWWlso.",
"..oddddo.oddddo.",
"..oooooo.oooooo.",
"................",
"................",
],
}


def armor_img(rows):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row[:16]):
            if ch != ".":
                px[x, y] = hexc(ARMOR_PAL[ch])
    return img


ITEMS = {
    "niobium_steel_sword": (sword, sword_hl),
    "niobium_steel_pickaxe": (pickaxe, pickaxe_hl),
    "niobium_steel_axe": (axe, axe_hl),
    "niobium_steel_shovel": (shovel, shovel_hl),
    "niobium_steel_hoe": (hoe, hoe_hl),
    "niobium_steel_machete": (machete, machete_hl),
}


# As ferramentas agora são modelos 3D (art/*_in_hand.bbmodel) e os ícones saem do render deles
# (art/fit_icons.py). Os desenhos 2D acima ficam como referência; passe --tools-2d para regerá-los.
def build():
    imgs = {n: render(s, h) for n, (s, h) in ITEMS.items()} if "--tools-2d" in sys.argv else {}
    imgs["sieve"] = sieve_img()
    imgs["saci_hat"] = hat_img()
    imgs["saci_spawn_egg"] = egg_img()
    for n, rows in ARMOR_ICONS.items():
        imgs[n] = armor_img(rows)
    return imgs


if __name__ == "__main__":
    imgs = build()
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        z = 12
        sheet = Image.new("RGBA", (len(imgs) * (16 * z + 10) + 10, 16 * z + 20), (139, 139, 139, 255))
        for i, im in enumerate(imgs.values()):
            sheet.alpha_composite(im.resize((16 * z, 16 * z), Image.NEAREST), (10 + i * (16 * z + 10), 10))
        sheet.save(out)
        print("prévia", out)
    else:
        for n, im in imgs.items():
            im.save(OUT / f"{n}.png")
            print("escrito", n)
