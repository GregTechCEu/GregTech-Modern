package com.gregtechceu.gtceu.common.data.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.compat.FeCompat;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.FluidPipeProperties;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.PropertyFluidFilter;
import com.gregtechceu.gtceu.api.machine.*;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.steam.SimpleSteamMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.mui.factory.PanelFactory;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.error.PartAbilityError;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.client.renderer.machine.*;
import com.gregtechceu.gtceu.common.block.BoilerFireboxType;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.medicalcondition.GTMedicalConditions;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.common.item.DrumMachineItem;
import com.gregtechceu.gtceu.common.item.QuantumTankMachineItem;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.machine.electric.ConverterMachine;
import com.gregtechceu.gtceu.common.machine.electric.TransformerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.MultiblockTankMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.generator.LargeCombustionEngineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.generator.LargeTurbineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.*;
import com.gregtechceu.gtceu.common.machine.multiblock.steam.LargeBoilerMachine;
import com.gregtechceu.gtceu.common.machine.storage.CrateMachine;
import com.gregtechceu.gtceu.common.machine.storage.DrumMachine;
import com.gregtechceu.gtceu.common.machine.storage.QuantumChestMachine;
import com.gregtechceu.gtceu.common.machine.storage.QuantumTankMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.common.mui.GTSingleblockMachinePanels;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;
import com.gregtechceu.gtceu.utils.lang.GTCustomTooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

import brachy.modularui.api.drawable.Text;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.capability.recipe.IO.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.*;
import static com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine.AMPS_PER_BATTERY_NORMAL;
import static com.gregtechceu.gtceu.utils.lang.FormattingUtil.toEnglishName;

@SuppressWarnings("unused")
public class GTMachineUtils {

    public static final int[] ALL_TIERS = GTValues.tiersBetween(ULV, GTCEuAPI.isHighTier() ? MAX : UHV);
    public static final int[] ELECTRIC_TIERS = GTValues.tiersBetween(LV, GTCEuAPI.isHighTier() ? OpV : UV);
    public static final int[] LOW_TIERS = GTValues.tiersBetween(LV, EV);
    public static final int[] HIGH_TIERS = GTValues.tiersBetween(IV, GTCEuAPI.isHighTier() ? OpV : UHV);
    public static final int[] MULTI_HATCH_TIERS = GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV);
    public static final int[] DUAL_HATCH_TIERS = GTValues.tiersBetween(LuV, GTCEuAPI.isHighTier() ? MAX : UHV);

    public static final Int2IntFunction defaultTankSizeFunction = tier -> (tier <= GTValues.LV ? 8 :
            tier == GTValues.MV ? 12 : tier == GTValues.HV ? 16 : tier == GTValues.EV ? 32 : 64) *
            FluidType.BUCKET_VOLUME;
    public static final Int2IntFunction hvCappedTankSizeFunction = tier -> (tier <= GTValues.LV ? 8 :
            tier == GTValues.MV ? 12 : 16) * FluidType.BUCKET_VOLUME;
    public static final Int2IntFunction largeTankSizeFunction = tier -> (tier <= GTValues.LV ? 32 :
            tier == GTValues.MV ? 48 : 64) * FluidType.BUCKET_VOLUME;
    public static final Int2IntFunction steamGeneratorTankSizeFunction = tier -> Math.min(16 * (1 << (tier - 1)), 64) *
            FluidType.BUCKET_VOLUME;
    public static final Int2IntFunction genericGeneratorTankSizeFunction = tier -> Math.min(4 * (1 << (tier - 1)),
            16) * FluidType.BUCKET_VOLUME;

    public static Object2IntMap<MachineDefinition> DRUM_CAPACITY = new Object2IntArrayMap<>();

    public static final PartAbility[] DUAL_INPUT_HATCH_ABILITIES = new PartAbility[] {
            PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS,
    };

    public static final PartAbility[] DUAL_OUTPUT_HATCH_ABILITIES = new PartAbility[] {
            PartAbility.EXPORT_ITEMS, PartAbility.EXPORT_FLUIDS,
    };

    @SuppressWarnings("unchecked")
    public static <
            MACHINE extends MetaMachine> MachineEntry<MachineDefinition>[] registerTieredMachines(GTRegistrate registrate,
                                                                                                  String name,
                                                                                                  MachineInstanceFactory.Tiered<MACHINE> factory,
                                                                                                  BiFunction<Integer, MachineBuilder<MachineDefinition, MACHINE, ?>, MachineEntry<MachineDefinition>> builder,
                                                                                                  int... tiers) {
        MachineEntry<MachineDefinition>[] definitions = new MachineEntry[GTValues.TIER_COUNT];
        for (int tier : tiers) {
            var register = registrate
                    .machine(GTValues.VNL[tier] + "_" + name,
                            info -> factory.buildMachine(info, tier))
                    .tier(tier);
            definitions[tier] = builder.apply(tier, register);
        }
        return definitions;
    }

    public static <
            MACHINE extends MetaMachine> Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> registerSteamMachines(GTRegistrate registrate,
                                                                                                                                      String name,
                                                                                                                                      MachineInstanceFactory.Steam<MACHINE> factory,
                                                                                                                                      BiFunction<Boolean, MachineBuilder<MachineDefinition, MACHINE, ?>, MachineEntry<MachineDefinition>> builder) {
        MachineEntry<MachineDefinition> lowTier = builder.apply(false,
                registrate.machine("lp_%s".formatted(name), holder -> factory.buildMachine(holder, false))
                        .lang("Low Pressure " + FormattingUtil.toEnglishName(name))
                        .tier(0));
        MachineEntry<MachineDefinition> highTier = builder.apply(true,
                registrate.machine("hp_%s".formatted(name), holder -> factory.buildMachine(holder, true))
                        .lang("High Pressure " + FormattingUtil.toEnglishName(name))
                        .tier(1));
        return Pair.of(lowTier, highTier);
    }

    public static MachineEntry<MachineDefinition>[] registerFluidHatches(GTRegistrate registrate, String name,
                                                                         String displayName,
                                                                         String tooltip,
                                                                         IO io, int initialCapacity, int slots,
                                                                         int[] tiers, PartAbility... abilities) {
        final String pipeOverlay;
        if (slots >= 9) {
            pipeOverlay = "overlay_pipe_9x";
        } else if (slots >= 4) {
            pipeOverlay = "overlay_pipe_4x";
        } else {
            pipeOverlay = null;
        }
        final String ioOverlay = io == OUT ? OVERLAY_FLUID_HATCH_OUTPUT : OVERLAY_FLUID_HATCH_INPUT;
        final String emissiveOverlay = io == OUT ? "overlay_pipe_out_emissive" : "overlay_pipe_in_emissive";
        return registerTieredMachines(registrate, name,
                (holder, tier) -> new FluidHatchPartMachine(holder, tier, io, initialCapacity, slots),
                (tier, builder) -> {
                    builder.lang(VNF[tier] + ' ' + displayName)
                            .rotationState(RotationState.ALL)
                            .colorOverlayTieredHullModel(ioOverlay, pipeOverlay, emissiveOverlay)
                            .abilities(abilities)
                            .modelProperty(IS_FORMED, false)
                            .tooltips(Component.translatable("machine.gtceu." + tooltip + ".tooltip"))
                            .allowCoverOnFront(true);

                    builder.tooltips(GTCommonComponents.Tooltips.fluidStorageCapacity(
                            FluidHatchPartMachine.getTankCapacity(initialCapacity, tier), slots));

                    return builder.register();
                },
                tiers);
    }

    public static MachineEntry<MachineDefinition>[] registerTransformerMachines(GTRegistrate registrate,
                                                                                String langPrefix,
                                                                                int baseAmp) {
        return registerTieredMachines(registrate, "transformer_%sa".formatted(baseAmp),
                (holder, tier) -> new TransformerMachine(holder, tier, baseAmp),
                (tier, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .item().color(() -> () -> (itemStack, index) -> switch (index) {
                            case 1 -> ConfigHolder.INSTANCE.client.getDefaultPaintingColor();
                            case 2 -> VC[tier + 1];
                            case 3 -> VC[tier];
                            default -> -1;
                        }).build()
                        .modelProperty(GTMachineModelProperties.IS_TRANSFORM_UP, false)
                        .model(createTransformerModel(baseAmp))
                        .lang("%s %sTransformer".formatted(VCF[tier] + VOLTAGE_NAMES[tier] + ChatFormatting.RESET,
                                langPrefix.isEmpty() ? "" : langPrefix + " "))
                        .tooltip(t -> {
                            t.tooltip(Component.translatable("machine.gtceu.transformer.tooltip"));
                            t.tooltip(Component.translatable("machine.gtceu.transformer.tooltip_tool_usage"));

                            t.tooltip(Component.translatable("machine.gtceu.transformer.tooltip_transform_down",
                                    GTCommonComponents.amps(baseAmp).withStyle(ChatFormatting.WHITE)
                                            .append(CommonComponents.SPACE)
                                            .append(GTCommonComponents.eu(GTValues.V[tier + 1])),
                                    VNC[tier + 1],
                                    GTCommonComponents.amps(baseAmp * 4L).withStyle(ChatFormatting.WHITE)
                                            .append(CommonComponents.SPACE)
                                            .append(GTCommonComponents.eu(GTValues.V[tier])),
                                    VNC[tier]));

                            t.tooltip(Component.translatable("machine.gtceu.transformer.tooltip_transform_up",
                                    GTCommonComponents.amps(baseAmp * 4L).withStyle(ChatFormatting.WHITE)
                                            .append(CommonComponents.SPACE)
                                            .append(GTCommonComponents.eu(GTValues.V[tier])),
                                    VNC[tier],
                                    GTCommonComponents.amps(baseAmp).withStyle(ChatFormatting.WHITE)
                                            .append(CommonComponents.SPACE)
                                            .append(GTCommonComponents.eu(GTValues.V[tier + 1])),
                                    VNC[tier + 1]));
                        })
                        .register(),
                GTValues.tiersBetween(ULV, GTCEuAPI.isHighTier() ? OpV : UV));
        // UHV not needed, as a UV transformer transforms up to UHV
    }

    public static MachineEntry<MachineDefinition>[] registerSimpleGenerator(GTRegistrate registrate, String name,
                                                                            DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                            boolean addRecipeTooltip,
                                                                            Int2IntFunction tankScalingFunction,
                                                                            float hazardStrengthPerOperation,
                                                                            int... tiers) {
        List<Component> machineTooltips = new ArrayList<>();
        if (addRecipeTooltip) {
            var regName = recipeType.getId();
            machineTooltips.add(Component.translatable(regName.toLanguageKey("recipe_type", "tooltip")));
        }
        return registerTieredMachines(registrate, name,
                (holder, tier) -> new SimpleGeneratorMachine(holder, tier, hazardStrengthPerOperation * tier,
                        tankScalingFunction),
                (tier, builder) -> builder
                        .lang("%s %s Generator %s".formatted(VLVH[tier], toEnglishName(name), VLVT[tier]))
                        .rotationState(RotationState.ALL)
                        .recipeType(recipeType)
                        .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                        .recipeModifier(SimpleGeneratorMachine::recipeModifier, true)
                        .addOutputLimit(ItemRecipeCapability.CAP, 0)
                        .addOutputLimit(FluidRecipeCapability.CAP, 0)
                        .simpleGeneratorModel(GTCEu.id("block/generators/" + name))
                        .tooltip(t -> {
                            t.tooltips(machineTooltips.toArray(Component[]::new));
                            Arrays.stream(workableTiered(tier, V[tier] * 64, recipeType,
                                    tankScalingFunction.applyAsInt(tier), false)).forEach(t::tooltip);
                        })
                        .register(),
                tiers);
    }

    public static Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> registerSimpleSteamMachines(GTRegistrate registrate,
                                                                                                                     String name,
                                                                                                                     DeferredHolder<RecipeType<?>, GTRecipeType> recipeType) {
        return registerSteamMachines(registrate, "steam_" + name, SimpleSteamMachine::new,
                (pressure, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .recipeType(recipeType)
                        .recipeModifier(SimpleSteamMachine::recipeModifier)
                        .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                        .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                        .modelProperty(GTMachineModelProperties.VENT_DIRECTION, RelativeDirection.BACK)
                        .workableSteamHullModel(pressure, GTCEu.id("block/machines/" + name))
                        .register());
    }

    public static Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> registerSimpleSteamMachines(GTRegistrate registrate,
                                                                                                                     String name,
                                                                                                                     DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                                                                     String descTooltip) {
        return registerSteamMachines(registrate, "steam_" + name, SimpleSteamMachine::new,
                (pressure, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .recipeType(recipeType)
                        .recipeModifier(SimpleSteamMachine::recipeModifier)
                        .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                        .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                        .tooltipLang(descTooltip)
                        .modelProperty(GTMachineModelProperties.VENT_DIRECTION, RelativeDirection.BACK)
                        .workableSteamHullModel(pressure, GTCEu.id("block/machines/" + name))
                        .register());
    }

    public static MachineEntry<MachineDefinition>[] registerBatteryBuffer(GTRegistrate registrate,
                                                                          int batterySlotSize) {
        return registerTieredMachines(registrate, "battery_buffer_" + batterySlotSize + "x",
                (holder, tier) -> new BatteryBufferMachine(holder, tier, batterySlotSize, AMPS_PER_BATTERY_NORMAL,
                        batterySlotSize),
                (tier, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .model(GTMachineModels.createBatteryBufferModel(batterySlotSize))
                        .lang("%s %sx Battery Buffer".formatted(
                                VCF[tier] + VOLTAGE_NAMES[tier] + ChatFormatting.RESET,
                                batterySlotSize))
                        .tooltips(
                                GTCommonComponents.Tooltips.itemSlots(batterySlotSize),
                                GTCommonComponents.Tooltips.voltage(BOTH, tier),
                                GTCommonComponents.Tooltips.amperageUpTo(IN, batterySlotSize * AMPS_PER_BATTERY_NORMAL),
                                GTCommonComponents.Tooltips.amperageUpTo(OUT, batterySlotSize))
                        .register(),
                ALL_TIERS);
    }

    public static MachineEntry<MachineDefinition>[] registerCharger(GTRegistrate registrate, int itemSlotSize) {
        return registerTieredMachines(registrate, "charger_" + itemSlotSize + "x",
                (holder, tier) -> new BatteryBufferMachine(holder, tier, itemSlotSize,
                        BatteryBufferMachine.AMPS_PER_BATTERY_CHARGER, 0),
                (tier, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .modelProperty(GTMachineModelProperties.CHARGER_STATE, BatteryBufferMachine.State.IDLE)
                        .model(GTMachineModels.createChargerModel())
                        .lang("%s %sx Turbo Charger".formatted(
                                VCF[tier] + VOLTAGE_NAMES[tier] + ChatFormatting.RESET,
                                itemSlotSize))
                        .tooltips(GTCommonComponents.Tooltips.itemSlots(itemSlotSize),
                                GTCommonComponents.Tooltips.voltage(IN, tier),
                                GTCommonComponents.Tooltips.amperage(IN,
                                        itemSlotSize * BatteryBufferMachine.AMPS_PER_BATTERY_CHARGER))
                        .register(),
                ALL_TIERS);
    }

    public static MachineEntry<MachineDefinition>[] registerConverter(GTRegistrate registrate, int amperage) {
        final var tab = registrate.creativeModeTab();

        if (!ConfigHolder.INSTANCE.compat.energy.enableFEConverters) {
            registrate.creativeModeTab(() -> null);
        }

        MachineEntry<MachineDefinition>[] converters = registerTieredMachines(registrate,
                amperage + "a_energy_converter",
                (holder, tier) -> new ConverterMachine(holder, tier, amperage),
                (tier, builder) -> builder
                        .rotationState(RotationState.ALL)
                        .lang("%s %s§eA§r Energy Converter".formatted(VCF[tier] + VN[tier] + ChatFormatting.RESET,
                                amperage))
                        .modelProperty(GTMachineModelProperties.IS_FE_TO_EU, false)
                        .model(GTMachineModels.createConverterModel(amperage))
                        .tooltip(t -> {
                            t.tooltip(Component.translatable("machine.gtceu.energy_converter.description")
                                    .withStyle(ChatFormatting.GRAY));
                            t.tooltip(Component.translatable("machine.gtceu.energy_converter.tooltip_tool_usage")
                                    .withStyle(ChatFormatting.GRAY));

                            Component ampsComponent = GTCommonComponents.amps(amperage).withStyle(ChatFormatting.WHITE)
                                    .append(CommonComponents.SPACE)
                                    .append(GTCommonComponents.eu(GTValues.V[tier]));

                            t.tooltip(Component.translatable("machine.gtceu.energy_converter.tooltip_conversion_native",
                                    GTCommonComponents.formattedNumber(FeCompat.toFeLong(V[tier] * amperage, FeCompat.ratio(true)))
                                            .withStyle(ChatFormatting.WHITE),
                                    ampsComponent, VNC[tier]));

                            t.tooltip(Component.translatable("machine.gtceu.energy_converter.tooltip_conversion_eu",
                                    ampsComponent, VNC[tier],
                                    GTCommonComponents.formattedNumber(FeCompat.toFeLong(V[tier] * amperage, FeCompat.ratio(false)))
                                            .withStyle(ChatFormatting.WHITE)));
                        })
                        .register(),
                ALL_TIERS);

        if (!ConfigHolder.INSTANCE.compat.energy.enableFEConverters) {
            registrate.creativeModeTab(() -> tab);
        }
        return converters;
    }

    public static MachineEntry<MachineDefinition>[] registerLaserHatch(GTRegistrate registrate, IO io, int amperage,
                                                                       PartAbility ability) {
        String name = io == IN ? "target" : "source";
        return registerTieredMachines(registrate, amperage + "a_laser_" + name + "_hatch",
                (holder, tier) -> new LaserHatchPartMachine(holder, io, tier, amperage), (tier, builder) -> builder
                        .lang(VNF[tier] + "§r " + FormattingUtil.formatNumbers(amperage) + "§eA§r Laser " +
                                FormattingUtil.toEnglishName(name) + " Hatch")
                        .rotationState(RotationState.ALL)
                        .tooltips(
                                Component.translatable("machine.gtceu.laser_hatch." + name + ".tooltip"),
                                Component.translatable("machine.gtceu.laser_hatch.both.tooltip")
                                        .withStyle(ChatFormatting.RED),
                                GTCommonComponents.Tooltips.voltage(io, tier),
                                GTCommonComponents.Tooltips.amperage(IN, amperage),
                                GTCommonComponents.Tooltips
                                        .energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, amperage)),
                                GTCommonComponents.PART_SHARING_DISABLED)
                        .abilities(ability)
                        .modelProperty(IS_FORMED, false)
                        .overlayTieredHullModel("laser_" + name + "_hatch")
                        .register(),
                HIGH_TIERS);
    }

    public static MachineEntry<MachineDefinition> registerCrate(GTRegistrate registrate, MaterialRegistryEntry material,
                                                                boolean wooden,
                                                                int capacity,
                                                                int rowLength, String lang) {
        return registrate
                .machine(material.getName() + "_crate",
                        info -> new CrateMachine(info, material.value(), capacity, rowLength))
                .lang(lang)
                .rotationState(RotationState.NONE)
                .tooltips(GTCommonComponents.Tooltips.itemSlots(capacity))
                .modelProperty(GTMachineModelProperties.IS_TAPED, false)
                .model(GTMachineModels.createCrateModel(wooden))
                .paintingColor(() -> wooden ? 0xFFFFFF : material.getMaterialRGB())
                .item().color(() -> () -> (s, t) -> wooden ? 0xFFFFFF : material.getMaterialRGB()).build()
                .register();
    }

    public static MachineEntry<MachineDefinition> registerCrate(GTRegistrate registrate, MaterialRegistryEntry material,
                                                                int capacity,
                                                                int rowLength, String lang) {
        return registerCrate(registrate, material, false, capacity, rowLength, lang);
    }

    public static MachineEntry<MachineDefinition> registerDrum(GTRegistrate registrate, MaterialRegistryEntry material,
                                                               boolean wooden,
                                                               int capacity,
                                                               String lang) {
        return registrate
                .machine(material.getName() + "_drum", info -> new DrumMachine(info, material.value(), capacity))
                .item((holder, prop) -> DrumMachineItem.create(holder, prop, material.value()))
                .color(() -> () -> (s, i) -> wooden ? 0xFFFFFF : material.getMaterialRGB())
                .build()
                .lang(lang)
                .rotationState(RotationState.NONE)
                .simpleModel(GTCEu.id("block/machine/template/drum/" + (wooden ? "wooden" : "metal") + "_drum"))
                .tooltip(t -> {
                    t.tooltip(TANK_TOOLTIP);
                    t.tooltip(Component.translatable("machine.gtceu.quantum_tank.tooltip"));
                    t.tooltip(GTCommonComponents.Tooltips.fluidStorageCapacity(capacity));

                    t.customTooltipProvider((s, l, tooltips) -> {
                        if (material.hasProperty(PropertyKey.FLUID_PIPE)) {
                            FluidPipeProperties pipeprops = material.getPropertyOrThrow(PropertyKey.FLUID_PIPE);
                            pipeprops.appendTooltips(tooltips, false, true);
                        }
                    });
                })
                .paintingColor(() -> wooden ? 0xFFFFFF : material.getMaterialRGB())
                .onRegister(d -> DRUM_CAPACITY.put(d, capacity))
                .register();
    }

    public static MachineEntry<MachineDefinition> registerDrum(GTRegistrate registrate, MaterialRegistryEntry material,
                                                               int capacity,
                                                               String lang) {
        return registerDrum(registrate, material, false, capacity, lang);
    }

    @SuppressWarnings("unchecked")
    public static MachineEntry<MachineDefinition>[] registerQuantumTanks(GTRegistrate registrate, String name,
                                                                         int... tiers) {
        MachineEntry<MachineDefinition>[] definitions = new MachineEntry[GTValues.TIER_COUNT];
        for (int tier : tiers) {
            long maxAmount = 4000 * FluidType.BUCKET_VOLUME * (long) Math.pow(2, tier - 1);
            var register = registrate.machine(
                    VNL[tier] + "_" + name,
                    (holder) -> new QuantumTankMachine(holder, tier, maxAmount))
                    .lang(toEnglishName(name) + " " + LVT[tier])
                    .item(QuantumTankMachineItem::new)
                    .build()
                    .block().properties(Block.Properties::dynamicShape).build()
                    .rotationState(RotationState.ALL)
                    .allowExtendedFacing(true)
                    .model(createTieredHullMachineModel(GTCEu.id("block/machine/template/quantum/quantum_tank"))
                            .andThen(b -> b.addDynamicRenderer(DynamicRenderHelper::createQuantumTankRender)))
                    .hasBER(true)
                    .tooltip(t -> {
                        t.tooltip(TANK_TOOLTIP);
                        t.tooltip(Component.translatable("machine.gtceu.quantum_tank.tooltip"));
                        t.tooltip(GTCommonComponents.Tooltips.fluidStorageCapacity(maxAmount));
                    })
                    .tier(tier)
                    .onRegister(d -> QuantumTankMachine.TANK_CAPACITY.put(d, maxAmount))
                    .register();
            definitions[tier] = register;
        }
        return definitions;
    }

    public static MachineEntry<MachineDefinition>[] registerQuantumChests(GTRegistrate registrate, String name,
                                                                          int... tiers) {
        return registerTieredMachines(registrate, name,
                (holder, tier) -> new QuantumChestMachine(holder, tier,
                        QuantumChestMachine.getItemCapacity(tier)),
                (tier, builder) -> builder.lang(toEnglishName(name) + " " + LVT[tier])
                        .block().properties(BlockBehaviour.Properties::dynamicShape).build()
                        .rotationState(RotationState.ALL)
                        .allowExtendedFacing(true)
                        .model(createTieredHullMachineModel(GTCEu.id("block/machine/template/quantum/quantum_chest"))
                                .andThen(
                                        b -> b.addDynamicRenderer(DynamicRenderHelper::createQuantumChestRender)))
                        .hasBER(true)
                        .tooltip(t -> {
                            t.tooltip(CHEST_TOOLTIP);
                            t.tooltip(Component.translatable("machine.gtceu.quantum_chest.tooltip"));
                            t.tooltip(GTCommonComponents.Tooltips.itemCapacity(QuantumChestMachine.getItemCapacity(tier)));
                        })
                        .register(),
                tiers);
    }

    //////////////////////////////////////
    // ********** Misc **********//
    //////////////////////////////////////
    // multi register helpers

    public static MachineEntry<MultiblockMachineDefinition> registerMultiblockTank(GTRegistrate registrate, String name,
                                                                                   String displayName, int capacity,
                                                                                   Supplier<Block> casing,
                                                                                   MachineEntry<MachineDefinition> valve,
                                                                                   @Nullable PropertyFluidFilter filter,
                                                                                   BiConsumer<MultiblockMachineBuilder<?>, ResourceLocation> rendererSetup) {
        MultiblockMachineBuilder<?> builder = registrate
                .multiblock(name, holder -> new MultiblockTankMachine(holder, capacity, filter))
                .lang(displayName)
                .tooltips(
                        Component.translatable("machine.gtceu.multiblock.tank.tooltip"),
                        GTCommonComponents.Tooltips.fluidStorageCapacity(capacity),
                        (filter != null) ? Component.translatable("tooltip.gtceu.fluid_pipe.max_temperature",
                                GTCommonComponents.temperature(filter.getMaxFluidTemperature()).withStyle(ChatFormatting.WHITE)) : null)
                .rotationState(RotationState.ALL)
                .recipeType(DUMMY_RECIPES)
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .slice("CCC", "CCC", "CCC")
                        .slice("CCC", "C#C", "CCC")
                        .slice("CCC", "CSC", "CCC")
                        .where('S', controller(definition))
                        .where('C', blocks(casing.get())
                                .and(machines(valve).setMaxGlobalLimited(2, 0)))
                        .where('#', air())
                        .build())
                .appearanceBlock(casing);
        rendererSetup.accept(builder, GTCEu.id("block/multiblock/multiblock_tank"));
        return builder.register();
    }

    public static MachineEntry<MachineDefinition> registerTankValve(GTRegistrate registrate, String name,
                                                                    String displayName,
                                                                    boolean isMetal,
                                                                    BiConsumer<MachineBuilder<?, ?, ?>, ResourceLocation> rendererSetup) {
        MachineBuilder<MachineDefinition, ?, ?> builder = registrate
                .machine(name, holder -> new TankValvePartMachine(holder, isMetal))
                .lang(displayName)
                .tooltips(Component.translatable("machine.gtceu.tank_valve.tooltip"),
                        GTCommonComponents.PART_SHARING_DISABLED)
                .rotationState(RotationState.ALL);
        rendererSetup.accept(builder, GTCEu.id("block/multiblock/tank_valve"));
        return builder.register();
    }

    @SuppressWarnings("unchecked")
    public static <
            MACHINE extends MultiblockControllerMachine> MachineEntry<MultiblockMachineDefinition>[] registerTieredMultis(GTRegistrate registrate,
                                                                                                                          String name,
                                                                                                                          MachineInstanceFactory.Tiered<MACHINE> factory,
                                                                                                                          BiFunction<Integer, MultiblockMachineBuilder<MACHINE>, MachineEntry<MultiblockMachineDefinition>> builder,
                                                                                                                          int... tiers) {
        MachineEntry<MultiblockMachineDefinition>[] definitions = new MachineEntry[GTValues.TIER_COUNT];
        for (int tier : tiers) {
            var register = registrate
                    .multiblock(GTValues.VNL[tier] + "_" + name,
                            holder -> factory.buildMachine(holder, tier))
                    .tier(tier);
            definitions[tier] = builder.apply(tier, register);
        }
        return definitions;
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeBoiler(GTRegistrate registrate, String name,
                                                                                Supplier<? extends Block> casing,
                                                                                Supplier<? extends Block> pipe,
                                                                                Supplier<? extends Block> fireBox,
                                                                                ResourceLocation texture,
                                                                                BoilerFireboxType firebox,
                                                                                int maxTemperature, int heatSpeed) {
        // spotless:off
        return registrate
                .multiblock("%s_large_boiler".formatted(name),
                        holder -> new LargeBoilerMachine(holder, maxTemperature, heatSpeed))
                .lang("Large %s Boiler".formatted(FormattingUtil.toEnglishName(name)))
                .allowExtendedFacing(false)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.LARGE_BOILER_RECIPES)
                .recipeModifier(LargeBoilerMachine::recipeModifier, true)
                .appearanceBlock(casing)
                .partAppearance((controller, part, side) ->
                        controller.getBlockPos().below().getY() == part.getBlockPos().getY() ?
                                         fireBox.get().defaultBlockState() : casing.get().defaultBlockState())
                .pattern((definition) -> {
                    MultiPredicate fireboxPred = blocks(ALL_FIREBOXES.get(firebox).get()).setMinGlobalLimited(3)
                            .and(Predicates.abilities(PartAbility.IMPORT_FLUIDS)
                                    .setMinGlobalLimited(1, 1))
                            .and(Predicates.abilities(PartAbility.IMPORT_ITEMS)
                                    .setMaxGlobalLimited(1, 1))
                            .and(Predicates.abilities(PartAbility.MUFFLER).setExactLimit(1));

                    if (ConfigHolder.INSTANCE.machines.enableMaintenance) {
                        fireboxPred = fireboxPred.and(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1));
                    }

                    return MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                            .slice("XXX", "CCC", "CCC", "CCC")
                            .slice("XXX", "CPC", "CPC", "CCC")
                            .slice("XXX", "CSC", "CCC", "CCC")
                            .where('S', Predicates.controller(definition))
                            .where('P', blocks(pipe.get()))
                            .where('X', fireboxPred)
                            .where('C', blocks(casing.get()).setMinGlobalLimited(20)
                                    .and(Predicates.abilities(PartAbility.EXPORT_FLUIDS)
                                            .setMinGlobalLimited(1, 1)))
                            .build();
                })
                .recoveryItems(
                        () -> new ItemLike[] {
                                ChemicalHelper.getItemOrThrow(TagPrefix.dustTiny, GTMaterials.Ash)})
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(texture,
                        GTCEu.id("block/multiblock/generator/large_%s_boiler".formatted(name)))
                        .andThen(b -> b.addDynamicRenderer(() -> DynamicRenderHelper.makeBoilerPartRender(firebox, casing))))
                .tooltips(
                        Component.translatable("machine.gtceu.large_boiler.info_tooltip",
                                GTCommonComponents.temperature(maxTemperature + 274).withStyle(ChatFormatting.WHITE),
                                GTCommonComponents.mbPerTick(maxTemperature).withStyle(ChatFormatting.WHITE)),
                        Component.translatable("gui.gtceu.machine.large_boiler.heat_time_tooltip",
                                GTCommonComponents.seconds(maxTemperature / heatSpeed / 20).withStyle(ChatFormatting.WHITE)),
                        Component.translatable("gui.gtceu.machine.large_boiler.explosion_tooltip").withStyle(ChatFormatting.RED))
                .register();
        // spotless:on
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeCombustionEngine(GTRegistrate registrate,
                                                                                          String name, int tier,
                                                                                          Supplier<? extends Block> casing,
                                                                                          Supplier<? extends Block> gear,
                                                                                          Supplier<? extends Block> intake,
                                                                                          ResourceLocation casingTexture,
                                                                                          ResourceLocation overlayModel) {
        return registrate.multiblock(name, holder -> new LargeCombustionEngineMachine(holder, tier))
                .rotationState(RotationState.ALL)
                .recipeType(GTRecipeTypes.COMBUSTION_GENERATOR_FUELS)
                .generator(true)
                .recipeModifier(LargeCombustionEngineMachine::recipeModifier, true)
                .appearanceBlock(casing)
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .slice("XXX", "XDX", "XXX")
                        .slice("XCX", "CGC", "XCX")
                        .slice("XCX", "CGC", "XCX")
                        .slice("AAA", "AYA", "AAA")
                        .where('X', blocks(casing.get()))
                        .where('G', blocks(gear.get()))
                        .where('C', blocks(casing.get()).setMinGlobalLimited(3)
                                .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                                .and(autoAbilities(true, true, false)))
                        .where('D',
                                ability(PartAbility.OUTPUT_ENERGY,
                                        IntStream.of(ULV, LV, MV, HV, EV, IV, LuV, ZPM, UV, UHV)
                                                .filter(t -> t >= tier)
                                                .toArray())
                                        .addTooltips(Component.translatable("multiblock.gtceu.predicate.limit_min",
                                                GTValues.VN[tier])))
                        .where('A',
                                blocks(intake.get())
                                        .addTooltips(Component.translatable("multiblock.gtceu.pattern.clear_amount", 1,
                                                1, 1).withStyle(ChatFormatting.GOLD)))
                        .where('Y', controller(definition))
                        .build())
                .recoveryItems(
                        () -> new ItemLike[] {
                                ChemicalHelper.getItemOrThrow(TagPrefix.dustTiny, GTMaterials.Ash) })
                .workableCasingModel(casingTexture, overlayModel)
                .tooltip(t -> {
                    t.tooltip(Component.translatable("common.gtceu.tooltip.base_production", GTCommonComponents.euPerTick(V[tier])
                            .withStyle(ChatFormatting.WHITE)));
                    t.tooltip(Component.translatable("machine.gtceu.large_combustion_engine.tooltip.lubricant_use",
                            GTCommonComponents.mbPerHour(FluidType.BUCKET_VOLUME).withStyle(ChatFormatting.WHITE)));
                    var boostKey = tier > EV ? "machine.gtceu.large_combustion_engine.tooltip.boost_extreme" :
                            "machine.gtceu.large_combustion_engine.tooltip.boost_regular";
                    var boostEU = tier > EV ? V[tier] * 4 : V[tier] * 3;
                    t.tooltip(Component.translatable(boostKey, GTCommonComponents.euPerTick(boostEU).withStyle(ChatFormatting.WHITE)));
                })
                .register();
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeTurbine(GTRegistrate registrate,
                                                                                 String name, int tier,
                                                                                 DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                                 Supplier<? extends Block> casing,
                                                                                 Supplier<? extends Block> gear,
                                                                                 ResourceLocation casingTexture,
                                                                                 ResourceLocation overlayModel) {
        return registerLargeTurbine(registrate, name, null, tier, recipeType, casing, gear, casingTexture, overlayModel,
                true);
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeTurbine(GTRegistrate registrate,
                                                                                 String name, String langName, int tier,
                                                                                 DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                                 Supplier<? extends Block> casing,
                                                                                 Supplier<? extends Block> gear,
                                                                                 ResourceLocation casingTexture,
                                                                                 ResourceLocation overlayModel) {
        return registerLargeTurbine(registrate, name, langName, tier, recipeType, casing, gear, casingTexture,
                overlayModel,
                true);
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeTurbine(GTRegistrate registrate,
                                                                                 String name, int tier,
                                                                                 DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                                 Supplier<? extends Block> casing,
                                                                                 Supplier<? extends Block> gear,
                                                                                 ResourceLocation casingTexture,
                                                                                 ResourceLocation overlayModel,
                                                                                 boolean needsMuffler) {
        return registerLargeTurbine(registrate, name, null, tier, recipeType, casing, gear, casingTexture, overlayModel,
                needsMuffler);
    }

    public static MachineEntry<MultiblockMachineDefinition> registerLargeTurbine(GTRegistrate registrate,
                                                                                 String name, @Nullable String langName, int tier,
                                                                                 DeferredHolder<RecipeType<?>, GTRecipeType> recipeType,
                                                                                 Supplier<? extends Block> casing,
                                                                                 Supplier<? extends Block> gear,
                                                                                 ResourceLocation casingTexture,
                                                                                 ResourceLocation overlayModel,
                                                                                 boolean needsMuffler) {
        var multi = registrate.multiblock(name, holder -> new LargeTurbineMachine(holder, tier))
                .rotationState(RotationState.ALL)
                .recipeType(recipeType)
                .generator(true)
                .recipeModifier(LargeTurbineMachine::recipeModifier, true)
                .appearanceBlock(casing)
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .slice("CCCC", "CHHC", "CCCC")
                        .slice("CHHC", "RGGR", "CHHC")
                        .slice("CCCC", "CSHC", "CCCC")
                        .where('S', controller(definition))
                        .where('G', blocks(gear.get()))
                        .where('C', blocks(casing.get()))
                        .where('R', rotorHolder(tier).setExactLimit(1)
                                .and(abilities(PartAbility.OUTPUT_ENERGY).setExactLimit(1)))
                        .where('H', blocks(casing.get())
                                .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                                .and(autoAbilities(true, needsMuffler, false)))
                        .build())
                .recoveryItems(
                        () -> new ItemLike[] {
                                ChemicalHelper.getItemOrThrow(TagPrefix.dustTiny, GTMaterials.Ash) })
                .workableCasingModel(casingTexture, overlayModel)
                .tooltips(
                        Component.translatable("common.gtceu.tooltip.base_production",
                                GTCommonComponents.euPerTick(V[tier] * 2).withStyle(ChatFormatting.WHITE)),
                        Component.translatable("gui.gtceu.machine.large_turbine.efficiency_tooltip", VNC[tier]));
        if (langName != null) multi.lang(langName);
        return multi.register();
    }

    private static MultiPredicate rotorHolder(int tier) {
        return builder("RotorHolder")
                .predicate(ctx -> {
                    if (MetaMachine.getMachine(ctx.level(), ctx.pos()) instanceof RotorHolderPartMachine rotorHolder) {
                        return ctx.level().getBlockState(ctx.pos().relative(rotorHolder.getFrontFacing())).isAir();
                    }
                    return false;
                })
                .errorFunction(ctx -> new PartAbilityError(ctx.pos(), PartAbility.ROTOR_HOLDER))
                .blocks(PartAbility.ROTOR_HOLDER.getAllBlocks())
                .contents(builder -> builder.append(PartAbility.ROTOR_HOLDER.getName()))
                .toMultiPredicate()
                .addTooltips(Component.translatable("multiblock.gtceu.pattern.clear_amount", 3, 3, 3)
                        .withStyle(ChatFormatting.GOLD))
                // todo lang: must be of tier %s
                .addTooltips(Component.translatable("multiblock.gtceu.predicate.tier_must_match", VNC[tier]));
    }

    public static final GTCustomTooltip.TooltipEntry<ItemStack> DEFAULT_ENV_REQUIREMENT = new GTCustomTooltip.TooltipEntry<>(
            defaultEnvironmentRequirement(),
            s -> ConfigHolder.INSTANCE.gameplay.environmentalHazards);

    // Tooltips
    public static Component explosion() {
        if (ConfigHolder.INSTANCE.machines.shouldWeatherOrTerrainExplosion)
            return Component.translatable("gui.gtceu.machine.terrain_resist");
        return null;
    }

    public static Component environmentRequirement(Holder<MedicalCondition> condition) {
        // Dynamic to avoid resolving the medical condition holder until the component is actually used.
        return Text.dynamic(() -> Component.translatable("recipe_condition.gtceu.environmental_hazard.reverse",
                condition.value().getTranslatableName()));
    }

    public static Component defaultEnvironmentRequirement() {
        return environmentRequirement(GTMedicalConditions.CARBON_MONOXIDE_POISONING);
    }

    public static final GTCustomTooltip.TooltipEntry<ItemStack> TANK_TOOLTIP = new GTCustomTooltip.TooltipEntry<>(stack -> {
        var largeContent = stack.get(GTDataComponents.LARGE_FLUID_CONTENT);
        if (largeContent != null) {
            FluidStack stored = largeContent.stored();
            long storedAmount = largeContent.amount();

            if (storedAmount == 0 && !stored.isEmpty()) storedAmount = stored.getAmount();
            return GTCommonComponents.Tooltips.fluidStored(stored.getFluid(), storedAmount);
        }

        var fluidContent = stack.get(GTDataComponents.FLUID_CONTENT);
        if (fluidContent != null) {
            FluidStack fluidStack = fluidContent.copy();
            long storedAmount = fluidStack.getAmount();
            return GTCommonComponents.Tooltips.fluidStored(fluidStack);
        }
        return CommonComponents.EMPTY;
    }, s -> s.has(GTDataComponents.FLUID_CONTENT) || s.has(GTDataComponents.LARGE_FLUID_CONTENT));

    public static final GTCustomTooltip.TooltipEntry<ItemStack> CHEST_TOOLTIP = new GTCustomTooltip.TooltipEntry<>(stack -> {
        var storage = stack.get(GTDataComponents.LARGE_ITEM_CONTENT);
        if (storage == null) return CommonComponents.EMPTY;
        ItemStack itemStack = storage.stored();
        long storedAmount = storage.amount();
        return GTCommonComponents.Tooltips.itemStored(itemStack.getItem(), storedAmount);
    }, s -> s.has(GTDataComponents.LARGE_ITEM_CONTENT));

    public static Component[] workableTiered(int tier, long energyCapacity, boolean input) {
        List<Component> tooltipComponents = new ArrayList<>();
        tooltipComponents.add(GTCommonComponents.Tooltips.voltage(input ? IO.IN : IO.OUT, tier));
        tooltipComponents.add(GTCommonComponents.Tooltips.energyCapacity(energyCapacity));
        return tooltipComponents.toArray(Component[]::new);
    }

    public static Component[] workableTiered(int tier, long energyCapacity,
                                             long tankCapacity, boolean input) {
        List<Component> tooltipComponents = new ArrayList<>();
        tooltipComponents.add(GTCommonComponents.Tooltips.voltage(input ? IO.IN : IO.OUT, tier));
        tooltipComponents.add(GTCommonComponents.Tooltips.energyCapacity(energyCapacity));
        tooltipComponents.add(GTCommonComponents.Tooltips.fluidStorageCapacity(tankCapacity));
        return tooltipComponents.toArray(Component[]::new);
    }

    @SuppressWarnings("unchecked")
    public static GTCustomTooltip.TooltipEntry<ItemStack>[] workableTiered(int tier, long energyCapacity, Supplier<GTRecipeType> recipeType,
                                                                           long tankCapacity, boolean input) {
        List<GTCustomTooltip.TooltipEntry<ItemStack>> tooltipComponents = new ArrayList<>();

        tooltipComponents.add(new GTCustomTooltip.TooltipEntry<>(GTCommonComponents.Tooltips.voltage(input ? IO.IN : IO.OUT, tier)));
        tooltipComponents.add(new GTCustomTooltip.TooltipEntry<>(GTCommonComponents.Tooltips.energyCapacity(energyCapacity)));
        tooltipComponents.add(new GTCustomTooltip.TooltipEntry<>($ -> GTCommonComponents.Tooltips.fluidStorageCapacity(tankCapacity),
                $ -> recipeType.get().getMaxInputs(FluidRecipeCapability.CAP) > 0 ||
                        recipeType.get().getMaxOutputs(FluidRecipeCapability.CAP) > 0));
        return tooltipComponents.toArray(GTCustomTooltip.TooltipEntry[]::new);
    }

    public static Component availableRecipeTypesTooltip(GTRecipeTypeEntry... recipeTypes) {
        if (recipeTypes != null) {
            var components = Arrays.stream(recipeTypes)
                    .map(s -> Component.translatable(s.getId().toLanguageKey("recipe_type")).withStyle(ChatFormatting.YELLOW))
                    .collect(Component::empty, FormattingUtil::combineComponents,
                            FormattingUtil::combineComponents);

            return Component.translatable("gui.gtceu.machine.available_recipe_types")
                    .append(CommonComponents.SPACE)
                    .append(components);
        }
        return Component.empty();
    }

    @Accessors(chain = true, fluent = true)
    public static class SimpleMachineBuilder {

        private final GTRegistrate registrate;
        @Setter
        private String name;
        @Setter
        private DeferredHolder<RecipeType<?>, GTRecipeType> recipeType;
        @Setter
        private Int2IntFunction tankScalingFunction = defaultTankSizeFunction;
        @Setter
        private Supplier<RecipeLogic> recipeLogic = RecipeLogic::new;
        @Setter
        private boolean hasPollutionDebuff = false;
        @Setter
        private PanelFactory panelFactory = null;
        @Setter
        private int[] tiers = ELECTRIC_TIERS;

        private @Nullable String defaultTooltipLang;
        private final Map<Integer, String> tieredTooltipLang = new Int2ObjectArrayMap<>();

        // Simple Machines need to have a name, recipe type, and a registrate to register the machine to.
        public SimpleMachineBuilder(GTRegistrate registrate, String name,
                                    DeferredHolder<RecipeType<?>, GTRecipeType> recipeType) {
            this.registrate = registrate;
            this.name = name;
            this.recipeType = recipeType;
        }

        /**
         * Adds English language tooltips to this machine item. Lang keys for these tooltips will be generated during
         * your addon's datagen.
         *
         * @param lang The English language string to add.
         */
        public SimpleMachineBuilder tooltipLang(String lang) {
            defaultTooltipLang = lang;
            return this;
        }

        /**
         * Adds English language tooltips to this machine item. Lang keys for these tooltips will be generated during
         * your addon's datagen.
         *
         * @param lang  The English language string to add.
         * @param tiers The machine tiers which this language string should be applied to
         */
        public SimpleMachineBuilder tooltipLang(String lang, int... tiers) {
            for (int tier : tiers) {
                tieredTooltipLang.put(tier, lang);
            }
            return this;
        }

        public MachineEntry<MachineDefinition>[] register() {
            if (panelFactory == null) {
                panelFactory = GTSingleblockMachinePanels.GENERAL_MACHINE;
            }
            return registerTieredMachines(registrate, name,
                    (holder, tier) -> new SimpleTieredMachine(holder, tier, recipeLogic.get(), tankScalingFunction),
                    (tier, builder) -> {
                        if (hasPollutionDebuff) {
                            builder.recipeModifiers(GTRecipeModifiers.ENVIRONMENT_REQUIREMENT
                                    .apply(GTMedicalConditions.CARBON_MONOXIDE_POISONING, 100 * tier),
                                    GTRecipeModifiers.OC_NON_PERFECT)
                                    .tooltip()
                                    .tooltip(DEFAULT_ENV_REQUIREMENT);
                        } else {
                            builder.recipeModifier(GTRecipeModifiers.OC_NON_PERFECT);
                        }
                        builder
                                .lang("%s %s %s".formatted(VLVH[tier], toEnglishName(name), VLVT[tier]))
                                .rotationState(RotationState.NON_Y_AXIS)
                                .recipeType(recipeType)
                                .workableTieredHullModel(
                                        registrate.makeResourceLocation("block/machines/" + name))
                                .ui(panelFactory);

                        if (tieredTooltipLang.containsKey(tier)) {
                            builder.tooltipLang(tieredTooltipLang.get(tier));
                        } else if (defaultTooltipLang != null) {
                            builder.tooltipLang(defaultTooltipLang);
                        }
                        builder.defaultTooltip();
                        builder.tooltip(t -> {
                            Arrays.stream(workableTiered(tier, V[tier] * 64, recipeType,
                                    tankScalingFunction.applyAsInt(tier), true)).forEach(t::tooltip);

                        });

                        return builder.register();
                    },
                    tiers);
        }
    }

    public static void init() {}
}
