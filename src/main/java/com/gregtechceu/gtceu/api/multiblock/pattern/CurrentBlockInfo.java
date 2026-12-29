package com.gregtechceu.gtceu.api.multiblock.pattern;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Objects;

public class CurrentBlockInfo {

    @Setter
    @Getter
    protected @Nullable Level level;
    @Getter
    private BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    @Getter
    private @Nullable BlockState blockState;
    private @Nullable WeakReference<BlockEntity> blockEntityReference;
    private boolean resolvedBlockEntity;

    public BlockState retrieveCurrentBlockState() {
        if (this.blockState == null && level != null) {
            this.blockState = level.getBlockState(pos);
        }
        Objects.requireNonNull(blockState, String.format("Failed to retrieve block state at %s", pos));
        return blockState;
    }

    public @Nullable WeakReference<BlockEntity> retrieveCurrentBlockEntityReference() {
        BlockState state = retrieveCurrentBlockState();
        if (!state.hasBlockEntity()) {
            return null;
        }
        // noinspection DataFlowIssue -- "Using a null obj returns true if the reference object has been cleared."
        if (!resolvedBlockEntity && level != null && (blockEntityReference == null || blockEntityReference.refersTo(null))) {
            blockEntityReference = new WeakReference<>(level.getBlockEntity(pos));
            resolvedBlockEntity = true;
        }
        return blockEntityReference;
    }

    public void setCurrentPos(BlockPos pos) {
        this.pos.set(pos);
        updateStateAndEntity();
    }

    public BlockPos getBlockPos() {
        return pos;
    }

    private void updateStateAndEntity() {
        if (level == null) {
            GTCEu.LOGGER.error("Level is null in CurrentBlockInfo");
            return;
        }
        blockState = level.getBlockState(pos);
        blockEntityReference = new WeakReference<>(level.getBlockEntity(pos));
        resolvedBlockEntity = true;
    }

    public CurrentBlockInfo shallowCopy() {
        CurrentBlockInfo ret = new CurrentBlockInfo();
        ret.level = level;
        ret.pos = pos;
        ret.blockState = blockState;
        ret.blockEntityReference = blockEntityReference;
        return ret;
    }
}
