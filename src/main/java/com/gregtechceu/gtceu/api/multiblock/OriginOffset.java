package com.gregtechceu.gtceu.api.multiblock;

import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

public class OriginOffset extends Vec3i {

    public OriginOffset() {
        this(0, 0, 0);
    }

    public OriginOffset(int x, int y, int z) {
        super(x, y, z);
    }

    public static OriginOffset of(int xi, int yi, int zi) {
        return new OriginOffset(xi, yi, zi);
    }

    public static OriginOffset of(RelativeDirection direction, int amount) {
        return new OriginOffset().move(direction, amount);
    }

    public OriginOffset move(int xi, int yi, int zi) {
        return move(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT, xi, yi, zi);
    }

    public OriginOffset move(RelativeDirection x, RelativeDirection y, RelativeDirection z, int xi, int yi, int zi) {
        RelativeDirection.validateFacingsArray(new RelativeDirection[] { x, y, z });
        return move(x, xi).move(y, yi).move(z, zi);
    }

    public OriginOffset move(RelativeDirection dir, int amount) {
        Direction absolute = dir.getAbsoluteValue();

        amount *= absolute.getAxisDirection().getStep();
        switch (absolute.getAxis()) {
            case X -> this.setX(this.getX() + amount);
            case Y -> this.setY(this.getY() + amount);
            case Z -> this.setZ(this.getZ() + amount);
        }
        return this;
    }

    public OriginOffset move(RelativeDirection dir) {
        return move(dir, 1);
    }

    public int get(RelativeDirection dir) {
        Direction absolute = dir.getAbsoluteValue();
        return super.get(absolute.getAxis()) * absolute.getNormal().get(absolute.getAxis());
    }

    /**
     * Applies this offset to {@code pos} based on the front, up and flip values
     * 
     * @param pos   BlockPos to modify
     * @param front front facing direction
     * @param up    upwards facing direction
     * @param flip  whether to flip orientation
     */
    public void apply(BlockPos.MutableBlockPos pos, Direction front, Direction up, boolean flip) {
        pos.move(RelativeDirection.LEFT.getRelativeFacing(front, up, flip), this.getX());
        pos.move(RelativeDirection.UP.getRelativeFacing(front, up, flip), this.getY());
        pos.move(RelativeDirection.FRONT.getRelativeFacing(front, up, flip), this.getZ());
    }

    /**
     *
     * @return BlockPos from values
     */
    public BlockPos toBlockPos() {
        return new BlockPos(this);
    }
}
