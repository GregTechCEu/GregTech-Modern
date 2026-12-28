package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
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

    public StructureBlockMap populate(MultiblockSchemaInfo info, StructurePattern pattern,
                                      @Nullable Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                                      PatternOrientation orientation) {
        setup(pattern, orientation, info.isIgnorePreviewCount());
        StructureBlockMap resultStructure = createStructure(pattern, orientation);

        Char2ObjectMap<MultiPredicate> sortedPredicates = sortPredicatesForPreferences(pattern.getPredicates(), info.getBlockPreferences());
        if (userBlockPreferences != null && !userBlockPreferences.isEmpty()) {
            populateWithUserBlockPreferences(info, resultStructure, pattern, sortedPredicates, userBlockPreferences, orientation);
        }
        populateFromPattern(info, resultStructure, pattern, sortedPredicates, orientation);
        fixRotationsAndFacing(resultStructure, orientation, this.controllerBlock, false);
        return resultStructure;
    }

    protected void setup(StructurePattern pattern, PatternOrientation orientation, boolean ignorePreviewCount) {}

    protected abstract StructureBlockMap createStructure(StructurePattern pattern, PatternOrientation orientation);

    protected abstract void populateWithUserBlockPreferences(MultiblockSchemaInfo info,
                                                             Map<BlockPos, BlockInfo> resultStructure,
                                                             StructurePattern pattern,
                                                             Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                             Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                                                             PatternOrientation orientation);

    protected abstract void populateFromPattern(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                                StructurePattern pattern, Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                PatternOrientation orientation);

    public abstract @Nullable Character getPredicateCharFromPos(StructurePattern pattern, BlockPos pos, PatternOrientation orientation);

    public MultiPredicate getPredicateFromPos(StructurePattern pattern, BlockPos pos, PatternOrientation orientation) {
        Character predicateChar = getPredicateCharFromPos(pattern, pos, orientation);
        if (predicateChar == null) return Predicates.any();
        return pattern.getPredicates().get(predicateChar.charValue());
    }

    public @Nullable BlockPos findControllerPos(Map<BlockPos, BlockInfo> structure) {
        if (controllerBlock == null) return null;
        for (var entry : structure.entrySet()) {
            if (entry.getValue().getBlockState().is(controllerBlock)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Map<BlockPos, BlockInfo> reorient(Map<BlockPos, BlockInfo> structure, BlockPos fromAnchor, PatternOrientation from,
                                             BlockPos toAnchor, PatternOrientation to) {
        Map<BlockPos, BlockInfo> result = new HashMap<>(structure.size());
        for (var entry : structure.entrySet()) {
            BlockPos targetPos = reorientPos(entry.getKey(), fromAnchor, from, toAnchor, to);
            BlockState state = from.transformState(entry.getValue().getBlockState(), to);
            result.put(targetPos, BlockInfo.fromBlockState(state));
        }

        fixRotationsAndFacing(result, to, this.controllerBlock, true);
        return result;
    }

    public static BlockPos reorientPos(BlockPos pos, BlockPos fromAnchor, PatternOrientation from, BlockPos toAnchor,
                                       PatternOrientation to) {
        return toAnchor.offset(from.transformOffset(pos.subtract(fromAnchor), to));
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

    protected static void fixRotationsAndFacing(Map<BlockPos, BlockInfo> resultStructure, PatternOrientation orientation,
                                                @Nullable Block controllerBlock, boolean keepValidFaces) {
        Map<BlockPos, BlockState> toUpdate = new Object2ObjectOpenHashMap<>();
        for (var entry : resultStructure.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState currentState = entry.getValue().getBlockState();
            if (!(currentState.getBlock() instanceof MetaMachineBlock machine)) {
                continue;
            }
            DirectionProperty rotationProperty = machine.getRotationState().property;
            if (!currentState.hasProperty(rotationProperty)) continue;

            if (machine == controllerBlock) {
                BlockState newState = currentState;
                if (machine.getRotationState().test(orientation.front())) {
                    newState = newState.setValue(rotationProperty, orientation.front());
                }
                if (newState.hasProperty(GTBlockStateProperties.UPWARDS_FACING)) {
                    newState = newState.setValue(GTBlockStateProperties.UPWARDS_FACING, orientation.upwards());
                }
                if (newState != currentState) {
                    toUpdate.put(pos, newState);
                }
                continue;
            }

            if (keepValidFaces) {
                Direction current = currentState.getValue(rotationProperty);
                if (machine.getRotationState().test(current) && !resultStructure.containsKey(pos.relative(current))) {
                    continue;
                }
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
                BlockState newState = currentState.setValue(rotationProperty, validFacing);
                if (newState.hasProperty(GTBlockStateProperties.UPWARDS_FACING)) {
                    Direction newUp = RelativeDirection.simulateAxisRotation(validFacing, currentState.getValue(rotationProperty),
                            currentState.getValue(GTBlockStateProperties.UPWARDS_FACING));
                    newState = newState.setValue(GTBlockStateProperties.UPWARDS_FACING, newUp);
                }
                toUpdate.put(pos, newState);
            }
        }
        for (var entry : toUpdate.entrySet()) {
            resultStructure.put(entry.getKey(), resultStructure.get(entry.getKey()).withBlockState(entry.getValue()));
        }
    }
}
