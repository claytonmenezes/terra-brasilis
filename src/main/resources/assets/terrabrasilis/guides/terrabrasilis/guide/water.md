---
navigation:
  title: Water — Iara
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

# Water — the Iara

<GameScene zoom={4} interactive={true}>
  <Block id="minecraft:stone" y="-1" />
  <Block id="minecraft:water" x="1" y="-1" />
  <Block id="minecraft:water" z="1" y="-1" />
  <Block id="minecraft:water" x="1" z="1" y="-1" />
  <Entity id="terrabrasilis:iara" data="{NoAI:1b,IaraState:SEATED}" />
</GameScene>

*The mother of the waters. At dusk she sits on a rock by the river, combing her hair and singing. Those who hear her
walk into the water and are not seen again.*

## Tourmaline

<Row>
  <BlockImage id="tourmaline_gravel" scale="2" />
  <BlockImage id="tourmaline_cluster" scale="2" />
  <ItemImage id="tourmaline" scale="2" />
</Row>

- **Riverbeds:** on the floor of rivers, patches of tourmaline gravel with crystals growing on top. Gravel gives 1
  tourmaline; crystals give 2–4 with a pickaxe.
- **Panning:** wash gravel with the <ItemLink id="sieve" /> while standing in a river: 5% per gravel.

## Meeting her

Stay near a **river** between **dusk and midnight**. Sometimes she appears on a rock of the bank, 20–40 blocks from
you, singing. At midnight she dives and is gone. She never appears on Peaceful.

## The song

Within **24 blocks** of her song, a turquoise bar fills above your experience bar. It takes **10 seconds**.

**When it is full you are charmed:** your feet carry you toward her. When you get within 2 blocks **she grabs you**,
shows what she really is, and drags you under to drown.

**To resist the song:**

- Walk out of range before the bar fills; it empties in 5 seconds.
- **Getting hurt** by anything snaps you out of it.
- **Hurting her** (an arrow is enough) silences her for 5 seconds.

**To break her grip:** she must be **hit 3 times** by any player. You come out dizzy, and she comes after you.

There is no peace with the Iara. Her comb is only taken by force.

## The fight

- **Health 120**, with a blue boss bar.
- She only chases players who are **in the water**, and there she is faster than you can swim.
- **On land she is slow.** If nobody is in the water she goes back to her rock and sings again.

**What helps:**

- Fight from the bank, with a bow, or lure her onto land.
- [Forest](mata.md) weapons deal +50% damage to her.
- The full Water set cannot drown and makes her song take twice as long.

**Reward:** 1 <ItemLink id="iara_comb" />.

## Water powers

<Row>
  <ItemImage id="iara_comb" scale="2" />
  <ItemImage id="tourmaline" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=water" scale="2" />
  <ItemImage id="niobium_steel_boots" components="terrabrasilis:element=water" scale="2" />
</Row>

| Piece | Power |
|---|---|
| Sword, axe, Machete | Every hit **puts out fire** on the target and **slows it for 3 seconds**. +50% damage to creatures of fire. |
| Pickaxe, shovel, axe, hoe, Machete | **Mine at full speed underwater**, even while floating. |
| Each armor piece | **+25% swim speed** and about 15 more seconds of breath. |
| Boots | **Cold feet:** still lava under you hardens into a Lava Crust you can walk on. It cracks and melts again in a few seconds, so keep moving. |
| Full set | **You cannot drown** and you **see clearly underwater**. |
