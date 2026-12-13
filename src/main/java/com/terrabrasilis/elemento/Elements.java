package com.terrabrasilis.elemento;

import com.terrabrasilis.registry.ModDataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Consultas à marca de elemento nos itens e no equipamento vestido. */
public final class Elements {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Elements() {}

    public static @Nullable Element get(ItemStack stack) {
        return stack.get(ModDataComponents.ELEMENT.get());
    }

    public static boolean is(ItemStack stack, Element element) {
        return get(stack) == element;
    }

    /**
     * Quantas peças de armadura vestidas (cabeça, peito, pernas, pés) têm o elemento. A Armadura Suprema completa conta
     * como quatro peças de cada elemento; peças supremas avulsas não contam.
     */
    public static int countWorn(LivingEntity entity, Element element) {
        if (com.terrabrasilis.suprema.SupremePowers.hasFullSet(entity)) return 4;
        int n = 0;
        for (EquipmentSlot slot : ARMOR) {
            if (is(entity.getItemBySlot(slot), element)) n++;
        }
        return n;
    }
}
