package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.suprema.FourForgeMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TerraBrasilis.MOD_ID);

    public static final Supplier<MenuType<FourForgeMenu>> FOUR_FORGE = MENUS.register("four_forge",
            () -> new MenuType<>(FourForgeMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {}

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
