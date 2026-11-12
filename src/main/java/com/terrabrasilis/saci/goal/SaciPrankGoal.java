package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Servo no comando "Apronta com aquele": rouba o item, enfraquece ou provoca o bicho. Nunca causa dano. */
public class SaciPrankGoal extends Goal {
    public static final int ACTION_INTERVAL = 60, DEBUFF_TICKS = 100, TAUNT_TICKS = 160, MAX_TICKS = 600;
    public static final double REACH = 2.0;
    private static final double SPEED = 1.3;

    private final SaciEntity saci;
    private int cooldown = ACTION_INTERVAL, actionIndex, repathTimer;
    private long tauntUntil;
    private @Nullable Mob taunted;

    public SaciPrankGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private @Nullable Mob target() {
        if (!(saci.level() instanceof ServerLevel level)) return null;
        return saci.servant().prankTarget().map(level::getEntity).filter(e -> e instanceof Mob m && m.isAlive())
                .map(e -> (Mob) e).orElse(null);
    }

    private boolean active() {
        return saci.getState() == SaciState.SERVANT && saci.servant().command() == SaciCommand.PRANK;
    }

    @Override
    public boolean canUse() {
        return active() && saci.level() instanceof ServerLevel level && saci.servant().owner(level).isPresent();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        cooldown = ACTION_INTERVAL;
        actionIndex = 0;
    }

    @Override
    public void tick() {
        ServerLevel level = (ServerLevel) saci.level();
        Mob mob = target();
        if (mob == null || level.getGameTime() - saci.servant().prankStartedAt() > MAX_TICKS) {
            saci.servant().setCommand(SaciCommand.FOLLOW);
            return;
        }
        expireTaunt(level);
        saci.getLookControl().setLookAt(mob);
        if (taunted != null) { // provocado, o bicho corre atrás: o Saci se mantém longe
            if (--repathTimer <= 0 || saci.getNavigation().isDone()) {
                repathTimer = 10;
                Vec3 away = DefaultRandomPos.getPosAway(saci, 8, 4, mob.position());
                if (away != null) saci.getNavigation().moveTo(away.x, away.y, away.z, SPEED);
            }
            return;
        }
        if (saci.distanceTo(mob) > REACH) {
            if (--repathTimer <= 0) {
                repathTimer = 10;
                saci.getNavigation().moveTo(mob, SPEED);
            }
            return;
        }
        saci.getNavigation().stop();
        if (--cooldown > 0) return;
        cooldown = ACTION_INTERVAL;
        act(level, mob);
    }

    private void act(ServerLevel level, Mob mob) {
        for (int tries = 0; tries < 3; tries++) {
            int action = actionIndex++ % 3;
            if (action == 0) {
                if (steal(level, mob)) return;
            } else if (action == 1) {
                mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DEBUFF_TICKS, 1));
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DEBUFF_TICKS, 0));
                return;
            } else if (canTaunt(mob)) {
                mob.setTarget(saci);
                taunted = mob;
                tauntUntil = level.getGameTime() + TAUNT_TICKS;
                return;
            }
        }
    }

    /** Provocar bichos que explodem ou atacam de longe poria o dono em risco: esses só levam roubo e fraqueza. */
    private static boolean canTaunt(Mob mob) {
        return !(mob instanceof Creeper || mob instanceof RangedAttackMob || mob instanceof Ghast || mob instanceof Blaze
                || mob instanceof Evoker || mob instanceof Warden || mob instanceof EnderDragon || mob instanceof WitherBoss);
    }

    /** Rouba o item da mão principal e joga na direção do dono. */
    private boolean steal(ServerLevel level, Mob mob) {
        ItemStack held = mob.getItemBySlot(EquipmentSlot.MAINHAND);
        if (held.isEmpty()) return false;
        mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        ServerPlayer owner = saci.servant().owner(level).orElse(null);
        Vec3 from = saci.position().add(0, 0.5, 0);
        ItemEntity drop = new ItemEntity(level, from.x, from.y, from.z, held);
        drop.setPickUpDelay(40); // o bicho não pega de volta na hora
        if (owner != null) {
            Vec3 to = owner.position();
            if (from.distanceToSqr(to) < 4) {
                drop.setPos(to.x, to.y, to.z);
            } else {
                Vec3 dir = to.subtract(from).normalize().scale(0.4);
                drop.setDeltaMovement(dir.x, 0.3, dir.z);
            }
        }
        level.addFreshEntity(drop);
        return true;
    }

    private void expireTaunt(ServerLevel level) {
        if (taunted != null && (level.getGameTime() >= tauntUntil || !taunted.isAlive())) clearTaunt();
    }

    private void clearTaunt() {
        if (taunted != null && taunted.getTarget() == saci) taunted.setTarget(null);
        taunted = null;
    }

    @Override
    public void stop() {
        clearTaunt();
        saci.getNavigation().stop();
    }
}
