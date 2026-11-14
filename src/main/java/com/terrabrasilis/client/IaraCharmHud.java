package com.terrabrasilis.client;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.iara.IaraCharm;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Barra de encantamento da Iara: faixa azul-turquesa acima da barra de experiência, só quando há encanto. */
public final class IaraCharmHud {
    private static final int WIDTH = 182, HEIGHT = 3;
    private static final int BACK = 0xA0102028, FILL = 0xFF20D5E8, FULL = 0xFF7FF7FF;

    private IaraCharmHud() {}

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, TerraBrasilis.id("iara_charm"), IaraCharmHud::render);
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float charm = IaraCharm.get(mc.player);
        if (charm <= 0f) return;
        int x = (g.guiWidth() - WIDTH) / 2;
        int y = g.guiHeight() - 32 - 4 - HEIGHT; // logo acima da barra de experiência
        g.fill(x - 1, y - 1, x + WIDTH + 1, y + HEIGHT + 1, BACK);
        g.fill(x, y, x + Math.round(WIDTH * charm), y + HEIGHT, charm >= 1f ? FULL : FILL);
    }
}
