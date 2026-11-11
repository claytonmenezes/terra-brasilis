package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import com.terrabrasilis.saci.SaciTargeting;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** APPROACH: persegue o alvo escolhido pelo target selector ({@code Mob#getTarget}) e rouba ao encostar. */
public class SaciApproachGoal extends Goal {
    private final SaciEntity saci;

    public SaciApproachGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private @Nullable Player target() {
        return saci.getTarget() instanceof Player p && SaciTargeting.isValidTarget(p) ? p : null;
    }

    @Override
    public boolean canUse() {
        return saci.getState() == SaciState.APPROACH && target() != null;
    }

    @Override
    public void stop() {
        saci.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Player target = target();
        if (target == null) return;
        saci.getLookControl().setLookAt(target, 30f, 30f);
        if (saci.distanceTo(target) <= SaciEntity.STEAL_REACH) {
            saci.stealFrom(target);
        } else if (saci.getNavigation().isDone() || saci.tickCount % 10 == 0) {
            saci.getNavigation().moveTo(target, 1.2);
        }
    }
}
