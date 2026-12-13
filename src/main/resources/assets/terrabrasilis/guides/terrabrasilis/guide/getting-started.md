---
navigation:
  title: Getting Started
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

# Getting Started

Everything in this mod is built on **Niobium Steel**. On its own it sits between iron and diamond. Its real value is
that it is the only metal that accepts an [elemental infusion](elements.md).

## 1. Find niobium

<Row>
  <BlockImage id="niobium_ore" scale="2" />
  <BlockImage id="deepslate_niobium_ore" scale="2" />
</Row>

- **Where:** anywhere in the Overworld, from Y −48 to Y 32, most common around **Y −8**. Savannas have extra veins
  from Y −16 up to Y 64.
- **Tool:** an **iron pickaxe** or better.
- **Drop:** <ItemLink id="raw_niobium" />. Fortune works; Silk Touch gives the ore block.

## 2. Blast it

Raw niobium **only melts in a Blast Furnace**. A regular furnace will not take it.

<Recipe id="niobium_ingot_from_blasting_raw_niobium" />

## 3. Make the alloy

One <ItemLink id="niobium_ingot" /> and three iron ingots, anywhere in the crafting grid, give **four**
<ItemLink id="niobium_steel_ingot" />.

<RecipeFor id="niobium_steel_ingot" />

## 4. Forge your gear

The tools, sword and armor use the usual vanilla shapes with Niobium Steel ingots.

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

|                        | Iron    | Niobium Steel | Diamond |
|------------------------|---------|---------------|---------|
| Tool durability        | 250     | **750**       | 1561    |
| Mining speed           | 6       | **7**         | 8       |
| Sword damage           | 6       | **6.5**       | 7       |
| Armor (head to feet)   | 2/6/5/2 | **2/7/6/2**   | 3/8/6/3 |
| Armor toughness        | 0       | **1**         | 2       |
| Enchantability (tool)  | 14      | **16**        | 10      |

Niobium Steel mines what iron mines (no obsidian). It repairs on the anvil with its own ingots, and a
<ItemLink id="niobium_steel_block" /> works as a beacon base.

## The Machete

<ItemImage id="niobium_steel_machete" scale="3" float="left" />

A fast blade (5.5 damage, attack speed 2.0) that takes sword enchantments. It also clears vegetation: leaves, vines,
grass, ferns, cobwebs and similar blocks break instantly, and each cut takes **the whole 3×3×3 cube** around the block
with it. Sneak to cut a single block.

<br clear="all" />

<RecipeFor id="niobium_steel_machete" />

## The Sieve

<ItemImage id="sieve" scale="3" float="left" />

A humble tool with two jobs.

**Throw it** (main hand, use key) to [capture a Saci](saci.md). If it misses, it drops and you can pick it up again.

**Pan for gems:** hold the sieve in your **off hand** and gravel in your main hand, stand **in water**, and hold the
use key. Every 2 seconds one gravel is washed.

<br clear="all" />

<RecipeFor id="sieve" />

| Found in the gravel                         | Chance |
|---------------------------------------------|--------|
| Flint                                       | 25%    |
| Iron nugget                                 | 18%    |
| Gold nugget                                 | 10%    |
| Tourmaline (**river biomes only**)          | 5%     |
| Sand                                        | 3%     |
| Clay ball                                   | 3%     |
| Raw niobium                                 | 1%     |
| Nothing                                     | 35% (40% away from rivers) |
