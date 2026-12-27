package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class StructureHelper {

    public static final Direction[] DIRECTIONS_IN_ORDER = { Direction.NORTH, Direction.SOUTH, Direction.WEST,
            Direction.EAST, Direction.UP, Direction.DOWN };

    protected @Nullable Block controllerBlock;

    public static StructureHelper blockPattern(Int2IntMap sliceRepeats) {
        return new BlockPatternStructureHelper(sliceRepeats);
    }

    public static StructureHelper expandable(IntList sliceRepeats) {
        return new ExpandableStructureHelper(sliceRepeats);
    }

    public void populate(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure, StructurePattern pattern,
                         @Nullable Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                         Direction frontFacing, Direction upFacing, boolean isFlipped) {
        setup(pattern, frontFacing, upFacing, isFlipped, info.isIgnorePreviewCount());

        Char2ObjectMap<MultiPredicate> sortedPredicates = sortPredicatesForPreferences(pattern.getPredicates(), info.getBlockPreferences());
        if (userBlockPreferences != null && !userBlockPreferences.isEmpty()) {
            populateWithUserBlockPreferences(info, resultStructure, pattern, sortedPredicates, userBlockPreferences,
                    frontFacing, upFacing, isFlipped);
        }
        populateFromPattern(info, resultStructure, pattern, sortedPredicates, frontFacing, upFacing, isFlipped);
        fixRotationsAndFacing(resultStructure, frontFacing, upFacing, this.controllerBlock);
    }

    protected void setup(StructurePattern pattern, Direction frontFacing, Direction upFacing, boolean isFlipped,
                         boolean ignorePreviewCount) {}

    protected abstract void populateWithUserBlockPreferences(MultiblockSchemaInfo info,
                                                             Map<BlockPos, BlockInfo> resultStructure,
                                                             StructurePattern pattern,
                                                             Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                             Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                                                             Direction frontFacing, Direction upFacing,
                                                             boolean isFlipped);

    protected abstract void populateFromPattern(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                                StructurePattern pattern, Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                Direction frontFacing, Direction upFacing, boolean isFlipped);

    public abstract @Nullable Character getPredicateCharFromPos(StructurePattern pattern, BlockPos pos,
                                                                Direction frontFacing, Direction upFacing, boolean isFlipped);

    public MultiPredicate getPredicateFromPos(StructurePattern pattern, BlockPos pos,
                                              Direction frontFacing, Direction upFacing, boolean isFlipped) {
        Character predicateChar = getPredicateCharFromPos(pattern, pos, frontFacing, upFacing, isFlipped);
        if (predicateChar == null) return Predicates.any();
        return pattern.getPredicates().get(predicateChar.charValue());
    }

    /**
     * {@return sorted copy of {@code predicate} or {@code null} if sorting couldn't be done.}
     */
    private @Nullable MultiPredicate sortPredicateRecursive(MultiPredicate predicate, BlockInfo preference) {
        // Matching predicates go first, both groups keep their relative ordering
        List<BasePredicate> matchingPredicates = new ArrayList<>();
        List<BasePredicate> otherPredicates = new ArrayList<>();
        for (BasePredicate basePredicate : predicate.predicates()) {
            if (basePredicate.getCandidates().contains(preference)) {
                matchingPredicates.add(basePredicate);
            } else {
                otherPredicates.add(basePredicate);
            }
        }
        if (!matchingPredicates.isEmpty()) {
            matchingPredicates.addAll(otherPredicates);
            return predicate.copyWithContents(predicate.children(), matchingPredicates);
        }

        // Matching children are replaced by their sorted versions and go first
        List<MultiPredicate> matchingChildren = new ArrayList<>();
        List<MultiPredicate> otherChildren = new ArrayList<>();
        for (MultiPredicate child : predicate.children()) {
            MultiPredicate sortedChild = sortPredicateRecursive(child, preference);
            if (sortedChild != null) {
                matchingChildren.add(sortedChild);
            } else {
                otherChildren.add(child);
            }
        }
        if (!matchingChildren.isEmpty()) {
            matchingChildren.addAll(otherChildren);
            return predicate.copyWithContents(matchingChildren, predicate.predicates());
        }
        return null;
    }

    private Char2ObjectMap<MultiPredicate> sortPredicatesForPreferences(Char2ObjectMap<MultiPredicate> predicates,
                                                                        Char2ObjectMap<BlockInfo> preferences) {
        if (preferences.isEmpty()) return predicates;

        Char2ObjectMap<MultiPredicate> sortedMap = new Char2ObjectOpenHashMap<>(predicates.size());
        for (var entry : predicates.char2ObjectEntrySet()) {
            char key = entry.getCharKey();
            MultiPredicate predicate = entry.getValue().deepCopy();
            BlockInfo preference = preferences.get(key);
            // noinspection ConstantConditions - preferences.get returns null when entry isn't present
            if (preference != null) {
                MultiPredicate sorted = sortPredicateRecursive(predicate, preference);
                if (sorted != null) {
                    predicate = sorted;
                }
            }
            sortedMap.put(key, predicate);
        }
        return sortedMap;
    }

    protected static void fixRotationsAndFacing(Map<BlockPos, BlockInfo> resultStructure, Direction frontFacing,
                                                Direction upFacing, @Nullable Block controllerBlock) {
        Map<BlockPos, BlockState> toUpdate = new Object2ObjectOpenHashMap<>();
        for (var entry : resultStructure.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState currentState = entry.getValue().getBlockState();
            if (!(currentState.getBlock() instanceof MetaMachineBlock machine)) {
                continue;
            }
            if (!currentState.hasProperty(machine.getRotationState().property)) continue;

            if (machine == controllerBlock) {
                BlockState newState = currentState.setValue(machine.getRotationState().property, frontFacing);
                if (newState.hasProperty(GTBlockStateProperties.UPWARDS_FACING)) {
                    newState = newState.setValue(GTBlockStateProperties.UPWARDS_FACING, upFacing);
                }
                toUpdate.put(pos, newState);
                continue;
            }

            for (Direction dir : DIRECTIONS_IN_ORDER) {
                // make sure the machine can face this way
                if (!machine.getRotationState().test(dir)) continue;
                // and that there won't be a block in front of it
                if (!resultStructure.containsKey(pos.relative(dir))) {
                    toUpdate.put(pos, currentState.setValue(machine.getRotationState().property, dir));
                    break;
                }
            }
        }
        for (var entry : toUpdate.entrySet()) {
            resultStructure.put(entry.getKey(), BlockInfo.fromBlockState(entry.getValue()));
        }
    }
}
