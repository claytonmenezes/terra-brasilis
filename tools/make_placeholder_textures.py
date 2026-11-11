#!/usr/bin/env python3
"""Gera texturas provisórias 16x16 (substituídas pela arte final via Blockbench).

Uso: python3 tools/make_placeholder_textures.py <saida.png> <cor_hex> <padrao> [cor_detalhe_hex]
Padrões: ore | deepslate_ore | ingot | raw | block | item | tool | armor_icon | armor_layer
Requer Pillow.
"""
import random
import sys

from PIL import Image


def hex_rgb(h: str) -> tuple:
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def shade(c: tuple, f: float) -> tuple:
    return tuple(max(0, min(255, int(v * f))) for v in c) + (255,)


def noise_fill(img, base, rng, lo=0.85, hi=1.1):
    for x in range(img.width):
        for y in range(img.height):
            img.putpixel((x, y), shade(base, rng.uniform(lo, hi)))


def main() -> None:
    out, color, pattern = sys.argv[1], hex_rgb(sys.argv[2]), sys.argv[3]
    detail = hex_rgb(sys.argv[4]) if len(sys.argv) > 4 else (75, 107, 214)
    rng = random.Random(out)
    size = (64, 32) if pattern == "armor_layer" else (16, 16)
    img = Image.new("RGBA", size, (0, 0, 0, 0))

    if pattern in ("ore", "deepslate_ore"):
        noise_fill(img, (125, 125, 125) if pattern == "ore" else (80, 80, 86), rng)
        for _ in range(7):
            x, y = rng.randrange(1, 14), rng.randrange(1, 14)
            for dx, dy in ((0, 0), (1, 0), (0, 1)):
                img.putpixel((x + dx, y + dy), shade(detail if rng.random() < 0.4 else color, rng.uniform(0.9, 1.2)))
    elif pattern == "block":
        noise_fill(img, color, rng, 0.92, 1.05)
        for i in range(16):
            for p in ((i, 0), (0, i)):
                img.putpixel(p, shade(color, 1.25))
            for p in ((i, 15), (15, i)):
                img.putpixel(p, shade(color, 0.7))
    elif pattern == "ingot":
        for x in range(2, 14):
            for y in range(6, 11):
                f = 1.25 if y == 6 else (0.7 if y == 10 else 1.0)
                img.putpixel((x, y), shade(color, f))
        for x in range(4, 9):
            img.putpixel((x, 7), shade(detail, 1.1))
    elif pattern == "raw":
        for x in range(3, 13):
            for y in range(3, 13):
                if (x - 8) ** 2 + (y - 8) ** 2 <= 22 + rng.randrange(-4, 4):
                    img.putpixel((x, y), shade(color, rng.uniform(0.75, 1.15)))
    elif pattern == "tool":
        for i in range(3, 13):
            img.putpixel((i, 15 - i), (110, 75, 40, 255))
        for x in range(8, 15):
            for y in range(1, 8):
                if abs((x - 11) - (4 - y)) <= 1:
                    img.putpixel((x, y), shade(color, 1.0 if x % 2 else 1.15))
        img.putpixel((11, 4), shade(detail, 1.0))
    elif pattern == "armor_icon":
        for x in range(3, 13):
            for y in range(3, 13):
                img.putpixel((x, y), shade(color, 1.1 if y < 6 else 0.95))
        for x in range(6, 10):
            img.putpixel((x, 8), shade(detail, 1.0))
    elif pattern == "armor_layer":
        noise_fill(img, color, rng, 0.85, 1.1)
        for x in range(0, 64, 4):
            img.putpixel((x, 20), shade(detail, 1.0))
    else:  # item genérico
        for x in range(4, 12):
            for y in range(4, 12):
                img.putpixel((x, y), shade(color, rng.uniform(0.9, 1.1)))

    img.save(out)


if __name__ == "__main__":
    main()
