package com.terrabrasilis.matinta;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.matinta.goal.CollectDebtGoal;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModSounds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Matinta Pereira: a bruxa que visita de noite como um pássaro escuro (PERCHED), volta de manhã como velha para cobrar
 * o fumo prometido (COLLECTING), luta como bruxa alada (FIGHTING) e vai embora voando como pássaro (LEAVING).
 * Só existe quando aparece (sem spawn natural) e nunca some sozinha por distância. Visita, promessa, cobrança e luta
 * ficam em classes próprias; aqui só a forma, o devedor e a saída.
 */
public class MatintaEntity extends Monster implements GeoEntity {
    public static final float MAX_HEALTH = 120f;
    /** Indo embora, sobe voando por tantos ticks e some (sem drop). */
    public static final int LEAVE_TICKS = 60;
    /** Pousada: vai embora depois de tantos ticks seguidos sem jogador a até {@link #ALONE_RADIUS} blocos. */
    public static final int ALONE_TICKS = 200, ALONE_RADIUS = 64;
    /** Pousada: assobia a cada 60–100 ticks. */
    public static final int WHISTLE_MIN = 60, WHISTLE_MAX = 100;
    private static final double LEAVE_RISE = 0.25, LEAVE_DRIFT = 0.12;
    private static final EntityDimensions BIRD = EntityDimensions.scalable(0.5f, 0.5f);
    private static final EntityDimensions CRONE = EntityDimensions.scalable(0.6f, 1.8f);

    public static final RawAnimation ANIM_PERCH = RawAnimation.begin().thenLoop("perch");
    public static final RawAnimation ANIM_FLY = RawAnimation.begin().thenLoop("fly");
    public static final RawAnimation ANIM_WHISTLE = RawAnimation.begin().thenPlay("whistle");
    public static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    public static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    public static final RawAnimation ANIM_HOVER = RawAnimation.begin().thenLoop("hover");
    public static final RawAnimation ANIM_WINDUP = RawAnimation.begin().thenPlayAndHold("windup");
    public static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenLoop("dive");
    public static final RawAnimation ANIM_GROUNDED = RawAnimation.begin().thenLoop("grounded");
    public static final RawAnimation ANIM_GUST = RawAnimation.begin().thenPlay("gust");

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(MatintaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WINDING_UP = SynchedEntityData.defineId(MatintaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FIGHT_PHASE = SynchedEntityData.defineId(MatintaEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private @Nullable UUID debtor;
    private int leaveTicks;
    // visita (pousada); não é salvo: o pássaro pousado não é salvo com o chunk
    private final List<ServerPlayer> visitors = new ArrayList<>();
    private final Set<UUID> hinted = new HashSet<>();
    private int aloneTicks, whistleIn;
    // cobrança; não é salvo: a velha cobrando não é salva com o chunk
    private long duskAt = Long.MAX_VALUE;
    private @Nullable ServerPlayer collecting;
    // luta
    private final MatintaFight fight = new MatintaFight(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS);
    /** Quem lutou com ela (além do devedor); não é salvo: recarregada, ela volta a procurar o devedor. */
    private final Set<UUID> fighters = new HashSet<>();
    private int awayTicks;

    public MatintaEntity(EntityType<? extends MatintaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new CollectDebtGoal(this));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12f));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        // recém-criada (ovo gerador) ela é a velha, em paz
        builder.define(STATE, MatintaState.COLLECTING.ordinal());
        builder.define(WINDING_UP, false);
        builder.define(FIGHT_PHASE, 0);
    }

    public MatintaState getState() {
        return MatintaState.values()[entityData.get(STATE)];
    }

    public void setState(MatintaState state) {
        if (state == MatintaState.LEAVING && getState() != MatintaState.LEAVING) {
            leaveTicks = 0;
            setNoGravity(true);
        }
        entityData.set(STATE, state.ordinal());
    }

    /** Quem prometeu o fumo, se ela está cobrando alguém. */
    public Optional<UUID> getDebtor() {
        return Optional.ofNullable(debtor);
    }

    public void setDebtor(@Nullable UUID debtor) {
        this.debtor = debtor;
    }

    /** Vira pássaro e vai embora voando; some depois de {@link #LEAVE_TICKS} sem drop. */
    public void leave() {
        if (getState() == MatintaState.LEAVING) return;
        setState(MatintaState.LEAVING);
        setWindingUp(false);
        setTarget(null);
        getNavigation().stop();
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.5, getZ(), 12, 0.3, 0.4, 0.3, 0.02);
            playSound(ModSounds.MATINTA_WIND.get(), 1f, 1f);
        }
    }

    /**
     * Começa a luta (o comportamento da luta é da Task 11); não mexe na dívida. Nada acontece se ela já luta ou vai
     * embora, ou se o alvo não existe ou morreu.
     */
    public void startFight(@Nullable LivingEntity target) {
        MatintaState state = getState();
        if (state == MatintaState.FIGHTING || state == MatintaState.LEAVING || target == null || !target.isAlive()) return;
        collecting = null;
        getNavigation().stop();
        setState(MatintaState.FIGHTING);
        setTarget(target);
        fighters.add(target.getUUID());
        awayTicks = 0;
        fight.reset();
    }

    public MatintaFight fight() {
        return fight;
    }

    /** Preparando o assobio (parada no ar; um golpe cancela). Sincronizado, para a animação e o Jade. */
    public boolean isWindingUp() {
        return entityData.get(WINDING_UP);
    }

    void setWindingUp(boolean windingUp) {
        entityData.set(WINDING_UP, windingUp);
    }

    /** A fase da luta, sincronizada para a animação. */
    public MatintaFight.Phase getFightPhase() {
        return MatintaFight.Phase.values()[entityData.get(FIGHT_PHASE)];
    }

    void setFightPhase(MatintaFight.Phase phase) {
        entityData.set(FIGHT_PHASE, phase.ordinal());
    }

    /** Lutando com metade da vida ou menos: voa mais depressa e solta três rajadas seguidas. */
    public boolean isEnraged() {
        return getState() == MatintaState.FIGHTING && getHealth() <= MAX_HEALTH / 2;
    }

    /**
     * Um tick da luta. Devedor ou lutador morto: ela venceu, a dívida acaba e ela vai embora. Ninguém a até 48 blocos
     * por 600 ticks: desiste (ver {@link #giveUp()}). Senão, a fase da vez contra o alvo mais próximo.
     */
    public void fightTick(ServerLevel level) {
        if (getState() != MatintaState.FIGHTING) return;
        List<ServerPlayer> foes = foes(level);
        for (ServerPlayer p : foes) {
            if (!p.isDeadOrDying()) continue;
            boolean isDebtor = p.getUUID().equals(debtor);
            if (isDebtor) clearDebt(p);
            fighters.remove(p.getUUID());
            MatintaVisits.endEncounter(p);
            if (isDebtor || debtor == null) {
                // venceu: os outros que lutaram também ficam em paz
                for (ServerPlayer other : foes) if (other != p) MatintaVisits.endEncounter(other);
                leave();
                return;
            }
        }
        LivingEntity target = getTarget();
        double reach = (double) MatintaFight.GIVE_UP_DIST * MatintaFight.GIVE_UP_DIST;
        if (target == null || !target.isAlive() || target.level() != level || distanceToSqr(target) > reach
                || target instanceof Player tp && (tp.isCreative() || tp.isSpectator())) {
            target = null;
            for (ServerPlayer p : foes) {
                if (p.isAlive() && p.level() == level && !p.isCreative() && !p.isSpectator() && distanceToSqr(p) <= reach
                        && (target == null || distanceToSqr(p) < distanceToSqr(target))) {
                    target = p;
                }
            }
            setTarget(target);
        }
        awayTicks = target == null ? awayTicks + 1 : 0;
        if (awayTicks >= MatintaFight.GIVE_UP_TICKS) {
            giveUp();
            return;
        }
        fight.tick(level, target);
    }

    /** O devedor e quem lutou com ela, entre os que estão no jogo. */
    private List<ServerPlayer> foes(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        Set<UUID> ids = new HashSet<>(fighters);
        if (debtor != null) ids.add(debtor);
        for (UUID id : ids) MatintaVisits.findPlayer(level.getServer(), id).ifPresent(out::add);
        return out;
    }

    private static void clearDebt(ServerPlayer p) {
        p.setData(ModAttachments.MATINTA_DEBT_DAY, -1L);
        p.setData(ModAttachments.MATINTA_DEBT_FLED, false);
        p.setData(ModAttachments.MATINTA_COLLECT_DAY, -1L);
        p.setData(ModAttachments.MATINTA_HAUNT_DAY, -1L);
    }

    /**
     * Desiste da luta e vai embora sem drop. Com dívida, o devedor fica marcado como fugitivo e o encontro não acaba:
     * ela volta na noite seguinte. Sem dívida (pássaro atacado), o encontro acaba para quem lutou.
     */
    public void giveUp() {
        if (level() instanceof ServerLevel level) {
            Optional<ServerPlayer> owes = Optional.ofNullable(debtor).flatMap(id -> MatintaVisits.findPlayer(level.getServer(), id))
                    .filter(MatintaVisits::hasDebt);
            if (owes.isPresent()) {
                owes.get().setData(ModAttachments.MATINTA_DEBT_FLED, true);
                owes.get().setData(ModAttachments.MATINTA_HAUNT_DAY, MatintaVisits.today(level));
            } else if (debtor == null) {
                for (ServerPlayer p : foes(level)) MatintaVisits.endEncounter(p);
            }
            // devedor fora do jogo: a dívida dele fica como está e a cobrança recomeça quando ele voltar
        }
        leave();
    }

    /** Morta: a dívida acaba e o encontro termina para o devedor e para quem lutou. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) {
            for (ServerPlayer p : foes(level)) {
                if (p.getUUID().equals(debtor)) clearDebt(p);
                MatintaVisits.endEncounter(p);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(ModItems.MATINTA_FEATHER.get()));
        spawnAtLocation(level, new ItemStack(ModItems.OPAL.get(), 1 + random.nextInt(2)));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossEvent.setVisible(getState() == MatintaState.FIGHTING);
        bossEvent.setProgress(getHealth() / getMaxHealth());
        fightTick(level);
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

    /** Criatura do ar: não se machuca caindo (no chão depois do mergulho, por exemplo). */
    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    /**
     * Pousada, clicada com a mão vazia: o jogador promete fumo. Cobrando alguém, clicada com o Fumo de Corda na mão
     * (por qualquer jogador): paga a dívida do devedor. Fora disso, nada acontece.
     */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getState() == MatintaState.COLLECTING && hand == InteractionHand.MAIN_HAND && debtor != null
                && player.getMainHandItem().is(ModItems.ROPE_TOBACCO.get())) {
            if (player instanceof ServerPlayer sp) MatintaVisits.pay(sp, this);
            return InteractionResult.SUCCESS;
        }
        if (getState() != MatintaState.PERCHED || hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) {
            return super.mobInteract(player, hand);
        }
        if (player instanceof ServerPlayer sp) MatintaVisits.promise(sp, this);
        return InteractionResult.SUCCESS;
    }

    /** Dano de jogador no pássaro pousado ou na velha cobrando é provocação: vira luta contra o agressor. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        MatintaState state = getState();
        if (hurt && state == MatintaState.FIGHTING) {
            fight.onHurt();
            // quem entra na briga também é alvo
            if (source.getEntity() instanceof Player helper && !helper.isCreative()) fighters.add(helper.getUUID());
        }
        if ((state == MatintaState.PERCHED || state == MatintaState.COLLECTING) && source.getEntity() instanceof Player attacker
                && isAlive()) {
            startFight(attacker);
        }
        return hurt;
    }

    /** Jogadores do grupo visitado nesta visita (o encontro termina para eles quando ela vai embora sozinha). */
    public List<ServerPlayer> getVisitors() {
        return List.copyOf(visitors);
    }

    public void addVisitors(Collection<ServerPlayer> players) {
        for (ServerPlayer p : players) if (!visitors.contains(p)) visitors.add(p);
    }

    /** Marca que o jogador já viu a dica do sono nesta visita; verdadeiro só na primeira vez. */
    public boolean markHinted(UUID player) {
        return hinted.add(player);
    }

    /**
     * Um tick da forma pousada, com os fatos de fora: hora do relógio do Mundo Superior e se há jogador a até 64
     * blocos. Amanheceu ou 200 ticks seguidos sem ninguém: vai embora; senão assobia a cada 60–100 ticks.
     */
    public void perchedTick(long clockTime, boolean playerNear) {
        if (getState() != MatintaState.PERCHED) return;
        aloneTicks = playerNear ? 0 : aloneTicks + 1;
        if (!MatintaVisits.isNight(clockTime) || aloneTicks >= ALONE_TICKS) {
            endVisit();
            return;
        }
        if (--whistleIn <= 0) {
            playSound(ModSounds.MATINTA_WHISTLE.get(), 2f, 0.95f + random.nextFloat() * 0.1f);
            triggerAnim("action", "whistle");
            whistleIn = WHISTLE_MIN + random.nextInt(WHISTLE_MAX - WHISTLE_MIN + 1);
        }
    }

    /** A visita acabou sem promessa (amanheceu ou ficou sozinha): o encontro termina para os visitados e ela vai embora. */
    public void endVisit() {
        for (ServerPlayer p : visitors) {
            ServerPlayer live = p.level().getServer().getPlayerList().getPlayer(p.getUUID());
            MatintaVisits.endEncounter(live != null ? live : p); // quem reentrou é outro objeto
        }
        visitors.clear();
        leave();
    }

    /** Quando a velha cobrando desiste de esperar: o primeiro anoitecer depois de ela chegar (hora do relógio). */
    public void setDuskAt(long clockTime) {
        this.duskAt = clockTime;
    }

    /** O devedor que ela está seguindo agora (resolvido a cada tick da cobrança); nulo fora dela. */
    public @Nullable ServerPlayer getCollecting() {
        return collecting;
    }

    /**
     * Um tick da cobrança, com os fatos de fora: hora do relógio do Mundo Superior e o devedor no jogo (nulo se saiu).
     * Devedor fora do jogo, em outra dimensão ou a mais de {@link MatintaVisits#COLLECT_LEASH} blocos: ela some (o
     * agendador a faz reaparecer perto dele). Anoiteceu sem pagamento: luta com o devedor, e a dívida continua.
     */
    public void collectingTick(long clockTime, @Nullable ServerPlayer debtorPlayer) {
        if (getState() != MatintaState.COLLECTING) return;
        double leash = MatintaVisits.COLLECT_LEASH;
        if (debtorPlayer == null || debtorPlayer.level() != level() || distanceToSqr(debtorPlayer) > leash * leash) {
            collecting = null;
            discard();
            return;
        }
        collecting = debtorPlayer;
        if (clockTime >= duskAt) startFight(debtorPlayer);
    }

    @Override
    public void tick() {
        super.tick();
        if (getState() == MatintaState.COLLECTING && debtor != null && level() instanceof ServerLevel level) {
            collectingTick(level.getOverworldClockTime(), MatintaVisits.findPlayer(level.getServer(), debtor).orElse(null));
        }
        if (getState() == MatintaState.PERCHED && level() instanceof ServerLevel level) {
            Player near = level.getNearestPlayer(this, ALONE_RADIUS);
            if (near != null) getLookControl().setLookAt(near, 30f, 30f);
            perchedTick(level.getOverworldClockTime(), near != null);
        }
        if (getState() == MatintaState.LEAVING) {
            // sobe em diagonal para onde está olhando; o tamanho de pássaro não bate a cabeça no beiral
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot()).scale(LEAVE_DRIFT);
            setDeltaMovement(ahead.x, LEAVE_RISE, ahead.z);
            if (!level().isClientSide() && ++leaveTicks >= LEAVE_TICKS) discard();
        }
    }

    /** A forma decide o tamanho: pássaro 0,5×0,5, velha 0,6×1,8. */
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return getState().isBird() ? BIRD : CRONE;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (STATE.equals(accessor)) refreshDimensions(); // dos dois lados: o cliente recebe o estado novo por aqui
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
    }

    /** Fora da luta não é salva com o chunk: os dados do jogador mandam e o agendador a recria. */
    @Override
    public boolean shouldBeSaved() {
        return getState() == MatintaState.FIGHTING && super.shouldBeSaved();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putString("MatintaState", getState().name());
        out.storeNullable("Debtor", UUIDUtil.CODEC, debtor);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setState(MatintaState.byName(in.getStringOr("MatintaState", MatintaState.COLLECTING.name())));
        debtor = in.read("Debtor", UUIDUtil.CODEC).orElse(null);
        if (getState() == MatintaState.FIGHTING) fight.reset(); // recarregada no meio da luta: recomeça pairando
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<MatintaEntity>("main", 4, test -> {
            MatintaEntity m = test.animatable();
            return test.setAndContinue(switch (m.getState()) {
                case PERCHED -> ANIM_PERCH;
                case LEAVING -> ANIM_FLY;
                case COLLECTING -> test.isMoving() ? ANIM_WALK : ANIM_IDLE;
                case FIGHTING -> switch (m.getFightPhase()) {
                    case HOVER -> ANIM_HOVER;
                    case WINDUP -> ANIM_WINDUP;
                    case DIVE -> ANIM_DIVE;
                    case GROUNDED -> ANIM_GROUNDED;
                };
            });
        }));
        // gestos disparados (assobio do pássaro, rajada) num controlador próprio: no "main" a entidade congelaria depois
        controllers.add(new AnimationController<MatintaEntity>("action", 0, test -> PlayState.STOP)
                .triggerableAnim("whistle", ANIM_WHISTLE).triggerableAnim("gust", ANIM_GUST));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
