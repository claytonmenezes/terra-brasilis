package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModTags;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

/**
 * Bússola da Cuca: aponta para o covil mais próximo. O alvo fica no componente do rastreador de magnetita (com
 * {@code tracked = false}, para o jogo não apagá-lo por falta de magnetita), então a agulha usa o modelo de bússola
 * do próprio jogo. Sem covil ao alcance, ou fora do Mundo Superior, o alvo fica vazio e a agulha gira à toa.
 */
public class CucaCompassItem extends Item {
    /** De quanto em quanto tempo (ticks) a bússola na mão procura de novo. */
    public static final int SEARCH_INTERVAL = 600;
    /** Alcance da busca, em células da grade de covis (4 chunks cada): ~9.600 blocos. */
    public static final int SEARCH_RADIUS = 150;

    public CucaCompassItem(Properties properties) {
        super(properties);
    }

    /** O covil mais próximo de {@code from}: o topo do poço do casebre (centro do chunk da estrutura). */
    public static Optional<BlockPos> findLair(ServerLevel level, BlockPos from) {
        if (level.dimension() != Level.OVERWORLD) return Optional.empty();
        BlockPos start = level.findNearestMapStructure(ModTags.Structures.CUCA_LAIR, from, SEARCH_RADIUS, false);
        return start == null ? Optional.empty() : Optional.of(new BlockPos((start.getX() & ~15) + 8, from.getY(), (start.getZ() & ~15) + 8));
    }

    /** Grava (ou apaga) o alvo no item. */
    public static void setTarget(ItemStack stack, ServerLevel level, Optional<BlockPos> lair) {
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(lair.map(pos -> GlobalPos.of(level.dimension(), pos)), false));
    }

    public static Optional<GlobalPos> target(ItemStack stack) {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? Optional.empty() : tracker.target();
    }

    /** Procura o covil a partir de onde o dono está e grava o resultado. */
    public static Optional<BlockPos> refresh(ItemStack stack, ServerLevel level, BlockPos from) {
        Optional<BlockPos> lair = findLair(level, from);
        setTarget(stack, level, lair);
        return lair;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        boolean fresh = !stack.has(DataComponents.LODESTONE_TRACKER);
        boolean inHand = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;
        // recém-feita: procura já; depois, só na mão e de tempos em tempos (a busca varre milhares de blocos)
        if (fresh || (inHand && (level.getGameTime() + owner.getId() * 37L) % SEARCH_INTERVAL == 0)) {
            refresh(stack, level, owner.blockPosition());
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            ItemStack stack = player.getItemInHand(hand);
            Optional<BlockPos> lair = refresh(stack, server, player.blockPosition());
            int blocks = lair.map(pos -> (int) Math.sqrt(pos.distSqr(player.blockPosition().atY(pos.getY())))).orElse(-1);
            serverPlayer.sendOverlayMessage(blocks < 0 ? Component.translatable("item.terrabrasilis.cuca_compass.lost")
                    : Component.translatable("item.terrabrasilis.cuca_compass.found", blocks));
            player.getCooldowns().addCooldown(stack, 40);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
