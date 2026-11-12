package com.terrabrasilis.saci;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Gorro do Saci: vai no slot Curios de cabeça ou no slot de capacete. Sem armadura; vale pelo poder
 * (proteção contra roubo + dash) e, ligado a um Saci, por comandá-lo.
 */
public class SaciHatItem extends Item implements ICurioItem {
    public SaciHatItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        if (SaciBinding.boundSaci(stack).isPresent()) {
            lines.accept(Component.translatable("item.terrabrasilis.saci_hat.bound"));
        }
    }
}
