package com.terrabrasilis.registry;

import com.mojang.serialization.Codec;
import com.terrabrasilis.TerraBrasilis;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TerraBrasilis.MOD_ID);

    /** Game time a partir do qual o jogador pode dar o próximo dash (persistente). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DASH_READY_AT = ATTACHMENTS.register(
            "dash_ready_at", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("ready_at")).build());

    private ModAttachments() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
