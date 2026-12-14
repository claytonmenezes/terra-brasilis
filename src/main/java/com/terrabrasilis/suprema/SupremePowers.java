package com.terrabrasilis.suprema;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Os poderes da Armadura Suprema completa (as quatro peças vestidas), todos permanentes:
 * <ul>
 * <li>voo criativo, nado e fôlego de quatro peças de água (modificadores de atributo postos e tirados em {@link #tick});</li>
 * <li>os poderes máximos dos quatro elementos: {@code Elements.countWorn} conta a Suprema completa como quatro peças de
 * cada elemento, então tudo o que os sets elementais fazem (inclusive contra a própria guardiã) vale junto;</li>
 * <li>golpes dos quatro e +50% de dano nas criaturas elementais: os {@code *Powers} tratam o golpe de quem veste a
 * Suprema como o de uma arma do elemento deles (uma vez só, mesmo se a arma já for elemental);</li>
 * <li>metade do dano vindo das quatro guardiãs.</li>
 * </ul>
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class SupremePowers {
    public static final Identifier FLIGHT_MODIFIER_ID = TerraBrasilis.id("supreme_flight");
    public static final Identifier SWIM_MODIFIER_ID = TerraBrasilis.id("supreme_swim");
    public static final Identifier OXYGEN_MODIFIER_ID = TerraBrasilis.id("supreme_oxygen");
    /** O que quatro peças de água dariam: +100% de nado e +4 de fôlego. */
    public static final double SWIM_BONUS = 1.0;
    public static final double OXYGEN_BONUS = 4.0;
    /** Dano que as quatro guardiãs causam em quem veste a Suprema completa. */
    public static final float GUARDIAN_DAMAGE_FACTOR = 0.5f;

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private SupremePowers() {}

    /** Quantas peças supremas a entidade veste (0–4). */
    public static int pieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (entity.getItemBySlot(slot).getItem() instanceof SupremeArmorItem) n++;
        }
        return n;
    }

    /** As quatro peças vestidas: só então os poderes valem. */
    public static boolean hasFullSet(LivingEntity entity) {
        return pieces(entity) == 4;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide()) tick(event.getEntity());
    }

    /**
     * Liga e desliga o voo, o nado e o fôlego conforme o set. Só mexe quando o estado muda. Ao perder o voo no ar, o
     * jogador cai sem dano nessa queda; voo que vem de outro lugar (criativo, espectador, outro mod) não é tocado.
     */
    public static void tick(Player player) {
        boolean full = hasFullSet(player);
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;
        boolean had = flight.hasModifier(FLIGHT_MODIFIER_ID);
        // a cantiga da Cuca tira só o voo; nado e fôlego continuam com o set
        boolean fly = full && !player.hasEffect(ModEffects.GROUNDED);
        AttributeInstance swim = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        boolean swam = swim != null && swim.hasModifier(SWIM_MODIFIER_ID);
        if (full && !swam) {
            set(player, NeoForgeMod.SWIM_SPEED, SWIM_MODIFIER_ID, SWIM_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            set(player, Attributes.OXYGEN_BONUS, OXYGEN_MODIFIER_ID, OXYGEN_BONUS, AttributeModifier.Operation.ADD_VALUE);
        } else if (!full && swam) {
            remove(player, NeoForgeMod.SWIM_SPEED, SWIM_MODIFIER_ID);
            remove(player, Attributes.OXYGEN_BONUS, OXYGEN_MODIFIER_ID);
        }
        if (fly && !had) {
            flight.addOrUpdateTransientModifier(new AttributeModifier(FLIGHT_MODIFIER_ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
        } else if (!fly && had) {
            flight.removeModifier(FLIGHT_MODIFIER_ID);
            if (!player.mayFly()) {
                if (player.getAbilities().flying) {
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (!player.onGround()) player.setData(ModAttachments.SUPREME_SAFE_FALL, true);
            }
        }
        if (player.onGround() && player.getData(ModAttachments.SUPREME_SAFE_FALL)) {
            player.setData(ModAttachments.SUPREME_SAFE_FALL, false);
        }
    }

    private static void set(Player player, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation op) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
    }

    private static void remove(Player player, Holder<Attribute> attribute, Identifier id) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) instance.removeModifier(id);
    }

    /** A queda logo depois de perder o voo no ar não fere. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && player.getData(ModAttachments.SUPREME_SAFE_FALL)) {
            event.setDamageMultiplier(0f);
            player.setData(ModAttachments.SUPREME_SAFE_FALL, false);
        }
    }

    /** O golpe corpo a corpo deste atacante carrega os quatro elementos? */
    public static boolean fourBlows(Entity attacker) {
        return attacker instanceof Player player && hasFullSet(player);
    }

    /** As quatro guardiãs dão metade do dano em quem veste a Suprema completa (depois da armadura). */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!hasFullSet(event.getEntity())) return;
        if (isGuardian(event.getSource().getEntity()) || isGuardian(event.getSource().getDirectEntity())) {
            event.setNewDamage(event.getNewDamage() * GUARDIAN_DAMAGE_FACTOR);
        }
    }

    private static boolean isGuardian(Entity entity) {
        // a Cuca é chefe, mas a Suprema não corta o dano dela: a luta final é calibrada para a armadura
        return entity != null && !(entity instanceof com.terrabrasilis.cuca.CucaEntity)
                && entity.getType().builtInRegistryHolder().is(ModTags.Entities.BOSSES);
    }
}
