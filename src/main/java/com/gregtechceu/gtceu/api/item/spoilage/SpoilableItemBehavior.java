package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.common.item.spoilage.ConstantSpoilDuration;
import com.gregtechceu.gtceu.common.item.spoilage.EntitySpoilResult;
import com.gregtechceu.gtceu.common.item.spoilage.ItemSpoilResult;
import com.gregtechceu.gtceu.data.datamap.DataMapsHandler;
import com.gregtechceu.gtceu.utils.codec.GTCodecUtils;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Data describing how a specific {@link Item} should spoil.<br>
 * Attached as a {@link DataMapType data map} to the item registry.<br>
 * <br>
 * <p>
 * The data map file should be located in your data folder at <code>gtceu/data_maps/item/spoilable_behavior.json</code><br>
 * Data can be defined via Java datagen (see {@link DataMapsHandler} for an example using registrate), JSON, or KJS.<br>
 * See the <a href="https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps">NeoForge documentation</a> for more info.
 */
public record SpoilableItemBehavior(SpoilDurationProvider durationProvider, List<SpoilResultProvider> resultProviders) {

    public SpoilableItemBehavior(SpoilDurationProvider durationProvider, List<SpoilResultProvider> resultProviders) {
        this.durationProvider = durationProvider;
        this.resultProviders = Collections.unmodifiableList(resultProviders);
    }

    // spotless:off
    public static final Codec<SpoilableItemBehavior> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.withAlternative(SpoilDurationProvider.DISPATCH_CODEC, GTCodecUtils.NON_NEGATIVE_LONG, ConstantSpoilDuration::new)
                    .fieldOf("duration").forGetter(SpoilableItemBehavior::durationProvider),
            SpoilResultProvider.DISPATCH_CODEC.listOf(1, 32).fieldOf("results").forGetter(SpoilableItemBehavior::resultProviders)
    ).apply(instance, SpoilableItemBehavior::new));
    // spotless:on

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

        public Builder result(Holder<Item> result, int count) {
            return result(new ItemSpoilResult(count, result));
        }

        public Builder result(Holder<Item> result) {
            return result(result, 1);
        }

        public Builder entityResult(Holder<EntityType<?>> entityType, int count) {
            return result(new EntitySpoilResult(count, entityType));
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
