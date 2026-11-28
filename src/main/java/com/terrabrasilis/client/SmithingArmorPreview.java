package com.terrabrasilis.client;

import com.geckolib.constant.DataTickets;
import com.terrabrasilis.TerraBrasilis;
import com.geckolib.renderer.base.GeoRenderState;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jspecify.annotations.Nullable;

/**
 * Prévia da mesa de ferraria com armadura GeckoLib. A tela monta o suporte de armadura "na mão" (sem passar por
 * {@code EntityRenderer#createRenderState}), então o GeckoLib não captura os dados da armadura 3D e o jogo cai na
 * camada 2D provisória, sem o elemento. Aqui um suporte de armadura de mentira com as mesmas peças passa pelo
 * caminho normal e os dados capturados são copiados para a prévia da tela.
 */
public final class SmithingArmorPreview {
    /** ID fora da faixa do servidor (que começa em 1 e sobe). */
    private static final int PREVIEW_ENTITY_ID = -0x7E5_7B5;
    private static @Nullable ArmorStand stand;
    private static boolean warned;
    private static List<ItemStack> lastEquipment = List.of();

    private SmithingArmorPreview() {}

    public static void onScreenRender(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof SmithingScreen screen)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        ArmorStandRenderState preview = ObfuscationReflectionHelper.getPrivateValue(SmithingScreen.class, screen, "armorStandPreview");
        if (preview == null) return;
        List<ItemStack> equipment = List.of(preview.headEquipment, preview.chestEquipment, preview.legsEquipment, preview.feetEquipment);
        GeoRenderState geo = (GeoRenderState) preview;
        if (geo.hasGeckolibData(DataTickets.PER_SLOT_RENDER_DATA) && sameStacks(equipment, lastEquipment)) return;
        lastEquipment = equipment.stream().map(ItemStack::copy).toList();

        if (stand == null || stand.level() != mc.level) {
            stand = new ArmorStand(EntityTypes.ARMOR_STAND, mc.level);
            stand.setId(PREVIEW_ENTITY_ID); // nunca entra no mundo, mas o jogo lê o ID ao montar o estado
        }
        try {
            capture(mc, stand, preview, geo);
        } catch (RuntimeException e) {
            // a prévia nunca pode derrubar a tela: sem os dados do GeckoLib ela só volta à camada 2D
            if (!warned) TerraBrasilis.LOGGER.warn("Prévia da armadura na mesa de ferraria falhou", e);
            warned = true;
        }
    }

    private static void capture(Minecraft mc, ArmorStand stand, ArmorStandRenderState preview, GeoRenderState geo) {
        stand.setItemSlot(EquipmentSlot.HEAD, preview.headEquipment.copy());
        stand.setItemSlot(EquipmentSlot.CHEST, preview.chestEquipment.copy());
        stand.setItemSlot(EquipmentSlot.LEGS, preview.legsEquipment.copy());
        stand.setItemSlot(EquipmentSlot.FEET, preview.feetEquipment.copy());
        EntityRenderState captured = mc.getEntityRenderDispatcher().getRenderer(stand).createRenderState(stand, 1.0f);
        var perSlot = ((GeoRenderState) captured).getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA);
        if (perSlot != null) geo.addGeckolibData(DataTickets.PER_SLOT_RENDER_DATA, perSlot);
        else geo.getDataMap().remove(DataTickets.PER_SLOT_RENDER_DATA);
    }

    private static boolean sameStacks(List<ItemStack> a, List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!ItemStack.matches(a.get(i), b.get(i))) return false;
        }
        return true;
    }
}
