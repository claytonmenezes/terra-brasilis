package com.terrabrasilis.gametest;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.elemento.FirePowers;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.suprema.SupremePowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;

/** Armadura Suprema: o catalisador, as quatro peças, a Forja e os poderes do set completo. */
final class SupremeTests {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private SupremeTests() {}

    /** Veste {@code supremePieces} peças supremas (de cima para baixo); o resto fica de Aço de Nióbio de fogo. */
    static void dress(LivingEntity e, int supremePieces) {
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack;
            if (i < supremePieces) {
                stack = new ItemStack(ModItems.SUPREME_ARMOR.get(i).get());
            } else {
                stack = new ItemStack(ModItems.NIOBIUM_STEEL_ARMOR.get(i).get());
                stack.set(ModDataComponents.ELEMENT.get(), Element.FIRE);
            }
            e.setItemSlot(SLOTS[i], stack);
        }
    }

    static void register() {
        ModGameTests.test("heart_recipe_exists", h -> {
            var key = ResourceKey.create(Registries.RECIPE, TerraBrasilis.id("heart_of_the_four"));
            var recipe = h.getLevel().getServer().getRecipeManager().byKey(key);
            h.assertTrue(recipe.isPresent(), "a receita do Coração dos Quatro existe");
            h.succeed();
        });
        ModGameTests.test("supreme_attributes", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            double armor0 = z.getAttributeValue(Attributes.ARMOR);
            dress(z, 4);
            z.tick();
            h.assertValueEqual(z.getAttributeValue(Attributes.ARMOR) - armor0, 24.0, "armadura do set");
            h.assertValueEqual(z.getAttributeValue(Attributes.ARMOR_TOUGHNESS), 16.0, "dureza do set");
            h.assertTrue(Math.abs(z.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - 0.6) < 1e-6, "resistência a empurrão do set");
            h.succeed();
        });
        ModGameTests.test("supreme_never_breaks", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            dress(z, 4);
            for (EquipmentSlot slot : SLOTS) {
                h.assertFalse(z.getItemBySlot(slot).isDamageableItem(), slot + " não tem desgaste");
            }
            for (EquipmentSlot slot : SLOTS) z.getItemBySlot(slot).hurtAndBreak(50, z, slot);
            for (EquipmentSlot slot : SLOTS) {
                h.assertValueEqual(z.getItemBySlot(slot).getDamageValue(), 0, slot + " intacto depois de 50 de desgaste");
            }
            h.succeed();
        });
        ModGameTests.test("supreme_is_not_elemental", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            dress(z, 3);
            h.assertTrue(Elements.get(z.getItemBySlot(EquipmentSlot.HEAD)) == null, "peça suprema não tem elemento");
            h.assertValueEqual(Elements.countWorn(z, Element.FIRE), 1, "só a bota conta como fogo");
            h.assertValueEqual(SupremePowers.pieces(z), 3, "três peças supremas");
            h.assertFalse(SupremePowers.hasFullSet(z), "três supremas + uma de fogo não é a Suprema completa");
            dress(z, 4);
            h.assertTrue(SupremePowers.hasFullSet(z), "as quatro: set completo");
            h.succeed();
        });
        ModGameTests.test("supreme_fire_resistant", h -> {
            for (var item : ModItems.SUPREME_ARMOR) {
                ItemStack stack = new ItemStack(item.get());
                h.assertFalse(stack.canBeHurtBy(h.getLevel().damageSources().lava()), item.getId() + " não queima na lava");
                h.assertFalse(stack.canBeHurtBy(h.getLevel().damageSources().inFire()), item.getId() + " não queima no fogo");
            }
            h.succeed();
        });
    }
}
