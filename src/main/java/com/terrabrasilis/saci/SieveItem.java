package com.terrabrasilis.saci;

import com.terrabrasilis.turmalina.Panning;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Peneira: arremessável como bola de neve (consome 1, exceto no criativo); usada num cascalho submerso de rio, garimpa. */
public class SieveItem extends Item {
    public SieveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL,
                0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (level instanceof ServerLevel server) {
            Projectile.spawnProjectileFromRotation(SieveProjectile::new, server, stack, player, 0.0f, 1.5f, 1.0f);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    /** Garimpo: num cascalho debaixo d'água, num rio. Em qualquer outro bloco, PASS deixa o arremesso acontecer. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        boolean inRiver = level.getBiome(pos).is(BiomeTags.IS_RIVER);
        return Panning.tryPan(player, context.getItemInHand(), pos, inRiver, level.getRandom())
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
