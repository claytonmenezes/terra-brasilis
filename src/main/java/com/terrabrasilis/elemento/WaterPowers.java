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
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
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

    /** Armadura: +25% de nado por peça. */
    public static final double SWIM_PER_PIECE = 0.25;
    /** Armadura: +1 de bônus de oxigênio por peça (o fôlego dura (1 + n) vezes: +15 s por peça). */
    public static final double OXYGEN_PER_PIECE = 1.0;
    /** Visão noturna do set completo debaixo d'água (renovada a cada segundo). */
    public static final int NIGHT_VISION_TICKS = 260;

    private WaterPowers() {}

    /** Peça de armadura de água: nado e fôlego no slot dela. */
    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!Elements.is(stack, Element.WATER)) return;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return;
        String slot = equippable.slot().getName();
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(equippable.slot());
        event.addModifier(NeoForgeMod.SWIM_SPEED, new AttributeModifier(TerraBrasilis.id("water_swim_" + slot), SWIM_PER_PIECE,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE), group);
        event.addModifier(Attributes.OXYGEN_BONUS, new AttributeModifier(TerraBrasilis.id("water_oxygen_" + slot), OXYGEN_PER_PIECE,
                AttributeModifier.Operation.ADD_VALUE), group);
    }

    /** Set completo de água: não se afoga. */
    @SubscribeEvent
    public static void onDrown(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.DROWN) && hasFullWaterSet(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity().tickCount % 20 == 0) tickArmor(event.getEntity());
    }

    /** Set completo com a cabeça na água: visão noturna (sem ícone). */
    public static void tickArmor(LivingEntity entity) {
        if (hasFullWaterSet(entity) && entity.isEyeInFluid(FluidTags.WATER)) {
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, true, false, false));
        }
    }

    public static boolean hasFullWaterSet(LivingEntity entity) {
        return Elements.countWorn(entity, Element.WATER) >= 4;
    }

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
