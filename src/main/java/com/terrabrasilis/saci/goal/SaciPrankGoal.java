package com.terrabrasilis.saci.goal;

import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.registry.ModSounds;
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
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Servo no comando "Apronta com aquele": cola no bicho, rouba o item da mão e o enfraquece assim que encosta,
 * e logo depois o provoca e o mantém correndo atrás, a uma distância segura. Nunca causa dano.
 */
public class SaciPrankGoal extends Goal {
    public static final int DEBUFF_TICKS = 100, TAUNT_TICKS = 160, MAX_TICKS = 600;
    /** Ticks entre encostar (roubo + fraqueza) e a provocação, e entre o fim de uma provocação e a rodada seguinte. */
    public static final int TAUNT_DELAY = 30, ROUND_DELAY = 20;
    public static final double REACH = 2.5;
    /** Provocando: foge enquanto o bicho está mais perto que isto; mais longe, para e espera ele chegar. */
    public static final double KEEP_AWAY = 7.0;
    private static final double SPEED = 1.3, FLEE_SPEED = 1.5;
    private static final int[] FLEE_ANGLES = {0, 35, -35, 70, -70, 110, -110, 150, -150};

    private final SaciEntity saci;
    private int cooldown, repathTimer;
    private boolean contacted;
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
        cooldown = 0;
        repathTimer = 0;
        contacted = false;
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
        if (cooldown > 0) cooldown--;
        if (taunted != null) {
            keepAway(mob);
            return;
        }
        double distance = saci.distanceTo(mob);
        // cola no bicho mesmo dentro do alcance: se ele anda, o Saci acompanha em vez de parar e esperar
        if (distance > 1.5 && (--repathTimer <= 0 || saci.getNavigation().isDone())) {
            repathTimer = 5;
            saci.getNavigation().moveTo(mob, SPEED);
        }
        if (distance > REACH || cooldown > 0) return;
        if (!contacted) {
            contact(level, mob);
        } else if (canTaunt(mob)) {
            taunt(level, mob);
        } else { // quem não pode ser provocado leva roubo e fraqueza de novo a cada rodada
            contacted = false;
            cooldown = DEBUFF_TICKS - TAUNT_DELAY;
        }
    }

    /** Ao encostar: rouba o que o bicho segura e o deixa lento e fraco, tudo de uma vez. */
    private void contact(ServerLevel level, Mob mob) {
        boolean stole = steal(level, mob);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DEBUFF_TICKS, 1));
        mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DEBUFF_TICKS, 0));
        saci.triggerAnim("action", stole ? "steal" : "laugh");
        saci.playSound(ModSounds.SACI_LAUGH.get(), 0.8f, 1.3f);
        contacted = true;
        cooldown = TAUNT_DELAY;
    }

    private void taunt(ServerLevel level, Mob mob) {
        mob.setTarget(saci);
        taunted = mob;
        tauntUntil = level.getGameTime() + TAUNT_TICKS;
        saci.triggerAnim("action", "laugh");
        saci.playSound(ModSounds.SACI_LAUGH.get(), 1.0f, 1.0f);
        repathTimer = 0;
    }

    /** Provocado, o bicho corre atrás: o Saci foge em linha até abrir distância, para, e foge de novo quando ele chega. */
    private void keepAway(Mob mob) {
        double distance = saci.distanceTo(mob);
        if (distance >= KEEP_AWAY) {
            if (!saci.getNavigation().isDone()) saci.getNavigation().stop();
            return;
        }
        if (--repathTimer > 0 && !saci.getNavigation().isDone()) return;
        repathTimer = 15;
        Vec3 here = saci.position();
        Vec3 flat = new Vec3(here.x - mob.getX(), 0, here.z - mob.getZ());
        Vec3 dir = flat.lengthSqr() < 1.0e-4 ? Vec3.directionFromRotation(0, saci.getYRot()) : flat.normalize();
        // direto para longe do bicho; se não há caminho (parede, buraco), tenta abrindo o ângulo para os lados
        for (int angle : FLEE_ANGLES) {
            Vec3 to = here.add(dir.yRot((float) Math.toRadians(angle)).scale(8));
            Path path = saci.getNavigation().createPath(to.x, to.y, to.z, 1);
            if (path == null || path.getEndNode() == null) continue;
            Vec3 end = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
            if (end.distanceTo(mob.position()) < distance + 2) continue;
            saci.getNavigation().moveTo(path, FLEE_SPEED);
            return;
        }
        Vec3 away = DefaultRandomPos.getPosAway(saci, 8, 4, mob.position());
        if (away != null) saci.getNavigation().moveTo(away.x, away.y, away.z, FLEE_SPEED);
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
        if (taunted != null) { // fim da provocação: volta a colar no bicho para a rodada seguinte
            contacted = false;
            cooldown = ROUND_DELAY;
        }
        taunted = null;
    }

    @Override
    public void stop() {
        clearTaunt();
        saci.getNavigation().stop();
    }
}
