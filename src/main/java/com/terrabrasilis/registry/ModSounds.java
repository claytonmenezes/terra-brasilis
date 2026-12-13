package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons do Saci e da Matinta. Provisórios: sounds.json aponta para eventos vanilla com pitch alterado. */
public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_WHISTLE = sound("entity.saci.whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_LAUGH = sound("entity.saci.laugh");
    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_VANISH = sound("entity.saci.vanish");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_WHISTLE = sound("entity.matinta.whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_SCREECH = sound("entity.matinta.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_WIND = sound("entity.matinta.wind");

    private ModSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TerraBrasilis.id(name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
