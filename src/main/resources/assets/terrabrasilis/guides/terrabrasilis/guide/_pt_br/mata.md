---
navigation:
  title: Mata — Curupira
  icon: alexandrite
  position: 60
item_ids:
  - alexandrite
  - alexandrite_ore
  - deepslate_alexandrite_ore
  - alexandrite_block
  - curupira_seed
  - offering_basket
  - curupira_spawn_egg
---

# Mata — o Curupira

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:moss_block" y="-1" />
  <Entity id="terrabrasilis:curupira" data="{NoAI:1b}" />
</GameScene>

*Um menino de cabelo de fogo e pés virados para trás, para que o rastro leve o caçador para o lado errado. Protege as
árvores e os bichos, e é generoso com quem respeita a mata.*

## Alexandrita

<Row>
  <BlockImage id="alexandrite_ore" scale="2" />
  <ItemImage id="alexandrite" scale="2" />
</Row>

- **Onde:** só nas **cavernas verdejantes**. Picareta de ferro ou melhor; Fortuna funciona.
- Uma gema que muda de cor: no inventário ela é **verde de dia e vermelha à noite**.
- O Curupira também dropa.

## A Árvore Oca

<GameScene zoom={1.6} interactive={true}>
  <ImportStructure src="hollow_tree.nbt" />
</GameScene>

Ele mora dentro de uma grande árvore oca, rara, em **selvas e florestas escuras**.

Antes da árvore você acha as **pegadas**. Trilhas delas se espalham até 40 blocos da árvore, e **toda pegada aponta
para longe dela**. Os pés dele são virados: **ande contra as pegadas** para chegar até ele.

Ele aparece quando você chega a 12 blocos da árvore.

## O caminho da paz

Leve para ele uma <ItemLink id="offering_basket" />: mel, frutinhas doces, frutinhas brilhantes e pão num cesto de
tábuas.

<RecipeFor id="offering_basket" />

Com a cesta na mão, use nele a até 4 blocos. Ele pega a cesta, deixa uma <ItemLink id="curupira_seed" /> e some num
redemoinho de folhas.

- **Uma oferenda por árvore por dia.**
- Enquanto você segura a cesta, ele fica calmo.
- A cesta também é comida. Se você comer, fica sem o que oferecer.

## De mãos vazias

Fique perto dele **sem** a cesta e uma barra enche acima da sua barra de experiência, do verde para o vermelho. Leva
**10 segundos**. Afastando-se mais de 16 blocos, ela esvazia.

**Bater nele, ou quebrar um tronco ou uma folha perto dele, começa a luta na hora.**

## A luta

- **Vida 100**, com barra de chefe verde. Ele é mais rápido do que você.
- **Camuflagem:** perto de folhas ele fica quase invisível; só as folhas caindo o denunciam. **Lute em campo
  aberto.**
- **Raízes:** a cada 8 segundos ele prende você no chão por 2 segundos.
- **Com metade da vida** ele chama duas jaguatiricas e um lobo. Eles vão embora quando a luta acaba.
- Fuja para mais de 32 blocos e ele deixa você ir.
- Mesmo no meio da luta, ele ainda aceita a oferenda.

**Recompensa:** 1 <ItemLink id="curupira_seed" /> e 1–2 <ItemLink id="alexandrite" />. Depois de derrotado ele some
pelo resto daquele dia.

## Poderes da Mata

<Row>
  <ItemImage id="curupira_seed" scale="2" />
  <ItemImage id="alexandrite" scale="2" />
  <ItemImage id="niobium_steel_axe" components="terrabrasilis:element=mata" scale="2" />
  <ItemImage id="niobium_steel_helmet" components="terrabrasilis:element=mata" scale="2" />
</Row>

| Peça | Poder |
|---|---|
| Espada, machado, Facão | **Enraizar:** todo golpe prende o alvo no lugar por 1 segundo (as guardiãs só ficam lentas). +50% de dano em criaturas da água. |
| Machado | **Corta e replanta:** derrubar a árvore pela base planta no lugar uma muda da mesma espécie. |
| Enxada, pá | Use no chão para **fazer crescer todas as plantas** a até 2 blocos, como farinha de osso. Recarrega em 3 segundos. |
| Cada peça de armadura | **Fotossíntese:** sob o sol aberto, recupera 1 de fome a cada 20 segundos por peça. |
| Set completo | **Regeneração** sob o sol, **imune a veneno**, sem dano de cacto nem de arbusto de frutinhas. A barra do Curupira enche na metade da velocidade e as raízes dele prendem você por só 1 segundo. |
