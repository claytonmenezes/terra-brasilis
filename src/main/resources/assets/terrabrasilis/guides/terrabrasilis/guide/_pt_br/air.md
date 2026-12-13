---
navigation:
  title: Ar — Matinta Pereira
  icon: opal
  position: 70
item_ids:
  - opal
  - opal_ore
  - deepslate_opal_ore
  - opal_block
  - matinta_feather
  - rope_tobacco
  - matinta_spawn_egg
---

# Ar — a Matinta Pereira

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:coarse_dirt" y="-1" />
  <Entity id="terrabrasilis:matinta" data="{NoAI:1b}" />
</GameScene>

*De noite ela é um pássaro escuro que pousa perto das casas e assobia sem parar. Quem quer dormir promete fumo. De
manhã, uma velha bate à porta para buscar o que foi prometido.*

## Opala

<Row>
  <BlockImage id="opal_ore" scale="2" />
  <ItemImage id="opal" scale="2" />
</Row>

- **Onde:** só nas **savanas e nos badlands**, da altura −16 até a 96. Os veios são pequenos.
- Picareta de ferro ou melhor; Fortuna funciona.
- A Matinta também dropa.

## Ela vem até você

Você não procura a Matinta: **ela visita**. Para isso você precisa ter uma **cama** a até 48 blocos e estar no Mundo
Superior, de noite, em sobrevivência.

- Nas **3 primeiras noites** no mundo ela não aparece.
- Depois disso, cada noite tem **20% de chance** de visita, e a chance sobe **10 pontos a cada noite sem visita**.
- Depois de um encontro ela deixa você em paz por **5 noites**.
- Jogadores a até 48 blocos uns dos outros recebem uma visita só.

O pássaro pousa a céu aberto, a 8–16 blocos, e assobia. **Enquanto ele estiver ali, ninguém dorme** a até 32 blocos.
Se ninguém prometer nada, ele vai embora ao amanhecer.

## A promessa

Chegue perto e **clique nele com a mão vazia**. Você promete o fumo, ele vai embora e a noite fica em silêncio.

A promessa ensina a receita do <ItemLink id="rope_tobacco" />: três folhas sobre uma linha. Serve samambaia, arbusto
morto, alga seca ou folhas de qualquer árvore.

<RecipeFor id="rope_tobacco" />

## A cobrança

Na **manhã seguinte** uma velha aparece a poucos passos de você, **onde você estiver** no Mundo Superior, e fica
esperando.

- **Pagar:** clique nela com o Fumo de Corda. Ela deixa uma <ItemLink id="matinta_feather" /> e vai embora voando.
  Qualquer jogador pode pagar por você.
- **A dívida segue você.** Afaste-se mais de 32 blocos e ela reaparece ao seu lado. Em outra dimensão ou fora do
  jogo, ela espera a sua próxima manhã no Mundo Superior.
- **Anoiteceu sem pagar, ou alguém bateu nela:** a velha vira bruxa e a luta começa.
- **Fugir da cobrança ou da luta não quita nada:** a bruxa volta na noite seguinte, já lutando.

A dívida só acaba de três jeitos: **pagando, vencendo ou morrendo** para ela.

Bater no pássaro em vez de prometer também começa a luta, sem dívida nenhuma.

## A luta

- **Vida 120**, com barra de chefe branca. Ela voa em volta de você, a 3–6 blocos do chão.
- **Rajada:** a cada 4 segundos, 4 de dano e você sobe uns 6 blocos. A queda machuca mais do que o vento.
- **Assobio:** a cada 12 segundos ela para no ar por 1 segundo. **Um golpe nesse instante cancela.** Se ela termina,
  quem estiver a até 10 blocos fica com Náusea e Lentidão.
- **Mergulho:** depois do assobio ela mergulha em você (7 de dano) e fica **3 segundos no chão**. É a hora de bater.
- **Com metade da vida** ela voa mais rápido e solta três rajadas seguidas.
- Ela não persegue você além de 24 blocos de onde a luta começou. Fique 30 segundos a mais de 48 blocos e ela
  desiste.
- Armas de **Fogo** dão +50% de dano nela.

**Recompensa:** 1 <ItemLink id="matinta_feather" /> e 1–2 <ItemLink id="opal" />.

## Poderes do Ar

<Row>
  <ItemImage id="matinta_feather" scale="2" />
  <ItemImage id="opal" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=air" scale="2" />
  <ItemImage id="niobium_steel_helmet" components="terrabrasilis:element=air" scale="2" />
</Row>

<Recipe id="matinta_feather_duplication" />

| Peça | Poder |
|---|---|
| Espada, machado, Facão | **Rajada:** todo golpe joga o alvo uns 4 blocos para o alto (as guardiãs só são empurradas). +50% de dano em criaturas da mata. |
| Picareta, machado, pá, enxada | **O vento traz:** o que o bloco quebrado dropa, e a experiência, vão direto para o seu inventário. |
| Cada peça de armadura | **Leveza:** −25% de dano de queda por peça. |
| Set completo | **Sem dano de queda** e **pulo duplo**: aperte pular de novo no ar. A rajada da Matinta fere mas não arremessa você, e o assobio dela dura a metade. |
