package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModBlockEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Caldeirão da Cuca, no centro do covil: é ele que guarda o estado da luta. Inquebrável, não se pega. */
public class CucaCauldronBlock extends BaseEntityBlock {
    public CucaCauldronBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CucaCauldronBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.CUCA_CAULDRON.get(), CucaCauldronBlockEntity::serverTick);
    }

    /** O Coração dos Quatro acorda a dona do covil (e é consumido); qualquer outra coisa não faz nada. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.HEART_OF_THE_FOUR.get())) return InteractionResult.PASS;
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof CucaCauldronBlockEntity be)) return InteractionResult.SUCCESS;
        if (be.awaken(serverPlayer)) {
            stack.consume(1, player);
            serverPlayer.sendOverlayMessage(Component.translatable("message.terrabrasilis.cuca.awakened"));
        } else {
            serverPlayer.sendOverlayMessage(Component.translatable(be.getState() == CucaState.DEFEATED
                    ? "message.terrabrasilis.cuca.gone" : "message.terrabrasilis.cuca.wont_wake"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
