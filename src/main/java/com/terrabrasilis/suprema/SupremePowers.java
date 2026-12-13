package com.terrabrasilis.suprema;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Os poderes da Armadura Suprema completa (as quatro peças vestidas). */
public final class SupremePowers {
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private SupremePowers() {}

    /** Quantas peças supremas a entidade veste (0–4). */
    public static int pieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (entity.getItemBySlot(slot).getItem() instanceof SupremeArmorItem) n++;
        }
        return n;
    }

    /** As quatro peças vestidas: só então os poderes valem. */
    public static boolean hasFullSet(LivingEntity entity) {
        return pieces(entity) == 4;
    }
}
