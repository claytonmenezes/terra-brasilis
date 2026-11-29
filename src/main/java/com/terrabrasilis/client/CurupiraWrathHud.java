package com.terrabrasilis.client;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.curupira.CurupiraWrath;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Barra de ira do Curupira: acima da barra de experiência (e da do encanto da Iara), verde → vermelha. */
public final class CurupiraWrathHud {
    private static final int WIDTH = 182, HEIGHT = 3;
    private static final int BACK = 0xA0102010, CALM = 0xFF4E9A2A, ANGRY = 0xFFD02A1A;

    private CurupiraWrathHud() {}

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, TerraBrasilis.id("curupira_wrath"), CurupiraWrathHud::render);
    }

    private static void render(net.minecraft.client.gui.GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float wrath = CurupiraWrath.get(mc.player);
        if (wrath <= 0f) return;
        int x = (g.guiWidth() - WIDTH) / 2;
        int y = g.guiHeight() - 32 - 4 - HEIGHT * 3 - 2; // acima da barra do encanto da Iara
        g.fill(x - 1, y - 1, x + WIDTH + 1, y + HEIGHT + 1, BACK);
        g.fill(x, y, x + Math.round(WIDTH * wrath), y + HEIGHT, ARGB.srgbLerp(wrath, CALM, ANGRY));
    }
}
