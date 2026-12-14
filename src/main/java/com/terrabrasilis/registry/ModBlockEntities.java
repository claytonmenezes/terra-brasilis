package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.curupira.CurupiraRootBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Block entities do mod. */
public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CurupiraRootBlockEntity>> CURUPIRA_ROOT = TYPES.register(
            "curupira_root", () -> new BlockEntityType<>(CurupiraRootBlockEntity::new, ModBlocks.CURUPIRA_ROOT.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.terrabrasilis.cuca.CucaCauldronBlockEntity>> CUCA_CAULDRON = TYPES.register(
            "cuca_cauldron", () -> new BlockEntityType<>(com.terrabrasilis.cuca.CucaCauldronBlockEntity::new, ModBlocks.CUCA_CAULDRON.get()));

    private ModBlockEntities() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
}
