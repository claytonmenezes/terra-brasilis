"""Gera as texturas 16x16 da Alexandrita (Fatia 6) e dos itens/blocos do Curupira.

Uso: python3 art/gen_alexandrite_textures.py [caminho/minecraft-patched.jar]
A alexandrita muda de cor: verde-azulada de dia, vermelho-framboesa à noite — gema e bloco têm as duas versões
(o ícone troca pelo horário, propriedade minecraft:time). Os minérios usam a pedra/ardósia do jogo com lascas verdes.
Itens do Curupira: Semente do Curupira, Cesta de Oferenda, Pegada (bloco fino, dedos para o norte) e Raiz.
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/terrabrasilis/textures"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else next((ROOT / "build/moddev/artifacts").glob("minecraft-patched-*.jar"))

DAY = {"o": "#0d3324", "d": "#1b5e45", "m": "#2a8a63", "g": "#3cb07e", "l": "#7ee0b0", "h": "#c6f7de", "W": "#f2fff8",
       "v": "#2f9c8e"}
NIGHT = {"o": "#3a0a1e", "d": "#6e1238", "m": "#9c1f4c", "g": "#c42d5e", "l": "#e8708f", "h": "#ffc2d1", "W": "#fff2f5",
         "v": "#8e2a6a"}


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def paint(img, rows, palette, x0=0, y0=0):
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x0 + x, y0 + y] = hexc(palette[ch])
    return img


def vanilla(name):
    with zipfile.ZipFile(JAR) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


# ---------- gema: lapidação em almofada (cushion), mesa clara no alto ----------
GEM = [
    "................",
    "................",
    ".....oooooo.....",
    "....ohhllggo....",
    "...ohWhllggmo...",
    "..ohhhllggmmdo..",
    "..ohllggvgmmdo..",
    "..olllggggmmdo..",
    "..olggggvmmddo..",
    "..oggggmmmmddo..",
    "...ogmmmmmddo...",
    "....ommmdddo....",
    ".....oooooo.....",
    "................",
    "................",
    "................",
]

CHIP = ["hl.", "lgm", ".md"]


def ore(base):
    img = vanilla(base)
    for x, y in ((2, 2), (10, 3), (6, 8), (12, 11), (3, 12)):
        paint(img, CHIP, DAY, x, y)
    return img


def block(palette):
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
    return paint(Image.new("RGBA", (16, 16)), rows, palette)


# ---------- Semente do Curupira: semente marrom com broto verde e brilho de fogo (cabelo dele) ----------
SEED_P = {"o": "#2b1a0c", "d": "#5a3618", "m": "#8a5a2b", "l": "#b9854a", "h": "#e0b878", "g": "#3cb04a", "G": "#8be36a",
          "f": "#ff7a1a", "F": "#ffd04a"}
SEED = [
    "................",
    ".......F........",
    "......fFf.......",
    ".......f..gG....",
    ".......g.gG.....",
    "........gg......",
    "......oooo......",
    ".....ohhlmo.....",
    "....ohllmmdo....",
    "....olllmmdo....",
    "....olmmmddo....",
    "....ommmddo.....",
    ".....omddo......",
    "......ooo.......",
    "................",
    "................",
]

# ---------- Cesta de Oferenda: cesta trançada cheia de frutinhas, pão e frutinhas brilhantes ----------
BASKET_P = {"o": "#3b2410", "d": "#6b4420", "m": "#9a6a34", "l": "#c8954e", "h": "#e6b874",
     "r": "#a8142a", "R": "#e8303c", "s": "#ff9a9a",
     "y": "#e08a10", "Y": "#ffcf40", "t": "#fff0a0",
     "B": "#a85e1c", "b": "#d9963e", "c": "#f2c77a",
     "g": "#2f7a1e", "G": "#62b83a",
     "w": "#9fc4d0", "W": "#e8f6fa", "H": "#e89a10", "k": "#4a1e14"}
BASKET = [
    "................",
    "......oooo......",
    ".....o....o.....",
    "....o.gg...o....",
    "...o.gGGkkk.o...",
    "...kkrgGcbbbk...",
    "..ksRrscbbbbBkk.",
    ".krRrRrcbbbBkYtk",
    ".krsRrRBBBBkYyYk",
    ".oooooooooooooo.",
    ".ohlhlhlhlhlmdo.",
    ".odmdmdmdmdmddo.",
    "..olmlmlmlmldo..",
    "..odmdmdmdmddo..",
    "...oooooooooo...",
    "................",
]

# ---------- Pegada: pé pequeno de criança, dedos para o norte (topo da textura) ----------
FOOT_P = {"o": "#2f2214"}
FOOT = [
    "................",
    "......o.o.......",
    ".....o.o.o.o....",
    "................",
    "......oooo......",
    ".....oooooo.....",
    ".....oooooo.....",
    "......ooooo.....",
    "......oooo......",
    "......oooo......",
    "......ooooo.....",
    "......ooooo.....",
    ".......ooo......",
    "................",
    "................",
    "................",
]


def footprint():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint(img, FOOT, FOOT_P)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3]:
                px[x, y] = px[x, y][:3] + (170,)  # marca na terra, meio transparente
    return img


def root_block():
    img = vanilla("rooted_dirt")
    px = img.load()
    for x, y in ((3, 3), (4, 4), (5, 5), (10, 2), (11, 3), (9, 9), (10, 10), (11, 11), (4, 11), (5, 12)):
        px[x, y] = hexc("#e0a040")  # veios de raiz que brilham fraco
    return img


def save(img, rel):
    out = TEX / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print("escrito", out.relative_to(ROOT))


def main():
    save(paint(Image.new("RGBA", (16, 16)), GEM, DAY), "item/alexandrite_day.png")
    save(paint(Image.new("RGBA", (16, 16)), GEM, NIGHT), "item/alexandrite_night.png")
    save(block(DAY), "block/alexandrite_block.png")
    save(block(NIGHT), "block/alexandrite_block_night.png")
    save(ore("stone"), "block/alexandrite_ore.png")
    save(ore("deepslate"), "block/deepslate_alexandrite_ore.png")
    save(paint(Image.new("RGBA", (16, 16)), SEED, SEED_P), "item/curupira_seed.png")
    save(paint(Image.new("RGBA", (16, 16)), BASKET, BASKET_P), "item/offering_basket.png")
    save(footprint(), "block/curupira_footprint.png")
    save(root_block(), "block/curupira_root.png")


if __name__ == "__main__":
    main()
