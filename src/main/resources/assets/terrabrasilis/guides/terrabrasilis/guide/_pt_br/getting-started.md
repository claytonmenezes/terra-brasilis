---
navigation:
  title: Começando
  icon: niobium_steel_ingot
  position: 10
item_ids:
  - raw_niobium
  - niobium_ingot
  - niobium_steel_ingot
  - niobium_ore
  - deepslate_niobium_ore
  - raw_niobium_block
  - niobium_block
  - niobium_steel_block
  - niobium_steel_sword
  - niobium_steel_pickaxe
  - niobium_steel_axe
  - niobium_steel_shovel
  - niobium_steel_hoe
  - niobium_steel_machete
  - niobium_steel_helmet
  - niobium_steel_chestplate
  - niobium_steel_leggings
  - niobium_steel_boots
  - sieve
---

# Começando

Tudo neste mod é feito de **Aço de Nióbio**. Sozinho ele fica entre o ferro e o diamante. O valor de verdade é que
ele é o único metal que aceita a [infusão de um elemento](elements.md).

## 1. Ache nióbio

<Row>
  <BlockImage id="niobium_ore" scale="2" />
  <BlockImage id="deepslate_niobium_ore" scale="2" />
</Row>

- **Onde:** em qualquer lugar do Mundo Superior, do Y −48 ao Y 32, mais comum por volta do **Y −8**. As savanas têm
  veios extras do Y −16 até o Y 64.
- **Ferramenta:** **picareta de ferro** ou melhor.
- **Drop:** <ItemLink id="raw_niobium" />. Fortuna funciona; Toque Suave entrega o bloco do minério.

## 2. Funda no alto-forno

O nióbio bruto **só derrete no Alto-forno**. A fornalha comum não aceita.

<Recipe id="niobium_ingot_from_blasting_raw_niobium" />

## 3. Faça a liga

Um <ItemLink id="niobium_ingot" /> e três lingotes de ferro, em qualquer posição da grade, dão **quatro**
<ItemLink id="niobium_steel_ingot" />.

<RecipeFor id="niobium_steel_ingot" />

## 4. Forje o equipamento

As ferramentas, a espada e a armadura usam os formatos de sempre do jogo, com lingotes de Aço de Nióbio.

<ItemGrid>
  <ItemIcon id="niobium_steel_sword" />
  <ItemIcon id="niobium_steel_pickaxe" />
  <ItemIcon id="niobium_steel_axe" />
  <ItemIcon id="niobium_steel_shovel" />
  <ItemIcon id="niobium_steel_hoe" />
  <ItemIcon id="niobium_steel_machete" />
  <ItemIcon id="niobium_steel_helmet" />
  <ItemIcon id="niobium_steel_chestplate" />
  <ItemIcon id="niobium_steel_leggings" />
  <ItemIcon id="niobium_steel_boots" />
</ItemGrid>

|                              | Ferro   | Aço de Nióbio | Diamante |
|------------------------------|---------|---------------|----------|
| Durabilidade da ferramenta   | 250     | **750**       | 1561     |
| Velocidade de mineração      | 6       | **7**         | 8        |
| Dano da espada               | 6       | **6,5**       | 7        |
| Armadura (da cabeça aos pés) | 2/6/5/2 | **2/7/6/2**   | 3/8/6/3  |
| Resistência da armadura      | 0       | **1**         | 2        |
| Encantabilidade (ferramenta) | 14      | **16**        | 10       |

O Aço de Nióbio minera o que o ferro minera (obsidiana não). Conserta na bigorna com os próprios lingotes, e o
<ItemLink id="niobium_steel_block" /> serve de base de sinalizador.

## O Facão

<ItemImage id="niobium_steel_machete" scale="3" float="left" />

Uma lâmina rápida (5,5 de dano, velocidade de ataque 2,0) que aceita os encantamentos de espada. Também abre caminho
no mato: folhas, cipós, grama, samambaias, teias e parecidos quebram na hora, e cada golpe leva junto **o cubo
inteiro de 3×3×3** em volta do bloco. Agachado, corta um bloco só.

<br clear="all" />

<RecipeFor id="niobium_steel_machete" />

## A Peneira

<ItemImage id="sieve" scale="3" float="left" />

Uma ferramenta simples com dois serviços.

**Arremesse** (mão principal, tecla de usar) para [capturar um Saci](saci.md). Se errar, ela cai no chão e dá para
pegar de novo.

**Garimpe:** segure a peneira na **mão secundária** e cascalho na mão principal, fique **dentro da água** e segure a
tecla de usar. A cada 2 segundos um cascalho é lavado.

<br clear="all" />

<RecipeFor id="sieve" />

| Achado no cascalho                      | Chance |
|-----------------------------------------|--------|
| Sílex                                   | 25%    |
| Pepita de ferro                         | 18%    |
| Pepita de ouro                          | 10%    |
| Turmalina (**só em biomas de rio**)     | 5%     |
| Areia                                   | 3%     |
| Bola de argila                          | 3%     |
| Nióbio bruto                            | 1%     |
| Nada                                    | 35% (40% longe dos rios) |
