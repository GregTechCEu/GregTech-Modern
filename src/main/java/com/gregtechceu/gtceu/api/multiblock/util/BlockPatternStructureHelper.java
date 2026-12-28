package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternSlice;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class BlockPatternStructureHelper extends StructureHelper {

    private final Int2IntMap sliceRepeats;
    private @Nullable Layout layout;
    private boolean ignorePreviewCount;

    private final Object2IntOpenHashMap<MultiPredicate> predicateCount = new Object2IntOpenHashMap<>();
    private final Object2IntOpenHashMap<BasePredicate> basePredicateCount = new Object2IntOpenHashMap<>();
    private final Table<MultiPredicate, Integer, Integer> predicateSliceCount = HashBasedTable.create();
    private final Table<BasePredicate, Integer, Integer> basePredicateSliceCount = HashBasedTable.create();

    protected BlockPatternStructureHelper(Int2IntMap sliceRepeats) {
        this.sliceRepeats = sliceRepeats;
    }

    @Override
    public @Nullable Character getPredicateCharFromPos(StructurePattern pattern, BlockPos pos, PatternOrientation orientation) {
        BlockPattern blockPattern = (BlockPattern) pattern;
        Layout layout = this.layout;
        if (layout == null || layout.pattern != blockPattern || !layout.orientation.equals(orientation)) {
            layout = new Layout(blockPattern, sliceRepeats, orientation);
        }
        return layout.isInBounds(pos) ? layout.charAt(pos) : null;
    }

    @Override
    protected void setup(StructurePattern pattern, PatternOrientation orientation, boolean ignorePreviewCount) {
        this.layout = new Layout((BlockPattern) pattern, sliceRepeats, orientation);

        this.predicateCount.clear();
        this.predicateSliceCount.clear();
        this.basePredicateCount.clear();
        this.basePredicateSliceCount.clear();
        this.ignorePreviewCount = ignorePreviewCount;
    }

    @Override
    protected StructureBlockMap createStructure(StructurePattern pattern, PatternOrientation orientation) {
        Layout layout = Objects.requireNonNull(this.layout, "setup() must be called before populating");
        return new StructureBlockMap(BlockPos.ZERO, layout.worldSize());
    }

    @Override
    protected void populateWithUserBlockPreferences(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                                    StructurePattern pattern,
                                                    Char2ObjectMap<MultiPredicate> sortedPredicates,
                                                    Object2ObjectMap<BlockPos, BlockInfo> userBlockPreferences,
                                                    PatternOrientation orientation) {
        Layout layout = Objects.requireNonNull(this.layout, "setup() must be called before populating");

        for (var blockPreference : userBlockPreferences.object2ObjectEntrySet()) {
            BlockPos pos = blockPreference.getKey();
            BlockInfo blockInfo = blockPreference.getValue();
            if (!layout.isInBounds(pos)) {
                GTCEu.LOGGER.error("Ignoring BlockPos preference {} outside of bounds for pattern of size {}",
                        pos, layout.worldSize());
                continue;
            }
            int offset = layout.sliceOf(pos);
            char c = layout.charAt(pos);
            MultiPredicate predicate = sortedPredicates.get(c);
            var basePair = getBasePredicateRoute(new ArrayList<>(List.of(predicate)), blockInfo);
            if (basePair == null) {
                GTCEu.LOGGER.error(" Ignoring invalid preference {} for position {}", blockInfo.getBlockState().getBlock().getName(), pos);
                continue;
            }
            resultStructure.put(pos, blockInfo);
            incrementPredicate(basePair.value(), basePair.key(), offset);
        }
    }

    @Override
    protected void populateFromPattern(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                       StructurePattern pattern, Char2ObjectMap<MultiPredicate> sortedPredicates,
                                       PatternOrientation orientation) {
        // spotless:off
        // 4. Iterate slice by slice (a slice == one "slice"), then over the other two axes within the slice,
        // get the char at that position,
        // 4a. Go through every BasePredicate in order of priority, see if there's a minCount/minSliceCount that's
        //      not satisfied yet, then try those
        // 4b. If all basePredicates with a mincount/minSliceCount are satisfied, place the first predicate that works
        // 4c. If the BasePredicate is at its max (maxCount/maxSliceCount), remove it from the list to be considered
        // 4d. error if none are valid candidates(?)
        // spotless:on

        Layout layout = Objects.requireNonNull(this.layout, "setup() must be called before populating");

        // iterate in pattern order (slice, string, char) and convert each local coordinate to a schema position
        for (int sliceCoord = 0; sliceCoord < layout.sliceCount(); sliceCoord++) {
            PatternSlice slice = layout.slice(sliceCoord);
            for (int stringCoord = 0; stringCoord < layout.strings; stringCoord++) {
                for (int charCoord = 0; charCoord < layout.chars; charCoord++) {
                    char c = slice.charAt(stringCoord, charCoord);
                    MultiPredicate predicate = sortedPredicates.get(c);
                    if (predicate.isAny()) {
                        continue;
                    }

                    BlockPos pos = layout.toSchemaPos(sliceCoord, stringCoord, charCoord);
                    if (resultStructure.containsKey(pos)) continue;

                    // Attempts to first place the predicate if the minimum (slice) count isn't satisfied, then the
                    // maximum (slice) count
                    List<MultiPredicate> chain = new ArrayList<>();
                    chain.add(predicate);
                    if (tryMinCount(info, resultStructure, predicate, c, pos, sliceCoord, chain)) continue;
                    if (tryMaxCount(info, resultStructure, predicate, c, pos, sliceCoord, chain)) continue;
                    // If we arrive here, there's nothing we can place that doesn't overflow a max count!
                    GTCEu.LOGGER.error("Could not place a block without breaking maxCount requirements for character {}", c);
                }
            }
        }
    }

    private void incrementPredicate(List<MultiPredicate> predicateChain, BasePredicate base, int offset) {
        basePredicateCount.merge(base, 1, Integer::sum);
        basePredicateSliceCount.column(offset).merge(base, 1, Integer::sum);
        for (var pred : predicateChain) {
            predicateCount.merge(pred, 1, Integer::sum);
            predicateSliceCount.column(offset).merge(pred, 1, Integer::sum);
        }
    }

    private @Nullable Pair<BasePredicate, List<MultiPredicate>> getBasePredicateRoute(List<MultiPredicate> predicateChain,
                                                                                      BlockInfo info) {
        MultiPredicate last = predicateChain.get(predicateChain.size() - 1);
        for (var base : last.predicates()) {
            if (base.getCandidates().contains(info)) {
                return Pair.of(base, predicateChain);
            }
        }
        for (var child : last.children()) {
            predicateChain.add(child);
            var pair = getBasePredicateRoute(predicateChain, info);
            if (pair != null) {
                return pair;
            }
            predicateChain.remove(child);
        }
        return null;
    }

    private boolean tryMinCount(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                MultiPredicate predicate, char predicateChar,
                                BlockPos pos, int offset, List<MultiPredicate> predicateChain) {
        // Find first unsatisfied min predicate while also checking type specific logic
        BasePredicate baseNotSatisfied = null;
        if (predicate.isAnd() || predicate.isOr()) {
            for (BasePredicate basePredicate : predicate.predicates()) {
                int baseMinCount = basePredicate.getPreviewOrMinCount(ignorePreviewCount);
                if (baseMinCount == 0) continue;
                int baseMinSliceCount = basePredicate.getMinSliceCount();
                if (baseMinSliceCount == 0) continue;

                int baseTotalAlreadyPopulated = basePredicateCount.getInt(basePredicate);
                int baseSliceAlreadyPopulated = basePredicateSliceCount.row(basePredicate).getOrDefault(offset, 0);
                boolean baseGlobalMinMet = baseMinCount == -1 || baseTotalAlreadyPopulated >= baseMinCount;
                boolean baseSliceMinMet = baseMinSliceCount == -1 || baseSliceAlreadyPopulated >= baseMinSliceCount;

                if (!baseGlobalMinMet || !baseSliceMinMet) {
                    baseNotSatisfied = basePredicate;
                    break;
                }
            }
        } else if (predicate.isXor()) {
            // For XOR, only one can be true. If we find any condition already satisfied, return false
            int predTotalAlreadyPopulated = predicateCount.getInt(predicate);
            int predSliceAlreadyPopulated = predicateSliceCount.row(predicate).getOrDefault(offset, 0);

            int predMinCount = predicate.getPreviewOrMinCount(ignorePreviewCount);
            int predMinSliceCount = predicate.getMinSliceCount();
            boolean predGlobalMinMet = predTotalAlreadyPopulated >= predMinCount;
            boolean predSliceMinMet = predSliceAlreadyPopulated >= predMinSliceCount;
            if (predMinCount != -1 && predGlobalMinMet) return false;
            if (predMinSliceCount != -1 && predSliceMinMet) return false;

            for (BasePredicate basePredicate : predicate.predicates()) {
                // Same goes for the basePredicates, any satisfied basePredicate with mins returns false
                int baseMinCount = basePredicate.getPreviewOrMinCount(ignorePreviewCount);
                if (baseMinCount == 0) return false;

                int baseMinSliceCount = basePredicate.getMinSliceCount();
                if (baseMinSliceCount == 0) return false;

                int baseTotalAlreadyPopulated = basePredicateCount.getInt(basePredicate);
                int baseSliceAlreadyPopulated = basePredicateSliceCount.row(basePredicate).getOrDefault(offset, 0);
                boolean baseGlobalMinMet = baseTotalAlreadyPopulated >= baseMinCount;
                boolean baseSliceMinMet = baseSliceAlreadyPopulated >= baseMinSliceCount;

                // If there is a limit, and it's been met, return
                if (baseMinCount != -1 && baseGlobalMinMet) return false;
                if (baseMinSliceCount != -1 && baseSliceMinMet) return false;

                // If there is a limit, and it hasn't been met, we have a predicate that needs blocks
                // noinspection ConstantConditions
                if ((baseMinCount != -1 && !baseGlobalMinMet) || (baseMinSliceCount != -1 && !baseSliceMinMet)) {
                    baseNotSatisfied = basePredicate;
                    break;
                }
            }
        }

        if (baseNotSatisfied != null) {
            BasePredicate finalBaseNotSatisfied = baseNotSatisfied;
            BlockInfo toInsert = baseNotSatisfied.getFirstCandidate().orElseGet(() -> {
                GTCEu.LOGGER.warn("Predicate\n\t{}\nhas no candidates to chose from!", finalBaseNotSatisfied);
                return BlockInfo.EMPTY;
            });
            resultStructure.put(pos, toInsert);
            if (this.controllerBlock == null && predicate.isController()) {
                this.controllerBlock = toInsert.getBlockState().getBlock();
            }
            incrementPredicate(predicateChain, finalBaseNotSatisfied, offset);
            return true;
        }

        // check if each child predicate min is satisfied
        for (MultiPredicate child : predicate.children()) {
            predicateChain.add(child);
            if (tryMinCount(info, resultStructure, child, predicateChar, pos, offset, predicateChain)) return true;
            predicateChain.remove(child);
        }

        // check if main predicate min is satisfied
        int minCount = predicate.getPreviewOrMinCount(ignorePreviewCount);
        if (minCount == 0) return false;
        int sliceMinCount = predicate.getMinSliceCount();
        if (sliceMinCount == 0) return false;

        int totalAlreadyPopulated = predicateCount.getInt(predicate);
        int sliceAlreadyPopulated = predicateSliceCount.row(predicate).getOrDefault(offset, 0);

        boolean globalMinMet = minCount == -1 || totalAlreadyPopulated >= minCount;
        boolean sliceMinMet = sliceMinCount == -1 || sliceAlreadyPopulated >= sliceMinCount;
        if (globalMinMet && sliceMinMet) {
            return false;
        }

        BlockInfo toInsert;
        if (info.getBlockPreferences().containsKey(predicateChar)) {
            toInsert = info.getBlockPreferences().get(predicateChar);
        } else {
            // TODO filtering?
            toInsert = predicate.hasNoCandidates() ? BlockInfo.EMPTY : predicate.getCandidates().get(0).get(0);
        }

        var basePair = getBasePredicateRoute(predicateChain, toInsert);
        if (basePair == null) return false;
        resultStructure.put(pos, toInsert);
        if (this.controllerBlock == null && predicate.isController()) {
            this.controllerBlock = toInsert.getBlockState().getBlock();
        }
        incrementPredicate(basePair.value(), basePair.key(), offset);
        return true;
    }

    private boolean tryMaxCount(MultiblockSchemaInfo info, Map<BlockPos, BlockInfo> resultStructure,
                                MultiPredicate predicate, char predicateChar,
                                BlockPos pos, int offset, List<MultiPredicate> predicateChain) {
        // check if main predicate max is satisfied
        int maxCount = predicate.getMaxCount();
        if (maxCount == 0) return false;
        int maxSliceCount = predicate.getMaxSliceCount();
        if (maxSliceCount == 0) return false;

        int totalAlreadyPopulated = predicateCount.getInt(predicate);
        int sliceAlreadyPopulated = predicateSliceCount.row(predicate).getOrDefault(offset, 0);

        boolean globalMaxMet = maxCount != -1 && totalAlreadyPopulated >= maxCount;
        boolean sliceMaxMet = maxSliceCount != -1 && sliceAlreadyPopulated >= maxSliceCount;

        if (globalMaxMet || sliceMaxMet) {
            return false;
        }

        // check if each base predicate max is satisfied
        BasePredicate baseNotSatisfied = null;
        if (predicate.isAnd() || predicate.isOr()) {
            for (BasePredicate basePredicate : predicate.predicates()) {
                int baseMaxCount = basePredicate.getMaxCount();
                if (baseMaxCount == 0) continue;
                int baseMaxSliceCount = basePredicate.getMaxSliceCount();
                if (baseMaxSliceCount == 0) continue;

                int baseTotalAlreadyPopulated = basePredicateCount.getInt(basePredicate);
                int baseSliceAlreadyPopulated = basePredicateSliceCount.row(basePredicate).getOrDefault(offset, 0);
                boolean baseGlobalMaxMet = baseMaxCount != -1 && baseTotalAlreadyPopulated >= baseMaxCount;
                boolean baseSliceMaxMet = baseMaxSliceCount != -1 && baseSliceAlreadyPopulated >= baseMaxSliceCount;

                if (!baseGlobalMaxMet && !baseSliceMaxMet) {
                    baseNotSatisfied = basePredicate;
                    break;
                }
            }
        } else if (predicate.isXor()) {
            for (BasePredicate basePredicate : predicate.predicates()) {
                // Any satisfied basePredicate with mins and maxs satisfied returns false
                int baseMaxCount = basePredicate.getMaxCount();
                if (baseMaxCount == 0) return false;
                int baseMaxSliceCount = basePredicate.getMaxSliceCount();
                if (baseMaxSliceCount == 0) return false;

                int baseTotalAlreadyPopulated = basePredicateCount.getInt(basePredicate);
                int baseSliceAlreadyPopulated = basePredicateSliceCount.row(basePredicate).getOrDefault(offset, 0);
                boolean baseGlobalMaxMet = baseTotalAlreadyPopulated >= baseMaxCount;
                boolean baseSliceMaxMet = baseSliceAlreadyPopulated >= baseMaxSliceCount;

                // If there is a limit, and it's been met, return
                if (baseMaxCount != -1 && baseGlobalMaxMet) return false;
                if (baseMaxSliceCount != -1 && baseSliceMaxMet) return false;

                // If there is no limit, or there is one that hasn't been met, we have a predicate that allows blocks
                // noinspection ConstantConditions
                if ((baseMaxCount == -1 || !baseGlobalMaxMet) && (baseMaxSliceCount == -1 || !baseSliceMaxMet)) {
                    baseNotSatisfied = basePredicate;
                    break;
                }
            }
        }

        if (baseNotSatisfied != null) {
            BasePredicate finalBaseNotSatisfied = baseNotSatisfied;
            BlockInfo toInsert = baseNotSatisfied.getFirstCandidate().orElseGet(() -> {
                GTCEu.LOGGER.warn("Predicate\n\t{}\nhas no candidates to chose from!", finalBaseNotSatisfied);
                return BlockInfo.EMPTY;
            });
            incrementPredicate(predicateChain, baseNotSatisfied, offset);
            resultStructure.put(pos, toInsert);
            if (this.controllerBlock == null && predicate.isController()) {
                this.controllerBlock = toInsert.getBlockState().getBlock();
            }
            return true;
        }

        // check if each child predicate min is satisfied
        for (MultiPredicate child : predicate.children()) {
            predicateChain.add(child);
            if (tryMaxCount(info, resultStructure, child, predicateChar, pos, offset, predicateChain)) return true;
            predicateChain.remove(predicateChain.size() - 1);
        }

        BlockInfo toInsert;
        if (info.getBlockPreferences().containsKey(predicateChar)) {
            toInsert = info.getBlockPreferences().get(predicateChar);
        } else {
            // TODO filtering?
            toInsert = predicate.hasNoCandidates() ? BlockInfo.EMPTY : predicate.getCandidates().get(0).get(0);
        }

        var basePair = getBasePredicateRoute(predicateChain, toInsert);
        if (basePair == null) return false;
        resultStructure.put(pos, toInsert);
        if (this.controllerBlock == null && predicate.isController()) {
            this.controllerBlock = toInsert.getBlockState().getBlock();
        }

        incrementPredicate(basePair.value(), basePair.key(), offset);
        return true;
    }

    /**
     * Maps between pattern-local coordinates (slice, string, char) and schema positions for one orientation, without
     * materializing the rotated pattern. Slice coordinates count repeated slices individually.
     */
    private static final class Layout {

        private final BlockPattern pattern;
        private final PatternOrientation orientation;
        private final Direction sliceDir, stringDir, charDir;
        /** pattern slice index for each repeated slice */
        private final int[] sliceIndices;
        private final int strings, chars;
        private final BlockPos min;
        private final Vec3i worldSize;

        private Layout(BlockPattern pattern, Int2IntMap sliceRepeats, PatternOrientation orientation) {
            this.pattern = pattern;
            this.orientation = orientation;
            Direction[] absolutes = orientation.absolute(pattern.getDirections());
            this.sliceDir = absolutes[0];
            this.stringDir = absolutes[1];
            this.charDir = absolutes[2];

            PatternSlice[] slices = pattern.getSlices();
            int totalSlices = 0;
            for (int i = 0; i < slices.length; i++) {
                totalSlices += sliceRepeats.getOrDefault(i, 1);
            }
            this.sliceIndices = new int[totalSlices];
            int flatIndex = 0;
            for (int i = 0; i < slices.length; i++) {
                int repeats = sliceRepeats.getOrDefault(i, 1);
                Arrays.fill(sliceIndices, flatIndex, flatIndex + repeats, i);
                flatIndex += repeats;
            }

            int[] dimensions = pattern.getDimensions();
            this.strings = dimensions[1];
            this.chars = dimensions[2];

            // each local axis contributes to exactly one world axis, either from 0 up or from 0 down
            int lastSlice = Math.max(totalSlices - 1, 0), lastString = Math.max(strings - 1, 0),
                    lastChar = Math.max(chars - 1, 0);
            this.min = new BlockPos(
                    negativePart(sliceDir.getStepX() * lastSlice) + negativePart(stringDir.getStepX() * lastString) +
                            negativePart(charDir.getStepX() * lastChar),
                    negativePart(sliceDir.getStepY() * lastSlice) + negativePart(stringDir.getStepY() * lastString) +
                            negativePart(charDir.getStepY() * lastChar),
                    negativePart(sliceDir.getStepZ() * lastSlice) + negativePart(stringDir.getStepZ() * lastString) +
                            negativePart(charDir.getStepZ() * lastChar));

            BlockPos.MutableBlockPos size = new BlockPos.MutableBlockPos();
            setAxis(size, sliceDir.getAxis(), totalSlices);
            setAxis(size, stringDir.getAxis(), strings);
            setAxis(size, charDir.getAxis(), chars);
            this.worldSize = size.immutable();
        }

        private static int negativePart(int value) {
            return Math.min(value, 0);
        }

        private int sliceCount() {
            return sliceIndices.length;
        }

        private PatternSlice slice(int sliceCoord) {
            return pattern.getSlices()[sliceIndices[sliceCoord]];
        }

        private Vec3i worldSize() {
            return worldSize;
        }

        private BlockPos toSchemaPos(int sliceCoord, int stringCoord, int charCoord) {
            return new BlockPos(
                    sliceDir.getStepX() * sliceCoord + stringDir.getStepX() * stringCoord +
                            charDir.getStepX() * charCoord - min.getX(),
                    sliceDir.getStepY() * sliceCoord + stringDir.getStepY() * stringCoord +
                            charDir.getStepY() * charCoord - min.getY(),
                    sliceDir.getStepZ() * sliceCoord + stringDir.getStepZ() * stringCoord +
                            charDir.getStepZ() * charCoord - min.getZ());
        }

        private static int localCoord(Direction dir, BlockPos pos, BlockPos min) {
            return dir.getStepX() * (pos.getX() + min.getX()) +
                    dir.getStepY() * (pos.getY() + min.getY()) +
                    dir.getStepZ() * (pos.getZ() + min.getZ());
        }

        private int sliceOf(BlockPos pos) {
            return localCoord(sliceDir, pos, min);
        }

        private boolean isInBounds(BlockPos pos) {
            int sliceCoord = localCoord(sliceDir, pos, min);
            int stringCoord = localCoord(stringDir, pos, min);
            int charCoord = localCoord(charDir, pos, min);
            return sliceCoord >= 0 && sliceCoord < sliceIndices.length &&
                    stringCoord >= 0 && stringCoord < strings &&
                    charCoord >= 0 && charCoord < chars;
        }

        /** Only valid for positions where {@link #isInBounds(BlockPos)} is true. */
        private char charAt(BlockPos pos) {
            return slice(localCoord(sliceDir, pos, min))
                    .charAt(localCoord(stringDir, pos, min), localCoord(charDir, pos, min));
        }
    }

    private static void setAxis(BlockPos.MutableBlockPos pos, Direction.Axis axis, int amount) {
        switch (axis) {
            case X -> pos.setX(amount);
            case Y -> pos.setY(amount);
            case Z -> pos.setZ(amount);
        }
    }
}
