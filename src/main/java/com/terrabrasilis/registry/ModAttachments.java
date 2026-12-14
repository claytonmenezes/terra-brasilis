package com.terrabrasilis.registry;

import net.minecraft.network.codec.ByteBufCodecs;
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

    /** Adubo das ferramentas da mata: game time em que pode adubar de novo (não é salvo). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATA_BONEMEAL_READY_AT = ATTACHMENTS.register(
            "mata_bonemeal_ready_at", () -> AttachmentType.builder(() -> 0L).build());

    /** Fotossíntese da armadura da mata: ticks de sol acumulados (não é salvo). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MATA_PHOTO_TICKS = ATTACHMENTS.register(
            "mata_photo_ticks", () -> AttachmentType.builder(() -> 0).build());

    /** Pulo duplo da armadura do ar já usado neste salto; volta a falso ao tocar o chão (não é salvo). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> AIR_JUMP_USED = ATTACHMENTS.register(
            "air_jump_used", () -> AttachmentType.builder(() -> false).build());

    /** O jogador já recebeu o Almanaque (guia do GuideME) na primeira entrada; salvo e mantido na morte. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> GUIDE_GIVEN = ATTACHMENTS.register(
            "guide_given", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("given")).copyOnDeath().build());

    /** Barra de ira do Curupira (0–1); não é salva; sincronizada só com o próprio jogador (HUD). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> CURUPIRA_WRATH = ATTACHMENTS.register(
            "curupira_wrath", () -> AttachmentType.builder(() -> 0f)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.FLOAT).build());

    /** Barra de encantamento da Iara (0–1); não é salva; sincronizada só com o próprio jogador (HUD). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> IARA_CHARM = ATTACHMENTS.register(
            "iara_charm", () -> AttachmentType.builder(() -> 0f)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.FLOAT).build());

    /** Ira da mata do jogador (Boitatá); sobrevive à morte. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> FOREST_WRATH = ATTACHMENTS.register(
            "forest_wrath", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("wrath")).copyOnDeath().build());
    /** Game time até o qual a ira não acumula (calma depois de o Boitatá surgir). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> WRATH_CALM_UNTIL = ATTACHMENTS.register(
            "wrath_calm_until", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("calm_until")).copyOnDeath().build());
    /** Game time do próximo decaimento da ira (0 = ainda não agendado). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> WRATH_DECAY_AT = ATTACHMENTS.register(
            "wrath_decay_at", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("decay_at")).copyOnDeath().build());

    /** Matinta: dia (do Mundo Superior) em que o último encontro terminou; começa a folga de 5 noites. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_LAST_ENCOUNTER_DAY = ATTACHMENTS.register(
            "matinta_last_encounter_day", () -> AttachmentType.builder(() -> Long.MIN_VALUE)
                    .serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());
    /** Matinta: primeiro dia do jogador no mundo (-1 = ainda não visto); nada de visita nas 3 primeiras noites. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_FIRST_DAY = ATTACHMENTS.register(
            "matinta_first_day", () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());
    /** Matinta: noites sorteadas sem visita desde o último encontro (cada uma soma 10 pontos de chance). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MATINTA_MISSED_NIGHTS = ATTACHMENTS.register(
            "matinta_missed_nights", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("nights")).copyOnDeath().build());
    /** Matinta: dia da noite já sorteada (-1 = nenhuma); no máximo um sorteio por noite. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_LAST_ROLL_DAY = ATTACHMENTS.register(
            "matinta_last_roll_day", () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());

    /** Matinta: dia (do Mundo Superior) em que o jogador prometeu o fumo; -1 = sem dívida. Só acaba pagando ou com a morte. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_DEBT_DAY = ATTACHMENTS.register(
            "matinta_debt_day", () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());
    /** Matinta: o devedor fugiu da luta com a dívida; a bruxa volta na noite seguinte (Tasks 10-11). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> MATINTA_DEBT_FLED = ATTACHMENTS.register(
            "matinta_debt_fled", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("fled")).copyOnDeath().build());

    /**
     * Matinta: dia em que a cobrança deste devedor começou (-1 = nenhum). Nesse dia ela pode reaparecer perto dele até
     * o anoitecer mesmo fora da manhã (ele se afastou, mudou de dimensão ou saiu e voltou).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_COLLECT_DAY = ATTACHMENTS.register(
            "matinta_collect_day", () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());

    /** Matinta: dia em que a bruxa desistiu de uma luta com este devedor (-1 = nenhum); ela só volta na noite seguinte. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MATINTA_HAUNT_DAY = ATTACHMENTS.register(
            "matinta_haunt_day", () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG.fieldOf("day")).copyOnDeath().build());

    /** Suprema: perdeu o voo no ar; a queda em curso não fere (não persiste). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SUPREME_SAFE_FALL = ATTACHMENTS.register(
            "supreme_safe_fall", () -> AttachmentType.builder(() -> false).build());

    private ModAttachments() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
