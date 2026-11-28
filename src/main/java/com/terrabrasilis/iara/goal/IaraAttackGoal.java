package com.terrabrasilis.iara.goal;

import com.terrabrasilis.iara.IaraCharm;
import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.iara.IaraState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Lutando: nada até o jogador mais próximo que está na água e arranha; sem ninguém na água por perto, volta para a pedra.
 * Na água, com o alvo à vista, nada direto até ele a pelo menos 20% acima da velocidade dele (revisão do usuário,
 * 2026-11-28: "no mínimo tão rápida quanto eu") — o caminho do pathfinding na água é lento demais.
 */
public class IaraAttackGoal extends Goal {
    /** Nado do jogador em sprint, sem encantamento nem armadura de água (~5,6 blocos/s). */
    public static final double PLAYER_SPRINT_SWIM = 0.28;
    /** Velocidade mínima da Iara na perseguição: 20% acima do nado em sprint. */
    public static final double BASE_SWIM_SPEED = 0.34;
    /** Quanto mais rápida que o alvo. */
    public static final double CHASE_FACTOR = 1.2;
    /** Teto de segurança (blocos por tick). */
    private static final double MAX_SWIM_SPEED = 1.0;
    /** Quanto da velocidade desejada ela assume por tick (curva ágil, sem travar). */
    private static final double STEER = 0.35;
    /** Nada direto só até essa distância; mais longe usa o pathfinding. */
    private static final double DIRECT_RANGE = 24;

    /** Alcance da luta: jogadores na água a até 16 blocos. */
    public static final double FIGHT_RANGE = 16;
    private static final int ATTACK_COOLDOWN = 20;
    private static final double REACH_SQR = 2.5 * 2.5;

    private final IaraEntity iara;
    private @Nullable ServerPlayer target;
    private int cooldown;
    private int repath;
    private final SpeedTracker targetSpeed = new SpeedTracker();
    private @Nullable ServerPlayer tracked;

    public IaraAttackGoal(IaraEntity iara) {
        this.iara = iara;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return iara.getState() == IaraState.FIGHTING;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        target = nearestSwimmer();
        if (target == null) {
            iara.getNavigation().stop();
            iara.setState(IaraState.RETURNING);
            return;
        }
        iara.getLookControl().setLookAt(target);
        if (target != tracked) {
            tracked = target;
            targetSpeed.reset();
        }
        targetSpeed.update(target.position());
        if (iara.isInWater() && iara.distanceToSqr(target) < DIRECT_RANGE * DIRECT_RANGE && iara.hasLineOfSight(target)) {
            swimStraightAt(target);
        } else if (--repath <= 0) {
            repath = 10;
            iara.getNavigation().moveTo(target, 1.2);
        }
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && iara.distanceToSqr(target) <= REACH_SQR && iara.level() instanceof ServerLevel level) {
            cooldown = ATTACK_COOLDOWN;
            iara.triggerAnim("strike", "attack");
            iara.doHurtTarget(level, target);
        }
    }

    /** Velocidade de perseguição: 20% acima da do alvo, nunca abaixo da base. */
    public static double chaseSpeed(double targetSpeed) {
        return Math.min(MAX_SWIM_SPEED, Math.max(BASE_SWIM_SPEED, CHASE_FACTOR * targetSpeed));
    }

    /** Nada em linha reta até o alvo, virando o corpo e inclinando (o renderer deita ela de bruços). */
    private void swimStraightAt(ServerPlayer target) {
        repath = 0;
        iara.getNavigation().stop();
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.4, 0).subtract(iara.position().add(0, iara.getBbHeight() * 0.5, 0));
        double dist = to.length();
        double speed = chaseSpeed(targetSpeed.speed());
        if (dist < 2.0) speed = Math.min(speed, Math.max(0, dist - 1.2)); // encosta sem atravessar
        Vec3 want = dist > 1e-4 ? to.scale(speed / dist) : Vec3.ZERO;
        iara.setDeltaMovement(iara.getDeltaMovement().lerp(want, STEER));
        iara.steerThisTick();
        if (to.horizontalDistanceSqr() > 1e-4) {
            float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90f;
            iara.setYRot(yaw);
            iara.yBodyRot = yaw;
        }
        iara.setXRot((float) -(Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    /** Velocidade do alvo em blocos/tick (média móvel; ignora teleportes). */
    public static final class SpeedTracker {
        private static final double MAX_STEP = 2.0;
        private @Nullable Vec3 last;
        private double speed;

        public void update(Vec3 pos) {
            if (last != null) {
                double step = pos.distanceTo(last);
                if (step <= MAX_STEP) speed = speed * 0.8 + step * 0.2;
            }
            last = pos;
        }

        public double speed() {
            return speed;
        }

        public void reset() {
            last = null;
            speed = 0;
        }
    }

    private @Nullable ServerPlayer nearestSwimmer() {
        ServerPlayer best = null;
        for (ServerPlayer p : IaraCharm.playersNear(iara, FIGHT_RANGE)) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || !IaraCharm.inWater(p)) continue;
            if (best == null || p.distanceToSqr(iara) < best.distanceToSqr(iara)) best = p;
        }
        return best;
    }
}
