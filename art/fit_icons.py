"""Recorta para 16x16 os ícones renderizados dos modelos 3D (pixel_art do Blockbench MCP).

Os renders vêm dos modelos models/item/<id>_in_hand.json (gerados por art/gen_tools_3d.py) abertos no Blockbench, com: view "back", size 24, pixels_per_unit 1,
style "outlined", outline "inner", inner_lines "none", palette "none", alpha_threshold 0.3.
Se o desenho couber, fica centralizado; se não, a cabeça (canto de cima/direita) é preservada
e o que sobra corta na ponta do cabo (canto de baixo/esquerda).

Uso: python3 art/fit_icons.py <pasta_dos_renders>
"""
import sys
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/terrabrasilis/textures/item"

for f in sorted(Path(sys.argv[1]).glob("*_back.png")):
    im = Image.open(f).convert("RGBA")
    x0, y0, x1, y1 = im.getbbox()
    w, h = x1 - x0, y1 - y0
    # canto de cima/direita do recorte 16x16
    right = x1 if w > 16 else x1 + (16 - w) // 2
    top = y0 if h > 16 else y0 - (16 - h + 1) // 2
    icon = im.crop((right - 16, top, right, top + 16))
    name = f.stem.removesuffix("_back")
    icon.save(OUT / f"{name}.png")
    print(name, f"{w}x{h}", "cortado" if w > 16 or h > 16 else "")
