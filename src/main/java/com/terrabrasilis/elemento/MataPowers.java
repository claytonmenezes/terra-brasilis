package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.terrabrasilis.registry.ModAttachments;
import java.util.Map;
import net.minecraft.server.TickTask;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Poderes do elemento mata (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class MataPowers {
    /** Enraizar: preso por 1 s. */
    public static final int ROOT_TICKS = 20;
    /** Contra chefes, enraizar vira Lentidão I por este tempo. */
    public static final int BOSS_SLOW_TICKS = 60;
    /** Arma da mata contra criatura da água: +50% de dano. */
    public static final float WATER_CREATURE_BONUS = 1.5f;

    /** Adubo das ferramentas da mata: raio e recarga. */
    public static final int BONEMEAL_RADIUS = 2;
    public static final int BONEMEAL_COOLDOWN = 60;

    /** Tronco → muda que o machado da mata replanta. */
    private static final Map<Block, Block> SAPLINGS = Map.of(
            Blocks.OAK_LOG, Blocks.OAK_SAPLING, Blocks.BIRCH_LOG, Blocks.BIRCH_SAPLING,
            Blocks.SPRUCE_LOG, Blocks.SPRUCE_SAPLING, Blocks.JUNGLE_LOG, Blocks.JUNGLE_SAPLING,
            Blocks.ACACIA_LOG, Blocks.ACACIA_SAPLING, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_SAPLING,
            Blocks.MANGROVE_LOG, Blocks.MANGROVE_PROPAGULE, Blocks.CHERRY_LOG, Blocks.CHERRY_SAPLING,
            Blocks.PALE_OAK_LOG, Blocks.PALE_OAK_SAPLING);

    /** Fotossíntese: ticks de sol por ponto de fome, por peça. */
    public static final int PHOTO_TICKS = 400;
    /** Regeneração do set completo ao sol (renovada a cada segundo). */
    private static final int SET_REGEN_TICKS = 60;

    private MataPowers() {}

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        tickArmor(player, underSun(player));
    }

    /** Sol de verdade: dia, céu aberto acima da cabeça e sem chuva. */
    public static boolean underSun(Player player) {
        var level = player.level();
        BlockPos head = BlockPos.containing(player.getEyePosition());
        return level.isBrightOutside() && !level.isRainingAt(head) && level.canSeeSky(head);
    }

    /** A cada 20 ticks: fotossíntese por peça e regeneração do set completo, só ao sol. */
    public static void tickArmor(Player player, boolean underSun) {
        int pieces = Elements.countWorn(player, Element.MATA);
        if (pieces <= 0 || !underSun) return;
        int ticks = player.getData(ModAttachments.MATA_PHOTO_TICKS) + 20;
        if (ticks >= PHOTO_TICKS) {
            ticks -= PHOTO_TICKS;
            var food = player.getFoodData();
            food.setFoodLevel(Math.min(20, food.getFoodLevel() + pieces));
        }
        player.setData(ModAttachments.MATA_PHOTO_TICKS, ticks);
        if (pieces >= 4) player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, SET_REGEN_TICKS, 0, true, false, false));
    }

    public static boolean hasFullMataSet(LivingEntity entity) {
        return Elements.countWorn(entity, Element.MATA) >= 4;
    }

    /** Set completo da mata: imune a veneno. */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().is(MobEffects.POISON) && hasFullMataSet(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** Set completo da mata: espinhos (arbusto de frutinhas, cacto) não ferem. */
    @SubscribeEvent
    public static void onThorns(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if ((source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.CACTUS)) && hasFullMataSet(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** Corta e replanta: machado da mata quebrando a base de uma árvore (tronco sobre o chão natural: terra, grama, podzol…) planta a muda no lugar. */
    @SubscribeEvent
    public static void onBlockBroken(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !isMataTool(event.getPlayer().getMainHandItem())
                || !event.getPlayer().getMainHandItem().is(ModItems.NIOBIUM_STEEL_AXE.get())) return;
        BlockPos pos = event.getPos();
        BlockState log = event.getState();
        // o bloco ainda está lá durante o evento: entra na fila do servidor (execute() rodaria na hora, na mesma thread)
        var server = level.getServer();
        server.schedule(new TickTask(server.getTickCount() + 1, () -> replantAfterLog(level, pos, log)));
    }

    /** Planta a muda do tipo do tronco quebrado, se a base era terra e o lugar ficou livre. */
    public static void replantAfterLog(ServerLevel level, BlockPos brokenLog, BlockState log) {
        Block sapling = SAPLINGS.get(log.getBlock());
        if (sapling == null || !level.getBlockState(brokenLog.below()).is(BlockTags.SUBSTRATE_OVERWORLD) || !level.isEmptyBlock(brokenLog)) return;
        BlockState state = sapling.defaultBlockState();
        if (state.canSurvive(level, brokenLog)) level.setBlockAndUpdate(brokenLog, state);
    }

    /** Enxada ou pá da mata no chão: aduba as plantas em volta. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getHand() == InteractionHand.MAIN_HAND) {
            tryBonemeal(player, event.getPos());
        }
    }

    /** Aduba as plantas a até {@link #BONEMEAL_RADIUS} blocos (com recarga); false se não é ferramenta da mata ou está recarregando. */
    public static boolean tryBonemeal(ServerPlayer player, BlockPos center) {
        ItemStack tool = player.getMainHandItem();
        if (!Elements.is(tool, Element.MATA) || !(tool.is(ModItems.NIOBIUM_STEEL_HOE.get()) || tool.is(ModItems.NIOBIUM_STEEL_SHOVEL.get()))) {
            return false;
        }
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (now < player.getData(ModAttachments.MATA_BONEMEAL_READY_AT)) return false;
        player.setData(ModAttachments.MATA_BONEMEAL_READY_AT, now + BONEMEAL_COOLDOWN);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-BONEMEAL_RADIUS, -1, -BONEMEAL_RADIUS),
                center.offset(BONEMEAL_RADIUS, 2, BONEMEAL_RADIUS))) {
            // só plantas: o chão (grama, terra) também é "adubável" e encheria tudo de mato
            if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock && !level.getBlockState(pos).is(BlockTags.SUBSTRATE_OVERWORLD)) {
                BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, pos.immutable(), player);
            }
        }
        return true;
    }

    /** Prende no lugar (sem andar nem pular); chefes só ficam com Lentidão I. */
    public static void root(LivingEntity target, int ticks) {
        root(target, ticks, true);
    }

    /** {@code stop} falso: só o efeito, sem zerar a velocidade (o golpe da Suprema também arremessa o alvo). */
    public static void root(LivingEntity target, int ticks, boolean stop) {
        if (target.getType().builtInRegistryHolder().is(ModTags.Entities.BOSSES)) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, BOSS_SLOW_TICKS, 0));
            return;
        }
        target.addEffect(new MobEffectInstance(ModEffects.ROOTED, ticks, 0));
        if (stop) target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
    }

    /** Espada, machado e Facão da mata: +50% de dano em criaturas da água. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker
                && (isMataWeapon(attacker.getMainHandItem()) || com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker))
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.WATER_CREATURES)) {
            event.setAmount(event.getAmount() * WATER_CREATURE_BONUS);
        }
    }

    /** Enraizar: o golpe prende o alvo. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker
                && (isMataWeapon(attacker.getMainHandItem()) || com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker))) {
            root(event.getEntity(), ROOT_TICKS, !com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker));
        }
    }

    public static boolean isMataWeapon(ItemStack stack) {
        return Elements.is(stack, Element.MATA) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }

    public static boolean isMataTool(ItemStack stack) {
        return Elements.is(stack, Element.MATA) && (stack.is(ModItems.NIOBIUM_STEEL_PICKAXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_SHOVEL.get()) || stack.is(ModItems.NIOBIUM_STEEL_AXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_HOE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
