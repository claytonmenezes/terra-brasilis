package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModEffects;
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

/** Poderes do elemento mata (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class MataPowers {
    /** Enraizar: preso por 1 s. */
    public static final int ROOT_TICKS = 20;
    /** Contra chefes, enraizar vira Lentidão I por este tempo. */
    public static final int BOSS_SLOW_TICKS = 60;
    /** Arma da mata contra criatura da água: +50% de dano. */
    public static final float WATER_CREATURE_BONUS = 1.5f;

    private MataPowers() {}

    /** Prende no lugar (sem andar nem pular); chefes só ficam com Lentidão I. */
    public static void root(LivingEntity target, int ticks) {
        if (target.getType().builtInRegistryHolder().is(ModTags.Entities.BOSSES)) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, BOSS_SLOW_TICKS, 0));
            return;
        }
        target.addEffect(new MobEffectInstance(ModEffects.ROOTED, ticks, 0));
        target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
    }

    /** Espada, machado e Facão da mata: +50% de dano em criaturas da água. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isMataWeapon(attacker.getMainHandItem())
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.WATER_CREATURES)) {
            event.setAmount(event.getAmount() * WATER_CREATURE_BONUS);
        }
    }

    /** Enraizar: o golpe prende o alvo. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isMataWeapon(attacker.getMainHandItem())) {
            root(event.getEntity(), ROOT_TICKS);
        }
    }

    public static boolean isMataWeapon(ItemStack stack) {
        return Elements.is(stack, Element.MATA) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }

    public static boolean isMataTool(ItemStack stack) {
        return Elements.is(stack, Element.MATA) && (stack.is(ModItems.NIOBIUM_STEEL_PICKAXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_SHOVEL.get()) || stack.is(ModItems.NIOBIUM_STEEL_AXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_HOE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
