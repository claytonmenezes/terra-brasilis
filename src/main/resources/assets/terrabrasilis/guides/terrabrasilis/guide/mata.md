---
navigation:
  title: Forest — Curupira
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

# Forest — the Curupira

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:moss_block" y="-1" />
  <Entity id="terrabrasilis:curupira" data="{NoAI:1b}" />
</GameScene>

*A boy with hair of fire and feet turned backwards, so that his tracks lead hunters the wrong way. He protects the
trees and the animals, and is generous with those who respect the forest.*

## Alexandrite

<Row>
  <BlockImage id="alexandrite_ore" scale="2" />
  <ItemImage id="alexandrite" scale="2" />
</Row>

- **Where:** only in **lush caves**. Iron pickaxe or better; Fortune works.
- A gem that changes color: in your inventory it is **green by day and red by night**.
- The Curupira also drops it.

## The Hollow Tree

<GameScene zoom={1.6} interactive={true}>
  <ImportStructure src="hollow_tree.nbt" />
</GameScene>

He lives inside a great hollow tree, rare, in **jungles and dark forests**.

You will find his **footprints** first. Trails of them spread up to 40 blocks from the tree, and **every footprint
points away from it**. His feet are backwards: **walk against the footprints** to reach him.

He shows himself when you come within 12 blocks of the tree.

## The way of peace

Bring him an <ItemLink id="offering_basket" />: honey, sweet berries, glow berries and bread in a basket of planks.

<RecipeFor id="offering_basket" />

Hold the basket in your hand and use it on him from up to 4 blocks. He takes it, leaves you a
<ItemLink id="curupira_seed" /> and disappears in a swirl of leaves.

- **One offering per tree per day.**
- While you hold the basket, he stays calm.
- The basket is also food. If you eat it, you have nothing to offer.

## Empty-handed

Stand near him **without** the basket and a bar fills above your experience bar, green turning red. It takes
**10 seconds**. Step back more than 16 blocks and it drains again.

**Hit him, or break a log or a leaf near him, and the fight starts at once.**

## The fight

- **Health 100**, with a green boss bar. He is faster than you.
- **Camouflage:** near leaves he becomes almost invisible; only falling leaves give him away. **Fight him in the
  open.**
- **Roots:** every 8 seconds he pins you to the ground for 2 seconds.
- **At half health** he calls two ocelots and a wolf. They leave when the fight ends.
- Run more than 32 blocks away and he lets you go.
- Even in the middle of the fight, he still accepts an offering.

**Reward:** 1 <ItemLink id="curupira_seed" /> and 1–2 <ItemLink id="alexandrite" />. After a defeat he stays away for
the rest of that day.

## Forest powers

<Row>
  <ItemImage id="curupira_seed" scale="2" />
  <ItemImage id="alexandrite" scale="2" />
  <ItemImage id="niobium_steel_axe" components="terrabrasilis:element=mata" scale="2" />
  <ItemImage id="niobium_steel_helmet" components="terrabrasilis:element=mata" scale="2" />
</Row>

| Piece | Power |
|---|---|
| Sword, axe, Machete | **Root:** every hit pins the target in place for 1 second (guardians are only slowed). +50% damage to creatures of water. |
| Axe | **Cut and replant:** felling a tree from its base plants a sapling of the same kind in its place. |
| Hoe, shovel | Use on the ground to **grow every plant** within 2 blocks, like bone meal. Recharges in 3 seconds. |
| Each armor piece | **Photosynthesis:** under the open sun, restores 1 hunger every 20 seconds per piece. |
| Full set | **Regeneration** under the sun, **immune to poison**, no damage from cactus or berry bushes. The Curupira's bar fills at half speed and his roots hold you for only 1 second. |
