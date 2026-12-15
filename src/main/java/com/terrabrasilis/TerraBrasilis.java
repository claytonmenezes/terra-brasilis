package com.terrabrasilis;

import com.mojang.logging.LogUtils;
import com.terrabrasilis.gametest.ModGameTests;
import com.terrabrasilis.network.ModNetwork;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModCreativeTabs;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModBlockEntities;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModSounds;
import com.terrabrasilis.registry.ModFeatures;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModLootModifiers;
import com.terrabrasilis.registry.ModRecipes;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(TerraBrasilis.MOD_ID)
public class TerraBrasilis {
    public static final String MOD_ID = "terrabrasilis";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TerraBrasilis(IEventBus modBus, ModContainer container) {
        ModBlocks.register(modBus);
        ModDataComponents.register(modBus);
        ModItems.register(modBus);
        ModRecipes.register(modBus);
        ModFeatures.register(modBus);
        ModLootModifiers.register(modBus);
        ModEntities.register(modBus);
        ModSounds.register(modBus);
        ModEffects.register(modBus);
        com.terrabrasilis.registry.ModStructures.register(modBus);
        com.terrabrasilis.registry.ModParticles.register(modBus);
        ModBlockEntities.register(modBus);
        com.terrabrasilis.registry.ModMenus.register(modBus);
        ModAttachments.register(modBus);
        ModNetwork.register(modBus);
        ModCreativeTabs.register(modBus);
        ModGameTests.register(modBus);
        // o Pântano da Cuca entra no Mundo Superior por uma região do TerraBlender
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(com.terrabrasilis.worldgen.CucaSwampRegion::register));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
