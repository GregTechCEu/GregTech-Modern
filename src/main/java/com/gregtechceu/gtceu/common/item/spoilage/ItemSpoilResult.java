package com.gregtechceu.gtceu.common.item.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilContext;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilResultProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A spoil result that simply converts each item in the spoiled stack to a different item.
 * The spoil result stack's count will multiply the amount of spoilage produced by that factor.
 */
public record ItemSpoilResult(ItemStack item) implements SpoilResultProvider {

    // spotless:off
    public static final MapCodec<ItemSpoilResult> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(ItemSpoilResult::item)
    ).apply(instance, ItemSpoilResult::new));
    // spotless:on

    @Override
    public MapCodec<? extends SpoilResultProvider> codec() {
        return CODEC;
    }

    @Override
    public Component getTooltip(ItemStack stack, SpoilableItemBehavior behavior) {
        ItemStack result = item.copyWithCount(item.getCount() * stack.getCount());
        return Component.literal(item.getCount() * stack.getCount() + "x ").withStyle(ChatFormatting.GRAY).append(result.getHoverName());
    }

    @Override
    public ItemStack getSpoilResult(ItemStack originalStack, ItemStack currentResult, SpoilableItemBehavior behavior,
                                    SpoilContext spoilContext, long ticksOverdue, boolean simulate) {
        return item.copyWithCount(item.getCount() * originalStack.getCount());
    }
}
