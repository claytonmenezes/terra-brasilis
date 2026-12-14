package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * A cantiga: a Cuca para e canta, com aviso. Quando o canto fecha, quem voa cai e fica sem voo; quem está no chão e à
 * vista dela adormece (preso) e leva um golpe forte em cheio; quem está no chão atrás de um pilar escapa.
 */
public final class CucaLullaby {
    /** Do aviso ao efeito: 4 s. */
    public static final int WARN_TICKS = 80;
    /** Quem voava fica sem voo por 6 s. */
    public static final int GROUND_TICKS = 120;
    /** Quem adormece fica preso por 3 s… */
    public static final int SLEEP_TICKS = 60;
    /** …e leva o golpe forte 1,5 s depois. */
    public static final int STRIKE_DELAY = 30;

    public enum Outcome { FELL, SLEPT, SPARED }

    private CucaLullaby() {}

    public static void start(CucaFight fight) {
        fight.setBusy(true);
        fight.resetLullaby();
        fight.cuca().setSinging(true);
        fight.announce("message.terrabrasilis.cuca.lullaby");
        fight.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.5f, 0.7f);
        fight.schedule(WARN_TICKS, left -> {
            Vec3 head = fight.cuca().position().add(0, 3.2, 0);
            fight.fx(ParticleTypes.NOTE, head, 2, 0.8, 0.3, 1.0);
            if (left % 10 == 0) fight.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 3f, 0.5f + (left / 10) * 0.07f);
        }, () -> resolve(fight));
    }

    public static void resolve(CucaFight fight) {
        for (ServerPlayer p : fight.fighters()) apply(fight, p);
        fight.cuca().setSinging(false);
        fight.setBusy(false);
        fight.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 2f, 1.4f);
    }

    /** O que a cantiga faz com {@code player} no instante em que fecha. */
    public static Outcome apply(CucaFight fight, ServerPlayer player) {
        if (player.getAbilities().flying || player.isFallFlying()) {
            player.addEffect(new MobEffectInstance(ModEffects.GROUNDED, GROUND_TICKS, 0));
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.stopFallFlying();
            player.sendOverlayMessage(Component.translatable("message.terrabrasilis.cuca.lullaby.fell"));
            return Outcome.FELL;
        }
        if (!sees(fight.cuca(), player)) return Outcome.SPARED;
        player.addEffect(new MobEffectInstance(ModEffects.SPELLBOUND, SLEEP_TICKS, 0));
        CucaFight.shove(player, new Vec3(0, Math.min(0, player.getDeltaMovement().y), 0));
        player.sendOverlayMessage(Component.translatable("message.terrabrasilis.cuca.lullaby.slept"));
        fight.schedule(STRIKE_DELAY, null, () -> {
            if (player.isAlive() && player.hasEffect(ModEffects.SPELLBOUND) && fight.fighters().contains(player)) {
                fight.cuca().triggerAnim("action", "cast");
                CucaMagic.hit(player, fight.cuca(), CucaMagic.Strength.STRONG);
            }
        });
        return Outcome.SLEPT;
    }

    /** Ela vê o jogador se nada tapa a linha dos olhos dela até a cabeça ou até os pés dele. */
    public static boolean sees(CucaEntity cuca, ServerPlayer player) {
        Vec3 eyes = cuca.getEyePosition();
        return clear(cuca, eyes, player.getEyePosition()) || clear(cuca, eyes, player.position().add(0, 0.3, 0));
    }

    private static boolean clear(CucaEntity cuca, Vec3 from, Vec3 to) {
        return cuca.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()))
                .getType() == HitResult.Type.MISS;
    }
}
