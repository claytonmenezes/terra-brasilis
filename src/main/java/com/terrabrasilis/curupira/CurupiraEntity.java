package com.terrabrasilis.curupira;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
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

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(CurupiraEntity.class, EntityDataSerializers.INT);
    /** Somente para GameTests: jogadores falsos não estão na lista do servidor. */
    private static final Set<ServerPlayer> EXTRA_PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private @Nullable BlockPos root;
    private int aloneTicks;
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
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12f));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, CurupiraState.WARY.ordinal());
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
        controllers.add(new AnimationController<CurupiraEntity>("main", 5,
                test -> test.setAndContinue(test.isMoving() ? ANIM_WALK : ANIM_IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
