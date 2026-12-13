---
navigation:
  title: Água — Iara
  icon: tourmaline
  position: 50
item_ids:
  - tourmaline
  - tourmaline_gravel
  - tourmaline_cluster
  - tourmaline_block
  - iara_comb
  - iara_spawn_egg
---

# Água — a Iara

<GameScene zoom={4} interactive={true}>
  <Block id="minecraft:stone" y="-1" />
  <Block id="minecraft:water" x="1" y="-1" />
  <Block id="minecraft:water" z="1" y="-1" />
  <Block id="minecraft:water" x="1" z="1" y="-1" />
  <Entity id="terrabrasilis:iara" data="{NoAI:1b,IaraState:SEATED}" />
</GameScene>

*A mãe-d'água. Ao entardecer ela senta numa pedra da beira do rio, penteia os cabelos e canta. Quem ouve entra na
água e não é mais visto.*

## Turmalina

<Row>
  <BlockImage id="tourmaline_gravel" scale="2" />
  <BlockImage id="tourmaline_cluster" scale="2" />
  <ItemImage id="tourmaline" scale="2" />
</Row>

- **Leito dos rios:** no fundo dos rios há manchas de cascalho com turmalina, com cristais crescendo em cima. O
  cascalho dá 1 turmalina; os cristais dão 2–4 com picareta.
- **Garimpo:** lave cascalho com a <ItemLink id="sieve" /> dentro de um rio: 5% por cascalho.

## O encontro

Fique perto de um **rio** entre o **entardecer e a meia-noite**. Às vezes ela aparece numa pedra da margem, a 20–40
blocos de você, cantando. À meia-noite ela mergulha e some. No Pacífico ela nunca aparece.

## O canto

A até **24 blocos** do canto, uma barra turquesa enche acima da sua barra de experiência. Leva **10 segundos**.

**Cheia, você está encantado:** seus pés levam você até ela. Chegando a 2 blocos, **ela agarra você**, mostra o que é
de verdade e arrasta para o fundo para afogar.

**Para resistir ao canto:**

- Saia do alcance antes de a barra encher; ela esvazia em 5 segundos.
- **Levar dano** de qualquer coisa quebra o encanto.
- **Ferir a Iara** (uma flecha basta) faz ela se calar por 5 segundos.

**Para se soltar:** ela precisa levar **3 golpes** de qualquer jogador. Você sai tonto, e ela vem atrás.

Com a Iara não há paz. O pente só se tira à força.

## A luta

- **Vida 120**, com barra de chefe azul.
- Ela só persegue quem está **dentro da água**, e ali é mais rápida do que você nada.
- **Em terra ela é lenta.** Se não houver ninguém na água, volta para a pedra e canta de novo.

**O que ajuda:**

- Lute da margem, de arco, ou atraia para a terra.
- Armas da [Mata](mata.md) dão +50% de dano nela.
- O set completo de Água não se afoga e faz o canto levar o dobro do tempo.

**Recompensa:** 1 <ItemLink id="iara_comb" />.

## Poderes da Água

<Row>
  <ItemImage id="iara_comb" scale="2" />
  <ItemImage id="tourmaline" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=water" scale="2" />
  <ItemImage id="niobium_steel_boots" components="terrabrasilis:element=water" scale="2" />
</Row>

| Peça | Poder |
|---|---|
| Espada, machado, Facão | Todo golpe **apaga o fogo** do alvo e o deixa **lento por 3 segundos**. +50% de dano em criaturas do fogo. |
| Picareta, pá, machado, enxada, Facão | **Mineram em velocidade normal debaixo d'água**, mesmo boiando. |
| Cada peça de armadura | **+25% de velocidade de nado** e uns 15 segundos a mais de fôlego. |
| Botas | **Pés frios:** a lava parada debaixo de você endurece numa Crosta de Lava em que dá para andar. Ela racha e derrete de novo em poucos segundos; não pare. |
| Set completo | **Você não se afoga** e **enxerga bem debaixo d'água**. |
