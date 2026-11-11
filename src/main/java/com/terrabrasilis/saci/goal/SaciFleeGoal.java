package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** FLEE: corre para longe do jogador mais próximo, pulando numa perna só. */
public class SaciFleeGoal extends Goal {
    private static final double FLEE_SPEED = 1.4;
    private final SaciEntity saci;

    public SaciFleeGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return saci.getState() == SaciState.FLEE;
    }

    @Override
    public void tick() {
        if (!saci.getNavigation().isDone()) return;
        Player threat = saci.level().getNearestPlayer(saci, 16);
        Vec3 dest = threat != null
                ? DefaultRandomPos.getPosAway(saci, 16, 7, threat.position())
                : DefaultRandomPos.getPos(saci, 10, 7);
        if (dest != null) saci.getNavigation().moveTo(dest.x, dest.y, dest.z, FLEE_SPEED);
    }
}
