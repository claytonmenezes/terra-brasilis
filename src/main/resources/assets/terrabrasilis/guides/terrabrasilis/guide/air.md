---
navigation:
  title: Air — Matinta Pereira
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

# Air — the Matinta Pereira

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:coarse_dirt" y="-1" />
  <Entity id="terrabrasilis:matinta" data="{NoAI:1b}" />
</GameScene>

*At night she is a dark bird that lands near the houses and whistles without rest. Those who want to sleep promise
her tobacco. In the morning, an old woman knocks at the door to collect what was promised.*

## Opal

<Row>
  <BlockImage id="opal_ore" scale="2" />
  <ItemImage id="opal" scale="2" />
</Row>

- **Where:** only in **savannas and badlands**, from height −16 up to 96. The veins are small.
- Iron pickaxe or better; Fortune works.
- The Matinta also drops it.

## She comes to you

You do not look for the Matinta: **she visits**. For that you need a **bed** within 48 blocks, and to be in the
Overworld, at night, in survival.

- On your **first 3 nights** in the world she does not come.
- After that, each night has a **20% chance** of a visit, and the chance rises **10 points for every night without
  one**.
- After an encounter she leaves you alone for **5 nights**.
- Players within 48 blocks of each other get a single visit.

The bird lands under open sky, 8–16 blocks away, and whistles. **While it is there, nobody sleeps** within 32 blocks.
If nobody promises anything, it leaves at dawn.

## The promise

Walk up and **click it with an empty hand**. You promise the tobacco, it leaves and the night goes quiet.

The promise teaches the recipe for <ItemLink id="rope_tobacco" />: three leaves over a string. Ferns, dead bushes,
dried kelp or the leaves of any tree will do.

<RecipeFor id="rope_tobacco" />

## The collection

The **next morning** an old woman appears a few steps from you, **wherever you are** in the Overworld, and waits.

- **Paying:** click her with the Rope Tobacco. She leaves a <ItemLink id="matinta_feather" /> and flies away. Any
  player can pay for you.
- **The debt follows you.** Get more than 32 blocks away and she reappears at your side. In another dimension or out
  of the game, she waits for your next morning in the Overworld.
- **Dusk without payment, or someone hit her:** the old woman turns into the witch and the fight begins.
- **Running from the collection or from the fight settles nothing:** the witch comes back the next night, already
  fighting.

The debt ends in only three ways: **paying, winning, or dying** to her.

Hitting the bird instead of promising also starts the fight, with no debt at all.

## The fight

- **120 health**, with a white boss bar. She flies around you, 3–6 blocks above the ground.
- **Gust:** every 4 seconds, 4 damage and you go up about 6 blocks. The fall hurts more than the wind.
- **Whistle:** every 12 seconds she stops in the air for 1 second. **A hit at that moment cancels it.** If she
  finishes, everyone within 10 blocks gets Nausea and Slowness.
- **Dive:** after the whistle she dives at you (7 damage) and stays **3 seconds on the ground**. That is the time to
  strike.
- **At half health** she flies faster and fires three gusts in a row.
- She does not chase you beyond 24 blocks from where the fight began. Stay more than 48 blocks away for 30 seconds
  and she gives up.
- **Fire** weapons deal +50% damage to her.

**Reward:** 1 <ItemLink id="matinta_feather" /> and 1–2 <ItemLink id="opal" />.

## Powers of Air

<Row>
  <ItemImage id="matinta_feather" scale="2" />
  <ItemImage id="opal" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=air" scale="2" />
  <ItemImage id="niobium_steel_helmet" components="terrabrasilis:element=air" scale="2" />
</Row>

<Recipe id="matinta_feather_duplication" />

| Piece | Power |
|---|---|
| Sword, axe, Machete | **Gust:** every hit throws the target about 4 blocks up (guardians are only pushed). +50% damage to forest creatures. |
| Pickaxe, axe, shovel, hoe | **The wind brings it:** what the broken block drops, and the experience, go straight into your inventory. |
| Each armor piece | **Lightness:** −25% fall damage per piece. |
| Full set | **No fall damage** and a **double jump**: press jump again in the air. The Matinta's gust hurts but does not throw you, and her whistle lasts half as long. |
