package com.terrabrasilis;

import com.geckolib.renderer.GeoEntityRenderer;
import com.terrabrasilis.client.ModKeyMappings;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = TerraBrasilis.MOD_ID, dist = Dist.CLIENT)
public class TerraBrasilisClient {
    public TerraBrasilisClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(TerraBrasilisClient::onRegisterRenderers);
        ModKeyMappings.register(modBus);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SACI.get(), ctx -> new GeoEntityRenderer<>(ctx, ModEntities.SACI.get()));
        event.registerEntityRenderer(ModEntities.SIEVE.get(), ThrownItemRenderer::new);
    }
}
