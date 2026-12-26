package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import java.util.function.Function;

/**
 * Called when a spoilable item is first ticked, to determine the number of ticks until the item spoils.
 */
public interface SpoilDurationProvider {

    // spotless:off
    Codec<SpoilDurationProvider> DISPATCH_CODEC = GTRegistries.SPOIL_DURATION_PROVIDER_TYPES.byNameCodec()
            .dispatchStable(SpoilDurationProvider::codec, Function.identity());
    // spotless:on

    MapCodec<? extends SpoilDurationProvider> codec();

    /**
     * Returns the number of ticks until the item should spoil.
     * 
     * @param stack    The ItemStack to get the tick count for.
     * @param behavior The spoilage behaviour for this item.
     * @return The tick count.
     */
    long getTicks(ItemStack stack, SpoilableItemBehavior behavior);
}
