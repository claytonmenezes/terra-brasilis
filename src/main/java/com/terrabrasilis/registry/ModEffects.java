package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Efeitos do mod. */
public final class ModEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TerraBrasilis.MOD_ID);

    /** Enraizado (armas da mata, raízes do Curupira): não anda nem pula enquanto dura. */
    public static final DeferredHolder<MobEffect, MobEffect> ROOTED = EFFECTS.register("rooted", () -> new RootedEffect()
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, TerraBrasilis.id("rooted_speed"), -1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, TerraBrasilis.id("rooted_jump"), -1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    private ModEffects() {}

    private static final class RootedEffect extends MobEffect {
        RootedEffect() {
            super(MobEffectCategory.HARMFUL, 0x4e7a27);
        }
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }
}
