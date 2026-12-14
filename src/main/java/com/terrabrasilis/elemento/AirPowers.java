package com.terrabrasilis.elemento;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Poderes do elemento ar (lógica de servidor). */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class AirPowers {
    /** Rajada: velocidade vertical que leva um mob comum a ~4 blocos de altura (medido no GameTest). */
    public static final double LAUNCH_VELOCITY = 0.8;
    /** Chefes não voam: só um empurrão horizontal curto, para longe de quem golpeou. */
    public static final double BOSS_PUSH = 0.5;
    /** Arma do ar contra criatura da mata: +50% de dano. */
    public static final float MATA_CREATURE_BONUS = 1.5f;

    /** Armadura do ar: −25% do dano de queda por peça (4 peças = sem dano). */
    public static final float FALL_REDUCTION_PER_PIECE = 0.25f;

    private AirPowers() {}

    /** Espada, machado e Facão do ar: +50% de dano em criaturas da mata. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker
                && (isAirWeapon(attacker.getMainHandItem()) || com.terrabrasilis.suprema.SupremePowers.fourBlows(attacker))
                && event.getEntity().getType().builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES)) {
            event.setAmount(event.getAmount() * MATA_CREATURE_BONUS);
        }
    }

    /**
     * Rajada: todo golpe com arma do ar arremessa o alvo (roda depois do empurrão normal do golpe, que zeraria a subida).
     * Os golpes da Armadura Suprema não arremessam: jogar o alvo para o alto atrapalhava a luta (teste do usuário).
     */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getSource().getDirectEntity() instanceof Player attacker && isAirWeapon(attacker.getMainHandItem())) {
            launch(event.getEntity(), attacker);
        }
    }

    /** Joga o alvo para o alto; chefes só levam um empurrão curto para longe do atacante, sem subir. */
    public static void launch(LivingEntity target, LivingEntity attacker) {
        Vec3 v = target.getDeltaMovement();
        if (target.getType().builtInRegistryHolder().is(ModTags.Entities.BOSSES)) {
            Vec3 away = new Vec3(target.getX() - attacker.getX(), 0, target.getZ() - attacker.getZ());
            away = away.lengthSqr() < 1e-6 ? Vec3.ZERO : away.normalize().scale(BOSS_PUSH);
            target.setDeltaMovement(away.x, Math.min(0, v.y), away.z);
        } else {
            target.setDeltaMovement(v.x, LAUNCH_VELOCITY, v.z);
        }
        // o jogador é movido pelo cliente: syncVelocity manda a velocidade nova a ele (e aos outros, para os mobs)
        target.syncVelocity = true;
    }

    /**
     * O vento traz: o que o bloco quebrado com ferramenta do ar dropa (itens e experiência) vai direto para o inventário de
     * quem quebrou; a sobra que não cabe continua no evento e cai no chão como sempre. Itens que o bloco espalha por fora
     * deste evento (o conteúdo de um baú, por exemplo) caem normalmente.
     */
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        // criativo não dropa, mas o Inventory.add do criativo apaga o que não cabe: fica de fora por garantia
        if (!(event.getBreaker() instanceof ServerPlayer player) || player.hasInfiniteMaterials() || !isWindTool(event.getTool())) {
            return;
        }
        var drops = event.getDrops().iterator();
        while (drops.hasNext()) {
            ItemEntity drop = drops.next();
            ItemStack rest = drop.getItem().copy();
            player.getInventory().add(rest); // tira de rest o que coube
            if (rest.isEmpty()) drops.remove();
            else drop.setItem(rest);
        }
        int xp = event.getDroppedExperience();
        if (xp > 0) {
            player.giveExperiencePoints(xp);
            event.setDroppedExperience(0);
        }
    }

    /** Peças do ar vestidas (0–4). */
    public static int airPieces(LivingEntity entity) {
        return Elements.countWorn(entity, Element.AIR);
    }

    public static boolean hasFullSet(LivingEntity entity) {
        return airPieces(entity) >= 4;
    }

    /** Armadura do ar: cada peça tira 25% do dano de queda (vale para qualquer criatura que a vista). */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        int pieces = airPieces(event.getEntity());
        if (pieces > 0) {
            event.setDamageMultiplier(event.getDamageMultiplier() * Math.max(0f, 1.0f - FALL_REDUCTION_PER_PIECE * pieces));
        }
    }

    /**
     * Regras do pulo duplo que valem dos dois lados (cliente e servidor): set completo, fora do chão, fora da água e da lava,
     * sem montaria, sem élitro aberto, sem voo de criativo, fora de escada/trepadeira/andaime, sem ser espectador nem estar
     * dormindo. O "uma vez por salto" cada lado controla por conta própria.
     */
    public static boolean canDoubleJump(Player player) {
        return hasFullSet(player) && !com.terrabrasilis.suprema.SupremePowers.hasFullSet(player) && !player.onGround() && !player.isInWater() && !player.isInLava() && !player.isPassenger()
                && !player.isFallFlying() && !player.getAbilities().flying && !player.onClimbable() && !player.isSpectator()
                && !player.isSleeping();
    }

    /**
     * Pulo duplo pedido pelo cliente: aceita só dentro de {@link #canDoubleJump} e uma vez por salto. Marca o salto, zera a
     * distância de queda e põe a velocidade do pulo no servidor, mas não a manda ao cliente: o cliente já aplicou o impulso
     * (previsão) e é ele quem move o jogador; um pacote de velocidade com a velocidade horizontal (velha) do servidor cortaria
     * o impulso dele.
     */
    public static boolean tryDoubleJump(ServerPlayer player) {
        if (!canDoubleJump(player) || player.getData(ModAttachments.AIR_JUMP_USED)) return false;
        player.setData(ModAttachments.AIR_JUMP_USED, true);
        applyDoubleJump(player);
        return true;
    }

    /** Impulso do pulo duplo: a velocidade vertical de um pulo normal, mantendo a horizontal (servidor e previsão do cliente). */
    public static void applyDoubleJump(LivingEntity entity) {
        Vec3 v = entity.getDeltaMovement();
        entity.setDeltaMovement(v.x, jumpPower(entity), v.z);
        entity.resetFallDistance();
    }

    /** Força de um pulo normal, como o {@code LivingEntity.getJumpPower()} do vanilla (com Super Pulo), sem o fator do bloco. */
    public static double jumpPower(LivingEntity entity) {
        return entity.getAttributeValue(Attributes.JUMP_STRENGTH) + entity.getJumpBoostPower();
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide()) tickAirJump(event.getEntity());
    }

    /** O pulo duplo volta ao tocar o chão (barato: só olha quem já usou). */
    public static void tickAirJump(Player player) {
        if (player.onGround() && Boolean.TRUE.equals(player.getExistingDataOrNull(ModAttachments.AIR_JUMP_USED))) {
            player.setData(ModAttachments.AIR_JUMP_USED, false);
        }
    }

    /** Picareta, machado, pá e enxada do ar (o Facão não). */
    public static boolean isWindTool(ItemStack stack) {
        return Elements.is(stack, Element.AIR) && (stack.is(ModItems.NIOBIUM_STEEL_PICKAXE.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_SHOVEL.get())
                || stack.is(ModItems.NIOBIUM_STEEL_HOE.get()));
    }

    public static boolean isAirWeapon(ItemStack stack) {
        return Elements.is(stack, Element.AIR) && (stack.is(ModItems.NIOBIUM_STEEL_SWORD.get())
                || stack.is(ModItems.NIOBIUM_STEEL_AXE.get()) || stack.is(ModItems.NIOBIUM_STEEL_MACHETE.get()));
    }
}
