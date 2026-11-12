package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Saci na Garrafa: guarda o Saci servo com os dados e o UUID; soltar o recria igual, e o gorro continua ligado. */
public class SaciBottleItem extends Item {
    private static final String SACI_KEY = "Saci";

    public SaciBottleItem(Properties properties) {
        super(properties);
    }

    /** UUID do Saci guardado na garrafa. */
    public static Optional<UUID> storedSaci(ItemStack stack) {
        if (!stack.is(ModItems.SACI_BOTTLE.get())) return Optional.empty();
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return Optional.empty();
        return data.copyTag().getCompound(SACI_KEY).flatMap(t -> t.read("UUID", UUIDUtil.CODEC));
    }

    /** O jogador carrega (no inventário) uma garrafa com o Saci {@code id}? */
    public static boolean carriesBottleOf(Player player, UUID id) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (storedSaci(inv.getItem(i)).filter(id::equals).isPresent()) return true;
        }
        return false;
    }

    /** Há garrafa de vidro vazia no inventário? */
    public static boolean hasEmptyBottle(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(Items.GLASS_BOTTLE)) return true;
        }
        return false;
    }

    /**
     * Gasta 1 garrafa vazia do inventário, guarda o Saci (que some do mundo) e entrega a garrafa cheia ao jogador.
     * Devolve a garrafa cheia, ou EMPTY se não havia garrafa vazia (nada muda).
     */
    public static ItemStack store(ServerPlayer owner, SaciEntity saci) {
        Inventory inv = owner.getInventory();
        ItemStack empty = ItemStack.EMPTY;
        for (int i = 0; i < inv.getContainerSize() && empty.isEmpty(); i++) {
            if (inv.getItem(i).is(Items.GLASS_BOTTLE)) empty = inv.getItem(i);
        }
        if (empty.isEmpty()) return ItemStack.EMPTY;
        saci.servant().dropCarried(owner.level());
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, saci.level().registryAccess());
        saci.saveWithoutId(out);
        CompoundTag tag = new CompoundTag();
        tag.put(SACI_KEY, out.buildResult());
        ItemStack bottle = new ItemStack(ModItems.SACI_BOTTLE.get());
        bottle.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        empty.shrink(1);
        saci.discard();
        give(owner, bottle.copy());
        return bottle;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack) && player.level() instanceof ServerLevel level) player.spawnAtLocation(level, stack);
    }

    private static boolean existsAnywhere(MinecraftServer server, UUID id) {
        for (ServerLevel l : server.getAllLevels()) {
            if (l.getEntity(id) != null) return true;
        }
        return false;
    }

    /** Recria o Saci guardado em {@code pos} com o mesmo UUID. Falso (nada muda) se já existe uma entidade com esse UUID. */
    public static boolean release(ServerLevel level, ItemStack bottle, BlockPos pos) {
        UUID id = storedSaci(bottle).orElse(null);
        CustomData data = bottle.get(DataComponents.CUSTOM_DATA);
        if (id == null || data == null || existsAnywhere(level.getServer(), id)) return false;
        CompoundTag saved = data.copyTag().getCompound(SACI_KEY).orElse(null);
        SaciEntity saci = ModEntities.SACI.get().create(level, EntitySpawnReason.TRIGGERED);
        if (saci == null || saved == null) return false;
        saci.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
        saci.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        saci.setDeltaMovement(0, 0, 0);
        saci.fallDistance = 0;
        saci.servant().setStayPos(pos);
        saci.getNavigation().stop();
        return level.addFreshEntity(saci);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        if (!release(level, stack, pos)) return InteractionResult.FAIL;
        if (player != null) {
            stack.shrink(1);
            give(player, new ItemStack(Items.GLASS_BOTTLE));
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
