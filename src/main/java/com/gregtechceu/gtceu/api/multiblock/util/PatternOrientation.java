package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public record PatternOrientation(Direction front, Direction upwards, boolean flipped) {

    public PatternOrientation {
        if (front.getAxis() == upwards.getAxis()) {
            upwards = front.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
        }
    }

    public static PatternOrientation of(MultiblockMachineDefinition definition, boolean flipped) {
        RotationState rotState = definition.getRotationState();
        // TODO fix when rotation state is broken between 2 values
        Direction front = rotState.defaultDirection;
        Direction up = rotState == RotationState.Y_AXIS ? Direction.NORTH : Direction.UP;
        return new PatternOrientation(front, up, flipped);
    }

    public static PatternOrientation of(MultiblockControllerMachine machine, boolean flipped) {
        return new PatternOrientation(machine.getFrontFacing(), machine.getUpwardsFacing(), flipped);
    }

    public static PatternOrientation of(MultiblockControllerMachine machine) {
        return of(machine, machine.isFlipped());
    }

    public Direction absolute(RelativeDirection relativeDir) {
        return relativeDir.getRelativeFacing(front, upwards, flipped);
    }

    public Direction[] absolute(RelativeDirection[] relatives) {
        Direction[] result = new Direction[relatives.length];
        for (int i = 0; i < relatives.length; i++) {
            result[i] = absolute(relatives[i]);
        }
        return result;
    }

    public RelativeDirection relative(Direction absolute) {
        for (RelativeDirection relativeDir : RelativeDirection.VALUES) {
            if (absolute(relativeDir) == absolute) return relativeDir;
        }
        throw new IllegalStateException("No relative direction found for %s in %s".formatted(absolute, this));
    }

    public Direction transformDirection(Direction direction, PatternOrientation target) {
        if (this.equals(target)) return direction;
        return target.absolute(relative(direction));
    }

    public BlockPos transformOffset(Vec3i offset, PatternOrientation target) {
        if (this.equals(target)) return new BlockPos(offset);
        return BlockPos.ZERO.mutable()
                .move(transformDirection(Direction.EAST, target), offset.getX())
                .move(transformDirection(Direction.UP, target), offset.getY())
                .move(transformDirection(Direction.SOUTH, target), offset.getZ())
                .immutable();
    }

    @SuppressWarnings("unchecked")
    public BlockState transformState(BlockState state, PatternOrientation target) {
        if (this.equals(target)) return state;
        BlockState result = state;
        for (Property<?> property : state.getProperties()) {
            if (property instanceof DirectionProperty directionProperty) {
                Direction rotated = transformDirection(state.getValue(directionProperty), target);
                if (directionProperty.getPossibleValues().contains(rotated)) {
                    result = result.setValue(directionProperty, rotated);
                }
            } else if (property instanceof EnumProperty<?> enumProperty &&
                    enumProperty.getValueClass() == Direction.Axis.class) {
                        EnumProperty<Direction.Axis> axisProperty = (EnumProperty<Direction.Axis>) enumProperty;
                        Direction positive = Direction.fromAxisAndDirection(state.getValue(axisProperty),
                                Direction.AxisDirection.POSITIVE);
                        Direction.Axis rotated = transformDirection(positive, target).getAxis();
                        if (axisProperty.getPossibleValues().contains(rotated)) {
                            result = result.setValue(axisProperty, rotated);
                        }
                    }
        }
        return result;
    }
}
