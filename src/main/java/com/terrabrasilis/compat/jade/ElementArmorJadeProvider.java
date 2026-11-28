package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Qualquer mob ou jogador: peças de armadura infusionadas por elemento. */
public enum ElementArmorJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("element_armor");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (accessor.getEntity() instanceof LivingEntity living) JadeText.armorLines(living).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
