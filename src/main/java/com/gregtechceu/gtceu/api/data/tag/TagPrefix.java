package com.gregtechceu.gtceu.api.data.tag;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.MaterialBlock;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.OreProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.gregtechceu.gtceu.api.item.MaterialBlockItem;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import com.google.common.base.Preconditions;
import com.google.common.collect.Table;
import dev.latvian.mods.rhino.util.HideFromJS;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.function.*;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.Conditions.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
@Accessors(chain = true, fluent = true)
public class TagPrefix {

    public static final Map<TagPrefix, OreType> ORES = new Object2ObjectLinkedOpenHashMap<>();

    public static void init() {}

    public static final TagPrefixEntry ore = REGISTRATE.oreTagPrefix("stone", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("%s Ore")
            .registerOre(
                    Blocks.STONE::defaultBlockState, GTMaterials.Stone, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/stone"), false, false, true)
            .register();

    public static final TagPrefixEntry oreGranite = REGISTRATE.oreTagPrefix("granite", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Granite %s Ore")
            .registerOre(
                    Blocks.GRANITE::defaultBlockState, GTMaterials.Granite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DIRT).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/granite"))
            .register();

    public static final TagPrefixEntry oreDiorite = REGISTRATE.oreTagPrefix("diorite", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Diorite %s Ore")
            .registerOre(
                    Blocks.DIORITE::defaultBlockState, GTMaterials.Diorite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/diorite"))
            .register();

    public static final TagPrefixEntry oreAndesite = REGISTRATE
            .oreTagPrefix("andesite", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Andesite %s Ore")
            .registerOre(
                    Blocks.ANDESITE::defaultBlockState, GTMaterials.Andesite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DIRT).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/andesite"))
            .register();

    public static final TagPrefixEntry oreRedGranite = REGISTRATE
            .oreTagPrefix("red_granite", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Red Granite %s Ore")
            .registerOre(() -> GTBlocks.RED_GRANITE.getDefaultState(), GTMaterials.RedGranite,
                    BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F),
                    GTCEu.id("block/red_granite"))
            .register();

    public static final TagPrefixEntry oreMarble = REGISTRATE.oreTagPrefix("marble", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Marble %s Ore")
            .registerOre(
                    () -> GTBlocks.MARBLE.getDefaultState(), GTMaterials.Marble, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    GTCEu.id("block/marble"))
            .register();

    public static final TagPrefixEntry oreDeepslate = REGISTRATE
            .oreTagPrefix("deepslate", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Deepslate %s Ore")
            .registerOre(
                    Blocks.DEEPSLATE::defaultBlockState, GTMaterials.Deepslate, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE).requiresCorrectToolForDrops().strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE),
                    ResourceLocation.withDefaultNamespace("block/deepslate"), false, false, true)
            .register();

    public static final TagPrefixEntry oreTuff = REGISTRATE.oreTagPrefix("tuff", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Tuff %s Ore")
            .registerOre(
                    Blocks.TUFF::defaultBlockState, GTMaterials.Tuff, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_GRAY).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
                            .sound(SoundType.TUFF),
                    ResourceLocation.withDefaultNamespace("block/tuff"))
            .register();

    public static final TagPrefixEntry oreSand = REGISTRATE.oreTagPrefix("sand", BlockTags.MINEABLE_WITH_SHOVEL)
            .lang("Sand %s Ore")
            .registerOre(Blocks.SAND::defaultBlockState, GTMaterials.SiliconDioxide,
                    BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.5F).sound(SoundType.SAND),
                    ResourceLocation.withDefaultNamespace("block/sand"), false, true, false)
            .register();

    public static final TagPrefixEntry oreRedSand = REGISTRATE.oreTagPrefix("red_sand", BlockTags.MINEABLE_WITH_SHOVEL)
            .lang("Red Sand %s Ore")
            .registerOre(Blocks.RED_SAND::defaultBlockState, GTMaterials.SiliconDioxide,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.5F).sound(SoundType.SAND),
                    ResourceLocation.withDefaultNamespace("block/red_sand"), false, true, false)
            .register();

    public static final TagPrefixEntry oreGravel = REGISTRATE.oreTagPrefix("gravel", BlockTags.MINEABLE_WITH_SHOVEL)
            .lang("Gravel %s Ore")
            .registerOre(Blocks.GRAVEL::defaultBlockState, GTMaterials.Flint,
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.6F).sound(SoundType.GRAVEL),
                    ResourceLocation.withDefaultNamespace("block/gravel"), false, true, false)
            .register();

    public static final TagPrefixEntry oreBasalt = REGISTRATE.oreTagPrefix("basalt", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Basalt %s Ore")
            .registerOre(Blocks.BASALT::defaultBlockState, GTMaterials.Basalt,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 4.2F)
                            .sound(SoundType.BASALT),
                    ResourceLocation.withDefaultNamespace("block/basalt"), true)
            .register();

    public static final TagPrefixEntry oreNetherrack = REGISTRATE
            .oreTagPrefix("netherrack", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Nether %s Ore")
            .registerOre(Blocks.NETHERRACK::defaultBlockState, GTMaterials.Netherrack,
                    BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.NETHER_ORE),
                    ResourceLocation.withDefaultNamespace("block/netherrack"), true, false, true)
            .register();

    public static final TagPrefixEntry oreBlackstone = REGISTRATE
            .oreTagPrefix("blackstone", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("Blackstone %s Ore")
            .registerOre(Blocks.BLACKSTONE::defaultBlockState, GTMaterials.Blackstone,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/blackstone"), true, false, false)
            .register();

    public static final TagPrefixEntry oreEndstone = REGISTRATE
            .oreTagPrefix("endstone", BlockTags.MINEABLE_WITH_PICKAXE)
            .lang("End %s Ore")
            .registerOre(Blocks.END_STONE::defaultBlockState, GTMaterials.Endstone,
                    BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops().strength(4.5F, 9.0F),
                    ResourceLocation.withDefaultNamespace("block/end_stone"), true, false, true)
            .register();

    public static final TagPrefixEntry rawOre = REGISTRATE.tagPrefix("raw")
            .idPattern("raw_%s")
            .defaultTagPath("raw_materials/%s")
            .unformattedTagPath("raw_materials")
            .lang("Raw %s")
            .materialIconType(MaterialIconType.rawOre)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    public static final TagPrefixEntry rawOreBlock = REGISTRATE.tagPrefix("raw_ore_block")
            .idPattern("raw_%s_block")
            .defaultTagPath("storage_blocks/raw_%s")
            .unformattedTagPath("storage_blocks")
            .lang("Block of Raw %s")
            .materialIconType(MaterialIconType.rawOreBlock)
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .unificationEnabled(true)
            .generateBlock(true)
            .generationCondition(hasOreProperty)
            .register();

    public static final TagPrefixEntry crushedRefined = REGISTRATE.tagPrefix("refined_ore")
            .idPattern("refined_%s_ore")
            .defaultTagPath("refined_ores/%s")
            .unformattedTagPath("refined_ores")
            .lang("Refined %s Ore")
            .materialIconType(MaterialIconType.crushedRefined)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    public static final TagPrefixEntry crushedPurified = REGISTRATE.tagPrefix("purified_ore")
            .idPattern("purified_%s_ore")
            .defaultTagPath("purified_ores/%s")
            .unformattedTagPath("purified_ores")
            .customTagPredicate("siftables", false, m -> m.hasProperty(PropertyKey.GEM))
            .lang("Purified %s Ore")
            .materialIconType(MaterialIconType.crushedPurified)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    public static final TagPrefixEntry crushed = REGISTRATE.tagPrefix("crushed_ore")
            .idPattern("crushed_%s_ore")
            .defaultTagPath("crushed_ores/%s")
            .unformattedTagPath("crushed_ores")
            .lang("Crushed %s Ore")
            .materialIconType(MaterialIconType.crushed)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips
                    .add(Component.translatable("tooltip.gtceu.purify_crushed_ore")))
            .register();

    // A hot Ingot, which has to be cooled down by a Vacuum Freezer.
    public static final TagPrefixEntry ingotHot = REGISTRATE.tagPrefix("hot_ingot")
            .idPattern("hot_%s_ingot")
            .defaultTagPath("hot_ingots/%s")
            .unformattedTagPath("hot_ingots")
            .lang("Hot %s Ingot")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.ingotHot)
            .unificationEnabled(true)
            .generateItem(true)
            .tooltip((m, l) -> l.add(Component.translatable("item.gtceu.hot_ingot.tooltip")
                    .withStyle(ChatFormatting.GOLD)))
            .generationCondition(hasBlastProperty
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.BLAST).getBlastTemperature() > 1750))
            .register();

    // A regular Ingot.
    public static final TagPrefixEntry ingot = REGISTRATE.tagPrefix("ingot")
            .defaultTagPath("ingots/%s")
            .unformattedTagPath("ingots")
            .lang("%s Ingot")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.ingot)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty)
            .register();

    // A regular Gem worth one Dust.
    public static final TagPrefixEntry gem = REGISTRATE.tagPrefix("gem")
            .defaultTagPath("gems/%s")
            .unformattedTagPath("gems")
            .lang("%s")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.gem)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // A regular Gem worth one small Dust.
    public static final TagPrefixEntry gemChipped = REGISTRATE.tagPrefix("chipped_gem")
            .idPattern("chipped_%s_gem")
            .defaultTagPath("chipped_gems/%s")
            .unformattedTagPath("chipped_gems")
            .lang("Chipped %s")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.gemChipped)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty.and(unused -> ConfigHolder.INSTANCE.recipes.generateLowQualityGems))
            .register();

    // A regular Gem worth two small Dusts.
    public static final TagPrefixEntry gemFlawed = REGISTRATE.tagPrefix("flawed_gem")
            .idPattern("flawed_%s_gem")
            .defaultTagPath("flawed_gems/%s")
            .unformattedTagPath("flawed_gems")
            .lang("Flawed %s")
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.gemFlawed)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty.and(unused -> ConfigHolder.INSTANCE.recipes.generateLowQualityGems))
            .register();

    // A regular Gem worth two Dusts.
    public static final TagPrefixEntry gemFlawless = REGISTRATE.tagPrefix("flawless_gem")
            .idPattern("flawless_%s_gem")
            .defaultTagPath("flawless_gems/%s")
            .unformattedTagPath("flawless_gems")
            .lang("Flawless %s")
            .materialAmount(GTValues.M * 2)
            .maxStackSize(32)
            .materialIconType(MaterialIconType.gemFlawless)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // A regular Gem worth four Dusts.
    public static final TagPrefixEntry gemExquisite = REGISTRATE.tagPrefix("exquisite_gem")
            .idPattern("exquisite_%s_gem")
            .defaultTagPath("exquisite_gems/%s")
            .unformattedTagPath("exquisite_gems")
            .lang("Exquisite %s")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.gemExquisite)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // 1/4th of a Dust.
    public static final TagPrefixEntry dustSmall = REGISTRATE.tagPrefix("small_dust")
            .idPattern("small_%s_dust")
            .defaultTagPath("small_dusts/%s")
            .unformattedTagPath("small_dusts")
            .lang("Small Pile of %s Dust")
            .polymerLang("Small Pile of %s Pulp")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.dustSmall)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // 1/9th of a Dust.
    public static final TagPrefixEntry dustTiny = REGISTRATE.tagPrefix("tiny_dust")
            .idPattern("tiny_%s_dust")
            .defaultTagPath("tiny_dusts/%s")
            .unformattedTagPath("tiny_dusts")
            .lang("Tiny Pile of %s Dust")
            .polymerLang("Tiny Pile of %s Pulp")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.dustTiny)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // Dust with impurities. 1 Unit of Main Material and 1/9 - 1/4 Unit of secondary Material
    public static final TagPrefixEntry dustImpure = REGISTRATE.tagPrefix("impure_dust")
            .idPattern("impure_%s_dust")
            .defaultTagPath("impure_dusts/%s")
            .unformattedTagPath("impure_dusts")
            .lang("Impure Pile of %s Dust")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dustImpure)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips
                    .add(Component.translatable("tooltip.gtceu.purify_impure_dust")))
            .register();

    // Pure Dust worth of one Ingot or Gem.
    public static final TagPrefixEntry dustPure = REGISTRATE.tagPrefix("pure_dust")
            .idPattern("pure_%s_dust")
            .defaultTagPath("pure_dusts/%s")
            .unformattedTagPath("pure_dusts")
            .lang("Purified Pile of %s Dust")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dustPure)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips
                    .add(Component.translatable("tooltip.gtceu.purify_impure_dust")))
            .register();

    public static final TagPrefixEntry dust = REGISTRATE.tagPrefix("dust")
            .defaultTagPath("dusts/%s")
            .unformattedTagPath("dusts")
            .lang("%s Dust")
            .polymerLang("%s Pulp")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dust)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // A Nugget.
    public static final TagPrefixEntry nugget = REGISTRATE.tagPrefix("nugget")
            .defaultTagPath("nuggets/%s")
            .unformattedTagPath("nuggets")
            .lang("%s Nugget")
            .polymerLang("%s Chip")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.nugget)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty)
            .register();

    // 9 Plates combined in one Item.
    public static final TagPrefixEntry plateDense = REGISTRATE.tagPrefix("dense_plate")
            .idPattern("dense_%s_plate")
            .defaultTagPath("dense_plates/%s")
            .unformattedTagPath("dense_plates")
            .lang("Dense %s Plate")
            .polymerLang("Dense %s Sheet")
            .materialAmount(GTValues.M * 9)
            .maxStackSize(7)
            .materialIconType(MaterialIconType.plateDense)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_DENSE))
            .register();

    // 2 Plates combined in one Item
    public static final TagPrefixEntry plateDouble = REGISTRATE.tagPrefix("double_plate")
            .idPattern("double_%s_plate")
            .defaultTagPath("double_plates/%s")
            .unformattedTagPath("double_plates")
            .lang("Double %s Plate")
            .polymerLang("Double %s Sheet")
            .materialAmount(GTValues.M * 2)
            .maxStackSize(32)
            .materialIconType(MaterialIconType.plateDouble)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty
                    .and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE) && !mat.hasFlag(MaterialFlags.NO_SMASHING)))
            .register();

    // Regular Plate made of one Ingot/Dust.
    public static final TagPrefixEntry plate = REGISTRATE.tagPrefix("plate")
            .defaultTagPath("plates/%s")
            .unformattedTagPath("plates")
            .lang("%s Plate")
            .polymerLang("%s Sheet")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.plate)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
            .register();

    // Round made of 1 Nugget
    public static final TagPrefixEntry round = REGISTRATE.tagPrefix("round")
            .defaultTagPath("rounds/%s")
            .unformattedTagPath("rounds")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.round)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROUND))
            .register();

    // Foil made of 1/4 Ingot/Dust.
    public static final TagPrefixEntry foil = REGISTRATE.tagPrefix("foil")
            .defaultTagPath("foils/%s")
            .unformattedTagPath("foils")
            .lang("%s Foil")
            .polymerLang("Thin %s Sheet")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.foil)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_FOIL))
            .register();

    // Stick made of an Ingot.
    public static final TagPrefixEntry rodLong = REGISTRATE.tagPrefix("long_rod")
            .idPattern("long_%s_rod")
            .defaultTagPath("rods/long/%s")
            .unformattedTagPath("rods/long")
            .lang("Long %s Rod")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.rodLong)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_LONG_ROD))
            .register();

    // Stick made of half an Ingot.
    public static final TagPrefixEntry rod = REGISTRATE.tagPrefix("rod")
            .defaultTagPath("rods/%s")
            .unformattedTagPath("rods")
            .lang("%s Rod")
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.rod)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROD))
            .register();

    // consisting out of 1/8 Ingot or 1/4 Stick.
    public static final TagPrefixEntry bolt = REGISTRATE.tagPrefix("bolt")
            .defaultTagPath("bolts/%s")
            .unformattedTagPath("bolts")
            .materialAmount(GTValues.M / 8)
            .materialIconType(MaterialIconType.bolt)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_BOLT_SCREW))
            .register();

    // consisting out of 1/9 Ingot.
    public static final TagPrefixEntry screw = REGISTRATE.tagPrefix("screw")
            .defaultTagPath("screws/%s")
            .unformattedTagPath("screws")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.screw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_BOLT_SCREW))
            .register();

    // consisting out of 1/2 Stick.
    public static final TagPrefixEntry ring = REGISTRATE.tagPrefix("ring")
            .defaultTagPath("rings/%s")
            .unformattedTagPath("rings")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.ring)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_RING))
            .register();

    // consisting out of 1 Fine Wire.
    public static final TagPrefixEntry springSmall = REGISTRATE.tagPrefix("small_spring")
            .idPattern("small_%s_spring")
            .defaultTagPath("small_springs/%s")
            .unformattedTagPath("small_springs")
            .lang("Small %s Spring")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.springSmall)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    mat -> mat.hasFlag(MaterialFlags.GENERATE_SPRING_SMALL) && !mat.hasFlag(MaterialFlags.NO_SMASHING))
            .register();

    // consisting out of 2 Sticks.
    public static final TagPrefixEntry spring = REGISTRATE.tagPrefix("spring")
            .defaultTagPath("springs/%s")
            .unformattedTagPath("springs")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.spring)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    mat -> mat.hasFlag(MaterialFlags.GENERATE_SPRING) && !mat.hasFlag(MaterialFlags.NO_SMASHING))
            .register();

    // consisting out of 1/8 Ingot or 1/4 Wire.
    public static final TagPrefixEntry wireFine = REGISTRATE.tagPrefix("fine_wire")
            .idPattern("fine_%s_wire")
            .defaultTagPath("fine_wires/%s")
            .unformattedTagPath("fine_wires")
            .lang("Fine %s Wire")
            .materialAmount(GTValues.M / 8)
            .materialIconType(MaterialIconType.wireFine)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_FINE_WIRE))
            .register();

    // consisting out of 4 Plates, 1 Ring and 1 Screw.
    public static final TagPrefixEntry rotor = REGISTRATE.tagPrefix("rotor")
            .defaultTagPath("rotors/%s")
            .unformattedTagPath("rotors")
            .materialAmount(GTValues.M * 17 / 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.rotor)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROTOR))
            .register();

    // Consisting of 1 Plate.
    public static final TagPrefixEntry gearSmall = REGISTRATE.tagPrefix("small_gear")
            .idPattern("small_%s_gear")
            .defaultTagPath("small_gears/%s")
            .unformattedTagPath("small_gears")
            .lang("Small %s Gear")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.gearSmall)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_SMALL_GEAR))
            .register();

    // Consisting of 4 Plates.
    public static final TagPrefixEntry gear = REGISTRATE.tagPrefix("gear")
            .defaultTagPath("gears/%s")
            .unformattedTagPath("gears")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.gear)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_GEAR))
            .register();

    // 3/4 of a Plate or Gem used to shape a Lens. Normally only used on Transparent Materials.
    public static final TagPrefixEntry lens = REGISTRATE.tagPrefix("lens")
            .defaultTagPath("lenses/%s")
            .unformattedTagPath("lenses")
            .materialAmount((GTValues.M * 3) / 4)
            .materialIconType(MaterialIconType.lens)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_LENS))
            .register();

    public static final TagPrefixEntry dye = REGISTRATE.tagPrefix("dye")
            .defaultTagPath("dyes/%s")
            .unformattedTagPath("dyes")
            .materialAmount(-1)
            .register();

    // made of 4 Ingots.
    public static final TagPrefixEntry toolHeadBuzzSaw = REGISTRATE.tagPrefix("buzzsaw_blade")
            .lang("%s Buzzsaw Blade")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadBuzzSaw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.BUZZSAW_LV)))
            .register();

    // made of 1 Ingots.
    public static final TagPrefixEntry toolHeadScrewdriver = REGISTRATE.tagPrefix("screwdriver_tip")
            .lang("%s Screwdriver Tip")
            .materialAmount(GTValues.M)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadScrewdriver)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_LONG_ROD))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.SCREWDRIVER_LV)))
            .register();

    // made of 4 Ingots.
    public static final TagPrefixEntry toolHeadDrill = REGISTRATE.tagPrefix("drill_head")
            .lang("%s Drill Head")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadDrill)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.DRILL_LV)))
            .register();

    // made of 2 Ingots.
    public static final TagPrefixEntry toolHeadChainsaw = REGISTRATE.tagPrefix("chainsaw_head")
            .lang("%s Chainsaw Head")
            .materialAmount(GTValues.M * 2)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadChainsaw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.CHAINSAW_LV)))
            .register();

    // made of 4 Ingots.
    public static final TagPrefixEntry toolHeadWrench = REGISTRATE.tagPrefix("wrench_tip")
            .lang("%s Wrench Tip")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadWrench)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.WRENCH_LV)))
            .register();

    public static final TagPrefixEntry toolHeadWireCutter = REGISTRATE.tagPrefix("wire_cutter_head")
            .lang("%s Wire Cutter Head")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadWireCutter)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getPropertyOrThrow(PropertyKey.TOOL).hasType(GTToolType.WIRE_CUTTER_LV)))
            .register();

    // made of 5 Ingots.
    public static final TagPrefixEntry turbineBlade = REGISTRATE.tagPrefix("turbine_blade")
            .lang("%s Turbine Blade")
            .materialAmount(GTValues.M * 10)
            .materialIconType(MaterialIconType.turbineBlade)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasRotorProperty
                    .and(m -> m.hasFlags(MaterialFlags.GENERATE_BOLT_SCREW, MaterialFlags.GENERATE_PLATE) &&
                            !m.hasProperty(PropertyKey.GEM)))
            .register();

    // Storage Block consisting out of 9 Ingots/Gems/Dusts.
    public static final TagPrefixEntry block = REGISTRATE.tagPrefix("block")
            .defaultTagPath("storage_blocks/%s")
            .unformattedTagPath("storage_blocks")
            .lang("Block of %s")
            .materialAmount(GTValues.M * 9)
            .materialIconType(MaterialIconType.block)
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .generateBlock(true)
            .generationCondition(material -> material.hasProperty(PropertyKey.INGOT) ||
                    material.hasProperty(PropertyKey.GEM) || material.hasFlag(MaterialFlags.FORCE_GENERATE_BLOCK))
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry log = REGISTRATE.tagPrefix("log")
            .unformattedTagPath("logs", true)
            .register();
    public static final TagPrefixEntry planks = REGISTRATE.tagPrefix("planks")
            .unformattedTagPath("planks", true)
            .register();
    public static final TagPrefixEntry slab = REGISTRATE.tagPrefix("slab")
            .unformattedTagPath("slabs", true)
            .register();
    public static final TagPrefixEntry stairs = REGISTRATE.tagPrefix("stairs")
            .unformattedTagPath("stairs", true)
            .register();
    public static final TagPrefixEntry fence = REGISTRATE.tagPrefix("fence")
            .unformattedTagPath("fences")
            .register();
    public static final TagPrefixEntry fenceGate = REGISTRATE.tagPrefix("fence_gate")
            .unformattedTagPath("fence_gates")
            .register();
    public static final TagPrefixEntry door = REGISTRATE.tagPrefix("door")
            .unformattedTagPath("doors", true)
            .register();

    // Prefix to determine which kind of Rock this is.
    // Also has a base tag path of only the material, for things like obsidian etc.
    public static final TagPrefixEntry rock = REGISTRATE.tagPrefix("rock")
            // the 2nd 's' makes the tag plural, which is what Common tags are expected to be.
            .defaultTagPath("%ss")
            .lang("%s")
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .unificationEnabled(false)
            .generateBlock(true) // generate a block but not really, for TagPrefix#setIgnoredBlock
            .generationCondition((material) -> false)
            .register();

    public static final TagPrefixEntry frameGt = REGISTRATE.tagPrefix("frame")
            .defaultTagPath("frames/%s")
            .unformattedTagPath("frames")
            .lang("%s Frame")
            .materialAmount(GTValues.M * 2)
            .materialIconType(MaterialIconType.frameGt)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .unificationEnabled(true)
            .enableRecycling()
            .generateBlock(true)
            .blockProperties(() -> RenderType::translucent, BlockBehaviour.Properties::noOcclusion)
            .generationCondition(material -> material.hasProperty(PropertyKey.DUST) &&
                    material.hasFlag(MaterialFlags.GENERATE_FRAME))
            .register();

    // Pipes
    public static final TagPrefixEntry pipeTinyFluid = REGISTRATE.tagPrefix("pipe_tiny_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Tiny %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M / 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeSmallFluid = REGISTRATE.tagPrefix("pipe_small_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Small %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeNormalFluid = REGISTRATE.tagPrefix("pipe_normal_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Normal %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeLargeFluid = REGISTRATE.tagPrefix("pipe_large_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Large %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeHugeFluid = REGISTRATE.tagPrefix("pipe_huge_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Huge %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry pipeQuadrupleFluid = REGISTRATE.tagPrefix("pipe_quadruple_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Quadruple %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 4)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeNonupleFluid = REGISTRATE.tagPrefix("pipe_nonuple_fluid")
            .customLookupTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .lang("Nonuple %s Fluid Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 9)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry pipeSmallItem = REGISTRATE.tagPrefix("pipe_small_item")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Small %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeNormalItem = REGISTRATE.tagPrefix("pipe_normal_item")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Normal %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeLargeItem = REGISTRATE.tagPrefix("pipe_large_item")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Large %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeHugeItem = REGISTRATE.tagPrefix("pipe_huge_item")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Huge %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry pipeSmallRestrictive = REGISTRATE.tagPrefix("pipe_small_restrictive")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Small Restrictive %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeNormalRestrictive = REGISTRATE.tagPrefix("pipe_normal_restrictive")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Normal Restrictive %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeLargeRestrictive = REGISTRATE.tagPrefix("pipe_large_restrictive")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Large Restrictive %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry pipeHugeRestrictive = REGISTRATE.tagPrefix("pipe_huge_restrictive")
            .customLookupTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .lang("Huge Restrictive %s Item Pipe")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    // Wires and cables
    public static final TagPrefixEntry wireGtHex = REGISTRATE.tagPrefix("wire_gt_hex")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("16x %s Wire")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 8)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry wireGtOctal = REGISTRATE.tagPrefix("wire_gt_octal")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("8x %s Wire")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 4)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry wireGtQuadruple = REGISTRATE.tagPrefix("wire_gt_quadruple")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("4x %s Wire")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 2)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry wireGtDouble = REGISTRATE.tagPrefix("wire_gt_double")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("2x %s Wire")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry wireGtSingle = REGISTRATE.tagPrefix("wire_gt_single")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("1x %s Wire")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry cableGtHex = REGISTRATE.tagPrefix("cable_gt_hex")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("16x %s Cable")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 8)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry cableGtOctal = REGISTRATE.tagPrefix("cable_gt_octal")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("8x %s Cable")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 4)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry cableGtQuadruple = REGISTRATE.tagPrefix("cable_gt_quadruple")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS).lang("4x %s Cable")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry cableGtDouble = REGISTRATE.tagPrefix("cable_gt_double")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("2x %s Cable")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefixEntry cableGtSingle = REGISTRATE.tagPrefix("cable_gt_single")
            .customLookupTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .lang("1x %s Cable")
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M / 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefixEntry surfaceRock = REGISTRATE.tagPrefix("surface_rock")
            .defaultTagPath("surface_rocks/%s")
            .unformattedTagPath("surface_rocks")
            .lang("%s Surface Rock")
            .materialAmount(GTValues.M / 3)
            .register();

    public static class Conditions {

        public static final Predicate<Material> hasToolProperty = mat -> mat.hasProperty(PropertyKey.TOOL);
        public static final Predicate<Material> hasNoCraftingToolProperty = hasToolProperty
                .and(mat -> !mat.getPropertyOrThrow(PropertyKey.TOOL).isIgnoreCraftingTools());
        public static final Predicate<Material> hasOreProperty = mat -> mat.hasProperty(PropertyKey.ORE);
        public static final Predicate<Material> hasGemProperty = mat -> mat.hasProperty(PropertyKey.GEM);
        public static final Predicate<Material> hasDustProperty = mat -> mat.hasProperty(PropertyKey.DUST);
        public static final Predicate<Material> hasIngotProperty = mat -> mat.hasProperty(PropertyKey.INGOT);
        public static final Predicate<Material> hasBlastProperty = mat -> mat.hasProperty(PropertyKey.BLAST);
        public static final Predicate<Material> hasRotorProperty = mat -> mat.hasProperty(PropertyKey.ROTOR);
    }

    public record OreType(Supplier<BlockState> stoneType, Supplier<Material> material,
                          Supplier<BlockBehaviour.Properties> template, ResourceLocation baseModelLocation,
                          boolean isDoubleDrops, boolean isSand, boolean shouldDropAsItem) {}

    public record BlockProperties(@NotNull Supplier<Supplier<RenderType>> renderType,
                                  @NotNull UnaryOperator<BlockBehaviour.Properties> properties) {}

    @Getter
    public final ResourceLocation id;

    @Getter
    public final String name;
    @Getter
    @Setter
    private String idPattern;

    protected final List<TagType> tags = new ArrayList<>();

    @Getter
    @Setter
    private long materialAmount = -1;

    @Setter
    @Getter
    private boolean unificationEnabled;
    @Setter
    @Getter
    private boolean generateRecycling = false;
    @Setter
    private boolean generateItem;
    @Getter
    @Setter
    private ItemConstructor itemConstructor = TagPrefixItem::new;
    @Setter
    private boolean generateBlock;
    @Getter
    @Setter
    private BlockConstructor blockConstructor = MaterialBlock::createAndAddModel;
    @Getter
    @Setter
    private BlockItemConstructor blockItemConstructor = MaterialBlockItem::new;
    @Getter
    private BlockProperties blockProperties = new BlockProperties(() -> RenderType::translucent,
            UnaryOperator.identity());

    @Getter
    @Setter
    private @Nullable Predicate<Material> generationCondition;

    @Nullable
    @Getter
    @Setter
    private MaterialIconType materialIconType;

    @Setter
    private @Nullable Supplier<Table<TagPrefix, Material, ? extends Supplier<? extends ItemLike>>> customLookupTable = null;

    @Nullable
    @Getter
    @Setter
    private BiConsumer<Material, List<Component>> tooltip;

    @Getter
    private final Map<Material, Set<Holder<Item>>> ignoredMaterialItems = new HashMap<>();
    @Getter
    private final Map<Material, Set<Holder<Block>>> ignoredMaterialBlocks = new HashMap<>();

    private final Object2FloatMap<Material> materialAmounts = new Object2FloatOpenHashMap<>();

    @Getter
    @Setter
    private int maxStackSize = Item.DEFAULT_MAX_STACK_SIZE;

    @Getter
    private final List<MaterialStack> secondaryMaterials = new ArrayList<>();

    @Getter
    protected final Set<TagKey<Block>> miningToolTag = new HashSet<>();

    public TagPrefix(ResourceLocation id) {
        this.id = id;
        this.name = id.getPath();
        this.idPattern = "%s_" + name;
    }

    public ResourceKey<TagPrefix> getKey() {
        return ResourceKey.create(GTRegistries.Keys.TAG_PREFIX, id);
    }

    public Holder<TagPrefix> getRegistryHolder() {
        return GTRegistries.TAG_PREFIXES.getHolderOrThrow(getKey());
    }

    public TagPrefix blockProperties(BlockProperties blockProperties) {
        Objects.requireNonNull(blockProperties.renderType(),
                "Could not set blockProperties with null renderType in TagPrefix " + this.id());
        Objects.requireNonNull(blockProperties.properties(),
                "Could not set blockProperties with null properties in TagPrefix " + this.id());
        this.blockProperties = blockProperties;
        return this;
    }

    public boolean isBlockTagPrefix() {
        return generateBlock;
    }

    public boolean isItemTagPrefix() {
        return generateItem && !generateBlock;
    }

    @ApiStatus.Internal
    public void setTags(List<TagType> tags) {
        this.tags.clear();
        this.tags.addAll(tags);
    }

    public long getMaterialAmount(@NotNull Material material) {
        if (!isAmountModified(material)) {
            return this.materialAmount;
        }
        return (long) (GTValues.M * materialAmounts.getFloat(material));
    }

    @Unmodifiable
    public List<TagKey<Item>> getItemParentTags() {
        return tags.stream()
                .filter(TagType::isParentTag)
                .map(type -> type.getTag(this, null))
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Item>> getItemTags(@NotNull Material mat) {
        return tags.stream()
                .filter(type -> !type.isParentTag())
                .map(type -> type.getTag(this, mat))
                .filter(Objects::nonNull)
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Item>> getAllItemTags(@NotNull Material mat) {
        return tags.stream()
                .map(type -> type.getTag(this, mat))
                .filter(Objects::nonNull)
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Block>> getBlockTags(@NotNull Material mat) {
        return tags.stream()
                .filter(type -> !type.isParentTag())
                .map(type -> type.getTag(this, mat))
                .map(itemTagKey -> TagKey.create(Registries.BLOCK, itemTagKey.location()))
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Block>> getAllBlockTags(@NotNull Material mat) {
        return tags.stream()
                .map(type -> type.getTag(this, mat))
                .map(itemTagKey -> TagKey.create(Registries.BLOCK, itemTagKey.location()))
                .toList();
    }

    public @Nullable Supplier<? extends ItemLike> getItemFromTable(Material material) {
        if (customLookupTable == null) return null;
        return customLookupTable.get().get(this, material);
    }

    public boolean doGenerateItem(Material material) {
        return isItemTagPrefix() && !isIgnored(material) &&
                (generationCondition == null || generationCondition.test(material)) ||
                (this.customLookupTable != null && getItemFromTable(material) != null);
    }

    public boolean doGenerateBlock(Material material) {
        return isBlockTagPrefix() && !isIgnored(material) &&
                (generationCondition == null || generationCondition.test(material)) ||
                this.customLookupTable != null && getItemFromTable(material) != null;
    }

    public MaterialIconType getMaterialIconType(Material material) {
        // special case emissive ores
        if (materialIconType == MaterialIconType.ore && material.hasProperty(PropertyKey.ORE)) {
            OreProperty oreProp = material.getProperty(PropertyKey.ORE);
            if (oreProp.isEmissive()) {
                return MaterialIconType.oreEmissive;
            }
        }
        return materialIconType;
    }

    public String getUnlocalizedName() {
        return id.toLanguageKey("tag_prefix");
    }

    public MutableComponent getLocalizedName(Material material) {
        return Component.translatable(getUnlocalizedName(material), material.getLocalizedName());
    }

    public String getUnlocalizedName(Material material) {
        String matSpecificKey = String.format("item.%s.%s", material.getModid(),
                this.idPattern.formatted(material.getName()));
        if (Language.getInstance().has(matSpecificKey)) {
            return matSpecificKey;
        }
        if (material.hasProperty(PropertyKey.POLYMER)) {
            String key = id.toLanguageKey("tag_prefix", "polymer");
            // Not every polymer tag prefix gets a special name
            if (Language.getInstance().has(key)) {
                return key;
            }
        }

        return getUnlocalizedName();
    }

    public boolean isIgnored(Material material) {
        return isItemTagPrefix() ? ignoredMaterialItems.containsKey(material) : ignoredMaterialBlocks.containsKey(material);
    }

    @HideFromJS
    @SafeVarargs
    public final void setIgnored(Material material, Holder<Item>... items) {
        if (isBlockTagPrefix()) {
            throw new IllegalStateException(
                    "Cannot call setIgnored for items as this tag prefix is a block tag prefix. Use setIgnoredBlock instead.");
        }
        List<Holder<Item>> itemList = List.of(items);
        ignoredMaterialItems.computeIfAbsent(material, $ -> new ObjectOpenHashSet<>()).addAll(itemList);
        ItemMaterialData.registerItemHolderMaterialEntries(itemList, this, material);
    }

    @SafeVarargs
    public final void setIgnored(Holder<Material> material, Holder<Item>... items) {
        setIgnored(material.value(), items);
    }

    @HideFromJS
    @SuppressWarnings({ "unchecked", "deprecation" })
    public void setIgnored(Material material, Item... items) {
        Holder<Item>[] itemHolders = Arrays.stream(items).map(Item::builtInRegistryHolder).toArray(Holder[]::new);
        setIgnored(material, itemHolders);
    }

    @HideFromJS
    @SuppressWarnings({ "unchecked", "deprecation" })
    public void setIgnored(Holder<Material> material, Item... items) {
        Holder<Item>[] itemHolders = Arrays.stream(items).map(Item::builtInRegistryHolder).toArray(Holder[]::new);
        setIgnored(material, itemHolders);
    }

    @HideFromJS
    @SafeVarargs
    public final void setIgnoredBlock(Material material, Holder<Block>... blocks) {
        if (isItemTagPrefix()) {
            throw new IllegalStateException(
                    "Cannot call setIgnoredBlock as this tag prefix is an item tag prefix. Use setIgnored instead.");
        }
        List<Holder<Block>> blockList = List.of(blocks);
        ignoredMaterialBlocks.computeIfAbsent(material, $ -> new ObjectOpenHashSet<>()).addAll(blockList);
        ItemMaterialData.registerBlockHolderMaterialEntries(blockList, this, material);
    }

    @SafeVarargs
    public final void setIgnoredBlock(Holder<Material> material, Holder<Block>... blocks) {
        setIgnoredBlock(material.value(), blocks);
    }

    @HideFromJS
    @SuppressWarnings({ "unchecked", "deprecation" })
    public void setIgnoredBlock(Material material, Block... blocks) {
        Holder<Block>[] blockHolders = Arrays.stream(blocks).map(Block::builtInRegistryHolder).toArray(Holder[]::new);
        setIgnoredBlock(material, blockHolders);
    }

    @HideFromJS
    @SuppressWarnings({ "unchecked", "deprecation" })
    public void setIgnoredBlock(Holder<Material> material, Block... blocks) {
        Holder<Block>[] blockHolders = Arrays.stream(blocks).map(Block::builtInRegistryHolder).toArray(Holder[]::new);
        setIgnoredBlock(material, blockHolders);
    }

    public void setIgnored(Material material) {
        if (isItemTagPrefix()) ignoredMaterialItems.computeIfAbsent(material, m -> new ObjectOpenHashSet<>());
        else ignoredMaterialBlocks.computeIfAbsent(material, m -> new ObjectOpenHashSet<>());
    }

    public void setIgnored(Holder<Material> material) {
        setIgnored(material.value());
    }

    public void removeIgnored(Material material) {
        if (isItemTagPrefix()) ignoredMaterialItems.remove(material);
        else ignoredMaterialBlocks.remove(material);
    }

    public void removeIgnored(Holder<Material> material) {
        removeIgnored(material.value());
    }

    public boolean isAmountModified(Material material) {
        return materialAmounts.containsKey(material);
    }

    public void modifyMaterialAmount(@NotNull Material material, float amount) {
        materialAmounts.put(material, amount);
    }

    public void addSecondaryMaterial(MaterialStack secondaryMaterial) {
        Preconditions.checkNotNull(secondaryMaterial, "secondaryMaterial");
        secondaryMaterials.add(secondaryMaterial);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TagPrefix tagPrefix = (TagPrefix) o;
        return name.equals(tagPrefix.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }

    @FunctionalInterface
    public interface ItemConstructor {

        Item create(Item.Properties properties, TagPrefix prefix, Material material);
    }

    @FunctionalInterface
    public interface BlockConstructor {

        Block create(Block.Properties properties, TagPrefix prefix, Material material);
    }

    @FunctionalInterface
    public interface BlockItemConstructor {

        BlockItem create(Block block, Item.Properties properties, TagPrefix prefix, Material material);
    }
}
