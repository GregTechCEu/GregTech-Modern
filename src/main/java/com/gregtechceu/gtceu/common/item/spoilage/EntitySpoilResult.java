package com.gregtechceu.gtceu.common.item.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilContext;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilResultProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

/**
 * A spoil result that spawns an entity.
 * Setting a count changes the number of entities spoiled.
 */
public record EntitySpoilResult(Holder<EntityType<?>> entityType, int count) implements SpoilResultProvider {

    // spotless:off
    public static final MapCodec<EntitySpoilResult> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RegistryFixedCodec.create(Registries.ENTITY_TYPE).fieldOf("entity_type").forGetter(EntitySpoilResult::entityType),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("count", 1).forGetter(EntitySpoilResult::count)
    ).apply(instance, EntitySpoilResult::new));
    // spotless:on

    @Override
    public MapCodec<? extends SpoilResultProvider> codec() {
        return CODEC;
    }

    @Override
    public Component getTooltip(ItemStack stack, SpoilableItemBehavior behavior) {
        return Component.literal(count * stack.getCount() + "x ").withStyle(ChatFormatting.GRAY)
                .append(entityType.value().getDescription());
    }

    @Override
    public @Nullable ItemStack getSpoilResult(ItemStack originalStack, ItemStack currentResult, SpoilableItemBehavior behavior,
                                              SpoilContext spoilContext, long ticksOverdue, boolean simulate) {
        if (!simulate) {
            SpoilUtils.spawnEntity(spoilContext, entityType.value(), count * originalStack.getCount());
        }
        return null;
    }
}
