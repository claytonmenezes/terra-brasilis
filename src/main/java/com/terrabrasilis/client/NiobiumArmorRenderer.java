package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.niobio.NiobiumArmorItem;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer da armadura 3D de Aço de Nióbio. Um único modelo para as 4 peças
 * ({@code geckolib/models/armor/niobium_steel_armor.geo.json}); a textura depende do elemento da peça
 * ({@code textures/armor/niobium_steel_armor.png} ou {@code ..._fire.png}).
 */
public class NiobiumArmorRenderer extends GeoArmorRenderer<NiobiumArmorItem, HumanoidRenderState> {
    /** Elemento da peça sendo desenhada (ausente = sem elemento). */
    private static final DataTicket<Element> ELEMENT = DataTicket.create("terrabrasilis_element", Element.class);
    private static final Identifier FIRE_TEXTURE = TerraBrasilis.id("textures/armor/niobium_steel_armor_fire.png");
    private static final Identifier WATER_TEXTURE = TerraBrasilis.id("textures/armor/niobium_steel_armor_water.png");
    private static final Identifier MATA_TEXTURE = TerraBrasilis.id("textures/armor/niobium_steel_armor_mata.png");
    private static final DataTicket<Boolean> SUPREME = DataTicket.create("terrabrasilis_supreme", Boolean.class);
    private static final Identifier SUPREME_TEXTURE = TerraBrasilis.id("textures/armor/supreme_armor.png");
    private static final Identifier AIR_TEXTURE = TerraBrasilis.id("textures/armor/niobium_steel_armor_air.png");

    public NiobiumArmorRenderer() {
        super(new DefaultedGeoModel<NiobiumArmorItem>(TerraBrasilis.id("niobium_steel_armor")) {
            @Override
            protected String subtype() {
                return "armor";
            }

            @Override
            public Identifier getTextureResource(GeoRenderState state) {
                if (state.getOrDefaultGeckolibData(SUPREME, false)) return SUPREME_TEXTURE;
                Element element = state.getOrDefaultGeckolibData(ELEMENT, (Element) null);
                if (element == null) return super.getTextureResource(state);
                return switch (element) {
                    case FIRE -> FIRE_TEXTURE;
                    case WATER -> WATER_TEXTURE;
                    case MATA -> MATA_TEXTURE;
                    case AIR -> AIR_TEXTURE;
                };
            }
        });
    }

    @Override
    public void captureDefaultRenderState(NiobiumArmorItem item, RenderData data, HumanoidRenderState state, float partialTick) {
        super.captureDefaultRenderState(item, data, state, partialTick);
        Element element = Elements.get(data.itemStack());
        if (element != null) ((GeoRenderState) state).addGeckolibData(ELEMENT, element);
        ((GeoRenderState) state).addGeckolibData(SUPREME, item instanceof com.terrabrasilis.suprema.SupremeArmorItem);
    }
}
