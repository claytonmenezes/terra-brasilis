package com.terrabrasilis.saci.goal;

import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Servo no comando "Junta as coisas": recolhe itens do chão, leva ao dono, larga aos pés dele e volta a FOLLOW. */
public class SaciGatherGoal extends Goal {
    public static final int RADIUS = 12, MAX_STACKS = 9;
    /** Ticks procurando antes de desistir e entregar o que já tem. */
    public static final int MAX_COLLECT_TICKS = 300;
    private static final int TARGET_TIMEOUT = 100;
    private static final double SPEED = 1.3, PICKUP_REACH = 1.5, DELIVER_REACH = 2.0;

    private final SaciEntity saci;
    private int repathTimer, collectTicks, targetTicks;
    private @Nullable ItemEntity target;
    private final Set<ItemEntity> ignored = new HashSet<>();

    public SaciGatherGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return saci.getState() == SaciState.SERVANT && saci.servant().command() == SaciCommand.GATHER
                && saci.level() instanceof ServerLevel level
                && saci.servant().owner(level).filter(o -> o.level() == level).isPresent();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        collectTicks = 0;
        targetTicks = 0;
        target = null;
        ignored.clear();
    }

    /** O Saci pega esse item? Gorros e garrafas do Saci ficam onde estão. */
    private boolean wanted(ItemEntity e) {
        if (!e.isAlive() || ignored.contains(e)) return false;
        ItemStack s = e.getItem();
        if (s.isEmpty() || s.is(ModItems.SACI_HAT.get()) || s.is(ModItems.SACI_BOTTLE.get())) return false;
        return saci.servant().canCarry(s);
    }

    private @Nullable ItemEntity findTarget() {
        ItemEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (ItemEntity e : saci.level().getEntitiesOfClass(ItemEntity.class, saci.getBoundingBox().inflate(RADIUS), this::wanted)) {
            double d = e.distanceToSqr(saci);
            if (d <= (double) RADIUS * RADIUS && d < bestDist) {
                best = e;
                bestDist = d;
            }
        }
        return best;
    }

    @Override
    public void tick() {
        ServerLevel level = (ServerLevel) saci.level();
        ServerPlayer owner = saci.servant().owner(level).orElse(null);
        if (owner == null) return;
        boolean collecting = collectTicks++ < MAX_COLLECT_TICKS;
        if (collecting && (target == null || !wanted(target))) {
            target = findTarget();
            targetTicks = 0;
        }
        if (collecting && target != null) {
            gather();
            return;
        }
        if (saci.servant().carried().isEmpty()) {
            saci.servant().setCommand(SaciCommand.FOLLOW);
            return;
        }
        deliver(level, owner);
    }

    private void gather() {
        ItemEntity item = target;
        if (item == null) return;
        saci.getLookControl().setLookAt(item);
        if (saci.distanceTo(item) <= PICKUP_REACH) {
            saci.servant().pickUp(item);
            saci.getNavigation().stop();
            target = null;
            return;
        }
        if (++targetTicks > TARGET_TIMEOUT) {
            ignored.add(item);
            target = null;
            return;
        }
        if (--repathTimer <= 0) {
            repathTimer = 10;
            saci.getNavigation().moveTo(item.getX(), item.getY(), item.getZ(), SPEED);
        }
    }

    private void deliver(ServerLevel level, ServerPlayer owner) {
        saci.getLookControl().setLookAt(owner);
        if (saci.distanceTo(owner) <= DELIVER_REACH) {
            saci.getNavigation().stop();
            saci.servant().deliverCarried(level, owner);
            saci.servant().setCommand(SaciCommand.FOLLOW);
            return;
        }
        if (--repathTimer <= 0) {
            repathTimer = 10;
            saci.getNavigation().moveTo(owner, SPEED);
        }
    }

    @Override
    public void stop() {
        target = null;
        saci.getNavigation().stop();
    }
}
