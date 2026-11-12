package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.Element;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TerraBrasilis.MOD_ID);

    /** Elemento da peça (fogo, ...): aplicado pela infusão na mesa de ferraria. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Element>> ELEMENT =
            COMPONENTS.registerComponentType("element", b -> b.persistent(Element.CODEC).networkSynchronized(Element.STREAM_CODEC));

    /** UUID do Saci que o gorro controla (gorro "ligado"). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> BOUND_SACI =
            COMPONENTS.registerComponentType("bound_saci", b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    private ModDataComponents() {}

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
    }
}
