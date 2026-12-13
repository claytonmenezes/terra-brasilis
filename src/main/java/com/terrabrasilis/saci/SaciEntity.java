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
import com.terrabrasilis.saci.goal.SaciFollowOwnerGoal;
import com.terrabrasilis.saci.goal.SaciGatherGoal;
import com.terrabrasilis.saci.goal.SaciPrankGoal;
import com.terrabrasilis.saci.goal.SaciRecoverHatGoal;
import com.terrabrasilis.saci.goal.SaciStayGoal;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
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
    /** Saci tem uma perna só: anda pulando. Impulso horizontal por pulo (× velocidade da navegação). */
    public static final double HOP_IMPULSE = 0.3;
    /** Impulso vertical de um pulinho no plano / quando precisa subir um bloco. */
    public static final double HOP_UP = 0.32, HOP_UP_CLIMB = 0.45;
    /** Ticks parado no chão entre um pulo e outro. */
    public static final int HOP_PAUSE = 3;
    /** Vida (pontos) abaixo da qual o servo, ferido por quem não é o dono, some. */
    public static final float LOW_HEALTH = 4f;
    /** Duração da ausência (1 minuto). */
    public static final int AWAY_TICKS = 1200;
    /** Atordoamento após a captura: sem fugir nem recuperar o gorro, para o jogador pegá-lo do chão. */
    public static final int CAPTURE_STUN_TICKS = 200;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(SaciEntity.class, EntityDataSerializers.INT);
    /** Ainda está de gorro? Some da cabeça (no cliente também) quando o gorro é tomado. */
    private static final EntityDataAccessor<Boolean> DATA_HAS_HAT =
            SynchedEntityData.defineId(SaciEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int arrivalTicks;
    private int hopCooldown;
    private int stateTicks;
    private ItemStack stolen = ItemStack.EMPTY;
    /** Já entregou o item/gorro (morte ou captura): não dropa de novo. */
    private boolean lootReleased;
    private final SaciServant servant = new SaciServant(this);
    private int captureStun;
    /** Gorro ligado que o servo leva na cabeça durante a fuga (vai junto se ele some). */
    private ItemStack carriedHat = ItemStack.EMPTY;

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
        builder.define(DATA_HAS_HAT, true);
    }

    public boolean hasHat() {
        return entityData.get(DATA_HAS_HAT);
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
        goalSelector.addGoal(0, new SaciRecoverHatGoal(this));
        goalSelector.addGoal(1, new SaciFollowOwnerGoal(this));
        goalSelector.addGoal(1, new SaciPrankGoal(this));
        goalSelector.addGoal(1, new SaciGatherGoal(this));
        goalSelector.addGoal(1, new SaciStayGoal(this));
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
            triggerAnim("action", "laugh");
            playSound(ModSounds.SACI_LAUGH.get(), 1.0f, 1.0f);
            startVanish();
            return;
        }
        stolen = taken;
        triggerAnim("action", "steal");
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

    public boolean isServant() {
        SaciState state = getState();
        return state == SaciState.SERVANT || state == SaciState.RECOVER || state == SaciState.AWAY;
    }

    /** Garrafa de vidro vazia no dono (com o gorro ligado) guarda o servo, como o comando Pra garrafa. */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.GLASS_BOTTLE) || !isServant() || !isAlive()) return super.mobInteract(player, hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        boolean mine = !SaciBinding.wornBoundHat(sp, getUUID()).isEmpty();
        if (!mine) return super.mobInteract(player, hand);
        SaciCommands.Result result = SaciCommands.execute(sp, SaciCommand.BOTTLE, -1);
        if (result != SaciCommands.Result.OK) SaciCommands.feedback(sp, SaciCommand.BOTTLE, result); // o item na mão já mostra o sucesso
        return InteractionResult.SUCCESS_SERVER;
    }

    public SaciServant servant() {
        return servant;
    }

    public int captureStun() {
        return captureStun;
    }

    public void setCaptureStun(int ticks) {
        captureStun = ticks;
    }

    /** Vira servo, parado onde está. */
    public void becomeServant() {
        setState(SaciState.SERVANT);
        servant.startAt(blockPosition());
        getNavigation().stop();
    }

    /** Servo fugindo com o gorro na cabeça? */
    public boolean isFleeingServant() {
        return !carriedHat.isEmpty();
    }

    /** O servo pega o gorro e foge com ele (some ao fim da fuga, levando-o). */
    public void putHatOn(ItemStack hat) {
        carriedHat = hat.copyWithCount(1);
        entityData.set(DATA_HAS_HAT, true);
        setState(SaciState.FLEE);
        getNavigation().stop();
        triggerAnim("action", "laugh");
        playSound(ModSounds.SACI_LAUGH.get(), 0.8f, 1.3f);
        if (level() instanceof ServerLevel server) whirlwindParticles(server);
    }

    /** Capturado pela peneira: devolve o item, entrega o gorro ligado a ele e vira servo (não some). */
    public void capture(ServerLevel level) {
        if (isFleeingServant()) {
            // peneira em servo fugindo: o gorro ligado cai da cabeça
            ItemEntity hat = spawnAtLocation(level, carriedHat, (float) getBbHeight());
            if (hat != null) hat.setDeltaMovement((getRandom().nextDouble() - 0.5) * 0.2, 0.35, (getRandom().nextDouble() - 0.5) * 0.2);
            carriedHat = ItemStack.EMPTY;
            entityData.set(DATA_HAS_HAT, false);
        } else {
            releaseLoot(level, getUUID());
        }
        captureStun = CAPTURE_STUN_TICKS;
        becomeServant();
    }

    /** Servo ferido some num redemoinho: invisível, intocável, sem colisão nem IA, por {@link #AWAY_TICKS}. */
    public void goAway(ServerLevel level) {
        servant.dropCarried(level);
        setState(SaciState.AWAY);
        servant.setAwayUntil(level.getGameTime() + AWAY_TICKS);
        applyAway(true);
        whirlwindParticles(level);
        playSound(ModSounds.SACI_VANISH.get(), 1.0f, 1.0f);
    }

    private void applyAway(boolean away) {
        getNavigation().stop();
        setInvisible(away);
        setPermanentlyInvulnerable(away);
        setNoAi(away);
        setNoGravity(away);
        noPhysics = away;
        if (away) setDeltaMovement(Vec3.ZERO);
    }

    /** Fim da ausência: com o dono, volta ao lado dele; sem dono, no mesmo lugar. Dono offline/em outra dimensão: continua ausente. */
    private void tickAway(ServerLevel level) {
        if (level.getGameTime() < servant.awayUntil()) return;
        ServerPlayer owner = servant.owner(level).orElse(null);
        if (owner != null) {
            if (owner.level() != level) return;
        } else if (servant.lastOwner() != null && !SaciBinding.isOnline(level.getServer(), servant.lastOwner())) {
            return;
        }
        applyAway(false);
        setHealth(getMaxHealth());
        if (owner != null) {
            teleportBeside(owner);
            servant.setStayPos(blockPosition());
        }
        setState(SaciState.SERVANT);
        whirlwindParticles(level);
    }

    private void teleportBeside(ServerPlayer owner) {
        for (int i = 0; i < 12; i++) {
            double x = owner.getX() + Mth.nextInt(getRandom(), -2, 2);
            double z = owner.getZ() + Mth.nextInt(getRandom(), -2, 2);
            if (level().noCollision(this, getBoundingBox().move(x - getX(), owner.getY() - getY(), z - getZ()))) {
                teleportTo(x, owner.getY(), z);
                return;
            }
        }
        teleportTo(owner.getX(), owner.getY(), owner.getZ());
    }

    /** Devolve o item roubado e entrega o gorro comum (morte). Idempotente. */
    public void releaseLoot(ServerLevel level) {
        releaseLoot(level, null);
    }

    private void releaseLoot(ServerLevel level, @Nullable UUID bindTo) {
        if (lootReleased) return;
        lootReleased = true;
        if (!stolen.isEmpty()) spawnAtLocation(level, stolen);
        stolen = ItemStack.EMPTY;
        entityData.set(DATA_HAS_HAT, false);
        // o gorro salta da cabeça, bem à vista
        ItemStack hatStack = new ItemStack(ModItems.SACI_HAT.get());
        if (bindTo != null) SaciBinding.bind(hatStack, bindTo);
        ItemEntity hat = spawnAtLocation(level, hatStack, (float) getBbHeight());
        if (hat != null) hat.setDeltaMovement((getRandom().nextDouble() - 0.5) * 0.2, 0.35, (getRandom().nextDouble() - 0.5) * 0.2);
    }

    /** Cronômetro dos estados; roda no tick do servidor (funciona mesmo sem IA, ex.: capturado). */
    private void tickState(ServerLevel level) {
        stateTicks++;
        if (captureStun > 0) captureStun--;
        switch (getState()) {
            case FLEE -> {
                if (stateTicks >= FLEE_TICKS) startVanish();
            }
            case VANISH -> {
                whirlwindParticles(level);
                if (stateTicks >= VANISH_TICKS) {
                    playSound(ModSounds.SACI_VANISH.get(), 1.0f, 1.0f);
                    servant.dropCarried(level);
                    stolen = ItemStack.EMPTY;
                    carriedHat = ItemStack.EMPTY;
                    discard();
                }
            }
            case AWAY -> tickAway(level);
            case SERVANT -> servant.tickMischief(level);
            default -> { }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // /kill e o vazio matam de verdade (a morte ainda desfaz o vínculo do gorro)
        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (getState() == SaciState.AWAY && !bypass) return false;
        if (!bypass && (getState() == SaciState.SERVANT || getState() == SaciState.RECOVER) && getHealth() - amount < LOW_HEALTH) {
            Entity attacker = source.getEntity();
            boolean byOwner = attacker != null
                    && SaciBinding.findOwner(level.getServer(), getUUID()).filter(attacker::equals).isPresent();
            if (!byOwner) {
                goAway(level);
                return false;
            }
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && isAlive() && getState() == SaciState.APPROACH) setState(SaciState.FLEE);
        return hurt;
    }

    /** Na morte (independe de doMobLoot): solta o que carrega, devolve o roubado e cuida do gorro. */
    @Override
    public void die(DamageSource source) {
        boolean first = !isRemoved() && !dead;
        super.die(source);
        if (!first || !(level() instanceof ServerLevel level)) return;
        servant.dropCarried(level);
        if (isServant() || isFleeingServant()) releaseServantLoot(level);
        else releaseLoot(level);
    }

    @Override
    public boolean isPickable() {
        return getState() != SaciState.AWAY && super.isPickable();
    }

    /** Morte do servo: nenhum gorro novo. O gorro do dono perde o vínculo; o que o servo levava na fuga cai sem vínculo. */
    private void releaseServantLoot(ServerLevel level) {
        if (!stolen.isEmpty()) spawnAtLocation(level, stolen);
        stolen = ItemStack.EMPTY;
        entityData.set(DATA_HAS_HAT, false);
        if (!carriedHat.isEmpty()) {
            ItemStack hatStack = carriedHat.copyWithCount(1);
            SaciBinding.unbind(hatStack);
            carriedHat = ItemStack.EMPTY;
            ItemEntity hat = spawnAtLocation(level, hatStack, (float) getBbHeight());
            if (hat != null) hat.setDeltaMovement((getRandom().nextDouble() - 0.5) * 0.2, 0.35, (getRandom().nextDouble() - 0.5) * 0.2);
        } else {
            SaciBinding.findOwner(level.getServer(), getUUID()).ifPresent(o -> SaciBinding.unbind(SaciBinding.wornBoundHat(o, getUUID())));
        }
    }

    /**
     * Persistente, como os animais: Sacis gerados com o mundo nascem longe do jogador (borda da distância de
     * visão) e sumiriam antes de serem encontrados. O spawn é raro (~0,4% dos chunks válidos), então não acumula.
     */
    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("State", getState().ordinal());
        out.putInt("StateTicks", stateTicks);
        out.store("StolenItem", ItemStack.OPTIONAL_CODEC, stolen);
        out.putInt("CaptureStun", captureStun);
        out.store("CarriedHat", ItemStack.OPTIONAL_CODEC, carriedHat);
        out.putBoolean("LootReleased", lootReleased);
        servant.save(out);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(SaciState.byId(in.getIntOr("State", 0)));
        stateTicks = in.getIntOr("StateTicks", 0);
        stolen = in.read("StolenItem", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        captureStun = in.getIntOr("CaptureStun", 0);
        lootReleased = in.getBooleanOr("LootReleased", false);
        carriedHat = in.read("CarriedHat", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        entityData.set(DATA_HAS_HAT, !lootReleased || !carriedHat.isEmpty());
        servant.load(in);
        if (getState() == SaciState.AWAY) applyAway(true);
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
            if (isAlive()) {
                tickState(server);
                tickHop();
            }
        } else if (isAlive() && getState() != SaciState.VANISH && tickCount % 10 == 0) {
            pipeSmoke();
        }
    }

    /**
     * Locomoção aos pulinhos: no chão o Saci não anda ({@link #travel}); quando a navegação tem um caminho,
     * ele pula em direção ao próximo ponto — mais alto se precisar subir um bloco.
     */
    private void tickHop() {
        if (!onGround()) return;
        if (hopCooldown > 0) {
            hopCooldown--;
            return;
        }
        Path path = getNavigation().getPath();
        if (path == null || path.isDone() || getState() == SaciState.VANISH) return;
        Vec3 next = path.getNextEntityPos(this);
        double dx = next.x - getX(), dz = next.z - getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.1) return;
        double impulse = HOP_IMPULSE * getMoveControl().getSpeedModifier();
        if (path.getNextNodeIndex() >= path.getNodeCount() - 1) {
            impulse = Math.min(impulse, dist * 0.2); // último ponto: não passar do destino
        }
        double up = next.y > getY() + 0.5 ? HOP_UP_CLIMB : HOP_UP;
        setDeltaMovement(dx / dist * impulse, up, dz / dist * impulse);
        setYRot((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        yBodyRot = getYRot();
        hopCooldown = HOP_PAUSE;
    }

    /** No chão, sem andar: o deslocamento vem só dos pulos ({@link #tickHop}). No ar e na água, normal. */
    @Override
    public void travel(Vec3 input) {
        super.travel(onGround() && !isInWater() ? Vec3.ZERO : input);
    }

    /** Fumaça do cachimbo (só no cliente): sai do fornilho, na ponta do cachimbo, reto à frente da boca. */
    private void pipeSmoke() {
        double yaw = Math.toRadians(yBodyRot);
        double frenteX = -Math.sin(yaw), frenteZ = Math.cos(yaw);
        double esquerdaX = frenteZ, esquerdaZ = -frenteX;
        // fornilho no modelo: 8,25 px à frente, 0,8 px para a esquerda, topo a 25,5 px — tudo × 0,75 (escala do renderer)
        double x = getX() + frenteX * 0.39 + esquerdaX * 0.04;
        double z = getZ() + frenteZ * 0.39 + esquerdaZ * 0.04;
        level().addParticle(ParticleTypes.SMOKE, x, getY() + 1.2, z, 0, 0.02, 0);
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
            return test.setAndContinue(!saci.onGround() || test.isMoving() ? ANIM_HOP : ANIM_IDLE);
        }));
        // risada e roubo num controlador próprio: no GeckoLib 5.5 um controlador com animação disparada não volta
        // a consultar o estado quando ela acaba, e o Saci ficava congelado depois de rir (ex.: ao recuperar o gorro)
        controllers.add(new AnimationController<SaciEntity>("action", 0, test -> PlayState.STOP)
                .triggerableAnim("steal", ANIM_STEAL).triggerableAnim("laugh", ANIM_LAUGH));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
