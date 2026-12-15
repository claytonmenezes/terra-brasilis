#!/usr/bin/env python3
"""Gera a estrutura de GameTest terrabrasilis:empty_8x8 (8x8x8, piso de pedra em y=0).

Uso: python3 tools/make_empty_structure.py <saida.nbt> [data_version]
Somente stdlib: escreve NBT (big-endian) comprimido com gzip.
"""
import gzip
import struct
import sys

TAG_END, TAG_INT, TAG_STRING, TAG_LIST, TAG_COMPOUND = 0, 3, 8, 9, 10


def name(n: str) -> bytes:
    b = n.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def payload(tag: int, value) -> bytes:
    if tag == TAG_INT:
        return struct.pack(">i", value)
    if tag == TAG_STRING:
        return name(value)
    if tag == TAG_LIST:
        elem_tag, items = value
        out = struct.pack(">bi", elem_tag if items else TAG_END, len(items))
        return out + b"".join(payload(elem_tag, i) for i in items)
    if tag == TAG_COMPOUND:
        out = b""
        for key, (t, v) in value.items():
            out += struct.pack(">b", t) + name(key) + payload(t, v)
        return out + struct.pack(">b", TAG_END)
    raise ValueError(tag)


def main() -> None:
    out_path = sys.argv[1]
    data_version = int(sys.argv[2]) if len(sys.argv) > 2 else 4700
    # tamanho opcional: X Y Z (padrão 8 8 8); o chão de pedra ocupa a camada Y 0
    sx, sy, sz = (int(v) for v in sys.argv[3:6]) if len(sys.argv) > 5 else (8, 8, 8)
    blocks = [
        (TAG_COMPOUND, {"pos": (TAG_LIST, (TAG_INT, [x, 0, z])), "state": (TAG_INT, 0)})
        for x in range(sx) for z in range(sz)
    ]
    root = {
        "DataVersion": (TAG_INT, data_version),
        "size": (TAG_LIST, (TAG_INT, [sx, sy, sz])),
        "palette": (TAG_LIST, (TAG_COMPOUND, [{"Name": (TAG_STRING, "minecraft:stone")}])),
        "blocks": (TAG_LIST, (TAG_COMPOUND, [b[1] for b in blocks])),
        "entities": (TAG_LIST, (TAG_COMPOUND, [])),
    }
    data = struct.pack(">b", TAG_COMPOUND) + name("") + payload(TAG_COMPOUND, root)
    with gzip.open(out_path, "wb") as f:
        f.write(data)


if __name__ == "__main__":
    main()
