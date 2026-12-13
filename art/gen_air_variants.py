"""Gera o visual do ar do equipamento de aço de nióbio (Fatia 7) a partir do visual de nióbio.

Uso: python3 art/gen_air_variants.py
Tudo que é anodizado (azul/violeta/roxo, e as gemas ciano) vira ciano claro de baixa saturação (opala, ar), alvo ~185°, mantendo o desenho:
- paleta 3D das ferramentas: textures/item/niobium_steel_3d.png → niobium_steel_3d_air.png
- modelos 3D na mão: models/item/<id>_in_hand.json → <id>_in_hand_air.json (mesmos elementos, paleta do ar)
- ícones: textures/item/<id>.png → <id>_air.png (10 peças)
- armadura: textures/armor/niobium_steel_armor.png → niobium_steel_armor_air.png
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

# rampa do ar/opala, do mais claro ao mais escuro (branco azulado → ciano claro → sombra fria); matiz ~185°, pouca saturação
TIDE = [(0.85, "#f2ffff"), (0.72, "#c9f2f4"), (0.58, "#9fdde2"), (0.44, "#74bcc6"), (0.28, "#4f8f9e"), (0.0, "#2a4f5c")]


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def to_air(rgba):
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
    img.putdata([to_air(p) for p in img.getdata()])
    img.save(dst)
    print("escrito", dst.relative_to(ROOT))


def main():
    recolor(A / "textures/item/niobium_steel_3d.png", A / "textures/item/niobium_steel_3d_air.png")
    recolor(A / "textures/armor/niobium_steel_armor.png", A / "textures/armor/niobium_steel_armor_air.png")
    for item in TOOLS + ARMOR:
        recolor(A / f"textures/item/{item}.png", A / f"textures/item/{item}_air.png")
    for item in TOOLS:
        model = json.loads((A / f"models/item/{item}_in_hand.json").read_text())
        model["textures"] = {k: "terrabrasilis:item/niobium_steel_3d_air" for k in model["textures"]}
        (A / f"models/item/{item}_in_hand_air.json").write_text(json.dumps(model, indent=2))
        print("escrito", f"models/item/{item}_in_hand_air.json")


if __name__ == "__main__":
    main()
