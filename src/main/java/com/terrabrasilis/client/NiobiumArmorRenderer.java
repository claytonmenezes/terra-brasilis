package com.terrabrasilis.client;

import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.niobio.NiobiumArmorItem;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Renderer da armadura 3D de Aço de Nióbio. Um único modelo para as 4 peças
 * ({@code geo/armor/niobium_steel_armor.geo.json}, textura {@code textures/armor/niobium_steel_armor.png});
 * o GeckoLib mostra só os ossos do slot que está sendo desenhado.
 */
public class NiobiumArmorRenderer extends GeoArmorRenderer<NiobiumArmorItem, HumanoidRenderState> {
    public NiobiumArmorRenderer() {
        super(new DefaultedGeoModel<NiobiumArmorItem>(TerraBrasilis.id("niobium_steel_armor")) {
            @Override
            protected String subtype() {
                return "armor";
            }
        });
    }
}
