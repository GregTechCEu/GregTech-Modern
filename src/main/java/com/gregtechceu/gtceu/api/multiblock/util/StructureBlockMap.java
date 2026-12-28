package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

public final class StructureBlockMap extends AbstractMap<BlockPos, BlockInfo> {

    private static final short NO_BLOCK = 0;
    private static final int MAX_INFOS_SIZE = Short.MAX_VALUE;

    private final int minX, minY, minZ;
    private final int sizeX, sizeY, sizeZ;
    private final short[] indices;

    private final List<BlockInfo> blockInfoList = new ArrayList<>();
    private final Reference2IntOpenHashMap<BlockInfo> infoIds = new Reference2IntOpenHashMap<>();
    private final BitSet machineInfoIds = new BitSet();
    /** indices currently holding a machine, so facing fixes and controller lookups don't scan the whole box */
    private final IntOpenHashSet machineIndices = new IntOpenHashSet();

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

    public List<BlockInfo> getBlockInfoList() {
        return Collections.unmodifiableList(blockInfoList);
    }

    /**
     * @return the positions currently holding a {@link MetaMachineBlock}, in index order
     */
    public List<BlockPos> getMachinePositions() {
        int[] machines = machineIndices.toIntArray();
        Arrays.sort(machines);
        List<BlockPos> positions = new ArrayList<>(machines.length);
        for (int index : machines) positions.add(posAt(index));
        return positions;
    }

    /**
     * Copies this structure into another orientation and anchor. Every block's state is rotated with
     * {@link PatternOrientation#transformState}, done once per entry in {@link #getBlockInfoList()} rather than once per
     * block. Facings are not fixed up, see {@link StructureHelper#reorient}.
     *
     * @return a new structure whose box is this box transformed, which is still axis-aligned
     */
    public StructureBlockMap reorient(StructureTransform transform) {
        Vec3i targetSize = transform.targetSize(getBoxSize());
        if (indices.length == 0) {
            return new StructureBlockMap(transform.toTarget(getMin()), targetSize);
        }

        BlockPos cornerA = transform.toTarget(getMin());
        BlockPos cornerB = transform.toTarget(getMin().offset(sizeX - 1, sizeY - 1, sizeZ - 1));
        BlockPos targetMin = new BlockPos(Math.min(cornerA.getX(), cornerB.getX()),
                Math.min(cornerA.getY(), cornerB.getY()), Math.min(cornerA.getZ(), cornerB.getZ()));
        StructureBlockMap result = new StructureBlockMap(targetMin, targetSize);

        PatternOrientation from = transform.getFrom();
        PatternOrientation to = transform.getTo();
        for (BlockInfo info : blockInfoList) {
            BlockInfo rotated = info.withBlockState(from.transformState(info.getBlockState(), to));
            result.blockInfoList.add(rotated);
            result.infoIds.put(rotated, result.blockInfoList.size());
        }
        result.machineInfoIds.or(machineInfoIds);

        int index = 0;
        for (int dz = 0; dz < sizeZ; dz++) {
            for (int dy = 0; dy < sizeY; dy++) {
                for (int dx = 0; dx < sizeX; dx++, index++) {
                    short id = indices[index];
                    if (id == NO_BLOCK) continue;
                    int x = minX + dx, y = minY + dy, z = minZ + dz;
                    int tx = transform.targetX(x, y, z), ty = transform.targetY(x, y, z), tz = transform.targetZ(x, y, z);
                    int targetIndex = result.indexOf(tx, ty, tz);
                    result.indices[targetIndex] = id;
                    if (machineInfoIds.get(id)) result.machineIndices.add(targetIndex);
                }
            }
        }
        result.size = size;
        return result;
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
                throw new IllegalStateException("Structure block map is full (" + MAX_INFOS_SIZE + " entries)");
            }
            blockInfoList.add(info);
            id = blockInfoList.size();
            infoIds.put(info, id);
            if (info.getBlockState().getBlock() instanceof MetaMachineBlock)
                machineInfoIds.set(id);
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
        short id = infoId(info);
        indices[index] = id;
        if (machineInfoIds.get(id)) {
            machineIndices.add(index);
        } else if (previous != null) {
            machineIndices.remove(index);
        }
        return previous;
    }

    @Override
    public @Nullable BlockInfo remove(@Nullable Object key) {
        int index = indexOf(key);
        if (index < 0) return null;
        BlockInfo previous = infoAt(index);
        if (previous != null) {
            indices[index] = NO_BLOCK;
            machineIndices.remove(index);
            size--;
        }
        return previous;
    }

    @Override
    public void clear() {
        Arrays.fill(indices, NO_BLOCK);
        blockInfoList.clear();
        infoIds.clear();
        machineInfoIds.clear();
        machineIndices.clear();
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
                    machineIndices.remove(last);
                    size--;
                    last = -1;
                }
            };
        }
    }
}
