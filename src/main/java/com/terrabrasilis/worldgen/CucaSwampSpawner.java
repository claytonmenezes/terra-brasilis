package com.terrabrasilis.worldgen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * O Pântano da Cuca é perigoso também de dia: de tempos em tempos um monstro que não queima no sol surge perto de quem
 * anda por ele. De noite o spawn normal do bioma (mais pesado que o do pântano comum) já dá conta.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class CucaSwampSpawner {
    public static final int CHECK_INTERVAL = 200;
    public static final float CHANCE = 0.35f;
    public static final int MIN_DIST = 14, MAX_DIST = 28;
    /** Com este tanto de monstros em volta do jogador, não surge mais nenhum. */
    public static final int NEARBY_CAP = 8;
    public static final int CAP_RADIUS = 40;
    private static final int TRIES = 12;

    private CucaSwampSpawner() {}

    /** Só monstros que aguentam o sol. */
    public static List<EntityType<? extends Mob>> dayMonsters() {
        return List.of(EntityTypes.WITCH, EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER, EntityTypes.SLIME, EntityTypes.CREEPER);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % CHECK_INTERVAL != 0) return;
        ServerLevel level = p.level();
        if (level.dimension() != Level.OVERWORLD) return;
        trySpawn(p, level.getBiome(p.blockPosition()).is(ModTags.Biomes.IS_CUCA_SWAMP), level.isBrightOutside(), level.getRandom(), false);
    }

    /** Uma tentativa: no pântano, de dia, fora do Pacífico, jogador em sobrevivência, sorte e teto de monstros. */
    public static @Nullable Mob trySpawn(ServerPlayer player, boolean inCucaSwamp, boolean day, RandomSource rng, boolean ignoreChance) {
        ServerLevel level = player.level();
        if (!inCucaSwamp || !day || level.getDifficulty() == Difficulty.PEACEFUL) return null;
        if (player.isCreative() || player.isSpectator()) return null;
        if (!ignoreChance && rng.nextFloat() >= CHANCE) return null;
        if (level.getEntitiesOfClass(Monster.class, new AABB(player.blockPosition()).inflate(CAP_RADIUS)).size() >= NEARBY_CAP) return null;
        for (int i = 0; i < TRIES; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            int dist = MIN_DIST + rng.nextInt(MAX_DIST - MIN_DIST + 1);
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.getFluidState(pos.below()).isEmpty() || !level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) continue;
            List<EntityType<? extends Mob>> types = dayMonsters();
            Mob mob = types.get(rng.nextInt(types.size())).create(level, EntitySpawnReason.EVENT);
            if (mob == null) continue;
            mob.snapTo(x + 0.5, pos.getY(), z + 0.5, rng.nextFloat() * 360f, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
            level.addFreshEntity(mob);
            return mob;
        }
        return null;
    }
}
