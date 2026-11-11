package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;

/** Consulta ao gorro equipado em qualquer slot Curios. */
public final class SaciHat {
    private SaciHat() {}

    public static boolean isWearing(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .map(curios -> curios.findFirstCurio(ModItems.SACI_HAT.get()).isPresent())
                .orElse(false);
    }
}
