"""Conta blocos nos arquivos de região de um mundo (formato Anvil, paleta em texto como no 26.3).

Uso:
  python3 tools/count_blocks.py <pasta_do_mundo> <cx0> <cz0> <cx1> <cz1> --blocks id1,id2 [--biomes b1,b2]

- --any-y: o chunk conta no grupo se o bioma aparece em qualquer altura (biomas de caverna).
- Lê <mundo>/dimensions/minecraft/overworld/region (ou <mundo>/region).
- Para cada chunk "full" do retângulo [cx0..cx1] x [cz0..cz1], conta os blocos pedidos e o bioma
  dominante na seção de Y 64; separa em "no grupo" (biomas de --biomes) e "fora".
- Agrupa os blocos pedidos em ocorrências (componentes ligados por vizinhança de 26) e mostra
  quantas há por tamanho — útil para separar veios pequenos de drusas.
"""
import io
import math
import struct
import sys
import zlib
from collections import Counter
from pathlib import Path

# ---------------- NBT ----------------
def _r(f, fmt):
    size = struct.calcsize(fmt)
    return struct.unpack(">" + fmt, f.read(size))[0]


def _str(f):
    n = _r(f, "H")
    return f.read(n).decode("utf-8", "replace")


def _payload(f, t):
    if t == 1: return _r(f, "b")
    if t == 2: return _r(f, "h")
    if t == 3: return _r(f, "i")
    if t == 4: return _r(f, "q")
    if t == 5: return _r(f, "f")
    if t == 6: return _r(f, "d")
    if t == 7: n = _r(f, "i"); return f.read(n)
    if t == 8: return _str(f)
    if t == 9:
        et = _r(f, "b"); n = _r(f, "i")
        return [_payload(f, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            tt = _r(f, "b")
            if tt == 0: return d
            name = _str(f)
            d[name] = _payload(f, tt)
    if t == 11: n = _r(f, "i"); return list(struct.unpack(f">{n}i", f.read(4 * n)))
    if t == 12: n = _r(f, "i"); return list(struct.unpack(f">{n}q", f.read(8 * n)))
    raise ValueError(f"tag {t}")


def read_nbt(data):
    f = io.BytesIO(data)
    t = _r(f, "b")
    _str(f)
    return _payload(f, t)


# ---------------- região ----------------
def chunks_in_region(path):
    raw = path.read_bytes()
    for i in range(1024):
        off = struct.unpack(">I", raw[i * 4:i * 4 + 4])[0]
        sector, count = off >> 8, off & 0xFF
        if sector == 0:
            continue
        start = sector * 4096
        length = struct.unpack(">I", raw[start:start + 4])[0]
        comp = raw[start + 4]
        body = raw[start + 5:start + 4 + length]
        if comp == 2:
            yield read_nbt(zlib.decompress(body))
        elif comp == 1:
            import gzip
            yield read_nbt(gzip.decompress(body))
        else:
            raise ValueError(f"compressão {comp} não suportada")


def unpack(longs, bits, n):
    per = 64 // bits
    mask = (1 << bits) - 1
    out = []
    for v in longs:
        v &= (1 << 64) - 1
        for k in range(per):
            out.append((v >> (k * bits)) & mask)
            if len(out) == n:
                return out
    return out


def _nome(p):
    if isinstance(p, dict):
        p = p.get("Name") or next(iter(p.values()))
    return p.split("[")[0]


def region_dir(world):
    for p in (world / "dimensions/minecraft/overworld/region", world / "region"):
        if p.exists():
            return p
    sys.exit(f"sem pasta de região em {world}")


def scan_chunk(c, wanted, any_y=False):
    """Posições absolutas dos blocos pedidos e os biomas (células 4x4x4) de Y 64 para cima (ou de todas as alturas)."""
    found, section_biomes = [], []
    x0, z0 = c["xPos"] * 16, c["zPos"] * 16
    for sec in c.get("sections", []):
        y = sec.get("Y")
        bs = sec.get("block_states")
        if bs:
            pal = [_nome(p) for p in bs["palette"]]
            hit = {i for i, n in enumerate(pal) if n in wanted}
            if hit and len(pal) > 1:
                bits = max(4, math.ceil(math.log2(len(pal))))
                for j, v in enumerate(unpack(bs["data"], bits, 4096)):
                    if v in hit:
                        found.append((x0 + (j & 15), y * 16 + (j >> 8), z0 + ((j >> 4) & 15), pal[v]))
        if y is not None and (any_y or y >= 4) and sec.get("biomes"):  # Y 64 para cima (ou tudo com --any-y)
            bpal = [_nome(b) for b in sec["biomes"]["palette"]]
            if len(bpal) == 1:
                section_biomes.append(bpal[0])
            else:
                bits = math.ceil(math.log2(len(bpal)))
                section_biomes.extend(bpal[i] for i in unpack(sec["biomes"]["data"], bits, 64))
    return found, section_biomes


def components(positions):
    left, sizes = set(positions), []
    while left:
        stack, n = [left.pop()], 0
        while stack:
            x, y, z = stack.pop()
            n += 1
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    for dz in (-1, 0, 1):
                        q = (x + dx, y + dy, z + dz)
                        if q in left:
                            left.remove(q)
                            stack.append(q)
        sizes.append(n)
    return sizes


def main():
    args = sys.argv[1:]
    opts = {}
    any_y = "--any-y" in args  # biomas de caverna: o chunk é do grupo se o bioma aparece em qualquer altura
    if any_y:
        args.remove("--any-y")
    while "--blocks" in args or "--biomes" in args:
        i = next(i for i, a in enumerate(args) if a in ("--blocks", "--biomes"))
        opts[args[i]] = set(args[i + 1].split(","))
        del args[i:i + 2]
    world = Path(args[0])
    cx0, cz0, cx1, cz1 = map(int, args[1:5])
    wanted, group = opts["--blocks"], opts.get("--biomes", set())
    reg = region_dir(world)
    chunks, counts, pos = Counter(), {"grupo": Counter(), "fora": Counter()}, {"grupo": [], "fora": []}
    biomes = Counter()
    for rx in range(cx0 >> 5, (cx1 >> 5) + 1):
        for rz in range(cz0 >> 5, (cz1 >> 5) + 1):
            path = reg / f"r.{rx}.{rz}.mca"
            if not path.exists():
                continue
            for c in chunks_in_region(path):
                if not (cx0 <= c.get("xPos") <= cx1 and cz0 <= c.get("zPos") <= cz1) or c.get("Status") != "minecraft:full":
                    continue
                found, cells = scan_chunk(c, wanted, any_y)
                # biomas 3D: o chunk conta como "grupo" se algum bioma do grupo ocupa >= 1/4 das células altas
                in_group = [b for b in cells if b in group]
                g = "grupo" if cells and (in_group if any_y else len(in_group) * 4 >= len(cells)) else "fora"
                biome = Counter(in_group or cells).most_common(1)[0][0] if cells else None
                chunks[g] += 1
                biomes[biome] += 1
                counts[g].update(n for *_, n in found)
                pos[g].extend((x, y, z) for x, y, z, _ in found)
    print(f"chunks {cx0},{cz0}..{cx1},{cz1} | biomas (Y>=64): {dict(biomes.most_common(8))}")
    for g in ("grupo", "fora"):
        n = chunks[g]
        if not n:
            continue
        sizes = components(pos[g])
        buckets = Counter("1" if s == 1 else "2-5" if s <= 5 else "6-15" if s <= 15 else "16+" for s in sizes)
        per = ", ".join(f"{b}: {counts[g][b] / n:.2f}" for b in sorted(wanted))
        print(f"  {g}: {n} chunks | por chunk: {per}")
        print(f"         ocorrências/chunk {len(sizes) / n:.2f} | por tamanho {dict(buckets)} "
              f"(16+ por chunk {buckets['16+'] / n:.3f})")


if __name__ == "__main__":
    main()
