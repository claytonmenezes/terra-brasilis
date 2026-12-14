package com.terrabrasilis.cuca;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** O fim da luta: Escamas e a Cabeça em cima do caldeirão, a conquista para quem lutou e o anúncio para todos. */
public final class CucaVictory {
    public static final Identifier ADVANCEMENT = TerraBrasilis.id("cuca_defeated");
    public static final int MIN_SCALES = 6;
    public static final int MAX_SCALES = 8;

    private CucaVictory() {}

    /** Quem recebe a vitória: quem estava no salão quando ela caiu e quem começou a luta e ainda está no servidor. */
    public static List<ServerPlayer> victors(ServerLevel level, CucaCauldronBlockEntity cauldron) {
        List<ServerPlayer> victors = new ArrayList<>(cauldron.fighters(level));
        for (var id : cauldron.participants()) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
            if (p != null && !victors.contains(p)) victors.add(p);
        }
        return victors;
    }

    public static void celebrate(ServerLevel level, CucaCauldronBlockEntity cauldron, Collection<ServerPlayer> victors) {
        BlockPos top = cauldron.getBlockPos().above();
        int scales = MIN_SCALES + level.getRandom().nextInt(MAX_SCALES - MIN_SCALES + 1);
        for (int i = 0; i < scales; i++) drop(level, top, new ItemStack(ModItems.CUCA_SCALE.get()));
        drop(level, top, new ItemStack(ModItems.CUCA_HEAD.get()));
        level.playSound(null, top, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 2f, 1f);
        if (victors.isEmpty()) return;
        for (ServerPlayer p : victors) award(p);
        level.getServer().getPlayerList().broadcastSystemMessage(announcement(victors), false);
    }

    /** As recompensas não somem no chão (e a Escama não queima). */
    private static void drop(ServerLevel level, BlockPos top, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, top.getX() + 0.5, top.getY() + 0.2, top.getZ() + 0.5, stack);
        item.setDeltaMovement((level.getRandom().nextDouble() - 0.5) * 0.3, 0.35, (level.getRandom().nextDouble() - 0.5) * 0.3);
        item.setUnlimitedLifetime();
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
    }

    public static boolean award(ServerPlayer player) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(ADVANCEMENT);
        if (holder == null) return false;
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        for (String criterion : List.copyOf((Collection<String>) progress.getRemainingCriteria())) player.getAdvancements().award(holder, criterion);
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static boolean hasWon(ServerPlayer player) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(ADVANCEMENT);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static Component announcement(Collection<ServerPlayer> victors) {
        return Component.translatable("message.terrabrasilis.cuca.defeated",
                ComponentUtils.formatList(victors, Component.literal(", "), ServerPlayer::getDisplayName));
    }
}
