package com.terrabrasilis.cuca.phase;

import com.terrabrasilis.cuca.CucaFight;
import com.terrabrasilis.cuca.CucaLair;
import com.terrabrasilis.cuca.CucaMagic;
import com.terrabrasilis.cuca.CucaPhase;
import com.terrabrasilis.elemento.Element;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * Ar (200–0): o vento gira o salão e arrasta todo mundo, a cantiga vem mais vezes e ela some e reaparece o tempo todo;
 * rajadas que arremessam contra a parede, um bote por trás e o Olho do furacão, que esmaga tudo o que está fora do
 * centro: só escapa quem estiver a até 4 blocos do caldeirão.
 */
public final class AirPhase implements CucaPhase {
    public static final int SWIRL_INTERVAL = 15;
    public static final double SWIRL_PUSH = 0.3;
    public static final double GUST_PUSH = 1.6;
    public static final double GUST_LIFT = 0.5;
    /** Quem chega a esta distância da parede até 1,5 s depois da rajada é esmagado contra ela. */
    public static final double SLAM_MARGIN = 1.5;
    public static final int SLAM_DELAY = 5;
    public static final int SLAM_TICKS = 30;
    public static final int BLINK_WARN = 12;
    public static final double BLINK_RANGE = 3.0;
    public static final double EYE_RADIUS = 4.0;

    private boolean eye;

    @Override
    public Element element() {
        return Element.AIR;
    }

    @Override
    public int lullabyInterval() {
        return 280;
    }

    @Override
    public int teleportInterval() {
        return 80;
    }

    @Override
    public void start(CucaFight fight) {
        fight.sound(SoundEvents.ELYTRA_FLYING, 2.5f, 0.6f);
    }

    @Override
    public void tick(CucaFight fight) {
        Vec3 center = fight.center();
        double a = fight.age() * 0.12;
        for (int i = 0; i < 3; i++) {
            double r = 5 + i * 5, b = a + i * 2.1;
            fight.fx(ParticleTypes.CLOUD, center.add(Math.cos(b) * r, 0.6 + i * 1.5, Math.sin(b) * r), 1, 0.2, 0.2, 0.0);
        }
        if (fight.age() % SWIRL_INTERVAL != 0) return;
        for (ServerPlayer p : fight.fighters()) swirl(fight, p);
    }

    /** O redemoinho: um arrasto de lado em volta do centro (e para fora, durante o aviso do Olho do furacão). */
    public boolean swirl(CucaFight fight, ServerPlayer player) {
        Vec3 out = CucaFight.flat(player.position().subtract(fight.center()));
        if (out.length() < 1.5) return false;
        Vec3 radial = out.normalize();
        Vec3 push = new Vec3(-radial.z, 0, radial.x).scale(SWIRL_PUSH);
        if (eye && out.length() > EYE_RADIUS) push = push.add(radial.scale(0.15));
        CucaFight.shove(player, push);
        return true;
    }

    @Override
    public void attack(CucaFight fight, ServerPlayer target, boolean second) {
        if (second) blink(fight, target);
        else gust(fight, target);
    }

    /** Uma rajada arremessa {@code target} para longe dela: golpe comum, e forte se ele for parar na parede. */
    public void gust(CucaFight fight, ServerPlayer target) {
        Vec3 away = CucaFight.flat(target.position().subtract(fight.cuca().position()));
        away = away.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : away.normalize();
        CucaMagic.hit(target, fight.cuca(), CucaMagic.Strength.COMMON);
        CucaFight.shove(target, away.scale(GUST_PUSH).add(0, GUST_LIFT, 0));
        fight.fx(ParticleTypes.GUST, target.position().add(0, 1, 0), 3, 0.4, 0.4, 0.0);
        fight.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2f, 0.8f);
        boolean[] slammed = {false};
        fight.schedule(SLAM_TICKS, left -> {
            if (!slammed[0] && left <= SLAM_TICKS - SLAM_DELAY && target.isAlive() && nearWall(fight, target)) {
                slammed[0] = true;
                CucaMagic.hit(target, fight.cuca(), CucaMagic.Strength.STRONG);
                fight.fx(ParticleTypes.EXPLOSION, target.position().add(0, 1, 0), 2, 0.3, 0.3, 0.0);
            }
        }, () -> {});
    }

    public boolean nearWall(CucaFight fight, ServerPlayer player) {
        return CucaFight.horizontalDistance(player.position(), fight.center()) >= CucaLair.ARENA_RADIUS - SLAM_MARGIN;
    }

    /** Ela reaparece atrás de {@code target} e bate: golpe forte em quem ainda está ao alcance do cajado. */
    public void blink(CucaFight fight, ServerPlayer target) {
        Vec3 behind = target.position().subtract(CucaFight.flat(target.getLookAngle()).normalize().scale(2));
        BlockPos spot = BlockPos.containing(behind.x, fight.floorY(), behind.z);
        if (!CucaLair.insideArena(spot.getX() - fight.cauldron().getX(), spot.getZ() - fight.cauldron().getZ()) || !fight.roomFor(spot)) {
            spot = BlockPos.containing(target.getX(), fight.floorY(), target.getZ());
        }
        if (fight.roomFor(spot)) fight.moveTo(spot); // sem espaço (alvo colado na parede ou num pilar), ela ataca de onde está
        fight.schedule(BLINK_WARN, null, () -> {
            fight.cuca().triggerAnim("action", "staff");
            fight.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.5f);
            for (ServerPlayer p : fight.fighters()) {
                if (fight.cuca().distanceTo(p) <= BLINK_RANGE) CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.STRONG);
            }
        });
    }

    public boolean eye() {
        return eye;
    }

    @Override
    public void lethalWarn(CucaFight fight) {
        eye = true;
    }

    @Override
    public void lethalTick(CucaFight fight, int ticksLeft) {
        Vec3 center = fight.center();
        for (int i = 0; i < 20; i++) {
            double a = i * Math.PI / 10 - ticksLeft * 0.25;
            fight.fx(ParticleTypes.END_ROD, center.add(Math.cos(a) * EYE_RADIUS, 0.2 + (i % 4) * 0.8, Math.sin(a) * EYE_RADIUS), 1, 0, 0, 0.0);
        }
        double r = EYE_RADIUS + (CucaLair.ARENA_RADIUS - EYE_RADIUS) * ticksLeft / CucaFight.LETHAL_WARN_TICKS;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12 + ticksLeft * 0.3;
            fight.fx(ParticleTypes.CLOUD, center.add(Math.cos(a) * r, 1.5, Math.sin(a) * r), 1, 0.2, 1.0, 0.0);
        }
        if (ticksLeft % 20 == 0) fight.sound(SoundEvents.ELYTRA_FLYING, 3f, 1.2f);
    }

    @Override
    public boolean escapes(CucaFight fight, ServerPlayer player) {
        return CucaFight.horizontalDistance(player.position(), fight.center()) <= EYE_RADIUS;
    }

    @Override
    public void lethalEnd(CucaFight fight) {
        fight.fx(ParticleTypes.EXPLOSION, fight.center().add(0, 2, 0), 60, 9, 2, 0.0);
        fight.fx(ParticleTypes.GUST, fight.center().add(0, 2, 0), 40, 9, 2, 0.0);
        fight.sound(SoundEvents.GENERIC_EXPLODE.value(), 3f, 1.4f);
        eye = false;
    }

    @Override
    public void end(CucaFight fight) {
        eye = false;
    }
}
