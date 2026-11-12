package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/** Consulta ao gorro equipado: no slot de capacete ou em qualquer slot Curios. */
public final class SaciHat {
    private SaciHat() {}

    public static boolean isWearing(LivingEntity entity) {
        return !wornHat(entity).isEmpty();
    }

    /** O gorro equipado (capacete ou Curios), ou {@link ItemStack#EMPTY} se não houver. */
    public static ItemStack wornHat(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(ModItems.SACI_HAT.get())) {
            return head;
        }
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(curios -> curios.findFirstCurio(ModItems.SACI_HAT.get()))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }
}
