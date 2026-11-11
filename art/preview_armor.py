"""Prévia ortográfica (frente, costas e lado) da armadura gerada por art/gen_armor.py, sem precisar do Blockbench.

Uso: python3 art/preview_armor.py saida.png
"""
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_armor as ga  # noqa: E402

S = 12  # pixels de tela por unidade
tex = Image.open(ga.TEX).convert("RGBA")


def view(face, axis_h, flip_h, depth_sign):
    # axis_h: índice da coordenada horizontal (0=x, 2=z); depth: ordena do fundo para a frente
    W, H = 40 * S, 36 * S
    img = Image.new("RGBA", (W, H), (135, 168, 208, 255))
    items = []
    for _, _, cubes in ga.BONES:
        for name, o, s, inf, uv in cubes:
            lo = [o[i] - inf for i in range(3)]
            hi = [o[i] + s[i] + inf for i in range(3)]
            depth = (lo[2] if depth_sign < 0 else -hi[2]) if axis_h == 0 else (-hi[0] if depth_sign > 0 else lo[0])
            items.append((depth, name, lo, hi, s, uv))
    for depth, name, lo, hi, s, uv in sorted(items, key=lambda t: -t[0]):
        x, y, w, h = ga.box_faces(uv, s)[face]
        crop = tex.crop((x, y, x + w, y + h))
        if flip_h:
            crop = crop.transpose(Image.FLIP_LEFT_RIGHT)
        a, b = lo[axis_h], hi[axis_h]
        if flip_h:
            a, b = -b, -a
        left = int((a + 20) * S)
        top = int((34 - hi[1]) * S)
        size = (max(1, int((b - a) * S)), max(1, int((hi[1] - lo[1]) * S)))
        img.alpha_composite(crop.resize(size, Image.NEAREST), (left, top))
    return img


front = view("front", 0, True, -1)   # olhando de frente: o lado direito do jogador (x<0) fica à esquerda... espelha
back = view("back", 0, False, 1)
side = view("right", 2, False, 1)
out = Image.new("RGBA", (front.width * 3, front.height))
for i, im in enumerate((front, back, side)):
    out.paste(im, (i * front.width, 0))
out.save(sys.argv[1])
