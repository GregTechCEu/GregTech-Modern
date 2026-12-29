package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.List;

public final class PredicateCounters {

    private final Counts<MultiPredicate> multi;
    private final Counts<BasePredicate> base;

    public PredicateCounters(int sliceCount) {
        int slices = Math.max(sliceCount, 1);
        this.multi = new Counts<>(slices);
        this.base = new Counts<>(slices);
    }

    public void increment(List<MultiPredicate> predicateList, BasePredicate basePredicate, int slice) {
        base.increment(basePredicate, slice);
        for (MultiPredicate predicate : predicateList) {
            multi.increment(predicate, slice);
        }
    }

    public int total(MultiPredicate predicate) {
        return multi.total(predicate);
    }

    public int inSlice(MultiPredicate predicate, int slice) {
        return multi.inSlice(predicate, slice);
    }

    public int total(BasePredicate predicate) {
        return base.total(predicate);
    }

    public int inSlice(BasePredicate predicate, int slice) {
        return base.inSlice(predicate, slice);
    }

    private static final class Counts<T> {

        private final int sliceCount;
        private final Reference2IntOpenHashMap<T> idsByInstance = new Reference2IntOpenHashMap<>();
        private final Object2IntOpenHashMap<T> idsByEquality = new Object2IntOpenHashMap<>();
        private final IntArrayList totals = new IntArrayList();
        private final IntArrayList sliceTotals = new IntArrayList();

        private Counts(int sliceCount) {
            this.sliceCount = sliceCount;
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
                totals.add(0);
                sliceTotals.size(sliceTotals.size() + sliceCount);
            }
            idsByInstance.put(predicate, id);
            return id;
        }

        private void increment(T predicate, int slice) {
            int id = id(predicate);
            totals.set(id, totals.getInt(id) + 1);
            int sliceIndex = id * sliceCount + checkSlice(slice);
            sliceTotals.set(sliceIndex, sliceTotals.getInt(sliceIndex) + 1);
        }

        private int total(T predicate) {
            return totals.getInt(id(predicate));
        }

        private int inSlice(T predicate, int slice) {
            return sliceTotals.getInt(id(predicate) * sliceCount + checkSlice(slice));
        }

        private int checkSlice(int slice) {
            if (slice < 0 || slice >= sliceCount) {
                throw new IndexOutOfBoundsException("Slice " + slice + " out of range [0, " + sliceCount + ")");
            }
            return slice;
        }
    }
}
