---
navigation:
  title: Fire — Boitatá
  icon: topaz
  position: 40
item_ids:
  - topaz
  - topaz_ore
  - topaz_cluster
  - topaz_block
  - boitata_eye
  - boitata_spawn_egg
---

# Fire — the Boitatá

<GameScene zoom={1.5} interactive={true}>
  <Entity id="terrabrasilis:boitata" data="{NoAI:1b}" rotationY="-110" />
</GameScene>

*A serpent of living fire, covered in the eyes of everything it has devoured. It crawls out at night to punish those
who burn and cut down the forest.*

## Topaz

<Row>
  <BlockImage id="topaz_ore" scale="2" />
  <BlockImage id="topaz_cluster" scale="2" />
  <ItemImage id="topaz" scale="2" />
</Row>

- **Where:** mountains and windswept hills. Look at **exposed rock**: cliff faces and cave mouths near the surface
  carry golden crystals growing out of topaz rock. Deeper down, sealed **geodes** hide in solid stone.
- **Crystals:** 2–4 topaz with a pickaxe. **Rock:** 1 topaz, iron pickaxe or better. Fortune works on both.

## The wrath of the forest

The Boitatá is not found. **It comes for you.**

In forests, jungles and taigas the land keeps count of what you do:

| Deed | Wrath |
|---|---|
| Breaking a log | +1 |
| Lighting fire or pouring lava next to logs or leaves | +15 |

The wrath fades by 1 every minute. When it passes **60** you read *"The forest is furious…"*. If you are still in the
forest when **night** falls, a Boitatá rises 20–30 blocks away and hunts you.

After it comes, the forest stays calm for two in-game days.

## The fight

- **Health 150**, with a red boss bar. Fire cannot hurt it.
- **From afar** it spits a fireball every 3 seconds.
- **Up close** it lunges and bites for 8 damage, setting you on fire for 4 seconds.
- It leaves a **trail of fire** where it crawls, but never burns the trees.
- **Below half health it is enraged:** fireballs come twice as fast and the trail spreads wider.
- **At dawn it burrows and is gone**, and leaves nothing behind.

**What helps:**

- [Water](water.md) weapons deal +50% damage to it, and slow it.
- Each Fire armor piece cuts fire damage by 20%. The full set makes you immune to fire, but the bite still hurts.
- Hit any part of the long body: it all counts.

**Reward:** 1–2 <ItemLink id="boitata_eye" />.

## Fire powers

<Row>
  <ItemImage id="boitata_eye" scale="2" />
  <ItemImage id="topaz" scale="2" />
  <ItemImage id="niobium_steel_pickaxe" components="terrabrasilis:element=fire" scale="2" />
  <ItemImage id="niobium_steel_chestplate" components="terrabrasilis:element=fire" scale="2" />
</Row>

| Piece | Power |
|---|---|
| Sword, axe, Machete | Every hit sets the target **on fire for 4 seconds**. |
| Pickaxe, shovel, axe, hoe, Machete | **Auto-smelt:** what you mine drops already smelted (iron ore gives ingots, sand gives glass, logs give charcoal). Fortune still multiplies. Silk Touch turns it off. |
| Each armor piece | **−20%** damage from fire, lava, magma and fireballs. |
| Full set | **Immune** to fire and lava. |
