package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;

/** Consulta ao gorro equipado: no slot de capacete ou em qualquer slot Curios. */
public final class SaciHat {
    private SaciHat() {}

    public static boolean isWearing(LivingEntity entity) {
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SACI_HAT.get())) {
            return true;
        }
        return CuriosApi.getCuriosInventory(entity)
                .map(curios -> curios.findFirstCurio(ModItems.SACI_HAT.get()).isPresent())
                .orElse(false);
    }
}
