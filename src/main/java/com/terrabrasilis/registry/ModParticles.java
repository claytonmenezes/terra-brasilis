package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Partículas do mod. */
public final class ModParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TerraBrasilis.MOD_ID);

    /** Centelha da aura da Armadura Suprema (só o cliente a cria; ver {@code client.SupremeAura}). */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SUPREME_SPARK =
            PARTICLES.register("supreme_spark", () -> new SimpleParticleType(false));

    private ModParticles() {}

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
