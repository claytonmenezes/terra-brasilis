"""Gera o ícone do Saci na Garrafa: a garrafa de vidro com rolha e um Saci miniatura (gorro vermelho, olhos de brasa) dentro.

Uso: python3 art/gen_saci_bottle.py
Parte do glass_bottle vanilla (extraído do jar do Minecraft em build/moddev/artifacts) e desenha o Saci por cima.
- textures/item/saci_bottle.png  ícone 16x16
"""
import io
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/terrabrasilis/textures/item/saci_bottle.png"
JAR = ROOT / "build/moddev/artifacts/minecraft-patched-26.3.0.102.jar"

RED = ["#560714", "#9c111b", "#bf1b1e", "#dc3324", "#f0583a"]
SKIN = ["#341914", "#48231a", "#5d3020", "#743f27", "#8c5030"]
EYE = "#ff7a1a"
TOOTH = "#f2ecd8"
CORK = ["#a8763a", "#8a5a2b", "#6b4220"]  # rolha: luz → sombra


def rgba(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def main():
    with zipfile.ZipFile(JAR) as z:
        img = Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/glass_bottle.png"))).convert("RGBA")
    px = img.load()
    # Saci miniatura no bojo da garrafa: gorro vermelho, cabeça, corpo
    px_set = {
        (9, 8): RED[1],                                   # ponta do gorro caindo
        (8, 9): RED[3], (9, 9): RED[2], (10, 9): RED[1],
        (7, 10): RED[4], (8, 10): RED[3], (9, 10): RED[1],  # aba
        (7, 11): EYE, (8, 11): SKIN[3], (9, 11): EYE,       # olhos de brasa
        (7, 12): SKIN[2], (8, 12): TOOTH, (9, 12): SKIN[1],  # sorriso
        (7, 13): SKIN[1], (8, 13): SKIN[2], (9, 13): SKIN[0],
    }
    for (x, y), c in px_set.items():
        px[x, y] = rgba(c)
    # rolha na boca da garrafa (por cima do gargalo vanilla)
    for x, c in ((7, CORK[0]), (8, CORK[0]), (9, CORK[1])):
        px[x, 2] = rgba(c)
    for x, c in ((6, CORK[0]), (7, CORK[1]), (8, CORK[1]), (9, CORK[2]), (10, CORK[2])):
        px[x, 3] = rgba(c)
    img.save(OUT)
    print("ok", OUT)


if __name__ == "__main__":
    main()
