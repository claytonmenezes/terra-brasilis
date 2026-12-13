package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        ModItems.NIOBIUM_STEEL_EQUIPMENT.forEach(i -> tag(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL).add(key(i)));
        tag(ItemTags.SWORDS).add(key(ModItems.NIOBIUM_STEEL_SWORD), key(ModItems.NIOBIUM_STEEL_MACHETE));
        tag(ItemTags.SHOVELS).add(key(ModItems.NIOBIUM_STEEL_SHOVEL));
        tag(ItemTags.PICKAXES).add(key(ModItems.NIOBIUM_STEEL_PICKAXE));
        tag(ItemTags.AXES).add(key(ModItems.NIOBIUM_STEEL_AXE));
        tag(ItemTags.HOES).add(key(ModItems.NIOBIUM_STEEL_HOE));
        tag(ItemTags.HEAD_ARMOR).add(key(ModItems.NIOBIUM_STEEL_HELMET));
        tag(ItemTags.CHEST_ARMOR).add(key(ModItems.NIOBIUM_STEEL_CHESTPLATE));
        tag(ItemTags.LEG_ARMOR).add(key(ModItems.NIOBIUM_STEEL_LEGGINGS));
        tag(ItemTags.FOOT_ARMOR).add(key(ModItems.NIOBIUM_STEEL_BOOTS));
        ModItems.NIOBIUM_STEEL_ARMOR.forEach(i -> tag(ItemTags.TRIMMABLE_ARMOR).add(key(i)));
        tag(ItemTags.HEAD_ARMOR).add(key(ModItems.SUPREME_HELMET));
        tag(ItemTags.CHEST_ARMOR).add(key(ModItems.SUPREME_CHESTPLATE));
        tag(ItemTags.LEG_ARMOR).add(key(ModItems.SUPREME_LEGGINGS));
        tag(ItemTags.FOOT_ARMOR).add(key(ModItems.SUPREME_BOOTS));
        tag(ItemTags.BEACON_PAYMENT_ITEMS).add(key(ModItems.NIOBIUM_STEEL_INGOT));
        tag(ModTags.Items.CURIOS_HEAD).add(key(ModItems.SACI_HAT));
        tag(ModTags.Items.NIOBIUM_STEEL_REPAIR).add(key(ModItems.NIOBIUM_STEEL_INGOT));
        tag(ModTags.Items.ORES_NIOBIUM).add(key(ModItems.NIOBIUM_ORE), key(ModItems.DEEPSLATE_NIOBIUM_ORE));
        tag(ModTags.Items.C_ORES).addTag(ModTags.Items.ORES_NIOBIUM);
        tag(ModTags.Items.RAW_MATERIALS_NIOBIUM).add(key(ModItems.RAW_NIOBIUM));
        tag(Tags.Items.RAW_MATERIALS).addTag(ModTags.Items.RAW_MATERIALS_NIOBIUM);
        tag(ModTags.Items.INGOTS_NIOBIUM).add(key(ModItems.NIOBIUM_INGOT));
        tag(ModTags.Items.INGOTS_NIOBIUM_STEEL).add(key(ModItems.NIOBIUM_STEEL_INGOT));
        tag(Tags.Items.INGOTS).addTag(ModTags.Items.INGOTS_NIOBIUM).addTag(ModTags.Items.INGOTS_NIOBIUM_STEEL);
        tag(ModTags.Items.STORAGE_BLOCKS_RAW_NIOBIUM).add(key(ModItems.RAW_NIOBIUM_BLOCK));
        tag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM).add(key(ModItems.NIOBIUM_BLOCK));
        tag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM_STEEL).add(key(ModItems.NIOBIUM_STEEL_BLOCK));
        tag(ModTags.Items.GEMS_TOPAZ).add(key(ModItems.TOPAZ));
        tag(Tags.Items.GEMS).addTag(ModTags.Items.GEMS_TOPAZ);
        tag(ModTags.Items.ORES_TOPAZ).add(key(ModItems.TOPAZ_ORE));
        tag(ModTags.Items.C_ORES).addTag(ModTags.Items.ORES_TOPAZ);
        tag(ModTags.Items.STORAGE_BLOCKS_TOPAZ).add(key(ModItems.TOPAZ_BLOCK));
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_TOPAZ);
        tag(ModTags.Items.GEMS_ALEXANDRITE).add(key(ModItems.ALEXANDRITE));
        tag(Tags.Items.GEMS).addTag(ModTags.Items.GEMS_ALEXANDRITE);
        tag(ModTags.Items.ORES_ALEXANDRITE).add(key(ModItems.ALEXANDRITE_ORE), key(ModItems.DEEPSLATE_ALEXANDRITE_ORE));
        tag(ModTags.Items.C_ORES).addTag(ModTags.Items.ORES_ALEXANDRITE);
        tag(ModTags.Items.STORAGE_BLOCKS_ALEXANDRITE).add(key(ModItems.ALEXANDRITE_BLOCK));
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_ALEXANDRITE);
        tag(ModTags.Items.GEMS_OPAL).add(key(ModItems.OPAL));
        tag(Tags.Items.GEMS).addTag(ModTags.Items.GEMS_OPAL);
        tag(ModTags.Items.ORES_OPAL).add(key(ModItems.OPAL_ORE), key(ModItems.DEEPSLATE_OPAL_ORE));
        tag(ModTags.Items.C_ORES).addTag(ModTags.Items.ORES_OPAL);
        tag(ModTags.Items.STORAGE_BLOCKS_OPAL).add(key(ModItems.OPAL_BLOCK));
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_OPAL);
        tag(ModTags.Items.GEMS_TOURMALINE).add(key(ModItems.TOURMALINE));
        tag(Tags.Items.GEMS).addTag(ModTags.Items.GEMS_TOURMALINE);
        tag(ModTags.Items.STORAGE_BLOCKS_TOURMALINE).add(key(ModItems.TOURMALINE_BLOCK));
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_TOURMALINE);
        tag(ModTags.Items.TOBACCO_LEAVES).add(key(net.minecraft.world.item.Items.FERN.builtInRegistryHolder()), key(net.minecraft.world.item.Items.LARGE_FERN.builtInRegistryHolder()),
                key(net.minecraft.world.item.Items.DEAD_BUSH.builtInRegistryHolder()), key(net.minecraft.world.item.Items.DRIED_KELP.builtInRegistryHolder())).addTag(ItemTags.LEAVES);
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_RAW_NIOBIUM)
                .addTag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM).addTag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM_STEEL);
    }

    private static <T> net.minecraft.resources.ResourceKey<T> key(net.minecraft.core.Holder<T> holder) {
        return holder.unwrapKey().orElseThrow();
    }
}
