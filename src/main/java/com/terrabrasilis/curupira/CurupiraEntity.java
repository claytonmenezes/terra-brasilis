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
import net.minecraft.core.BlockPos;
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
        }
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
