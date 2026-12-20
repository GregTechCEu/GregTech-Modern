package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.data.providers.SoundEntryProvider;

import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateTagsProvider;
import org.jetbrains.annotations.ApiStatus;

// Custom registrate data provider types
@ApiStatus.NonExtendable
public interface GTProviderTypes {

    // spotless:off
    public static final ProviderType<RegistrateTagsProvider.IntrinsicImpl<Material>> MATERIAL_TAGS = ProviderType
            .registerIntrinsicTag("tags/material", "materials", GTRegistries.Keys.MATERIAL, Material::getKey);

    public static final ProviderType<RegistrateTagsProvider.IntrinsicImpl<TagPrefix>> TAG_PREFIX_TAGS = ProviderType
            .registerIntrinsicTag("tags/tag_prefix", "tag_prefixes", GTRegistries.Keys.TAG_PREFIX, TagPrefix::getKey);

    // registering the provider makes it generate automatically
    ProviderType<SoundEntryProvider> SOUND_ENTRY = ProviderType
            .registerProvider("sound_entry", c -> new SoundEntryProvider(c.parent(), c.output(), c.fileHelper()));

    // spotless:on
}
