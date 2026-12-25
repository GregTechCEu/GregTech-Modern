package com.gregtechceu.gtceu.common.data.item;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilDurationProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilResultProvider;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.item.spoilage.ConstantSpoilDuration;
import com.gregtechceu.gtceu.common.item.spoilage.EntitySpoilResult;
import com.gregtechceu.gtceu.common.item.spoilage.ItemSpoilResult;

import com.mojang.serialization.MapCodec;
import com.tterrag.registrate.util.entry.RegistryEntry;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
public class GTSpoilageProviders {

    public static final RegistryEntry<MapCodec<? extends SpoilDurationProvider>, MapCodec<ConstantSpoilDuration>> CONSTANT_TICK_DURATION = REGISTRATE
            .simple("constant", GTRegistries.Keys.SPOIL_DURATION_PROVIDER_TYPE, () -> ConstantSpoilDuration.CODEC);

    public static final RegistryEntry<MapCodec<? extends SpoilResultProvider>, MapCodec<ItemSpoilResult>> ITEM_SPOIL_RESULT = REGISTRATE
            .simple("item_result", GTRegistries.Keys.SPOIL_RESULT_PROVIDER_TYPE, () -> ItemSpoilResult.CODEC);

    public static final RegistryEntry<MapCodec<? extends SpoilResultProvider>, MapCodec<EntitySpoilResult>> ENTITY_SPOIL_RESULT = REGISTRATE
            .simple("entity_result", GTRegistries.Keys.SPOIL_RESULT_PROVIDER_TYPE, () -> EntitySpoilResult.CODEC);

    public static void init() {}
}
