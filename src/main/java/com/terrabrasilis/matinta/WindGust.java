package com.terrabrasilis.matinta;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A rajada de vento da Matinta: voa reto, fere e arremessa para o alto quem acerta. Sem modelo: só partículas. */
public class WindGust extends ThrowableProjectile {
    /** Some sozinha depois de tantos ticks sem acertar nada. */
    public static final int LIFE_TICKS = 60;

    public WindGust(EntityType<? extends WindGust> type, Level level) {
        super(type, level);
    }

    public WindGust(Level level, LivingEntity owner) {
        this(ModEntities.WIND_GUST.get(), level);
        setOwner(owner);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    protected float getAirDrag() {
        return 1f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            Vec3 v = getDeltaMovement();
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.CLOUD, getRandomX(0.6), getRandomY(), getRandomZ(0.6), -v.x * 0.1, 0.02, -v.z * 0.1);
            }
        } else if (tickCount >= LIFE_TICKS) {
            discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !(entity instanceof MatintaEntity) && !(entity instanceof WindGust) && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity target) hit(target);
        burst();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        burst();
    }

    private void burst() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.GUST, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            discard();
        }
    }

    /** Acertou: dano 4 e arremesso para o alto; quem veste o set completo do ar leva o dano mas não sai do chão. */
    public void hit(LivingEntity target) {
        if (!(level() instanceof ServerLevel level)) return;
        DamageSource source = getOwner() instanceof LivingEntity owner
                ? damageSources().mobProjectile(this, owner) : damageSources().magic();
        target.hurtServer(level, source, MatintaFight.GUST_DAMAGE);
        if (AirPowers.hasFullSet(target) || !target.isAlive()) return;
        Vec3 v = target.getDeltaMovement();
        target.setDeltaMovement(v.x, MatintaFight.GUST_LAUNCH, v.z);
        target.syncVelocity = true; // o jogador é movido pelo cliente
    }
}
