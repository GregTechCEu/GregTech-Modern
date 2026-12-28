package com.gregtechceu.gtceu.api.multiblock.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * A structure stored as a fixed-size box of palette indices instead of a map entry per block.
 * <p>
 * Each position in the box holds a {@code short} that is either {@link #NO_BLOCK} or one more than an index into
 * {@link #blockInfoList}. The palette deduplicates {@link BlockInfo}s by identity, so blocks that came from the same
 * predicate candidate share one entry, and infos that only differ by item stack or block entity stay distinct.
 * <p>
 * Keys are not stored. {@link #put} copies the coordinates, so callers can pass a {@link BlockPos.MutableBlockPos},
 * and iteration creates a new {@link BlockPos} for each entry it returns.
 * <p>
 * Lookups outside the box behave like missing keys, but {@link #put} outside it throws, because the box is sized
 * from the pattern before populating and anything outside it is a bug in the caller.
 */
public final class StructureBlockMap extends AbstractMap<BlockPos, BlockInfo> {

    private static final short NO_BLOCK = 0;
    private static final int MAX_INFOS_SIZE = Short.MAX_VALUE;

    private final int minX, minY, minZ;
    private final int sizeX, sizeY, sizeZ;
    private final short[] indices;

    private final List<BlockInfo> blockInfoList = new ArrayList<>();
    private final Reference2IntOpenHashMap<BlockInfo> infoIds = new Reference2IntOpenHashMap<>();

    private int size;
    private @Nullable Set<Entry<BlockPos, BlockInfo>> entrySet;

    public StructureBlockMap(Vec3i min, Vec3i size) {
        if (size.getX() < 0 || size.getY() < 0 || size.getZ() < 0) {
            throw new IllegalArgumentException("Negative structure size " + size);
        }
        this.minX = min.getX();
        this.minY = min.getY();
        this.minZ = min.getZ();
        this.sizeX = size.getX();
        this.sizeY = size.getY();
        this.sizeZ = size.getZ();
        this.indices = new short[Math.multiplyExact(Math.multiplyExact(sizeX, sizeY), sizeZ)];
        this.infoIds.defaultReturnValue(NO_BLOCK);
    }

    public BlockPos getMin() {
        return new BlockPos(minX, minY, minZ);
    }

    public Vec3i getBoxSize() {
        return new Vec3i(sizeX, sizeY, sizeZ);
    }

    /**
     * @return the distinct block infos in this structure, in the order they were first added. May contain infos
     *         that were later overwritten.
     */
    public List<BlockInfo> getBlockInfoList() {
        return Collections.unmodifiableList(blockInfoList);
    }

    private int indexOf(int x, int y, int z) {
        int dx = x - minX, dy = y - minY, dz = z - minZ;
        if (dx < 0 || dx >= sizeX || dy < 0 || dy >= sizeY || dz < 0 || dz >= sizeZ) return -1;
        return dx + sizeX * (dy + sizeY * dz);
    }

    private int indexOf(@Nullable Object key) {
        return key instanceof BlockPos pos ? indexOf(pos.getX(), pos.getY(), pos.getZ()) : -1;
    }

    private BlockPos posAt(int index) {
        int dx = index % sizeX;
        int rest = index / sizeX;
        return new BlockPos(minX + dx, minY + rest % sizeY, minZ + rest / sizeY);
    }

    private @Nullable BlockInfo infoAt(int index) {
        short id = indices[index];
        return id == NO_BLOCK ? null : blockInfoList.get(id - 1);
    }

    private short infoId(BlockInfo info) {
        int id = infoIds.getInt(info);
        if (id == NO_BLOCK) {
            if (blockInfoList.size() >= MAX_INFOS_SIZE) {
                throw new IllegalStateException("Structure palette is full (" + MAX_INFOS_SIZE + " entries)");
            }
            blockInfoList.add(info);
            id = blockInfoList.size();
            infoIds.put(info, id);
        }
        return (short) id;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsKey(@Nullable Object key) {
        int index = indexOf(key);
        return index >= 0 && indices[index] != NO_BLOCK;
    }

    @Override
    public @Nullable BlockInfo get(@Nullable Object key) {
        int index = indexOf(key);
        return index < 0 ? null : infoAt(index);
    }

    @Override
    public @Nullable BlockInfo put(BlockPos pos, BlockInfo info) {
        Objects.requireNonNull(info, "info");
        int index = indexOf(pos.getX(), pos.getY(), pos.getZ());
        if (index < 0) {
            throw new IllegalArgumentException("%s is outside of the structure bounds %s to %s".formatted(pos,
                    getMin(), getMin().offset(sizeX - 1, sizeY - 1, sizeZ - 1)));
        }
        BlockInfo previous = infoAt(index);
        if (previous == null) size++;
        indices[index] = infoId(info);
        return previous;
    }

    @Override
    public @Nullable BlockInfo remove(@Nullable Object key) {
        int index = indexOf(key);
        if (index < 0) return null;
        BlockInfo previous = infoAt(index);
        if (previous != null) {
            indices[index] = NO_BLOCK;
            size--;
        }
        return previous;
    }

    @Override
    public void clear() {
        Arrays.fill(indices, NO_BLOCK);
        blockInfoList.clear();
        infoIds.clear();
        size = 0;
    }

    @Override
    public void forEach(BiConsumer<? super BlockPos, ? super BlockInfo> action) {
        for (int i = 0; i < indices.length; i++) {
            if (indices[i] != NO_BLOCK) {
                action.accept(posAt(i), blockInfoList.get(indices[i] - 1));
            }
        }
    }

    @Override
    public Set<Entry<BlockPos, BlockInfo>> entrySet() {
        if (entrySet == null) entrySet = new EntrySet();
        return entrySet;
    }

    private final class EntrySet extends AbstractSet<Entry<BlockPos, BlockInfo>> {

        @Override
        public int size() {
            return size;
        }

        @Override
        public boolean contains(@Nullable Object o) {
            if (!(o instanceof Map.Entry<?, ?> entry)) return false;
            BlockInfo info = get(entry.getKey());
            return info != null && info.equals(entry.getValue());
        }

        @Override
        public Iterator<Entry<BlockPos, BlockInfo>> iterator() {
            return new Iterator<>() {

                private int next = advance(0);
                private int last = -1;

                private int advance(int from) {
                    while (from < indices.length && indices[from] == NO_BLOCK) from++;
                    return from;
                }

                @Override
                public boolean hasNext() {
                    return next < indices.length;
                }

                @Override
                public Entry<BlockPos, BlockInfo> next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    last = next;
                    next = advance(next + 1);
                    return new SimpleImmutableEntry<>(posAt(last), blockInfoList.get(indices[last] - 1));
                }

                @Override
                public void remove() {
                    if (last < 0) throw new IllegalStateException();
                    indices[last] = NO_BLOCK;
                    size--;
                    last = -1;
                }
            };
        }
    }
}
