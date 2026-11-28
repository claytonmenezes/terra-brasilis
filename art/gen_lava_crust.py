"""Gera as texturas 16x16 da Crosta de Lava (Fatia 4, botas de água): lava_crust_0..3.

Uso: python3 art/gen_lava_crust.py [caminho/minecraft-patched.jar]
Base: o basalto liso do jogo escurecido (rocha recém-resfriada); por cima, rachaduras de lava que crescem
estágio a estágio — o estágio 3 está quase derretendo de volta.
"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/terrabrasilis/textures/block"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else next((ROOT / "build/moddev/artifacts").glob("minecraft-patched-*.jar"))

GLOW = [(255, 236, 140), (255, 170, 40), (226, 92, 18), (150, 44, 14)]  # miolo → borda da rachadura


def vanilla(name):
    with zipfile.ZipFile(JAR) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


def base():
    img = vanilla("smooth_basalt").crop((0, 0, 16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            # mais escura e puxando para o vermelho (ainda quente)
            px[x, y] = (int(r * 0.55 + 10), int(g * 0.45), int(b * 0.45), 255)
    return img


def crack_paths(rng, n):
    """Rachaduras: caminhadas aleatórias que dão a volta na borda (a textura emenda lado a lado)."""
    paths = []
    for _ in range(n):
        x, y = rng.randrange(16), rng.randrange(16)
        dx, dy = rng.choice([(1, 0), (0, 1), (1, 1), (1, -1)])
        path = []
        for _ in range(rng.randint(5, 9)):
            path.append((x % 16, y % 16))
            if rng.random() < 0.35:
                dx, dy = rng.choice([(1, 0), (0, 1), (1, 1), (1, -1), (-1, 1)])
            x, y = x + dx, y + dy
        paths.append(path)
    return paths


def main():
    rng = random.Random(20261128)
    paths = crack_paths(rng, 9)
    # estágio k usa as primeiras 2+2k rachaduras, cada vez mais quentes
    for age in range(4):
        img = base()
        px = img.load()
        heat = [GLOW[3], GLOW[2]] if age == 0 else [GLOW[2], GLOW[1]] if age < 3 else [GLOW[1], GLOW[0]]
        for i, path in enumerate(paths[:2 + 2 * age]):
            for j, (x, y) in enumerate(path):
                core = 0 < j < len(path) - 1
                px[x, y] = heat[1] if core else heat[0]
        TEX.mkdir(parents=True, exist_ok=True)
        img.save(TEX / f"lava_crust_{age}.png")
        print("ok", TEX / f"lava_crust_{age}.png")


if __name__ == "__main__":
    main()
