package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.boitata.BoitataEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Boitatá: avisa quando está voltando para a terra. */
public enum BoitataJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("boitata");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof BoitataEntity boitata)) return;
        Component leaving = JadeText.boitataLeaving(boitata.isLeaving());
        if (leaving != null) tooltip.add(leaving);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
