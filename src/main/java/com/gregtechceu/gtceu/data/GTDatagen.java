package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;
import com.gregtechceu.gtceu.common.data.*;
import com.gregtechceu.gtceu.common.data.worldgen.*;
import com.gregtechceu.gtceu.common.registry.GTRegistration;
import com.gregtechceu.gtceu.core.mixins.registrate.RegistrateDataProviderAccessor;
import com.gregtechceu.gtceu.data.datamap.DataMapsHandler;
import com.gregtechceu.gtceu.data.lang.LangHandler;
import com.gregtechceu.gtceu.data.loot.*;
import com.gregtechceu.gtceu.data.model.BlockstateModelLoader;
import com.gregtechceu.gtceu.data.tags.*;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.tterrag.registrate.providers.DataProviderInitializer;
import com.tterrag.registrate.providers.ProviderType;

public class GTDatagen {

    public static void initPre() {
        // replace some default providers with ours
        RegistrateDataProviderAccessor.gtceu$getTypes().forcePut("blockstate", GTProviderTypes.EX_BLOCKSTATE_PROVIDER);
        RegistrateDataProviderAccessor.gtceu$getTypes().forcePut("lang", GTProviderTypes.EX_LANG_PROVIDER);

        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.BLOCKSTATE,
                p -> BlockstateModelLoader.init((GTBlockstateProvider) p));
    }

    public static void initPost() {
        DataProviderInitializer dataProviders = GTRegistration.REGISTRATE.getDataGenInitializer();

        dataProviders.add(Registries.DAMAGE_TYPE, GTDamageTypes::bootstrap);
        dataProviders.add(Registries.CONFIGURED_FEATURE, GTConfiguredFeatures::bootstrap);
        dataProviders.add(Registries.PLACED_FEATURE, GTPlacedFeatures::bootstrap);
        dataProviders.add(Registries.DENSITY_FUNCTION, GTDensityFunctions::bootstrap);
        dataProviders.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, GTBiomeModifiers::bootstrap);
        dataProviders.add(Registries.JUKEBOX_SONG, GTJukeboxSongs::bootstrap);
        dataProviders.add(Registries.ENCHANTMENT_PROVIDER, GTEnchantmentProviders::bootstrap);
        dataProviders.add(GTRegistries.Keys.BEDROCK_FLUID, GTBedrockFluids::bootstrap);
        dataProviders.add(GTRegistries.Keys.ORE_VEIN, GTOreVeins::bootstrap);

        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, BlockTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, ItemTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.FLUID_TAGS, FluidTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.ENTITY_TAGS, EntityTypeTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.TAG_PREFIX_TAGS, TagPrefixTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.DAMAGE_TYPE_TAGS, DamageTypeTagsLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.BIOME_TAGS, BiomeTagsLoader::init);

        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.LOOT, lootTableProvider -> {
            lootTableProvider.addLootAction(LootContextParamSets.CHEST, GTChestLoot::generate);
        });
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.GLOBAL_LOOT_MODIFIER, GTLootModifications::init);

        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.LANG, p -> LangHandler.init((GTLangProvider) p));
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.DATA_MAP, DataMapsHandler::init);

        // add the original as well as the replacement lang provider type because just the original didn't work
        dataProviders.addDependency(ProviderType.LANG, ProviderType.DYNAMIC);
        dataProviders.addDependency(GTProviderTypes.EX_LANG_PROVIDER, ProviderType.DYNAMIC);
        // server registry tags depend on server registries
        dataProviders.addDependency(GTProviderTypes.DAMAGE_TYPE_TAGS, ProviderType.DYNAMIC);
        dataProviders.addDependency(ProviderType.ENCHANTMENT_TAGS, ProviderType.DYNAMIC);
        dataProviders.addDependency(GTProviderTypes.BIOME_TAGS, ProviderType.DYNAMIC);
        // data maps might also depend on server registries
        dataProviders.addDependency(ProviderType.DATA_MAP, ProviderType.DYNAMIC);
    }
}
