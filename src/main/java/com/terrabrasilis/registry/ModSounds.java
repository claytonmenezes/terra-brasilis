package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons do mod. Os do Saci e da Matinta são provisórios (eventos vanilla com pitch alterado); os da Cuca são próprios:
 * cantiga e rugido gerados (art/sons-cuca/), ambiente do pântano sintetizado por art/gen_cuca_sounds.py. */
public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_WHISTLE = sound("entity.saci.whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_LAUGH = sound("entity.saci.laugh");
    public static final DeferredHolder<SoundEvent, SoundEvent> SACI_VANISH = sound("entity.saci.vanish");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_WHISTLE = sound("entity.matinta.whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_SCREECH = sound("entity.matinta.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> MATINTA_WIND = sound("entity.matinta.wind");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUCA_LULLABY = sound("entity.cuca.lullaby");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUCA_DEATH = sound("entity.cuca.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUCA_SWAMP_LOOP = sound("ambient.cuca_swamp.loop");

    private ModSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TerraBrasilis.id(name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
