package com.gregtechceu.gtceu.common.item.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilContext;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilResultProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

/**
 * A spoil result that simply converts each item in the spoiled stack to a different item.
 * Setting a count will multiply the amount of spoilage produced by that factor.
 */
public class ItemSpoilResult extends SpoilResultProvider {

    // spotless:off
    public static final MapCodec<ItemSpoilResult> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("count", 1).forGetter(ItemSpoilResult::getCount),
            RegistryFixedCodec.create(Registries.ITEM).fieldOf("item").forGetter(ItemSpoilResult::getItem)
    ).apply(instance, ItemSpoilResult::new));
    // spotless:on

    @Getter
    private final Holder<Item> item;

    public ItemSpoilResult(int count, Holder<Item> item) {
        super(count);
        this.item = item;
    }

    @Override
    public MapCodec<? extends SpoilResultProvider> codec() {
        return CODEC;
    }

    @Override
    public Component getTooltip(ItemStack stack, SpoilableItemBehavior behavior) {
        ItemStack result = item.value().getDefaultInstance();
        return Component.literal(count * stack.getCount() + "x ").withStyle(ChatFormatting.GRAY).append(result.getHoverName());
    }

    @Override
    public @Nullable ItemStack getSpoilResult(ItemStack originalStack, ItemStack currentResult, SpoilableItemBehavior behavior,
                                              SpoilContext spoilContext, long ticksOverdue, boolean simulate) {
        ItemStack result = item.value().getDefaultInstance();
        result.setCount(originalStack.getCount() * count);
        return result;
    }
}
