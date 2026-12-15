package com.terrabrasilis.cuca;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.elemento.Element;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A Cuca: a chefe final, presa ao Caldeirão da Cuca do covil dela. Dorme até ser acordada pela Bússola da Cuca; na
 * luta não anda (some e reaparece pelo salão) e não aceita controle: sem arremesso, empurrão, enraizar nem sono, e a
 * lentidão dura no máximo um segundo. A vida se divide em quatro fases, uma por elemento.
 */
public class CucaEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 800f;
    /** Vida a mais por jogador além do primeiro, medida no despertar. */
    public static final float EXTRA_PLAYER_FACTOR = 0.5f;
    /** A lentidão é o único efeito que pega nela, e por no máximo este tempo. */
    public static final int MAX_SLOW_TICKS = 20;
    /** As fases, na ordem em que a vida cai. */
    public static final Element[] PHASES = {Element.FIRE, Element.WATER, Element.MATA, Element.AIR};

    public static final RawAnimation ANIM_SLEEP = RawAnimation.begin().thenLoop("sleep");
    public static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    public static final RawAnimation ANIM_SING = RawAnimation.begin().thenLoop("sing");
    public static final RawAnimation ANIM_WAKE = RawAnimation.begin().thenPlay("wake");
    public static final RawAnimation ANIM_STAFF = RawAnimation.begin().thenPlay("staff");
    public static final RawAnimation ANIM_CAST = RawAnimation.begin().thenPlay("cast");
    public static final RawAnimation ANIM_APPEAR = RawAnimation.begin().thenPlay("appear");
    public static final RawAnimation ANIM_DEATH = RawAnimation.begin().thenPlayAndHold("death");
    /** Quanto dura a morte dela (a animação "death" tem 2,5 s). */
    public static final int DEATH_TICKS = 50;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(CucaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SINGING = SynchedEntityData.defineId(CucaEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private final CucaFight fight = new CucaFight(this);
    private @Nullable BlockPos cauldron;
    /** Quanto a vida dela vale a mais (1 + 0,5 por jogador extra): o dano recebido é dividido por isto. */
    private float healthScale = 1f;

    public CucaEntity(EntityType<? extends CucaEntity> type, Level level) {
        super(type, level);
        xpReward = 500;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 40f));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, CucaState.SLEEPING.ordinal());
        builder.define(SINGING, false);
    }

    public CucaState getState() {
        return CucaState.values()[entityData.get(STATE)];
    }

    public void setState(CucaState state) {
        entityData.set(STATE, state.ordinal());
    }

    public boolean isSleepingState() {
        return getState() == CucaState.SLEEPING;
    }

    public boolean isSinging() {
        return entityData.get(SINGING);
    }

    public void setSinging(boolean singing) {
        entityData.set(SINGING, singing);
    }

    public @Nullable BlockPos getCauldron() {
        return cauldron;
    }

    public void setCauldron(@Nullable BlockPos pos) {
        cauldron = pos == null ? null : pos.immutable();
    }

    public CucaFight fight() {
        return fight;
    }

    /** O caldeirão deste covil, se ainda existe e ainda é o dela. */
    public @Nullable CucaCauldronBlockEntity cauldronEntity() {
        return cauldron != null && level().getBlockEntity(cauldron) instanceof CucaCauldronBlockEntity be ? be : null;
    }

    /** A vida total que ela vale nesta luta (800 com um jogador, 1200 com dois…). */
    public float effectiveMaxHealth() {
        return getMaxHealth() * healthScale;
    }

    /** Índice da fase (0 fogo, 1 água, 2 mata, 3 ar) pela fração de vida que resta. */
    public static int phaseIndex(float health, float maxHealth) {
        float lost = 1f - Math.max(0f, health) / maxHealth;
        return Math.min(PHASES.length - 1, (int) (lost * PHASES.length + 1e-4f));
    }

    public int phaseIndex() {
        return phaseIndex(getHealth(), getMaxHealth());
    }

    /** O elemento da fase atual. */
    public Element phase() {
        return PHASES[phaseIndex()];
    }

    public static BossEvent.BossBarColor barColor(Element phase) {
        return switch (phase) {
            case FIRE -> BossEvent.BossBarColor.RED;
            case WATER -> BossEvent.BossBarColor.BLUE;
            case MATA -> BossEvent.BossBarColor.GREEN;
            case AIR -> BossEvent.BossBarColor.WHITE;
        };
    }

    /**
     * Acorda para a luta: vida cheia, valendo +50% por jogador além do primeiro. O atributo de vida do jogo para em
     * 1024, então a vida a mais entra como dano dividido ({@link #healthScale}): a barra e as fases não mudam.
     */
    public void awaken(int players) {
        healthScale = 1f + EXTRA_PLAYER_FACTOR * Math.max(0, players - 1);
        setHealth(getMaxHealth());
        setState(CucaState.FIGHTING);
        fight.start();
        triggerAnim("action", "wake");
        playSound(SoundEvents.ENDER_DRAGON_GROWL, 2f, 0.6f);
    }

    /** Volta a dormir com a vida cheia (a luta reiniciou). */
    public void sleepAgain() {
        fight.stop();
        healthScale = 1f;
        setHealth(getMaxHealth());
        setState(CucaState.SLEEPING);
        setSinging(false);
        setTarget(null);
        removeAllEffects();
        clearFire();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel)) return;
        // uma Cuca que o caldeirão não reconhece mais (recarregada depois de um reinício) some
        CucaCauldronBlockEntity home = cauldronEntity();
        if (cauldron != null && level().isLoaded(cauldron) && (home == null || !getUUID().equals(home.getCuca()))) {
            discard();
            return;
        }
        bossEvent.setVisible(getState() == CucaState.FIGHTING);
        bossEvent.setProgress(getHealth() / getMaxHealth());
        bossEvent.setColor(barColor(phase()));
        if (getState() == CucaState.FIGHTING) fight.tick();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if ((isSleepingState() || fight.invulnerable()) && !bypass) return false;
        // só quem luta com ela a fere: nem o fogo, a água, as raízes ou as paredes do próprio salão
        if (source.getEntity() == null && !bypass) return false;
        return super.hurtServer(level, source, bypass ? amount : amount / healthScale);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        fight.stop();
        CucaCauldronBlockEntity home = cauldronEntity();
        if (home != null) home.onCucaDefeated();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.terrabrasilis.registry.ModSounds.CUCA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 3f;
    }

    /** Ela não tomba como bicho comum: cambaleia, desaba e se desfaz em fumaça (animação "death"). */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (!(level() instanceof ServerLevel server)) return;
        if (deathTime % 4 == 0 || deathTime > DEATH_TICKS - 12) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.2, getZ(), 4, 0.5, 0.7, 0.5, 0.01);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, getX(), getY() + 1.4, getZ(), 1, 0.4, 0.6, 0.4, 0.02);
        }
        if (deathTime >= DEATH_TICKS && !isRemoved()) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 30, 0.6, 0.8, 0.6, 0.05);
            remove(RemovalReason.KILLED);
        }
    }

    // ---------- nada a controla ----------

    @Override
    public void setDeltaMovement(Vec3 movement) {
        super.setDeltaMovement(new Vec3(0, Math.min(0, movement.y), 0)); // só cai; nada a empurra nem levanta
    }

    @Override
    public void knockback(double strength, double x, double z, DamageSource source, float damage, boolean recentlyHit) {}

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {}

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect().is(MobEffects.SLOWNESS);
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        if (!effect.getEffect().is(MobEffects.SLOWNESS)) return false;
        return super.addEffect(effect.getDuration() <= MAX_SLOW_TICKS ? effect
                : new MobEffectInstance(effect.getEffect(), MAX_SLOW_TICKS, effect.getAmplifier()), source);
    }

    @Override
    protected boolean isImmobile() {
        return isSleepingState() || super.isImmobile();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isSleepingState() && super.canBeSeenAsEnemy();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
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
        out.putString("CucaState", getState().name());
        out.storeNullable("Cauldron", BlockPos.CODEC, cauldron);
        out.putFloat("HealthScale", healthScale);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(CucaState.byName(in.getStringOr("CucaState", CucaState.SLEEPING.name())));
        cauldron = in.read("Cauldron", BlockPos.CODEC).orElse(null);
        healthScale = Math.max(1f, in.getFloatOr("HealthScale", 1f));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<CucaEntity>("main", 4, test -> test.setAndContinue(
                test.animatable().isDeadOrDying() ? ANIM_DEATH : test.animatable().isSleepingState() ? ANIM_SLEEP : test.animatable().isSinging() ? ANIM_SING : ANIM_IDLE)));
        // gestos em controlador próprio (senão o principal congela depois do gatilho)
        controllers.add(new AnimationController<CucaEntity>("action", 0, test -> PlayState.STOP)
                .triggerableAnim("wake", ANIM_WAKE).triggerableAnim("staff", ANIM_STAFF).triggerableAnim("cast", ANIM_CAST)
                .triggerableAnim("appear", ANIM_APPEAR));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
