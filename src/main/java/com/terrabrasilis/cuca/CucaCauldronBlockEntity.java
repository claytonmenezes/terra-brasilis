package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** O coração do covil: sabe onde é o salão e (nas próximas tarefas) em que pé está a luta. */
public class CucaCauldronBlockEntity extends BlockEntity {
    public CucaCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUCA_CAULDRON.get(), pos, state);
    }

    /** O volume do salão em volta deste caldeirão. */
    public AABB arena() {
        return CucaLair.arenaBox(worldPosition);
    }
}
