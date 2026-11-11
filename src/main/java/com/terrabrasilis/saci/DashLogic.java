package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Dash do redemoinho (gorro do Saci). Decidido só no servidor. */
public final class DashLogic {
    /** Recarga: 5 s. */
    public static final int COOLDOWN_TICKS = 100;
    /** Velocidade horizontal inicial; calibrada para ~5 blocos no chão plano (ajuste na Task 16). */
    public static final double DASH_SPEED = 2.2;

    private DashLogic() {}

    /** Aplica o dash se o jogador usa o gorro, não está em recarga, não é espectador e não está dentro de bloco. */
    public static boolean tryDash(ServerPlayer player) {
        if (player.isSpectator() || !SaciHat.isWearing(player)) return false;
        long now = player.level().getGameTime();
        if (now < player.getData(ModAttachments.DASH_READY_AT)) return false;
        if (!player.level().noCollision(player)) return false;
        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0, look.z);
        if (horizontal.lengthSqr() < 1e-6) return false;
        horizontal = horizontal.normalize().scale(DASH_SPEED);
        player.setDeltaMovement(horizontal.x, player.getDeltaMovement().y, horizontal.z);
        // o cliente é quem move o jogador: syncVelocity faz o servidor enviar a velocidade nova ao próprio jogador
        // (no 26.3 needsSync só atualiza quem está vendo; quem empurra o jogador é syncVelocity)
        player.syncVelocity = true;
        player.resetFallDistance();
        player.setData(ModAttachments.DASH_READY_AT, now + COOLDOWN_TICKS);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 12, 0.4, 0.4, 0.4, 0.05);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST,
                    SoundSource.PLAYERS, 0.6f, 1.4f);
        }
        return true;
    }
}
