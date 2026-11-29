package com.terrabrasilis.curupira;

import com.terrabrasilis.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Lar do Curupira: o dia da última oferenda e o Curupira que mora aqui. */
public class CurupiraRootBlockEntity extends BlockEntity {
    private long lastOfferingDay = -1;
    private @Nullable UUID curupira;

    public CurupiraRootBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURUPIRA_ROOT.get(), pos, state);
    }

    public long getLastOfferingDay() {
        return lastOfferingDay;
    }

    public void setLastOfferingDay(long day) {
        lastOfferingDay = day;
        setChanged();
    }

    public @Nullable UUID getCurupira() {
        return curupira;
    }

    public void setCurupira(@Nullable UUID id) {
        curupira = id;
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("LastOfferingDay", lastOfferingDay);
        out.storeNullable("Curupira", UUIDUtil.CODEC, curupira);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        lastOfferingDay = in.getLongOr("LastOfferingDay", -1);
        curupira = in.read("Curupira", UUIDUtil.CODEC).orElse(null);
    }
}
