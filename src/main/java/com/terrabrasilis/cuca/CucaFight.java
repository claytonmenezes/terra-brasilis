package com.terrabrasilis.cuca;

import com.terrabrasilis.cuca.phase.AirPhase;
import com.terrabrasilis.cuca.phase.FirePhase;
import com.terrabrasilis.cuca.phase.MataPhase;
import com.terrabrasilis.cuca.phase.WaterPhase;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A luta da Cuca: troca de fase pela vida (com 3 s de invulnerabilidade e o ataque da fase mostrado uma vez em versão
 * fraca), golpe de cajado em quem chega perto, sumir e reaparecer pelo salão, os ataques da fase em alvos alternados,
 * o ataque anunciado que mata e a cantiga. Nada disto é salvo: uma luta recarregada do disco recomeça do zero.
 */
public final class CucaFight {
    public static final int WAKE_TICKS = 40;
    /** Invulnerável por 3 s a cada troca de fase. */
    public static final int TRANSITION_TICKS = 60;
    public static final double STAFF_RANGE = 3.5;
    public static final int STAFF_COOLDOWN = 60;
    /** Tempo entre ela erguer o cajado e o golpe descer. */
    public static final int STAFF_WINDUP = 12;
    public static final int ATTACK_INTERVAL = 100;
    public static final int TELEPORT_INTERVAL = 160;
    public static final int LETHAL_INTERVAL = 700;
    /** Do aviso ao ataque que mata: 5 s. */
    public static final int LETHAL_WARN_TICKS = 100;
    public static final int LULLABY_INTERVAL = 500;
    /** De quanto em quanto o perigo do salão fere quem está nele. */
    public static final int HAZARD_INTERVAL = 20;

    private static final class Pending {
        int ticks;
        final @Nullable IntConsumer onTick;
        final Runnable resolve;

        Pending(int ticks, @Nullable IntConsumer onTick, Runnable resolve) {
            this.ticks = ticks;
            this.onTick = onTick;
            this.resolve = resolve;
        }
    }

    private final CucaEntity cuca;
    private final List<Pending> pending = new ArrayList<>();
    private int phase = -1;
    private @Nullable CucaPhase current;
    private int age, invulnerable, staffCd, teleportCd, attackCd, lethalCd, lullabyCd, turn;
    private boolean busy;
    /** Falso (testes): ela não troca de fase nem escolhe ações sozinha; o que for pedido à mão continua correndo. */
    public boolean autonomous = true;

    public CucaFight(CucaEntity cuca) {
        this.cuca = cuca;
    }

    // ---------- ciclo ----------

    public void start() {
        stop();
        age = 0;
        turn = 0;
        invulnerable = WAKE_TICKS;
        staffCd = WAKE_TICKS;
        teleportCd = 200;
        attackCd = LETHAL_WARN_TICKS + 40;
        lethalCd = LETHAL_INTERVAL;
        lullabyCd = 300;
    }

    public void stop() {
        if (current != null) current.end(this);
        current = null;
        phase = -1;
        pending.clear();
        busy = false;
        invulnerable = 0;
        cuca.setSinging(false);
    }

    public void tick() {
        if (!(cuca.level() instanceof ServerLevel) || cuca.cauldronEntity() == null) return;
        age++;
        if (autonomous && cuca.phaseIndex() != phase) enterPhase(cuca.phaseIndex(), true);
        if (invulnerable > 0) invulnerable--;
        runPending();
        if (current != null) current.tick(this);
        List<ServerPlayer> fighters = fighters();
        if (fighters.isEmpty()) return;
        ServerPlayer nearest = fighters.stream().min(Comparator.comparingDouble(cuca::distanceToSqr)).orElseThrow();
        face(nearest.position());
        if (!autonomous || current == null) return;
        staffCd--;
        teleportCd--;
        attackCd--;
        lethalCd--;
        lullabyCd--;
        if (busy || invulnerable > 0) return;
        if (staffCd <= 0 && cuca.distanceTo(nearest) <= STAFF_RANGE) staff();
        if (lethalCd <= 0) {
            startLethal(false);
        } else if (lullabyCd <= 0) {
            // quem a cantiga derrubou recupera o voo antes do próximo ataque mortal
            lethalCd = Math.max(lethalCd, CucaLullaby.WARN_TICKS + CucaLullaby.GROUND_TICKS + 40);
            CucaLullaby.start(this);
        } else {
            if (teleportCd <= 0) teleport();
            if (attackCd <= 0) attack(fighters);
        }
    }

    /** Entra na fase {@code index}; com {@code demo}, o ataque que mata é mostrado uma vez em versão fraca. */
    public void enterPhase(int index, boolean demo) {
        if (current != null) current.end(this);
        pending.clear();
        busy = false;
        cuca.setSinging(false);
        home().clearFightBlocks(level());
        phase = index;
        current = switch (index) {
            case 0 -> new FirePhase();
            case 1 -> new WaterPhase();
            case 2 -> new MataPhase();
            default -> new AirPhase();
        };
        invulnerable = TRANSITION_TICKS;
        attackCd = Math.max(attackCd, LETHAL_WARN_TICKS + 40);
        teleportCd = Math.max(teleportCd, TRANSITION_TICKS);
        lullabyCd = Math.max(lullabyCd, LETHAL_WARN_TICKS + 100);
        lethalCd = LETHAL_INTERVAL;
        current.start(this);
        announce("message.terrabrasilis.cuca.phase." + current.element().getSerializedName());
        sound(SoundEvents.ELDER_GUARDIAN_CURSE, 2f, 0.6f + 0.15f * index);
        fx(ParticleTypes.WITCH, cuca.position().add(0, 1.5, 0), 60, 0.8, 1.2, 0.02);
        if (demo) startLethal(true);
    }

    /** Começa o aviso do ataque que mata; {@code weak} é a apresentação da fase, que só fere como um golpe comum. */
    public void startLethal(boolean weak) {
        if (current == null) return;
        CucaPhase owner = current;
        busy = true;
        lethalCd = LETHAL_INTERVAL;
        lullabyCd = Math.max(lullabyCd, LETHAL_WARN_TICKS + 100);
        attackCd = Math.max(attackCd, LETHAL_WARN_TICKS + 30);
        owner.lethalWarn(this);
        String key = "message.terrabrasilis.cuca.lethal." + owner.element().getSerializedName();
        // aviso grande no meio da tela: o que vem e o que fazer; embaixo, a contagem e se você já está a salvo
        Component title = Component.translatable("message.terrabrasilis.cuca.lethal." + (weak ? "demo" : "title"))
                .withStyle(weak ? ChatFormatting.GOLD : ChatFormatting.RED, ChatFormatting.BOLD);
        Component what = Component.translatable(key + ".do").withStyle(ChatFormatting.YELLOW);
        for (ServerPlayer p : fighters()) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(5, LETHAL_WARN_TICKS - 10, 10));
            p.connection.send(new ClientboundSetSubtitleTextPacket(what));
            p.connection.send(new ClientboundSetTitleTextPacket(title));
        }
        cuca.triggerAnim("action", "cast");
        sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2.5f, 0.5f);
        schedule(LETHAL_WARN_TICKS, left -> {
            owner.lethalTick(this, left);
            if (left % 5 == 0) lethalCountdown(owner, key, left);
        }, () -> resolveLethal(weak));
    }

    /** Na barra de ação, a cada instante do aviso: quanto falta e se o jogador já cumpre a saída (verde) ou não (vermelho). */
    private void lethalCountdown(CucaPhase owner, String key, int ticksLeft) {
        String seconds = String.format(java.util.Locale.ROOT, "%.1f", ticksLeft / 20.0);
        for (ServerPlayer p : fighters()) {
            boolean safe = owner.escapes(this, p);
            p.sendOverlayMessage(Component.translatable(safe ? "message.terrabrasilis.cuca.lethal.safe" : key + ".do")
                    .append(Component.literal("  " + seconds + " s"))
                    .withStyle(safe ? ChatFormatting.GREEN : ChatFormatting.RED, ChatFormatting.BOLD));
        }
        if (ticksLeft % 20 == 0 && ticksLeft > 0) sound(SoundEvents.NOTE_BLOCK_PLING.value(), 2f, ticksLeft <= 40 ? 1.6f : 0.9f);
    }

    /** O ataque fecha: quem não cumpriu a saída leva o golpe mais forte da luta (ou, na apresentação, só um arranhão). */
    public void resolveLethal(boolean weak) {
        if (current == null) return;
        for (ServerPlayer p : fighters()) {
            if (!current.escapes(this, p)) CucaMagic.hit(p, cuca, weak ? CucaMagic.Strength.SCORCH : CucaMagic.Strength.PHASE);
        }
        current.lethalEnd(this);
        busy = false;
    }

    /** O golpe de cajado: golpe comum em quem está ao alcance. */
    public void staff() {
        staffCd = STAFF_COOLDOWN;
        cuca.triggerAnim("action", "staff");
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.6f);
        // ela ergue o cajado antes de descer: quem se afasta a tempo não leva
        schedule(STAFF_WINDUP, null, () -> {
            for (ServerPlayer p : fighters()) {
                if (cuca.distanceTo(p) <= STAFF_RANGE) CucaMagic.hit(p, cuca, CucaMagic.Strength.COMMON);
            }
        });
    }

    private void attack(List<ServerPlayer> fighters) {
        attackCd = ATTACK_INTERVAL;
        ServerPlayer target = fighters.get(turn % fighters.size()); // alvos diferentes a cada ataque
        cuca.triggerAnim("action", "cast");
        current.attack(this, target, (turn & 1) == 1);
        turn++;
    }

    /** Some e reaparece em outro ponto do salão, de preferência longe de quem está lutando. */
    public void teleport() {
        teleportCd = current == null ? TELEPORT_INTERVAL : current.teleportInterval();
        List<ServerPlayer> fighters = fighters();
        BlockPos best = null;
        for (int i = 0; i < 8; i++) {
            BlockPos spot = randomSpot(5, 13);
            if (spot == null) continue;
            best = spot;
            Vec3 at = Vec3.atBottomCenterOf(spot);
            if (fighters.stream().allMatch(p -> p.position().distanceTo(at) >= 5)) break;
        }
        if (best != null) moveTo(best);
    }

    public void moveTo(BlockPos spot) {
        fx(ParticleTypes.LARGE_SMOKE, cuca.position().add(0, 1.4, 0), 40, 0.5, 1.2, 0.02);
        cuca.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        fx(ParticleTypes.WITCH, cuca.position().add(0, 1.4, 0), 40, 0.5, 1.2, 0.02);
        sound(SoundEvents.ENDERMAN_TELEPORT, 1.5f, 0.5f);
        cuca.triggerAnim("action", "appear");
    }

    private void face(Vec3 at) {
        float yaw = (float) (Mth.atan2(at.z - cuca.getZ(), at.x - cuca.getX()) * Mth.RAD_TO_DEG) - 90f;
        cuca.setYRot(yaw);
        cuca.setYBodyRot(yaw);
        cuca.setYHeadRot(yaw);
    }

    // ---------- coisas marcadas para daqui a pouco ----------

    /** Daqui a {@code ticks}, roda {@code resolve}; até lá, {@code onTick} todo tick. Some se a fase trocar. */
    public void schedule(int ticks, @Nullable IntConsumer onTick, Runnable resolve) {
        pending.add(new Pending(ticks, onTick, resolve));
    }

    private void runPending() {
        for (Pending p : new ArrayList<>(pending)) {
            if (!pending.contains(p)) continue; // a lista foi limpa no meio (troca de fase)
            if (--p.ticks <= 0) {
                pending.remove(p);
                p.resolve.run();
            } else if (p.onTick != null) {
                p.onTick.accept(p.ticks);
            }
        }
    }

    // ---------- o que as fases usam ----------

    public CucaEntity cuca() {
        return cuca;
    }

    public ServerLevel level() {
        return (ServerLevel) cuca.level();
    }

    public CucaCauldronBlockEntity home() {
        return cuca.cauldronEntity();
    }

    public BlockPos cauldron() {
        return cuca.getCauldron();
    }

    /** A altura dos pés de quem está no chão do salão. */
    public double floorY() {
        return cauldron().getY();
    }

    /** O centro do salão, na altura do chão. */
    public Vec3 center() {
        return new Vec3(cauldron().getX() + 0.5, floorY(), cauldron().getZ() + 0.5);
    }

    public int age() {
        return age;
    }

    public int phaseIndex() {
        return phase;
    }

    public @Nullable CucaPhase phase() {
        return current;
    }

    public boolean invulnerable() {
        return invulnerable > 0;
    }

    public void endInvulnerability() {
        invulnerable = 0;
    }

    public boolean busy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
        if (busy) lethalCd = Math.max(lethalCd, 200);
    }

    public void resetLullaby() {
        lullabyCd = current == null ? LULLABY_INTERVAL : current.lullabyInterval();
    }

    public List<ServerPlayer> fighters() {
        return home().fighters(level());
    }

    public void announce(String key) {
        Component text = Component.translatable(key);
        for (ServerPlayer p : fighters()) p.sendOverlayMessage(text);
    }

    public void fx(ParticleOptions particle, Vec3 at, int count, double spreadXZ, double spreadY, double speed) {
        level().sendParticles(particle, at.x, at.y, at.z, count, spreadXZ, spreadY, spreadXZ, speed);
    }

    public void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, cuca.getX(), cuca.getY(), cuca.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    public boolean place(BlockPos pos, BlockState block) {
        return home().placeFightBlock(level(), pos, block);
    }

    public void remove(BlockPos pos) {
        home().removeFightBlock(level(), pos);
    }

    /** Um ponto livre no chão do salão, entre {@code minRadius} e {@code maxRadius} do caldeirão. */
    public @Nullable BlockPos randomSpot(double minRadius, double maxRadius) {
        ServerLevel level = level();
        for (int i = 0; i < 24; i++) {
            double angle = cuca.getRandom().nextDouble() * Math.PI * 2, r = minRadius + cuca.getRandom().nextDouble() * (maxRadius - minRadius);
            BlockPos pos = cauldron().offset(Mth.floor(Math.cos(angle) * r + 0.5), 0, Mth.floor(Math.sin(angle) * r + 0.5));
            if (roomFor(pos) && level.getBlockState(pos.below()).isSolid()) return pos;
        }
        return null;
    }

    /** Ela é mais larga que um bloco: só cabe onde o bloco e os oito vizinhos estão livres, em três de altura. */
    public boolean roomFor(BlockPos pos) {
        ServerLevel level = level();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    if (!free(level, pos.offset(dx, dy, dz))) return false;
                }
            }
        }
        return true;
    }

    private boolean free(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced();
    }

    /** Dá ao jogador a velocidade {@code velocity} (quem move o jogador é o cliente: a velocidade nova é mandada a ele). */
    public static void shove(ServerPlayer player, Vec3 velocity) {
        player.setDeltaMovement(velocity);
        player.syncVelocity = true;
    }

    public static double horizontalDistance(Vec3 a, Vec3 b) {
        double dx = a.x - b.x, dz = a.z - b.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** Distância de {@code p} ao segmento de {@code a} a {@code b}. */
    public static double segmentDistance(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double len = ab.lengthSqr();
        double t = len < 1e-9 ? 0 : Mth.clamp(p.subtract(a).dot(ab) / len, 0, 1);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    public static Vec3 flat(Vec3 v) {
        return new Vec3(v.x, 0, v.z);
    }
}
