package com.gregtechceu.gtceu.common.data.loot;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class GTLootContextParamSets {

    public static final LootContextParamSet SPOILAGE = new LootContextParamSet.Builder()
            .required(LootContextParams.ORIGIN)
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.BLOCK_ENTITY)
            .optional(LootContextParams.BLOCK_STATE)
            .build();

    public static void init() {
        LootContextParamSets.REGISTRY.put(GTCEu.id("spoilage"), SPOILAGE);
    }
}
