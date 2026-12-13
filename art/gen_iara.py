"""Gera a Iara (modelo GeckoLib, textura, máscara de brilho, animações) e os ícones do Pente e do ovo gerador.

Uso: python3 art/gen_iara.py
Estilo: cubos com muito detalhe (art/modelkit.py), 2 px por unidade. Sereia indígena bonita e perigosa:
cabelo preto liso até a cintura com franja e uma flor, pintura de urucum, olhos verde-água que brilham,
barbatanas nas orelhas e nos braços, colar e pulseiras de conchas, pente dourado na mão direita, tronco coberto
de escamas (visual para todas as idades), cauda que afina do verde-água ao azul com barbatanas e nadadeira
bifurcada. A boca fecha num sorriso e abre mostrando os dentes quando ela ataca ou agarra.
O modelo olha para o norte (-Z); chão em y=0 (o renderer desenha a 80%). "left" é o lado +X.
Duas formas no mesmo modelo: a linda (osso "face", textura iara.png) e a de monstro, só enquanto agarra
(ossos "skull", "jaw", "claws_*", textura iara_monster.png) — o IaraRenderer liga e desliga os ossos.
Ossos: root > tail_1 > tail_2 > tail_3 > fin; root > body > head > (face, skull, jaw, hair > hair_low);
       body > arm_right > forearm_right > comb; body > arm_left > forearm_left.
Rotações: +X leva a ponta de baixo para TRÁS (braço para a frente = X negativo).
"""
from pathlib import Path

from PIL import Image

from modelkit import Kit, hx, mirror, ramp, sway, write_json, CLEAR

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"

SKIN_PRETTY = ramp("#5a2e1a", "#75402a", "#8f5236", "#a8663f", "#c27a4e", "#d6935f", "#e8ad78")
HAIR = ramp("#06060a", "#0c0c14", "#14141e", "#1e1e2c", "#2c2c40", "#40405c")
TOP = ramp("#0c4a3a", "#147058", "#1c9470", "#22b98a", "#3fe0a0", "#8cf5c8", "#d0ffea")   # verde-água
MID = ramp("#0a3050", "#104a78", "#14629a", "#1a86b8", "#2ab0c8", "#6fd8e0", "#c0f4f4")   # azul-petróleo
LOW = ramp("#0a1c4a", "#102a6e", "#183c94", "#2452b8", "#3a74d8", "#78a8f0", "#c4dcff")   # azul fundo
FIN = ramp("#1c7868", "#2ba088", "#37b894", "#5fe0b8", "#9ff5d8", "#d8fff0")
SHELL = ramp("#7a6a50", "#a8916a", "#d8c49a", "#f2e6c8", "#fffaf0")
GOLD = ramp("#6b4a0c", "#b88418", "#f2b52a", "#ffd54a", "#fff3a0")
BONE = ramp("#9a9274", "#c4bc9c", "#e2dcc0", "#f6f2e0")
DARK = ramp("#12060a", "#240c14", "#3a1420")
URUCUM = hx("#c0281e")
PINK = hx("#f0a0b8")

DROWNED = ramp("#16221f", "#243631", "#364c44", "#4c665a", "#688474", "#88a290", "#aec4ae")   # pele de afogada


def build(monster):
    """Monta o modelo e pinta a textura. monster=False: a Iara linda; True: a forma de monstro (mesmos UVs)."""
    SKIN = DROWNED if monster else SKIN_PRETTY
    k = Kit(128, 128)
    px = k.px


    # ---------------- pintores ----------------
    def p_skin(u, v, w, h, f):
        k.shade(u, v, w, h, f, SKIN, 4, contrast=0.6, grain=0.5)


    def p_arm(u, v, w, h, f):
        p_skin(u, v, w, h, f)
        if f not in ("up", "down") and h >= 8:                 # duas faixas de urucum no braço
            for y in (2, 4):
                for x in range(w):
                    px[u + x, v + y] = URUCUM


    def p_nail(u, v, w, h, f):
        k.shade(u, v, w, h, f, SHELL, 3, grain=0.2)


    def scales(rmp, above=None, belly=False):
        """Escamas em fileiras desencontradas; `above` mistura a cor do trecho de cima nas primeiras linhas."""
        def p(u, v, w, h, f):
            k.shade(u, v, w, h, f, rmp, 3, contrast=0.9, grain=0.4)
            if f in ("up", "down"):
                return
            for y in range(h):
                for x in range(w):
                    cx = (x + (y // 3 % 2) * 2) % 4
                    if y % 3 == 2 and cx in (0, 3):
                        k.shift(u, v, x, y, rmp, -2)
                    elif y % 3 == 0 and cx in (1, 2):
                        k.shift(u, v, x, y, rmp, 1)
                    if belly and f == "north" and w >= 8 and w * 0.3 <= x < w * 0.7:
                        k.shift(u, v, x, y, rmp, 1)            # barriga mais clara
                    if above and y < 3 and (x + y) % 2 == 0:
                        c = px[u + x, v + y]
                        if c in rmp:
                            px[u + x, v + y] = above[rmp.index(c)]
        return p


    def p_bodice(u, v, w, h, f):
        scales(TOP, belly=True)(u, v, w, h, f)
        if f not in ("up", "down"):
            for x in range(w):                                 # barrado de conchinhas no decote
                px[u + x, v] = SHELL[3 if x % 2 else 2]


    def p_fin(u, v, w, h, f):
        """Membrana de barbatana: raios mais escuros e borda de baixo recortada."""
        k.shade(u, v, w, h, f, FIN, 3, contrast=1.1, grain=0.25)
        if f in ("up", "down"):
            return
        for y in range(h):
            for x in range(w):
                if (x + y) % 4 == 0:
                    k.shift(u, v, x, y, FIN, -1)
        if h >= 4 and w >= 3:
            for x in range(w):
                if x % 3 == 1:
                    px[u + x, v + h - 1] = CLEAR
                elif x % 3 == 2 and h >= 5:
                    k.shift(u, v, x, h - 1, FIN, 1)


    def p_shell(u, v, w, h, f):
        k.shade(u, v, w, h, f, SHELL, 2, grain=0.3)
        if f not in ("up", "down"):
            for x in range(w):
                if x % 3 == 0:
                    for y in range(h):
                        k.shift(u, v, x, y, SHELL, -1)
                elif x % 3 == 1:
                    px[u + x, v + h // 2] = PINK


    def p_pearls(u, v, w, h, f):
        k.fill(u, v, w, h, CLEAR)
        for x in range(w):
            y = 0 if x in (0, 1, w - 2, w - 1) else 1
            px[u + x, v + y] = SHELL[4] if x % 2 == 0 else SHELL[1]


    def p_gold(u, v, w, h, f):
        k.shade(u, v, w, h, f, GOLD, 2, grain=0.4)


    def p_comb_teeth(u, v, w, h, f):
        p_gold(u, v, w, h, f)
        if f in ("north", "south"):                        # vãos entre os dentes
            for x in range(w):
                if x % 2 == 1:
                    for y in range(h):
                        px[u + x, v + y] = CLEAR
        else:
            k.fill(u, v, w, h, CLEAR)


    def p_hair(u, v, w, h, f):
        """Cabelo liso: mechas verticais e uma faixa de brilho azulado."""
        sd = k.shade(u, v, w, h, f, HAIR, 2, contrast=0.4, grain=0.3)
        if f in ("up", "down"):
            return
        for x in range(w):
            n = k.noise(x, 0, sd + 7, 1.2)
            for y in range(h):
                if n > 0.3:
                    k.shift(u, v, x, y, HAIR, 1)
                elif n < -0.4:
                    k.shift(u, v, x, y, HAIR, -1)
        if h >= 8:
            band = max(2, h // 5)
            for x in range(w):
                for y in (band, band + 1):
                    if (x + y) % 3:
                        k.shift(u, v, x, y, HAIR, 2)


    def p_hair_tips(u, v, w, h, f):
        p_hair(u, v, w, h, f)
        if f not in ("up", "down"):
            for x in range(w):
                cut = (x * 7 + 3) % 4
                for y in range(h - (cut if cut < 3 else 0), h):
                    px[u + x, v + y] = CLEAR


    def p_petal(u, v, w, h, f):
        k.fill(u, v, w, h, CLEAR)
        c = (w - 1) / 2
        for y in range(h):
            for x in range(w):
                d = abs(x - c) + abs(y - (h - 1) / 2)
                if d <= c + 0.5:
                    px[u + x, v + y] = SHELL[4] if d < c - 0.5 else PINK


    def p_flower_core(u, v, w, h, f):
        k.fill(u, v, w, h, GOLD[3])


    def p_mouth(u, v, w, h, f):
        for y in range(h):
            for x in range(w):
                px[u + x, v + y] = DARK[1 if (x + y) % 4 else 2]


    def p_teeth(u, v, w, h, f):
        """Dentes finos e pontudos de peixe."""
        k.fill(u, v, w, h, CLEAR)
        for x in range(w):
            if x % 2 == 0:
                px[u + x, v] = BONE[3]
                if h > 1:
                    px[u + x, v + 1] = BONE[2]
            else:
                px[u + x, v] = BONE[1]


    def p_teeth_low(u, v, w, h, f):
        k.fill(u, v, w, h, CLEAR)
        for x in range(w):
            if x % 2 == 1:
                px[u + x, v] = BONE[3]


    MONSTER_FACE = [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".KKKKK....KKKKK.",
        "KKKKKKK..KKKKKKK",
        "KKGWGKK..KKGWGKK",
        "KKKGKKK..KKKGKKK",
        ".KvKKv....vKKvK.",
        ".v.v........v.v.",
        "KKKKKKKKKKKKKKKK",
    ]
    MONSTER_PAL = {"K": hx("#030a0a"), "G": hx("#3fffd0"), "W": hx("#eafff8"), "v": DROWNED[1]}
    PRETTY_FACE = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "...bbb....bbb...",
        ".KKKKK....KKKKK.",
        "..wDDw....wDDw..",
        "..wIiw....wiIw..",
        ".R............R.",
        "..Rpp..nn..ppR..",
        ".....c....c.....",
        "......LLLL......",
        ".......ll.......",
        "................",
    ]
    PRETTY_PAL = {"b": hx("#6e3e26"), "K": hx("#0a0a10"), "w": hx("#f8fffc"), "D": hx("#0c5a50"), "I": hx("#2fd0b0"),
                  "i": hx("#8ff5dc"), "R": URUCUM, "p": hx("#d88868"), "n": SKIN_PRETTY[3], "c": SKIN_PRETTY[2],
                  "L": hx("#b83a52"), "l": hx("#e87088")}

    def p_face(u, v, w, h, f):
        """Cabeça lisa da forma linda: rosto delicado, queixo afinado pela sombra."""
        k.shade(u, v, w, h, f, SKIN_PRETTY, 4, contrast=0.35, grain=0.25)
        if f == "north":
            for y in range(13, 16):                            # sombra nos cantos de baixo afina o queixo
                for x in range(0, y - 12):
                    k.shift(u, v, x, y, SKIN_PRETTY, -1)
                    k.shift(u, v, w - 1 - x, y, SKIN_PRETTY, -1)
            k.stamp(u, v, PRETTY_FACE, PRETTY_PAL)
        elif f in ("east", "west"):
            xx = 2 if f == "east" else w - 3                   # a pintura de urucum continua na lateral
            px[u + xx, v + 10] = URUCUM
            px[u + (xx + (1 if f == "east" else -1)), v + 11] = URUCUM

    def p_skull(u, v, w, h, f):
        k.shade(u, v, w, h, f, DROWNED, 4, contrast=0.5, grain=0.4)
        if f == "north":
            k.stamp(u, v, MONSTER_FACE, MONSTER_PAL, glow_keys="GW" if monster else "")
        elif f in ("east", "west"):
            for x in range(1, 7):                              # a boca rasga até a lateral
                px[u + (x if f == "east" else w - 1 - x), v + h - 1] = hx("#030a0a")

    def p_jaw(u, v, w, h, f):
        k.shade(u, v, w, h, f, DROWNED, 4, contrast=0.5, grain=0.4)
        if f == "north":
            for x in range(w):
                px[u + x, v] = hx("#030a0a")
        if f == "up":
            k.fill(u, v, w, h, DARK[1])



    # ---------------- cauda ----------------
    k.bones[0]["pivot"] = [0, 15, 0]                           # o osso raiz gira no quadril (como antes)
    k.bone("tail_1", "root", (0, 15, 0), [
        k.cube((-4, 11.5, -2.25), (8, 3.5, 4.5), scales(TOP, belly=True)),
        k.cube((-3.5, 9.5, -2), (7, 2.5, 4), scales(MID, above=TOP, belly=True)),
        *k.pair((3.75, 9.5, -1), (0.5, 4, 2.5), p_fin, rot=(0, 0, 25), pivot=(3.75, 13.5, 0)),   # barbatanas do quadril
        k.cube((-0.25, 10, 2), (0.5, 4.5, 1.5), p_fin, rot=(14, 0, 0), pivot=(0, 14.5, 2)),     # dorsal
    ])
    k.bone("tail_2", "tail_1", (0, 10, 0), [
        k.cube((-3, 7.5, -1.75), (6, 2.5, 3.5), scales(MID, belly=True)),
        k.cube((-2.5, 5.5, -1.5), (5, 2.5, 3), scales(LOW, above=MID, belly=True)),
        k.cube((-0.25, 6, 1.5), (0.5, 3.5, 1.25), p_fin, rot=(14, 0, 0), pivot=(0, 9.5, 1.5)),
    ])
    k.bone("tail_3", "tail_2", (0, 6, 0), [
        k.cube((-2, 4, -1.25), (4, 2, 2.5), scales(LOW)),
        k.cube((-1.5, 2.5, -1), (3, 2, 2), scales(LOW)),
    ])
    k.bone("fin", "tail_3", (0, 3, 0), [                       # nadadeira bifurcada
        k.cube((-1, 1.5, -0.75), (2, 2, 1.5), scales(LOW)),
        k.cube((-1.25, 0, -0.25), (2.5, 2, 0.5), p_fin),
        *k.pair((0.25, -1, -0.25), (5.5, 3.5, 0.5), p_fin, rot=(0, 0, 26), pivot=(0.5, 2.5, 0)),
        *k.pair((4.5, -1.5, -0.25), (4, 2.5, 0.5), p_fin, rot=(0, 0, 42), pivot=(0.5, 2.5, 0)),
    ])

    # ---------------- tronco ----------------
    k.bone("body", "root", (0, 15, 0), [
        k.cube((-3.5, 14.5, -2), (7, 1, 4), p_shell),                                      # cinto de conchas
        k.cube((-3.25, 15, -1.75), (6.5, 3.5, 3.5), scales(TOP, belly=True)),              # cintura
        k.cube((-3.75, 18.5, -2), (7.5, 5, 4), p_bodice),                                  # peito coberto de escamas
        k.cube((-3.5, 23.5, -1.75), (7, 0.5, 3.5), p_skin),                                # ombros
        k.cube((-1.25, 23.5, -1.25), (2.5, 1.5, 2.5), p_skin),                             # pescoço
        k.cube((-3, 22.25, -2.25), (6, 1, 0.25), p_pearls, faces=("north",)),              # colar de pérolas
        k.cube((-0.75, 20.75, -2.4), (1.5, 1.5, 0.5), p_shell),                            # concha do colar
    ])

    # ---------------- braços ----------------
    for name, s in (("left", 1), ("right", -1)):
        def X(o, sz, s=s):
            return o if s == 1 else mirror(o, sz)

        def P(p, s=s):
            return (p[0] * s, p[1], p[2])

        k.bone("arm_" + name, "body", P((4.75, 23, 0)), [
            k.cube(X((3.75, 17.5, -1), (2, 6.5, 2)), (2, 6.5, 2), p_arm),
        ])
        k.bone("forearm_" + name, "arm_" + name, P((4.75, 17.5, 0)), [
            k.cube(X((3.75, 12.5, -1), (2, 5, 2)), (2, 5, 2), p_skin),
            k.cube(X((3.5, 13.5, -1.25), (2.5, 1, 2.5)), (2.5, 1, 2.5), p_shell),         # pulseira de conchas
            k.cube(X((5.75, 13, -0.25), (1.5, 4, 0.5)), (1.5, 4, 0.5), p_fin),                # barbatana do braço
            k.cube(X((3.75, 11, -1), (2, 1.5, 2)), (2, 1.5, 2), p_skin),      # mão
        ], rotation=(-12, 0, 0))
        k.bone("claws_" + name, "forearm_" + name, P((5, 11, 0)), [                        # só na forma de monstro
            k.cube(X((3.75, 9.25, -1.15), (0.5, 2, 0.5)), (0.5, 2, 0.5), p_nail),
            k.cube(X((4.5, 9, -1.15), (0.5, 2.25, 0.5)), (0.5, 2.25, 0.5), p_nail),
            k.cube(X((5.25, 9.25, -1.15), (0.5, 2, 0.5)), (0.5, 2, 0.5), p_nail),
        ])

    # pente dourado na mão direita (lado -X)
    # inclinado na mão para os dentes apontarem para baixo e para o cabelo quando o antebraço está erguido
    k.bone("comb", "forearm_right", (-4.75, 11.75, 0), [
        k.cube((-5.5, 10.75, -1.85), (4, 1.5, 0.5), p_gold),
        k.cube((-5.25, 12.25, -1.85), (3.5, 2, 0.5), p_comb_teeth),
    ], rotation=(-40, 0, 0))

    # ---------------- cabeça ----------------
    k.bone("head", "body", (0, 24, 0), [
        *k.pair((3.75, 26.5, -0.5), (0.5, 3.5, 2.5), p_fin, rot=(0, -35, -15), pivot=(4, 26.5, 0)),   # orelhas de barbatana
    ])
    k.bone("face", "head", (0, 24, 0), [                                                   # só na forma linda
        k.cube((-4, 24, -4), (8, 8, 8), p_face),
    ])
    k.bone("skull", "head", (0, 24, 0), [                                                  # só na forma de monstro
        k.cube((-4, 26, -4), (8, 6, 8), p_skull),
        k.cube((-3, 24.75, -3.5), (6, 1.5, 4), p_mouth, faces=("north", "east", "west", "down")),
        k.cube((-3, 24.75, -3.8), (6, 1.25, 0.25), p_teeth, faces=("north",)),
    ])
    k.bone("jaw", "head", (0, 26, 2.5), [                                                  # só na forma de monstro
        k.cube((-3.75, 24, -3.9), (7.5, 2, 7.5), p_jaw),
        k.cube((-3, 26, -3.75), (6, 0.75, 0.25), p_teeth_low, faces=("north",)),
    ])

    k.bone("hair", "head", (0, 32, 0), [
        k.cube((-4.5, 31, -4.5), (9, 1.5, 9), p_hair),                                     # topo
        k.cube((-4.25, 29, -4.5), (8.5, 2.5, 1), p_hair_tips),                             # franja
        *k.pair((3.75, 23.5, -2.5), (1, 8, 6), p_hair),                                    # laterais
        *k.pair((2.25, 15.5, -3.25), (1.75, 9.5, 1.25), p_hair_tips, rot=(-3, 0, 0), pivot=(3, 25, -2.5)),  # mechas no peito
        k.cube((-4.5, 21.5, 3), (9, 10, 1.75), p_hair),                                    # costas (parte de cima)
        k.cube((3, 29.25, -4.75), (2.5, 2.5, 0.25), p_petal, faces=("north",)),            # flor no cabelo
        k.cube((3.75, 30, -5), (1, 1, 0.5), p_flower_core),
    ])
    k.bone("hair_low", "hair", (0, 22, 3.75), [
        k.cube((-4.25, 12, 3.25), (8.5, 10, 1.5), p_hair_tips),                            # costas até a cintura
    ])

    geo = k.finish("geometry.iara", 3, 3.5, 1.25)
    return k, geo


k, geo = build(False)
km, _ = build(True)

# ---------------- animações ----------------
# Sentada na pedra: quadril baixo e cauda caindo para a frente (os ossos de 3D do mundo não giram a raiz).
SEATED = {
    "root": {"position": {"0.0": [0, -11, 0]}},
    "tail_1": {"rotation": {"0.0": [75, 0, 0]}},
    "tail_2": {"rotation": {"0.0": [25, 0, 0]}},
    "tail_3": {"rotation": {"0.0": [10, 0, 0]}},
    "fin": {"rotation": {"0.0": [sway(120, 10), 0, 0]}},
    "hair_low": {"rotation": {"0.0": [f"32 + {sway(90, 3)}", 0, 0]}},   # o cabelo deita por cima da cauda
}
# Penteando a mecha que cai sobre o ombro direito: a mão desce pela frente do peito (só rotações em X, que
# são as que se comportam igual no Blockbench e no jogo) e volta rápido para cima.
_ARM = (-22, -2, 10, 18, 20)                      # do ombro até a cintura, calculado para o pente seguir a mecha
_FORE = (-113, -112, -105, -95, -82)


def _stroke(vals):
    out = {}
    for start in (0.0, 1.5):
        for i, v in enumerate(vals):
            out[f"{start + i * 0.25:.2f}".rstrip("0").rstrip(".") if (start + i * 0.25) % 1 else f"{start + i * 0.25:.1f}"] = [v, 0, 0]
    out["3.0"] = [vals[0], 0, 0]
    return out


STROKE, STROKE_F = _stroke(_ARM), _stroke(_FORE)
COMBING = dict(SEATED, **{
    "arm_right": {"rotation": STROKE},
    "forearm_right": {"rotation": STROKE_F},
    "arm_left": {"rotation": {"0.0": [20, 0, 10]}},
    "forearm_left": {"rotation": {"0.0": [-30, 0, 0]}},
    "head": {"rotation": {"0.0": [sway(120, 2), f"-8 + {sway(60, 3)}", 0]}},   # olha de leve para a mecha
})
WAVE = lambda amp, n: {b: {"rotation": {"0.0": [sway(360, a, -60 * i), 0, 0]}}
                       for i, (b, a) in enumerate(zip(("tail_1", "tail_2", "tail_3", "fin")[:n], amp))}

anims = {"format_version": "1.8.0", "animations": {
    "sit_comb": {"loop": True, "animation_length": 3.0, "bones": COMBING},
    # cantando: a cabeça embala
    "sing": {"loop": True, "animation_length": 4.0, "bones": dict(COMBING, **{
        "head": {"rotation": {"0.0": [f"-12 + {sway(180, 4)}", sway(90, 8), 0]}},
    })},
    "swim": {"loop": True, "animation_length": 1.0, "bones": dict(WAVE((12, 18, 22, 25), 4), **{
        "arm_right": {"rotation": {"0.0": [10, 0, 15]}},
        "arm_left": {"rotation": {"0.0": [10, 0, -15]}},
        "head": {"rotation": {"0.0": [-60, 0, 0]}},
        "hair_low": {"rotation": {"0.0": [f"-25 + {sway(360, 6)}", 0, 0]}},
    })},
    # agarrando (forma de monstro): braços esticados para a frente, boca escancarada
    "grab": {"loop": True, "animation_length": 1.0, "bones": dict(WAVE((15, 20, 0, 25), 4), **{
        "tail_3": {"rotation": {"0.0": [0, 0, 0]}},
        "arm_right": {"rotation": {"0.0": [-90, 0, 10]}},
        "arm_left": {"rotation": {"0.0": [-90, 0, -10]}},
        "forearm_right": {"rotation": {"0.0": [8, 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [8, 0, 0]}},
        "jaw": {"rotation": {"0.0": [f"22 + {sway(360, 5)}", 0, 0]}},
    })},
    # tapa com as duas mãos (ela ainda está na forma linda: a boca fica fechada)
    "attack": {"animation_length": 0.5, "bones": {
        "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-150, 0, 0], "0.3": [-30, 0, 0], "0.5": [0, 0, 0]}},
        "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.1": [0, 0, 0], "0.25": [-150, 0, 0], "0.4": [-30, 0, 0],
                                  "0.5": [0, 0, 0]}},
        "forearm_right": {"rotation": {"0.0": [0, 0, 0], "0.15": [-30, 0, 0], "0.3": [10, 0, 0], "0.5": [0, 0, 0]}},
        "forearm_left": {"rotation": {"0.0": [0, 0, 0], "0.25": [-30, 0, 0], "0.4": [10, 0, 0], "0.5": [0, 0, 0]}},
    }},
    "dive": {"loop": "hold_on_last_frame", "animation_length": 1.5, "bones": {
        "root": {"position": {"0.0": [0, 0, 0], "1.5": [0, -24, 0]}}}},
}}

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
COMB_P = {"o": hx("#6a4a10"), "Y": hx("#ffe27a"), "W": hx("#fff8d8"), "y": hx("#f2b52a"), "d": hx("#b88418"),
          "s": hx("#22b98a"), "T": hx("#3fe0a0")}

# ovo: o rosto da Iara (cabelo preto com flor, olhos verde-água, urucum) sobre escamas
EGG = [
    "................",
    "......oooo......",
    ".....ohhhhoP....",
    "....ohhhhhhPP...",
    "...ohhhhhhhho...",
    "...ohssssssho...",
    "..ohskIsskIsho..",
    "..ohsRssssRsho..",
    "..ohssslllssho..",
    "..otttttttttto..",
    "..otTttTttTtto..",
    "..ommmmmmmmmmo..",
    "...omMmmMmmbo...",
    "....obbbbbbo....",
    ".....oooooo.....",
    "................",
]
EGG_P = {"o": hx("#06121a"), "h": HAIR[2], "P": PINK, "s": SKIN_PRETTY[4], "k": HAIR[0], "I": hx("#3fffd0"), "R": URUCUM,
         "l": hx("#9c2f44"), "t": TOP[3], "T": TOP[5], "m": MID[3], "M": MID[5], "b": LOW[3]}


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
    write_json(ASSETS / "geckolib/models/entity/iara.geo.json", geo)
    write_json(ASSETS / "geckolib/animations/entity/iara.animation.json", anims)
    for img, rel in ((k.tex, "textures/entity/iara.png"), (k.glow, "textures/entity/iara_glowmask.png"),
                     (km.tex, "textures/entity/iara_monster.png"), (km.glow, "textures/entity/iara_monster_glowmask.png"),
                     (icon(COMB_ICON, COMB_P), "textures/item/iara_comb.png"),
                     (icon(EGG, EGG_P), "textures/item/iara_spawn_egg.png")):
        img.save(ASSETS / rel)
        print("escrito", rel)
    print(k.used())
