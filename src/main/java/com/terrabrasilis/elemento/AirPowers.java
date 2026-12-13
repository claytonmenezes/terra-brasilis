package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Poderes do elemento ar (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class AirPowers {
    /** Rajada: velocidade vertical que leva um mob comum a ~4 blocos de altura (medido no GameTest). */
    public static final double LAUNCH_VELOCITY = 0.8;
    /** Chefes não voam: só um empurrão horizontal curto, para longe de quem golpeou. */
    public static final double BOSS_PUSH = 0.5;
    /** Arma do ar contra criatura da mata: +50% de dano. */
    public static final float MATA_CREATURE_BONUS = 1.5f;

    private AirPowers() {}

    /** Espada, machado e Facão do ar: +50% de dano em criaturas da mata. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isAirWeapon(attacker.getMainHandItem())
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES)) {
            event.setAmount(event.getAmount() * MATA_CREATURE_BONUS);
        }
    }

    /** Rajada: todo golpe arremessa o alvo (roda depois do empurrão normal do golpe, que zeraria a subida). */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isAirWeapon(attacker.getMainHandItem())) {
            launch(event.getEntity(), attacker);
        }
    }

    /** Joga o alvo para o alto; chefes só levam um empurrão curto para longe do atacante, sem subir. */
    public static void launch(LivingEntity target, LivingEntity attacker) {
        Vec3 v = target.getDeltaMovement();
        if (target.getType().builtInRegistryHolder().is(ModTags.Entities.BOSSES)) {
            Vec3 away = new Vec3(target.getX() - attacker.getX(), 0, target.getZ() - attacker.getZ());
            away = away.lengthSqr() < 1e-6 ? Vec3.ZERO : away.normalize().scale(BOSS_PUSH);
            target.setDeltaMovement(away.x, Math.min(0, v.y), away.z);
        } else {
            target.setDeltaMovement(v.x, LAUNCH_VELOCITY, v.z);
        }
        // o jogador é movido pelo cliente: syncVelocity manda a velocidade nova a ele (e aos outros, para os mobs)
        target.syncVelocity = true;
    }

    public static boolean isAirWeapon(ItemStack stack) {
        return Elements.is(stack, Element.AIR) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
