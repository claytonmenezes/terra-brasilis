---
navigation:
  title: The Elements
  icon: minecraft:smithing_table
  position: 30
---

# The Elements

Niobium Steel can hold the power of an element. Each element has a **gem** found in the world and a **guardian
creature** that carries the **template** for the infusion.

| Element    | Gem                                | Guardian                 | Template                              |
|------------|------------------------------------|--------------------------|---------------------------------------|
| **[Fire](fire.md)**    | <ItemLink id="topaz" />        | Boitatá, the fire serpent | <ItemLink id="boitata_eye" />     |
| **[Water](water.md)**  | <ItemLink id="tourmaline" />   | Iara, the river siren     | <ItemLink id="iara_comb" />       |
| **[Forest](mata.md)**  | <ItemLink id="alexandrite" />  | Curupira, the forest keeper | <ItemLink id="curupira_seed" /> |

## The infusion

At a vanilla **smithing table**, place:

<Row>
  <ItemImage id="boitata_eye" scale="2" />
  <ItemImage id="niobium_steel_sword" scale="2" />
  <ItemImage id="topaz" scale="2" />
  <ItemImage id="niobium_steel_sword" components="terrabrasilis:element=fire" scale="2" />
</Row>

**template + Niobium Steel piece + gem → infused piece**

- Works on the sword, pickaxe, axe, shovel, hoe, Machete and the four armor pieces.
- The piece **keeps** its enchantments, damage and custom name.
- One template and one gem are used up each time.
- **A piece holds one element forever.** It cannot be infused again or changed.

## More templates

A guardian gives few templates, but one template can be copied: surround it with seven gems of its element and add
one block.

<Row>
  <Recipe id="boitata_eye_duplication" />
  <Recipe id="iara_comb_duplication" />
  <Recipe id="curupira_seed_duplication" />
</Row>

## Who beats whom

Elemental **weapons** (sword, axe, Machete) deal **+50% damage** to creatures of the element they beat.

- **Water beats Fire:** blazes, magma cubes, striders, ghasts and the Boitatá.
- **Forest beats Water:** drowned, guardians, elder guardians and the Iara.

## Powers at a glance

| | Weapons | Tools | Each armor piece | Full set |
|---|---|---|---|---|
| **Fire** | Set the target on fire for 4 s | Smelt what they mine | −20% fire damage | Immune to fire and lava |
| **Water** | Douse and slow for 3 s | Mine at full speed underwater | +25% swim speed, more breath | Never drown, see underwater |
| **Forest** | Root the target for 1 s | Axe replants, hoe and shovel grow plants | Feed you under the sun | Regeneration under the sun, immune to poison |

A full set also protects you from its own guardian: details in each chapter.
