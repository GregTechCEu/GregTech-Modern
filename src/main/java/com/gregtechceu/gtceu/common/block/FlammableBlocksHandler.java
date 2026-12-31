package com.gregtechceu.gtceu.common.block;

import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;

public class FlammableBlocksHandler {

    public static void register() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        // spotless:off
        fire.setFlammable(GTBlocks.RUBBER_LOG.get(),           5, 5);
        fire.setFlammable(GTBlocks.RUBBER_LEAVES.get(),        30, 60);
        fire.setFlammable(GTBlocks.STRIPPED_RUBBER_LOG.get(),  5, 5);
        fire.setFlammable(GTBlocks.STRIPPED_RUBBER_WOOD.get(), 5, 5);
        fire.setFlammable(GTBlocks.RUBBER_PLANK.get(),         5, 20);
        fire.setFlammable(GTBlocks.RUBBER_SLAB.get(),          5, 20);
        fire.setFlammable(GTBlocks.RUBBER_FENCE.get(),         5, 20);
        fire.setFlammable(GTBlocks.RUBBER_STAIRS.get(),        5, 20);
        fire.setFlammable(GTBlocks.RUBBER_FENCE_GATE.get(),    5, 20);

        fire.setFlammable(GTBlocks.TREATED_WOOD_PLANK.get(),      5, 20);
        fire.setFlammable(GTBlocks.TREATED_WOOD_SLAB.get(),       5, 20);
        fire.setFlammable(GTBlocks.TREATED_WOOD_FENCE.get(),      5, 20);
        fire.setFlammable(GTBlocks.TREATED_WOOD_STAIRS.get(),     5, 20);
        fire.setFlammable(GTBlocks.TREATED_WOOD_FENCE_GATE.get(), 5, 20);
        // spotless:on
    }
}
