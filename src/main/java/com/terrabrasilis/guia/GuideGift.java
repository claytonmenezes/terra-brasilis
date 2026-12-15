package com.terrabrasilis.guia;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Almanaque de Terra Brasilis: o guia é feito só de recursos (assets/terrabrasilis/guideme_guides e guides/) e usa o
 * item genérico do GuideME. O mod não compila contra o GuideME; aqui só entregamos um exemplar a quem entra pela
 * primeira vez (o GuideME é dependência obrigatória).
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class GuideGift {
    public static final String GUIDEME_MOD_ID = "guideme";
    /** Item genérico do GuideME apontando para o nosso guia (mesmo formato do /give). */
    public static final String GUIDE_STACK_SNBT =
            "{id:\"guideme:guide\",count:1,components:{\"guideme:guide_id\":\"terrabrasilis:guide\"}}";

    private GuideGift() {}

    /** Regra pura: só com o GuideME carregado e uma vez por jogador. */
    public static boolean shouldGive(boolean guidemeLoaded, boolean alreadyGiven) {
        return guidemeLoaded && !alreadyGiven;
    }

    /** O exemplar do Almanaque; vazio se o item do GuideME não existir (mod ausente). */
    public static ItemStack createGuide(HolderLookup.Provider registries) {
        try {
            CompoundTag tag = TagParser.parseCompoundFully(GUIDE_STACK_SNBT);
            return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
                    .result().orElse(ItemStack.EMPTY);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    /** Entrega o exemplar se a regra permitir; devolve se entregou. */
    public static boolean giveOnce(ServerPlayer player, boolean guidemeLoaded) {
        if (!shouldGive(guidemeLoaded, player.getData(ModAttachments.GUIDE_GIVEN))) return false;
        ItemStack guide = createGuide(player.registryAccess());
        if (guide.isEmpty()) return false;
        if (!player.getInventory().add(guide) && player.level() instanceof ServerLevel level) player.spawnAtLocation(level, guide);
        player.setData(ModAttachments.GUIDE_GIVEN, true);
        return true;
    }

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            giveOnce(player, ModList.get().isLoaded(GUIDEME_MOD_ID));
        }
    }
}
