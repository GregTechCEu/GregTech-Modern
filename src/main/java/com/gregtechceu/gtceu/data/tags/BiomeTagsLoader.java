package com.gregtechceu.gtceu.data.tags;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;

import com.tterrag.registrate.providers.RegistrateTagsProvider;

@SuppressWarnings("unchecked")
public class BiomeTagsLoader {

    public static void init(RegistrateTagsProvider.Impl<Biome> provider) {
        provider.addTag(CustomTags.HAS_RUBBER_TREE)
                .addTags(Tags.Biomes.IS_SWAMP, BiomeTags.IS_FOREST, BiomeTags.IS_JUNGLE);
    }
}
