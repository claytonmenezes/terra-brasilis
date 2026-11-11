package com.terrabrasilis.saci;

import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Gorro do Saci: vai no slot Curios de cabeça ou no slot de capacete. Sem armadura; vale pelo poder
 * (proteção contra roubo + dash).
 */
public class SaciHatItem extends Item implements ICurioItem {
    public SaciHatItem(Properties properties) {
        super(properties);
    }
}
