---
navigation:
  title: Fogo — Boitatá
  icon: topaz
  position: 40
item_ids:
  - topaz
  - topaz_ore
  - topaz_cluster
  - topaz_block
  - boitata_eye
  - boitata_spawn_egg
---

# Fogo — o Boitatá

<GameScene zoom={1.5} interactive={true}>
  <Entity id="terrabrasilis:boitata" data="{NoAI:1b}" rotationY="-110" />
</GameScene>

*Uma cobra de fogo vivo, coberta com os olhos de tudo o que já devorou. Sai à noite para castigar quem queima e
derruba a mata.*

## Topázio

<Row>
  <BlockImage id="topaz_ore" scale="2" />
  <BlockImage id="topaz_cluster" scale="2" />
  <ItemImage id="topaz" scale="2" />
</Row>

- **Onde:** montanhas e colinas varridas pelo vento. Olhe a **rocha exposta**: paredões e bocas de caverna perto da
  superfície têm cristais dourados crescendo na rocha com topázio. Mais fundo, **geodos** fechados se escondem na
  pedra maciça.
- **Cristais:** 2–4 topázios com picareta. **Rocha:** 1 topázio, picareta de ferro ou melhor. Fortuna funciona nos
  dois.

## A ira da mata

O Boitatá não se procura. **Ele vem atrás de você.**

Em florestas, selvas e taigas, a terra conta o que você faz:

| Ato | Ira |
|---|---|
| Quebrar um tronco | +1 |
| Acender fogo ou derramar lava junto de troncos ou folhas | +15 |

A ira baixa 1 ponto por minuto. Quando passa de **60** aparece *"A mata está furiosa…"*. Se você ainda estiver na
mata quando a **noite** cair, um Boitatá surge a 20–30 blocos e caça você.

Depois que ele vem, a mata fica calma por dois dias do jogo.

## A luta

- **Vida 150**, com barra de chefe vermelha. Fogo não o fere.
- **De longe** ele cospe uma bola de fogo a cada 3 segundos.
- **De perto** dá o bote e morde, 8 de dano, e põe fogo em você por 4 segundos.
- Deixa um **rastro de fogo** por onde rasteja, mas nunca queima as árvores.
- **Abaixo de metade da vida fica enfurecido:** as bolas de fogo vêm duas vezes mais rápido e o rastro se espalha.
- **Ao amanhecer ele se enterra e some**, e não deixa nada.

**O que ajuda:**

- Armas de [Água](water.md) dão +50% de dano nele, e o deixam lento.
- Cada peça de armadura de Fogo corta 20% do dano de fogo. O set completo deixa você imune ao fogo, mas a mordida
  ainda machuca.
- Acerte qualquer parte do corpo comprido: tudo conta.

**Recompensa:** 1–2 <ItemLink id="boitata_eye" />.

## Poderes do Fogo

<Row>
  <ItemImage id="boitata_eye" scale="2" />
  <ItemImage id="topaz" scale="2" />
  <ItemImage id="niobium_steel_pickaxe" components="terrabrasilis:element=fire" scale="2" />
  <ItemImage id="niobium_steel_chestplate" components="terrabrasilis:element=fire" scale="2" />
</Row>

| Peça | Poder |
|---|---|
| Espada, machado, Facão | Todo golpe põe **fogo no alvo por 4 segundos**. |
| Picareta, pá, machado, enxada, Facão | **Fundição automática:** o que você minera já cai fundido (minério de ferro vira lingote, areia vira vidro, tronco vira carvão vegetal). A Fortuna continua multiplicando. O Toque Suave desliga. |
| Cada peça de armadura | **−20%** de dano de fogo, lava, magma e bolas de fogo. |
| Set completo | **Imune** a fogo e lava. |
