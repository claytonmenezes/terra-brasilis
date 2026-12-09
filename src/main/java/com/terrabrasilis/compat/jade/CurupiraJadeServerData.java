package com.terrabrasilis.compat.jade;

import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.curupira.CurupiraRootBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

/** Curupira (servidor): se a Raiz dele já recebeu oferenda hoje (a Raiz só existe no servidor). */
public enum CurupiraJadeServerData implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final String OFFERED_TODAY = "OfferedToday";

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        if (!(accessor.getEntity() instanceof CurupiraEntity c)) return;
        CurupiraRootBlockEntity root = c.rootEntity();
        if (root != null) tag.putBoolean(OFFERED_TODAY, root.getLastOfferingDay() == CurupiraRootBlockEntity.today(c.level()));
    }

    @Override
    public Identifier getUid() {
        return CurupiraJadeProvider.UID;
    }
}
