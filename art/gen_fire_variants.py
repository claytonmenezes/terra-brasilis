"""Gera o visual de fogo do equipamento de aço de nióbio (Fatia 2) a partir do visual de nióbio.

Uso: python3 art/gen_fire_variants.py
Tudo que é anodizado (azul/violeta/roxo, e as gemas ciano) vira brasa/topázio, mantendo o desenho:
- paleta 3D das ferramentas: textures/item/niobium_steel_3d.png → niobium_steel_3d_fire.png
- modelos 3D na mão: models/item/<id>_in_hand.json → <id>_in_hand_fire.json (mesmos elementos, paleta de fogo)
- ícones: textures/item/<id>.png → <id>_fire.png (10 peças)
- armadura: textures/armor/niobium_steel_armor.png → niobium_steel_armor_fire.png
"""
import colorsys
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
A = ROOT / "src/main/resources/assets/terrabrasilis"
TOOLS = ["niobium_steel_sword", "niobium_steel_pickaxe", "niobium_steel_axe", "niobium_steel_shovel",
         "niobium_steel_hoe", "niobium_steel_machete"]
ARMOR = ["niobium_steel_helmet", "niobium_steel_chestplate", "niobium_steel_leggings", "niobium_steel_boots"]

# rampa de brasa/topázio, do mais claro ao mais escuro
EMBER = [(0.85, "#fff1a8"), (0.72, "#ffd23a"), (0.58, "#ff9a2a"), (0.44, "#ff7a1a"), (0.28, "#c2261a"), (0.0, "#6e1410")]


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def to_fire(rgba):
    r, g, b, a = rgba
    if a == 0:
        return rgba
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    if 190 / 360 <= h <= 300 / 360 and s >= 0.45 and v >= 0.4:
        for threshold, color in EMBER:
            if v > threshold:
                return hexc(color) + (a,)
    return rgba


def recolor(src: Path, dst: Path):
    img = Image.open(src).convert("RGBA")
    img.putdata([to_fire(p) for p in img.getdata()])
    img.save(dst)
    print("escrito", dst.relative_to(ROOT))


def main():
    recolor(A / "textures/item/niobium_steel_3d.png", A / "textures/item/niobium_steel_3d_fire.png")
    recolor(A / "textures/armor/niobium_steel_armor.png", A / "textures/armor/niobium_steel_armor_fire.png")
    for item in TOOLS + ARMOR:
        recolor(A / f"textures/item/{item}.png", A / f"textures/item/{item}_fire.png")
    for item in TOOLS:
        model = json.loads((A / f"models/item/{item}_in_hand.json").read_text())
        model["textures"] = {k: "terrabrasilis:item/niobium_steel_3d_fire" for k in model["textures"]}
        (A / f"models/item/{item}_in_hand_fire.json").write_text(json.dumps(model, indent=2))
        print("escrito", f"models/item/{item}_in_hand_fire.json")


if __name__ == "__main__":
    main()
