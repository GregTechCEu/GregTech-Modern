package com.gregtechceu.gtceu.api.multiblock.pattern;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.OriginOffset;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.PredicateResult;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.ints.IntList;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExpandablePattern implements IBlockPattern {

    @FunctionalInterface
    public interface BoundsProvider {

        @Nullable
        IntList apply(Level level, BlockPos.MutableBlockPos pos, Direction front, Direction upwards);

        BoundsProvider EMPTY = (l, p, f, u) -> new IntArrayList(new int[] { 0, 0, 0, 0, 0, 0 });
    }

    @FunctionalInterface
    public interface BoundsConstraintProvider {

        List<IntIntPair> apply();
    }

    public interface PredicateProvider {

        char getPredicateKey(BlockPos pos, List<Integer> list);
    }

    protected final BoundsProvider boundsProvider;
    @Getter
    @Setter
    protected @Nullable BoundsConstraintProvider boundsConstraints = null;
    @Getter
    protected final PredicateProvider predicateProvider;
    @Getter
    protected final OriginOffset offset = new OriginOffset();

    @Getter
    private final Char2ObjectMap<MultiPredicate> symbolMap;
    @Getter
    protected final RelativeDirection[] directions;

    public ExpandablePattern(BoundsProvider boundsProvider,
                             PredicateProvider predicateProvider,
                             Char2ObjectMap<MultiPredicate> symbolMap, RelativeDirection[] directions) {
        this.boundsProvider = boundsProvider;
        this.predicateProvider = predicateProvider;
        this.symbolMap = symbolMap;
        this.directions = directions;
    }

    @Override
    public Char2ObjectMap<MultiPredicate> getPredicates() {
        return symbolMap;
    }

    @Override
    public void checkPatternFastAt(Level level, PatternState patternState, BlockPos centerPos, Direction frontFacing,
                                   Direction upwardsFacing, boolean allowsFlip) {
        if (!patternState.getCache().isEmpty()) {
            boolean pass = true;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (var entry : patternState.getCache().long2ObjectEntrySet()) {
                pos.set(entry.getLongKey());
                BlockState state = level.getBlockState(pos);

                if (state != entry.getValue().getBlockState()) {
                    pass = false;
                    break;
                }

                BlockEntity cachedBE = entry.getValue().getBlockEntity();
                if (cachedBE != null) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be != cachedBE) {
                        pass = false;
                        break;
                    }
                }
            }
            if (pass) {
                if (patternState.hasErrors()) {
                    patternState.setState(PatternState.CheckState.INVALID_CACHED);
                } else {
                    patternState.setState(PatternState.CheckState.VALID_CACHED);
                }

                return;
            }
        }

        patternState.setFlipped(false);
        boolean valid = checkPatternAt(level, patternState, centerPos, frontFacing, upwardsFacing, false);
        if (valid) {
            patternState.setState(PatternState.CheckState.VALID_UNCACHED);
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

    @Override
    public boolean checkPatternAt(Level level, PatternState patternState, BlockPos centerPos, Direction frontFacing,
                                  Direction upwardsFacing,
                                  boolean isFlipped) {
        List<Integer> bounds = boundsProvider.apply(level, centerPos.mutable(), frontFacing, upwardsFacing);
        if (bounds.isEmpty()) return false;

        PredicateContext context = patternState.resetContext(false);

        if (!isFlipped) {
            patternState.clearErrors();
        }

        BlockPos.MutableBlockPos negCorner = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos posCorner = new BlockPos.MutableBlockPos();

        Direction[] absolutes = new Direction[3];

        for (int i = 0; i < 3; i++) {
            RelativeDirection selected = directions[i];

            absolutes[i] = selected.getRelativeFacing(frontFacing, upwardsFacing, isFlipped);

            if (i == 0) {
                negCorner.setX(-bounds.get(selected.oppositeOrdinal()));
                posCorner.setX(bounds.get(selected.ordinal()));
            } else if (i == 1) {
                negCorner.setY(-bounds.get(selected.oppositeOrdinal()));
                posCorner.setY(bounds.get(selected.ordinal()));
            } else {
                negCorner.setZ(-bounds.get(selected.oppositeOrdinal()));
                posCorner.setZ(bounds.get(selected.ordinal()));
            }
        }

        context.updateLevel(level);

        BlockPos.MutableBlockPos translation = centerPos.mutable();

        // SOUTH, UP, EAST means point is +z, line is +y, plane is +x. this basically means the x val of the iter is
        // aisle count, y is str count, and z is char count.
        Set<MultiPredicate> visited = new HashSet<>();
        for (var pos : BlockPos.betweenClosed(negCorner, posCorner)) {
            BlockPos.MutableBlockPos mPos = pos.mutable();
            char key = predicateProvider.getPredicateKey(mPos, bounds);
            MultiPredicate multiPredicate = this.symbolMap.get(key);

            if (visited.add(multiPredicate)) {
                multiPredicate.resetLogic();
            }

            // this basically reshuffles the coordinates into absolute form from relative form
            mPos.set(BlockPos.ZERO).move(absolutes[0], pos.getX()).move(absolutes[1], pos.getY()).move(absolutes[2],
                    pos.getZ());
            // translate from the origin to the center
            mPos = mPos.offset(translation).mutable();
            context.updatePos(mPos);

            if (!multiPredicate.isAny()) patternState.updateCache();

            // state check
            PredicateResult result = multiPredicate.getPredicateAtPos(context);

            // all predicates failed
            if (!result.hasMatched()) {
                multiPredicate.onError(context);
                context.commitSliceErrors(); // this is actually global errors, not slice
                return false;
            }

            // max count checks
            if (!result.testMaxCount(context)) {
                context.commitSliceErrors(); // this is actually global errors, not slice
                return false;
            }
        }

        for (MultiPredicate multiPredicate : visited) {
            if (!multiPredicate.postGlobalTest(context)) {
                context.commitSliceErrors();
                return false;
            }
        }

        patternState.clearErrors();
        return true;
    }

    @Override
    public AbstractStructureHelper createStructureHelper() {
        IntList dims = new IntArrayList();
        if (getBoundsConstraints() != null) {
            getBoundsConstraints().apply().stream()
                    .mapToInt(Pair::left)
                    .forEach(dims::add);
        }
        return AbstractStructureHelper.expandable(dims);
    }

    @Override
    public AbstractStructureHelper createStructureHelperFromSchemaInfo(MultiblockSchemaInfo info) {
        IntList dims = new IntArrayList();

        if (getBoundsConstraints() != null) {
            List<IntIntPair> constraints = getBoundsConstraints().apply();

            if (info.getUserDimensions().isEmpty()) {
                constraints.stream()
                        .mapToInt(Pair::left)
                        .forEach(info.getUserDimensions()::add);
            }

            IntList userDims = info.getUserDimensions();
            for (int i = 0; i < constraints.size(); i++) {
                IntIntPair bounds = constraints.get(i);
                int dim = i < userDims.size() ? userDims.getInt(i) : bounds.leftInt();
                dims.add(Mth.clamp(dim, bounds.leftInt(), bounds.rightInt()));
            }
        }

        return AbstractStructureHelper.expandable(dims);
    }
}
