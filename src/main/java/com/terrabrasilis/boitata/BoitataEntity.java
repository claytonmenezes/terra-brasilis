package com.terrabrasilis.boitata;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Boitatá: cobra de fogo guardiã da mata (mini-chefe). Surge à noite quando a ira da mata transborda,
 * tem barra de chefe e afunda na terra ao amanhecer, sem deixar drop.
 */
public class BoitataEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 150.0f;
    /** Ticks da animação de afundar antes de sumir. */
    public static final int BURROW_TICKS = 20;
    public static final RawAnimation ANIM_SLITHER = RawAnimation.begin().thenLoop("slither");
    public static final RawAnimation ANIM_BURROW = RawAnimation.begin().thenPlayAndHold("burrow");
    public static final RawAnimation ANIM_SPIT = RawAnimation.begin().thenPlay("raise_spit");
    public static final RawAnimation ANIM_LUNGE = RawAnimation.begin().thenPlay("lunge");

    private static final EntityDataAccessor<Boolean> LEAVING = SynchedEntityData.defineId(BoitataEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private int burrowTicks;

    public BoitataEntity(EntityType<? extends BoitataEntity> type, Level level) {
        super(type, level);
        xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEAVING, false);
    }

    /** Abaixo de 50% da vida: cospe mais rápido e o rastro de fogo fica mais largo. */
    public boolean isEnraged() {
        return getHealth() < getMaxHealth() * 0.5f;
    }

    public boolean isLeaving() {
        return entityData.get(LEAVING);
    }

    /** Ao amanhecer, afunda na terra (animação) e some sem drop. */
    public void checkDawn(boolean isDay) {
        if (isDay && !isLeaving()) burrowAndLeave();
    }

    public void burrowAndLeave() {
        entityData.set(LEAVING, true);
        burrowTicks = BURROW_TICKS;
        getNavigation().stop();
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            checkDawn(server.isBrightOutside());
            if (isLeaving() && --burrowTicks <= 0) discard();
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(ModItems.BOITATA_EYE.get(), 1 + random.nextInt(2)));
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false; // só vai embora ao amanhecer
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<BoitataEntity>("main", 5,
                test -> test.setAndContinue(test.animatable().isLeaving() ? ANIM_BURROW : ANIM_SLITHER))
                .triggerableAnim("raise_spit", ANIM_SPIT).triggerableAnim("lunge", ANIM_LUNGE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
