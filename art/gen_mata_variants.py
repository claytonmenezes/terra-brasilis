"""Gera o visual da mata do equipamento de aço de nióbio (Fatia 6) a partir do visual de nióbio.

Uso: python3 art/gen_mata_variants.py
Tudo que é anodizado (azul/violeta/roxo, e as gemas ciano) vira verde-folha (alexandrita de dia, mata), mantendo o desenho:
- paleta 3D das ferramentas: textures/item/niobium_steel_3d.png → niobium_steel_3d_mata.png
- modelos 3D na mão: models/item/<id>_in_hand.json → <id>_in_hand_mata.json (mesmos elementos, paleta de água)
- ícones: textures/item/<id>.png → <id>_mata.png (10 peças)
- armadura: textures/armor/niobium_steel_armor.png → niobium_steel_armor_mata.png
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

# rampa da mata/alexandrita, do mais claro ao mais escuro (folha nova → musgo → sombra da mata)
TIDE = [(0.85, "#e8ffcf"), (0.72, "#a6e36a"), (0.58, "#5fbf3a"), (0.44, "#3a9a2e"), (0.28, "#2c7a3a"), (0.0, "#173d1f")]


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def to_mata(rgba):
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
    img.putdata([to_mata(p) for p in img.getdata()])
    img.save(dst)
    print("escrito", dst.relative_to(ROOT))


def main():
    recolor(A / "textures/item/niobium_steel_3d.png", A / "textures/item/niobium_steel_3d_mata.png")
    recolor(A / "textures/armor/niobium_steel_armor.png", A / "textures/armor/niobium_steel_armor_mata.png")
    for item in TOOLS + ARMOR:
        recolor(A / f"textures/item/{item}.png", A / f"textures/item/{item}_mata.png")
    for item in TOOLS:
        model = json.loads((A / f"models/item/{item}_in_hand.json").read_text())
        model["textures"] = {k: "terrabrasilis:item/niobium_steel_3d_mata" for k in model["textures"]}
        (A / f"models/item/{item}_in_hand_mata.json").write_text(json.dumps(model, indent=2))
        print("escrito", f"models/item/{item}_in_hand_mata.json")


if __name__ == "__main__":
    main()
