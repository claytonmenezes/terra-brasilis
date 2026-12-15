#!/usr/bin/env python3
"""Manda comandos ao servidor local por RCON e imprime as respostas.

Uso: python3 tools/rcon.py "comando 1" "comando 2" ...
Servidor: ./gradlew runServer (RCON ligado em run/server.properties).
"""
import sys
from locate_biome import Rcon, props

def main():
    p = props()
    r = Rcon(int(p["rcon.port"]), p["rcon.password"])
    for text in sys.argv[1:]:
        print(f"> {text}\n{r.cmd(text)}", flush=True)

if __name__ == "__main__":
    main()
