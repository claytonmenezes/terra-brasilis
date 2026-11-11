"""Gera a armadura 3D de aço de nióbio (GeckoLib): o .geo.json e a textura 64x64 pintada face a face.

Uso: python3 art/gen_armor.py [--preview saida.png]

Geometria no estilo vanilla (um cubo por parte, UV em "caixa" como uma skin), com os ossos do
GeckoLib. A textura é desenhada à mão por face: frisos anodizados que CONTORNAM as placas (com
sombra embaixo, para parecer gravado), juntas escuras entre as placas e viseira em forma de máscara.
Como o layout é de skin, a textura também pode ser editada à mão no Blockbench (modo Paint).

Letras dos desenhos:
  .  aço (granulado)        h  brilho        s  sombra        #  junta escura
  L  friso anodizado (azul -> roxo conforme a posição)          D  sombra do friso
  k  vazio da viseira (transparente: o rosto do jogador aparece)       g  gema          G  gema escura
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
GEO = ASSETS / "geckolib/models/armor/niobium_steel_armor.geo.json"
TEX = ASSETS / "textures/armor/niobium_steel_armor.png"

# ------------------------------------------------------------------ geometria
# (osso, pivô, [(origem, tamanho, inflate, uv)]) — coordenadas Bedrock (lado direito = x negativo)
BONES = [
    ("armorHead", [0, 24, 0], [("elmo", [-4, 24, -4], [8, 8, 8], 1.0, [0, 0])]),
    ("armorBody", [0, 24, 0], [("peito", [-4, 12, -2], [8, 12, 4], 1.01, [16, 16])]),
    ("armorRightArm", [-5, 22, 0], [("braco_d", [-8, 12, -2], [4, 12, 4], 1.0, [40, 16]),
                                    ("ombreira_d", [-9, 21, -3], [6, 4, 6], 0.6, [32, 0])]),
    ("armorLeftArm", [5, 22, 0], [("braco_e", [4, 12, -2], [4, 12, 4], 1.0, [0, 32]),
                                  ("ombreira_e", [3, 21, -3], [6, 4, 6], 0.6, [32, 32])]),
    ("armorRightLeg", [-1.9, 12, 0], [("perna_d", [-3.9, 3, -2], [4, 9, 4], 0.5, [0, 16])]),
    ("armorLeftLeg", [1.9, 12, 0], [("perna_e", [-0.1, 3, -2], [4, 9, 4], 0.5, [16, 32])]),
    ("armorRightBoot", [-1.9, 12, 0], [("bota_d", [-3.9, 0, -2], [4, 5, 4], 1.0, [0, 48])]),
    ("armorLeftBoot", [1.9, 12, 0], [("bota_e", [-0.1, 0, -2], [4, 5, 4], 1.0, [16, 48])]),
]

TEX_W, TEX_H = 128, 64

# Peças em relevo (osso, nome, origem, tamanho, inflate, estilo). Tamanhos inteiros (UV em caixa).
# Peças do lado direito (x negativo) ganham o espelho no lado esquerdo automaticamente.
_DETALHES_D = [
    ("armorRightArm", "ombreira2", [-10, 19.5, -3.5], [6, 2, 7], -0.1, "placa"),
    ("armorRightArm", "gema_ombro", [-10.6, 22, -1], [1, 2, 2], -0.1, "gema"),
    ("armorRightArm", "crista_ombro", [-8, 25.2, -1], [3, 1, 2], 0, "anod"),
    ("armorRightArm", "bracadeira", [-9, 12, -3], [6, 2, 6], 0.25, "faixa"),
    ("armorRightLeg", "joelheira", [-3.4, 6, -3.2], [3, 3, 1], -0.1, "rebite"),
    ("armorRightBoot", "biqueira", [-4.4, -1, -3.8], [5, 2, 1], 0, "placa"),
    ("armorRightBoot", "punho_bota", [-4.9, 5.3, -3.2], [6, 1, 6], 0.15, "anod"),
]
_ESPELHO = {"armorRightArm": "armorLeftArm", "armorRightLeg": "armorLeftLeg", "armorRightBoot": "armorLeftBoot"}
DETALHES = [
    ("armorHead", "crista", [-1, 32.8, -5], [2, 1, 10], 0, "anod"),
    ("armorHead", "sobrancelha", [-4.5, 28, -5.6], [9, 1, 1], -0.1, "placa"),
    ("armorBody", "gola", [-4, 23.4, -3.5], [8, 1, 7], 0, "placa"),
    ("armorBody", "peitoral", [-3, 16, -3.6], [6, 6, 1], -0.1, "rebite"),
    ("armorBody", "cinto", [-5, 11, -3.5], [10, 2, 7], 0.05, "couro"),
    ("armorBody", "fivela", [-1, 11, -4], [2, 2, 1], -0.1, "gema"),
]
for bone, name, o, size, inf, style in _DETALHES_D:
    DETALHES.append((bone, name + "_d", o, size, inf, style))
    DETALHES.append((_ESPELHO[bone], name + "_e", [-(o[0] + size[0]), o[1], o[2]], size, inf, style))


def _pack():
    """Empacota o UV em caixa das peças em relevo na metade direita da textura (prateleiras)."""
    out, x, y, shelf = [], 64, 0, 0
    for bone, name, o, size, inf, style in DETALHES:
        w, h, d = size
        need_w, need_h = 2 * (w + d), d + h
        if x + need_w > TEX_W:
            x, y, shelf = 64, y + shelf, 0
        out.append((bone, name, o, size, inf, [x, y], style))
        x += need_w
        shelf = max(shelf, need_h)
    assert y + shelf <= TEX_H, "peças em relevo não cabem na textura"
    return out


DETALHES_UV = _pack()


def all_cubes():
    """(osso, nome, origem, tamanho, inflate, uv, estilo) de todos os cubos."""
    for bone, _, cubes in BONES:
        for name, o, size, inf, uv in cubes:
            yield bone, name, o, size, inf, uv, None
    yield from DETALHES_UV


def write_geo():
    bones = []
    for name, pivot, cubes in BONES:
        bones.append({
            "name": name,
            "pivot": pivot,
            "cubes": [{"origin": o, "size": sz, "inflate": inf, "uv": uv}
                      for b, _, o, sz, inf, uv, _ in all_cubes() if b == name],
        })
    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {"identifier": "geometry.niobium_steel_armor", "texture_width": TEX_W,
                            "texture_height": TEX_H, "visible_bounds_width": 3, "visible_bounds_height": 3.5,
                            "visible_bounds_offset": [0, 1.25, 0]},
            "bones": bones,
        }],
    }
    GEO.write_text(json.dumps(geo, indent=2))


def box_faces(uv, size):
    """Retângulos do UV em caixa (como skin): face -> (x, y, w, h)."""
    u, v = uv
    w, h, d = size
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }


# ------------------------------------------------------------------ desenhos por face
# Lados ("side"): desenhados com a FRENTE à direita da imagem (face "right" do UV);
# na face "left" o desenho é espelhado automaticamente.
D = {
    "elmo": {
        "front": ["#hhLLhh#",
                  "L.#LL#.L",
                  "DL.LL.LD",
                  "LkkkkkkL",
                  "LkkkkkkL",
                  "DLkkkkLD",
                  ".DLkkLD.",
                  "s.DLLD.s"],
        "top": ["h..LL..h",
"...LL...",
"...LL...",
"...LL...",
"...LL...",
"...LL...",
"...LL...",
"h..LL..h"],
        "side": ["hhhhhhhh",
                 "#......L",
                 "#.....LD",
                 "#....LD.",
                 "#...LD..",
                 "#LLLD...",
                 "#D......",
                 "ssssssss"],
        "back": ["h..LL..h",
"...LL...",
"#..LL..#",
"...DD...",
"########",
"........",
"........",
"ssssssss"],
    },
    "peito": {
        "front": ["hh#LL#hh",
"..#LL#..",
"L..LL..L",
"DL....LD",
".DL..LD.",
"#.DLLD.#",
"#..DD..#",
"........",
"#......#",
"........",
"LLLggLLL",
"DDDGGDDD"],
        "back": ["hhhhhhhh",
"........",
"LL....LL",
"DDL..LDD",
"..DLLD..",
"...DD...",
"########",
"........",
"........",
"#......#",
"LLLLLLLL",
"DDDDDDDD"],
        "side": ["hhhh",
"....",
"....",
"LLLL",
"DDDD",
"#...",
"....",
"....",
"....",
"....",
"LLLL",
"DDDD"],
    },
    "braco": {
        "front": ["hhhh",
"....",
"....",
"LLLL",
"DDDD",
"....",
".#..",
"....",
"....",
"LLLL",
"DDDD",
"ssss"],
    },
    "ombreira": {
        "side": ["#LLLL#", "L.gg.L", "L.GG.L", "DLLLLD"],
        "front": ["hhhhhh", "L....L", "DL..LD", "#DDDD#"],
        "top": ["#hhhh#", "h....h", "h.LL.h", "h.LL.h", "h....h", "#hhhh#"],
    },
    "perna": {
        "front": ["hhhh",
"....",
"#..#",
".LL.",
"LhhL",
"DLLD",
"#..#",
"....",
"ssss"],
        "side": ["hhhh",
"....",
"..#.",
"....",
"...L",
"..LD",
".#..",
"....",
"ssss"],
    },
    "bota": {
        "front": ["LLLL",
"DDDD",
"....",
"hhhh",
"ssss"],
        "side": ["LLLL",
"DDDD",
"...#",
"hhhh",
"ssss"],
    },
}

ACO = {".": None, "C": "#5a3a22", "c": "#3f2817", "h": "#e6e9ee", "s": "#7a808c", "#": "#5e6470", "k": "#111216", "D": "#7d7896",
       "g": "#7fd0ff", "G": "#2f6fe0"}
ACO_GRAO = ["#b9bec8", "#b9bec8", "#b9bec8", "#c9cdd5", "#a3a9b4", "#d6dae1", "#959ba7"]
ANOD = ["#3f6fd8", "#4a5ed0", "#5e4cc8", "#7040bc", "#7f3fb8"]


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def pattern_for(part, face):
    d = D[part]
    if face in d:
        return d[face], False
    if face in ("right", "left") and "side" in d:
        return d["side"], face == "left"
    if face == "back" and "front" in d and part in ("braco", "perna", "bota"):
        return d["front"], True
    if face in ("right", "left", "back") and "front" in d and part in ("braco",):
        return d["front"], face == "left"
    return None, False


def paint(img, rect, rows, mirror, rnd, face):
    x0, y0, w, h = rect
    px = img.load()
    for y in range(h):
        for x in range(w):
            ch = "."
            if rows:
                ry = min(len(rows) - 1, y * len(rows) // h)
                rx = min(len(rows[0]) - 1, x * len(rows[0]) // w)
                if mirror:
                    rx = len(rows[0]) - 1 - rx
                ch = rows[ry][rx]
            if face == "bottom":
                ch = "s"
            if ch == "L":
                t = (x + y) / max(1, w + h - 2)
                c = ANOD[min(len(ANOD) - 1, int(t * len(ANOD)))]
                if rnd.random() < 0.06:
                    c = "#7fb8ff"  # brilho
            elif ch == ".":
                # granulado em pares (estilo vanilla)
                c = ACO_GRAO[rnd.randrange(len(ACO_GRAO))] if x % 2 == 0 else None
                if c is None:
                    c = px[x0 + x - 1, y0 + y] if x > 0 else ACO_GRAO[0]
                    if isinstance(c, tuple):
                        px[x0 + x, y0 + y] = c if rnd.random() < 0.6 else hexc(ACO_GRAO[0])
                        continue
            else:
                c = (0, 0, 0, 0) if ch == "k" else ACO[ch]  # viseira vazada: mostra o rosto
            px[x0 + x, y0 + y] = hexc(c) if isinstance(c, str) else c


def detail_rows(style, face, w, h):
    """Desenho de uma face de peça em relevo, conforme o estilo."""
    if style == "anod":
        return [("L" * w) for _ in range(h - 1)] + ["D" * w] if h > 1 else ["L" * w]
    if style == "gema":
        return ["g" * w] * max(1, h - 1) + ["G" * w] if h > 1 else ["g" * w]
    if style == "couro":
        return ["c" * w if y % 2 else "C" * w for y in range(h)]
    if face in ("top", "bottom"):
        return ["h" * w] * h if face == "top" else ["s" * w] * h
    if style == "faixa":
        return ["L" * w] + ["." * w] * max(0, h - 2) + ["D" * w] if h >= 2 else ["L" * w]
    if style == "rebite" and face == "front":
        rows = []
        for y in range(h):
            row = ""
            for x in range(w):
                borda = x in (0, w - 1) or y in (0, h - 1)
                centro = abs(x - (w - 1) / 2) < 0.6 and abs(y - (h - 1) / 2) < 0.6
                row += "g" if centro else ("L" if borda and y < h - 1 else "D" if borda else ".")
            rows.append(row)
        return rows
    # placa: brilho em cima, sombra embaixo
    return ["h" * w] + ["." * w] * max(0, h - 2) + ["s" * w] if h >= 2 else ["h" * w]


def write_texture():
    img = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
    rnd = random.Random(42)
    for bone, name, o, size, inf, uv, style in DETALHES_UV:
        for face, rect in box_faces(uv, size).items():
            paint(img, rect, detail_rows(style, face, rect[2], rect[3]), False, rnd, face if style is None else None)
    for _, _, cubes in BONES:
        for name, _, size, _, uv in cubes:
            part = name.split("_")[0]
            for face, rect in box_faces(uv, size).items():
                rows, mirror = pattern_for(part, face)
                if part == "elmo" and face == "left":
                    rows, mirror = D["elmo"]["side"], True
                paint(img, rect, rows, mirror, rnd, face)
    img.save(TEX)
    return img


def check_overlaps():
    used = {}
    for _, name, _, size, _, uv, _ in all_cubes():
        if True:
            for face, (x, y, w, h) in box_faces(uv, size).items():
                assert x + w <= TEX_W and y + h <= TEX_H, f"{name}/{face} sai da textura"
                for yy in range(y, y + h):
                    for xx in range(x, x + w):
                        assert (xx, yy) not in used, f"{name}/{face} sobrepõe {used[(xx, yy)]}"
                        used[(xx, yy)] = f"{name}/{face}"


if __name__ == "__main__":
    check_overlaps()
    write_geo()
    img = write_texture()
    print("escrito", GEO.relative_to(ROOT), TEX.relative_to(ROOT))
    if "--preview" in sys.argv:
        img.resize((TEX_W * 8, TEX_H * 8), Image.NEAREST).save(sys.argv[sys.argv.index("--preview") + 1])
