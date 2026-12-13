"""Gera o ícone provisório do Fumo de Corda: rolo de fumo trançado, marrom escuro.

Uso: python3 art/gen_rope_tobacco.py
- textures/item/rope_tobacco.png  ícone 16x16
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/terrabrasilis/textures/item/rope_tobacco.png"

# luz → sombra
BROWN = ["#7a5a34", "#5f4326", "#46301a", "#2f1f10"]
CORD = "#c9b58a"


def rgba(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def main():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    # espiral achatada de 3 voltas: cada volta é uma elipse; o torcido vem do tom alternado por coluna
    rings = [(8, 8, 6, 5), (8, 8, 4, 3), (8, 8, 2, 1)]
    for cx, cy, rx, ry in rings:
        for y in range(16):
            for x in range(16):
                d = ((x - cx + 0.5) / rx) ** 2 + ((y - cy + 0.5) / ry) ** 2
                if 0.55 <= d <= 1.25:
                    shade = (x + y) % 2 + (1 if y > cy else 0)
                    px[x, y] = rgba(BROWN[min(shade, 3)])
    for x in range(7, 10):  # barbante amarrando o rolo
        px[x, 8] = rgba(CORD)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT)


if __name__ == "__main__":
    main()
