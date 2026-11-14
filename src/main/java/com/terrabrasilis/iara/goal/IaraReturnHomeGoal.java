package com.terrabrasilis.iara.goal;

import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.iara.IaraState;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Voltando: nada/anda até a pedra e senta de novo (o canto recomeça). */
public class IaraReturnHomeGoal extends Goal {
    private static final double ARRIVE = 1.5;
    private final IaraEntity iara;
    private int repath;

    public IaraReturnHomeGoal(IaraEntity iara) {
        this.iara = iara;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return iara.getState() == IaraState.RETURNING;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BlockPos home = iara.getHome();
        if (home == null) {
            iara.setHome(iara.blockPosition());
            iara.setState(IaraState.SEATED);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(home);
        if (iara.position().distanceTo(spot) <= ARRIVE) {
            iara.getNavigation().stop();
            iara.setState(IaraState.SEATED);
            return;
        }
        if (--repath <= 0 || iara.getNavigation().isDone()) {
            repath = 20;
            iara.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.2);
        }
    }
}
