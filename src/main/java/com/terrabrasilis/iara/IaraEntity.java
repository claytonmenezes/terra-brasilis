package com.terrabrasilis.iara;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.iara.goal.IaraAttackGoal;
import com.terrabrasilis.iara.goal.IaraReturnHomeGoal;
import com.terrabrasilis.registry.ModItems;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Iara, a mãe d'água: mini-chefe do rio. Senta numa pedra da margem e canta do entardecer à meia-noite; quem escuta é
 * encantado e levado para o fundo (ver {@link IaraCharm}). Derrotada, dropa o Pente da Iara.
 */
public class IaraEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 120f;
    /** Horário em que ela fica no rio (tempo do dia, 0–24000): do entardecer à meia-noite. */
    public static final int DUSK = 12000, MIDNIGHT = 18000;
    /** Ferida, para de cantar por 5 s. */
    public static final int SONG_PAUSE_TICKS = 100;
    /** Duração do mergulho de saída. */
    public static final int DIVE_TICKS = 30;

    public static final RawAnimation ANIM_SIT_COMB = RawAnimation.begin().thenLoop("sit_comb");
    public static final RawAnimation ANIM_SING = RawAnimation.begin().thenLoop("sing");
    public static final RawAnimation ANIM_SWIM = RawAnimation.begin().thenLoop("swim");
    public static final RawAnimation ANIM_GRAB = RawAnimation.begin().thenLoop("grab");
    public static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("attack");
    public static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenPlayAndHold("dive");

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(IaraEntity.class, EntityDataSerializers.INT);
    /** ID de entidade do jogador agarrado (para a câmera em terceira pessoa no cliente); {@link #NO_GRAB} = ninguém. */
    private static final EntityDataAccessor<Integer> GRABBED_ID = SynchedEntityData.defineId(IaraEntity.class, EntityDataSerializers.INT);
    public static final int NO_GRAB = -1;
    private static final EntityDataAccessor<Boolean> SINGING = SynchedEntityData.defineId(IaraEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.PROGRESS);
    private @Nullable BlockPos home;
    private int songPause;
    private int diveTicks;
    private @Nullable ServerPlayer grabbed;
    private int grabHits;
    /** Só no cliente: 0 = em pé, 1 = deitada de bruços nadando. */
    private float swimAmount, swimAmountO;
    /** Velocidade guiada pela perseguição neste tick (só servidor). */
    private boolean steering;

    public IaraEntity(EntityType<? extends IaraEntity> type, Level level) {
        super(type, level);
        xpReward = 50;
        moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1f, 0.5f, true);
        lookControl = new SmoothSwimmingLookControl(this, 20);
        setPathfindingMalus(PathType.WATER, 0.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.15)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new IaraAttackGoal(this));
        goalSelector.addGoal(2, new IaraReturnHomeGoal(this));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16f));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, IaraState.SEATED.ordinal());
        builder.define(SINGING, false);
        builder.define(GRABBED_ID, NO_GRAB);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /** O IaraAttackGoal guiou a velocidade neste tick: o travel só aplica o movimento, sem acelerar nem frear. */
    public void steerThisTick() {
        steering = true;
    }

    /** Na água nada rápido (como o axolote); em terra anda devagar. */
    @Override
    public void travel(Vec3 input) {
        if (isInWater() && steering) {
            steering = false;
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            return;
        }
        steering = false;
        if (isInWater()) {
            moveRelative(getSpeed() * 4.0f, input);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    public float getSwimAmount(float partialTick) {
        return net.minecraft.util.Mth.lerp(partialTick, swimAmountO, swimAmount);
    }

    public IaraState getState() {
        return IaraState.values()[entityData.get(STATE)];
    }

    public void setState(IaraState state) {
        entityData.set(STATE, state.ordinal());
        updateSinging();
    }

    public @Nullable BlockPos getHome() {
        return home;
    }

    public void setHome(@Nullable BlockPos home) {
        this.home = home == null ? null : home.immutable();
    }

    /** Canta só sentada na pedra, e não durante a pausa depois de ser ferida. */
    public boolean isSinging() {
        return entityData.get(SINGING);
    }

    private void updateSinging() {
        entityData.set(SINGING, getState() == IaraState.SEATED && songPause <= 0);
    }

    public void pauseSong() {
        songPause = SONG_PAUSE_TICKS;
        updateSinging();
    }

    public int getGrabbedId() {
        return entityData.get(GRABBED_ID);
    }

    public @Nullable ServerPlayer getGrabbed() {
        return grabbed;
    }

    /** Agarra o jogador encantado: para de cantar e afunda com ele. */
    public void grab(ServerPlayer player) {
        if (grabbed != null) return;
        grabbed = player;
        entityData.set(GRABBED_ID, player.getId());
        grabHits = 0;
        IaraCharm.registerGrab(player, this);
        IaraCharm.set(player, 0f);
        setState(IaraState.GRABBING);
        triggerAnim("strike", "attack");
    }

    /** Solta o agarrado; {@code stun}: escapou sem matá-la, fica atordoado. */
    public void release(boolean stun) {
        ServerPlayer p = grabbed;
        if (p == null) return;
        grabbed = null;
        entityData.set(GRABBED_ID, NO_GRAB);
        IaraCharm.unregisterGrab(p, this);
        if (stun && p.isAlive()) p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, IaraCharm.NAUSEA_TICKS));
    }

    /** Um tick do agarrão: segura o jogador e desce; solta quem morreu, saiu ou não pode mais ser encantado. */
    public void tickGrab() {
        ServerPlayer p = grabbed;
        if (p == null) return;
        if (p.isRemoved() || !IaraCharm.canBeCharmed(p) || p.level() != level()) {
            release(false);
            setState(IaraState.RETURNING);
            return;
        }
        if (p.distanceTo(this) > 8) { // teleportou ou foi arremessado para longe
            release(true);
            setState(IaraState.FIGHTING);
            return;
        }
        if (isInWater() && !onGround()) setDeltaMovement(getDeltaMovement().add(0, -0.03, 0));
        IaraCharm.hold(p, this);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) release(reason != RemovalReason.KILLED);
        super.remove(reason);
    }

    /** Mergulha e some sem drop. */
    public void diveAndLeave() {
        if (getState() == IaraState.LEAVING) return;
        release(true);
        setState(IaraState.LEAVING);
        diveTicks = DIVE_TICKS;
        getNavigation().stop();
    }

    /** Fora do horário (entardecer à meia-noite), vai embora. */
    public void checkMidnight(long dayTime) {
        long t = Math.floorMod(dayTime, 24000L);
        if (t < DUSK || t > MIDNIGHT) diveAndLeave();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && isAlive()) {
            if (getState() == IaraState.GRABBING && source.getEntity() instanceof Player && ++grabHits >= IaraCharm.RELEASE_HITS) {
                release(true);
                setState(IaraState.FIGHTING);
            }
            pauseSong();
            boolean byLiving = source.getEntity() instanceof LivingEntity;
            if (byLiving && (getState() == IaraState.SEATED || getState() == IaraState.RETURNING)) setState(IaraState.FIGHTING);
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            // de bruços quando nada (luta, volta para a pedra, mergulho de ida); o renderer inclina o corpo
            swimAmountO = swimAmount;
            IaraState s = getState();
            boolean swimming = isInWater() && (s == IaraState.FIGHTING || s == IaraState.RETURNING || s == IaraState.LEAVING);
            swimAmount = swimming ? Math.min(1f, swimAmount + 0.1f) : Math.max(0f, swimAmount - 0.1f);
        }
        if (level() instanceof ServerLevel server) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            if (songPause > 0 && --songPause == 0) updateSinging();
            checkMidnight(server.getOverworldClockTime());
            if (getState() != IaraState.LEAVING) {
                IaraCharm.tickSong(this, IaraCharm.playersNear(this, IaraCharm.RANGE + 8));
            }
            tickGrab();
            if (getState() == IaraState.SEATED) {
                getNavigation().stop();
                if (isSinging()) IaraSong.tick(server, this);
            }
            if (getState() == IaraState.LEAVING) {
                setDeltaMovement(getDeltaMovement().add(0, -0.05, 0));
                if (--diveTicks <= 0) discard();
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(ModItems.IARA_COMB.get()));
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false; // só vai embora à meia-noite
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
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        IaraState state = getState() == IaraState.GRABBING ? IaraState.RETURNING : getState();
        out.putString("IaraState", state.name());
        if (home != null) out.store("Home", BlockPos.CODEC, home);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(IaraState.byName(in.getStringOr("IaraState", IaraState.SEATED.name())));
        home = in.read("Home", BlockPos.CODEC).orElse(null);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<IaraEntity>("main", 5, test -> {
            IaraEntity iara = test.animatable();
            return test.setAndContinue(switch (iara.getState()) {
                case SEATED -> iara.isSinging() ? ANIM_SING : ANIM_SIT_COMB;
                case GRABBING -> ANIM_GRAB;
                case FIGHTING, RETURNING -> ANIM_SWIM;
                case LEAVING -> ANIM_DIVE;
            });
        }));
        // golpe num controlador próprio: o nado (cauda, cabeça) continua enquanto ela arranha
        controllers.add(new AnimationController<IaraEntity>("strike", 0, test -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
