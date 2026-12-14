package com.terrabrasilis;

import com.geckolib.renderer.GeoEntityRenderer;
import com.terrabrasilis.client.BoitataRenderer;
import com.terrabrasilis.client.IaraCharmHud;
import com.terrabrasilis.client.IaraRenderer;
import com.terrabrasilis.client.ModKeyMappings;
import com.terrabrasilis.client.SaciHatCurioRenderer;
import com.terrabrasilis.client.SaciRenderer;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@Mod(value = TerraBrasilis.MOD_ID, dist = Dist.CLIENT)
public class TerraBrasilisClient {
    public TerraBrasilisClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(TerraBrasilisClient::onRegisterRenderers);
        modBus.addListener(TerraBrasilisClient::onClientSetup);
        modBus.addListener(IaraCharmHud::register);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) ->
                e.register(com.terrabrasilis.registry.ModMenus.FOUR_FORGE.get(), com.terrabrasilis.client.FourForgeScreen::new));
        modBus.addListener(com.terrabrasilis.client.CurupiraWrathHud::register);
        ModKeyMappings.register(modBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.terrabrasilis.client.SmithingArmorPreview::onScreenRender);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.terrabrasilis.client.IaraGrabCamera::onClientTick);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // gorro do Saci desenhado na cabeça quando equipado no slot Curios
        ICurioRenderer.register(ModItems.SACI_HAT.get(), SaciHatCurioRenderer::new);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // modelo em proporção de jogador (30 px de altura) desenhado a 75% → cabe na caixa de 1,4 bloco
        event.registerEntityRenderer(ModEntities.SACI.get(), SaciRenderer::new);
        event.registerEntityRenderer(ModEntities.SIEVE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BOITATA.get(), BoitataRenderer::new);
        event.registerEntityRenderer(ModEntities.IARA.get(), IaraRenderer::new);
        event.registerEntityRenderer(ModEntities.CURUPIRA.get(), com.terrabrasilis.client.CurupiraRenderer::new);
        event.registerEntityRenderer(ModEntities.MATINTA.get(), com.terrabrasilis.client.MatintaRenderer::new);
        event.registerEntityRenderer(ModEntities.CUCA.get(), com.terrabrasilis.client.CucaRenderer::new);
        event.registerEntityRenderer(ModEntities.BOITATA_FIREBALL.get(), ThrownItemRenderer::new);
        // a rajada não tem modelo: as partículas saem do próprio projétil
        event.registerEntityRenderer(ModEntities.WIND_GUST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
    }
}
