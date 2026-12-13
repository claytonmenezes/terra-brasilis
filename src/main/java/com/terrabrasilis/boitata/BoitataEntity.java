package com.terrabrasilis.boitata;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.boitata.goal.BoitataLungeGoal;
import com.terrabrasilis.boitata.goal.BoitataSpitGoal;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * Boitatá: cobra de fogo guardiã da mata (mini-chefe). Surge à noite quando a ira da mata transborda,
 * tem barra de chefe e afunda na terra ao amanhecer, sem deixar drop.
 */
public class BoitataEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 150.0f;
    /** Ticks da animação de afundar antes de sumir. */
    public static final int BURROW_TICKS = 20;
    public static final double TARGET_RANGE = 40.0;
    /** Altura até onde o fogo do jogo se alastra para cima; o rastro não nasce com tronco/folha nesse alcance. */
    public static final int TRAIL_SPREAD_UP = 4;
    public static final RawAnimation ANIM_SLITHER = RawAnimation.begin().thenLoop("slither");
    public static final RawAnimation ANIM_BURROW = RawAnimation.begin().thenPlayAndHold("burrow");
    public static final RawAnimation ANIM_SPIT = RawAnimation.begin().thenPlay("raise_spit");
    public static final RawAnimation ANIM_LUNGE = RawAnimation.begin().thenPlay("lunge");
    /** Labaredas do corpo tremulando, num controlador próprio para não parar durante cuspe/bote. */
    public static final RawAnimation ANIM_FLICKER = RawAnimation.begin().thenLoop("flicker");

    private static final EntityDataAccessor<Boolean> LEAVING = SynchedEntityData.defineId(BoitataEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private int burrowTicks;

    /**
     * Hitbox do corpo todo, em blocos (já na escala 2 do renderer): {distância para trás do centro, largura, altura}.
     * Negativo = à frente (a cabeça). Os gomos vão de pares em pares, afinando até o rabo, como no modelo.
     */
    static final float[][] PART_LAYOUT = {
            {-1.3f, 1.75f, 1.4f},  // cabeça e focinho
            {1.12f, 1.88f, 1.5f},  // gomos 1–2
            {3.62f, 1.88f, 1.5f},  // gomos 3–4
            {6.0f, 1.75f, 1.38f},  // gomos 5–6
            {8.25f, 1.62f, 1.25f}, // gomos 7–8
            {10.38f, 1.38f, 1.12f}, // gomos 9–10
            {12.31f, 1.12f, 0.88f}, // gomos 11–12
            {14.12f, 0.88f, 0.75f}, // gomos 13–14
    };
    private final BoitataPart[] parts;

    public BoitataEntity(EntityType<? extends BoitataEntity> type, Level level) {
        super(type, level);
        xpReward = 50;
        // criadas logo depois do corpo, as partes pegam os ids seguintes (o cliente acerta em recreateFromPacket)
        parts = new BoitataPart[PART_LAYOUT.length];
        for (int i = 0; i < parts.length; i++) parts[i] = new BoitataPart(this, PART_LAYOUT[i][1], PART_LAYOUT[i][2]);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        for (int i = 0; i < parts.length; i++) parts[i].setId(packet.getId() + i + 1);
    }

    /** Estica as partes atrás da cabeça, na direção do corpo (o modelo é rígido, então segue o yBodyRot). */
    private void updateParts() {
        double yaw = Math.toRadians(yBodyRot);
        double backX = Math.sin(yaw), backZ = -Math.cos(yaw);
        for (int i = 0; i < parts.length; i++) {
            BoitataPart part = parts[i];
            double d = PART_LAYOUT[i][0];
            part.xo = part.xOld = part.getX();
            part.yo = part.yOld = part.getY();
            part.zo = part.zOld = part.getZ();
            part.setPos(getX() + backX * d, getY(), getZ() + backZ * d);
        }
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
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BoitataLungeGoal(this));
        goalSelector.addGoal(2, new BoitataSpitGoal(this));
        goalSelector.addGoal(3, new MoveTowardsTargetGoal(this, 1.0, 40f));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Escolhe como alvo o jogador (sobrevivência/aventura) com mais ira da mata; empate → o mais perto. */
    private void pickAngriestTarget(ServerLevel level) {
        if (getTarget() != null && !(getTarget() instanceof Player)) return;
        Player best = null;
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(TARGET_RANGE))) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            if (best == null || ForestWrath.get(p) > ForestWrath.get(best)
                    || (ForestWrath.get(p) == ForestWrath.get(best) && distanceToSqr(p) < distanceToSqr(best))) {
                best = p;
            }
        }
        if (best != null) setTarget(best);
    }

    /** Fogo no chão por onde passa — nunca ao alcance de tronco ou folha (nem da copa acima); enfurecido, também dos lados. */
    public void leaveFireTrail() {
        BlockPos center = blockPosition();
        placeTrailFire(center);
        if (isEnraged()) {
            for (Direction d : Direction.Plane.HORIZONTAL) placeTrailFire(center.relative(d));
        }
    }

    private void placeTrailFire(BlockPos pos) {
        Level level = level();
        if (!level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return;
        // alcance em que o fogo do jogo se espalha (1 para os lados, até 4 para cima): nada de tronco ou folha ali
        for (BlockPos n : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, TRAIL_SPREAD_UP, 1))) {
            BlockState s = level.getBlockState(n);
            if (s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)) return;
        }
        level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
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
        updateParts();
        if (level() instanceof ServerLevel server) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            checkDawn(server.isBrightOutside());
            if (tickCount % 20 == 0) pickAngriestTarget(server);
            if (tickCount % 5 == 0 && onGround() && !isLeaving() && (getX() != xo || getZ() != zo)) leaveFireTrail();
            if (isLeaving() && --burrowTicks <= 0) discard();
        } else {
            spawnBodyFlames();
        }
    }

    /** Comprimento visual do corpo atrás da cabeça, em blocos (modelo de ~7,6 blocos × escala 2). */
    private static final double BODY_LENGTH = 15.0;

    /** Fagulhas e chamas saindo do couro, ao longo do corpo (mais na fúria). */
    private void spawnBodyFlames() {
        if (isLeaving()) return;
        int count = isEnraged() ? 2 : 1;
        double yaw = Math.toRadians(yBodyRot);
        double backX = Math.sin(yaw), backZ = -Math.cos(yaw); // direção da cauda
        for (int i = 0; i < count; i++) {
            if (random.nextFloat() > 0.6f) continue;
            double t = random.nextDouble() * BODY_LENGTH;
            double x = getX() + backX * t + (random.nextDouble() - 0.5) * 0.5;
            double z = getZ() + backZ * t + (random.nextDouble() - 0.5) * 0.5;
            double y = getY() + 0.4 + random.nextDouble() * 0.6;
            level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME,
                    x, y, z, 0, 0.02 + random.nextDouble() * 0.03, 0);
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
                test -> test.setAndContinue(test.animatable().isLeaving() ? ANIM_BURROW : ANIM_SLITHER)));
        // bote e cusparada num controlador próprio: disparados no "main", ele não voltava a rastejar depois
        controllers.add(new AnimationController<BoitataEntity>("action", 0, test -> PlayState.STOP)
                .triggerableAnim("raise_spit", ANIM_SPIT).triggerableAnim("lunge", ANIM_LUNGE));
        controllers.add(new AnimationController<BoitataEntity>("flames", 0, test -> test.setAndContinue(ANIM_FLICKER)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
