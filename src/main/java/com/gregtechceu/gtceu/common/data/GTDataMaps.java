package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class GTDataMaps {

    /**
     * @see com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior
     */
    public static final DataMapType<Item, SpoilableItemBehavior> SPOILABLE_BEHAVIOR = DataMapType.builder(
            GTCEu.id("spoilable_behavior"), Registries.ITEM, SpoilableItemBehavior.CODEC).build();

    public static void init(IEventBus modBus) {
        modBus.register(GTDataMaps.class);
    }

    @SubscribeEvent
    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(SPOILABLE_BEHAVIOR);
    }
}
