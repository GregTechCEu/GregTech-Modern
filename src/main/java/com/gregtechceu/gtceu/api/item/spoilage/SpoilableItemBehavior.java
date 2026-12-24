package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.common.item.spoilage.ConstantSpoilDuration;
import com.gregtechceu.gtceu.utils.codec.GTCodecUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.List;

/**
 * Data describing how a specific {@link Item} should spoil.<br>
 * Attached as a {@link DataMapType data map} to the item registry.<br><br>
 * <p>
 * The data map file should be located in your mod's data folder at <code>gtceu/data_maps/item/spoilable_behavior.json.</code><br>
 * Data can be defined via java datagen, JSON, or KJS.<br>
 * See the <a href="https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps">NeoForge documentation</a> for more info.
 */
public record SpoilableItemBehavior(SpoilDurationProvider durationProvider, List<SpoilResultProvider> resultProviders) {

    // spotless:off
    public static final Codec<SpoilableItemBehavior> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.withAlternative(SpoilDurationProvider.DISPATCH_CODEC, GTCodecUtils.NON_NEGATIVE_LONG, ConstantSpoilDuration::new)
                    .fieldOf("duration").forGetter(SpoilableItemBehavior::durationProvider),
            SpoilResultProvider.DISPATCH_CODEC.listOf(1, 32).fieldOf("results").forGetter(SpoilableItemBehavior::resultProviders)
    ).apply(instance, SpoilableItemBehavior::new));
    // spotless:on

}
