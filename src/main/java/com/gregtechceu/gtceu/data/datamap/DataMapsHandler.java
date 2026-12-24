package com.gregtechceu.gtceu.data.datamap;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;
import com.gregtechceu.gtceu.common.data.GTDataMaps;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.misc.ComposterRecipes;

import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import com.tterrag.registrate.providers.RegistrateDataMapProvider;

public class DataMapsHandler {

    public static void init(RegistrateDataMapProvider provider) {
        final var compostables = provider.builder(NeoForgeDataMaps.COMPOSTABLES);
        ComposterRecipes.addComposterRecipes((item, chance) -> compostables.add(item.builtInRegistryHolder(),
                new Compostable(chance), false));

        final var spoilables = provider.builder(GTDataMaps.SPOILABLE_BEHAVIOR);

        spoilables.add(GTItems.MAGNETIC_GOLDEN_CARROT, SpoilableItemBehavior.builder()
                .ticks(20 * 60 * 30)
                .result(Items.GOLDEN_CARROT.builtInRegistryHolder())
                .build(), false);
    }
}
