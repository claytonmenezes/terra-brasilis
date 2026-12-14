"""Gera a Armadura Suprema: modelo GeckoLib próprio, textura com máscara de brilho, ícones, o Coração dos Quatro,
o bloco e a tela da Forja dos Quatro.

Uso: python3 art/gen_supreme_armor.py
Placas de aço negro com frisos de ouro e os quatro elementos acesos: asas de ar no elmo e nos tornozelos, ombro de fogo
(direito) e de água (esquerdo), grevas da mata, e no peito o núcleo com as quatro cores.
Mesmos ossos da armadura de Aço de Nióbio (armorHead, armorBody, armor*Arm, armor*Leg, armor*Boot); "left" é o lado +X.
"""
from pathlib import Path

from PIL import Image, ImageDraw

from modelkit import Kit, hx, ramp, write_json

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
TEX = ASSETS / "textures"

OBS = ramp("#0b0a12", "#14121f", "#1e1b2e", "#2a2640", "#393456", "#4c4670", "#655e8e", "#8a84b0")
GOLD = ramp("#5a3a08", "#8a5c10", "#b8821c", "#dba82e", "#f2cd52", "#fbe58c", "#fff6c8")
MAIL = ramp("#07070b", "#0e0e15", "#16161f", "#20202c")
FIRE = ramp("#a02408", "#d8480c", "#f67c14", "#ffb02c", "#ffe27a")
WATER = ramp("#0c3c94", "#1464c8", "#1e92ec", "#52c2ff", "#b8ecff")
MATA = ramp("#0e5a1e", "#1a842c", "#2eb440", "#62dc5e", "#c0f8a0")
AIR = ramp("#7c98b4", "#a4c0d8", "#c8def0", "#e6f4ff", "#ffffff")

k = Kit(128, 192)
px = k.px


def p_obs(u, v, w, h, f, base=3, trim=False):
    """Placa de aço negro: reflexo em diagonal, chanfro e, se pedido, friso de ouro."""
    sd = k.shade(u, v, w, h, f, OBS, base, contrast=1.2, grain=0.15)
    for y in range(h):
        for x in range(w):
            if (x + y * 2 + sd * 5) % 14 == 0:
                k.shift(u, v, x, y, OBS, 2)
    if w > 3 and h > 3:
        for x in range(w):
            k.shift(u, v, x, 0, OBS, 2)
            k.shift(u, v, x, h - 1, OBS, -2)
        for y in range(1, h):
            k.shift(u, v, w - 1, y, OBS, -1)
    if trim and h >= 5 and f not in ("up", "down"):
        for x in range(w):
            px[u + x, v + 1] = GOLD[4 if x % 4 else 5]
            px[u + x, v + 2] = GOLD[2]


def p_trim(u, v, w, h, f):
    p_obs(u, v, w, h, f, trim=True)


def p_obs_dark(u, v, w, h, f):
    p_obs(u, v, w, h, f, base=2)


def p_gold(u, v, w, h, f):
    k.shade(u, v, w, h, f, GOLD, 3, contrast=1.1, grain=0.2)
    if w > 2 and h > 2:
        for x in range(w):
            k.shift(u, v, x, 0, GOLD, 1)
            k.shift(u, v, x, h - 1, GOLD, -1)


def p_mail(u, v, w, h, f):
    for y in range(h):
        for x in range(w):
            px[u + x, v + y] = MAIL[1 + ((x + y) % 2) + (1 if (x % 4 == 0 and y % 2 == 0) else 0)]


def elem(rmp):
    """Peça acesa de um elemento: clara no centro, e vai inteira para a máscara de brilho."""
    def p(u, v, w, h, f):
        for y in range(h):
            for x in range(w):
                edge = min(x, y, w - 1 - x, h - 1 - y)
                i = min(4, 1 + edge) if (w > 2 and h > 2) else 2 + ((x + y) % 2)
                if f in ("down", "south"):
                    i = max(0, i - 1)
                px[u + x, v + y] = rmp[i]
        k.emit(u, v, w, h)
    return p


def p_core(u, v, w, h, f):
    """O núcleo: as quatro cores em quadrantes, com aro de ouro; aceso."""
    for y in range(h):
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                px[u + x, v + y] = GOLD[4]
                continue
            rmp = (FIRE, WATER, MATA, AIR)[(1 if x >= w / 2 else 0) + (2 if y >= h / 2 else 0)]
            near = abs(x - (w - 1) / 2) < 1.1 and abs(y - (h - 1) / 2) < 1.1
            px[u + x, v + y] = rmp[4 if near else 2]
    k.emit(u, v, w, h)


P_FIRE, P_WATER, P_MATA, P_AIR = elem(FIRE), elem(WATER), elem(MATA), elem(AIR)


def side(sx, cubes):
    """Cubos descritos do lado esquerdo (+X); sx = -1 espelha para o lado direito."""
    out = []
    for c in cubes:
        o, sz, painter = c[0], c[1], c[2]
        rot = c[3] if len(c) > 3 else None
        piv = c[4] if len(c) > 4 else None
        if sx < 0:
            o = (-(o[0] + sz[0]), o[1], o[2])
            rot = (rot[0], -rot[1], -rot[2]) if rot else None
            piv = (-piv[0], piv[1], piv[2]) if piv else None
        out.append(k.cube(o, sz, painter, rot, piv))
    return out


k.bones.clear()

# elmo: rosto à mostra em T, coroa de ouro e duas asas de ar varridas para trás
k.bone("armorHead", None, (0, 24, 0), [
    k.cube((-4.75, 29.75, -4.75), (9.5, 3, 9.5), p_trim),                       # casco
    k.cube((-4.75, 23.75, 3.75), (9.5, 6, 1), p_obs),                           # nuca
    *k.pair((4, 23.75, -4.75), (0.75, 6, 8.5), p_obs),                          # laterais
    k.cube((-4.75, 28.5, -4.9), (9.5, 1.5, 0.9), p_gold),                       # aba de ouro sobre os olhos
    *k.pair((2, 23.5, -4.9), (2.75, 3.5, 0.9), p_obs),                          # proteções de bochecha
    k.cube((-0.5, 25.5, -5.2), (1, 4.25, 0.9), p_gold),                         # barra nasal
    k.cube((-5, 23, 3), (10, 1.5, 2), p_obs_dark),                              # guarda-nuca
    k.cube((-0.6, 32.75, -5), (1.2, 1.25, 10), p_gold),                         # crista
    k.cube((-0.5, 34, -4), (1, 1.25, 7), p_gold),
    k.cube((-0.4, 35.25, -3.5), (0.8, 1.5, 2.5), p_gold),                       # ponta da coroa
    k.cube((-1.1, 30, -5.3), (2.2, 2.2, 0.6), p_core),                          # núcleo da testa
    *k.pair((4.75, 27.5, -3), (0.6, 2.5, 5.5), P_AIR, rot=(26, 0, 0), pivot=(5, 28.5, -3)),      # asas do elmo
    *k.pair((4.9, 29.75, -1.5), (0.5, 2, 6.5), P_AIR, rot=(40, 0, 0), pivot=(5.1, 30.5, -1.5)),
    *k.pair((5, 32, 0.5), (0.4, 1.5, 6), P_AIR, rot=(54, 0, 0), pivot=(5.2, 32.5, 0.5)),
    *k.pair((2.25, 32.75, -4), (1, 1.75, 1), p_gold, rot=(0, 0, -14), pivot=(2.75, 32.75, -3.5)),  # pontas da coroa
])

# peitoral: placas negras, sol de ouro e o núcleo das quatro cores; duas lâminas de voo nas costas
k.bone("armorBody", None, (0, 24, 0), [
    k.cube((-4.5, 12.25, -2.5), (9, 11.5, 5), p_mail),
    *k.pair((0.15, 18.25, -3.25), (4.1, 5, 1), p_obs),                          # placas do peito
    k.cube((-3.75, 16, -3.1), (7.5, 2, 0.85), p_obs_dark),                      # abdômen em lâminas
    k.cube((-3.5, 13.75, -3), (7, 2, 0.75), p_obs),
    k.cube((-0.5, 14, -3.5), (1, 9.5, 0.5), p_gold),                            # raio vertical
    k.cube((-3.9, 20.3, -3.5), (7.8, 0.8, 0.5), p_gold),                        # raio horizontal
    k.cube((-1.5, 19.2, -3.9), (3, 3, 0.6), p_core),                            # núcleo
    k.cube((-4.25, 23, -3), (8.5, 1.5, 6), p_trim),                             # gola
    k.cube((-3.5, 24.25, 2), (7, 1.5, 1), p_gold),                              # gola alta atrás
    k.cube((-4, 14.5, 2.25), (8, 8.25, 1), p_obs),                              # placa das costas
    k.cube((-0.5, 13.5, 3.1), (1, 9.5, 0.6), p_gold),                           # espinha
    *k.pair((4.25, 13, -2.6), (0.5, 9.5, 5.2), p_obs_dark),                     # flancos
    k.cube((-4.75, 11.5, -2.75), (9.5, 1.75, 5.5), p_gold),                     # cinto de ouro
    k.cube((-1, 11.3, -3.2), (2, 2.1, 0.6), p_core),                            # fivela
])


# asas nas costas: um osso por lado, preso na altura das omoplatas. Recolhidas, as lâminas pendem para baixo, bem
# separadas e com a ponta um pouco para fora; em voo o SupremeArmorRenderer as abre para os lados e as deixa abertas.
# No jogo, Z negativo num cubo do lado +X leva a ponta de baixo para FORA (Z positivo cruza as duas asas).
WING_ROOT = (2.6, 21.5, 3.3)


def wing(sx):
    return side(sx, [
        ((1.9, 20.8, 3.1), (1.4, 1.4, 0.9), p_gold),                                    # junta
        ((2.3, 12.5, 3.2), (0.6, 9.5, 2.0), p_gold, (12, 0, -8), WING_ROOT),            # longarina
        ((2.45, 11, 4.4), (0.3, 9.5, 2.4), P_AIR, (12, 0, -8), WING_ROOT),              # lâmina de ar
        ((2.35, 15.5, 3.2), (0.5, 6.5, 1.8), p_gold, (18, 0, -26), WING_ROOT),          # pena curta
    ])


k.bone("wingLeft", "armorBody", WING_ROOT, wing(1))
k.bone("wingRight", "armorBody", (-WING_ROOT[0], WING_ROOT[1], WING_ROOT[2]), wing(-1))


def arm(sx, accent):
    return side(sx, [
        ((3.5, 14, -2.5), (5, 8, 5), p_mail),                                   # manga
        ((3.25, 21.75, -3.25), (6.5, 3, 6.5), p_trim),                          # ombreira em três camadas
        ((5.25, 20, -3), (5, 2, 6), p_obs),
        ((7, 18.5, -2.75), (3.5, 1.75, 5.5), p_obs_dark),
        ((4.25, 24.6, -2.9), (5.4, 0.5, 5.8), p_gold),                          # aro de ouro
        ((6.25, 24.9, -1), (2.25, 2, 2), accent),                               # chifre do ombro, aceso
        ((7.1, 26.7, -0.6), (1.3, 1.9, 1.2), accent, (0, 0, -18), (7.75, 26.7, 0)),
        ((9.75, 21.9, -1.25), (0.6, 2.4, 2.5), accent),                         # gema lateral
        ((3.25, 13.25, -2.75), (5.5, 3.75, 5.5), p_trim),                       # braçadeira
        ((3, 16.75, -3), (6, 0.75, 6), p_gold),
        ((8.5, 14, -1), (0.75, 2.5, 2), accent),                                # cotoveleira acesa
    ])


k.bone("armorRightArm", None, (-5, 22, 0), arm(-1, P_FIRE))
k.bone("armorLeftArm", None, (5, 22, 0), arm(1, P_WATER))


def leg(sx):
    return side(sx, [
        ((-0.1, 3.5, -2.5), (4.5, 8.5, 5), p_mail),
        ((0.1, 6.5, -2.7), (4.5, 4.75, 5.4), p_obs),                            # coxa
        ((4, 8, -2.9), (1, 4.25, 5.8), p_trim),                                 # escarcela
        ((0.4, 8.75, -3.1), (3.9, 3, 0.6), p_obs),
        ((0.15, 4.75, -3.25), (4, 2.5, 1.1), p_gold),                           # joelheira de ouro
        ((1.4, 5.25, -3.6), (1.5, 1.5, 0.5), P_MATA),                           # gema da mata
        ((-0.1, 3.25, -2.6), (4.6, 1.75, 5.2), p_obs_dark),                     # canela
        ((4.55, 6.5, -0.6), (0.5, 4.5, 1.2), P_MATA),                           # veio da mata na lateral
        ((4.55, 8, -2), (0.4, 1.5, 1), P_MATA, (20, 0, 0), (4.75, 8.5, -1.5)),  # folha
    ])


k.bone("armorRightLeg", None, (-1.9, 12, 0), leg(-1))
k.bone("armorLeftLeg", None, (1.9, 12, 0), leg(1))


def boot(sx):
    return side(sx, [
        ((-0.1, 0, -2.6), (4.6, 4.5, 5.2), p_obs),                              # cano
        ((0.15, 0, -3.6), (4.1, 2.25, 1.25), p_gold),                           # biqueira de ouro
        ((0.9, 2.25, -3.2), (2.6, 1, 0.75), p_obs_dark),
        ((-0.25, 4.25, -2.85), (5, 1, 5.7), p_gold),                            # punho
        ((4.5, 1.25, 0), (0.5, 2.5, 3.5), P_AIR, (26, 0, 0), (4.75, 2, 0)),     # asas do tornozelo
        ((4.6, 3, 0.5), (0.4, 1.75, 3.5), P_AIR, (44, 0, 0), (4.8, 3.5, 0.5)),
        ((-0.1, 0, 2.4), (4.7, 1.5, 0.6), p_obs_dark),                          # salto
    ])


k.bone("armorRightBoot", None, (-1.9, 12, 0), boot(-1))
k.bone("armorLeftBoot", None, (1.9, 12, 0), boot(1))

geo = k.finish("geometry.supreme_armor", 3, 3.5, 1.25)
for b in geo["minecraft:geometry"][0]["bones"]:
    if b["parent"] is None:
        b.pop("parent")

# ---------------- ícones, Coração, bloco e tela ----------------
O, D, G, g, L = OBS[4], OBS[1], GOLD[4], GOLD[2], OBS[6]
ICON_PAL = {"k": D, "o": O, "l": L, "G": G, "g": g, "f": FIRE[2], "w": WATER[2], "m": MATA[2], "a": AIR[3], "A": AIR[1], "c": GOLD[6]}
ICONS = {
    "supreme_helmet": [
        "................",
        "..a....GG....a..",
        ".aA...kGGk...Aa.",
        ".aAkkoooooookAa.",
        "..AkolloooookA..",
        "..koloooooooook.",
        "..kooofwwmaoook.",
        "..kGGGGGGGGGGGk.",
        "..kooog..goook..",
        "..kook.gg.kook..",
        "..kook.gg.kook..",
        "..kook....kook..",
        "...kk......kk...",
        "................",
        "................",
        "................",
    ],
    "supreme_chestplate": [
        "................",
        ".ff.kk....kk.ww.",
        "fffkGGk..kGGkwww",
        "kfkoooGkkGoookwk",
        "kokolooGGooookok",
        "kok.koofwooGk.ko",
        ".k..kGGfwGGk..k.",
        "....kGGmaGGk....",
        "....koomaook....",
        "....kooGGook....",
        "....kooGGook....",
        "....kGGGGGGk....",
        "....koooooGk....",
        ".....kkkkkk.....",
        "................",
        "................",
    ],
    "supreme_leggings": [
        "................",
        "...kGGGGGGGGk...",
        "...kGGfwmaGGk...",
        "...kooooooook...",
        "...kolokkoook...",
        "...kook..kook...",
        "..mkook..kookm..",
        "..mkook..kookm..",
        "...kGGk..kGGk...",
        "...kGmk..kmGk...",
        "...kook..kook...",
        "...kook..kook...",
        "...kook..kook...",
        "...kkkk..kkkk...",
        "................",
        "................",
    ],
    "supreme_boots": [
        "................",
        "................",
        "................",
        "................",
        "..kGGGk..kGGGk..",
        "..kolok..kolok..",
        ".akoook..koooka.",
        "aAkoook..koookAa",
        "aAkoook..koookAa",
        ".akoook..koooka.",
        ".kGGook..kooGGk.",
        "kGGGGok..koGGGGk",
        "kkkkkkk..kkkkkkk",
        "................",
        "................",
        "................",
    ],
}
HEART = [
    "................",
    "..kkkk....kkkk..",
    ".kGGGGk..kGGGGk.",
    "kGffffGkkGwwwwGk",
    "kGfFfffGGwwwWwGk",
    "kGfffffffwwwwwGk",
    "kGffffffwwwwwwGk",
    ".kGfffffwwwwwGk.",
    ".kGmmmmmaaaaaGk.",
    "..kGmmmmaaaaGk..",
    "...kGmMmaAaGk...",
    "....kGmmaaGk....",
    ".....kGmaGk.....",
    "......kGGk......",
    ".......kk.......",
    "................",
]


def icon(rows, pal):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (row, len(row))
        for x, ch in enumerate(row):
            if ch in pal:
                im.putpixel((x, y), pal[ch])
    return im


def heart_strip():
    """Quatro quadros: as cores pulsam (o brilho passa de um quadrante ao outro)."""
    strip = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    ramps = {"f": FIRE, "w": WATER, "m": MATA, "a": AIR}
    hot = {"f": "F", "w": "W", "m": "M", "a": "A"}
    for frame, lit in enumerate("fwam"):
        pal = {"k": GOLD[0], "G": GOLD[4]}
        for key, rmp in ramps.items():
            pal[key] = rmp[3 if key == lit else 1]
            pal[hot[key]] = rmp[4]
        strip.paste(icon(HEART, pal), (0, frame * 16))
    return strip


def forge_block():
    im = Image.new("RGBA", (16, 16), OBS[2])
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), outline=OBS[0])
    d.rectangle((1, 1, 14, 14), outline=GOLD[3])
    for (x, y), rmp in (((3, 3), FIRE), ((9, 3), WATER), ((3, 9), MATA), ((9, 9), AIR)):
        d.rectangle((x, y, x + 3, y + 3), fill=rmp[2], outline=rmp[0])
        im.putpixel((x + 1, y + 1), rmp[4])
    d.rectangle((7, 7, 8, 8), fill=GOLD[5])
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        im.putpixel((x, y), GOLD[6])
    return im


GLYPHS = {
    "fire": ["...x....", "...xx...", "..xxx.x.", ".xxxxxx.", ".xxxxxx.", ".xx.xxx.", "..xxxx..", "........"],
    "water": ["...x....", "...x....", "..xxx...", "..xxx...", ".xxxxx..", ".xxxxx..", "..xxx...", "........"],
    "mata": ["......x.", "...xxxx.", "..xxxxx.", ".xxxxx..", ".xxxx...", ".xxx....", "x.......", "........"],
    "air": ["........", ".xxxx...", "....xx..", ".xxxxx..", "........", "xxxxxxx.", "......x.", "...xxx.."],
    "heart": ["........", ".xx.xx..", "xxxxxxx.", "xxxxxxx.", ".xxxxx..", "..xxx...", "...x....", "........"],
}


def forge_gui():
    im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 175, 165), fill=(198, 198, 198, 255), outline=(0, 0, 0, 255))
    d.line((1, 1, 174, 1), fill=(255, 255, 255, 255)); d.line((1, 1, 1, 164), fill=(255, 255, 255, 255))
    d.line((174, 2, 174, 164), fill=(85, 85, 85, 255)); d.line((2, 164, 174, 164), fill=(85, 85, 85, 255))
    # painel escuro da forja atrás das entradas
    d.rectangle((16, 13, 88, 72), fill=OBS[2], outline=GOLD[3])
    d.rectangle((17, 14, 87, 71), outline=OBS[0])
    for x0, y0, x1, y1 in ((34, 25, 52, 43), (70, 25, 52, 43), (34, 61, 52, 43), (70, 61, 52, 43)):
        d.line((x0, y0, x1, y1), fill=GOLD[2])                                # raios das entradas até o Coração

    def slot(x, y, border=None, glyph=None, tint=None):
        d.rectangle((x - 1, y - 1, x + 16, y + 16), fill=(139, 139, 139, 255))
        d.line((x - 1, y - 1, x + 16, y - 1), fill=(55, 55, 55, 255)); d.line((x - 1, y - 1, x - 1, y + 16), fill=(55, 55, 55, 255))
        d.line((x, y + 16, x + 16, y + 16), fill=(255, 255, 255, 255)); d.line((x + 16, y, x + 16, y + 16), fill=(255, 255, 255, 255))
        if border:
            d.rectangle((x - 2, y - 2, x + 17, y + 17), outline=border)
        if glyph:
            for gy, row in enumerate(GLYPHS[glyph]):
                for gx, ch in enumerate(row):
                    if ch == "x":
                        im.putpixel((x + 4 + gx, y + 4 + gy), tint)

    def dim(c):
        return tuple((c[i] + 139 * 2) // 3 for i in range(3)) + (255,)

    slot(26, 17, FIRE[2], "fire", dim(FIRE[1]))
    slot(62, 17, WATER[2], "water", dim(WATER[1]))
    slot(26, 53, MATA[2], "mata", dim(MATA[1]))
    slot(62, 53, AIR[3], "air", dim(hx("#506070")))
    slot(44, 35, GOLD[4], "heart", dim(GOLD[1]))
    slot(134, 35, GOLD[4])
    d.rectangle((129, 30, 155, 56), outline=GOLD[2])
    for i in range(22):
        d.line((96 + i, 40, 96 + i, 45), fill=(120, 120, 120, 255))
    d.polygon([(118, 35), (127, 43), (118, 51)], fill=(120, 120, 120, 255))
    for r in range(3):
        for c in range(9):
            slot(8 + c * 18, 84 + r * 18)
    for c in range(9):
        slot(8 + c * 18, 142)
    return im


if __name__ == "__main__":
    write_json(ASSETS / "geckolib/models/armor/supreme_armor.geo.json", geo)
    k.tex.save(TEX / "armor/supreme_armor.png")
    k.glow.save(TEX / "armor/supreme_armor_glowmask.png")
    for name, rows in ICONS.items():
        icon(rows, ICON_PAL).save(TEX / f"item/{name}.png")
    heart_strip().save(TEX / "item/heart_of_the_four.png")
    (TEX / "item/heart_of_the_four.png.mcmeta").write_text('{"animation": {"frametime": 10, "interpolate": true}}\n')
    forge_block().save(TEX / "block/four_forge.png")
    forge_gui().save(TEX / "gui/container/four_forge.png")
    print("escrito supreme_armor —", k.used())
