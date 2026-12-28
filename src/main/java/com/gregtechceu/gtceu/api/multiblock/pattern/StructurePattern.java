package com.gregtechceu.gtceu.api.multiblock.pattern;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.OriginOffset;
import com.gregtechceu.gtceu.api.multiblock.state.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import lombok.Getter;

public abstract class StructurePattern {

    @Getter
    protected final OriginOffset offset;
    @Getter
    protected final Char2ObjectMap<MultiPredicate> predicates;

    protected StructurePattern(Char2ObjectMap<MultiPredicate> predicates, OriginOffset offset) {
        this.predicates = predicates;
        this.offset = offset;
    }

    /**
     * Checks the pattern fast, this should always be preferred to checkPatternAt(...) for multiblock code.
     *
     * @param level         The world the multiblock is in.
     * @param patternState  The structure pattern state/context.
     * @param centerPos     The position of the controller.
     * @param frontFacing   The front facing of the controller, obtained via {@link MultiblockControllerMachine#getFrontFacing()}
     * @param upwardsFacing The up facing of the controller, obtained via {@link MultiblockControllerMachine#getUpwardsFacing()}
     * @param allowsFlip    Whether the multiblock allows flipping.
     *
     * @apiNote {@code allowsFlip} will edit the internal state of the pattern.
     *          Check whether it's valid before using other fields.
     */
    public void checkPatternFastAt(Level level, PatternState patternState, BlockPos centerPos,
                                   Direction frontFacing, Direction upwardsFacing, boolean allowsFlip) {
        if (checkCachedPattern(level, patternState)) {
            return;
        }

        boolean valid = checkPatternAt(level, patternState, centerPos, frontFacing, upwardsFacing, false);
        if (valid) {
            // reaching here means the cache failed or was empty
            patternState.setState(PatternState.CheckState.VALID_UNCACHED);
            patternState.setFlipped(false);
            return;
        }

        if (allowsFlip && patternState.shouldCheckFlip()) {
            valid = checkPatternAt(level, patternState, centerPos, frontFacing, upwardsFacing, true);
        }
        if (!valid) {
            // maybe empty the block info part of the cache?
            patternState.setState(PatternState.CheckState.INVALID_UNCACHED);
            return;
        }

        patternState.setState(PatternState.CheckState.VALID_UNCACHED);
        patternState.setFlipped(true);
    }

    protected boolean checkCachedPattern(Level level, PatternState patternState) {
        if (patternState.getCache().isEmpty()) {
            return false;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (var entry : patternState.getCache().long2ObjectEntrySet()) {
            pos.set(entry.getLongKey());

            BlockState state = level.getBlockState(pos);
            if (state != entry.getValue().getBlockState()) {
                return false;
            }

            BlockEntity cachedBlockEntity = entry.getValue().getBlockEntity();
            if (cachedBlockEntity != null) {
                BlockEntity actualBlockEntity = level.getBlockEntity(pos);
                if (actualBlockEntity != cachedBlockEntity) {
                    return false;
                }
            }
        }

        // this code isn't reached if the `break CACHE_INVALID` line(s) are reached
        if (patternState.hasErrors()) {
            patternState.setState(PatternState.CheckState.INVALID_CACHED);
        } else {
            patternState.setState(PatternState.CheckState.VALID_CACHED);
        }
        return true;
    }

    /**
     * Checks the whole pattern, ignoring the cache.
     *
     * @param level         The world the multiblock is in.
     * @param patternState  The structure pattern state/context.
     * @param centerPos     The position of the controller.
     * @param frontFacing   The front facing of the controller, obtained via
     *                      {@link MultiblockControllerMachine#getFrontFacing()}
     * @param upwardsFacing The up facing of the controller, obtained via
     *                      {@link MultiblockControllerMachine#getUpwardsFacing()}
     * @param isFlipped     Is the multiblock flipped or not.
     * @return Whether the check passed, in which case the context is mutated for returning from {@link #checkPatternFastAt}
     */
    protected abstract boolean checkPatternAt(Level level, PatternState patternState, BlockPos centerPos,
                                              Direction frontFacing, Direction upwardsFacing, boolean isFlipped);

    public abstract StructureHelper createStructureHelper();

    public abstract StructureHelper createStructureHelperFromSchemaInfo(MultiblockSchemaInfo info);

    public void moveOffset(RelativeDirection dir, int amount) {
        getOffset().move(dir, amount);
    }

    public void moveOffset(RelativeDirection dir) {
        getOffset().move(dir);
    }

    public abstract PatternState createPattern();
}
