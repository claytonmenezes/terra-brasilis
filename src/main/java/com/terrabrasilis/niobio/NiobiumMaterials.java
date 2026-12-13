package com.terrabrasilis.niobio;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModTags;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Aço de Nióbio: entre ferro e diamante, com encantabilidade maior que ambos. */
public final class NiobiumMaterials {
    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, TerraBrasilis.id("niobium_steel"));

    /** Minera o mesmo que o ferro (não minera obsidiana); durabilidade 750, velocidade 7, bônus de dano 2.5, encantabilidade 16. */
    public static final ToolMaterial TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 750, 7.0f, 2.5f, 16, ModTags.Items.NIOBIUM_STEEL_REPAIR);

    /** Multiplicador 24; defesa 2/7/6/2 (17 no set); encantabilidade 12; toughness 1. */
    public static final ArmorMaterial ARMOR = new ArmorMaterial(
            24,
            Map.of(ArmorType.BOOTS, 2, ArmorType.LEGGINGS, 6, ArmorType.CHESTPLATE, 7, ArmorType.HELMET, 2, ArmorType.BODY, 7),
            12,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0f,
            0.0f,
            ModTags.Items.NIOBIUM_STEEL_REPAIR,
            ASSET);

    public static final ResourceKey<EquipmentAsset> SUPREME_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, TerraBrasilis.id("supreme"));

    /** Armadura Suprema: defesa 4/9/7/4 (24 no set), dureza 4 e resistência a empurrão 0,15 por peça. Não quebra. */
    public static final ArmorMaterial SUPREME_ARMOR = new ArmorMaterial(
            40,
            Map.of(ArmorType.BOOTS, 4, ArmorType.LEGGINGS, 7, ArmorType.CHESTPLATE, 9, ArmorType.HELMET, 4, ArmorType.BODY, 9),
            15,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.0f,
            0.15f,
            ModTags.Items.NIOBIUM_STEEL_REPAIR,
            SUPREME_ASSET);

    private NiobiumMaterials() {}
}
