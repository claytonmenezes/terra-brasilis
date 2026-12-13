"""Gera as texturas 16x16 da Turmalina (Fatia 4): gema, cristal, cascalho com turmalina e bloco.

Uso: python3 art/gen_tourmaline_textures.py [caminho/minecraft-patched.jar]
Paleta da turmalina Paraíba: azul-neon/turquesa, com brilho quase branco.
O cascalho vem do jar do jogo, para casar com o leito dos rios.
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/terrabrasilis/textures"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else next((ROOT / "build/moddev/artifacts").glob("minecraft-patched-*.jar"))

P = {
    "o": "#06384a",  # contorno / sombra funda
    "d": "#0b7f9e",  # azul petróleo
    "m": "#12a8c4",  # turquesa
    "g": "#20d5e8",  # azul-neon (Paraíba)
    "l": "#7ff7ff",  # neon claro
    "h": "#c8ffff",  # brilho
    "v": "#2fe0b0",  # toque verde-água
    "W": "#f2ffff",  # cintilância
}


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def paint(img, rows, x0=0, y0=0):
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x0 + x, y0 + y] = hexc(P[ch])
    return img


def vanilla(name):
    with zipfile.ZipFile(JAR) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


# ---------- gema (item): lapidação oval da Paraíba, mesa clara no alto ----------
GEM = [  # cristal em prisma alongado (a turmalina cresce em bastões), deitado na diagonal
    "................",
    "...........oo...",
    "..........ohWo..",
    ".........ohhlgo.",
    "........ohhllgmo",
    ".......ohhllgmdo",
    "......ohlllgmdo.",
    ".....ohllggmdo..",
    "....ohllggmdo...",
    "...ohllgvmdo....",
    "..ollggmmdo.....",
    "..olgvmmdo......",
    "..oggmddo.......",
    "...ommdo........",
    "....ooo.........",
    "................",
]
assert len(GEM) == 16 and all(len(r) == 16 for r in GEM)


# ---------- cristal (bloco cross): prismas longos e estriados, como a turmalina cresce ----------
def prism(img, x0, top, width=3):
    px = img.load()
    for y in range(top, 16):
        depth = y - top
        if depth == 0:
            for i in range(width):
                px[x0 + i, y] = hexc(P["h" if i == 1 else "l"])
            continue
        base = y >= 13
        stria = (depth % 3 == 0)  # estrias verticais do prisma
        cols = ("m", "d", "o") if base else (("l" if not stria else "h"), ("W" if depth == 2 else "g"), ("m" if not stria else "v"))
        for i, ch in enumerate(cols[:width]):
            if 0 <= x0 + i < 16:
                px[x0 + i, y] = hexc(P[ch])


def cluster():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    prism(img, 1, 7)
    prism(img, 12, 5)
    prism(img, 6, 0)
    prism(img, 9, 9)
    return img


# ---------- cascalho com turmalina: lascas azul-neon no cascalho vanilla ----------
CHIP = [".hW.", "hlgd", "lgmd", ".ddo"]   # lasca de cristal com brilho e sombra
CHIP_B = ["hW..", "lgv.", ".gmd", "..do"]


def gravel():
    img = vanilla("gravel")
    for chip, x, y in ((CHIP, 1, 2), (CHIP_B, 10, 1), (CHIP_B, 6, 7), (CHIP, 12, 10), (CHIP_B, 2, 11), (CHIP, 8, 12)):
        paint(img, chip, x, y)
    return img


# ---------- bloco: placa lapidada (mesa central clara, facetas em volta) ----------
def block():
    rows = []
    for y in range(16):
        r = ""
        for x in range(16):
            if y == 0 or x == 0:
                r += "l"
            elif y == 15 or x == 15:
                r += "d"
            elif 5 <= x <= 10 and 5 <= y <= 10:
                r += "W" if (x, y) in ((6, 6), (7, 6), (6, 7)) else ("h" if x + y < 15 else "l")
            else:
                dx, dy = x - 7.5, y - 7.5
                if abs(dy) >= abs(dx):
                    r += "l" if dy < 0 else "m"
                else:
                    r += "g" if dx < 0 else "m"
        rows.append(r)
    return paint(Image.new("RGBA", (16, 16)), rows)


def save(img, rel):
    out = TEX / rel
    img.save(out)
    print("escrito", out.relative_to(ROOT))


if __name__ == "__main__":
    save(paint(Image.new("RGBA", (16, 16), (0, 0, 0, 0)), GEM), "item/tourmaline.png")
    save(cluster(), "block/tourmaline_cluster.png")
    save(gravel(), "block/tourmaline_gravel.png")
    save(block(), "block/tourmaline_block.png")
