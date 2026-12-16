package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.datafixers.util.Pair;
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

public abstract class AbstractStructureHelper {

    public static final Direction[] DIRECTIONS_IN_ORDER = { Direction.NORTH, Direction.SOUTH, Direction.WEST,
            Direction.EAST, Direction.UP, Direction.DOWN };

    protected @Nullable Block controllerBlock;

    public static AbstractStructureHelper blockPattern(Int2IntMap sliceRepeats) {
        return new BlockPatternHelper(sliceRepeats);
    }

    public static AbstractStructureHelper expandable(IntList sliceRepeats) {
        return new ExpandablePatternHelper(sliceRepeats);
    }

    abstract protected Char2ObjectMap<MultiPredicate> getPredicatesFromPattern(IBlockPattern pattern);

    public void populate(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure, IBlockPattern pattern,
                         @Nullable Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                         Direction frontFacing, Direction upFacing, boolean isFlipped) {
        setup(pattern, frontFacing, upFacing, isFlipped, info.isIgnorePreviewCount());
        Char2ObjectMap<MultiPredicate> sortedPredicates = sortPredicatesForPreferences(
                getPredicatesFromPattern(pattern), info.getBlockPreferences());
        if (userBlockPreferences != null && !userBlockPreferences.isEmpty()) {
            populateWithUserBlockPreferences(info, resultStructure, pattern, sortedPredicates, userBlockPreferences,
                    frontFacing, upFacing, isFlipped);
        }
        populateFromPattern(info, resultStructure, pattern, sortedPredicates, frontFacing, upFacing, isFlipped);
        fixRotationsAndFacing(resultStructure, frontFacing, upFacing, this.controllerBlock);
    }

    protected void setup(IBlockPattern pattern, Direction frontFacing, Direction upFacing, boolean isFlipped,
                         boolean ignorePreviewCount) {}

    protected abstract void populateWithUserBlockPreferences(MultiblockSchemaInfo info,
                                                             Map<BlockPos, BlockInfo> resultStructure,
                                                             IBlockPattern pattern,
                                                             Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                             Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                                                             Direction frontFacing, Direction upFacing,
                                                             boolean isFlipped);

    protected abstract void populateFromPattern(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                                IBlockPattern pattern, Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                Direction frontFacing, Direction upFacing, boolean isFlipped);

    public abstract @Nullable Character getPredicateCharFromPos(IBlockPattern pattern, BlockPos pos,
                                                       Direction frontFacing, Direction upFacing, boolean isFlipped);

    public MultiPredicate getPredicateFromPos(IBlockPattern pattern, BlockPos pos,
                                                       Direction frontFacing, Direction upFacing, boolean isFlipped) {
        Character predicateChar = getPredicateCharFromPos(pattern, pos, frontFacing, upFacing, isFlipped);
        if (predicateChar == null) return Predicates.air();
        return pattern.getPredicates().get(predicateChar.charValue());
    }

    private Pair<Boolean, MultiPredicate> sortPredicateRecursive(MultiPredicate predicate, BlockInfo preference) {
        // Matching preds go first, both groups keep their relative ordering
        List<BasePredicate> matchingPreds = new ArrayList<>();
        List<BasePredicate> otherPreds = new ArrayList<>();
        for (var basePred : predicate.predicates()) {
            if (basePred.getCandidates().contains(preference)) {
                matchingPreds.add(basePred);
            } else {
                otherPreds.add(basePred);
            }
        }
        if (!matchingPreds.isEmpty()) {
            matchingPreds.addAll(otherPreds);
            return Pair.of(true, predicate.withContents(predicate.children(), matchingPreds));
        }

        // Matching children are replaced by their sorted versions and go first
        List<MultiPredicate> matchingChildren = new ArrayList<>();
        List<MultiPredicate> otherChildren = new ArrayList<>();
        for (var child : predicate.children()) {
            var childMatches = sortPredicateRecursive(child, preference);
            if (childMatches.getFirst()) {
                matchingChildren.add(childMatches.getSecond());
            } else {
                otherChildren.add(child);
            }
        }
        if (!matchingChildren.isEmpty()) {
            matchingChildren.addAll(otherChildren);
            return Pair.of(true, predicate.withContents(matchingChildren, predicate.predicates()));
        }
        return Pair.of(false, predicate);
    }

    private Char2ObjectMap<MultiPredicate> sortPredicatesForPreferences(Char2ObjectMap<MultiPredicate> predicates,
                                                                        Char2ObjectMap<BlockInfo> preferences) {
        if (preferences.isEmpty()) return predicates;
        Char2ObjectMap<MultiPredicate> sortedMap = new Char2ObjectOpenHashMap<>(predicates.size());
        for (var entry : predicates.char2ObjectEntrySet()) {
            var charKey = entry.getCharKey();
            var predicate = entry.getValue().deepCopy();
            var preference = preferences.get(charKey);
            // noinspection ConstantConditions - preferences.get returns null when entry isn't present
            if (preference != null) {
                var sorted = sortPredicateRecursive(predicate, preference);
                if (sorted.getFirst()) {
                    predicate = sorted.getSecond();
                }
            }
            sortedMap.put(charKey, predicate);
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

            Direction validFacing = null;
            for (Direction dir : DIRECTIONS_IN_ORDER) {
                // make sure the machine can face this way
                if (!machine.getRotationState().test(dir)) continue;
                // and that there won't be a block in front of it
                if (!resultStructure.containsKey(pos.relative(dir))) {
                    validFacing = dir;
                    break;
                }
            }
            if (validFacing != null) {
                toUpdate.put(pos, currentState.setValue(machine.getRotationState().property, validFacing));
            }
        }
        for (var entry : toUpdate.entrySet()) {
            resultStructure.put(entry.getKey(), BlockInfo.fromBlockState(entry.getValue()));
        }
    }
}
