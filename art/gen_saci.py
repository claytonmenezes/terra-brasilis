"""Gera o Saci (modelo GeckoLib + textura + máscara de brilho), o modelo 3D do item Gorro do Saci e as
animações que dependem do esqueleto novo (hop, laugh, steal).

Uso: python3 art/gen_saci.py
Estilo: cubos com muito detalhe (~90 cubos, peças inclinadas, textura pintada com 2 px por unidade).
Ossos: root, leg > shin > foot, body, arm_* > forearm_*, head > jaw, hat > hat_tip, pipe.
Convenção de rotação nos arquivos (geo e animação), conferida no Blockbench e no jogo:
+X leva a ponta de baixo do osso para TRÁS (e o topo para a frente); o modelo olha para o norte (-Z).
"""
import json, math, random
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/terrabrasilis"
S = 2                      # px por unidade
UW, UH = 128, 128          # tamanho declarado (unidades)
PW, PH = UW * S, UH * S
rng = random.Random(77)
ZSIGN, XSIGN = 1.0, -1.0   # os cubos abaixo foram desenhados com +X = ponta de baixo para a FRENTE

def hx(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)
SKIN = [hx(c) for c in ("#22100f", "#341914", "#48231a", "#5d3020", "#743f27", "#8c5030", "#a8663c", "#c4824e")]
RED  = [hx(c) for c in ("#3a0410", "#560714", "#780b18", "#9c111b", "#bf1b1e", "#dc3324", "#f0583a", "#ff8a5c")]
HAIR = [hx(c) for c in ("#060405", "#0e0a0a", "#171110", "#221917", "#30231f", "#3f2f28")]
ROPE = [hx(c) for c in ("#3b2a16", "#59401f", "#7a5a2b", "#9c7a3c", "#bd9a54", "#d9bd7a")]
WOOD = [hx(c) for c in ("#24130a", "#3a2010", "#553018", "#704222", "#8f5a30", "#ad7641")]
BONE = [hx(c) for c in ("#6e6650", "#9a9274", "#c4bc9c", "#e2dcc0", "#f6f2e0")]
GOLD = [hx(c) for c in ("#6b4a0c", "#a2740f", "#d9a419", "#f7d046", "#fff3a0")]
DARK = [hx(c) for c in ("#0a0304", "#16070a", "#240c10", "#3a1216")]
CLEAR = (0, 0, 0, 0)

tex = Image.new("RGBA", (PW, PH), CLEAR); px = tex.load()
glow = Image.new("RGBA", (PW, PH), CLEAR); gpx = glow.load()

# ---------- ruído suave ----------
_g = {}
def _h(ix, iy, seed):
    k = (ix, iy, seed)
    if k not in _g: _g[k] = random.Random(hash(k)).random()
    return _g[k]
def noise(x, y, seed, cell=3.0):
    fx, fy = x / cell, y / cell; ix, iy = math.floor(fx), math.floor(fy); tx, ty = fx - ix, fy - iy
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a = _h(ix, iy, seed) * (1 - tx) + _h(ix + 1, iy, seed) * tx
    b = _h(ix, iy + 1, seed) * (1 - tx) + _h(ix + 1, iy + 1, seed) * tx
    return (a * (1 - ty) + b * ty) * 2 - 1

FACE_LIGHT = {"up": 1.3, "down": -2.2, "north": 0.35, "south": -0.5, "east": -0.1, "west": -0.6}
_seed = [0]
def shade(u, v, w, h, face, ramp, base=None, contrast=1.0, grain=0.75):
    """Preenche com sombreado pintado: luz por face, degradê vertical, borda clara em cima/escura embaixo."""
    _seed[0] += 1; sd = _seed[0]
    if base is None: base = len(ramp) // 2
    for y in range(h):
        for x in range(w):
            i = base + FACE_LIGHT[face]
            if face not in ("up", "down"):
                t = y / max(1, h - 1)
                i += (0.9 - 1.9 * t) * contrast
                if y == 0 and h > 2: i += 0.5
                if y == h - 1 and h > 2: i -= 0.8
            else:
                if y in (0, h - 1) and h > 3: i -= 0.5
            if x in (0, w - 1) and w > 3: i -= 0.6
            i += noise(x, y, sd) * grain
            px[u + x, v + y] = ramp[max(0, min(len(ramp) - 1, round(i)))]

def stamp(u, v, rows, pal, ox=0, oy=0, target=None):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                (target or px)[u + ox + x, v + oy + y] = pal[ch]

def darken(u, v, x, y, ramp, n=1):
    c = px[u + x, v + y]
    if c in ramp: px[u + x, v + y] = ramp[max(0, ramp.index(c) - n)]
def lighten(u, v, x, y, ramp, n=1):
    c = px[u + x, v + y]
    if c in ramp: px[u + x, v + y] = ramp[min(len(ramp) - 1, ramp.index(c) + n)]

# ---------- pintores ----------
def p_skin(u, v, w, h, f): shade(u, v, w, h, f, SKIN, 4)
def p_limb(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 4, contrast=0.6)
    if f not in ("up", "down") and w >= 4:      # volume do músculo: faixa de luz no meio
        for y in range(1, h - 1):
            if noise(1, y, _seed[0], 2.5) > -0.3: lighten(u, v, w // 2 - 1, y, SKIN)
def p_finger(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 3, contrast=0.4, grain=0.3)
    if f not in ("up", "down"):
        for x in range(w):
            px[u + x, v + h - 1] = BONE[1]; px[u + x, v + h - 2] = BONE[3] if h > 2 else BONE[1]
    elif f == "down":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = BONE[0]
def p_chest(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 4)
    if f == "north":
        m = w // 2
        for y in range(1, h - 1): darken(u, v, m - 1, y, SKIN); darken(u, v, m, y, SKIN)   # esterno
        for x in range(2, w - 2):                                                       # linha do peitoral
            if abs(x - m + 0.5) > 1: darken(u, v, x, 5, SKIN, 1); lighten(u, v, x, 3, SKIN, 1)
        for ry in (7, 9):                                                               # costelas
            for x in list(range(1, m - 2)) + list(range(m + 2, w - 1)):
                if (x + ry) % 5: darken(u, v, x, ry, SKIN, 1)
        for x in range(3, w - 3): lighten(u, v, x, 1, SKIN)                             # clavícula
        # cordão do colar
        for x in range(2, w - 2):
            yy = 1 + round(2.2 * (1 - abs(x - m + 0.5) / (m - 2)) ** 0.7)
            px[u + x, v + yy] = ROPE[2]
    if f == "south":
        m = w // 2
        for y in range(1, h - 1):
            darken(u, v, m, y, SKIN, 1);
            if y % 2: lighten(u, v, m - 1, y, SKIN, 1)                                   # vértebras
        for x in (3, w - 4):
            for y in range(2, 6): darken(u, v, x, y, SKIN)                              # escápulas
def p_belly(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 4, contrast=0.5)
    if f == "north":
        m = w // 2
        for y in range(h): darken(u, v, m - 1, y, SKIN) if y % 3 else None
        for y in (2, 5):
            for x in range(2, w - 2):
                if x not in (m - 1, m): darken(u, v, x, y, SKIN)
        px[u + m, v + h - 2] = SKIN[0]                                                   # umbigo
def p_red(u, v, w, h, f): shade(u, v, w, h, f, RED, 4)
def p_hat(u, v, w, h, f):
    shade(u, v, w, h, f, RED, 4, contrast=0.8)
    if f not in ("up", "down"):                                                         # dobras do pano
        for x in range(1, w - 1):
            if noise(x, 0, _seed[0] + 9, 1.7) > 0.35:
                for y in range(h): darken(u, v, x, y, RED)
            elif noise(x, 0, _seed[0] + 9, 1.7) < -0.45:
                for y in range(h - 1): lighten(u, v, x, y, RED)
def p_brim(u, v, w, h, f):
    shade(u, v, w, h, f, RED, 3, contrast=1.2)
    if f not in ("up", "down"):
        for x in range(w):
            px[u + x, v + h - 1] = RED[0]
            if (x + 1) % 4 == 0: darken(u, v, x, 1, RED, 2)                              # costura
def p_shorts(u, v, w, h, f):
    shade(u, v, w, h, f, RED, 3, contrast=0.9)
    if f in ("north", "south", "east", "west"):
        for x in range(1, w - 1):
            if noise(x, 3, _seed[0] + 5, 2.2) > 0.3:
                for y in range(1, h): darken(u, v, x, y, RED)
        if f == "south" and w >= 12:                                                     # remendo
            for y in range(2, 6):
                for x in range(3, 8):
                    px[u + x, v + y] = ROPE[3 if (x + y) % 2 else 2]
            for x in range(3, 8): px[u + x, v + 2] = ROPE[5 if x % 2 else 0]; px[u + x, v + 5] = ROPE[5 if x % 2 else 0]
def p_hem(u, v, w, h, f):
    p_shorts(u, v, w, h, f)
    if f in ("north", "south", "east", "west"):                                          # barra rasgada
        for x in range(w):
            n = noise(x, 0, _seed[0] + 3, 1.3)
            cut = 2 if n > 0.25 else (1 if n > -0.3 else 0)
            for y in range(h - cut, h): px[u + x, v + y] = CLEAR
            if cut < h and h - cut - 1 >= 0: darken(u, v, x, h - cut - 1, RED, 2)
def p_hair(u, v, w, h, f): shade(u, v, w, h, f, HAIR, 3, contrast=0.5, grain=1.2)
def p_dread(u, v, w, h, f):
    shade(u, v, w, h, f, HAIR, 3, contrast=0.7, grain=1.0)
    if f not in ("up", "down"):
        for y in range(1, h, 2):
            for x in range(w): darken(u, v, x, y, HAIR)
def p_rope(u, v, w, h, f):
    shade(u, v, w, h, f, ROPE, 3, contrast=0.5, grain=0.3)
    for y in range(h):
        for x in range(w):
            if (x + y) % 3 == 0: darken(u, v, x, y, ROPE, 2)
def p_wood(u, v, w, h, f): shade(u, v, w, h, f, WOOD, 3, grain=0.5)
def p_bowl(u, v, w, h, f):
    shade(u, v, w, h, f, WOOD, 3, grain=0.5)
    if f == "up":
        for y in range(1, h - 1):
            for x in range(1, w - 1):
                px[u + x, v + y] = hx("#ffb22e") if (x + y) % 2 else hx("#ff5a1a"); gpx[u + x, v + y] = px[u + x, v + y]
def p_bone(u, v, w, h, f): shade(u, v, w, h, f, BONE, 3, grain=0.3)
def p_fang(u, v, w, h, f):
    shade(u, v, w, h, f, BONE, 3, grain=0.2)
    if f not in ("up", "down") and w >= 2 and h >= 3: px[u, v + h - 1] = CLEAR; px[u + w - 1, v + h - 1] = BONE[1]
def p_gold(u, v, w, h, f): shade(u, v, w, h, f, GOLD, 2, grain=0.4)
def p_mouth(u, v, w, h, f):
    for y in range(h):
        for x in range(w): px[u + x, v + y] = DARK[1 if (x + y) % 5 else 2]
    if f == "down" or f == "up":
        for y in range(2, h - 1):
            for x in range(3, w - 3): px[u + x, v + y] = hx("#7a1a22") if y % 3 else hx("#5a1018")   # língua
def p_teeth(u, v, w, h, f):
    for y in range(h):
        for x in range(w): px[u + x, v + y] = CLEAR
    if f in ("north", "east", "west"):
        for x in range(w):
            k = x % 3
            if k == 2: continue                                                           # vão escuro entre os dentes
            for y in range(h if k == 0 else h - 1): px[u + x, v + y] = BONE[4 if k == 0 else 2]
            px[u + x, v] = BONE[2 if k == 0 else 1]
def p_teeth_low(u, v, w, h, f):
    for y in range(h):
        for x in range(w): px[u + x, v + y] = CLEAR
    if f in ("north", "east", "west"):
        for x in range(1, w - 1):
            if x % 3 == 1: continue
            px[u + x, v + h - 1] = BONE[2]
            if x % 3 == 0 and h > 1: px[u + x, v + h - 2] = BONE[3]

EYE_PAL = {"K": DARK[0], "k": SKIN[0], "R": hx("#ff2a12"), "O": hx("#ff7a1a"), "Y": hx("#fff06a"), "d": SKIN[1], "l": SKIN[6], "L": SKIN[5]}
GLOW_PAL = {"R": hx("#ff2a12"), "O": hx("#ff7a1a"), "Y": hx("#fff06a")}
def p_skull(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 4, contrast=0.7)
    if f == "north":                                                                     # 16 x 13 px
        rows = [
            "................",
            "................",
            "................",
            "................",
            "................",
            ".kkkkkk..kkkkkk.",
            "kKKKKKk..kKKKKKk",
            "KOYKYOK..KOYKYOK",
            "kKRORKk..kKRORKk",
            ".kKKKk....kKKKk.",
            ".Ldddd....ddddL.",
            ".lLdd......ddLl.",
            "kdd..........ddk",
        ]
        stamp(u, v, rows, EYE_PAL); stamp(u, v, rows, GLOW_PAL, target=gpx)
        for x in range(1, w - 1): px[u + x, v + h - 1] = DARK[1]                          # lábio de cima
    elif f in ("east", "west"):
        for y in range(h):
            for x in range(w):
                if y < 4 or (x > w * 0.55 and y < 9): px[u + x, v + y] = HAIR[max(0, min(5, 2 + round(noise(x, y, 5, 1.5) * 2)))]
        for x in range(2, 7): px[u + x, v + h - 1] = DARK[1]                              # canto da boca rasgado
    elif f == "south":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = HAIR[max(0, min(5, 2 + round(noise(x, y, 6, 1.5) * 2) - (y > h - 3)))]
    elif f == "up":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = HAIR[2]
def p_jaw(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 3, contrast=0.6)
    if f in ("north", "east", "west"):
        for x in range(w): px[u + x, v] = DARK[2]                                          # lábio de baixo
    if f == "up":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = DARK[1]
def p_brow(u, v, w, h, f):
    shade(u, v, w, h, f, HAIR, 3, contrast=0.8, grain=0.5)
    if f == "down":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = DARK[0]
def p_nose(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 5, contrast=0.6, grain=0.3)
    if f == "north" and w >= 4:
        px[u, v + h - 1] = DARK[1]; px[u + w - 1, v + h - 1] = DARK[1]                      # narinas
    if f == "down":
        for y in range(h):
            for x in range(w): px[u + x, v + y] = SKIN[0]
def p_ear(u, v, w, h, f):
    shade(u, v, w, h, f, SKIN, 4, contrast=0.5, grain=0.3)
    if f == "north":
        for y in range(2, h - 1):
            for x in range(w): px[u + x, v + y] = SKIN[1]                                  # concha da orelha

# ---------- empacotador / cubos ----------
class Packer:
    def __init__(s): s.x = s.y = s.rh = 0
    def take(s, w, h):
        w, h = max(1, math.ceil(w * S - 1e-6)), max(1, math.ceil(h * S - 1e-6))
        if s.x + w > PW: s.x, s.y, s.rh = 0, s.y + s.rh + 0, 0
        u, v = s.x, s.y; s.x += w; s.rh = max(s.rh, h)
        assert s.y + h <= PH, "textura cheia"
        return u, v, w, h
packer = Packer(); jobs = []; NCUBES = [0]
ALL = ("north", "south", "east", "west", "up", "down")
def cube(o, sz, painter, rot=None, pivot=None, faces=ALL, inflate=None):
    NCUBES[0] += 1
    sx, sy, sz_ = sz; uv = {}
    for f in faces:
        w, h = {"north": (sx, sy), "south": (sx, sy), "east": (sz_, sy), "west": (sz_, sy), "up": (sx, sz_), "down": (sx, sz_)}[f]
        if w == 0 or h == 0: continue
        u, v, pw, ph = packer.take(w, h)
        uv[f] = {"uv": [u / S, v / S], "uv_size": [pw / S, ph / S]}
        jobs.append((painter, u, v, pw, ph, f))
    c = {"origin": [round(a, 4) for a in o], "size": list(sz), "uv": uv}
    if rot:
        c["rotation"] = [rot[0] * XSIGN, rot[1], rot[2] * ZSIGN]
        c["pivot"] = [round(a, 4) for a in (pivot or [o[i] + sz[i] / 2 for i in range(3)])]
    if inflate: c["inflate"] = inflate
    return c
def mx(o, sz): return (-(o[0] + sz[0]), o[1], o[2])          # espelha em X
def pair(o, sz, painter, rot=None, pivot=None, **k):
    """cubo + espelhado (lado +X primeiro)."""
    a = cube(o, sz, painter, rot, pivot, **k)
    r2 = (rot[0], -rot[1], -rot[2]) if rot else None
    p2 = (-pivot[0], pivot[1], pivot[2]) if pivot else None
    return a, cube(mx(o, sz), sz, painter, r2, p2, **k)

bones = [{"name": "root", "pivot": [0, 0, 0]}]
def bone(name, parent, pivot, cubes, rotation=None):
    b = {"name": name, "parent": parent, "pivot": list(pivot)}
    if rotation: b["rotation"] = [rotation[0] * XSIGN, rotation[1], rotation[2] * ZSIGN]
    b["cubes"] = cubes; bones.append(b)

# ================= PERNA (uma só, de mola: joelho dobrado) =================
KNEE, ANKLE = (0, 4.75, -1.25), (0, 1.25, -0.5)
bone("leg", "root", (0, 8, 0), [
    cube((-2.5, 5.5, -2.5), (5, 3.5, 5), p_hem),                                   # boca do bermudão, rasgada
    cube((-1.75, 4, -2), (3.5, 5, 3.5), p_limb, rot=(14, 0, 0), pivot=(0, 8.5, 0)),   # coxa
    cube((-1.25, 4.25, -3.25), (2.5, 2, 1.5), p_skin),                             # joelho
])
bone("shin", "leg", KNEE, [                                                        # canela dobra no joelho
    cube((-1.5, 0.75, -2.25), (3, 4.5, 3), p_limb, rot=(-12, 0, 0), pivot=(0, 5, -1)),
    cube((-1.75, 1.5, -1.9), (3.5, 1, 3.5), p_rope, rot=(-12, 0, 0), pivot=(0, 5, -1)),  # tornozeleira
])
bone("foot", "shin", ANKLE, [                                                      # pé dobra no tornozelo
    cube((-2, 0, -3.5), (4, 1.5, 5), p_skin),
    cube((-1, 0.75, 1), (2, 1.25, 1), p_skin),                                     # calcanhar
    cube((-2, 0, -5), (1, 1, 1.5), p_finger), cube((-0.5, 0, -5.5), (1, 1.25, 2), p_finger),
    cube((1, 0, -5), (1, 1, 1.5), p_finger),                                       # dedos do pé
])

# ================= TRONCO (magro, curvado para a frente) =================
LEAN = -11
cp = (0, 15.5, 0)
body = [
    cube((-4, 8, -2.5), (8, 4, 5), p_shorts),                                      # bermudão
    cube((-4.25, 11.5, -2.75), (8.5, 1, 5.5), p_rope),                             # cinto de corda
    cube((1, 11, -3.5), (1.5, 1.5, 1), p_rope),                                    # nó
    cube((1, 8.5, -3.25), (0.5, 2.5, 0.5), p_rope, rot=(0, 0, 8)), cube((2, 9.25, -3.25), (0.5, 2, 0.5), p_rope, rot=(0, 0, -10)),
    cube((-3, 12, -2), (6, 4, 4), p_belly, rot=(LEAN * 0.4, 0, 0), pivot=(0, 12, 0)),   # barriga funda
    cube((-4, 15.5, -2.5), (8, 6, 5), p_chest, rot=(LEAN, 0, 0), pivot=cp),        # caixa torácica
    cube((-2.5, 18, 2), (5, 3, 1.5), p_skin, rot=(LEAN, 0, 0), pivot=cp),          # corcunda
    cube((-1, 16, 2.25), (2, 2, 0.75), p_skin, rot=(LEAN, 0, 0), pivot=cp),        # espinha
    cube((-1.5, 20.5, -2.75), (3, 2.5, 3), p_skin),                                # pescoço
    # colar de dentes
    cube((-0.5, 17.25, -3.25), (1, 2, 0.5), p_fang, rot=(LEAN, 0, 0), pivot=cp),
    cube((-2, 18, -3.25), (0.5, 1.5, 0.5), p_fang, rot=(LEAN, 0, 0), pivot=cp),
    cube((1.5, 18, -3.25), (0.5, 1.5, 0.5), p_fang, rot=(LEAN, 0, 0), pivot=cp),
]
bone("body", "root", (0, 8, 0), body)

# ================= BRAÇOS (compridos, cotovelo dobrado, garras) =================
for name, sgn in (("right", 1), ("left", -1)):
    def X(o, sz): return o if sgn == 1 else mx(o, sz)
    def R(r): return r if sgn == 1 else (r[0], -r[1], -r[2])
    def Pv(p): return p if sgn == 1 else (-p[0], p[1], p[2])
    up = [
        cube(X((4.25, 19.25, -2.75), (2.5, 2.5, 3)), (2.5, 2.5, 3), p_skin),                   # ombro ossudo
        cube(X((4.5, 14.25, -2.25)), (2, 6, 2), p_limb) if False else cube(X((4.5, 14.25, -2.25), (2, 6, 2)), (2, 6, 2), p_limb),
        cube(X((4.25, 16.5, -2.5), (2.5, 1, 2.5)), (2.5, 1, 2.5), p_rope),                      # braçadeira
    ]
    bone("arm_" + name, "body", Pv((5, 21, -1.25)), up, rotation=R((0, 0, -10)))
    fo = [
        cube(X((4.5, 8.5, -2.25), (2, 6.5, 2)), (2, 6.5, 2), p_limb),                           # antebraço
        cube(X((4.25, 6.25, -2.5), (2.5, 2.5, 2.5)), (2.5, 2.5, 2.5), p_skin),                  # mão
        cube(X((4.25, 4.5, -2.6), (0.5, 2, 0.5)), (0.5, 2, 0.5), p_finger, rot=(8, 0, 0)),
        cube(X((5.25, 4.25, -2.6), (0.5, 2.25, 0.5)), (0.5, 2.25, 0.5), p_finger, rot=(8, 0, 0)),
        cube(X((6.25, 4.5, -2.6), (0.5, 2, 0.5)), (0.5, 2, 0.5), p_finger, rot=(8, 0, 0)),
        cube(X((4, 5.25, -1), (0.5, 1.75, 0.5)), (0.5, 1.75, 0.5), p_finger, rot=R((0, 0, 20))),  # polegar
    ]
    bone("forearm_" + name, "arm_" + name, Pv((5.5, 14.5, -1.25)), fo, rotation=(28, 0, 0))

# ================= CABEÇA =================
cz = -1.5
head = [
    cube((-4, 24, cz - 4), (8, 6.5, 8), p_skull),                                              # crânio
    cube((-3, 22.25, cz - 3.75), (6, 2, 5), p_mouth, faces=("north", "east", "west", "down")),  # fundo da boca
    cube((-3.25, 22.5, cz - 4.1), (6.5, 1.5, 0.25), p_teeth, faces=("north",)),                    # dentes de cima
    cube((-3.25, 22.5, cz - 4.1), (0.25, 1.5, 3), p_teeth, faces=("west", "east")),
    cube((3, 22.5, cz - 4.1), (0.25, 1.5, 3), p_teeth, faces=("west", "east")),
    cube((-1, 24.25, cz - 5.25), (2, 2, 1.5), p_nose),                                         # nariz largo
    cube((-0.5, 26, cz - 4.6), (1, 1.75, 0.75), p_nose),                                       # ponte do nariz
    *pair((0.2, 27.75, cz - 4.9), (4.1, 1.25, 1.5), p_brow, rot=(0, 0, 17)),                     # sobrancelhas em V
    *pair((3.75, 25.5, cz - 1.5), (1, 4, 2.5), p_ear, rot=(0, -20, -28), pivot=(4, 25.5, cz)),  # orelhas pontudas
    cube((4.5, 24.25, cz - 0.75), (0.5, 1.5, 1.5), p_gold, rot=(0, 0, -10)),                   # brinco
    # cabelo
    cube((-4.5, 24.5, cz + 3), (9, 5, 1.75), p_hair),
    *pair((3.75, 24, cz + 0.75), (1, 3, 2.75), p_hair),
    cube((-4, 21.25, cz + 3.25), (1.5, 3.5, 1.5), p_dread, rot=(-8, 0, 10)),
    cube((-2, 20.5, cz + 3.5), (1.5, 4.25, 1.5), p_dread, rot=(-14, 0, 3)),
    cube((0.25, 21, cz + 3.5), (1.5, 3.75, 1.5), p_dread, rot=(-10, 0, -4)),
    cube((2.5, 21.5, cz + 3.25), (1.5, 3.25, 1.5), p_dread, rot=(-6, 0, -12)),
    cube((-3.25, 28.5, cz - 4.6), (2, 1.75, 1), p_hair, rot=(0, 0, 14)),                       # topete escapando do gorro
    cube((1.75, 28.75, cz - 4.5), (1.5, 1.5, 1), p_hair, rot=(0, 0, -18)),
    # carapinha: só aparece quando o gorro sai (fica escondida dentro dele)
    cube((-4, 30.5, cz - 4), (8, 0.75, 8), p_hair),
    cube((-3, 30.5, cz - 3), (1.5, 1.75, 1.5), p_dread, rot=(-10, 0, 14)),
    cube((1.5, 30.5, cz - 2.5), (1.5, 2, 1.5), p_dread, rot=(-6, 0, -16)),
    cube((-1, 30.5, cz - 0.5), (2, 2, 2), p_dread, rot=(8, 0, 4)),
    cube((-3.25, 30.5, cz + 1.5), (1.5, 1.5, 1.5), p_dread, rot=(14, 0, 12)),
    cube((2, 30.5, cz + 1), (1.5, 1.75, 1.5), p_dread, rot=(12, 0, -10)),
]
bone("head", "body", (0, 22, cz), head)
jaw = [
    cube((-3.5, 20.75, cz - 4.25), (7, 1.5, 6), p_jaw),                                         # queixo
    cube((-1.5, 20, cz - 4.5), (3, 1, 1.75), p_skin),                                        # ponta do queixo
    cube((-3.1, 22.25, cz - 4.05), (6.2, 0.75, 0.25), p_teeth_low, faces=("north",)),             # dentes de baixo
    *pair((1.75, 22.25, cz - 4.15), (0.5, 1.25, 0.5), p_fang),                                       # presas de baixo
]
bone("jaw", "head", (0, 23, cz + 1.5), jaw, rotation=(-5, 0, 0))

# ================= GORRO (carapuça caída de lado) =================
bone("hat", "head", (0, 30, cz), [
    cube((-4.75, 29.25, cz - 4.75), (9.5, 2, 9.5), p_brim),
    cube((-4.25, 31, cz - 4.25), (8.5, 2.5, 8.5), p_hat),
])
tip = []; pxy = [0.0, 33.0]; zc = cz + 0.25
for wd, ln, ang in ((7, 2.5, 6), (6, 2.5, 20), (5, 2.5, 38), (4, 2.75, 62), (3, 2.75, 92), (2.5, 2.5, 124), (2, 2.25, 150)):
    a = math.radians(ang); dx, dy = -math.sin(a), math.cos(a)
    cxn, cyn = pxy[0] + dx * ln / 2, pxy[1] + dy * ln / 2
    tip.append(cube((cxn - wd / 2, cyn - ln / 2, zc - wd / 2), (wd, ln, wd), p_hat, rot=(0, 0, ang), pivot=(cxn, cyn, zc)))
    pxy = [pxy[0] + dx * (ln - 0.55), pxy[1] + dy * (ln - 0.55)]; zc += 0.3
tip.append(cube((pxy[0] - 1.25, pxy[1] - 1.5, zc - 1.25), (2.5, 2.5, 2.5), p_brim, rot=(0, 0, 30)))   # nó da ponta
bone("hat_tip", "hat", (0, 33, cz), tip)

# ================= CACHIMBO =================
bone("pipe", "head", (2.5, 23.3, cz - 4), [
    cube((2.25, 23.1, cz - 7.5), (0.5, 0.5, 3.75), p_wood),
    cube((1.75, 22.5, cz - 9), (1.5, 2.25, 1.5), p_bowl),
    cube((1.5, 24.5, cz - 9.25), (2, 0.5, 2), p_wood, faces=("north", "south", "east", "west", "down")),
], rotation=(-14, -40, 0))

for painter, u, v, w, h, f in jobs: painter(u, v, w, h, f)

geo = {"format_version": "1.12.0", "minecraft:geometry": [{
    "description": {"identifier": "geometry.saci", "texture_width": UW, "texture_height": UH,
                    "visible_bounds_width": 3, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]},
    "bones": bones}]}


# ---------- modelo 3D do item Gorro do Saci (mesmos cubos dos ossos hat + hat_tip) ----------
# Num item usado na cabeça (contexto HEAD) um bloco de 16 unidades cobre a cabeça do jogador + 1 px de cada
# lado, então cada unidade do modelo vale 1,6: B = (p - canto + 1) * 1,6. O "canto" em Y é escolhido para a
# aba ficar 6 px acima da base da cabeça do jogador. O X é espelhado (arquivo bedrock → espaço do modelo java).
HAT_CORNER = (-4, 29.25 - 6, cz - 4)
def hat_item_model():
    def B(p, ax): return round((p - HAT_CORNER[ax] + 1) * 1.6, 4)
    els = []
    for b in bones:
        if b["name"] not in ("hat", "hat_tip"): continue
        for c in b["cubes"]:
            (ox, oy, oz), (sx, sy, sz) = c["origin"], c["size"]
            e = {"from": [B(-(ox + sx), 0), B(oy, 1), B(oz, 2)], "to": [B(-ox, 0), B(oy + sy, 1), B(oz + sz, 2)]}
            if "rotation" in c:
                rx, ry, rz = c["rotation"]; assert rx == 0 and ry == 0, "gorro: só rotação em Z"
                px_, py_, pz_ = c["pivot"]
                e["rotation"] = {"origin": [B(-px_, 0), B(py_, 1), B(pz_, 2)], "axis": "z", "angle": -rz}
            faces = {}
            for f, uv in c["uv"].items():
                u, v = uv["uv"]; w, h = uv["uv_size"]
                jf = {"east": "west", "west": "east"}.get(f, f)
                faces[jf] = {"uv": [round(x * 16 / (UW if i % 2 == 0 else UH), 4) for i, x in enumerate((u, v, u + w, v + h))],
                             "texture": "#0"}
            e["faces"] = faces; els.append(e)
    hand = {"rotation": [0, 45, 0], "translation": [0, 1, 0.5], "scale": [0.3, 0.3, 0.3]}
    first = {"rotation": [0, -30, 0], "translation": [1, 2, 0], "scale": [0.25, 0.25, 0.25]}
    return {"texture_size": [16, 16],
            "textures": {"0": "terrabrasilis:item/saci_hat_3d", "particle": "terrabrasilis:item/saci_hat_3d"},
            "elements": els,
            "display": {"head": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
                        "thirdperson_righthand": hand, "thirdperson_lefthand": hand,
                        "firstperson_righthand": first, "firstperson_lefthand": first}}


# ---------- animações que usam os ossos novos ----------
def keys(times, vals, smooth=True):
    out = {}
    for t, v in zip(times, vals):
        k = ("%.4f" % t).rstrip("0"); k = k + "0" if k.endswith(".") else k
        out[k] = {"post": v, "lerp_mode": "catmullrom"} if smooth else v
    return out

def animations(a):
    A = a["animations"]
    # pulo: agacha (joelho para a frente) → empurra → encolhe a perna no ar, braços para trás → estica e pousa
    T = [0.0, 0.1, 0.3, 0.48, 0.6]
    loop = lambda v: v + [v[0]]
    arm = [[-14, 0, 6], [34, 0, 14], [58, 0, 26], [-8, 0, 12]]
    fore = [[-10, 0, 0], [14, 0, 0], [20, 0, 0], [-8, 0, 0]]
    A["hop"] = {"loop": True, "animation_length": 0.6, "bones": {
        "root": {"position": keys(T, loop([[0, -1.6, 0], [0, 0.6, 0], [0, 6.5, 0], [0, 1.2, 0]]))},
        "leg": {"rotation": keys(T, loop([[-38, 0, 0], [10, 0, 0], [-45, 0, 0], [-8, 0, 0]]))},
        "shin": {"rotation": keys(T, loop([[62, 0, 0], [-4, 0, 0], [70, 0, 0], [6, 0, 0]]))},
        "foot": {"rotation": keys(T, loop([[-24, 0, 0], [30, 0, 0], [20, 0, 0], [-10, 0, 0]]))},
        "body": {"rotation": keys(T, loop([[16, 0, 0], [-4, 0, 0], [-6, 0, 0], [8, 0, 0]]))},
        "head": {"rotation": keys(T, loop([[-12, 0, 0], [4, 0, 0], [6, 0, 0], [-6, 0, 0]]))},
        "arm_right": {"rotation": keys(T, loop(arm))},
        "arm_left": {"rotation": keys(T, loop([[x, y, -z] for x, y, z in arm]))},
        "forearm_right": {"rotation": keys(T, loop(fore))},
        "forearm_left": {"rotation": keys(T, loop(fore))},
        "hat_tip": {"rotation": keys(T, loop([[0, 0, 10], [0, 0, -14], [0, 0, -4], [0, 0, 16]]))},
        "jaw": {"rotation": keys(T, loop([[0, 0, 0], [4, 0, 0], [14, 0, 0], [6, 0, 0]]))},
    }}
    # risada: cabeça jogada para trás, boca batendo, mãos na barriga
    lb = A["laugh"]["bones"]
    lb["head"] = {"rotation": {"0.0": [0, 0, 0], "0.2083": [-20, 0, 0], "0.7917": [-20, 0, 0], "1.0": [0, 0, 0]}}
    lb["jaw"] = {"rotation": keys([0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 1.0],
                                  [[0, 0, 0], [22, 0, 0], [8, 0, 0], [22, 0, 0], [8, 0, 0], [22, 0, 0], [8, 0, 0], [0, 0, 0]], False)}
    lb["forearm_right"] = lb["forearm_left"] = {"rotation": {"0.0": [0, 0, 0], "0.2083": [-45, 0, 0], "0.7917": [-45, 0, 0], "1.0": [0, 0, 0]}}
    # roubo: o corpo se joga para a frente, o braço estica e a mão abre caminho
    sb = A["steal"]["bones"]
    sb["body"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [22, 15, 0], "0.4167": [0, 0, 0]}}
    sb["head"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [-16, 0, 0], "0.4167": [0, 0, 0]}}
    sb["forearm_right"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [24, 0, 0], "0.25": [24, 0, 0], "0.4167": [0, 0, 0]}}
    sb["leg"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [-20, 0, 0], "0.4167": [0, 0, 0]}}
    sb["shin"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [30, 0, 0], "0.4167": [0, 0, 0]}}
    sb["jaw"] = {"rotation": {"0.0": [0, 0, 0], "0.1667": [16, 0, 0], "0.4167": [0, 0, 0]}}
    # parado: respiração nos antebraços e na boca
    ib = A["idle"]["bones"]
    ib["forearm_right"] = {"rotation": keys([0, 1, 2], [[0, 0, 0], [-6, 0, 0], [0, 0, 0]])}
    ib["forearm_left"] = {"rotation": keys([0, 1, 2], [[-6, 0, 0], [0, 0, 0], [-6, 0, 0]])}
    ib["jaw"] = {"rotation": keys([0, 1, 2], [[0, 0, 0], [5, 0, 0], [0, 0, 0]])}
    return a


if __name__ == "__main__":
    out = {
        ASSETS / "geckolib/models/entity/saci.geo.json": json.dumps(geo, indent=1) + "\n",
        ASSETS / "models/item/saci_hat_in_hand.json": json.dumps(hat_item_model(), indent=2) + "\n",
    }
    ap = ASSETS / "geckolib/animations/entity/saci.animation.json"
    out[ap] = json.dumps(animations(json.loads(ap.read_text())), indent=1) + "\n"
    for p, txt in out.items():
        p.write_text(txt); print("escrito", p.relative_to(ROOT))
    for name, img in (("textures/entity/saci.png", tex), ("textures/entity/saci_glowmask.png", glow),
                      ("textures/item/saci_hat_3d.png", tex)):
        img.save(ASSETS / name); print("escrito", name)
    print("cubos:", NCUBES[0], "ossos:", len(bones), "textura usada até y =", packer.y + packer.rh, "de", PH)
