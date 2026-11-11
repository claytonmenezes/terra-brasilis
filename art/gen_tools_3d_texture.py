"""Textura-paleta (16x16) compartilhada pelas ferramentas 3D: cada bloco 4x4 é uma amostra usada pelas faces do modelo.

Linha 0: lâmina (degradê costas->gume) | aço médio | aço escuro | gume brilhante
Linha 1: madeira | cordão | anodizado azul->roxo | madeira escura
"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/terrabrasilis/textures/item/niobium_steel_3d.png"


def h(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


img = Image.new("RGBA", (16, 16), h("#62708c"))
px = img.load()
sw = {
    (0, 0): [["#62708c", "#8696b2", "#a6b4cc", "#c4d0e6"]] * 4,  # degradê por coluna
    (1, 0): [["#62708c", "#6a7894", "#62708c", "#5c6a86"]] * 4,
    (2, 0): [["#465068"] * 4] * 4,
    (3, 0): [["#dfe8f6", "#c4d0e6", "#dfe8f6", "#c4d0e6"]] * 4,
    (0, 1): [["#5e4322", "#86622f", "#5e4322", "#6e5028"]] * 4,
    (1, 1): [["#8c2f1f"] * 4, ["#b8472c"] * 4, ["#8c2f1f"] * 4, ["#5a1e14"] * 4],
    (2, 1): [["#3f6fd8", "#5f5ae0", "#8a4fd0", "#c27ae6"]] * 4,
    (3, 1): [["#3a2a14"] * 4] * 4,
}
for (bx, by), rows in sw.items():
    for y in range(4):
        for x in range(4):
            px[bx * 4 + x, by * 4 + y] = h(rows[y][x])
img.save(OUT)
print("escrito", OUT.name)
