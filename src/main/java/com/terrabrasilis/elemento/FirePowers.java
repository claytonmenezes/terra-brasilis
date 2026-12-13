package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Poderes do elemento fogo (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class FirePowers {
    /** Arma de fogo põe o alvo em chamas por 4 s. */
    public static final float IGNITE_SECONDS = 4.0f;
    /** Cada peça de armadura de fogo tira 20% do dano de fogo; as 4 juntas anulam. */
    public static final float REDUCTION_PER_PIECE = 0.20f;
    /** Arma de fogo contra criatura do ar: +50% de dano. */
    public static final float AIR_CREATURE_BONUS = 1.5f;

    private FirePowers() {}

    /** Espada, machado e Facão de fogo incendeiam quem acertam. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof Player attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (isFireWeapon(weapon) || com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker)) {
            LivingEntity target = event.getEntity();
            target.igniteForSeconds(IGNITE_SECONDS);
        }
    }

    /** Armadura de fogo: −20% de dano de fogo/lava por peça; set completo = imune. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypeTags.IS_FIRE)) return;
        int pieces = Elements.countWorn(event.getEntity(), Element.FIRE);
        if (pieces >= 4) {
            event.setCanceled(true);
        } else if (pieces > 0) {
            event.setAmount(event.getAmount() * (1.0f - REDUCTION_PER_PIECE * pieces));
        }
    }

    /** Espada, machado e Facão de fogo: +50% de dano em criaturas do ar. */
    @SubscribeEvent
    public static void onIncomingHit(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker
                && (isFireWeapon(attacker.getMainHandItem()) || com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker))
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.AIR_CREATURES)) {
            event.setAmount(event.getAmount() * AIR_CREATURE_BONUS);
        }
    }

    static boolean isFireWeapon(ItemStack stack) {
        return Elements.is(stack, Element.FIRE) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
