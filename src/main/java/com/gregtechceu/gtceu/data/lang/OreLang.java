package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class OreLang {

    public static void init(GTLangProvider provider) {
        initDataRegistryEntryNames(provider, GTRegistries.Keys.ORE_VEIN);
        initDataRegistryEntryNames(provider, GTRegistries.Keys.BEDROCK_FLUID);
    }

    public static void initDataRegistryEntryNames(GTLangProvider provider, ResourceKey<? extends Registry<?>> registry) {
        var lookup = provider.getRegistries().lookupOrThrow(registry);
        lookup.listElementIds().forEach(key -> {
            ResourceLocation id = key.location();
            provider.add(Util.makeDescriptionId(key.registry().getPath(), id), FormattingUtil.toEnglishName(id.getPath()));
        });
    }
}
