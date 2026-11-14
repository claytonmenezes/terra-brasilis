"""Gera o visual de água do equipamento de aço de nióbio (Fatia 4) a partir do visual de nióbio.

Uso: python3 art/gen_water_variants.py
Tudo que é anodizado (azul/violeta/roxo, e as gemas ciano) vira turquesa/verde-água (turmalina Paraíba), mantendo o desenho:
- paleta 3D das ferramentas: textures/item/niobium_steel_3d.png → niobium_steel_3d_water.png
- modelos 3D na mão: models/item/<id>_in_hand.json → <id>_in_hand_water.json (mesmos elementos, paleta de água)
- ícones: textures/item/<id>.png → <id>_water.png (10 peças)
- armadura: textures/armor/niobium_steel_armor.png → niobium_steel_armor_water.png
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

# rampa de água/turmalina, do mais claro ao mais escuro
TIDE = [(0.85, "#e6ffff"), (0.72, "#7ff7ff"), (0.58, "#1fd6e0"), (0.44, "#12a8b8"), (0.28, "#19b38a"), (0.0, "#0b4f5e")]


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def to_water(rgba):
    r, g, b, a = rgba
    if a == 0:
        return rgba
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    if 190 / 360 <= h <= 300 / 360 and s >= 0.45 and v >= 0.4:
        for threshold, color in TIDE:
            if v > threshold:
                return hexc(color) + (a,)
    return rgba


def recolor(src: Path, dst: Path):
    img = Image.open(src).convert("RGBA")
    img.putdata([to_water(p) for p in img.getdata()])
    img.save(dst)
    print("escrito", dst.relative_to(ROOT))


def main():
    recolor(A / "textures/item/niobium_steel_3d.png", A / "textures/item/niobium_steel_3d_water.png")
    recolor(A / "textures/armor/niobium_steel_armor.png", A / "textures/armor/niobium_steel_armor_water.png")
    for item in TOOLS + ARMOR:
        recolor(A / f"textures/item/{item}.png", A / f"textures/item/{item}_water.png")
    for item in TOOLS:
        model = json.loads((A / f"models/item/{item}_in_hand.json").read_text())
        model["textures"] = {k: "terrabrasilis:item/niobium_steel_3d_water" for k in model["textures"]}
        (A / f"models/item/{item}_in_hand_water.json").write_text(json.dumps(model, indent=2))
        print("escrito", f"models/item/{item}_in_hand_water.json")


if __name__ == "__main__":
    main()
