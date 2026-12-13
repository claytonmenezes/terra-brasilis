package com.terrabrasilis.matinta;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * A visita da Matinta: um sorteio por noite (por grupo de jogadores próximos) decide se um pássaro escuro pousa perto
 * de quem está em casa; enquanto ele assobia, ninguém a até 32 blocos dorme. As regras que dependem de hora, bioma,
 * cama e dificuldade ficam em funções puras ({@link #canVisit}, {@link #chance}); os listeners só calculam os fatos.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class MatintaVisits {
    public static final float BASE_CHANCE = 0.2f, CHANCE_STEP = 0.1f;
    public static final int GROUP_RADIUS = 48;
    public static final int FIRST_NIGHTS = 3, REST_NIGHTS = 5;
    public static final int BED_RADIUS = 48;
    public static final int PERCH_MIN = 8, PERCH_MAX = 16;
    public static final int SLEEP_BLOCK_RADIUS = 32;
    /** Outra Matinta (qualquer estado) a até tantos blocos impede o sorteio. */
    public static final int NEARBY_RADIUS = 64;
    /** Noite, na hora do dia do Mundo Superior: [13000, 23000). */
    public static final long NIGHT_START = 13000, NIGHT_END = 23000;
    /** De quantos em quantos ticks o agendador olha cada jogador. */
    public static final int CHECK_INTERVAL = 100;
    /** Cobrança: a velha aparece a 6–10 blocos do devedor e some se ele ficar a mais de 32. */
    public static final int COLLECT_MIN = 6, COLLECT_MAX = 10;
    public static final int COLLECT_LEASH = 32;
    /** Manhã (a cobrança começa) e anoitecer (sem pagamento, luta), na hora do dia do Mundo Superior. */
    public static final long MORNING_END = 6000, DUSK = 12000;
    /** Quantos blocos acima e abaixo do devedor a velha procura chão. */
    static final int COLLECT_DY = 4;
    /** Até quantos blocos acima de um chão vizinho o poleiro ainda é clicável de lá. */
    static final double MAX_PERCH_RISE = 3;

    public static final String MSG_CANNOT_SLEEP = "message.terrabrasilis.matinta.cannot_sleep";
    public static final String MSG_HINT = "message.terrabrasilis.matinta.hint";
    public static final String MSG_PROMISE = "message.terrabrasilis.matinta.promise";

    /** Jogadores falsos dos testes (não entram na lista do nível). */
    private static final Set<ServerPlayer> EXTRA_PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());

    private MatintaVisits() {}

    // ---- regras puras ----

    /** Pode haver visita para este jogador agora (os fatos vêm de fora; o dia é o do Mundo Superior). */
    public static boolean canVisit(long day, long firstDay, long lastEncounterDay, boolean overworld, boolean survivalLike,
                                   boolean peaceful, double distToBedSq, boolean matintaNearby) {
        if (!overworld || !survivalLike || peaceful || matintaNearby) return false;
        if (distToBedSq > (double) BED_RADIUS * BED_RADIUS) return false;
        if (day - firstDay < FIRST_NIGHTS) return false;
        return lastEncounterDay == Long.MIN_VALUE || day - lastEncounterDay >= REST_NIGHTS;
    }

    /** 20% + 10 pontos por noite sorteada sem visita, até 100%. */
    public static float chance(int missedNights) {
        return Math.min(1f, BASE_CHANCE + CHANCE_STEP * Math.max(0, missedNights));
    }

    /** Hora do relógio do Mundo Superior dentro da noite. */
    public static boolean isNight(long clockTime) {
        long t = Math.floorMod(clockTime, 24000L);
        return t >= NIGHT_START && t < NIGHT_END;
    }

    /** Dia do Mundo Superior (as noites são contadas por ele em qualquer dimensão). */
    public static long today(Level level) {
        return Math.floorDiv(level.getOverworldClockTime(), 24000L);
    }

    // ---- agendador ----

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        long clock = p.level().getOverworldClockTime();
        if (p.getData(ModAttachments.MATINTA_FIRST_DAY) < 0) p.setData(ModAttachments.MATINTA_FIRST_DAY, Math.floorDiv(clock, 24000L));
        if (p.tickCount % CHECK_INTERVAL != 0) return;
        // cobrança e fuga da cobrança: em qualquer dimensão e a qualquer hora (quem estava fora ao anoitecer é marcado
        // no primeiro tick em que volta)
        if (hasDebt(p)) {
            collectNow(p, clock);
            hauntNow(p, clock);
            return; // quem deve não recebe outra visita
        }
        if (!isNight(clock)) return;
        if (p.getData(ModAttachments.MATINTA_LAST_ROLL_DAY) == Math.floorDiv(clock, 24000L)) return;
        if (p.level().dimension() != Level.OVERWORLD) return;
        rollNight(p, p.getRandom());
    }

    /**
     * O sorteio da noite para o grupo do jogador: no máximo um por noite, na primeira vez em que alguém do grupo pode
     * ser visitado; usa a maior chance do grupo. Falhou: uma noite sem visita a mais para todos. Passou: zera e o
     * pássaro pousa perto de quem foi sorteado. Devolve se houve visita.
     */
    public static boolean rollNight(ServerPlayer player, RandomSource rng) {
        long day = today(player.level());
        List<ServerPlayer> group = group(player);
        for (ServerPlayer m : group) {
            if (m.getData(ModAttachments.MATINTA_LAST_ROLL_DAY) == day) {
                // o grupo já foi sorteado nesta noite: a noite dele também conta, mas só se ele podia ser visitado
                // (quem só passou perto continua podendo ser sorteado ao chegar na própria cama)
                if (canVisitNow(player)) player.setData(ModAttachments.MATINTA_LAST_ROLL_DAY, day);
                return false;
            }
        }
        ServerPlayer visited = canVisitNow(player) ? player : null;
        for (int i = 1; visited == null && i < group.size(); i++) if (canVisitNow(group.get(i))) visited = group.get(i);
        if (visited == null) return false;
        int missed = 0;
        for (ServerPlayer m : group) {
            m.setData(ModAttachments.MATINTA_LAST_ROLL_DAY, day);
            missed = Math.max(missed, m.getData(ModAttachments.MATINTA_MISSED_NIGHTS));
        }
        if (rng.nextFloat() >= chance(missed)) {
            for (ServerPlayer m : group) m.setData(ModAttachments.MATINTA_MISSED_NIGHTS, m.getData(ModAttachments.MATINTA_MISSED_NIGHTS) + 1);
            return false;
        }
        // sem lugar para pousar a noite fica gasta, mas a chance acumulada não se perde
        if (startVisit(visited).isEmpty()) return false;
        for (ServerPlayer m : group) m.setData(ModAttachments.MATINTA_MISSED_NIGHTS, 0);
        return true;
    }

    /** Calcula os fatos do jogador e pergunta a {@link #canVisit}. */
    public static boolean canVisitNow(ServerPlayer p) {
        ServerLevel level = p.level();
        return canVisit(today(level), p.getData(ModAttachments.MATINTA_FIRST_DAY),
                p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), level.dimension() == Level.OVERWORLD, survivalLike(p),
                level.getDifficulty() == Difficulty.PEACEFUL, distToBedSq(p), matintaNear(level, p.position()));
    }

    static boolean survivalLike(ServerPlayer p) {
        GameType mode = p.gameMode();
        return mode == GameType.SURVIVAL || mode == GameType.ADVENTURE;
    }

    /** Distância² até a cama do ponto de renascimento no Mundo Superior; sem cama (ou âncora), {@code Double.MAX_VALUE}. */
    static double distToBedSq(ServerPlayer p) {
        ServerPlayer.RespawnConfig respawn = p.getRespawnConfig();
        if (respawn == null || p.level().dimension() != Level.OVERWORLD || respawn.respawnData().dimension() != Level.OVERWORLD) {
            return Double.MAX_VALUE;
        }
        BlockPos bed = respawn.respawnData().pos();
        double d2 = p.distanceToSqr(Vec3.atCenterOf(bed));
        // longe não olha o bloco (não carrega chunk); perto, o ponto só vale se ainda for uma cama
        if (d2 > (double) BED_RADIUS * BED_RADIUS) return d2;
        return p.level().getBlockState(bed).is(BlockTags.BEDS) ? d2 : Double.MAX_VALUE;
    }

    static boolean matintaNear(ServerLevel level, Vec3 pos) {
        return !level.getEntitiesOfClass(MatintaEntity.class, new AABB(pos, pos).inflate(NEARBY_RADIUS),
                m -> m.distanceToSqr(pos) <= (double) NEARBY_RADIUS * NEARBY_RADIUS).isEmpty();
    }

    /** O jogador e os jogadores elegíveis (sobrevivência/aventura, vivos, no mesmo nível) a até 48 blocos dele. */
    public static List<ServerPlayer> group(ServerPlayer player) {
        List<ServerPlayer> out = new ArrayList<>();
        out.add(player);
        double r2 = (double) GROUP_RADIUS * GROUP_RADIUS;
        for (ServerPlayer o : players(player.level())) {
            if (o != player && o.isAlive() && survivalLike(o) && o.distanceToSqr(player) <= r2) out.add(o);
        }
        return out;
    }

    /** Jogadores do nível mais os jogadores falsos registrados pelos testes. */
    static List<ServerPlayer> players(ServerLevel level) {
        List<ServerPlayer> all = new ArrayList<>(level.players());
        for (ServerPlayer p : new ArrayList<>(EXTRA_PLAYERS)) if (!p.isRemoved() && p.level() == level && !all.contains(p)) all.add(p);
        return all;
    }

    public static void registerExtraPlayer(ServerPlayer player) {
        EXTRA_PLAYERS.add(player);
    }

    public static void unregisterExtraPlayer(ServerPlayer player) {
        EXTRA_PLAYERS.remove(player);
    }

    // ---- o pássaro ----

    /** Faz o pássaro pousar perto do jogador, lembrando o grupo visitado. Vazio se não houver poleiro. */
    public static Optional<MatintaEntity> startVisit(ServerPlayer player) {
        ServerLevel level = player.level();
        Optional<BlockPos> perch = findPerch(level, player.blockPosition(), player.getRandom());
        if (perch.isEmpty()) return Optional.empty();
        MatintaEntity bird = ModEntities.MATINTA.get().create(level, EntitySpawnReason.EVENT);
        if (bird == null) return Optional.empty();
        BlockPos pos = perch.get();
        double x = pos.getX() + 0.5, y = topOf(level, pos), z = pos.getZ() + 0.5;
        float yaw = (float) (Mth.atan2(player.getZ() - z, player.getX() - x) * Mth.RAD_TO_DEG) - 90f;
        bird.snapTo(x, y, z, yaw, 0);
        bird.setYHeadRot(yaw);
        bird.setYBodyRot(yaw);
        bird.setState(MatintaState.PERCHED);
        List<ServerPlayer> group = group(player);
        bird.addVisitors(group);
        level.addFreshEntity(bird);
        // a folga começa já: se o pássaro sumir sem ir embora (saiu do jogo, chunk descarregado, Pacífico) ela vale;
        // o amanhecer cai no mesmo dia da noite, então o endVisit grava o mesmo valor
        for (ServerPlayer m : group) endEncounter(m);
        return Optional.of(bird);
    }

    /**
     * A promessa: só quem clicou fica devendo (dia de hoje; quem já devia só atualiza o dia), aprende a receita do Fumo
     * de Corda e o pássaro vai embora, o que libera as camas de todos.
     */
    public static void promise(ServerPlayer player, MatintaEntity bird) {
        player.setData(ModAttachments.MATINTA_DEBT_DAY, today(player.level()));
        player.setData(ModAttachments.MATINTA_COLLECT_DAY, -1L); // dívida nova: a cobrança dela ainda não começou
        player.sendSystemMessage(Component.translatable(MSG_PROMISE));
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, TerraBrasilis.id("rope_tobacco"));
        player.level().getServer().getRecipeManager().byKey(key).ifPresent(r -> player.awardRecipes(List.of(r)));
        bird.leave();
    }

    public static boolean hasDebt(ServerPlayer player) {
        return player.getData(ModAttachments.MATINTA_DEBT_DAY) >= 0;
    }

    // ---- a cobrança ----

    /**
     * Começa a cobrança agora? Dívida de um dia anterior, sem a marca de fuga (aí volta a bruxa, não a velha), de manhã,
     * no Mundo Superior e sem outra cobradora (ou luta) já em curso para este devedor.
     */
    public static boolean shouldCollect(long day, long debtDay, boolean fled, boolean morning, boolean overworld,
                                        boolean collectorPresent) {
        return debtDay >= 0 && day > debtDay && !fled && morning && overworld && !collectorPresent;
    }

    /**
     * Fugiu da cobrança? Ela já começou ({@code collectDay >= 0}), a dívida não foi paga nem já está marcada como fuga,
     * já é o anoitecer do dia da cobrança (ou depois) e não há cobradora nem luta para o devedor: ele deu um jeito de
     * ela não estar lá ao anoitecer (portal, saiu do jogo, foi para longe). Cobrança que nunca começou não é fuga.
     */
    public static boolean dodgedCollection(long day, long collectDay, boolean hasDebt, boolean fled, boolean duskOrLater,
                                           boolean collectorPresent) {
        return collectDay >= 0 && day >= collectDay && hasDebt && !fled && duskOrLater && !collectorPresent;
    }

    /**
     * O agendador da cobrança com a hora passada de fora (vale em qualquer dimensão; só aparece no Mundo Superior).
     * <ul>
     * <li>Fugiu da cobrança ({@link #dodgedCollection}): marca a fuga ({@code MATINTA_DEBT_FLED}), a dívida continua e a
     * bruxa vem à noite (Task 11); nenhuma velha aparece.</li>
     * <li>Senão, começa ou retoma a cobrança ({@link #shouldCollect}). "Manhã" é [0, 6000); no dia em que a cobrança já
     * começou, vale até o anoitecer, para ela reaparecer perto do devedor que se afastou, mudou de dimensão ou saiu.</li>
     * </ul>
     * Antes de contar a cobradora presente, a velha cobrando que ficou longe (parada, fora da distância de simulação)
     * é descartada.
     */
    public static Optional<MatintaEntity> collectNow(ServerPlayer player, long clockTime) {
        ServerLevel level = player.level();
        long day = Math.floorDiv(clockTime, 24000L), time = Math.floorMod(clockTime, 24000L);
        long collectDay = player.getData(ModAttachments.MATINTA_COLLECT_DAY);
        long debtDay = player.getData(ModAttachments.MATINTA_DEBT_DAY);
        boolean fled = player.getData(ModAttachments.MATINTA_DEBT_FLED);
        boolean duskOrLater = collectDay >= 0 && clockTime >= collectDay * 24000L + DUSK;
        // a busca pela cobradora (entidades) só quando o resto já passou
        if (dodgedCollection(day, collectDay, debtDay >= 0, fled, duskOrLater, false)) {
            discardStrayCollectors(player);
            if (dodgedCollection(day, collectDay, debtDay >= 0, fled, duskOrLater, collectorPresent(player))) {
                player.setData(ModAttachments.MATINTA_DEBT_FLED, true);
                player.setData(ModAttachments.MATINTA_COLLECT_DAY, -1L);
            }
            return Optional.empty();
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) return Optional.empty(); // ela sumiria na hora
        boolean startedToday = collectDay == day;
        boolean morning = time < MORNING_END || (startedToday && time < DUSK);
        boolean overworld = level.dimension() == Level.OVERWORLD;
        if (!shouldCollect(day, debtDay, fled, morning, overworld, false)) return Optional.empty();
        discardStrayCollectors(player);
        if (!shouldCollect(day, debtDay, fled, morning, overworld, collectorPresent(player))) return Optional.empty();
        return startCollection(player, clockTime);
    }

    /**
     * Descarta as velhas cobrando este devedor que estão em outro nível ou a mais de {@link #COLLECT_LEASH} blocos dele
     * (paradas porque o chunk ficou fora da distância de simulação). A que está lutando nunca é descartada aqui.
     */
    public static void discardStrayCollectors(ServerPlayer player) {
        UUID id = player.getUUID();
        double leash2 = (double) COLLECT_LEASH * COLLECT_LEASH;
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            for (MatintaEntity m : level.getEntities(ModEntities.MATINTA.get(), m -> m.isAlive()
                    && m.getState() == MatintaState.COLLECTING && m.getDebtor().filter(id::equals).isPresent())) {
                if (m.level() != player.level() || m.distanceToSqr(player) > leash2) m.discard();
            }
        }
    }

    /** Já há uma Matinta cobrando ou lutando com este devedor (em qualquer nível). */
    public static boolean collectorPresent(ServerPlayer player) {
        UUID id = player.getUUID();
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            if (!level.getEntities(ModEntities.MATINTA.get(), m -> m.isAlive() && m.getDebtor().filter(id::equals).isPresent()
                    && (m.getState() == MatintaState.COLLECTING || m.getState() == MatintaState.FIGHTING)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** A velha aparece a 6–10 blocos do devedor, cobrando; vazio se não há chão por perto (tenta de novo depois). */
    public static Optional<MatintaEntity> startCollection(ServerPlayer player) {
        return startCollection(player, player.level().getOverworldClockTime());
    }

    /** {@link #startCollection(ServerPlayer)} com a hora de fora: ela anoitece no primeiro anoitecer depois dela. */
    public static Optional<MatintaEntity> startCollection(ServerPlayer player, long clockTime) {
        ServerLevel level = player.level();
        Optional<BlockPos> spot = findCollectSpot(level, player.position(), player.getRandom());
        if (spot.isEmpty()) return Optional.empty();
        Optional<MatintaEntity> crone = spawnCrone(player, spot.get());
        if (crone.isEmpty()) return crone;
        crone.get().setDuskAt(duskAfter(clockTime));
        player.setData(ModAttachments.MATINTA_COLLECT_DAY, Math.floorDiv(clockTime, 24000L));
        return crone;
    }

    /** A velha surge em {@code pos}, virada para o devedor e cobrando dele. */
    private static Optional<MatintaEntity> spawnCrone(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.level();
        MatintaEntity crone = ModEntities.MATINTA.get().create(level, EntitySpawnReason.EVENT);
        if (crone == null) return Optional.empty();
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        float yaw = (float) (Mth.atan2(player.getZ() - z, player.getX() - x) * Mth.RAD_TO_DEG) - 90f;
        crone.snapTo(x, y, z, yaw, 0);
        crone.setYHeadRot(yaw);
        crone.setYBodyRot(yaw);
        crone.setState(MatintaState.COLLECTING);
        crone.setDebtor(player.getUUID());
        level.addFreshEntity(crone);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 1, z, 12, 0.3, 0.6, 0.3, 0.02);
        return Optional.of(crone);
    }

    // ---- a bruxa que volta ----

    /**
     * Quem fugiu com a dívida reencontra a bruxa: de noite, no Mundo Superior, se ela ainda não está por perto dele.
     * Pura.
     */
    public static boolean shouldHaunt(boolean fled, boolean night, boolean overworld, boolean matintaNearby) {
        return fled && night && overworld && !matintaNearby;
    }

    /**
     * A bruxa volta para o devedor que fugiu (da cobrança ou da luta): surge a 6–10 blocos dele já lutando. Na noite em
     * que ela desistiu de uma luta não volta de novo: só na seguinte. Vazio se não é o caso ou não há chão por perto.
     */
    public static Optional<MatintaEntity> hauntNow(ServerPlayer player, long clockTime) {
        if (!hasDebt(player) || !player.isAlive() || !player.gameMode().isSurvival()) return Optional.empty();
        ServerLevel level = player.level();
        boolean fled = player.getData(ModAttachments.MATINTA_DEBT_FLED);
        boolean night = isNight(clockTime) && player.getData(ModAttachments.MATINTA_HAUNT_DAY) != Math.floorDiv(clockTime, 24000L);
        boolean overworld = level.dimension() == Level.OVERWORLD;
        if (!shouldHaunt(fled, night, overworld, false) || level.getDifficulty() == Difficulty.PEACEFUL) return Optional.empty();
        discardStrayCollectors(player);
        if (!shouldHaunt(fled, night, overworld, collectorPresent(player))) return Optional.empty();
        Optional<BlockPos> spot = findCollectSpot(level, player.position(), player.getRandom());
        if (spot.isEmpty()) return Optional.empty();
        Optional<MatintaEntity> witch = spawnCrone(player, spot.get());
        witch.ifPresent(w -> w.startFight(player));
        return witch;
    }

    /** Jogadores (e os falsos dos testes) deste nível a até {@code radius} blocos do ponto. */
    public static List<ServerPlayer> playersNear(ServerLevel level, Vec3 pos, double radius) {
        List<ServerPlayer> out = new ArrayList<>();
        double r2 = radius * radius;
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(pos) <= r2) out.add(p);
        for (ServerPlayer p : new ArrayList<>(EXTRA_PLAYERS)) {
            if (!p.isRemoved() && p.level() == level && p.distanceToSqr(pos) <= r2 && !out.contains(p)) out.add(p);
        }
        return out;
    }

    /** O primeiro anoitecer (12000) a partir da hora dada: o de hoje, ou o de amanhã se já passou. */
    public static long duskAfter(long clockTime) {
        long day = Math.floorDiv(clockTime, 24000L);
        return Math.floorMod(clockTime, 24000L) < DUSK ? day * 24000L + DUSK : (day + 1) * 24000L + DUSK;
    }

    /** Lugar onde um jogador fica de pé (fora d'água) a 6–10 blocos de {@code around}, até 4 acima ou abaixo. */
    public static Optional<BlockPos> findCollectSpot(ServerLevel level, Vec3 around, RandomSource rng) {
        List<BlockPos> found = new ArrayList<>();
        BlockPos c = BlockPos.containing(around);
        double min2 = (double) COLLECT_MIN * COLLECT_MIN, max2 = (double) COLLECT_MAX * COLLECT_MAX;
        for (int dx = -COLLECT_MAX; dx <= COLLECT_MAX; dx++) {
            for (int dz = -COLLECT_MAX; dz <= COLLECT_MAX; dz++) {
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
                for (int dy = COLLECT_DY; dy >= -COLLECT_DY; dy--) {
                    BlockPos pos = new BlockPos(x, c.getY() + dy, z);
                    double d2 = around.distanceToSqr(x + 0.5, pos.getY(), z + 0.5);
                    if (d2 < min2 || d2 > max2) continue;
                    if (canStand(level, pos) && level.getFluidState(pos).isEmpty()) {
                        found.add(pos);
                        break; // o chão mais alto da coluna
                    }
                }
            }
        }
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(rng.nextInt(found.size())));
    }

    /**
     * Pagar: quem clicou (o devedor ou qualquer outro) entrega 1 Fumo de Corda e ganha 1 Pena da Matinta (no inventário
     * ou aos pés); a dívida do devedor acaba, o encontro termina e ela vai embora como pássaro. Se o devedor não está
     * no jogo (ela some no tick seguinte), nada acontece: o fumo não é gasto sem quitar a dívida.
     */
    public static void pay(ServerPlayer payer, MatintaEntity crone) {
        if (!payer.getMainHandItem().is(ModItems.ROPE_TOBACCO.get())) return;
        Optional<ServerPlayer> debtor = crone.getDebtor()
                .flatMap(id -> id.equals(payer.getUUID()) ? Optional.of(payer) : findPlayer(payer.level().getServer(), id));
        if (debtor.isEmpty() || crone.getState() != MatintaState.COLLECTING) return;
        if (!payer.hasInfiniteMaterials()) payer.getMainHandItem().shrink(1);
        ItemStack feather = new ItemStack(ModItems.MATINTA_FEATHER.get());
        payer.getInventory().add(feather); // tira do stack o que coube
        if (!feather.isEmpty()) payer.spawnAtLocation(payer.level(), feather);
        ServerPlayer d = debtor.get();
        d.setData(ModAttachments.MATINTA_DEBT_DAY, -1L);
        d.setData(ModAttachments.MATINTA_DEBT_FLED, false);
        d.setData(ModAttachments.MATINTA_COLLECT_DAY, -1L);
        endEncounter(d);
        crone.leave();
    }

    /** O jogador com esse UUID no servidor (ou entre os jogadores falsos dos testes); vazio se não está no jogo. */
    public static Optional<ServerPlayer> findPlayer(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return Optional.of(p);
        for (ServerPlayer e : new ArrayList<>(EXTRA_PLAYERS)) if (!e.isRemoved() && e.getUUID().equals(id)) return Optional.of(e);
        return Optional.empty();
    }

    /** O encontro deste jogador terminou hoje: começa a folga. */
    public static void endEncounter(ServerPlayer player) {
        player.setData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY, today(player.level()));
    }

    /**
     * Poleiro (o bloco em que o pássaro pousa, por cima) a 8–16 blocos de {@code around}, com céu aberto acima e com o
     * topo no máximo 3 blocos acima de um chão caminhável vizinho, para ser clicado de lá. Prefere poleiros acima do
     * chão (cerca, muro, folhas, tora); se não houver, o próprio chão.
     */
    public static Optional<BlockPos> findPerch(ServerLevel level, BlockPos around, RandomSource rng) {
        List<BlockPos> raised = new ArrayList<>(), ground = new ArrayList<>();
        Vec3 from = Vec3.atBottomCenterOf(around);
        double min2 = (double) PERCH_MIN * PERCH_MIN, max2 = (double) PERCH_MAX * PERCH_MAX;
        for (int dx = -PERCH_MAX; dx <= PERCH_MAX; dx++) {
            for (int dz = -PERCH_MAX; dz <= PERCH_MAX; dz++) {
                if (dx * dx + dz * dz > max2) continue;
                int x = around.getX() + dx, z = around.getZ() + dz;
                if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
                // o bloco mais alto que segura movimento: tudo acima dele é céu aberto
                BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
                if (top.getY() < level.getMinY()) continue;
                BlockState state = level.getBlockState(top);
                if (!state.getFluidState().isEmpty()) continue;
                double birdY = topOf(level, top);
                if (Double.isNaN(birdY)) continue;
                double d2 = from.distanceToSqr(x + 0.5, birdY, z + 0.5);
                if (d2 < min2 || d2 > max2) continue;
                double rise = riseOverFloor(level, top, birdY);
                if (Double.isNaN(rise)) continue;
                if (rise > 0 && isRaisedPerch(state)) raised.add(top);
                else if (state.isFaceSturdy(level, top, Direction.UP)) ground.add(top);
            }
        }
        List<BlockPos> pick = raised.isEmpty() ? ground : raised;
        return pick.isEmpty() ? Optional.empty() : Optional.of(pick.get(rng.nextInt(pick.size())));
    }

    static boolean isRaisedPerch(BlockState state) {
        return state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS);
    }

    /** Altura do topo de colisão do bloco (onde o pássaro fica); NaN se não tem colisão. */
    static double topOf(Level level, BlockPos pos) {
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.isEmpty() ? Double.NaN : pos.getY() + shape.max(Direction.Axis.Y);
    }

    /**
     * Quanto o topo do poleiro está acima do chão caminhável mais alto nas colunas vizinhas, entre 0 e 3 blocos;
     * NaN se nenhum vizinho tem chão nessa faixa (alto demais para clicar, ou sem onde pisar).
     */
    static double riseOverFloor(Level level, BlockPos perch, double birdY) {
        double best = Double.NaN;
        int fromY = Mth.floor(birdY), toY = Mth.floor(birdY - MAX_PERCH_RISE);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos column = perch.relative(d);
            for (int y = fromY; y >= toY; y--) {
                BlockPos stand = column.atY(y);
                if (!canStand(level, stand)) continue;
                double rise = birdY - y;
                if (rise >= 0 && rise <= MAX_PERCH_RISE && (Double.isNaN(best) || rise < best)) best = rise;
                break;
            }
        }
        return best;
    }

    /** Um jogador fica de pé em {@code pos}: chão firme embaixo e dois blocos sem colisão. */
    static boolean canStand(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
    }

    // ---- sono ----

    /** Matinta pousada (assobiando) a até 32 blocos da cama. */
    public static Optional<MatintaEntity> sleepBlocker(ServerLevel level, BlockPos bed) {
        Vec3 c = Vec3.atCenterOf(bed);
        double r2 = (double) SLEEP_BLOCK_RADIUS * SLEEP_BLOCK_RADIUS;
        return level.getEntitiesOfClass(MatintaEntity.class, new AABB(bed).inflate(SLEEP_BLOCK_RADIUS),
                m -> m.getState() == MatintaState.PERCHED && m.distanceToSqr(c) <= r2).stream().findFirst();
    }

    @SubscribeEvent
    static void onCanSleep(CanPlayerSleepEvent event) {
        // a cama já recusou por outro motivo (o "monstros por perto" pode ser o próprio pássaro: aí vale o assobio)
        if (event.getProblem() != null && event.getProblem() != Player.BedSleepingProblem.NOT_SAFE) return;
        ServerPlayer p = event.getEntity();
        sleepBlocker(p.level(), event.getPos()).ifPresent(bird -> {
            event.setProblem(new Player.BedSleepingProblem(Component.translatable(MSG_CANNOT_SLEEP)));
            if (bird.markHinted(p.getUUID())) p.sendSystemMessage(Component.translatable(MSG_HINT));
        });
    }

    /** Quem já estava deitado quando ela chegou acorda. */
    @SubscribeEvent
    static void onContinueSleeping(CanContinueSleepingEvent event) {
        if (!event.mayContinueSleeping() || !(event.getEntity() instanceof ServerPlayer p)) return;
        Optional<BlockPos> bed = p.getSleepingPos();
        if (bed.isPresent() && sleepBlocker(p.level(), bed.get()).isPresent()) {
            event.setContinueSleeping(false);
            p.sendOverlayMessage(Component.translatable(MSG_CANNOT_SLEEP));
        }
    }
}
