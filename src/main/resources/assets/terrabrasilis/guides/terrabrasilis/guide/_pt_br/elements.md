---
navigation:
  title: Os Elementos
  icon: minecraft:smithing_table
  position: 30
---

# Os Elementos

O Aço de Nióbio pode guardar o poder de um elemento. Cada elemento tem uma **gema** encontrada no mundo e uma
**criatura guardiã** que carrega o **molde** da infusão.

| Elemento   | Gema                               | Guardiã                    | Molde                               |
|------------|------------------------------------|----------------------------|-------------------------------------|
| **[Fogo](fire.md)**   | <ItemLink id="topaz" />        | Boitatá, a cobra de fogo   | <ItemLink id="boitata_eye" />   |
| **[Água](water.md)**  | <ItemLink id="tourmaline" />   | Iara, a sereia do rio      | <ItemLink id="iara_comb" />     |
| **[Mata](mata.md)**   | <ItemLink id="alexandrite" />  | Curupira, o guardião da mata | <ItemLink id="curupira_seed" /> |
| **[Ar](air.md)**      | <ItemLink id="opal" />         | Matinta Pereira, a bruxa que assobia | <ItemLink id="matinta_feather" /> |

## A infusão

Numa **mesa de ferraria** comum, coloque:

<Row>
  <ItemImage id="boitata_eye" scale="2" />
  <ItemImage id="niobium_steel_sword" scale="2" />
  <ItemImage id="topaz" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=fire" scale="2" />
</Row>

**molde + peça de Aço de Nióbio + gema → peça infundida**

- Vale para a espada, a picareta, o machado, a pá, a enxada, o Facão e as quatro peças de armadura.
- A peça **mantém** os encantamentos, o desgaste e o nome que você deu.
- Um molde e uma gema são gastos a cada vez.
- **A peça guarda um elemento para sempre.** Não dá para infundir de novo nem trocar.

## Mais moldes

A guardiã dá poucos moldes, mas um molde pode ser copiado: cerque-o com sete gemas do elemento dele e acrescente um
bloco.

<Row>
  <Recipe id="boitata_eye_duplication" />
  <Recipe id="iara_comb_duplication" />
  <Recipe id="curupira_seed_duplication" />
  <Recipe id="matinta_feather_duplication" />
</Row>

## Quem vence quem

As **armas** de um elemento (espada, machado, Facão) dão **+50% de dano** nas criaturas do elemento que ele vence.

- **Água vence Fogo:** blazes, cubos de magma, lavagantes, ghasts e o Boitatá.
- **Mata vence Água:** afogados, guardiões, guardiões anciões e a Iara.
- **Ar vence Mata:** atolados e o Curupira.
- **Fogo vence Ar:** phantoms, vexes, breezes e a Matinta.

## Os poderes num relance

| | Armas | Ferramentas | Cada peça de armadura | Set completo |
|---|---|---|---|---|
| **Fogo** | Põem fogo no alvo por 4 s | Fundem o que mineram | −20% de dano de fogo | Imune a fogo e lava |
| **Água** | Apagam e deixam lento por 3 s | Mineram em velocidade normal debaixo d'água | +25% de nado, mais fôlego | Não se afoga, enxerga debaixo d'água |
| **Mata** | Enraízam o alvo por 1 s | Machado replanta, enxada e pá fazem as plantas crescer | Alimentam você sob o sol | Regeneração sob o sol, imune a veneno |
| **Ar** | Jogam o alvo para o alto | Trazem os drops direto para o inventário | −25% de dano de queda | Sem dano de queda, pulo duplo |

O set completo também protege você da própria guardiã: os detalhes estão em cada capítulo.

Os quatro sets completos podem ser fundidos na **[Armadura Suprema](supreme.md)**, que tem os quatro poderes de uma vez.
