package com.terrabrasilis.turmalina;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Garimpo: com a Peneira na mão esquerda (slot do escudo) e cascalho na direita, de pés na água, o jogador segura o botão de usar e
 * chacoalha a peneira; a cada 2 s um cascalho é lavado e às vezes sai alguma coisa. Turmalina só em bioma de rio.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class Panning {
    /** Ticks de chacoalhar por cascalho. */
    public static final int PAN_TICKS = 40;

    /** Tabela do garimpo, em pesos de 1000 (nada = o resto). Turmalina só no rio; fora dele o peso vira "nada". */
    private static final int FLINT = 250, IRON = 180, GOLD = 100, SAND = 30, CLAY = 30, TOURMALINE = 50, NIOBIUM = 10;

    private Panning() {}

    /** Peneira na mão esquerda, cascalho na direita e pés na água. */
    public static boolean canPan(Player player) {
        return holdsPanningGear(player) && player.level().getFluidState(player.blockPosition()).is(FluidTags.WATER);
    }

    /** Peneira na mão esquerda e cascalho na direita (aí o cascalho não é colocado no chão). */
    public static boolean holdsPanningGear(Player player) {
        return player.getOffhandItem().is(ModItems.SIEVE.get()) && player.getMainHandItem().is(Items.GRAVEL);
    }

    /** Com a peneira na esquerda, o clique com o cascalho não coloca o bloco: passa para a peneira chacoalhar. */
    @SubscribeEvent
    static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == InteractionHand.MAIN_HAND && holdsPanningGear(event.getEntity())) {
            event.setUseItem(TriState.FALSE);
        }
    }

    /** Sorteia o achado de um cascalho; vazio = só lama. */
    public static ItemStack roll(RandomSource rng, boolean inRiver) {
        int r = rng.nextInt(1000);
        Object[][] table = {{FLINT, Items.FLINT}, {IRON, Items.IRON_NUGGET}, {GOLD, Items.GOLD_NUGGET}, {SAND, Items.SAND},
                {CLAY, Items.CLAY_BALL}, {inRiver ? TOURMALINE : 0, ModItems.TOURMALINE.get()}, {NIOBIUM, ModItems.RAW_NIOBIUM.get()}};
        for (Object[] row : table) {
            int weight = (Integer) row[0];
            if (r < weight) return new ItemStack((Item) row[1]);
            r -= weight;
        }
        return ItemStack.EMPTY;
    }

    /** Lava um cascalho da mão direita e entrega o achado (no inventário, ou no chão se não couber). */
    public static void panOnce(ServerPlayer player, boolean inRiver, RandomSource rng) {
        ItemStack gravel = player.getMainHandItem();
        if (!gravel.is(Items.GRAVEL)) return;
        gravel.consume(1, player);
        ItemStack found = roll(rng, inRiver);
        ServerLevel level = player.level();
        if (!found.isEmpty()) {
            if (!player.getInventory().add(found)) player.spawnAtLocation(level, found);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4f, 1.6f);
        }
    }

    /** Efeito do chacoalhar: som de cascalho e respingos na frente do jogador. */
    public static void shakeEffects(ServerPlayer player, int ticksUsed) {
        if (ticksUsed % 8 != 0) return;
        ServerLevel level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GRAVEL_HIT, SoundSource.PLAYERS, 0.5f,
                0.8f + level.getRandom().nextFloat() * 0.4f);
        var look = player.getLookAngle();
        double x = player.getX() + look.x * 0.6, y = player.getEyeY() - 0.5, z = player.getZ() + look.z * 0.6;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()), x, y, z, 4, 0.15, 0.05, 0.15, 0.02);
        level.sendParticles(ParticleTypes.SPLASH, x, y, z, 6, 0.2, 0.05, 0.2, 0.05);
    }
}
