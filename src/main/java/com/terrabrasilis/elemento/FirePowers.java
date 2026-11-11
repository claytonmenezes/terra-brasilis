package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Poderes do elemento fogo (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class FirePowers {
    /** Arma de fogo põe o alvo em chamas por 4 s. */
    public static final float IGNITE_SECONDS = 4.0f;

    private FirePowers() {}

    /** Espada, machado e Facão de fogo incendeiam quem acertam. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof Player attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (isFireWeapon(weapon)) {
            LivingEntity target = event.getEntity();
            target.igniteForSeconds(IGNITE_SECONDS);
        }
    }

    static boolean isFireWeapon(ItemStack stack) {
        return Elements.is(stack, Element.FIRE) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
