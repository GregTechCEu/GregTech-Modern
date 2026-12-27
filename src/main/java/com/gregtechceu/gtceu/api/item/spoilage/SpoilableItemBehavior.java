package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.common.item.spoilage.ConstantSpoilDuration;
import com.gregtechceu.gtceu.common.item.spoilage.EntitySpoilResult;
import com.gregtechceu.gtceu.common.item.spoilage.ItemSpoilResult;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Data describing how a specific {@link Item} should spoil.<br>
 */
public record SpoilableItemBehavior(SpoilDurationProvider durationProvider, List<SpoilResultProvider> resultProviders) {

    public SpoilableItemBehavior(SpoilDurationProvider durationProvider, List<SpoilResultProvider> resultProviders) {
        this.durationProvider = durationProvider;
        this.resultProviders = Collections.unmodifiableList(resultProviders);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private @Nullable SpoilDurationProvider durationProvider = null;
        private final List<SpoilResultProvider> resultProviders = new ArrayList<>();

        public Builder ticks(long ticks) {
            this.durationProvider = new ConstantSpoilDuration(ticks);
            return this;
        }

        public Builder duration(SpoilDurationProvider durationProvider) {
            this.durationProvider = durationProvider;
            return this;
        }

        public Builder result(SpoilResultProvider result) {
            this.resultProviders.add(result);
            return this;
        }

        public Builder result(ItemStack result) {
            return result(new ItemSpoilResult(result));
        }

        public Builder result(ItemLike result, int count) {
            return result(new ItemStack(result.asItem(), count));
        }

        public Builder result(ItemLike result) {
            return result(result, 1);
        }

        public Builder entityResult(Holder<EntityType<?>> entityType, int count) {
            return result(new EntitySpoilResult(entityType, count));
        }

        public Builder entityResult(Holder<EntityType<?>> entityType) {
            return entityResult(entityType, 1);
        }

        public SpoilableItemBehavior build() {
            Objects.requireNonNull(durationProvider, "Duration must be set.");
            Preconditions.checkArgument(!resultProviders.isEmpty(), "Must have at least one result.");
            return new SpoilableItemBehavior(durationProvider, resultProviders);
        }
    }
}
