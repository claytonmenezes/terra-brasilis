package com.terrabrasilis.boitata.goal;

import com.terrabrasilis.boitata.BoitataEntity;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** De perto (≤ 4 blocos): avança e dá o bote — dano e põe o alvo em chamas. */
public class BoitataLungeGoal extends Goal {
    public static final double RANGE = 4.0;
    public static final double BITE_REACH = 2.5;
    public static final int COOLDOWN = 20;
    public static final float IGNITE_SECONDS = 4.0f;

    private final BoitataEntity boitata;
    private int cooldown;

    public BoitataLungeGoal(BoitataEntity boitata) {
        this.boitata = boitata;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = boitata.getTarget();
        return target != null && target.isAlive() && !boitata.isLeaving() && boitata.distanceTo(target) <= RANGE;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = boitata.getTarget();
        if (target == null) return;
        boitata.getLookControl().setLookAt(target, 30f, 30f);
        boitata.getNavigation().moveTo(target, 1.3);
        if (--cooldown <= 0 && boitata.distanceTo(target) <= BITE_REACH && boitata.level() instanceof ServerLevel level) {
            cooldown = COOLDOWN;
            boitata.triggerAnim("action", "lunge");
            if (boitata.doHurtTarget(level, target)) target.igniteForSeconds(IGNITE_SECONDS);
        }
    }
}
