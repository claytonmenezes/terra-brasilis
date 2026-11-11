"""Gera as texturas 16x16 do nióbio (Task 12).

Uso: python3 art/gen_niobium_textures.py [caminho/minecraft-patched.jar]
A pedra/ardósia base dos minérios vem do jar do jogo, para casar com o mundo.
"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/terrabrasilis/textures"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else next((ROOT / "build/moddev/artifacts").glob("minecraft-patched-*.jar"))


def hexc(h):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


# Paleta comum: cinza-chumbo metálico + reflexos anodizados.
P = {
    "o": "#24252c",  # contorno
    "D": "#33353e",  # muito escuro
    "d": "#454852",  # escuro
    "m": "#60646f",  # médio
    "l": "#7f8491",  # claro
    "h": "#a3a8b4",  # mais claro
    "w": "#c9cdd6",  # brilho
    "W": "#e8ebf0",  # brilho máximo
    "b": "#3f6fd8",  # azul anodizado
    "c": "#6fb6f0",  # ciano (brilho do azul)
    "p": "#8a4fd0",  # roxo anodizado
    "q": "#c27ae6",  # lilás (brilho do roxo)
    # aço de nióbio (cinza-azulado)
    "S": "#2c3242",
    "s": "#465068",
    "t": "#62708c",
    "u": "#8696b2",
    "v": "#aebbd2",
    "x": "#d6dff0",
    # tons extras da faixa anodizada
    "B": "#27449a",  # azul escuro
    "V": "#3d3a9e",  # violeta escuro
    "i": "#5f5ae0",  # violeta
    "j": "#9a9cf2",  # violeta claro
    "R": "#4f2a8c",  # roxo escuro
}


def grid(rows, pal=P, base=None):
    img = base.copy() if base else Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    assert len(rows) == 16, len(rows)
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = hexc(pal[ch])
    return img


def vanilla(name):
    with zipfile.ZipFile(JAR) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


# ---------- minérios: grupos de cristais escuros com pontos iridescentes ----------
ORE = [
    "................",
    ".lhh............",
    "lmmbd......hl...",
    ".mddD.....lmpd..",
    "..DD.....lmmddD.",
    "..........dDD...",
    "................",
    "......hl........",
    ".....lmcbd......",
    ".....mbmmdD.....",
    "......dDD.......",
    "............hl..",
    ".hl........lmmq.",
    "lmpd.......mddD.",
    ".dDD........DD..",
    "................",
]
DEEP_ORE = [
    "................",
    "....wh......hw..",
    "...hlbm....lqm..",
    "....lmd....md...",
    "................",
    "..........wh....",
    ".hw......hlcm...",
    "hlpm.....lbmd...",
    ".lmd......md....",
    "................",
    "................",
    "......wh........",
    ".....hlqm....hw.",
    ".....lmd....hbl.",
    "......d......md.",
    "................",
]


# ---------- itens ----------
RAW = [
    "................",
    "................",
    ".....oooo.......",
    "...oolhhloo.....",
    "..olhhlllmmo....",
    "..ohllmmdmmlo...",
    ".olllmmddbmmlo..",
    ".olmmmdddmmllmo.",
    ".ommmmmmmlhlmdo.",
    ".odmpmmmmmllmdo.",
    "..odmmmmmmmmdo..",
    "..oddmmmddmddo..",
    "...ooddddddoo...",
    ".....oooooo.....",
    "................",
    "................",
]
INGOT = [
    "................",
    "................",
    "................",
    "..........oo....",
    "........ooWWo...",
    "......ooWwwwWo..",
    "....ooWWwwwwwlo.",
    "..ooWwwwwwwlllo.",
    ".oWWwwwwwllllmo.",
    "ohwwwwwllllmmo..",
    "ohhwwllllmmoo...",
    "ohhhlllmmoo.....",
    ".ohhlmmoo.......",
    "..ohmoo.........",
    "...oo...........",
    "................",
]


def steel_ingot():
    """Mesmo formato do lingote, em cinza-azulado, com faixa anodizada azul->roxo."""
    tone = {"W": "x", "w": "v", "h": "u", "l": "t", "m": "s", "d": "S", "o": "o", ".": "."}
    band = "cbbbppq"  # da esquerda para a direita
    rows = []
    for row in INGOT:
        rows.append("".join(tone[ch] for ch in row))
    rows = [list(r) for r in rows]
    cols = [x for x in range(16) if any(INGOT[y][x] == "m" for y in range(16))]
    for y in range(16):
        for x in range(16):
            if INGOT[y][x] == "m":
                i = (x - cols[0]) * len(band) // (cols[-1] - cols[0] + 1)
                rows[y][x] = band[i]
    return grid(["".join(r) for r in rows])


# ---------- blocos ----------
def brushed(rnd, base, ladder, x0=2, x1=14):
    """Metal escovado: em cada linha, faixas horizontais curtas 1 tom acima/abaixo da base."""
    i = ladder.index(base)
    rows = []
    for _ in range(16):
        row = [base] * 16
        x = x0
        while x < x1:
            n = rnd.randint(2, 5)
            tone = rnd.choices([0, 1, -1], weights=[5, 2, 2])[0]
            for k in range(x, min(x + n, x1)):
                row[k] = ladder[i + tone]
            x += n
        rows.append(row)
    return rows


def framed(rows, ladder, light, mid, dark):
    """Moldura chanfrada: luz em cima/esquerda, sombra embaixo/direita."""
    for y in range(16):
        for x in range(16):
            if y == 0 or x == 0:
                rows[y][x] = light
            elif y == 15 or x == 15:
                rows[y][x] = dark
            elif y == 1 or x == 1:
                rows[y][x] = ladder[ladder.index(light) + 1] if ladder.index(light) + 1 < len(ladder) else light
            elif y == 14 or x == 14:
                rows[y][x] = mid
    return rows


def niobium_block():
    ladder = "dmlhwW"
    rnd = random.Random(11)
    rows = []
    # degradê vertical: mais claro em cima; cada linha com o escovado
    for y in range(16):
        base = "w" if y < 6 else "h" if y < 11 else "l"
        rows.append(brushed(rnd, base, ladder)[y])
    rows = framed(rows, ladder, "w", "l", "m")
    for (x, y) in ((3, 3), (11, 3), (3, 11), (11, 11)):  # rebites
        rows[y][x], rows[y][x + 1] = "W", "l"
        rows[y + 1][x], rows[y + 1][x + 1] = "l", "m"
    return grid(["".join(r) for r in rows])


def raw_block():
    """Pedaços (células de Voronoi que fecham sem emenda) com luz no canto de cima/esquerda."""
    rnd = random.Random(5)
    seeds = [(rnd.uniform(0, 16), rnd.uniform(0, 16)) for _ in range(7)]

    def dist(ax, ay, bx, by):
        dx = min(abs(ax - bx), 16 - abs(ax - bx))
        dy = min(abs(ay - by), 16 - abs(ay - by))
        return (dx * dx + dy * dy) ** 0.5

    def wrap(d):
        return (d + 8) % 16 - 8

    rows = [["m"] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            cx, cy = x + 0.5, y + 0.5
            ds = sorted((dist(cx, cy, sx, sy), sx, sy) for sx, sy in seeds)
            (d1, sx, sy), (d2, _, _) = ds[0], ds[1]
            if d2 - d1 < 0.9:
                rows[y][x] = "D"  # fenda entre pedaços
                continue
            o = wrap(cx - sx) + wrap(cy - sy)  # <0: lado iluminado
            rows[y][x] = "h" if o < -3 else "l" if o < -0.5 else "m" if o < 2.5 else "d"
    for (x, y), g in zip(((4, 3), (12, 6), (7, 11), (14, 13), (1, 9)), "bpcqb"):
        # brilho iridescente só onde o pedaço está iluminado
        best = min(((xx, yy) for xx in range(16) for yy in range(16) if rows[yy][xx] in "hl"),
                   key=lambda q: (q[0] - x) ** 2 + (q[1] - y) ** 2)
        rows[best[1]][best[0]] = g
    return grid(["".join(r) for r in rows])


def steel_block():
    ladder = "Sstuvx"
    rows = brushed(random.Random(23), "t", ladder)
    # faixa anodizada com volume: borda escura, meio claro; azul -> roxo ao longo da faixa
    profile = ["dk", "md", "lt", "lt", "md", "dk"]
    hues = {
        "blue": {"dk": "B", "md": "b", "lt": "c"},
        "violet": {"dk": "V", "md": "i", "lt": "j"},
        "purple": {"dk": "R", "md": "p", "lt": "q"},
    }
    for y in range(2, 14):
        for x in range(2, 14):
            k = x + y - 12
            if 0 <= k < len(profile):
                t = (x - y + 11) / 22  # 0 = canto de baixo/esquerda, 1 = cima/direita
                hue = "blue" if t < 0.4 else "violet" if t < 0.6 else "purple"
                rows[y][x] = hues[hue][profile[k]]
    rows = framed(rows, ladder, "v", "s", "S")
    return grid(["".join(r) for r in rows])


def save(img, rel):
    out = TEX / rel
    img.save(out)
    print("escrito", out.relative_to(ROOT))


save(grid(ORE, base=vanilla("stone")), "block/niobium_ore.png")
save(grid(DEEP_ORE, base=vanilla("deepslate")), "block/deepslate_niobium_ore.png")
save(niobium_block(), "block/niobium_block.png")
save(raw_block(), "block/raw_niobium_block.png")
save(steel_block(), "block/niobium_steel_block.png")
save(grid(RAW), "item/raw_niobium.png")
save(grid(INGOT), "item/niobium_ingot.png")
save(steel_ingot(), "item/niobium_steel_ingot.png")
