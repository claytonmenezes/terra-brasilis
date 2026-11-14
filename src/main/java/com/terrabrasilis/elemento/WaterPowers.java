package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** Poderes do elemento água (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class WaterPowers {
    /** Encharcar: Lentidão I por 3 s. */
    public static final int SLOW_TICKS = 60;
    /** Arma de água contra criatura de fogo: +50% de dano. */
    public static final float FIRE_CREATURE_BONUS = 1.5f;

    private WaterPowers() {}

    /** Espada, machado e Facão de água: +50% de dano em criaturas de fogo. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isWaterWeapon(attacker.getMainHandItem())
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.FIRE_CREATURES)) {
            event.setAmount(event.getAmount() * FIRE_CREATURE_BONUS);
        }
    }

    /** Encharcar: apaga o fogo do alvo e dá Lentidão I. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof Player attacker) || !isWaterWeapon(attacker.getMainHandItem())) return;
        LivingEntity target = event.getEntity();
        target.clearFire();
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), attacker);
    }

    /** Mineiro das águas: desfaz as penalidades de minerar com a cabeça na água e sem pé no chão. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!isWaterTool(player.getMainHandItem())) return;
        float speed = event.getNewSpeed();
        if (player.isEyeInFluid(FluidTags.WATER)) {
            double submerged = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
            if (submerged > 0 && submerged < 1) speed /= (float) submerged;
        }
        if (!player.onGround()) speed *= 5.0f;
        event.setNewSpeed(speed);
    }

    /** Mineiro das águas: a lava encostada no bloco quebrado esfria. */
    @SubscribeEvent
    public static void onBlockBroken(BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level && isWaterTool(event.getPlayer().getMainHandItem())) {
            coolLava(level, event.getPos());
        }
    }

    /** Nas 6 faces do bloco quebrado: lava parada → obsidiana, lava corrente → pedregulho. */
    public static void coolLava(ServerLevel level, BlockPos broken) {
        for (Direction d : Direction.values()) {
            BlockPos pos = broken.relative(d);
            FluidState fluid = level.getFluidState(pos);
            if (!fluid.is(FluidTags.LAVA) || !level.getBlockState(pos).is(Blocks.LAVA)) continue;
            level.setBlockAndUpdate(pos, fluid.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 2.6f + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8f);
        }
    }

    public static boolean isWaterTool(ItemStack stack) {
        return Elements.is(stack, Element.WATER) && (stack.is(ModItems.NIOBIUM_STEEL_PICKAXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_SHOVEL.get()) || stack.is(ModItems.NIOBIUM_STEEL_AXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_HOE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }

    public static boolean isWaterWeapon(ItemStack stack) {
        return Elements.is(stack, Element.WATER) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
