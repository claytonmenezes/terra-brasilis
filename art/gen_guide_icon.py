"""Ícone do Almanaque de Terra Brasilis (guia do GuideME): livro verde-mata com cantoneiras de nióbio e uma pena.

Uso: python3 art/gen_guide_icon.py  ->  textures/item/guide.png
"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/terrabrasilis/textures/item/guide.png"
PAL = {
    "o": "#10240f", "G": "#2f7a34", "g": "#226028", "d": "#17461d", "h": "#58a84a",   # capa
    "p": "#e9e2c8", "q": "#c2b894",                                                    # páginas
    "n": "#aab6ce", "N": "#62708c", "a": "#5f5ae0",                                    # nióbio e anodizado
    "y": "#f2c94c", "Y": "#b8862b",                                                    # fecho dourado
    "w": "#f4f4ee", "W": "#b9c2c9", "k": "#3a3f48",                                    # pena
}
ROWS = [
    "................",
    "..oooooooooo....",
    ".onGGGGGGGGnow..",
    ".oNhGGGGGGgNowk.",
    ".oGhGGwGGGgdoWk.",
    ".oGGGwWkGGgdowk.",
    ".oGGwWkGGGgdoWk.",
    ".oGGWkyyGGgdok..",
    ".oGGkGyYGGgdo...",
    ".oGGGGGGGGgdo...",
    ".oGgaaaaaagdo...",
    ".oNggggggggNo...",
    ".onddddddddno...",
    ".opppppppppqo...",
    "..oooooooooo....",
    "................",
]
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
px = img.load()
for y, row in enumerate(ROWS):
    assert len(row) == 16, (y, len(row))
    for x, ch in enumerate(row):
        if ch != ".":
            h = PAL[ch]
            px[x, y] = tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
img.save(OUT)
print("escrito", OUT.name)
