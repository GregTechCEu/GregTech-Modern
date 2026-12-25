package com.gregtechceu.gtceu.data.datamap;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;
import com.gregtechceu.gtceu.common.data.GTDataMaps;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.misc.ComposterRecipes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import com.tterrag.registrate.providers.RegistrateDataMapProvider;

public class DataMapsHandler {

    public static void init(RegistrateDataMapProvider provider) {
        final var compostables = provider.builder(NeoForgeDataMaps.COMPOSTABLES);
        ComposterRecipes.addComposterRecipes((item, chance) -> compostables.add(item.builtInRegistryHolder(),
                new Compostable(chance), false));

        registerSpoilableBehaviors(provider.builder(GTDataMaps.SPOILABLE_BEHAVIOR));
    }

    public static void registerSpoilableBehaviors(DataMapProvider.Builder<SpoilableItemBehavior, Item> spoilables) {
        spoilables.add(GTItems.MAGNETIC_GOLDEN_CARROT, SpoilableItemBehavior.builder()
                .ticks(20 * 60 * 30)
                .result(Items.GOLDEN_CARROT.builtInRegistryHolder())
                .build(), false);

        spoilables.add(GTItems.SPOILABLE_1, SpoilableItemBehavior.builder()
                .ticks(10)
                .result(GTItems.SPOILABLE_2)
                .build(), false);

        spoilables.add(GTItems.SPOILABLE_2, SpoilableItemBehavior.builder()
                .ticks(40)
                .result(GTItems.SPOILABLE_3)
                .build(), false);

        spoilables.add(GTItems.SPOILABLE_3, SpoilableItemBehavior.builder()
                .ticks(10)
                .result(GTItems.SPOILABLE_4)
                .build(), false);

        spoilables.add(GTItems.SPOILABLE_4, SpoilableItemBehavior.builder()
                .ticks(10)
                .result(GTItems.SPOILABLE_5)
                .build(), false);

        spoilables.add(GTItems.ENTITY_SPOILABLE, SpoilableItemBehavior.builder()
                .ticks(10)
                .result(Items.DRAGON_EGG.builtInRegistryHolder(), 3)
                .entityResult(EntityType.PIG.builtInRegistryHolder(), 3)
                .build(), false);
    }
}
