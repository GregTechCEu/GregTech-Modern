package com.gregtechceu.gtceu.data.dynamic;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.FluidProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.OreProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.FluidState;
import com.gregtechceu.gtceu.api.fluids.GTFluid;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.Tags;
import net.minecraftforge.versions.forge.ForgeVersion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@SuppressWarnings("deprecation")
public class DynamicTagHandler {

    public static <T> void generateDynamicTags(Map<ResourceLocation, List<TagLoader.EntryWithSource>> parsedTags,
                                               Registry<T> registry) {
        long startTime = System.currentTimeMillis();

        if (registry == BuiltInRegistries.ITEM) {
            generateItemTags(parsedTags);
        } else if (registry == BuiltInRegistries.BLOCK) {
            generateBlockTags(parsedTags);
        } else if (registry == BuiltInRegistries.FLUID) {
            generateFluidTags(parsedTags);
        } else {
            // skip printing the "tag generation took ..." message if this isn't one of the registries we're
            // generating tags for
            return;
        }

        GTCEu.LOGGER.info("GregTech dynamic {} tag generation took {}ms", registry.key().location().getPath(),
                System.currentTimeMillis() - startTime);
    }

    private static void generateItemTags(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        ItemMaterialData.MATERIAL_ENTRY_ITEM_MAP.forEach((entry, itemLikes) -> {
            if (itemLikes.isEmpty()) return;
            var material = entry.material();
            var entries = itemLikes.stream().map(v -> makeItemEntry(v.get())).collect(toArrayList());

            var prefixTagKeys = entry.tagPrefix().getAllItemTags(material);
            for (TagKey<Item> prefixTag : prefixTagKeys) {
                tags.computeIfAbsent(prefixTag.location(), path -> new ArrayList<>()).addAll(entries);
            }
            for (TagKey<Item> materialTag : material.getItemTags()) {
                tags.computeIfAbsent(materialTag.location(), path -> new ArrayList<>()).addAll(entries);
            }

            if (entry.tagPrefix() == TagPrefix.crushed && material.hasProperty(PropertyKey.ORE)) {
                OreProperty ore = material.getPropertyOrThrow(PropertyKey.ORE);
                if (!ore.hasWashedInFluid()) return;
                Material washedIn = ore.getWashedIn().first();
                ResourceLocation generalTag = CustomTags.CHEM_BATH_WASHABLE.location();
                ResourceLocation specificTag = generalTag.withSuffix("/" + washedIn.getName());

                tags.computeIfAbsent(generalTag, path -> new ArrayList<>()).addAll(entries);
                tags.computeIfAbsent(specificTag, path -> new ArrayList<>()).addAll(entries);
            }
        });

        GTMaterialItems.TOOL_ITEMS.rowMap().forEach((material, map) -> {
            map.values().forEach(item -> {
                if (item == null) return;
                var entry = makeItemEntry(item);
                for (TagKey<Item> tag : item.get().getToolType().itemTags) {
                    tags.computeIfAbsent(tag.location(), path -> new ArrayList<>()).add(entry);
                }
            });
        });

        GTMaterialItems.ARMOR_ITEMS.rowMap().forEach((material, map) -> {
            map.forEach((type, item) -> {
                if (item != null) {
                    var entry = new TagLoader.EntryWithSource(TagEntry.element(item.getId()),
                            GTValues.CUSTOM_TAG_SOURCE);
                    tags.computeIfAbsent(ItemTags.TRIMMABLE_ARMOR.location(), $ -> new ArrayList<>())
                            .add(entry);
                    tags.computeIfAbsent(switch (type) {
                        case HELMET -> Tags.Items.ARMORS_HELMETS.location();
                        case CHESTPLATE -> Tags.Items.ARMORS_CHESTPLATES.location();
                        case LEGGINGS -> Tags.Items.ARMORS_LEGGINGS.location();
                        case BOOTS -> Tags.Items.ARMORS_BOOTS.location();
                    }, $ -> new ArrayList<>()).add(entry);
                }
            });
        });

        if (!GTCEu.Mods.isAE2Loaded()) {
            return;
        }
        // If AE2 is loaded, add the Fluid P2P attunement tag to all the buckets
        var p2pFluidAttunements = ResourceLocation.fromNamespaceAndPath(GTValues.MODID_APPENG,
                "p2p_attunements/fluid_p2p_tunnel");
        for (Material material : GTRegistries.MATERIALS) {
            FluidProperty property = material.getProperty(PropertyKey.FLUID);
            if (property == null) {
                continue;
            }
            for (FluidStorageKey key : FluidStorageKey.allKeys()) {
                Fluid fluid = property.get(key);
                if (fluid == null || fluid.getBucket() == Items.AIR) {
                    continue;
                }
                var entry = makeItemEntry(fluid.getBucket());
                tags.computeIfAbsent(p2pFluidAttunements, path -> new ArrayList<>()).add(entry);
            }
        }
    }

    private static void generateBlockTags(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tagMap) {
        ItemMaterialData.MATERIAL_ENTRY_BLOCK_MAP.forEach((entry, blocks) -> {
            if (blocks.isEmpty()) return;
            var material = entry.material();

            var entries = blocks.stream().map(DynamicTagHandler::makeBlockEntry).collect(toArrayList());
            var materialTags = entry.tagPrefix().getAllBlockTags(material);
            for (TagKey<Block> materialTag : materialTags) {
                tagMap.computeIfAbsent(materialTag.location(), path -> new ArrayList<>()).addAll(entries);
            }
            // Add tool tags
            if (!entry.isIgnored() && !entry.tagPrefix().miningToolTag().isEmpty()) {
                tagMap.computeIfAbsent(CustomTags.TOOL_TIERS[material.getBlockHarvestLevel()].location(),
                        path -> new ArrayList<>()).addAll(entries);
                if (material.hasProperty(PropertyKey.WOOD)) {
                    // Wood blocks with this tag always allow a Wrench, but only allow an Axe if the config is
                    // not set. Pickaxe is never allowed (special case)
                    if (entry.tagPrefix().miningToolTag()
                            .contains(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)) {
                        tagMap.computeIfAbsent(CustomTags.MINEABLE_WITH_WRENCH.location(),
                                path -> new ArrayList<>()).addAll(entries);
                        if (!ConfigHolder.INSTANCE.machines.requireGTToolsForBlocks) {
                            tagMap.computeIfAbsent(BlockTags.MINEABLE_WITH_AXE.location(),
                                    path -> new ArrayList<>())
                                    .addAll(entries);
                        }
                    } else {
                        // Other wood stuff should still get the Axe tag
                        tagMap.computeIfAbsent(BlockTags.MINEABLE_WITH_AXE.location(), path -> new ArrayList<>())
                                .addAll(entries);
                    }
                } else {
                    for (var tag : entry.tagPrefix().miningToolTag()) {
                        tagMap.computeIfAbsent(tag.location(), path -> new ArrayList<>()).addAll(entries);
                    }
                }
            }

            if (entry.tagPrefix() == TagPrefix.oreEndstone) {
                // Make endstone-based ores dragon-immune
                tagMap.computeIfAbsent(BlockTags.DRAGON_IMMUNE.location(), $ -> new ArrayList<>()).addAll(entries);
            }

            if (entry.tagPrefix() == TagPrefix.frameGt) {
                tagMap.computeIfAbsent(CustomTags.SLOW_WALKABLE_BLOCKS.location(), path -> new ArrayList<>())
                        .addAll(entries);
            }
        });

        GTRegistries.MACHINES.forEach(machine -> {
            tagMap.computeIfAbsent(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH.location(),
                    path -> new ArrayList<>()).add(makeBlockEntry(machine.getBlock()));
        });

        // if config is NOT enabled, add the "configurable" mineability tags to the pickaxe tag
        if (!ConfigHolder.INSTANCE.machines.requireGTToolsForBlocks) {
            var tagList = tagMap.computeIfAbsent(BlockTags.MINEABLE_WITH_PICKAXE.location(),
                    path -> new ArrayList<>());

            tagList.add(makeTagEntry(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH));
            tagList.add(makeTagEntry(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER));
        }
    }

    private static void generateFluidTags(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tagMap) {
        for (Material material : GTRegistries.MATERIALS) {
            FluidProperty property = material.getProperty(PropertyKey.FLUID);
            if (property == null) {
                continue;
            }
            for (FluidStorageKey key : FluidStorageKey.allKeys()) {
                Fluid fluid = property.get(key);
                if (fluid == null) {
                    continue;
                }
                ItemMaterialData.FLUID_MATERIAL.put(fluid, material);

                TagLoader.EntryWithSource entry = makeFluidEntry(fluid);

                ResourceLocation fluidIdTag = fluid.builtInRegistryHolder().key().location();
                fluidIdTag = ResourceLocation.fromNamespaceAndPath(ForgeVersion.MOD_ID, fluidIdTag.getPath());
                tagMap.computeIfAbsent(fluidIdTag, path -> new ArrayList<>()).add(entry);
                FluidState state;

                if (fluid instanceof GTFluid gtFluid) {
                    state = gtFluid.getState();
                } else {
                    state = key.getDefaultFluidState();
                }
                tagMap.computeIfAbsent(state.getTagKey().location(), path -> new ArrayList<>()).add(entry);

                if (key == FluidStorageKeys.LIQUID && material.requiresMetalFreezing()) {
                    tagMap.computeIfAbsent(CustomTags.FREEZABLE_FLUIDS.location(), path -> new ArrayList<>())
                            .add(entry);
                }
                if (key.getExtraTag() != null) {
                    tagMap.computeIfAbsent(key.getExtraTag().location(), path -> new ArrayList<>()).add(entry);
                }
            }
        }
    }

    private static <T> Collector<T, ?, ArrayList<T>> toArrayList() {
        return Collectors.toCollection(ArrayList::new);
    }

    private static TagLoader.EntryWithSource makeItemEntry(ItemLike item) {
        return makeElementEntry(item.asItem().builtInRegistryHolder().key().location());
    }

    private static TagLoader.EntryWithSource makeBlockEntry(Supplier<? extends Block> block) {
        return makeBlockEntry(block.get());
    }

    private static TagLoader.EntryWithSource makeBlockEntry(Block block) {
        return makeElementEntry(block.builtInRegistryHolder().key().location());
    }

    private static TagLoader.EntryWithSource makeFluidEntry(Fluid fluid) {
        return makeElementEntry(fluid.builtInRegistryHolder().key().location());
    }

    private static TagLoader.EntryWithSource makeElementEntry(ResourceLocation id) {
        return new TagLoader.EntryWithSource(TagEntry.element(id), GTValues.CUSTOM_TAG_SOURCE);
    }

    private static TagLoader.EntryWithSource makeTagEntry(TagKey<?> tag) {
        return new TagLoader.EntryWithSource(TagEntry.tag(tag.location()), GTValues.CUSTOM_TAG_SOURCE);
    }
}
