package com.gregtechceu.gtceu.common.block;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.core.mixins.FireBlockAccessor;

import net.minecraft.world.level.block.Blocks;

public class FlammableBlocksHandler {

    public static void register() {
        FireBlockAccessor fire = (FireBlockAccessor) Blocks.FIRE;
        // spotless:off
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_LOG.get(),           5, 5);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_LEAVES.get(),        30, 60);
        fire.gtceu$invokeSetFlammable(GTBlocks.STRIPPED_RUBBER_LOG.get(),  5, 5);
        fire.gtceu$invokeSetFlammable(GTBlocks.STRIPPED_RUBBER_WOOD.get(), 5, 5);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_PLANK.get(),         5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_SLAB.get(),          5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_FENCE.get(),         5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_STAIRS.get(),        5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.RUBBER_FENCE_GATE.get(),    5, 20);

        fire.gtceu$invokeSetFlammable(GTBlocks.TREATED_WOOD_PLANK.get(),      5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.TREATED_WOOD_SLAB.get(),       5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.TREATED_WOOD_FENCE.get(),      5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.TREATED_WOOD_STAIRS.get(),     5, 20);
        fire.gtceu$invokeSetFlammable(GTBlocks.TREATED_WOOD_FENCE_GATE.get(), 5, 20);
        // spotless:on
    }
}
