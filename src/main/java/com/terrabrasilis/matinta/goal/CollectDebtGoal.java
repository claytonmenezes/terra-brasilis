package com.terrabrasilis.matinta.goal;

import com.terrabrasilis.matinta.MatintaEntity;
import com.terrabrasilis.matinta.MatintaState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;

/** A velha cobrando anda até uns 3 blocos do devedor e fica encarando; não ataca. */
public class CollectDebtGoal extends Goal {
    /** Perto assim ela para e só encara. */
    public static final double STOP_DISTANCE = 3.0;
    /** De quantos em quantos ticks recalcula o caminho. */
    static final int REPATH_TICKS = 10;
    static final double SPEED = 1.0;

    private final MatintaEntity crone;
    private int repathIn;

    public CollectDebtGoal(MatintaEntity crone) {
        this.crone = crone;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return crone.getState() == MatintaState.COLLECTING && crone.getCollecting() != null;
    }

    @Override
    public void start() {
        repathIn = 0;
    }

    @Override
    public void stop() {
        crone.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        ServerPlayer debtor = crone.getCollecting();
        if (debtor == null) return;
        crone.getLookControl().setLookAt(debtor, 30f, 30f);
        if (crone.distanceToSqr(debtor) <= STOP_DISTANCE * STOP_DISTANCE) {
            crone.getNavigation().stop();
        } else if (--repathIn <= 0) {
            repathIn = REPATH_TICKS;
            crone.getNavigation().moveTo(debtor, SPEED);
        }
    }
}
