package com.terrabrasilis.curupira.goal;

import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.curupira.CurupiraState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/** Lutando: corre até o alvo e bate; se o alvo some, morre, vira criativo ou foge para longe, a luta acaba. */
public class CurupiraFightGoal extends Goal {
    private static final int ATTACK_COOLDOWN = 20;
    private static final double GIVE_UP_DISTANCE = 32;
    private final CurupiraEntity curupira;
    private int cooldown;
    private int repath;

    public CurupiraFightGoal(CurupiraEntity curupira) {
        this.curupira = curupira;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return curupira.getState() == CurupiraState.FIGHTING;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = curupira.getTarget();
        if (target == null || !target.isAlive() || curupira.distanceTo(target) > GIVE_UP_DISTANCE
                || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            curupira.endFight();
            return;
        }
        curupira.getLookControl().setLookAt(target);
        if (--repath <= 0) {
            repath = 8;
            curupira.getNavigation().moveTo(target, 1.2);
        }
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && curupira.isWithinMeleeAttackRange(target) && curupira.level() instanceof ServerLevel level) {
            cooldown = ATTACK_COOLDOWN;
            curupira.triggerAnim("strike", "attack");
            curupira.doHurtTarget(level, target);
        }
    }
}
