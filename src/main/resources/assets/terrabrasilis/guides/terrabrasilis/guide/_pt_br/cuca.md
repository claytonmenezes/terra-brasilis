---
navigation:
  title: A Cuca
  icon: cuca_compass
  position: 85
item_ids:
  - cuca_compass
  - cuca_scale
  - cuca_head
---

# A Cuca

<GameScene zoom={3} interactive={true}>
  <Block id="minecraft:mud_bricks" y="-1" />
  <Entity id="terrabrasilis:cuca" data="{NoAI:1b}" />
</GameScene>

*Nana, neném, que a Cuca vem pegar. No fundo de um pântano onde a luz não chega, uma velha bruxa de couro de jacaré
dorme ao lado do caldeirão. Ela manda nos quatro elementos, e a magia dela atravessa até a Armadura Suprema.*

Tudo neste almanaque é preparo para ela. Venha de [Armadura Suprema](supreme.md) completa: sem ela a luta é quase
impossível.

## O Pântano da Cuca

Um bioma raro e escuro, de água turva, lama e árvores retorcidas cobertas de musgo. De noite há mais bruxas, atolados
e aranhas do que em qualquer outro lugar, e **de dia os monstros continuam aparecendo** perto de quem anda por lá.

O bioma só existe em terreno que ainda não foi gerado: num mundo antigo, é preciso ir para longe.

## A Bússola da Cuca

<Row>
  <ItemImage id="minecraft:compass" scale="2" />
  <ItemImage id="topaz" scale="2" />
  <ItemImage id="tourmaline" scale="2" />
  <ItemImage id="alexandrite" scale="2" />
  <ItemImage id="opal" scale="2" />
  <ItemImage id="cuca_compass" scale="2" />
</Row>

**bússola + uma gema de cada elemento (topázio, turmalina, alexandrita e opala), na bancada → Bússola da Cuca**

- A bússola aponta para o **covil mais próximo**. Use-a (botão direito) para procurar de novo; sem covil ao alcance, ela
  gira à toa.
- Ela **não se gasta**: serve para voltar ao covil quantas vezes precisar.

## O covil

Um casebre torto de madeira escura, um por pântano. Dentro dele uma escada em caracol desce até a **caverna-caldeirão**:
um salão redondo de uns 35 blocos de largura, com teto baixo, **quatro pilares** e **quatro nichos**, um de cada
elemento. No centro, o caldeirão. Ao lado dele, a Cuca, dormindo.

Dormindo ela não reage e não leva dano: dá para explorar o covil com calma.

## O despertar

Use um [Coração dos Quatro](supreme.md) **no caldeirão**, de dentro do salão e em modo sobrevivência. O Coração é
**consumido**: quem perde a luta precisa de outro. Como ele pede os quatro moldes das guardiãs, só acorda a Cuca quem já
venceu as quatro.

- A entrada se fecha.
- Enquanto a luta dura **não se quebra nem se coloca bloco** no salão, e **não se sai por teleporte**.
- Se todos morrerem ou saírem, ela volta a dormir **com a vida cheia** e o salão se limpa.
- Vencida, ela não volta naquele covil. Outro pântano tem a sua.

## A magia dela

A Cuca tem **800 de vida** (as guardiãs têm de 100 a 150), mais 50% por jogador além do primeiro.

O dano dela não é fogo, nem afogamento, nem golpe: é magia. **Passa por armadura, escudo, encantamentos e
Resistência**, e nenhuma imunidade elemental vale. Só a Armadura Suprema o reduz, um oitavo por peça.

| | De Suprema completa | Sem ela |
|---|---|---|
| Golpe comum | 1 coração e meio | 3 corações |
| Ataque forte | 3 corações | 6 corações |
| Grande ataque da fase | 4 corações | 8 corações |

Contra ela, os golpes dos quatro só deixam **lenta por um segundo**. Ela não é arremessada, empurrada nem enraizada, o
bônus de +50% contra criaturas elementais não vale, e a Suprema não corta o dano dela pela metade.

Quem chega perto leva o **cajado**: ela o ergue antes de descer, e dá tempo de recuar. De tempos em tempos ela **some e reaparece** em outro ponto do salão.

## A cantiga

Em todas as fases ela para, ergue o cajado e canta. O aviso dura **4 segundos**. Quando o canto fecha:

- quem está **voando cai** e fica **6 segundos sem voo**;
- quem está **no chão e à vista dela adormece**: 3 segundos preso, e um ataque forte em cheio;
- quem está **no chão, atrás de um pilar**, escapa.

Pousar e se esconder é a única resposta certa.

## As quatro fases

A ordem é sempre a mesma, uma fase a cada 200 de vida. Na troca ela fica **3 segundos invulnerável**, o salão muda e o
grande ataque da fase é **mostrado uma vez em versão fraca** (só arranha): aprenda ali.

O grande ataque tem sempre **5 segundos de aviso** na tela, com contagem, e uma saída. Quem cumpre a saída não leva nada; quem não cumpre leva o golpe mais forte da luta.

| Fase | O salão | Ataques | O grande ataque | A saída |
|---|---|---|---|---|
| **Fogo** | poças de fogo que queimam até quem é imune | bolas de fogo lentas que perseguem; rastro de chamas | **Caldeirão transbordando:** uma onda de fogo cobre o chão | estar **3 blocos acima do chão**: voando ou nas escadas de basalto que sobem |
| **Água** | alaga até a cintura; a correnteza puxa para o centro | jato que empurra; bolha que prende | **Maré cheia:** afoga até quem respira debaixo d'água | estar na **bolha de ar** do nicho que brilha |
| **Mata** | raízes espinhentas pelo chão | laço que prende por 4 segundos; espinhos sob os pés de todos | **Abraço da mata:** fecha onde você estava quando o aviso começou | **sair dali**: 4 blocos de distância |
| **Ar** | o vento gira e arrasta; a cantiga vem mais vezes | rajada que arremessa contra a parede; bote por trás | **Olho do furacão:** esmaga tudo fora do centro | ficar a **4 blocos do caldeirão** |

Nada aqui mata de uma vez, mas os erros se somam depressa. Acertar as saídas deixa a luta longa, mas possível.

## A vitória

- **Escama da Cuca:** 6 a 8, saltando do caldeirão. Não queima e não some no chão. Guarde: veja
  [O que vem aí](coming-next.md).
- **Cabeça da Cuca:** o troféu.
- A conquista **Nana, neném** para quem lutou, e o aviso no chat para todo mundo.

<Row>
  <ItemImage id="cuca_scale" scale="2" />
  <ItemImage id="cuca_head" scale="2" />
</Row>
