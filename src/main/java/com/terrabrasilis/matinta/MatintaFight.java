package com.terrabrasilis.matinta;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A luta da Matinta, uma fase por vez: paira em volta do alvo soltando rajadas (HOVER), prepara o assobio parada no ar
 * (WINDUP; um golpe nela cancela), mergulha no alvo (DIVE) e fica no chão, vulnerável, por um tempo (GROUNDED).
 * Um tick por tick de servidor, chamado pela entidade enquanto ela luta; sem estado salvo (recomeça pairando).
 */
public final class MatintaFight {
    public static final int GUST_INTERVAL = 80;
    public static final float GUST_DAMAGE = 4f;
    /** Velocidade para cima de quem a rajada acerta: sobe uns 6 blocos. */
    public static final double GUST_LAUNCH = 1.0;
    public static final int WHISTLE_INTERVAL = 240, WHISTLE_WINDUP = 20, WHISTLE_RADIUS = 10;
    public static final int NAUSEA_TICKS = 100, SLOW_TICKS = 60;
    public static final float DIVE_DAMAGE = 7f;
    public static final int GROUND_TICKS = 60;
    public static final int HOVER_MIN = 3, HOVER_MAX = 6;
    public static final int GIVE_UP_DIST = 48, GIVE_UP_TICKS = 600;
    /** Enfurecida (vida ≤ metade): três rajadas com este intervalo entre elas. */
    public static final int BURST_GAP = 10;
    /** Enfurecida, voa mais depressa. */
    public static final double SPEED = 0.3, ENRAGED_SPEED = 0.45, DIVE_SPEED = 0.8;
    /** Pairando, dá voltas a esta distância do alvo; a rajada alcança até {@link #GUST_RANGE}. */
    public static final double ORBIT_RADIUS = 7, GUST_RANGE = 24;
    /** Ela não persegue o alvo além desta distância de onde a luta começou: dá para fugir dela correndo. */
    public static final double CHASE_RADIUS = 24;
    private static final float GUST_SPEED = 1.1f;
    private static final int DIVE_TIMEOUT = 60, GROUND_SCAN = 16;

    public enum Phase { HOVER, WINDUP, DIVE, GROUNDED }

    private final MatintaEntity m;
    private Phase phase = Phase.HOVER;
    private int gustIn = GUST_INTERVAL, burstLeft, whistleIn = WHISTLE_INTERVAL, phaseTicks, groundedTicks, gustsShot;
    private double orbitAngle;
    private Vec3 anchor = Vec3.ZERO;

    MatintaFight(MatintaEntity matinta) {
        this.m = matinta;
    }

    public Phase phase() {
        return phase;
    }

    /** Quantas rajadas ela já soltou nesta luta. */
    public int gustsShot() {
        return gustsShot;
    }

    /** Começo (ou recomeço) da luta: pairando, com os relógios cheios. */
    public void reset() {
        enter(Phase.HOVER);
        gustIn = GUST_INTERVAL;
        whistleIn = WHISTLE_INTERVAL;
        burstLeft = 0;
        orbitAngle = m.getRandom().nextDouble() * Mth.TWO_PI;
        anchor = m.position();
    }

    /** Para os testes e o comando de depuração: ticks até a próxima rajada e até o próximo assobio. */
    public void setTimers(int gustIn, int whistleIn) {
        this.gustIn = gustIn;
        this.whistleIn = whistleIn;
    }

    private void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
        groundedTicks = 0;
        m.setWindingUp(next == Phase.WINDUP);
        m.setFightPhase(next);
        m.setNoGravity(next != Phase.GROUNDED);
    }

    /** Um golpe nela durante o preparo cancela o assobio: volta a pairar e o relógio do assobio recomeça. */
    public void onHurt() {
        if (phase != Phase.WINDUP) return;
        enter(Phase.HOVER);
        whistleIn = WHISTLE_INTERVAL;
    }

    public void tick(ServerLevel level, @Nullable LivingEntity target) {
        phaseTicks++;
        if (target != null) face(target);
        switch (phase) {
            case HOVER -> hover(level, target);
            case WINDUP -> {
                m.setDeltaMovement(Vec3.ZERO);
                if (phaseTicks >= WHISTLE_WINDUP) {
                    whistle(level);
                    enter(Phase.DIVE);
                }
            }
            case DIVE -> dive(level, target);
            case GROUNDED -> {
                Vec3 v = m.getDeltaMovement();
                m.setDeltaMovement(0, v.y, 0);
                // os 60 ticks contam com ela no chão (ou boiando); o teto evita que fique presa caindo sem fim
                if (m.onGround() || m.isInWater()) groundedTicks++;
                if (groundedTicks >= GROUND_TICKS || phaseTicks >= GROUND_TICKS * 3) {
                    enter(Phase.HOVER);
                    whistleIn = WHISTLE_INTERVAL;
                }
            }
        }
    }

    private void hover(ServerLevel level, @Nullable LivingEntity target) {
        double speed = m.isEnraged() ? ENRAGED_SPEED : SPEED;
        if (target == null) {
            m.setDeltaMovement(m.getDeltaMovement().scale(0.8));
            return;
        }
        // dá voltas em torno do alvo, à meia altura da faixa de voo sobre o chão de onde ela está
        orbitAngle += speed / ORBIT_RADIUS;
        double wx = target.getX() + Math.cos(orbitAngle) * ORBIT_RADIUS, wz = target.getZ() + Math.sin(orbitAngle) * ORBIT_RADIUS;
        // presa ao lugar da luta: se o alvo foge, ela fica para trás (e desiste se ele não voltar)
        double ax = wx - anchor.x, az = wz - anchor.z, far = Math.sqrt(ax * ax + az * az);
        if (far > CHASE_RADIUS) {
            wx = anchor.x + ax / far * CHASE_RADIUS;
            wz = anchor.z + az / far * CHASE_RADIUS;
        }
        double wy = groundBelow(level, target.getY()) + (HOVER_MIN + HOVER_MAX) / 2.0;
        Vec3 to = new Vec3(wx - m.getX(), wy - m.getY(), wz - m.getZ());
        Vec3 v = to.scale(0.2);
        if (v.lengthSqr() > speed * speed) v = v.normalize().scale(speed);
        m.setDeltaMovement(v);

        if (--whistleIn <= 0) {
            enter(Phase.WINDUP);
            m.playSound(ModSounds.MATINTA_WHISTLE.get(), 2.5f, 0.7f);
            return;
        }
        if (--gustIn <= 0) {
            if (burstLeft == 0) burstLeft = m.isEnraged() ? 3 : 1;
            if (m.distanceToSqr(target) <= GUST_RANGE * GUST_RANGE && m.hasLineOfSight(target)) shoot(level, target);
            burstLeft--;
            gustIn = burstLeft > 0 ? BURST_GAP : GUST_INTERVAL;
        }
    }

    /** O chão sob ela (até 16 blocos abaixo); sem chão (sobre um abismo), a altura dos pés do alvo. */
    private double groundBelow(ServerLevel level, double fallback) {
        BlockPos.MutableBlockPos pos = m.blockPosition().mutable();
        for (int i = 0; i <= GROUND_SCAN; i++) {
            pos.move(0, -1, 0);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return pos.getY() + 1;
        }
        return fallback;
    }

    private void shoot(ServerLevel level, LivingEntity target) {
        WindGust gust = new WindGust(level, m);
        Vec3 from = m.getEyePosition();
        gust.setPos(from.x, from.y - 0.2, from.z);
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from);
        gust.shoot(to.x, to.y, to.z, GUST_SPEED, 0f);
        level.addFreshEntity(gust);
        gustsShot++;
        m.triggerAnim("action", "gust");
        m.playSound(ModSounds.MATINTA_WIND.get(), 1.5f, 0.9f + m.getRandom().nextFloat() * 0.2f);
    }

    /** O assobio: Náusea e Lentidão II em quem está a até 10 blocos; pela metade para quem veste o set do ar. */
    private void whistle(ServerLevel level) {
        m.playSound(ModSounds.MATINTA_SCREECH.get(), 3f, 1f);
        level.sendParticles(ParticleTypes.SONIC_BOOM, m.getX(), m.getY() + 1, m.getZ(), 1, 0, 0, 0, 0);
        for (ServerPlayer p : MatintaVisits.playersNear(level, m.position(), WHISTLE_RADIUS)) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
            int div = AirPowers.hasFullSet(p) ? 2 : 1;
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_TICKS / div), m);
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS / div, 1), m);
        }
    }

    private void dive(ServerLevel level, @Nullable LivingEntity target) {
        if (target != null) {
            Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(m.position().add(0, m.getBbHeight() * 0.5, 0));
            if (m.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                target.hurtServer(level, m.damageSources().mobAttack(m), DIVE_DAMAGE);
                land();
                return;
            }
            m.setDeltaMovement(to.normalize().scale(DIVE_SPEED));
        } else {
            m.setDeltaMovement(0, -DIVE_SPEED, 0);
        }
        if (m.onGround() || m.verticalCollision || m.horizontalCollision || phaseTicks >= DIVE_TIMEOUT) land();
    }

    private void land() {
        m.setDeltaMovement(Vec3.ZERO);
        enter(Phase.GROUNDED);
    }

    private void face(LivingEntity target) {
        float yaw = (float) (Mth.atan2(target.getZ() - m.getZ(), target.getX() - m.getX()) * Mth.RAD_TO_DEG) - 90f;
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
        m.getLookControl().setLookAt(target, 30f, 30f);
    }
}
