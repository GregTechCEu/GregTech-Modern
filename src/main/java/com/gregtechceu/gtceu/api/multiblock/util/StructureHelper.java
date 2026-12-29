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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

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

    public @Nullable BlockPos findControllerPos(StructureBlockMap structure) {
        if (controllerBlock == null) return null;
        for (BlockPos pos : structure.getMachinePositions()) {
            if (Objects.requireNonNull(structure.get(pos)).getBlockState().is(controllerBlock)) {
                return pos;
            }
        }
        return null;
    }

    public StructureBlockMap reorient(StructureBlockMap structure, StructureTransform transform) {
        StructureBlockMap result = structure.reorient(transform);
        fixRotationsAndFacing(result, transform.getTo(), this.controllerBlock, true);
        return result;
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

    protected static void fixRotationsAndFacing(StructureBlockMap resultStructure, PatternOrientation orientation,
                                                @Nullable Block controllerBlock, boolean keepValidFaces) {
        for (BlockPos pos : resultStructure.getMachinePositions()) {
            BlockInfo info = Objects.requireNonNull(resultStructure.get(pos));
            BlockState fixed = fixFacing(pos, info.getBlockState(), resultStructure::containsKey, orientation,
                    controllerBlock, keepValidFaces);
            if (fixed != null) {
                resultStructure.put(pos, info.withBlockState(fixed));
            }
        }
    }

    private static @Nullable BlockState fixFacing(BlockPos pos, BlockState state, Predicate<BlockPos> occupied,
                                                  PatternOrientation orientation, @Nullable Block controllerBlock,
                                                  boolean keepValidFaces) {
        if (!(state.getBlock() instanceof MetaMachineBlock machine)) return null;
        DirectionProperty rotationProperty = machine.getRotationState().property;
        if (!state.hasProperty(rotationProperty)) return null;

        if (machine == controllerBlock) {
            BlockState newState = state;
            if (machine.getRotationState().test(orientation.front())) {
                newState = newState.setValue(rotationProperty, orientation.front());
            }
            if (newState.hasProperty(GTBlockStateProperties.UPWARDS_FACING)) {
                newState = newState.setValue(GTBlockStateProperties.UPWARDS_FACING, orientation.upwards());
            }
            return newState != state ? newState : null;
        }

        Direction current = state.getValue(rotationProperty);
        if (keepValidFaces && machine.getRotationState().test(current) && !occupied.test(pos.relative(current))) {
            return null;
        }

        for (Direction dir : DIRECTIONS_IN_ORDER) {
            // make sure the machine can face this way and that there won't be a block in front of it
            if (!machine.getRotationState().test(dir) || occupied.test(pos.relative(dir))) continue;

            BlockState newState = state.setValue(rotationProperty, dir);
            if (newState.hasProperty(GTBlockStateProperties.UPWARDS_FACING)) {
                Direction newUp = RelativeDirection.simulateAxisRotation(dir, current,
                        state.getValue(GTBlockStateProperties.UPWARDS_FACING));
                newState = newState.setValue(GTBlockStateProperties.UPWARDS_FACING, newUp);
            }
            return newState != state ? newState : null;
        }
        return null;
    }
}
