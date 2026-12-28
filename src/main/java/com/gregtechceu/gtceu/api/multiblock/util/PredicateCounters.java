package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.Arrays;
import java.util.List;

final class PredicateCounters {

    private final Counts<MultiPredicate> multi;
    private final Counts<BasePredicate> base;

    PredicateCounters(int sliceCount) {
        int slices = Math.max(sliceCount, 1);
        this.multi = new Counts<>(slices);
        this.base = new Counts<>(slices);
    }

    void increment(List<MultiPredicate> predicateList, BasePredicate basePredicate, int slice) {
        base.increment(basePredicate, slice);
        for (MultiPredicate predicate : predicateList) {
            multi.increment(predicate, slice);
        }
    }

    int total(MultiPredicate predicate) {
        return multi.total(predicate);
    }

    int inSlice(MultiPredicate predicate, int slice) {
        return multi.inSlice(predicate, slice);
    }

    int total(BasePredicate predicate) {
        return base.total(predicate);
    }

    int inSlice(BasePredicate predicate, int slice) {
        return base.inSlice(predicate, slice);
    }

    private static final class Counts<T> {

        private static final int INITIAL_CAPACITY = 16;

        private final int sliceCount;
        private final Reference2IntOpenHashMap<T> idsByInstance = new Reference2IntOpenHashMap<>();
        private final Object2IntOpenHashMap<T> idsByEquality = new Object2IntOpenHashMap<>();
        private int[] totals = new int[INITIAL_CAPACITY];
        private int[] sliceTotals;

        private Counts(int sliceCount) {
            this.sliceCount = sliceCount;
            this.sliceTotals = new int[INITIAL_CAPACITY * sliceCount];
            idsByInstance.defaultReturnValue(-1);
            idsByEquality.defaultReturnValue(-1);
        }

        private int id(T predicate) {
            int id = idsByInstance.getInt(predicate);
            if (id >= 0) return id;

            id = idsByEquality.getInt(predicate);
            if (id < 0) {
                id = idsByEquality.size();
                idsByEquality.put(predicate, id);
                if (id >= totals.length) {
                    int capacity = totals.length * 2;
                    totals = Arrays.copyOf(totals, capacity);
                    // id-major layout, so growing keeps existing slice counts in place
                    sliceTotals = Arrays.copyOf(sliceTotals, capacity * sliceCount);
                }
            }
            idsByInstance.put(predicate, id);
            return id;
        }

        private void increment(T predicate, int slice) {
            int id = id(predicate);
            totals[id]++;
            sliceTotals[id * sliceCount + checkSlice(slice)]++;
        }

        private int total(T predicate) {
            return totals[id(predicate)];
        }

        private int inSlice(T predicate, int slice) {
            return sliceTotals[id(predicate) * sliceCount + checkSlice(slice)];
        }

        private int checkSlice(int slice) {
            if (slice < 0 || slice >= sliceCount) {
                throw new IndexOutOfBoundsException("Slice " + slice + " out of range [0, " + sliceCount + ")");
            }
            return slice;
        }
    }
}
