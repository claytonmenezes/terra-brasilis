package com.terrabrasilis.gametest;

import com.terrabrasilis.curupira.CurupiraRootBlockEntity;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Curupira: blocos, oferenda, aparição, barra de ira e luta. */
final class CurupiraTests {
    private CurupiraTests() {}

    static void register() {
        ModGameTests.test("offering_basket_recipe", h -> {
            ItemStack out = RecipeTests.craft(h, 3, 2, Items.HONEY_BOTTLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES,
                    Items.WHEAT_SEEDS, Items.BREAD, Items.AIR).orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.OFFERING_BASKET.get()), "mel + frutinhas + frutinhas brilhantes + semente + pão → cesta, deu " + out);
            h.assertValueEqual(new ItemStack(ModItems.OFFERING_BASKET.get()).getMaxStackSize(), 1, "não empilha");
            h.succeed();
        });
        ModGameTests.test("footprint_no_collision_no_drop", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_FOOTPRINT.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
            var state = h.getBlockState(pos);
            h.assertTrue(state.getCollisionShape(h.getLevel(), h.absolutePos(pos), CollisionContext.empty()).isEmpty(), "sem colisão");
            var player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 2));
            player.gameMode.destroyBlock(h.absolutePos(pos));
            h.assertValueEqual(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(pos)).inflate(2)).size(), 0, "não dropa");
            h.assertFalse(Blocks.STONE.defaultBlockState().canBeReplaced(), "sanidade");
            h.succeed();
        });
        ModGameTests.test("root_unbreakable_survival", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_ROOT.get());
            h.assertTrue(h.getBlockState(pos).getDestroySpeed(h.getLevel(), h.absolutePos(pos)) < 0, "inquebrável em sobrevivência");
            h.succeed();
        });
        ModGameTests.test("root_offering_day_saved", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_ROOT.get());
            CurupiraRootBlockEntity root = (CurupiraRootBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(pos));
            h.assertValueEqual(root.getLastOfferingDay(), -1L, "começa sem oferenda");
            UUID id = UUID.randomUUID();
            root.setLastOfferingDay(5);
            root.setCurupira(id);
            var registries = h.getLevel().registryAccess();
            var tag = root.saveWithFullMetadata(registries);
            var copy = (CurupiraRootBlockEntity) BlockEntity.loadStatic(h.absolutePos(pos), h.getBlockState(pos), tag, registries);
            h.assertValueEqual(copy.getLastOfferingDay(), 5L, "dia salvo");
            h.assertValueEqual(copy.getCurupira(), id, "Curupira salvo");
            h.succeed();
        });
    }
}
