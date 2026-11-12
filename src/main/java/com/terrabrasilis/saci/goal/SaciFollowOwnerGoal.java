package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Servo no comando "Me segue": acompanha o dono a ~3 blocos e teleporta quando fica longe demais. */
public class SaciFollowOwnerGoal extends Goal {
    public static final double TELEPORT_DISTANCE = 24;
    private static final double FOLLOW_DISTANCE = 3, STOP_DISTANCE = 2.5, SPEED = 1.2;
    private final SaciEntity saci;
    private int repathTimer;

    public SaciFollowOwnerGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private ServerPlayer owner() {
        return saci.level() instanceof ServerLevel level ? saci.servant().owner(level).orElse(null) : null;
    }

    @Override
    public boolean canUse() {
        return saci.getState() == SaciState.SERVANT && saci.servant().command() == SaciCommand.FOLLOW && owner() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        ServerPlayer owner = owner();
        if (owner == null) return;
        if (owner.level() != saci.level() || saci.distanceTo(owner) > TELEPORT_DISTANCE) {
            if (owner.level() == saci.level()) teleportNear(owner);
            return;
        }
        double dist = saci.distanceTo(owner);
        if (dist <= STOP_DISTANCE) {
            saci.getNavigation().stop();
        } else if (dist > FOLLOW_DISTANCE && --repathTimer <= 0) {
            repathTimer = 10;
            saci.getNavigation().moveTo(owner, SPEED);
        }
    }

    private void teleportNear(ServerPlayer owner) {
        for (int i = 0; i < 12; i++) {
            double x = owner.getX() + Mth.nextInt(saci.getRandom(), -3, 3);
            double z = owner.getZ() + Mth.nextInt(saci.getRandom(), -3, 3);
            AABB box = saci.getBoundingBox().move(x - saci.getX(), owner.getY() - saci.getY(), z - saci.getZ());
            if (saci.level().noCollision(saci, box)) {
                moveTo(x, owner.getY(), z);
                return;
            }
        }
        moveTo(owner.getX(), owner.getY(), owner.getZ());
    }

    private void moveTo(double x, double y, double z) {
        saci.getNavigation().stop();
        saci.teleportTo(x, y, z);
        saci.whirlwindParticles((ServerLevel) saci.level());
    }
}
