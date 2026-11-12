package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Servo parado: fica no ponto do "Fica aqui" (também sem dono, ou sem comando que o mova). */
public class SaciStayGoal extends Goal {
    private static final double SPEED = 1.0;
    private final SaciEntity saci;

    public SaciStayGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (saci.getState() != SaciState.SERVANT || !(saci.level() instanceof ServerLevel level)) return false;
        boolean hasOwner = saci.servant().owner(level).isPresent(); // reavalia o dono (pode mudar o comando)
        return saci.servant().command() == SaciCommand.STAY || !hasOwner;
    }

    /** Sem dono e sem "Fica aqui": espera onde está (não volta a um ponto antigo). */
    @Override
    public void start() {
        if (saci.servant().command() != SaciCommand.STAY) saci.servant().setStayPos(saci.blockPosition());
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        Vec3 stay = Vec3.atBottomCenterOf(saci.servant().stayPos());
        double dist = Math.hypot(saci.getX() - stay.x, saci.getZ() - stay.z);
        if (dist > 0.6) {
            if (saci.getNavigation().isDone()) saci.getNavigation().moveTo(stay.x, stay.y, stay.z, SPEED);
        } else {
            saci.getNavigation().stop();
        }
    }
}
