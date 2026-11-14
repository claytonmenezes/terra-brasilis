package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Poderes do elemento água (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class WaterPowers {
    /** Encharcar: Lentidão I por 3 s. */
    public static final int SLOW_TICKS = 60;
    /** Arma de água contra criatura de fogo: +50% de dano. */
    public static final float FIRE_CREATURE_BONUS = 1.5f;

    private WaterPowers() {}

    /** Espada, machado e Facão de água: +50% de dano em criaturas de fogo. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isWaterWeapon(attacker.getMainHandItem())
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.FIRE_CREATURES)) {
            event.setAmount(event.getAmount() * FIRE_CREATURE_BONUS);
        }
    }

    /** Encharcar: apaga o fogo do alvo e dá Lentidão I. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof Player attacker) || !isWaterWeapon(attacker.getMainHandItem())) return;
        LivingEntity target = event.getEntity();
        target.clearFire();
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), attacker);
    }

    public static boolean isWaterWeapon(ItemStack stack) {
        return Elements.is(stack, Element.WATER) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
