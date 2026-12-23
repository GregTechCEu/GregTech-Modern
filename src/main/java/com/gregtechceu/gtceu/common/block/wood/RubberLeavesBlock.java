package com.gregtechceu.gtceu.common.block.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RubberLeavesBlock extends LeavesBlock {

    public RubberLeavesBlock(Properties properties) {
        super(properties);
    }

    // Why do I have to make an overriding class to set the fire properties of a block
    // thanks forge
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // Same as vanilla leaves
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // Same as vanilla leaves
        return 30;
    }
}
