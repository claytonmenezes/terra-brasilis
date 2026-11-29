package com.terrabrasilis.curupira;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.elemento.MataPowers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Curupira: o protetor da mata, ligado a uma Raiz do Curupira no oco de uma Árvore Oca. */
public class CurupiraEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 100f;
    /** Some sem ninguém a esta distância por {@link #ALONE_TICKS}. */
    public static final double ALONE_RADIUS = 32;
    public static final int ALONE_TICKS = 600;

    public static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    public static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    public static final RawAnimation ANIM_RUN = RawAnimation.begin().thenLoop("run");
    public static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("attack");
    public static final RawAnimation ANIM_SUMMON = RawAnimation.begin().thenPlay("summon");
    public static final RawAnimation ANIM_ACCEPT = RawAnimation.begin().thenPlay("accept_offering");

    private static final EntityDataAccessor<Boolean> CAMOUFLAGED = SynchedEntityData.defineId(CurupiraEntity.class, EntityDataSerializers.BOOLEAN);
    /** Etiqueta dos bichos chamados por um Curupira (somem quando a luta acaba). */
    public static final String ALLY_TAG = "terrabrasilis_curupira_ally";
    /** Camufla com folhas a esta distância. */
    public static final int CAMOUFLAGE_RADIUS = 3;
    /** Raízes: a cada tantos ticks prende o alvo por 40 (20 com o set da mata). */
    public static final int ROOT_INTERVAL = 160;
    public static final int ROOT_TICKS = 40;
    public static final int ROOT_TICKS_MATA_SET = 20;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(CurupiraEntity.class, EntityDataSerializers.INT);
    /** Somente para GameTests: jogadores falsos não estão na lista do servidor. */
    private static final Set<ServerPlayer> EXTRA_PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private @Nullable BlockPos root;
    private int aloneTicks;
    private int rootCooldown = ROOT_INTERVAL;
    private boolean alliesCalled;
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.PROGRESS);
    private int leaveTicks;
    /** Distância máxima para entregar a oferenda. */
    public static final double OFFERING_REACH = 4;
    private static final int LEAVE_TICKS = 20;

    public CurupiraEntity(EntityType<? extends CurupiraEntity> type, Level level) {
        super(type, level);
        xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    public static void registerExtraPlayer(ServerPlayer player) {
        EXTRA_PLAYERS.add(player);
    }

    /** Jogadores do nível mais os jogadores falsos dos testes. */
    public static List<ServerPlayer> players(ServerLevel level) {
        List<ServerPlayer> all = new ArrayList<>(level.players());
        for (ServerPlayer p : new ArrayList<>(EXTRA_PLAYERS)) if (p.level() == level && !all.contains(p)) all.add(p);
        return all;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new com.terrabrasilis.curupira.goal.CurupiraFightGoal(this));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12f));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, CurupiraState.WARY.ordinal());
        builder.define(CAMOUFLAGED, false);
    }

    public CurupiraState getState() {
        return CurupiraState.values()[entityData.get(STATE)];
    }

    public void setState(CurupiraState state) {
        entityData.set(STATE, state.ordinal());
    }

    public @Nullable BlockPos getRoot() {
        return root;
    }

    public void setRoot(@Nullable BlockPos root) {
        this.root = root == null ? null : root.immutable();
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            boolean someone = players(server).stream().anyMatch(p -> p.isAlive() && !p.isRemoved() && p.distanceTo(this) <= ALONE_RADIUS);
            aloneTicks = someone ? 0 : aloneTicks + 1;
            if (aloneTicks >= ALONE_TICKS) discard();
            CurupiraWrath.tick(this, players(server));
            bossEvent.setVisible(getState() == CurupiraState.FIGHTING);
            bossEvent.setProgress(getHealth() / getMaxHealth());
            if (getState() == CurupiraState.FIGHTING) tickFight(server);
            else if (isCamouflaged()) entityData.set(CAMOUFLAGED, false);
            if (getState() == CurupiraState.LEAVING && --leaveTicks <= 0) discard();
        }
    }

    /** A raiz deste Curupira, se ainda existe. */
    public @Nullable CurupiraRootBlockEntity rootEntity() {
        return root != null && level().getBlockEntity(root) instanceof CurupiraRootBlockEntity r ? r : null;
    }

    /**
     * Oferenda: com a Cesta na mão, a até {@link #OFFERING_REACH} blocos, uma vez por dia por Raiz — consome a cesta,
     * dá a Semente do Curupira e ele vai embora contente. No mesmo dia só agradece (não gasta a cesta).
     */
    public boolean acceptOffering(ServerPlayer player) {
        ItemStack basket = player.getMainHandItem();
        if (!basket.is(ModItems.OFFERING_BASKET.get()) || player.distanceTo(this) > OFFERING_REACH) return false;
        ServerLevel level = (ServerLevel) level();
        CurupiraRootBlockEntity home = rootEntity();
        long today = CurupiraRootBlockEntity.today(level);
        if (home != null && home.getLastOfferingDay() == today) {
            playSound(SoundEvents.VILLAGER_YES, 1f, 1.5f);
            return false;
        }
        basket.consume(1, player);
        ItemEntity seed = new ItemEntity(level, player.getX(), player.getY() + 0.3, player.getZ(), new ItemStack(ModItems.CURUPIRA_SEED.get()));
        seed.setPickUpDelay(10);
        level.addFreshEntity(seed);
        if (home != null) home.setLastOfferingDay(today);
        triggerAnim("action", "accept");
        List<ServerPlayer> around = players(level);
        if (!around.contains(player)) around.add(player);
        CurupiraWrath.calmAround(this, around);
        leave();
        return true;
    }

    /** Começa a luta (barra cheia ou provocação), mirando no jogador; zera as barras de quem está perto. */
    public void startFight(@Nullable ServerPlayer target, List<ServerPlayer> around) {
        setState(CurupiraState.FIGHTING);
        if (target != null) setTarget(target);
        CurupiraWrath.calmAround(this, around);
        playSound(SoundEvents.FOX_AGGRO, 1f, 0.8f);
    }

    @Override
    public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer player) CurupiraWrath.provoke(this, player);
        return hurt;
    }

    public boolean isCamouflaged() {
        return entityData.get(CAMOUFLAGED);
    }

    /** Camuflagem perto de folhas, raízes no alvo e, com metade da vida, os bichos da mata. */
    private void tickFight(ServerLevel level) {
        boolean leaves = BlockPos.betweenClosedStream(blockPosition().offset(-CAMOUFLAGE_RADIUS, -1, -CAMOUFLAGE_RADIUS),
                blockPosition().offset(CAMOUFLAGE_RADIUS, CAMOUFLAGE_RADIUS, CAMOUFLAGE_RADIUS))
                .anyMatch(p -> level.getBlockState(p).is(BlockTags.LEAVES));
        if (leaves != isCamouflaged()) entityData.set(CAMOUFLAGED, leaves);
        if (leaves && tickCount % 10 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()),
                    getX(), getY() + 0.6, getZ(), 2, 0.2, 0.4, 0.2, 0.01);
        }
        LivingEntity target = getTarget();
        if (target != null && --rootCooldown <= 0) {
            rootCooldown = ROOT_INTERVAL;
            MataPowers.root(target, MataPowers.hasFullMataSet(target) ? ROOT_TICKS_MATA_SET : ROOT_TICKS);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                    target.getX(), target.getY() + 0.1, target.getZ(), 20, 0.4, 0.1, 0.4, 0.05);
            playSound(SoundEvents.ROOTED_DIRT_PLACE, 1f, 0.6f);
        }
        if (!alliesCalled && getHealth() <= getMaxHealth() / 2) {
            alliesCalled = true;
            triggerAnim("action", "summon");
            callAllies(level, target);
        }
    }

    /** Duas jaguatiricas e um lobo contra o alvo. */
    private void callAllies(ServerLevel level, @Nullable LivingEntity target) {
        EntityType<?>[] types = {EntityTypes.OCELOT, EntityTypes.OCELOT, EntityTypes.WOLF};
        for (EntityType<?> type : types) {
            if (!(type.create(level, EntitySpawnReason.MOB_SUMMONED) instanceof Mob ally)) continue;
            ally.snapTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360f, 0f);
            ally.addTag(ALLY_TAG);
            ally.addTag(allyTag());
            if (ally instanceof Ocelot) ally.goalSelector.addGoal(1, new MeleeAttackGoal((PathfinderMob) ally, 1.3, true));
            if (target != null) ally.setTarget(target);
            if (ally instanceof Wolf wolf) wolf.startPersistentAngerTimer();
            level.addFreshEntity(ally);
            level.sendParticles(ParticleTypes.POOF, ally.getX(), ally.getY() + 0.5, ally.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
        }
    }

    /** Etiqueta dos bichos chamados por ESTE Curupira (dois Curupiras perto não mandam embora os bichos um do outro). */
    public String allyTag() {
        return ALLY_TAG + "_" + getUUID();
    }

    /** Os bichos chamados vão embora. */
    private void dismissAllies() {
        if (!(level() instanceof ServerLevel level)) return;
        for (Mob ally : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(48), m -> m.entityTags().contains(allyTag()))) {
            level.sendParticles(ParticleTypes.POOF, ally.getX(), ally.getY() + 0.5, ally.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
            ally.discard();
        }
    }

    /** A luta acabou sem derrota (o alvo fugiu, morreu ou virou criativo): volta a desconfiar. */
    public void endFight() {
        setState(CurupiraState.WARY);
        setTarget(null);
        getNavigation().stop();
        dismissAllies();
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        dismissAllies();
        CurupiraRootBlockEntity home = rootEntity();
        if (home != null) home.setLastDefeatDay(CurupiraRootBlockEntity.today(level()));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy()) dismissAllies();
        super.remove(reason);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(ModItems.CURUPIRA_SEED.get()));
        spawnAtLocation(level, new ItemStack(ModItems.ALEXANDRITE.get(), 1 + random.nextInt(2)));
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

    /** Vai embora numa nuvem de folhas. */
    public void leave() {
        setState(CurupiraState.LEAVING);
        leaveTicks = LEAVE_TICKS;
        if (level() instanceof ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()),
                    getX(), getY() + 0.8, getZ(), 30, 0.4, 0.6, 0.4, 0.05);
            playSound(SoundEvents.AZALEA_LEAVES_BREAK, 1f, 1.2f);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player.getMainHandItem().is(ModItems.OFFERING_BASKET.get())) {
            if (player instanceof ServerPlayer sp) acceptOffering(sp);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false; // some sozinho quando fica sem ninguém por perto (ALONE_TICKS)
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putString("CurupiraState", getState().name());
        out.storeNullable("Root", BlockPos.CODEC, root);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(CurupiraState.byName(in.getStringOr("CurupiraState", CurupiraState.WARY.name())));
        root = in.read("Root", BlockPos.CODEC).orElse(null);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<CurupiraEntity>("main", 5, test -> test.setAndContinue(
                !test.isMoving() ? ANIM_IDLE : test.animatable().getState() == CurupiraState.FIGHTING ? ANIM_RUN : ANIM_WALK)));
        // golpe e gestos em controladores próprios: as pernas continuam correndo enquanto ele arranha
        controllers.add(new AnimationController<CurupiraEntity>("strike", 0, test -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK));
        controllers.add(new AnimationController<CurupiraEntity>("action", 0, test -> PlayState.STOP)
                .triggerableAnim("summon", ANIM_SUMMON).triggerableAnim("accept", ANIM_ACCEPT));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
