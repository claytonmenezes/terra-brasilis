# Sons da Cuca gerados (ElevenLabs, efeitos sonoros v3)

- `cantiga.mp3`: soprano de ópera cantando uma cantiga de ninar sem palavras, numa caverna. Vira `sounds/cuca/lullaby.ogg`.
- `rugido.mp3`: rugido feroz de dor. Vira `sounds/cuca/death.ogg`.
- `*-opcao2.mp3`: a segunda tomada de cada, guardada para troca.

Conversão (mono, 44,1 kHz, Vorbis):

    ffmpeg -i cantiga.mp3 -af "afade=t=out:st=4.5:d=0.5,loudnorm=I=-16:TP=-1.5" -ar 44100 -ac 1 -c:a libvorbis -q:a 5 lullaby.ogg
    ffmpeg -i rugido.mp3 -af "afade=t=out:st=2.7:d=0.3,loudnorm=I=-14:TP=-1.5" -ar 44100 -ac 1 -c:a libvorbis -q:a 5 death.ogg

O ambiente do pântano continua sintetizado por `art/gen_cuca_sounds.py`.
