package com.gregtechceu.gtceu.api.multiblock.pattern;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.OriginOffset;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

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
    public abstract void checkPatternFastAt(Level level, PatternState patternState, BlockPos centerPos,
                                            Direction frontFacing, Direction upwardsFacing, boolean allowsFlip);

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

    public void moveOffset(RelativeDirection dir, int amount) {
        getOffset().move(dir, amount);
    }

    public void moveOffset(RelativeDirection dir) {
        getOffset().move(dir);
    }
}
