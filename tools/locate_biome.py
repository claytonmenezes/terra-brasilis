#!/usr/bin/env python3
"""Mede a raridade de um bioma: pede ao servidor local (RCON) o mais próximo a partir de uma grade de pontos.

Uso: python3 tools/locate_biome.py terrabrasilis:cuca_swamp [passo=4000] [lado=5]
Servidor: ./gradlew runServer com um level-name novo em run/server.properties (RCON ligado).
"""
import re, socket, struct, sys

def props(path="run/server.properties"):
    return dict(l.strip().split("=", 1) for l in open(path) if "=" in l and not l.startswith("#"))

class Rcon:
    def __init__(self, port, password):
        self.s = socket.create_connection(("127.0.0.1", port), timeout=120)
        self.send(3, password)
    def send(self, kind, body):
        data = struct.pack("<ii", 1, kind) + body.encode() + b"\0\0"
        self.s.sendall(struct.pack("<i", len(data)) + data)
        size = struct.unpack("<i", self._read(4))[0]
        return self._read(size)[8:-2].decode(errors="replace")
    def _read(self, n):
        out = b""
        while len(out) < n:
            chunk = self.s.recv(n - len(out))
            if not chunk:
                raise ConnectionError("servidor fechou a conexão")
            out += chunk
        return out
    def cmd(self, text):
        return self.send(2, text)

def main():
    biome = sys.argv[1]
    step = int(sys.argv[2]) if len(sys.argv) > 2 else 4000
    side = int(sys.argv[3]) if len(sys.argv) > 3 else 5
    p = props()
    r = Rcon(int(p["rcon.port"]), p["rcon.password"])
    dists, missing = [], 0
    for ix in range(side):
        for iz in range(side):
            x, z = (ix - side // 2) * step, (iz - side // 2) * step
            ans = r.cmd(f"execute in minecraft:overworld positioned {x} 64 {z} run locate biome {biome}")
            m = re.search(r"\((\d+) blocks? away\)", ans)
            if m:
                dists.append(int(m.group(1)))
            else:
                missing += 1
            print(f"{x:>7} {z:>7}  {m.group(1) if m else 'não achou: ' + ans[:60]}", flush=True)
    dists.sort()
    if dists:
        print(f"\n{biome}: {len(dists)} achados, {missing} sem resultado; "
              f"distância mediana {dists[len(dists) // 2]}, média {sum(dists) // len(dists)}, máx {dists[-1]}")
    else:
        print(f"\n{biome}: nenhum achado em {missing} pontos")

if __name__ == "__main__":
    main()
