package com.terrabrasilis;

import com.mojang.logging.LogUtils;
import com.terrabrasilis.gametest.ModGameTests;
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
        ModGameTests.register(modBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
