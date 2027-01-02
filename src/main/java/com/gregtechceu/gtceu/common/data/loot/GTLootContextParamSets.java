package com.gregtechceu.gtceu.common.data.loot;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.core.mixins.LootContextParamSetsAccessor;

import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class GTLootContextParamSets {

    public static final LootContextParamSet SPOILAGE = new LootContextParamSet.Builder()
            .required(LootContextParams.ORIGIN)
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.BLOCK_ENTITY)
            .optional(LootContextParams.BLOCK_STATE)
            .build();

    public static void init() {
        LootContextParamSetsAccessor.gtceu$getREGISTRY().put(GTCEu.id("spoilage"), SPOILAGE);
    }
}
