---
navigation:
  title: O Saci
  icon: saci_hat
  position: 20
item_ids:
  - saci_hat
  - saci_bottle
  - saci_spawn_egg
---

# O Saci

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:grass_block" y="-1" />
  <Entity id="terrabrasilis:saci" data="{NoAI:1b}" />
</GameScene>

*Um moleque de uma perna só, gorro vermelho e cachimbo, que anda em redemoinhos e vive de aprontar. Diz a lenda que
quem pega o gorro dele vira seu dono.*

## Onde ele vive

Savanas, florestas e planícies, a qualquer hora do dia. Ele pula na perna única e **nunca machuca ninguém**.

## O roubo

O Saci solto que percebe você (a até 24 blocos) vem pulando e **rouba uma pilha inteira** do seu inventário. Depois
foge por 10 segundos e some num redemoinho, **levando o item para sempre**.

- Ele nunca leva o item que está na sua mão, a armadura nem a mão secundária.
- Bata nele enquanto ele se aproxima e ele foge de mãos vazias.
- Matando, ele larga o que roubou e mais um <ItemLink id="saci_hat" /> comum.
- **Quem veste um Gorro do Saci é deixado em paz.**

## Capturando um Saci

1. Faça uma <ItemLink id="sieve" /> e **arremesse nele**.
2. Ele larga o que roubou e **o gorro voa da cabeça**. Esse gorro fica *ligado* a ele.
3. Ele fica atordoado por **10 segundos**. Pegue o gorro e **vista** (no lugar do capacete, ou no espaço de cabeça do
   Curios).
4. Ele agora é seu servo enquanto você estiver de gorro.

**Cuide do gorro.** Se ninguém estiver vestindo, o Saci procura por ele em 32 blocos em volta: no seu inventário, no
chão, até dentro de baús. Se pegar de volta, ele foge e some.

## Gorro do Saci

<ItemImage id="saci_hat" scale="3" float="left" />

Qualquer Gorro do Saci, ligado ou não, dá a você:

- **Sossego:** os Sacis soltos ignoram você.
- **Dash do redemoinho:** aperte <KeyBind id="key.terrabrasilis.dash" /> para disparar uns 5 blocos na direção em que
  está olhando. Recarrega em 5 segundos.

<br clear="all" />

## O seu servo

Segure <KeyBind id="key.terrabrasilis.saci_commands" /> com o gorro ligado na cabeça para abrir a roda de comandos e
solte em cima de uma ordem.

| Ordem                  | O que ele faz |
|------------------------|---------------|
| **Me segue**           | Segue você e se teleporta para perto se ficar mais de 24 blocos para trás. |
| **Fica aqui**          | Espera naquele lugar. |
| **Apronta com aquele** | Olhe para um bicho antes de abrir a roda. Por até 30 segundos ele rouba o que o bicho segura e joga para você, deixa o bicho lento e fraco, e depois provoca para ser perseguido no seu lugar. |
| **Junta as coisas**    | Recolhe até 9 pilhas de itens caídos a até 12 blocos e larga aos seus pés. |
| **Pra garrafa**        | Entra numa garrafa de vidro vazia do seu inventário. |

Atacar ele não ataca: *"o Saci não machuca ninguém."*

Saci é Saci. De vez em quando, com você por perto, ele troca dois itens da sua barra de atalhos, apaga uma tocha
próxima, ou só ri da sua cara.

Se outra coisa que não você quase o matar, ele some e volta para o seu lado um minuto depois, com a vida cheia.

## Saci na Garrafa

<ItemImage id="saci_bottle" scale="3" float="left" />

Use uma garrafa de vidro vazia no seu servo (ou a ordem da roda) para carregá-lo em segurança. Use a garrafa num bloco
para soltar o mesmo Saci; a garrafa de vidro volta para você.

<br clear="all" />
