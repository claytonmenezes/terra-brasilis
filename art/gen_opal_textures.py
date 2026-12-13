"""Gera as texturas da Opala (Fatia 7) e dos itens da Matinta.

Uso: python3 art/gen_opal_textures.py [caminho/minecraft-patched.jar]
A opala é leitosa com jogo de cores: as lascas coloridas mudam de matiz num laço de 8 quadros (faixa vertical 16x128
+ .png.mcmeta com interpolação). Vale para a gema, o bloco e as manchas dos dois minérios (pedra/ardósia do jogo).
Também: Pena da Matinta (preta com brilho azulado), o ovo gerador (o rosto da velha sobre penas) e o Fumo de Corda.
"""
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/terrabrasilis/textures"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else next((ROOT / "build/moddev/artifacts").glob("minecraft-patched-*.jar"))
FRAMES = 8

# base leitosa (contorno azulado, sombra lilás) e as oito cores do jogo de cores
MILK = {"o": "#4d5f78", "d": "#93a6c4", "m": "#c9d8ea", "l": "#e6f0f7", "W": "#ffffff"}
FIRE = ["#35e89a", "#2fd0f0", "#4a86ff", "#a866ff", "#ff5cb0", "#ff8a3c", "#ffd640", "#96f060"]


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def vanilla(name):
    with zipfile.ZipFile(JAR) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


def animated(rows, base=None, x0=0, y0=0, strip=None):
    """Pinta `rows` em cada quadro da faixa. Letras de MILK são fixas; dígitos 0-7 são lascas de cor, cuja fase é o
    dígito; maiúsculas A-H são lascas mais apagadas (misturadas ao leite)."""
    strip = strip or Image.new("RGBA", (16, 16 * FRAMES))
    px = strip.load()
    for f in range(FRAMES):
        if base is not None and x0 == 0 and y0 == 0:
            strip.paste(base, (0, 16 * f))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == ".":
                    continue
                if ch in MILK:
                    c = rgb(MILK[ch])
                elif ch.isdigit():
                    c = mix(rgb(FIRE[(int(ch) + f) % FRAMES]), rgb(MILK["l"]), 0.15)
                else:
                    c = mix(rgb(FIRE[(ord(ch) - 65 + f) % FRAMES]), rgb(MILK["m"]), 0.55)
                px[x0 + x, 16 * f + y0 + y] = c + (255,)
    return strip


def save(strip, rel):
    path = TEX / rel
    strip.save(path)
    Path(str(path) + ".mcmeta").write_text(json.dumps({"animation": {"frametime": 8, "interpolate": True}}, indent=2) + "\n")
    print("escrito", rel)


# ---------- gema: cabochão oval, brilho no alto à esquerda, lascas de cor por dentro ----------
GEM = [
    "................",
    "................",
    ".....oooooo.....",
    "...oolWWlllmoo..",
    "..olWWl1llAmmdo.",
    ".olWll22lmm5mddo",
    ".olllB2lm55mEddo",
    ".ollm0lmmC5mmddo",
    ".olm00mm3mm6mddo",
    ".odmDmm33mG66do.",
    "..odmm4m3mm6do..",
    "...oddm44mFdo...",
    ".....ooddddo....",
    ".......oooo.....",
    "................",
    "................",
]

# ---------- bloco: placa leitosa polida com veios de cor ----------
BLOCK = [
    "llllllllllllllld",
    "lWWlmmmm1mmmmmmd",
    "lWlmmA11mmmmE5md",
    "llmm111mmmmm55md",
    "lmmB1mmmmmm555md",
    "lmmmmmmmm2mm5Fmd",
    "lmmmmmmC22mmmmmd",
    "lmm7mmm222mmmmmd",
    "lm77mmmm2Dmmm3md",
    "lm7Hmmmmmmmm33md",
    "lmmmmmm6mmmG3mmd",
    "lmmmmm66mmmmmmmd",
    "lmmmE666mmmm0mmd",
    "lmmmmm6mmmm00Amd",
    "lmmmmmmmmmmmmmdd",
    "dddddddddddddddd",
]

# ---------- minério: lascas leitosas com um ponto de cor cada ----------
CHIP_A = [".lW.", "l1md", "lmAd", ".ddo"]
CHIP_B = ["lW..", "lm3.", ".C3d", "..do"]
CHIP_C = [".lW.", "lm5d", "lE5d", ".ddo"]
CHIP_D = ["lW..", "l7m.", ".mGd", "..do"]


def ore(base):
    strip = animated([], vanilla(base))
    for chip, x, y in ((CHIP_A, 1, 1), (CHIP_C, 10, 2), (CHIP_B, 6, 6), (CHIP_D, 12, 9), (CHIP_B, 2, 10), (CHIP_A, 7, 12)):
        animated(chip, x0=x, y0=y, strip=strip)
    return strip


def still(rows, palette):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = rgb(palette[ch]) + (255,)
    return img


# ---------- Pena da Matinta: pena preta de ponta para cima, brilho azulado, haste clara ----------
FEATHER_P = {"o": "#07080d", "d": "#151825", "m": "#232a40", "b": "#34508c", "B": "#5f8ee0", "s": "#b9c6d8", "S": "#e9eef5"}
FEATHER = [
    "................",
    "...........ooo..",
    ".........oobBmo.",
    "........obBbmdo.",
    ".......obBbsddo.",
    "......obbbsmdo..",
    ".....obbmsmddo..",
    "....odbmsmddo...",
    "....odmsmddo....",
    "...odmsmddo.....",
    "...odsmddo......",
    "..oosmdoo.......",
    "..oSooo.........",
    ".oSo............",
    ".oo.............",
    "................",
]

# ---------- ovo gerador: o rosto encovado da velha, cabelo branco, entre penas pretas ----------
EGG_P = {"o": "#07080d", "d": "#151825", "m": "#232a40", "b": "#34508c", "w": "#d9dde6", "W": "#ffffff",
         "s": "#8a7a6a", "S": "#b3a08c", "k": "#3a2e28", "e": "#ffd23c", "E": "#fff6b0"}
EGG = [
    "................",
    "......oooo......",
    ".....owWWwo.....",
    "....owWwwWwo....",
    "...owwSSSSwwo...",
    "...owSkSSkSwo...",
    "..owwSeSSeSwwo..",
    "..owSSSkkSSSwo..",
    "..odwSSkkSSwdo..",
    "..odmSkkkkSmdo..",
    "..odmbSSSSbmdo..",
    "..odmmbddbmmdo..",
    "...odmbddbmdo...",
    "....odmddmdo....",
    ".....oooooo.....",
    "................",
]

# ---------- Fumo de Corda: rolo de fumo torcido, enrolado em espiral e amarrado com linha ----------
TOBACCO_P = {"o": "#1c0f08", "d": "#3a2110", "m": "#5e381a", "l": "#84542a", "h": "#b07a42", "s": "#d9cdb0", "S": "#f4ecd8"}
TOBACCO = [
    "................",
    "................",
    "....oooooooo....",
    "..oohlhlhlhmoo..",
    ".ohlmdmdmdmdmdo.",
    ".olmoooooooodmo.",
    "ohmoohlhlhmoodmo",
    "olmohmdssdmdomdo",
    "ohmolmsSSsmdomdo",
    "olmoodmssdmoodmo",
    ".omdoooooooodmo.",
    ".odmdmdmdmdmddo.",
    "..oodmdmdmddoo..",
    "....oooooooo....",
    "................",
    "................",
]

for name, rows in (("GEM", GEM), ("BLOCK", BLOCK), ("FEATHER", FEATHER), ("EGG", EGG), ("TOBACCO", TOBACCO)):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), name

save(animated(GEM), "item/opal.png")
save(animated(BLOCK), "block/opal_block.png")
save(ore("stone"), "block/opal_ore.png")
save(ore("deepslate"), "block/deepslate_opal_ore.png")
still(FEATHER, FEATHER_P).save(TEX / "item/matinta_feather.png")
still(EGG, EGG_P).save(TEX / "item/matinta_spawn_egg.png")
still(TOBACCO, TOBACCO_P).save(TEX / "item/rope_tobacco.png")
print("escrito item/matinta_feather.png, item/matinta_spawn_egg.png e item/rope_tobacco.png")
