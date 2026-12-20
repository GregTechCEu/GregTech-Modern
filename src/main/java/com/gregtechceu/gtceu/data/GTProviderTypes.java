package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;
import com.gregtechceu.gtceu.data.providers.GTLootModifierProvider;
import com.gregtechceu.gtceu.data.providers.SoundEntryProvider;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.biome.Biome;

import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateTagsProvider;
import org.jetbrains.annotations.ApiStatus;

import static com.tterrag.registrate.providers.ProviderType.*;

// Custom registrate data provider types
@ApiStatus.NonExtendable
public interface GTProviderTypes {

    // spotless:off

    // SERVER DATA
    ProviderType<GTLootModifierProvider> GLOBAL_LOOT_MODIFIER = registerProvider("global_loot_modifier", c -> new GTLootModifierProvider(c.parent(), c.output(), c.provider()));
    ProviderType<RegistrateTagsProvider.IntrinsicImpl<Material>> MATERIAL_TAGS = registerIntrinsicTag("tags/material", "materials", GTRegistries.Keys.MATERIAL, Material::getKey);
    ProviderType<RegistrateTagsProvider.IntrinsicImpl<TagPrefix>> TAG_PREFIX_TAGS = registerIntrinsicTag("tags/tag_prefix", "tag_prefixes", GTRegistries.Keys.TAG_PREFIX, TagPrefix::getKey);
    ProviderType<RegistrateTagsProvider.Impl<DamageType>> DAMAGE_TYPE_TAGS = registerDynamicTag("tags/damage_type", "damage_types", Registries.DAMAGE_TYPE);
    ProviderType<RegistrateTagsProvider.Impl<Biome>> BIOME_TAGS = registerDynamicTag("tags/biome", "biomes", Registries.BIOME);

    // CLIENT DATA
    // registering the provider makes it generate automatically
    ProviderType<SoundEntryProvider> SOUND_ENTRY = registerProvider("sound_entry", c -> new SoundEntryProvider(c.parent(), c.output(), c.fileHelper()));

    // we only register these so the class gets loaded. the key gets overwritten in #initPre.
    @ApiStatus.Internal
    ProviderType<GTBlockstateProvider> EX_BLOCKSTATE_PROVIDER = registerProvider("ex_blockstate", GTBlockstateProvider::new);
    @ApiStatus.Internal
    ProviderType<GTLangProvider> EX_LANG_PROVIDER = registerProvider("ex_lang", GTLangProvider::new);

    // spotless:on
}
