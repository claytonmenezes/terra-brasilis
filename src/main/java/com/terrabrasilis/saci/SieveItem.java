package com.terrabrasilis.saci;

import com.terrabrasilis.turmalina.Panning;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * Peneira: na mão direita é arremessável como bola de neve (consome 1, exceto no criativo); na mão esquerda (slot do
 * escudo), com cascalho na direita e pés na água, garimpa — e na esquerda nunca é arremessada.
 */
public class SieveItem extends Item {
    public SieveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // garimpo: peneira na mão esquerda, cascalho na direita, de pés na água → segura e chacoalha
        if (hand == InteractionHand.OFF_HAND) {
            if (!Panning.canPan(player)) return InteractionResult.PASS;
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL,
                0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (level instanceof ServerLevel server) {
            Projectile.spawnProjectileFromRotation(SieveProjectile::new, server, stack, player, 0.0f, 1.5f, 1.0f);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    /** Chacoalhando: a cada 2 s um cascalho da mão direita é lavado; sem cascalho ou fora d'água, para. */
    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof ServerPlayer player)) return;
        if (!Panning.canPan(player)) {
            player.stopUsingItem();
            return;
        }
        int used = getUseDuration(stack, entity) - remainingUseDuration;
        Panning.shakeEffects(player, used);
        if (used > 0 && used % Panning.PAN_TICKS == 0) {
            Panning.panOnce(player, server.getBiome(player.blockPosition()).is(BiomeTags.IS_RIVER), server.getRandom());
        }
    }
}
