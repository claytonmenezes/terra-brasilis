package com.terrabrasilis.saci;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModSounds;
import com.terrabrasilis.saci.goal.SaciApproachGoal;
import com.terrabrasilis.saci.goal.SaciFleeGoal;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    /** Quanto tempo foge antes de sumir com o item (~10 s). */
    public static final int FLEE_TICKS = 200;
    /** Duração da animação de sumiço (1 s). */
    public static final int VANISH_TICKS = 20;
    /** Distância para roubar ao encostar. */
    public static final double STEAL_REACH = 1.5;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(SaciEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int arrivalTicks;
    private int stateTicks;
    private ItemStack stolen = ItemStack.EMPTY;
    /** Já entregou o item/gorro (morte ou captura): não dropa de novo. */
    private boolean lootReleased;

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
        stateTicks = 0;
        if (state != SaciState.APPROACH) setTarget(null);
    }

    public ItemStack getStolenItem() {
        return stolen;
    }

    public void setStolenItem(ItemStack stack) {
        stolen = stack.copy();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SaciFleeGoal(this));
        goalSelector.addGoal(2, new SaciApproachGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false,
                (entity, level) -> getState() == SaciState.APPROACH && entity instanceof Player p && SaciTargeting.isValidTarget(p)));
    }

    /** STEAL: rouba um stack de {@code player}; sem nada para roubar, ri e some. */
    public void stealFrom(Player player) {
        if (!(level() instanceof ServerLevel server) || getState() != SaciState.APPROACH) return;
        setState(SaciState.STEAL);
        ItemStack taken = StealLogic.steal(player, getRandom());
        if (taken.isEmpty()) {
            triggerAnim("main", "laugh");
            playSound(ModSounds.SACI_LAUGH.get(), 1.0f, 1.0f);
            startVanish();
            return;
        }
        stolen = taken;
        triggerAnim("main", "steal");
        playSound(ModSounds.SACI_LAUGH.get(), 0.8f, 1.3f);
        setState(SaciState.FLEE);
        getNavigation().stop();
        whirlwindParticles(server);
    }

    /** VANISH: rodopia por {@link #VANISH_TICKS} e some, levando o que tiver roubado. */
    public void startVanish() {
        setState(SaciState.VANISH);
        getNavigation().stop();
    }

    /** Capturado pela peneira: devolve o item, entrega o gorro e some (sem morrer). */
    public void capture(ServerLevel level) {
        releaseLoot(level);
        startVanish();
    }

    /** Devolve o item roubado e entrega o gorro (morte ou captura). Idempotente. */
    public void releaseLoot(ServerLevel level) {
        if (lootReleased) return;
        lootReleased = true;
        if (!stolen.isEmpty()) spawnAtLocation(level, stolen);
        stolen = ItemStack.EMPTY;
        spawnAtLocation(level, new ItemStack(ModItems.SACI_HAT.get()));
    }

    /** Cronômetro dos estados; roda no tick do servidor (funciona mesmo sem IA, ex.: capturado). */
    private void tickState(ServerLevel level) {
        stateTicks++;
        switch (getState()) {
            case FLEE -> {
                if (stateTicks >= FLEE_TICKS) startVanish();
            }
            case VANISH -> {
                whirlwindParticles(level);
                if (stateTicks >= VANISH_TICKS) {
                    playSound(ModSounds.SACI_VANISH.get(), 1.0f, 1.0f);
                    stolen = ItemStack.EMPTY;
                    discard();
                }
            }
            default -> { }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && isAlive() && getState() == SaciState.APPROACH) setState(SaciState.FLEE);
        return hurt;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        releaseLoot(level);
    }

    /** Só pode sumir por distância se não estiver carregando item de ninguém. */
    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return stolen.isEmpty();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("State", getState().ordinal());
        out.putInt("StateTicks", stateTicks);
        out.store("StolenItem", ItemStack.OPTIONAL_CODEC, stolen);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(SaciState.byId(in.getIntOr("State", 0)));
        stateTicks = in.getIntOr("StateTicks", 0);
        stolen = in.read("StolenItem", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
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
        if (level() instanceof ServerLevel server) {
            if (arrivalTicks > 0) {
                arrivalTicks--;
                whirlwindParticles(server);
            }
            if (isAlive()) tickState(server);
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
