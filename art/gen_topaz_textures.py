"""Gera as texturas 16x16 do Topázio (Fatia 2): gema, cristal, rocha com topázio e bloco.

Uso: python3 art/gen_topaz_textures.py [caminho/minecraft-patched.jar]
Paleta do topázio imperial de Ouro Preto (MG): dourado → laranja, com um toque rosado.
A pedra da rocha com topázio vem do jar do jogo, para casar com o mundo.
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
    "o": "#5a2410",  # contorno / sombra funda
    "d": "#a8461e",  # laranja escuro
    "m": "#e07a2a",  # laranja
    "g": "#f2a33d",  # dourado
    "l": "#ffc966",  # dourado claro
    "h": "#ffe9b0",  # brilho
    "p": "#f4a58c",  # rosado (topázio imperial)
    "W": "#fff8e6",  # cintilância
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


# ---------- gema (item): corte em gota, com mesa clara e cintilância ----------
GEM = [
    "................",
    "................",
    "................",
    ".....oooooo.....",
    "....ohhllggo....",
    "...ohWhllgggo...",
    "..ohhhllpgggmo..",
    "..olllgggggmmo..",
    "..ogggggmmmmdo..",
    "...ogmmmmmddo...",
    "....omdddddo....",
    ".....oddddo.....",
    "......oddo......",
    ".......oo.......",
    "................",
    "................",
]


# ---------- cristal (bloco cross, transparente): três prismas saindo da base ----------
def shard(img, x0, top, lean_every=0):
    """Prisma de 3 px de largura, ponta em `top`, base na linha 15; inclina 1 px a cada `lean_every` linhas."""
    px = img.load()
    for y in range(top, 16):
        shift = 0 if not lean_every else (y - 15) // lean_every  # negativo: inclina para a esquerda
        x = x0 + shift
        depth = y - top
        if depth == 0:
            px[x + 1, y] = hexc(P["h"])
            continue
        base = y >= 13
        cols = ("g", "m", "o") if base else (("h" if depth < 3 else "l"), ("W" if depth == 2 else "g"), "d")
        for i, ch in enumerate(cols):
            if 0 <= x + i < 16:
                px[x + i, y] = hexc(P[ch])
        if depth == 4 and not base:
            px[x + 1, y] = hexc(P["p"])


def cluster():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    shard(img, 2, 6)                  # esquerdo, mais baixo
    shard(img, 11, 8)                 # direito, o mais baixo
    shard(img, 6, 1)                  # central, alto
    return img


# ---------- rocha com topázio: pepitas facetadas sobre a pedra vanilla ----------
NUGGET = [
    ".hl.",
    "hlgm",
    "lgmd",
    ".mdo",
]


def ore():
    img = vanilla("stone")
    for x, y in ((2, 2), (10, 4), (5, 10), (11, 11)):
        paint(img, NUGGET, x, y)
    return img


# ---------- bloco: placa facetada (mesa central clara, facetas em volta) ----------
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
                # facetas: cima clara, esquerda dourada, direita laranja, baixo escura
                dx, dy = x - 7.5, y - 7.5
                if abs(dy) >= abs(dx):
                    r += "l" if dy < 0 else "m"
                else:
                    r += "g" if dx < 0 else "m"
        rows.append(r)
    img = Image.new("RGBA", (16, 16))
    return paint(img, rows)


def save(img, rel):
    out = TEX / rel
    img.save(out)
    print("escrito", out.relative_to(ROOT))


if __name__ == "__main__":
    save(paint(Image.new("RGBA", (16, 16), (0, 0, 0, 0)), GEM), "item/topaz.png")
    save(cluster(), "block/topaz_cluster.png")
    save(ore(), "block/topaz_ore.png")
    save(block(), "block/topaz_block.png")
