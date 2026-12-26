package com.gregtechceu.gtceu.common.item.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilDurationProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;
import com.gregtechceu.gtceu.utils.codec.GTCodecUtils;

import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A spoil duration provider that simply makes the item spoil after a given number of ticks.
 */
public record ConstantSpoilDuration(long ticks) implements SpoilDurationProvider {

    // spotless:off
    public static final MapCodec<ConstantSpoilDuration> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            GTCodecUtils.NON_NEGATIVE_LONG.fieldOf("ticks").forGetter(ConstantSpoilDuration::ticks)
    ).apply(instance, ConstantSpoilDuration::new));

    public static final Codec<ConstantSpoilDuration> INLINE_CODEC = GTCodecUtils.NON_NEGATIVE_LONG.xmap(ConstantSpoilDuration::new, ConstantSpoilDuration::ticks);
    //spotless:on

    @Override
    public MapCodec<? extends SpoilDurationProvider> codec() {
        return CODEC;
    }

    @Override
    public long getTicks(ItemStack stack, SpoilableItemBehavior behavior) {
        return ticks;
    }
}
