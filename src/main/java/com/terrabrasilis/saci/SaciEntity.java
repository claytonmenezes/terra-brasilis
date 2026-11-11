package com.terrabrasilis.saci;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;

/** O Saci: trapaceiro que rouba um item e foge num redemoinho. Nunca causa dano. */
public class SaciEntity extends PathfinderMob implements GeoEntity {
    public static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    public static final RawAnimation ANIM_HOP = RawAnimation.begin().thenLoop("hop");
    public static final RawAnimation ANIM_STEAL = RawAnimation.begin().thenPlay("steal");
    public static final RawAnimation ANIM_LAUGH = RawAnimation.begin().thenPlay("laugh");
    public static final RawAnimation ANIM_VANISH = RawAnimation.begin().thenPlayAndHold("vanish");

    /** Ticks de partículas de redemoinho ao chegar no mundo por spawn natural. */
    static final int ARRIVAL_TICKS = 20;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(SaciEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int arrivalTicks;

    public SaciEntity(EntityType<? extends SaciEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, SaciState.APPROACH.ordinal());
    }

    public SaciState getState() {
        return SaciState.byId(entityData.get(DATA_STATE));
    }

    public void setState(SaciState state) {
        entityData.set(DATA_STATE, state.ordinal());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
                                        @Nullable SpawnGroupData data) {
        if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION) {
            arrivalTicks = ARRIVAL_TICKS;
            playSound(ModSounds.SACI_WHISTLE.get(), 1.0f, 1.0f);
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (arrivalTicks > 0 && level() instanceof ServerLevel server) {
            arrivalTicks--;
            whirlwindParticles(server);
        }
    }

    /** Partículas de redemoinho de folhas em volta do Saci (servidor → clientes). */
    public void whirlwindParticles(ServerLevel server) {
        double angle = tickCount * 0.6;
        for (int i = 0; i < 3; i++) {
            double a = angle + i * (Math.PI * 2 / 3);
            server.sendParticles(ParticleTypes.POOF, getX() + Math.cos(a) * 0.6, getY() + 0.2 + i * 0.4,
                    getZ() + Math.sin(a) * 0.6, 1, 0, 0.05, 0, 0.01);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<SaciEntity>("main", 3, test -> {
            SaciEntity saci = test.animatable();
            if (saci.getState() == SaciState.VANISH) return test.setAndContinue(ANIM_VANISH);
            return test.setAndContinue(test.isMoving() ? ANIM_HOP : ANIM_IDLE);
        }).triggerableAnim("steal", ANIM_STEAL).triggerableAnim("laugh", ANIM_LAUGH));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
