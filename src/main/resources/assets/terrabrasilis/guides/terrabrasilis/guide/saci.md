---
navigation:
  title: The Saci
  icon: saci_hat
  position: 20
item_ids:
  - saci_hat
  - saci_bottle
  - saci_spawn_egg
---

# The Saci

<GameScene zoom={5} interactive={true}>
  <Block id="minecraft:grass_block" y="-1" />
  <Entity id="terrabrasilis:saci" data="{NoAI:1b}" />
</GameScene>

*A boy with one leg, a red cap and a pipe, who rides whirlwinds and lives to make mischief. Folklore says that whoever
takes his cap becomes his master.*

## Where he lives

Savannas, forests and plains, at any time of day. He hops on his single leg and **never hurts anyone**.

## The theft

A wild Saci that notices you (up to 24 blocks) hops over and **steals one whole stack** from your inventory. Then he
runs for 10 seconds and vanishes in a whirlwind, **taking the item for good**.

- He never takes the item in your hand, your armor or your off hand.
- Hit him while he approaches and he runs away empty-handed.
- Kill him and he drops what he stole, plus a plain <ItemLink id="saci_hat" />.
- **Anyone wearing a Saci's Cap is left alone.**

## Capturing a Saci

1. Craft a <ItemLink id="sieve" /> and **throw it at him**.
2. He drops what he stole and **his cap flies off**. That cap is *bound* to him.
3. He is stunned for **10 seconds**. Pick up the cap and **put it on** (helmet slot, or the head slot of Curios).
4. He is now your servant for as long as you wear the cap.

**Guard the cap.** If nobody is wearing it, the Saci searches 32 blocks around for it: your inventory, the ground,
even chests. If he gets it back, he flees and is gone.

## Saci's Cap

<ItemImage id="saci_hat" scale="3" float="left" />

Any Saci's Cap, bound or not, gives you:

- **Peace:** wild Sacis ignore you.
- **Whirlwind Dash:** press <KeyBind id="key.terrabrasilis.dash" /> to burst about 5 blocks in the direction you are
  looking. Recharges in 5 seconds.

<br clear="all" />

## Your servant

Hold <KeyBind id="key.terrabrasilis.saci_commands" /> while wearing the bound cap to open the command wheel, then
release over an order.

| Order               | What he does |
|---------------------|--------------|
| **Follow me**       | Follows you and teleports to you if he falls more than 24 blocks behind. |
| **Stay here**       | Waits at that spot. |
| **Prank that one**  | Look at a mob before opening the wheel. For up to 30 seconds he steals what it holds and throws it to you, makes it slow and weak, then taunts it so it chases him instead of you. |
| **Gather things**   | Collects up to 9 stacks of items lying within 12 blocks and drops them at your feet. |
| **Into the bottle** | Goes into an empty glass bottle from your inventory. |

He will not attack: *"the Saci doesn't hurt anyone."*

A Saci is still a Saci. Once in a while, when you are close, he swaps two items in your hotbar, snuffs out a nearby
torch, or just laughs at you.

If something other than you nearly kills him, he vanishes and returns to your side a minute later, fully healed.

## Saci in a Bottle

<ItemImage id="saci_bottle" scale="3" float="left" />

Use an empty glass bottle on your servant (or the wheel order) to carry him safely. Use the bottle on a block to let
the same Saci out again; you get the glass bottle back.

<br clear="all" />
