"""Gera o modelo 3D do item Gorro do Saci a partir do gorro do próprio modelo do Saci (art/saci.bbmodel).

A cabeça do Saci tem 8x8 px, igual à do jogador. Num item usado na cabeça (contexto HEAD), um bloco de 16
unidades cobre a cabeça + 1 px de cada lado; então cada px da cabeça vale 1,6 unidade:  B = (p + 1) * 1,6.
Assim o gorro fica no jogador exatamente como fica no Saci. A textura é a do Saci (cópia em textures/item).

Uso: python3 art/gen_saci_hat_model.py
"""
import base64
import io
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BBMODEL = ROOT / "art/saci.bbmodel"
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
OUT_MODEL = ASSETS / "models/item/saci_hat_in_hand.json"
OUT_TEX = ASSETS / "textures/item/saci_hat_3d.png"

HEAD_FROM = (-4, 22, -4)  # canto da cabeça do Saci no modelo


def to_block(p, axis):
    return round((p - HEAD_FROM[axis] + 1) * 1.6, 4)


def main():
    bb = json.loads(BBMODEL.read_text())
    tex_w, tex_h = bb["resolution"]["width"], bb["resolution"]["height"]

    # cubos dentro do osso "hat" (inclui "hat_tip")
    names = {g["uuid"]: g["name"] for g in bb["groups"]}
    hat = next(g for g in _walk(bb["outliner"]) if names.get(g["uuid"]) == "hat")
    hat_cubes = set(_cube_ids(hat))
    elements = []
    for e in bb["elements"]:
        if e["uuid"] not in hat_cubes:
            continue
        faces = {}
        for d, f in e["faces"].items():
            u = f["uv"]
            faces[d] = {"uv": [round(u[0] * 16 / tex_w, 4), round(u[1] * 16 / tex_h, 4),
                               round(u[2] * 16 / tex_w, 4), round(u[3] * 16 / tex_h, 4)], "texture": "#0"}
        elements.append({
            "name": e["name"],
            "from": [to_block(e["from"][i], i) for i in range(3)],
            "to": [to_block(e["to"][i], i) for i in range(3)],
            "faces": faces,
        })

    model = {
        "texture_size": [16, 16],
        "textures": {"0": "terrabrasilis:item/saci_hat_3d", "particle": "terrabrasilis:item/saci_hat_3d"},
        "elements": elements,
        "display": {
            "head": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
            "thirdperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 1, 0.5], "scale": [0.3, 0.3, 0.3]},
            "thirdperson_lefthand": {"rotation": [0, 45, 0], "translation": [0, 1, 0.5], "scale": [0.3, 0.3, 0.3]},
            "firstperson_righthand": {"rotation": [0, -30, 0], "translation": [1, 2, 0], "scale": [0.25, 0.25, 0.25]},
            "firstperson_lefthand": {"rotation": [0, -30, 0], "translation": [1, 2, 0], "scale": [0.25, 0.25, 0.25]},
        },
    }
    OUT_MODEL.write_text(json.dumps(model, indent=2))

    src = bb["textures"][0]["source"]
    OUT_TEX.write_bytes(base64.b64decode(src.split(",", 1)[1]))
    print(f"{len(elements)} peças → {OUT_MODEL.relative_to(ROOT)}; textura → {OUT_TEX.relative_to(ROOT)}")


def _walk(nodes):
    for n in nodes:
        if isinstance(n, dict):
            yield n
            yield from _walk(n.get("children", []))


def _cube_ids(group):
    for c in group.get("children", []):
        if isinstance(c, str):
            yield c
        else:
            yield from _cube_ids(c)


if __name__ == "__main__":
    main()
