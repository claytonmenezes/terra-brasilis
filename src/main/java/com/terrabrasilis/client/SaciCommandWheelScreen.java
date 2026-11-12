package com.terrabrasilis.client;

import com.terrabrasilis.network.SaciCommandPayload;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciCommand;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Roda radial dos comandos do Saci: segurar G abre, soltar G envia a fatia acesa. */
public class SaciCommandWheelScreen extends Screen {
    static final int SLICES = 6;
    static final int INNER = 20;
    private static final int OUTER = 80;
    private static final int ICON_RADIUS = 50;
    private static final int LABEL_RADIUS = 92;

    private final int targetId;

    public SaciCommandWheelScreen(int targetId) {
        super(Component.translatable("key.terrabrasilis.saci_commands"));
        this.targetId = targetId;
    }

    /**
     * Fatia sob o ponto (dx, dy) relativo ao centro (y para baixo): -1 no centro morto (raio < INNER);
     * senão 0..5 na ordem do enum, fatia 0 centrada no topo, sentido horário.
     */
    static int sliceAt(double dx, double dy) {
        if (dx * dx + dy * dy < (double) INNER * INNER) return -1;
        double angle = Math.atan2(dx, -dy); // 0 = topo, cresce no sentido horário
        double step = 2 * Math.PI / SLICES;
        int idx = (int) Math.floor((angle + step / 2) / step);
        return Math.floorMod(idx, SLICES);
    }

    private static ItemStack icon(SaciCommand c) {
        return switch (c) {
            case FOLLOW -> new ItemStack(Items.LEAD);
            case STAY -> new ItemStack(Items.CAMPFIRE);
            case PRANK -> new ItemStack(ModItems.SACI_HAT.get());
            case GATHER -> new ItemStack(Items.BUNDLE);
            case ATTACK -> new ItemStack(Items.WOODEN_SWORD);
            case BOTTLE -> new ItemStack(Items.GLASS_BOTTLE);
        };
    }

    private boolean enabled(SaciCommand c) {
        return c.selectable() && !(c == SaciCommand.PRANK && targetId < 0);
    }

    private int hovered(double mx, double my) {
        return sliceAt(mx - width / 2.0, my - height / 2.0);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = width / 2;
        int cy = height / 2;
        int hov = hovered(mouseX, mouseY);
        SaciCommand[] cmds = SaciCommand.values();

        // Fatias: varre linha a linha e preenche trechos contíguos da mesma fatia (com vão de ~1 px entre elas).
        for (int y = -OUTER; y <= OUTER; y++) {
            int runStart = 0;
            int runIdx = -1;
            for (int x = -OUTER; x <= OUTER + 1; x++) {
                int idx = -1;
                if (x <= OUTER) {
                    double r2 = (double) x * x + (double) y * y;
                    if (r2 >= (double) INNER * INNER && r2 <= (double) OUTER * OUTER) {
                        idx = sliceAt(x, y);
                        if (idx >= 0 && gapDistance(x, y) < 1.0) idx = -1;
                    }
                }
                if (idx != runIdx) {
                    if (runIdx >= 0) {
                        g.fill(cx + runStart, cy + y, cx + x, cy + y + 1, sliceColor(cmds[runIdx], runIdx == hov));
                    }
                    runIdx = idx;
                    runStart = x;
                }
            }
        }
        // Anel do centro morto
        g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFAAAAAA);

        for (int i = 0; i < SLICES; i++) {
            double a = i * 2 * Math.PI / SLICES;
            double sx = Math.sin(a);
            double sy = -Math.cos(a);
            SaciCommand c = cmds[i];
            ItemStack stack = icon(c);
            g.item(stack, (int) Math.round(cx + sx * ICON_RADIUS) - 8, (int) Math.round(cy + sy * ICON_RADIUS) - 8);

            Component name = Component.translatable(c.translationKey());
            if (c == SaciCommand.ATTACK) {
                name = name.copy().withStyle(ChatFormatting.STRIKETHROUGH, ChatFormatting.GRAY);
            } else if (!enabled(c)) {
                name = name.copy().withStyle(ChatFormatting.DARK_GRAY);
            }
            int tw = font.width(name);
            int lx = (int) Math.round(cx + sx * LABEL_RADIUS);
            int ly = (int) Math.round(cy + sy * LABEL_RADIUS) - font.lineHeight / 2;
            if (sx > 0.3) {
                // à direita: texto começa no ponto
            } else if (sx < -0.3) {
                lx -= tw;
            } else {
                lx -= tw / 2;
            }
            g.text(font, name, lx, ly, i == hov ? 0xFFFFFFFF : 0xFFCCCCCC);
        }

        if (hov >= 0) {
            SaciCommand c = cmds[hov];
            if (c == SaciCommand.ATTACK) {
                g.setTooltipForNextFrame(font, Component.translatable("message.terrabrasilis.saci.attack_refused"), mouseX, mouseY);
            } else if (!enabled(c)) {
                g.setTooltipForNextFrame(font, Component.translatable("message.terrabrasilis.saci.no_target"), mouseX, mouseY);
            }
        }
    }

    /** Distância (px) do ponto à fronteira mais próxima entre fatias; usada para deixar um vão fino. */
    private static double gapDistance(int x, int y) {
        double r = Math.sqrt((double) x * x + (double) y * y);
        double angle = Math.atan2(x, -y);
        double step = 2 * Math.PI / SLICES;
        double rel = Math.floorMod((long) Math.floor((angle + step / 2) * 1e6), (long) Math.round(step * 1e6)) / 1e6;
        double toEdge = Math.min(rel, step - rel);
        return r * Math.sin(Math.min(toEdge, Math.PI / 2));
    }

    private static int sliceColor(SaciCommand c, boolean hot) {
        if (!c.selectable()) return hot ? 0xB0707070 : 0x90505050;
        if (hot) return 0xD0E0A020;
        return 0x90202020;
    }

    private void finish(double mx, double my) {
        int hov = hovered(mx, my);
        if (hov >= 0) {
            SaciCommand c = SaciCommand.values()[hov];
            if (enabled(c)) {
                ClientPacketDistributor.sendToServer(new SaciCommandPayload(c, targetId));
            }
        }
        onClose();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (ModKeyMappings.SACI_COMMANDS.matches(event)) {
            var mouse = minecraft.mouseHandler;
            finish(mouse.getScaledXPos(minecraft.getWindow()), mouse.getScaledYPos(minecraft.getWindow()));
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            finish(event.x(), event.y());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
