package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.niobio.NiobiumArmorItem;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Renderer da Armadura Suprema: modelo próprio ({@code geckolib/models/armor/supreme_armor.geo.json}, mesmos ossos da
 * de Aço de Nióbio) e os quatro elementos acesos no escuro ({@code textures/armor/supreme_armor_glowmask.png}).
 */
public class SupremeArmorRenderer extends GeoArmorRenderer<NiobiumArmorItem, HumanoidRenderState> {
    /** Quanto as lâminas das costas estão abertas (0 = recolhidas, 1 = em voo) e o relógio da última leitura, em ticks. */
    private static final DataTicket<Float> WING_OPEN = DataTicket.create("terrabrasilis_wing_open", Float.class);
    /** Abertas: quanto a ponta sobe para o lado e quanto se afasta das costas, em radianos. */
    private static final float WING_LIFT = 0.90f;
    private static final float WING_SWEEP = 0.30f;
    /** Ticks para abrir ou recolher as lâminas. */
    private static final float WING_BLEND_TICKS = 6f;
    /** Por jogador: {abertura, relógio da última leitura}. Só no cliente. */
    private static final Map<LivingEntity, float[]> WINGS = new WeakHashMap<>();

    public SupremeArmorRenderer() {
        super(new DefaultedGeoModel<NiobiumArmorItem>(TerraBrasilis.id("supreme_armor")) {
            @Override
            protected String subtype() {
                return "armor";
            }
        });
        addGlow();
    }

    /** O estado de render do jogador só vira GeoRenderState por mixin: o compilador não vê, daí os tipos crus. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addGlow() {
        withRenderLayer((GeoRenderLayer) new AutoGlowingGeoLayer((GeoRenderer) this));
    }

    @Override
    public void captureDefaultRenderState(NiobiumArmorItem item, RenderData data, HumanoidRenderState state, float partialTick) {
        super.captureDefaultRenderState(item, data, state, partialTick);
        LivingEntity wearer = data.entity();
        if (wearer == null) return;
        float time = wearer.tickCount + partialTick;
        boolean flying = wearer instanceof Player player && player.getAbilities().flying;
        float[] wing = WINGS.computeIfAbsent(wearer, w -> new float[] {flying ? 1f : 0f, time});
        float step = Mth.clamp(time - wing[1], 0f, WING_BLEND_TICKS) / WING_BLEND_TICKS;
        wing[0] = Mth.clamp(wing[0] + (flying ? step : -step), 0f, 1f);
        wing[1] = time;
        ((GeoRenderState) state).addGeckolibData(WING_OPEN, wing[0]);
    }

    /** Em voo as asas das costas abrem para os lados e ficam abertas; no chão ficam recolhidas, com a ponta para baixo. */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void adjustModelBonesForRender(RenderPassInfo pass, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(pass, snapshots);
        GeoRenderState state = (GeoRenderState) pass.renderState();
        float open = state.getOrDefaultGeckolibData(WING_OPEN, 0f);
        if (open <= 0f) return;
        // As lâminas pendem da junta nas omoplatas; Z negativo na esquerda leva a ponta para fora (conferido no jogo).
        float ease = open * open * (3f - 2f * open);
        float lift = ease * WING_LIFT;
        float sweep = ease * WING_SWEEP;
        snapshots.ifPresent("wingLeft", bone -> bone.setRotation(-sweep, 0f, -lift));
        snapshots.ifPresent("wingRight", bone -> bone.setRotation(-sweep, 0f, lift));
    }
}
