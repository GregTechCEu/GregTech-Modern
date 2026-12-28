package com.gregtechceu.gtceu.api.multiblock.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

import lombok.Getter;

/**
 * Moves positions from one orientation and anchor to another: the source anchor lands on the target anchor and the
 * rest of the structure is rotated (and flipped) around it.
 * <p>
 * Where each side's +X, +Y and +Z axes point on the other side is worked out once. Converting a position either way
 * is then the offset from that side's anchor dotted with the other side's axes, which reads the rotation matrix by rows
 * in one direction and by columns (its transpose, which is its inverse) in the other.
 */

/**
 * Move blockPoses from one Orientation to another Orientation, used in autobuilding and StructureBlockMap
 */
public final class StructureTransform {

    @Getter
    private final BlockPos fromAnchor, toAnchor;
    @Getter
    private final PatternOrientation from, to;

    private final Direction xTo, yTo, zTo;
    private final Direction xFrom, yFrom, zFrom;

    public StructureTransform(BlockPos fromAnchor, PatternOrientation from, BlockPos toAnchor, PatternOrientation to) {
        this.fromAnchor = fromAnchor.immutable();
        this.from = from;
        this.toAnchor = toAnchor.immutable();
        this.to = to;
        this.xTo = from.transformDirection(Direction.EAST, to);
        this.yTo = from.transformDirection(Direction.UP, to);
        this.zTo = from.transformDirection(Direction.SOUTH, to);
        this.xFrom = to.transformDirection(Direction.EAST, from);
        this.yFrom = to.transformDirection(Direction.UP, from);
        this.zFrom = to.transformDirection(Direction.SOUTH, from);
        // to and from are rows and columns of the same matrix so they must match
        assert xFrom.getStepY() == yTo.getStepX() && xFrom.getStepZ() == zTo.getStepX() &&
                yFrom.getStepZ() == zTo.getStepY() : "inconsistent transform " + from + " -> " + to;
    }

    public BlockPos toTarget(BlockPos sourcePos) {
        int dx = sourcePos.getX() - fromAnchor.getX();
        int dy = sourcePos.getY() - fromAnchor.getY();
        int dz = sourcePos.getZ() - fromAnchor.getZ();
        return new BlockPos(toAnchor.getX() + dot(xFrom, dx, dy, dz),
                toAnchor.getY() + dot(yFrom, dx, dy, dz),
                toAnchor.getZ() + dot(zFrom, dx, dy, dz));
    }

    public BlockPos toSource(BlockPos targetPos) {
        int dx = targetPos.getX() - toAnchor.getX();
        int dy = targetPos.getY() - toAnchor.getY();
        int dz = targetPos.getZ() - toAnchor.getZ();
        return new BlockPos(fromAnchor.getX() + dot(xTo, dx, dy, dz),
                fromAnchor.getY() + dot(yTo, dx, dy, dz),
                fromAnchor.getZ() + dot(zTo, dx, dy, dz));
    }

    public Vec3i targetSize(Vec3i sourceSize) {
        int[] size = new int[3];
        size[xTo.getAxis().ordinal()] = sourceSize.getX();
        size[yTo.getAxis().ordinal()] = sourceSize.getY();
        size[zTo.getAxis().ordinal()] = sourceSize.getZ();
        return new Vec3i(size[0], size[1], size[2]);
    }

    public int targetX(int x, int y, int z) {
        return toAnchor.getX() + dot(xFrom, x - fromAnchor.getX(), y - fromAnchor.getY(), z - fromAnchor.getZ());
    }

    public int targetY(int x, int y, int z) {
        return toAnchor.getY() + dot(yFrom, x - fromAnchor.getX(), y - fromAnchor.getY(), z - fromAnchor.getZ());
    }

    public int targetZ(int x, int y, int z) {
        return toAnchor.getZ() + dot(zFrom, x - fromAnchor.getX(), y - fromAnchor.getY(), z - fromAnchor.getZ());
    }

    private static int dot(Direction dir, int x, int y, int z) {
        return dir.getStepX() * x + dir.getStepY() * y + dir.getStepZ() * z;
    }
}
