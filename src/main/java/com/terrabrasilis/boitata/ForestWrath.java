package com.terrabrasilis.boitata;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Ira da mata: contador escondido por jogador que sobe com agressões à floresta (derrubar tronco, pôr fogo perto
 * de tronco/folha) e desce sozinho com o tempo. Acima do limite, à noite numa floresta, o Boitatá surge.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class ForestWrath {
    public static final int LOG_BREAK = 1;
    public static final int FIRE = 15;
    public static final int THRESHOLD = 60;
    /** Decai 1 ponto por minuto. */
    public static final long DECAY_INTERVAL = 1200;
    /** Calma depois de o Boitatá surgir: 2 dias de jogo. */
    public static final long CALM_TICKS = 48000;
    /** De quanto em quanto tempo o jogo verifica se o Boitatá deve surgir. */
    public static final int SUMMON_CHECK_INTERVAL = 100;
    /** Não chama outro Boitatá se já houver um neste raio. */
    public static final double SUMMON_CLEAR_RADIUS = 64.0;

    private ForestWrath() {}

    public static int get(Player player) {
        return player.getData(ModAttachments.FOREST_WRATH);
    }

    /** Soma ira (sobrevivência/aventura e fora da calma); ao cruzar o limite, avisa o jogador. */
    public static void add(ServerPlayer player, int amount) {
        if (player.isCreative() || player.isSpectator()) return;
        if (player.level().getGameTime() < player.getData(ModAttachments.WRATH_CALM_UNTIL)) return;
        int before = get(player);
        int after = before + amount;
        player.setData(ModAttachments.FOREST_WRATH, after);
        if (before <= THRESHOLD && after > THRESHOLD) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 1.0f, 0.5f);
            player.sendSystemMessage(Component.translatable("message.terrabrasilis.forest_wrath"), true);
        }
    }

    public static boolean isForest(Level level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        return biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE) || biome.is(BiomeTags.IS_TAIGA);
    }

    public static void onLogBroken(ServerPlayer player, BlockPos pos, boolean inForest) {
        if (inForest) add(player, LOG_BREAK);
    }

    /** Fogo colocado em {@code pos}: só conta se encostar em tronco ou folha. */
    public static void onFirePlaced(ServerPlayer player, BlockPos pos, boolean inForest) {
        if (!inForest) return;
        for (Direction d : Direction.values()) {
            BlockState n = player.level().getBlockState(pos.relative(d));
            if (n.is(BlockTags.LOGS) || n.is(BlockTags.LEAVES)) {
                add(player, FIRE);
                return;
            }
        }
    }

    /** Decaimento: −1 a cada {@link #DECAY_INTERVAL} de game time, nunca abaixo de 0. */
    public static void tickDecay(ServerPlayer player, long now) {
        long decayAt = player.getData(ModAttachments.WRATH_DECAY_AT);
        if (decayAt == 0) {
            player.setData(ModAttachments.WRATH_DECAY_AT, now + DECAY_INTERVAL);
            return;
        }
        if (now < decayAt) return;
        long steps = 1 + (now - decayAt) / DECAY_INTERVAL;
        player.setData(ModAttachments.FOREST_WRATH, (int) Math.max(0, get(player) - steps));
        player.setData(ModAttachments.WRATH_DECAY_AT, decayAt + steps * DECAY_INTERVAL);
    }

    /**
     * Chama o Boitatá se a ira passou do limite, é noite, o jogador está numa floresta, não há calma e não há outro
     * Boitatá num raio de 64. Ele surge em chão válido a 20–30 blocos e mira no jogador; a ira zera e começam 2 dias de calma.
     */
    public static @Nullable BoitataEntity trySummon(ServerPlayer player, boolean inForest, boolean isNight) {
        if (get(player) <= THRESHOLD || !isNight || !inForest) return null;
        ServerLevel level = player.level();
        if (level.getGameTime() < player.getData(ModAttachments.WRATH_CALM_UNTIL)) return null;
        if (!level.getEntitiesOfClass(BoitataEntity.class, player.getBoundingBox().inflate(SUMMON_CLEAR_RADIUS)).isEmpty()) return null;

        BlockPos spot = null;
        for (int i = 0; i < 12 && spot == null; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            double dist = 20 + player.getRandom().nextInt(11);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())
                    && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                spot = pos;
            } else if (i == 11) {
                spot = new BlockPos(x, player.getBlockY(), z); // sem chão bom: na altura do jogador
            }
        }
        BoitataEntity boitata = ModEntities.BOITATA.get().create(level, EntitySpawnReason.EVENT);
        if (boitata == null) return null;
        boitata.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getRandom().nextFloat() * 360f, 0f);
        boitata.setTarget(player);
        level.addFreshEntity(boitata);
        player.setData(ModAttachments.FOREST_WRATH, 0);
        player.setData(ModAttachments.WRATH_CALM_UNTIL, level.getGameTime() + CALM_TICKS);
        return boitata;
    }

    @SubscribeEvent
    static void onBreak(BreakBlockEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && event.getState().is(BlockTags.LOGS)) {
            onLogBroken(player, event.getPos(), isForest(player.level(), event.getPos()));
        }
    }

    @SubscribeEvent
    static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItemStack();
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE) || stack.is(Items.LAVA_BUCKET)) {
            BlockPos firePos = event.getPos().relative(event.getFace());
            onFirePlaced(player, firePos, isForest(player.level(), firePos));
        }
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tickDecay(player, player.level().getGameTime());
            if (player.tickCount % SUMMON_CHECK_INTERVAL == 0) {
                trySummon(player, isForest(player.level(), player.blockPosition()), !player.level().isBrightOutside());
            }
        }
    }
}
