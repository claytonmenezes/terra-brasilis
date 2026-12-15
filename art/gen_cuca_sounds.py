"""Sons próprios da Cuca, sintetizados do zero (sem amostra de ninguém, sem serviço pago):
  - entity.cuca.lullaby: a cantiga (caixinha de música desafinada + um murmúrio), ~4,4 s, o tempo do aviso;
  - entity.cuca.death: o grito dela morrendo, ~1,8 s;
  - ambient.cuca_swamp.loop: o pântano dela (zumbido grave, sapos, grilos, bolhas), 16 s em laço sem emenda.

Uso: python3 art/gen_cuca_sounds.py     (precisa do ffmpeg com libvorbis)
"""
import math
import random
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

SR = 44100
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/terrabrasilis/sounds"
TAU = 2 * math.pi


def save(name, samples):
    peak = max(1e-9, max(abs(s) for s in samples))
    data = struct.pack(f"<{len(samples)}h", *(int(max(-1, min(1, s / peak * 0.89)) * 32767) for s in samples))
    dest = OUT / name
    dest.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as d:
        w = wave.open(f"{d}/a.wav", "wb")
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(data)
        w.close()
        subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", f"{d}/a.wav", "-c:a", "libvorbis", "-q:a", "4", "-ac", "1",
                        "-map_metadata", "-1", str(dest)], check=True)
    print(f"{name}: {len(samples) / SR:.2f} s, {dest.stat().st_size // 1024} KiB")


def note(freq):
    return 440 * 2 ** ((freq - 69) / 12)


def lullaby():
    rnd = random.Random(7)
    n = int(SR * 4.4)
    out = [0.0] * n
    # "Na-na ne-ném / que a Cu-ca / vem pe-gar": o balanço de terça menor das cantigas de ninar, em lá menor
    tune = [(76, .32), (76, .32), (72, .5), (76, .32), (76, .32), (72, .5), (74, .3), (74, .3), (71, .42), (69, .9)]
    t = 0.12
    for midi, dur in tune:
        f = note(midi) * (1 + rnd.uniform(-0.004, 0.004))          # caixinha velha: cada nota um fio fora
        i0 = int(t * SR)
        for i in range(int(1.6 * SR)):
            if i0 + i >= n:
                break
            x = i / SR
            env = math.exp(-x * 3.2) * min(1, x * 400)
            out[i0 + i] += env * (math.sin(TAU * f * x) + 0.42 * math.sin(TAU * f * 3.01 * x) * math.exp(-x * 6)
                                  + 0.2 * math.sin(TAU * f * 5.4 * x) * math.exp(-x * 12)) * 0.5
        # o murmúrio dela, uma oitava e meia abaixo, com vibrato
        fv = note(midi - 19)
        for i in range(int(dur * SR)):
            if i0 + i >= n:
                break
            x = i / SR
            ph = TAU * fv * x + 0.9 * math.sin(TAU * 5.2 * x)
            env = min(1, x * 12) * min(1, (dur - x) * 10)
            out[i0 + i] += env * 0.16 * (math.sin(ph) + 0.5 * math.sin(2 * ph) + 0.33 * math.sin(3 * ph) + 0.12 * math.sin(5 * ph))
        t += dur
    for d, g in ((0.11, 0.35), (0.19, 0.25), (0.31, 0.18)):          # eco de caverna
        k = int(d * SR)
        for i in range(n - 1, k - 1, -1):
            out[i] += out[i - k] * g
    for i in range(int(0.5 * SR)):                                    # some no fim
        out[n - 1 - i] *= i / (0.5 * SR)
    return out


def death():
    rnd = random.Random(3)
    n = int(SR * 1.8)
    out, ph, lp = [], 0.0, 0.0
    for i in range(n):
        x = i / n
        f = 620 * (1 - x) ** 1.6 + 70                                  # grito que desce até um ronco
        f *= 1 + 0.06 * math.sin(TAU * 23 * i / SR)                    # garganta tremendo
        ph += TAU * f / SR
        voz = sum(math.sin(ph * h) / h for h in (1, 2, 3, 4, 5, 7))
        lp += (rnd.uniform(-1, 1) - lp) * 0.25
        env = min(1, i / (0.02 * SR)) * (1 - x) ** 0.8
        out.append(env * (voz * 0.6 + lp * (0.5 + 0.9 * x)))
    return out


def swamp():
    rnd = random.Random(11)
    T = 16.0
    n = int(SR * T)
    out = [0.0] * n
    for i in range(n):                                                 # zumbido grave e os dois grilos
        x = i / SR
        s = 0.10 * (0.6 + 0.4 * math.sin(TAU * x / 8)) * (math.sin(TAU * 55 * x) + 0.6 * math.sin(TAU * 82.5 * x))
        a = x % 0.5
        if a < 0.11:
            s += 0.030 * math.sin(TAU * 4200 * x) * (0.5 - 0.5 * math.cos(TAU * 27.27 * a))
        b = (x + 0.23) % 0.8
        if b < 0.15:
            s += 0.022 * math.sin(TAU * 4810 * x) * (0.5 - 0.5 * math.cos(TAU * 20 * b))
        out[i] = s

    def add(t0, dur, fn):
        i0 = int(t0 * SR)
        for i in range(int(dur * SR)):
            out[(i0 + i) % n] += fn(i / SR, dur)

    for t0, base, amp in ((1.3, 170, .22), (1.95, 150, .18), (5.2, 120, .26), (9.7, 185, .2), (10.25, 190, .2), (10.8, 165, .22),
                          (13.9, 110, .24), (7.4, 240, .1), (15.2, 230, .09)):       # sapos: roncos pulsados
        add(t0, 0.38, lambda x, d, b=base, a=amp: a * math.sin(math.pi * x / d) ** 0.7 * (0.55 + 0.45 * math.sin(TAU * 34 * x))
            * (math.sin(TAU * b * x) + 0.7 * math.sin(TAU * b * 2.5 * x) + 0.4 * math.sin(TAU * b * 4.1 * x)) * 0.5)
    for t0 in (3.1, 3.4, 6.6, 8.9, 12.2, 12.35, 14.8):                 # bolhas no lodo
        f0 = rnd.uniform(260, 420)
        add(t0, 0.09, lambda x, d, f=f0: 0.16 * math.sin(math.pi * x / d) * math.sin(TAU * (f + 5200 * x) * x))
    bed, lp = [], 0.0                                                   # ar parado: ruído bem abafado, emendado nas pontas
    extra = int(SR * 1.0)
    for i in range(n + extra):
        lp += (rnd.uniform(-1, 1) - lp) * 0.02
        bed.append(lp)
    for i in range(n):
        v = bed[i]
        if i < extra:
            k = i / extra
            v = bed[i] * k + bed[n + i] * (1 - k)
        out[i] += v * 0.9
    return out


if __name__ == "__main__":
    # A cantiga e o grito de morte sintetizados aqui foram recusados pelo usuário (14/12): os do jogo agora são
    # gerados (voz de ópera e rugido), com as fontes em art/sons-cuca/ e a conversão descrita no LEIAME de lá.
    save("ambient/cuca_swamp_loop.ogg", swamp())
