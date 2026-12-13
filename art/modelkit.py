"""Kit para gerar criaturas GeckoLib em cubos com muito detalhe (estilo Mowzie's/Alex's Mobs).

Guarda a textura (2 px por unidade por padrão), a máscara de brilho, o empacotador de UV e os ossos.
Convenções dos arquivos (geo e animação), conferidas no Blockbench e no jogo:
  - o modelo olha para o norte (-Z); 1 unidade = 1/16 de bloco; chão em y=0;
  - rotação +X leva a ponta de BAIXO do osso/cubo para TRÁS (e o topo para a frente);
  - rotação +Z num CUBO leva o topo para -X. Em OSSOS, não use Z na pose de descanso (o GeckoLib e o
    Blockbench discordam do sinal): incline os cubos e deixe o Z dos ossos para as animações.
"""
import json
import math
import random

from PIL import Image

CLEAR = (0, 0, 0, 0)
ALL = ("north", "south", "east", "west", "up", "down")
FACE_LIGHT = {"up": 1.3, "down": -2.2, "north": 0.35, "south": -0.5, "east": -0.1, "west": -0.6}


def hx(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


def ramp(*cols):
    return [hx(c) for c in cols]


class Kit:
    def __init__(self, units_w, units_h, scale=2):
        self.S = scale
        self.UW, self.UH = units_w, units_h
        self.PW, self.PH = units_w * scale, units_h * scale
        self.tex = Image.new("RGBA", (self.PW, self.PH), CLEAR)
        self.glow = Image.new("RGBA", (self.PW, self.PH), CLEAR)
        self.px, self.gpx = self.tex.load(), self.glow.load()
        self.bones = [{"name": "root", "pivot": [0, 0, 0]}]
        self.jobs = []
        self.ncubes = 0
        self._x = self._y = self._rh = 0
        self._seed = 0
        self._grid = {}

    # ---------- ruído suave ----------
    def _h(self, ix, iy, seed):
        k = (ix, iy, seed)
        if k not in self._grid:
            self._grid[k] = random.Random(hash(k)).random()
        return self._grid[k]

    def noise(self, x, y, seed, cell=3.0):
        fx, fy = x / cell, y / cell
        ix, iy = math.floor(fx), math.floor(fy)
        tx, ty = fx - ix, fy - iy
        tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
        a = self._h(ix, iy, seed) * (1 - tx) + self._h(ix + 1, iy, seed) * tx
        b = self._h(ix, iy + 1, seed) * (1 - tx) + self._h(ix + 1, iy + 1, seed) * tx
        return (a * (1 - ty) + b * ty) * 2 - 1

    # ---------- pintura ----------
    def shade(self, u, v, w, h, face, rmp, base=None, contrast=1.0, grain=0.75):
        """Sombreado pintado: luz por face, degradê vertical, borda clara em cima e escura embaixo."""
        self._seed += 1
        sd = self._seed
        if base is None:
            base = len(rmp) // 2
        for y in range(h):
            for x in range(w):
                i = base + FACE_LIGHT[face]
                if face not in ("up", "down"):
                    t = y / max(1, h - 1)
                    i += (0.9 - 1.9 * t) * contrast
                    if y == 0 and h > 2:
                        i += 0.5
                    if y == h - 1 and h > 2:
                        i -= 0.8
                elif y in (0, h - 1) and h > 3:
                    i -= 0.5
                if x in (0, w - 1) and w > 3:
                    i -= 0.6
                i += self.noise(x, y, sd) * grain
                self.px[u + x, v + y] = rmp[max(0, min(len(rmp) - 1, round(i)))]
        return sd

    def fill(self, u, v, w, h, color):
        for y in range(h):
            for x in range(w):
                self.px[u + x, v + y] = color

    def stamp(self, u, v, rows, pal, glow_keys=""):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in pal:
                    self.px[u + x, v + y] = pal[ch]
                    if ch in glow_keys:
                        self.gpx[u + x, v + y] = pal[ch]

    def shift(self, u, v, x, y, rmp, n):
        """Clareia (n>0) ou escurece (n<0) um pixel dentro da rampa."""
        c = self.px[u + x, v + y]
        if c in rmp:
            self.px[u + x, v + y] = rmp[max(0, min(len(rmp) - 1, rmp.index(c) + n))]

    def emit(self, u, v, w, h):
        """Copia o retângulo pintado para a máscara de brilho."""
        for y in range(h):
            for x in range(w):
                if self.px[u + x, v + y][3]:
                    self.gpx[u + x, v + y] = self.px[u + x, v + y]

    # ---------- geometria ----------
    def _take(self, w, h):
        w, h = max(1, math.ceil(w * self.S - 1e-6)), max(1, math.ceil(h * self.S - 1e-6))
        if self._x + w > self.PW:
            self._x, self._y, self._rh = 0, self._y + self._rh, 0
        u, v = self._x, self._y
        self._x += w
        self._rh = max(self._rh, h)
        assert self._y + h <= self.PH, "textura cheia"
        return u, v, w, h

    def cube(self, o, sz, painter, rot=None, pivot=None, faces=ALL):
        self.ncubes += 1
        sx, sy, sz_ = sz
        uv = {}
        for f in faces:
            w, h = {"north": (sx, sy), "south": (sx, sy), "east": (sz_, sy), "west": (sz_, sy),
                    "up": (sx, sz_), "down": (sx, sz_)}[f]
            if w == 0 or h == 0:
                continue
            u, v, pw, ph = self._take(w, h)
            uv[f] = {"uv": [u / self.S, v / self.S], "uv_size": [pw / self.S, ph / self.S]}
            self.jobs.append((painter, u, v, pw, ph, f))
        c = {"origin": [round(a, 4) for a in o], "size": list(sz), "uv": uv}
        if rot:
            c["rotation"] = list(rot)
            c["pivot"] = [round(a, 4) for a in (pivot or [o[i] + sz[i] / 2 for i in range(3)])]
        return c

    def pair(self, o, sz, painter, rot=None, pivot=None, **k):
        """O cubo (lado +X) e o seu espelho em X."""
        a = self.cube(o, sz, painter, rot, pivot, **k)
        o2 = (-(o[0] + sz[0]), o[1], o[2])
        r2 = (rot[0], -rot[1], -rot[2]) if rot else None
        p2 = (-pivot[0], pivot[1], pivot[2]) if pivot else None
        return a, self.cube(o2, sz, painter, r2, p2, **k)

    def bone(self, name, parent, pivot, cubes, rotation=None):
        b = {"name": name, "parent": parent, "pivot": list(pivot)}
        if rotation:
            b["rotation"] = list(rotation)
        b["cubes"] = list(cubes)
        self.bones.append(b)

    def finish(self, identifier, bounds_w, bounds_h, bounds_y):
        for painter, u, v, w, h, f in self.jobs:
            painter(u, v, w, h, f)
        return {"format_version": "1.12.0", "minecraft:geometry": [{
            "description": {"identifier": identifier, "texture_width": self.UW, "texture_height": self.UH,
                            "visible_bounds_width": bounds_w, "visible_bounds_height": bounds_h,
                            "visible_bounds_offset": [0, bounds_y, 0]},
            "bones": self.bones}]}

    def used(self):
        return f"cubos: {self.ncubes}, ossos: {len(self.bones)}, textura usada até y = {self._y + self._rh} de {self.PH}"


def mirror(o, sz):
    return (-(o[0] + sz[0]), o[1], o[2])


def keys(times, vals, smooth=True):
    """Quadros-chave de animação: {tempo: valor}; smooth=True usa interpolação suave (catmullrom)."""
    out = {}
    for t, v in zip(times, vals):
        k = ("%.4f" % t).rstrip("0")
        k = k + "0" if k.endswith(".") else k
        out[k] = {"post": v, "lerp_mode": "catmullrom"} if smooth else v
    return out


def sway(speed_deg, amp, phase=0):
    return f"math.sin(query.anim_time*{speed_deg} + {phase})*{amp}"


def write_json(path, data):
    path.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n")
