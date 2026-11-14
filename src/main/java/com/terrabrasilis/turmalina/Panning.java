package com.terrabrasilis.turmalina;

import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Garimpo: a Peneira usada num cascalho debaixo d'água, num rio, lava o cascalho e às vezes acha turmalina. */
public final class Panning {
    public static final float TOURMALINE_CHANCE = 0.08f;
    /** Recarga entre garimpos, em ticks. */
    public static final int COOLDOWN = 20;

    private Panning() {}

    /** Garimpa o cascalho em {@code pos}; devolve {@code true} se garimpou (a Peneira não se gasta). */
    public static boolean tryPan(ServerPlayer player, ItemStack sieve, BlockPos pos, boolean inRiver, RandomSource rng) {
        ServerLevel level = player.level();
        if (!inRiver || !sieve.is(ModItems.SIEVE.get())) return false;
        if (!level.getBlockState(pos).is(Blocks.GRAVEL) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
        if (level.getGameTime() < player.getData(ModAttachments.PAN_READY_AT)) return false;
        player.setData(ModAttachments.PAN_READY_AT, level.getGameTime() + COOLDOWN);
        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        ItemStack found = new ItemStack(rng.nextFloat() < TOURMALINE_CHANCE ? ModItems.TOURMALINE.get() : Items.FLINT);
        ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, found);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 1.0f, 0.8f);
        level.sendParticles(ParticleTypes.BUBBLE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0.05);
        return true;
    }
}
