package com.terrabrasilis.client;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.suprema.FourForgeMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Tela da Forja dos Quatro (fundo em textures/gui/container/four_forge.png). */
public class FourForgeScreen extends AbstractContainerScreen<FourForgeMenu> {
    private static final Identifier BACKGROUND = TerraBrasilis.id("textures/gui/container/four_forge.png");

    public FourForgeScreen(FourForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0f, 0f, imageWidth, imageHeight, 256, 256);
    }
}
