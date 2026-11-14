package com.terrabrasilis.iara.goal;

import com.terrabrasilis.iara.IaraCharm;
import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.iara.IaraState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jspecify.annotations.Nullable;

/** Lutando: nada até o jogador mais próximo que está na água e arranha; sem ninguém na água por perto, volta para a pedra. */
public class IaraAttackGoal extends Goal {
    /** Alcance da luta: jogadores na água a até 16 blocos. */
    public static final double FIGHT_RANGE = 16;
    private static final int ATTACK_COOLDOWN = 20;
    private static final double REACH_SQR = 2.5 * 2.5;

    private final IaraEntity iara;
    private @Nullable ServerPlayer target;
    private int cooldown;
    private int repath;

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
        if (--repath <= 0) {
            repath = 10;
            iara.getNavigation().moveTo(target, 1.2);
        }
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && iara.distanceToSqr(target) <= REACH_SQR && iara.level() instanceof ServerLevel level) {
            cooldown = ATTACK_COOLDOWN;
            iara.triggerAnim("main", "attack");
            iara.doHurtTarget(level, target);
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
