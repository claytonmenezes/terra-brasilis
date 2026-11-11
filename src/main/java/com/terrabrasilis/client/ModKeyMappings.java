package com.terrabrasilis.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.network.DashPayload;
import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

/** Tecla do dash (padrão V). O cliente só pede; o servidor decide. */
public final class ModKeyMappings {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(TerraBrasilis.id("main"));
    public static final KeyMapping DASH = new KeyMapping("key.terrabrasilis.dash", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);

    private ModKeyMappings() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ModKeyMappings::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(ModKeyMappings::onClientTick);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(DASH);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (DASH.consumeClick()) {
            ClientPacketDistributor.sendToServer(DashPayload.INSTANCE);
        }
    }
}
