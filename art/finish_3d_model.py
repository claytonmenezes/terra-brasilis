"""Pós-processa um modelo exportado do Blockbench (java_block) para uso na mão:
textura da paleta 3D compartilhada, partícula e as transformações de mão do vanilla (item/handheld).

Uso: python3 art/finish_3d_model.py src/main/resources/assets/terrabrasilis/models/item/<id>_in_hand.json
"""
import json
import sys

HANDHELD = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}

for f in sys.argv[1:]:
    d = json.load(open(f))
    d["textures"] = {"0": "terrabrasilis:item/niobium_steel_3d", "particle": "terrabrasilis:item/niobium_steel_3d"}
    d["display"] = HANDHELD
    json.dump(d, open(f, "w"), indent=2)
    print("ok", f)
