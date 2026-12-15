package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModDataComponents;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.List;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, TerraBrasilis.MOD_ID);
    }

    /**
     * Modelo 3D nas mãos (gerado por art/gen_tools_3d.py em models/item/<id>_in_hand.json)
     * e ícone 2D no inventário/chão/moldura (mesmo esquema da luneta vanilla).
     */
    private static void generate3dInHand(ItemModelGenerators items, Item item) {
        items.itemModelOutput.accept(item, inHandModel(items, item, ""));
    }

    /** 3D na mão + ícone 2D, na variante {@code suffix} ("" = nióbio, "_fire" = fogo). */
    private static ItemModel.Unbaked inHandModel(ItemModelGenerators items, Item item, String suffix) {
        ItemModel.Unbaked flat = ItemModelUtils.plainModel(items.createFlatItemModel(item, suffix, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked inHand = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_in_hand" + suffix));
        return ItemModelUtils.select(new DisplayContext(), inHand,
                ItemModelUtils.when(List.of(ItemDisplayContext.GUI, ItemDisplayContext.GROUND,
                        ItemDisplayContext.FIXED, ItemDisplayContext.ON_SHELF), flat));
    }

    /** Ferramenta com elemento: o visual troca conforme o componente {@code terrabrasilis:element}. */
    private static void generateElementalTool(ItemModelGenerators items, Item item) {
        items.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ModDataComponents.ELEMENT.get()),
                inHandModel(items, item, ""), ItemModelUtils.when(Element.FIRE, inHandModel(items, item, "_fire")),
                ItemModelUtils.when(Element.WATER, inHandModel(items, item, "_water")),
                ItemModelUtils.when(Element.MATA, inHandModel(items, item, "_mata")),
                ItemModelUtils.when(Element.AIR, inHandModel(items, item, "_air"))));
    }

    /** Peça de armadura com elemento: só o ícone troca aqui (a textura vestida troca no renderer). */
    private static void generateElementalArmorIcon(ItemModelGenerators items, Item item) {
        items.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ModDataComponents.ELEMENT.get()),
                ItemModelUtils.plainModel(items.createFlatItemModel(item, "", ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.when(Element.FIRE, ItemModelUtils.plainModel(items.createFlatItemModel(item, "_fire", ModelTemplates.FLAT_ITEM))),
                ItemModelUtils.when(Element.WATER, ItemModelUtils.plainModel(items.createFlatItemModel(item, "_water", ModelTemplates.FLAT_ITEM))),
                ItemModelUtils.when(Element.MATA, ItemModelUtils.plainModel(items.createFlatItemModel(item, "_mata", ModelTemplates.FLAT_ITEM))),
                ItemModelUtils.when(Element.AIR, ItemModelUtils.plainModel(items.createFlatItemModel(item, "_air", ModelTemplates.FLAT_ITEM)))));
    }

    /**
     * Alexandrita muda de cor: verde de dia, vermelha à noite. O valor de {@code minecraft:time} (daytime) é 0 ao
     * meio-dia e 0,5 à meia-noite, como no relógio: noite = [0,25; 0,75).
     */
    private static void alexandriteByTime(ItemModelGenerators items) {
        var time = new net.minecraft.client.renderer.item.properties.numeric.Time(false,
                net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource.DAYTIME);
        var gem = ModItems.ALEXANDRITE.get();
        var gemDay = ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(gem, "_day"),
                TextureMapping.layer0(new net.minecraft.client.resources.model.sprite.Material(TerraBrasilis.id("item/alexandrite_day"))), items.modelOutput));
        var gemNight = ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(gem, "_night"),
                TextureMapping.layer0(new net.minecraft.client.resources.model.sprite.Material(TerraBrasilis.id("item/alexandrite_night"))), items.modelOutput));
        items.itemModelOutput.accept(gem, ItemModelUtils.rangeSelect(time, gemDay,
                ItemModelUtils.override(gemNight, 0.25f), ItemModelUtils.override(gemDay, 0.75f)));
        var block = ModItems.ALEXANDRITE_BLOCK.get();
        var blockDay = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModBlocks.ALEXANDRITE_BLOCK.get()));
        var blockNight = ItemModelUtils.plainModel(ModelTemplates.CUBE_ALL.create(ModelLocationUtils.getModelLocation(block, "_night"),
                TextureMapping.cube(new net.minecraft.client.resources.model.sprite.Material(TerraBrasilis.id("block/alexandrite_block_night"))), items.modelOutput));
        items.itemModelOutput.accept(block, ItemModelUtils.rangeSelect(time, blockDay,
                ItemModelUtils.override(blockNight, 0.25f), ItemModelUtils.override(blockDay, 0.75f)));
    }

    /**
     * Bússola da Cuca: a agulha segue o alvo gravado no rastreador de magnetita. Arte provisória: os 32 quadros da
     * bússola do próprio jogo (referenciados, não copiados).
     */
    private static void cucaCompass(ItemModelGenerators items) {
        List<net.minecraft.client.renderer.item.RangeSelectItemModel.Entry> frames = new java.util.ArrayList<>();
        java.util.function.IntFunction<ItemModel.Unbaked> frame = i -> ItemModelUtils.plainModel(
                net.minecraft.resources.Identifier.withDefaultNamespace(String.format("item/compass_%02d", i)));
        frames.add(ItemModelUtils.override(frame.apply(16), 0.0f));
        for (int i = 1; i < 32; i++) frames.add(ItemModelUtils.override(frame.apply(Math.floorMod(i - 16, 32)), i - 0.5f));
        frames.add(ItemModelUtils.override(frame.apply(16), 31.5f));
        items.itemModelOutput.accept(ModItems.CUCA_COMPASS.get(), ItemModelUtils.rangeSelect(
                new net.minecraft.client.renderer.item.properties.numeric.CompassAngle(true,
                        net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.LODESTONE), 32.0f, frames));
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        ModBlocks.all().forEach(b -> blocks.createTrivialCube(b.get()));
        blocks.createTrivialCube(ModBlocks.TOPAZ_ORE.get());
        blocks.createTrivialCube(ModBlocks.ALEXANDRITE_ORE.get());
        blocks.createTrivialCube(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE.get());
        blocks.createTrivialCube(ModBlocks.ALEXANDRITE_BLOCK.get());
        alexandriteByTime(items);
        blocks.createTrivialCube(ModBlocks.OPAL_ORE.get());
        blocks.createTrivialCube(ModBlocks.DEEPSLATE_OPAL_ORE.get());
        blocks.createTrivialCube(ModBlocks.OPAL_BLOCK.get());
        blocks.createTrivialCube(ModBlocks.FOUR_FORGE.get());
        items.generateFlatItem(ModItems.OPAL.get(), ModelTemplates.FLAT_ITEM);
        blocks.createTrivialCube(ModBlocks.CURUPIRA_ROOT.get());
        // o modelo do caldeirão é gerado por art/gen_cuca_icons.py (models/block/cuca_cauldron.json); aqui só o estado
        blocks.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(ModBlocks.CUCA_CAULDRON.get(),
                BlockModelGenerators.plainVariant(com.terrabrasilis.TerraBrasilis.id("block/cuca_cauldron"))));
        // o modelo da Cabeça é escrito à mão (models/block/cuca_head.json); aqui só o estado e o item
        var headModel = com.terrabrasilis.TerraBrasilis.id("block/cuca_head");
        blocks.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(ModBlocks.CUCA_HEAD.get(),
                BlockModelGenerators.plainVariant(headModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        items.itemModelOutput.accept(ModItems.CUCA_HEAD.get(), ItemModelUtils.plainModel(headModel));
        items.generateFlatItem(ModItems.CUCA_SCALE.get(), ModelTemplates.FLAT_ITEM);
        var footprint = ModBlocks.CURUPIRA_FOOTPRINT.get();
        var footprintModel = ModelTemplates.CARPET.create(footprint, TextureMapping.wool(footprint), blocks.modelOutput);
        blocks.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(footprint,
                BlockModelGenerators.plainVariant(footprintModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        items.generateFlatItem(ModItems.OFFERING_BASKET.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.ROPE_TOBACCO.get(), ModelTemplates.FLAT_ITEM);
        blocks.createTrivialCube(ModBlocks.TOPAZ_BLOCK.get());
        blocks.createAmethystCluster(ModBlocks.TOPAZ_CLUSTER.get());
        blocks.createTrivialCube(ModBlocks.TOURMALINE_BLOCK.get());
        blocks.createTrivialCube(ModBlocks.TOURMALINE_GRAVEL.get());
        blocks.createAmethystCluster(ModBlocks.TOURMALINE_CLUSTER.get());
        // crosta de lava: um cubo por estágio de rachadura (como o gelo do Passos Gelados)
        var crust = ModBlocks.LAVA_CRUST.get();
        blocks.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(crust).with(
                net.minecraft.client.data.models.blockstates.PropertyDispatch.initial(com.terrabrasilis.elemento.LavaCrustBlock.AGE)
                        .generate(age -> BlockModelGenerators.plainVariant(
                                blocks.createSuffixedVariant(crust, "_" + age, ModelTemplates.CUBE_ALL, TextureMapping::cube)))));
        items.itemModelOutput.accept(ModItems.TOURMALINE_CLUSTER.get(), ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(
                ModelLocationUtils.getModelLocation(ModItems.TOURMALINE_CLUSTER.get()),
                TextureMapping.layer0(ModBlocks.TOURMALINE_CLUSTER.get()), items.modelOutput)));
        items.generateFlatItem(ModItems.TOURMALINE.get(), ModelTemplates.FLAT_ITEM);
        // ícone do cristal: plano, com a própria textura do bloco (como o cristal de ametista vanilla)
        items.itemModelOutput.accept(ModItems.TOPAZ_CLUSTER.get(), ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(
                ModelLocationUtils.getModelLocation(ModItems.TOPAZ_CLUSTER.get()),
                TextureMapping.layer0(ModBlocks.TOPAZ_CLUSTER.get()), items.modelOutput)));
        items.generateFlatItem(ModItems.RAW_NIOBIUM.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.NIOBIUM_INGOT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.NIOBIUM_STEEL_INGOT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.TOPAZ.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.BOITATA_EYE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.IARA_COMB.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.CURUPIRA_SEED.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.MATINTA_FEATHER.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.HEART_OF_THE_FOUR.get(), ModelTemplates.FLAT_ITEM);
        cucaCompass(items);
        ModItems.SUPREME_ARMOR.forEach(i -> items.generateFlatItem(i.get(), ModelTemplates.FLAT_ITEM));
        ModItems.NIOBIUM_STEEL_TOOLS.forEach(i -> generateElementalTool(items, i.get()));
        items.generateFlatItem(ModItems.SACI_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.BOITATA_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.IARA_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.CURUPIRA_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.MATINTA_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.SACI_BOTTLE.get(), ModelTemplates.FLAT_ITEM);
        generate3dInHand(items, ModItems.SACI_HAT.get()); // 3D na cabeça (Curios) e na mão
        // peneira: 3D na mão, no chão e voando (o arremesso usa o contexto GROUND); ícone 2D só no inventário/moldura
        Item sieve = ModItems.SIEVE.get();
        items.itemModelOutput.accept(sieve, ItemModelUtils.select(new DisplayContext(),
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(sieve, "_in_hand")),
                ItemModelUtils.when(List.of(ItemDisplayContext.GUI, ItemDisplayContext.FIXED, ItemDisplayContext.ON_SHELF),
                        ItemModelUtils.plainModel(items.createFlatItemModel(sieve, "", ModelTemplates.FLAT_ITEM)))));
        ModItems.NIOBIUM_STEEL_ARMOR.forEach(i -> generateElementalArmorIcon(items, i.get()));
    }
}
