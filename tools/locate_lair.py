#!/usr/bin/env python3
"""Mede quantos Pântanos da Cuca têm covil por perto: de uma grade de pontos acha o pântano mais próximo e, a partir
dele, o covil mais próximo.

Uso: python3 tools/locate_lair.py [passo=4000] [lado=5]   (servidor local com RCON, como em locate_biome.py)
"""
import re, sys
from locate_biome import Rcon, props

def main():
    step = int(sys.argv[1]) if len(sys.argv) > 1 else 4000
    side = int(sys.argv[2]) if len(sys.argv) > 2 else 5
    p = props()
    r = Rcon(int(p["rcon.port"]), p["rcon.password"])
    seen, dists = set(), []
    for ix in range(side):
        for iz in range(side):
            x, z = (ix - side // 2) * step, (iz - side // 2) * step
            a = r.cmd(f"execute in minecraft:overworld positioned {x} 64 {z} run locate biome terrabrasilis:cuca_swamp")
            m = re.search(r"\[(-?\d+), (-?\d+), (-?\d+)\]", a)
            if not m:
                continue
            sx, sz = int(m.group(1)), int(m.group(3))
            if (sx // 256, sz // 256) in seen:
                continue
            seen.add((sx // 256, sz // 256))
            b = r.cmd(f"execute in minecraft:overworld positioned {sx} 64 {sz} run locate structure terrabrasilis:cuca_lair")
            d = re.search(r"\((\d+) blocks? away\)", b)
            dists.append(int(d.group(1)) if d else 99999)
            print(f"pântano {sx:>7} {sz:>7}  covil a {dists[-1]}", flush=True)
    dists.sort()
    near = sum(1 for d in dists if d <= 400)
    print(f"\n{len(dists)} pântanos; com covil a até 400 blocos: {near}; mediana {dists[len(dists) // 2]}, máx {dists[-1]}")

if __name__ == "__main__":
    main()
