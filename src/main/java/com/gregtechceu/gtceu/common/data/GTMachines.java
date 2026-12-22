package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IMiner;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.steam.SimpleSteamMachine;
import com.gregtechceu.gtceu.api.machine.steam.SteamBoilerMachine;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderHelper;
import com.gregtechceu.gtceu.client.util.TooltipHelper;
import com.gregtechceu.gtceu.common.data.machines.*;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.common.machine.GTMachineInstanceFactories;
import com.gregtechceu.gtceu.common.machine.electric.*;
import com.gregtechceu.gtceu.common.machine.misc.EquipmentFoundryMachine;
import com.gregtechceu.gtceu.common.machine.mui.TestMuiMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.*;
import com.gregtechceu.gtceu.common.machine.multiblock.part.monitor.AdvancedMonitorPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.monitor.MonitorPartMachine;
import com.gregtechceu.gtceu.common.machine.steam.SteamLiquidBoilerMachine;
import com.gregtechceu.gtceu.common.machine.steam.SteamMinerMachine;
import com.gregtechceu.gtceu.common.machine.steam.SteamSolarBoiler;
import com.gregtechceu.gtceu.common.machine.steam.SteamSolidBoilerMachine;
import com.gregtechceu.gtceu.common.machine.storage.*;
import com.gregtechceu.gtceu.common.machine.trait.LatheRecipeLogic;
import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.common.mui.GTSingleblockMachinePanels;
import com.gregtechceu.gtceu.common.pipelike.fluidpipe.longdistance.LDFluidEndpointMachine;
import com.gregtechceu.gtceu.common.pipelike.item.longdistance.LDItemEndpointMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;
import com.gregtechceu.gtceu.utils.lang.LangUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.fluids.FluidType;

import brachy.modularui.api.drawable.Text;
import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.Pair;

import java.util.List;
import java.util.function.BiConsumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.capability.recipe.IO.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.*;
import static com.gregtechceu.gtceu.common.data.GTCreativeModeTabs.MACHINE;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.STEAM_BOILER_RECIPES;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.ALL_TIERS;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
public class GTMachines {

    static {
        REGISTRATE.creativeModeTab(MACHINE);
    }

    //////////////////////////////////////
    // ****** Steam Machine ******//
    //////////////////////////////////////
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_SOLID_BOILER = registerSteamMachines(
            REGISTRATE,
            "steam_solid_boiler",
            SteamSolidBoilerMachine::new,
            (pressure, builder) -> builder.rotationState(RotationState.ALL)
                    .recipeType(STEAM_BOILER_RECIPES)
                    .recipeModifier(SteamBoilerMachine::recipeModifier)
                    .workableSteamHullModel(pressure, GTCEu.id("block/generators/boiler/coal"))
                    .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                    .tooltipLang(pressure ? "Faster than the Small Steam Solid Fuel Boiler" :
                            "An early way to get Steam Power")
                    .defaultTooltip()
                    .tooltips(Component.translatable("common.gtceu.tooltip.produces_fluid",
                            (pressure ? ConfigHolder.INSTANCE.machines.smallBoilers.hpSolidBoilerBaseOutput :
                                    ConfigHolder.INSTANCE.machines.smallBoilers.solidBoilerBaseOutput) *
                                    FluidType.BUCKET_VOLUME / 20000))
                    .register());

    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_LIQUID_BOILER = registerSteamMachines(
            REGISTRATE,
            "steam_liquid_boiler",
            SteamLiquidBoilerMachine::new,
            (pressure, builder) -> builder.rotationState(RotationState.ALL)
                    .recipeType(STEAM_BOILER_RECIPES)
                    .recipeModifier(SteamBoilerMachine::recipeModifier)
                    .workableSteamHullModel(pressure, GTCEu.id("block/generators/boiler/lava"))
                    .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                    .tooltipLang(pressure ? "Faster than the Small Steam Liquid Fuel Boiler" :
                            "A Boiler running off Liquids")
                    .defaultTooltip()
                    .tooltips(Component.translatable("common.gtceu.tooltip.produces_fluid",
                            (pressure ? ConfigHolder.INSTANCE.machines.smallBoilers.hpLiquidBoilerBaseOutput :
                                    ConfigHolder.INSTANCE.machines.smallBoilers.liquidBoilerBaseOutput) *
                                    FluidType.BUCKET_VOLUME / 20000))
                    .register());

    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_SOLAR_BOILER = registerSteamMachines(
            REGISTRATE,
            "steam_solar_boiler",
            SteamSolarBoiler::new,
            (pressure, builder) -> builder.rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(STEAM_BOILER_RECIPES)
                    .recipeModifier(SteamBoilerMachine::recipeModifier)
                    .workableSteamHullModel(pressure, GTCEu.id("block/generators/boiler/solar"))
                    .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                    .tooltipLang("Steam Power by Sun")
                    .defaultTooltip()
                    .tooltips(Component.translatable("common.gtceu.tooltip.produces_fluid",
                            (pressure ? ConfigHolder.INSTANCE.machines.smallBoilers.hpSolarBoilerBaseOutput :
                                    ConfigHolder.INSTANCE.machines.smallBoilers.solarBoilerBaseOutput) *
                                    FluidType.BUCKET_VOLUME / 20000))
                    .register());

    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_EXTRACTOR = registerSimpleSteamMachines(
            REGISTRATE,
            "extractor", GTRecipeTypes.EXTRACTOR_RECIPES, "Extracting your first Rubber");

    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_MACERATOR = registerSteamMachines(
            REGISTRATE,
            "steam_macerator", SimpleSteamMachine::new, (pressure, builder) -> builder
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(GTRecipeTypes.MACERATOR_RECIPES)
                    .recipeModifier(SimpleSteamMachine::recipeModifier)
                    .addOutputLimit(ItemRecipeCapability.CAP, 1)
                    .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                    .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                    .tooltipLang("Macerating your Ores without Byproducts")
                    .defaultTooltip()
                    .modelProperty(GTMachineModelProperties.VENT_DIRECTION, RelativeDirection.BACK)
                    .workableSteamHullModel(pressure, GTCEu.id("block/machines/macerator"))
                    .register());

    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_COMPRESSOR = registerSimpleSteamMachines(
            REGISTRATE,
            "compressor", GTRecipeTypes.COMPRESSOR_RECIPES, "Compressing Items");
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_HAMMER = registerSimpleSteamMachines(
            REGISTRATE,
            "forge_hammer", GTRecipeTypes.FORGE_HAMMER_RECIPES, "Forge Hammer");
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_FURNACE = registerSimpleSteamMachines(
            REGISTRATE,
            "furnace", GTRecipeTypes.FURNACE_RECIPES, "Smelting things with compressed Steam");
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_ALLOY_SMELTER = registerSimpleSteamMachines(
            REGISTRATE,
            "alloy_smelter", GTRecipeTypes.ALLOY_SMELTER_RECIPES, "Combination Smelter");
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_ROCK_CRUSHER = registerSimpleSteamMachines(
            REGISTRATE,
            "rock_crusher", GTRecipeTypes.ROCK_BREAKER_RECIPES, "Place Water and Lava horizontally adjacent");
    public static final Pair<MachineEntry<MachineDefinition>, MachineEntry<MachineDefinition>> STEAM_MINER = registerSteamMachines(
            REGISTRATE,
            "steam_miner",
            (holder, isHP) -> isHP ? new SteamMinerMachine(holder, true, 240, 6, 0, 32) :
                    new SteamMinerMachine(holder, false, 320, 4, 0, 16),
            (isHP, builder) -> builder
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(DUMMY_RECIPES)
                    .tooltipLang("Mines ores below the Miner!")
                    .defaultTooltip()
                    .tooltips(Component.translatable("common.gtceu.tooltip.uses_per_tick_steam", isHP ? 32 : 16)
                            .append(ChatFormatting.GRAY + ", ")
                            .append(Component.translatable("machine.gtceu.miner.per_block",
                                    isHP ? 240 / 20 : 280 / 20)),
                            Component.translatable("machine.gtceu.miner.working_area",
                                    IMiner.getWorkingArea(isHP ? 6 : 4), IMiner.getWorkingArea(isHP ? 6 : 4)))
                    .themeId((i) -> i > 0 ? GTGuiTheme.STEEL.getId() : GTGuiTheme.BRONZE.getId())
                    .modelProperty(GTMachineModelProperties.VENT_DIRECTION, RelativeDirection.UP)
                    .workableSteamHullModel(isHP, isHP ?
                            GTCEu.id("block/machines/high_pressure_steam_miner") :
                            GTCEu.id("block/machines/steam_miner"))
                    .register());

    //////////////////////////////////////
    // *** SimpleTieredMachine ***//
    //////////////////////////////////////
    public static final MachineEntry<MachineDefinition>[] HULL = GTMachineUtils.registerTieredMachines(REGISTRATE,
            "machine_hull",
            HullMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.ALL)
                    .overlayTieredHullModel("hull")
                    .abilities(PartAbility.PASSTHROUGH_HATCH)
                    .modelProperty(IS_FORMED, false)
                    .lang("%s§f Machine Hull".formatted(VNF[tier]))
                    .tooltips(Component.translatable("machine.gtceu.hull.tooltip"))
                    .register(),
            ALL_TIERS);

    public static final MachineEntry<MachineDefinition>[] ELECTRIC_FURNACE = new SimpleMachineBuilder(REGISTRATE,
            "electric_furnace",
            GTRecipeTypes.FURNACE_RECIPES)
            .tooltipLang("Not like using a Commodore 64", LV, MV, HV, EV)
            .tooltipLang("Electron Excitement Processor", IV, LuV, ZPM)
            .tooltipLang("Atom Stimulator")
            .register();

    public static final MachineEntry<MachineDefinition>[] ALLOY_SMELTER = new SimpleMachineBuilder(REGISTRATE,
            "alloy_smelter",
            GTRecipeTypes.ALLOY_SMELTER_RECIPES)
            .tooltipLang("HighTech combination Smelter", LV, MV, HV, EV)
            .tooltipLang("Alloy Integrator", IV, LuV, ZPM)
            .tooltipLang("Metal Amalgamator")
            .register();

    public static final MachineEntry<MachineDefinition>[] ARC_FURNACE = new SimpleMachineBuilder(REGISTRATE, "arc_furnace",
            GTRecipeTypes.ARC_FURNACE_RECIPES)
            .tooltipLang("Who needs a Blast Furnace?", LV, MV, HV, EV)
            .tooltipLang("Discharge Heater", IV, LuV, ZPM)
            .tooltipLang("Short Circuit Heater")
            .register();

    public static final MachineEntry<MachineDefinition>[] ASSEMBLER = new SimpleMachineBuilder(REGISTRATE, "assembler",
            GTRecipeTypes.ASSEMBLER_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .hasPollutionDebuff(true)
            .tooltipLang("Avengers, Assemble!", LV, MV, HV, EV)
            .tooltipLang("NOT a Crafting Table", IV, LuV, ZPM)
            .tooltipLang("Assembly Constructor")
            .register();

    public static final MachineEntry<MachineDefinition>[] WELDER = new SimpleMachineBuilder(REGISTRATE, "welder",
            GTRecipeTypes.WELDER_RECIPES)
            .register();

    public static final MachineEntry<MachineDefinition>[] SPOOLER = new SimpleMachineBuilder(REGISTRATE, "spooler",
            GTRecipeTypes.SPOOLING_RECIPES)
            .register();

    public static final MachineEntry<MachineDefinition>[] AUTOCLAVE = new SimpleMachineBuilder(REGISTRATE, "autoclave",
            GTRecipeTypes.AUTOCLAVE_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Crystallizing your Dusts", LV, MV, HV, EV)
            .tooltipLang("Pressure Cooker", IV, LuV, ZPM)
            .tooltipLang("Encumbrance Unit")
            .register();

    public static final MachineEntry<MachineDefinition>[] BENDER = new SimpleMachineBuilder(REGISTRATE, "bender",
            GTRecipeTypes.BENDER_RECIPES)
            .tooltipLang("Boo, he's bad! We want BENDER!!!", LV, MV, HV, EV)
            .tooltipLang("Shape Distorter", IV, LuV, ZPM)
            .tooltipLang("Matter Deformer")
            .register();

    public static final MachineEntry<MachineDefinition>[] BREWERY = new SimpleMachineBuilder(REGISTRATE, "brewery",
            GTRecipeTypes.BREWING_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Compact and efficient potion brewing", LV, MV, HV, EV)
            .tooltipLang("Brewing your Drinks", IV, LuV, ZPM)
            .tooltipLang("Brew Rusher")
            .register();

    public static final MachineEntry<MachineDefinition>[] CANNER = new SimpleMachineBuilder(REGISTRATE, "canner",
            GTRecipeTypes.CANNER_RECIPES)
            .tooltipLang("Puts things into and out of Containers", LV, MV, HV, EV)
            .tooltipLang("Can Operator", IV, LuV, ZPM)
            .tooltipLang("Can Actuator")
            .register();

    public static final MachineEntry<MachineDefinition>[] CENTRIFUGE = new SimpleMachineBuilder(REGISTRATE,
            "centrifuge", GTRecipeTypes.CENTRIFUGE_RECIPES)
            .tooltipLang("Separating Molecules", LV, MV, HV)
            .tooltipLang("Molecular Separator", EV)
            .tooltipLang("Molecular Cyclone", IV, LuV, ZPM)
            .tooltipLang("Molecular Tornado")
            .tankScalingFunction(largeTankSizeFunction)
            .register();

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_BATH = new SimpleMachineBuilder(REGISTRATE,
            "chemical_bath", GTRecipeTypes.CHEMICAL_BATH_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Bathing Ores in Chemicals to separate them", LV, MV, HV, EV)
            .tooltipLang("Chemical Soaker", IV, LuV, ZPM)
            .tooltipLang("Chemical Dunktron")
            .register();

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_REACTOR = new SimpleMachineBuilder(REGISTRATE,
            "chemical_reactor",
            GTRecipeTypes.CHEMICAL_RECIPES)
            .tankScalingFunction(tier -> 16 * FluidType.BUCKET_VOLUME)
            .hasPollutionDebuff(true)
            .tooltipLang("Letting Chemicals react with each other", LV, MV, HV, EV)
            .tooltipLang("Chemical Performer", IV, LuV, ZPM)
            .tooltipLang("Reaction Catalyzer")
            .register();

    public static final MachineEntry<MachineDefinition>[] COMPRESSOR = new SimpleMachineBuilder(REGISTRATE,
            "compressor",
            GTRecipeTypes.COMPRESSOR_RECIPES)
            .tooltipLang("Compress-O-Matic C77", LV, MV, HV, EV)
            .tooltipLang("Singularity Condenser", IV, LuV, ZPM)
            .tooltipLang("Matter Constrictor")
            .register();

    public static final MachineEntry<MachineDefinition>[] CUTTER = new SimpleMachineBuilder(REGISTRATE, "cutter",
            GTRecipeTypes.CUTTER_RECIPES)
            .tooltipLang("Slice'N Dice", LV, MV, HV, EV)
            .tooltipLang("Matter Cleaver", IV, LuV, ZPM)
            .tooltipLang("Object Divider")
            .register();

    public static final MachineEntry<MachineDefinition>[] DISTILLERY = new SimpleMachineBuilder(REGISTRATE,
            "distillery",
            GTRecipeTypes.DISTILLERY_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Extracting most relevant Parts of Fluids", LV, MV, HV, EV)
            .tooltipLang("Condensation Separator", IV, LuV, ZPM)
            .tooltipLang("Fraction Splitter")
            .register();

    public static final MachineEntry<MachineDefinition>[] ELECTROLYZER = new SimpleMachineBuilder(REGISTRATE,
            "electrolyzer",
            GTRecipeTypes.ELECTROLYZER_RECIPES)
            .tankScalingFunction(largeTankSizeFunction)
            .tooltipLang("Electrolyzing Molecules", LV, MV, HV, EV)
            .tooltipLang("Molecular Disintegrator E-4906", IV)
            .tooltipLang("Molecular Disintegrator E-4907", LuV)
            .tooltipLang("Molecular Disintegrator E-4908", ZPM)
            .tooltipLang("Atomic Ionizer")
            .register();

    public static final MachineEntry<MachineDefinition>[] ELECTROMAGNETIC_SEPARATOR = new SimpleMachineBuilder(
            REGISTRATE,
            "electromagnetic_separator", GTRecipeTypes.ELECTROMAGNETIC_SEPARATOR_RECIPES)
            .tooltipLang("Separating the magnetic Ores from the rest", LV, MV, HV, EV)
            .tooltipLang("EM Categorizer", IV, LuV, ZPM)
            .tooltipLang("EMF Dispeller")
            .register();

    public static final MachineEntry<MachineDefinition>[] EXTRACTOR = new SimpleMachineBuilder(REGISTRATE, "extractor",
            GTRecipeTypes.EXTRACTOR_RECIPES)
            .tooltipLang("Dejuicer-Device of Doom - D123", LV, MV, HV, EV)
            .tooltipLang("Vacuum Extractinator", IV, LuV, ZPM)
            .tooltipLang("Liquefying Sucker")
            .register();

    public static final MachineEntry<MachineDefinition>[] EXTRUDER = new SimpleMachineBuilder(REGISTRATE, "extruder",
            GTRecipeTypes.EXTRUDER_RECIPES)
            .tooltipLang("Universal Machine for Metal Working", LV, MV, HV, EV)
            .tooltipLang("Material Displacer", IV, LuV, ZPM)
            .tooltipLang("Shape Driver")
            .register();

    public static final MachineEntry<MachineDefinition>[] FERMENTER = new SimpleMachineBuilder(REGISTRATE, "fermenter",
            GTRecipeTypes.FERMENTING_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Fermenting Fluids", LV, MV, HV, EV)
            .tooltipLang("Fermentation Hastener", IV, LuV, ZPM)
            .tooltipLang("Respiration Controller")
            .register();

    public static final MachineEntry<MachineDefinition>[] FLUID_HEATER = new SimpleMachineBuilder(REGISTRATE,
            "fluid_heater",
            GTRecipeTypes.FLUID_HEATER_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Heating up your Fluids", LV, MV, HV, EV)
            .tooltipLang("Heat Infuser", IV, LuV, ZPM)
            .tooltipLang("Thermal Imbuer")
            .register();

    public static final MachineEntry<MachineDefinition>[] FLUID_SOLIDIFIER = new SimpleMachineBuilder(REGISTRATE,
            "fluid_solidifier",
            GTRecipeTypes.FLUID_SOLIDFICATION_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Cools Fluids down to form Solids", LV, MV, HV, EV)
            .tooltipLang("Not an Ice Machine", IV, LuV, ZPM)
            .tooltipLang("Fluid Petrificator")
            .register();

    public static final MachineEntry<MachineDefinition>[] FORGE_HAMMER = new SimpleMachineBuilder(REGISTRATE,
            "forge_hammer",
            GTRecipeTypes.FORGE_HAMMER_RECIPES)
            .tooltipLang("Stop, Hammertime!", LV, MV, HV, EV)
            .tooltipLang("Plate Forger", IV, LuV, ZPM)
            .tooltipLang("Impact Modulator")
            .register();

    public static final MachineEntry<MachineDefinition>[] FORMING_PRESS = new SimpleMachineBuilder(REGISTRATE,
            "forming_press",
            GTRecipeTypes.FORMING_PRESS_RECIPES)
            .tooltipLang("Imprinting Images into things", LV, MV, HV, EV)
            .tooltipLang("Object Layerer", IV, LuV, ZPM)
            .tooltipLang("Surface Shifter")
            .register();

    public static final MachineEntry<MachineDefinition>[] LATHE = new SimpleMachineBuilder(REGISTRATE, "lathe",
            GTRecipeTypes.LATHE_RECIPES)
            .recipeLogic(LatheRecipeLogic::new)
            .tooltipLang("Produces Rods more efficiently", LV, MV, HV, EV)
            .tooltipLang("Turn-O-Matic L-5906", IV)
            .tooltipLang("Turn-O-Matic L-5907", LuV)
            .tooltipLang("Turn-O-Matic L-5908", ZPM)
            .tooltipLang("Rotation Grinder")
            .register();

    public static final MachineEntry<MachineDefinition>[] SCANNER = new SimpleMachineBuilder(REGISTRATE, "scanner",
            GTRecipeTypes.SCANNER_RECIPES)
            .tooltipLang("Scans Materials and other things", LV, MV, HV, EV)
            .tooltipLang("Anomaly Detector", IV, LuV, ZPM)
            .tooltipLang("Electron Microscope")
            .register();
    public static final MachineEntry<MachineDefinition>[] MIXER = new SimpleMachineBuilder(REGISTRATE, "mixer",
            GTRecipeTypes.MIXER_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .tooltipLang("Will it Blend?", LV, MV, HV, EV)
            .tooltipLang("Matter Organizer", IV, LuV, ZPM)
            .tooltipLang("Material Homogenizer")
            .register();

    public static final MachineEntry<MachineDefinition>[] ORE_WASHER = new SimpleMachineBuilder(REGISTRATE,
            "ore_washer",
            GTRecipeTypes.ORE_WASHER_RECIPES)
            .tooltipLang("Getting more Byproducts from your Ores", LV, MV, HV, EV)
            .tooltipLang("Repurposed Laundry-Washer I-360", IV)
            .tooltipLang("Repurposed Laundry-Washer I-361", LuV)
            .tooltipLang("Repurposed Laundry-Washer I-362", ZPM)
            .tooltipLang("Miniature Car Wash")
            .register();

    public static final MachineEntry<MachineDefinition>[] PACKER = new SimpleMachineBuilder(REGISTRATE, "packer",
            GTRecipeTypes.PACKER_RECIPES)
            .tooltipLang("Puts things into and Grabs things out of Boxes", LV, MV, HV, EV)
            .tooltipLang("Boxinator", IV, LuV, ZPM)
            .tooltipLang("Amazon Warehouse")
            .register();

    public static final MachineEntry<MachineDefinition>[] POLARIZER = new SimpleMachineBuilder(REGISTRATE, "polarizer",
            GTRecipeTypes.POLARIZER_RECIPES)
            .tooltipLang("Bipolarising your Magnets", LV, MV, HV, EV)
            .tooltipLang("Magnetism Inducer", IV, LuV, ZPM)
            .tooltipLang("Magnetic Field Rearranger")
            .register();

    public static final MachineEntry<MachineDefinition>[] LASER_ENGRAVER = new SimpleMachineBuilder(REGISTRATE,
            "laser_engraver",
            GTRecipeTypes.LASER_ENGRAVER_RECIPES)
            .tankScalingFunction(defaultTankSizeFunction)
            .hasPollutionDebuff(true)
            .tooltipLang("Don't look directly at the Laser", LV, MV, HV, EV)
            .tooltipLang("With the Power of 2.04 MW", IV)
            .tooltipLang("With the Power of 8.16 MW", LuV)
            .tooltipLang("With the Power of 32.64 MW", ZPM)
            .tooltipLang("Exact Photon Cannon")
            .register();

    public static final MachineEntry<MachineDefinition>[] SIFTER = new SimpleMachineBuilder(REGISTRATE, "sifter",
            GTRecipeTypes.SIFTER_RECIPES)
            .tooltipLang("Stay calm and keep sifting", LV, MV, HV, EV)
            .tooltipLang("Sponsored by TFC", IV, LuV, ZPM)
            .tooltipLang("Pulsation Filter")
            .register();

    public static final MachineEntry<MachineDefinition>[] THERMAL_CENTRIFUGE = new SimpleMachineBuilder(REGISTRATE,
            "thermal_centrifuge",
            GTRecipeTypes.THERMAL_CENTRIFUGE_RECIPES)
            .tooltipLang("Separating Ores more precisely", LV, MV, HV, EV)
            .tooltipLang("Blaze Sweatshop T-6350", IV)
            .tooltipLang("Blaze Sweatshop T-6351", LuV)
            .tooltipLang("Blaze Sweatshop T-6352", ZPM)
            .tooltipLang("Fire Cyclone")
            .register();

    public static final MachineEntry<MachineDefinition>[] WIREMILL = new SimpleMachineBuilder(REGISTRATE, "wiremill",
            GTRecipeTypes.WIREMILL_RECIPES)
            .tooltipLang("Produces Wires more efficiently", LV, MV, HV, EV)
            .tooltipLang("Ingot Elongator", IV, LuV, ZPM)
            .tooltipLang("Wire Transfigurator")
            .register();

    public static final MachineEntry<MachineDefinition>[] CIRCUIT_ASSEMBLER = new SimpleMachineBuilder(REGISTRATE,
            "circuit_assembler",
            GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES)
            .tankScalingFunction(hvCappedTankSizeFunction)
            .hasPollutionDebuff(true)
            .tooltipLang("Pick-n-Place all over the place", LV, MV, HV, EV)
            .tooltipLang("Electronics Manufacturer", IV, LuV, ZPM)
            .tooltipLang("Computation Factory")
            .register();

    public static final MachineEntry<MachineDefinition>[] MACERATOR = registerTieredMachines(REGISTRATE, "macerator",
            SimpleTieredMachine::new, (tier, builder) -> builder
                    .lang("%s Macerator %s".formatted(VLVH[tier], VLVT[tier]))
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(GTRecipeTypes.MACERATOR_RECIPES)
                    .tooltipLang(switch (tier) {
                        case LV, MV, HV, EV -> "Shredding your Ores with Byproducts";
                        case IV -> "Blend-O-Matic 9001";
                        case LuV -> "Blend-O-Matic 9002";
                        case ZPM -> "Blend-O-Matic 9003";
                        default -> "Shape Eliminator";
                    })
                    .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/macerator"))
                    .defaultTooltip()
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier] * 64, true))
                    .register(),
            ELECTRIC_TIERS);
    public static final MachineEntry<MachineDefinition>[] GAS_COLLECTOR = new SimpleMachineBuilder(REGISTRATE,
            "gas_collector",
            GTRecipeTypes.GAS_COLLECTOR_RECIPES)
            .tankScalingFunction(largeTankSizeFunction)
            .hasPollutionDebuff(true)
            .tooltipLang("Collects Gas from the air depending on the dimension", LV, MV, HV, EV)
            .tooltipLang("Collects Gas from the atmosphere depending on the dimension", IV, LuV, ZPM)
            .tooltipLang("Collects Gas from the solar system depending on the dimension", UV, UHV, UEV, UIV)
            .tooltipLang("Collects Gas from the universe depending on the dimension", OpV)
            .register();

    public static final MachineEntry<MachineDefinition>[] ROCK_CRUSHER = registerTieredMachines(REGISTRATE,
            "rock_crusher",
            GTMachineInstanceFactories.ROCK_CRUSHER, (tier, builder) -> builder
                    .lang("%s Rock Crusher %s".formatted(VLVH[tier], VLVT[tier]))
                    .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(GTRecipeTypes.ROCK_BREAKER_RECIPES)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/rock_crusher"))
                    .tooltipLang(switch (tier) {
                        case LV, MV, HV, EV -> "Place Water and Lava horizontally adjacent";
                        case IV -> "Cryogenic Magma Solidifier R-8200";
                        case LuV -> "Cryogenic Magma Solidifier R-9200";
                        case ZPM -> "Cryogenic Magma Solidifier R-10200";
                        default -> "Volcanic Formation Chamber";
                    })
                    .defaultTooltip()
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier] * 64, true))
                    .tooltips(explosion())
                    .register(),
            ELECTRIC_TIERS);
    public static final MachineEntry<MachineDefinition>[] AIR_SCRUBBER = registerTieredMachines(REGISTRATE,
            "air_scrubber",
            AirScrubberMachine::new, (tier, builder) -> builder
                    .lang("%s Air Scrubber %s".formatted(VLVH[tier], VLVT[tier]))
                    .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(GTRecipeTypes.AIR_SCRUBBER_RECIPES)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/air_scrubber"))
                    .tooltips(workableTiered(tier, GTValues.V[tier] * 64, defaultTankSizeFunction.applyAsInt(tier), true))
                    .tooltips(explosion())
                    .register(),
            LOW_TIERS);

    //////////////////////////////////////
    // **** Simple Generator ****//
    //////////////////////////////////////
    public static final MachineEntry<MachineDefinition>[] COMBUSTION = registerSimpleGenerator(REGISTRATE, "combustion",
            GTRecipeTypes.COMBUSTION_GENERATOR_FUELS, true, genericGeneratorTankSizeFunction, 0.1f, GTValues.LV,
            GTValues.MV, GTValues.HV);

    public static final MachineEntry<MachineDefinition>[] STEAM_TURBINE = registerSimpleGenerator(REGISTRATE,
            "steam_turbine",
            GTRecipeTypes.STEAM_TURBINE_FUELS, true, steamGeneratorTankSizeFunction, 0.0f, GTValues.LV, GTValues.MV, GTValues.HV);

    public static final MachineEntry<MachineDefinition>[] GAS_TURBINE = registerSimpleGenerator(REGISTRATE,
            "gas_turbine",
            GTRecipeTypes.GAS_TURBINE_FUELS, true, genericGeneratorTankSizeFunction, 0.1f, GTValues.LV, GTValues.MV, GTValues.HV);

    //////////////////////////////////////
    // ******** Electric ********//
    //////////////////////////////////////
    public static final MachineEntry<MachineDefinition>[] TRANSFORMER = registerTransformerMachines(REGISTRATE, "", 1);
    public static final MachineEntry<MachineDefinition>[] HI_AMP_TRANSFORMER_2A = registerTransformerMachines(
            REGISTRATE,
            "Hi-Amp (2x)", 2);
    public static final MachineEntry<MachineDefinition>[] HI_AMP_TRANSFORMER_4A = registerTransformerMachines(
            REGISTRATE,
            "Hi-Amp (4x)", 4);
    public static final MachineEntry<MachineDefinition>[] POWER_TRANSFORMER = registerTransformerMachines(REGISTRATE,
            "Power", 16);

    public static final MachineEntry<MachineDefinition>[] ENERGY_CONVERTER_1A = registerConverter(REGISTRATE, 1);
    public static final MachineEntry<MachineDefinition>[] ENERGY_CONVERTER_4A = registerConverter(REGISTRATE, 4);
    public static final MachineEntry<MachineDefinition>[] ENERGY_CONVERTER_8A = registerConverter(REGISTRATE, 8);
    public static final MachineEntry<MachineDefinition>[] ENERGY_CONVERTER_16A = registerConverter(REGISTRATE, 16);

    public static final MachineEntry<MachineDefinition> LONG_DIST_ITEM_ENDPOINT = REGISTRATE
            .machine("long_distance_item_pipeline_endpoint", LDItemEndpointMachine::new)
            .lang("Long Distance Item Pipeline Endpoint")
            .rotationState(RotationState.ALL)
            .tier(LV)
            .modelProperty(IS_FORMED, false)
            .overlayTieredHullModel("long_distance_item_pipeline_endpoint")
            .tooltip(t -> {
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.0"));
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.1"));
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.2"));

                t.conditionalTooltip(s -> ConfigHolder.INSTANCE.machines.ldItemPipeMinDistance > 0,
                        s -> Component.translatable("machine.gtceu.long_distance_pipe.tooltip.min_length",
                                ConfigHolder.INSTANCE.machines.ldItemPipeMinDistance));
            })
            .register();

    public static final MachineEntry<MachineDefinition> LONG_DIST_FLUID_ENDPOINT = REGISTRATE
            .machine("long_distance_fluid_pipeline_endpoint", LDFluidEndpointMachine::new)
            .lang("Long Distance Fluid Pipeline Endpoint")
            .rotationState(RotationState.ALL)
            .tier(LV)
            .modelProperty(IS_FORMED, false)
            .overlayTieredHullModel("long_distance_fluid_pipeline_endpoint")
            .tooltip(t -> {
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.0"));
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.1"));
                t.tooltips(Text.lang("machine.gtceu.long_distance_pipe.tooltip.2"));
                t.conditionalTooltip(s -> ConfigHolder.INSTANCE.machines.ldFluidPipeMinDistance > 0,
                        s -> Component.translatable("machine.gtceu.long_distance_pipe.tooltip.min_length",
                                ConfigHolder.INSTANCE.machines.ldFluidPipeMinDistance));
            })
            .register();

    public static final MachineEntry<MachineDefinition>[] BATTERY_BUFFER_4 = registerBatteryBuffer(REGISTRATE, 4);

    public static final MachineEntry<MachineDefinition>[] BATTERY_BUFFER_8 = registerBatteryBuffer(REGISTRATE, 8);

    public static final MachineEntry<MachineDefinition>[] BATTERY_BUFFER_16 = registerBatteryBuffer(REGISTRATE, 16);

    public static final MachineEntry<MachineDefinition>[] CHARGER_4 = registerCharger(REGISTRATE, 4);

    public static final MachineEntry<MachineDefinition>[] WIRELESS_CHARGER = registerTieredMachines(REGISTRATE,
            "wireless_charger", WirelessChargerMachine::new,
            (tier, builder) -> builder
                    .lang("%s Wireless Charger".formatted(VN[tier]))
                    .tooltip(t -> {
                        t.tooltip(Text.lang("machine.gtceu.wireless_charger.tooltip"));
                        t.tooltip(Text.lang("machine.gtceu.wireless_charger.tooltip.range.standard",
                                GTCommonComponents.formattedNumber(WirelessChargerMachine.getRange(tier, false))));
                        t.tooltip(Text.lang("machine.gtceu.wireless_charger.tooltip.range.turbo",
                                GTCommonComponents.formattedNumber(WirelessChargerMachine.getRange(tier, false))));
                        t.tooltip(Text.lang("machine.gtceu.wireless_charger.tooltip.toggle"));
                        t.tooltip(GTCommonComponents.Tooltips.voltage(IO.IN, tier));
                        t.tooltip(GTCommonComponents.Tooltips.energyCapacity(V[tier] * 64L));
                    })
                    .overlayTieredHullModel(GTCEu.id("block/machine/wireless_charger"))
                    .register(),
            GTMachineUtils.ELECTRIC_TIERS);

    public static final MachineEntry<MachineDefinition>[] PUMP = registerTieredMachines(REGISTRATE, "pump",
            PumpMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.ALL)
                    .tieredHullModel(GTCEu.id("block/machine/template/pump_machine"))
                    .lang("%s Pump %s".formatted(VLVH[tier], VLVT[tier]))
                    .tooltips(Component.translatable("machine.gtceu.pump.tooltip"),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64),
                            GTCommonComponents.Tooltips.fluidStorageCapacity(16L * FluidType.BUCKET_VOLUME * Math.max(1, tier)),
                            Component.translatable("machine.gtceu.miner.working_area",
                                    PumpMachine.getMaxPumpRadius(tier) * 2,
                                    PumpMachine.getMaxPumpRadius(tier) * 2))
                    .register(),
            LV, MV, HV, EV);

    public static final MachineEntry<MachineDefinition>[] FISHER = registerTieredMachines(REGISTRATE, "fisher",
            FisherMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.ALL)
                    .model(createFisherModel())
                    .lang("%s Fisher %s".formatted(VLVH[tier], VLVT[tier]))
                    .tooltips(Component.translatable("machine.gtceu.fisher.tooltip"),
                            Component.translatable("machine.gtceu.fisher.speed", FisherMachine.calcMaxProgress(tier)),
                            Component.translatable("machine.gtceu.fisher.requirement", FisherMachine.WATER_CHECK_SIZE,
                                    FisherMachine.WATER_CHECK_SIZE),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64))
                    .register(),
            LV, MV, HV, EV, IV, LuV);

    public static final MachineEntry<MachineDefinition>[] BLOCK_BREAKER = registerTieredMachines(REGISTRATE,
            "block_breaker",
            BlockBreakerMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.NON_Y_AXIS)
                    .workableTieredHullModel(GTCEu.id("block/machines/block_breaker"))
                    .lang("%s Block Breaker %s".formatted(VLVH[tier], VLVT[tier]))
                    .tooltips(Component.translatable("machine.gtceu.block_breaker.tooltip"),
                            Component.translatable("machine.gtceu.block_breaker.speed_bonus",
                                    (int) (BlockBreakerMachine.getEfficiencyMultiplier(tier) * 100)),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64))
                    .register(),
            LV, MV, HV, EV);

    public static final MachineEntry<MachineDefinition>[] MINER = registerTieredMachines(REGISTRATE, "miner",
            (holder, tier) -> new MinerMachine(holder, tier, ConfigHolder.INSTANCE.machines.minerSpeed / (tier * 2),
                    tier * 8, tier),
            (tier, builder) -> builder
                    .rotationState(RotationState.NON_Y_AXIS)
                    .lang("%s Miner %s".formatted(VLVH[tier], VLVT[tier]))
                    .recipeType(DUMMY_RECIPES)
                    .workableTieredHullModel(GTCEu.id("block/machines/miner"))
                    .tooltip(t -> {
                        int maxArea = IMiner.getWorkingArea(tier * 8);
                        long energyPerTick = GTValues.V[tier - 1];
                        int tickSpeed = ConfigHolder.INSTANCE.machines.minerSpeed / (tier * 2);
                        t.tooltip(Component.translatable("machine.gtceu.miner.tooltip", maxArea, maxArea));
                        t.tooltip(Component.translatable("common.gtceu.tooltip.uses_per_tick", energyPerTick)
                                .append(GTCommonComponents.COMMA_SPACE.copy().withStyle(ChatFormatting.GRAY))
                                .append(Component.translatable("machine.gtceu.miner.per_block", tickSpeed / 20)));
                        t.tooltip(GTCommonComponents.Tooltips.voltage(IO.IN, tier));
                        t.tooltip(GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64L));

                        t.tooltip(Component.translatable("machine.gtceu.miner.working_area_max", maxArea, maxArea));
                    })
                    .register(),
            LV, MV, HV);

    public static final MachineEntry<MachineDefinition>[] WORLD_ACCELERATOR = registerTieredMachines(REGISTRATE,
            "world_accelerator",
            WorldAcceleratorMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.NONE)
                    .lang("%s World Accelerator %s".formatted(VLVH[tier], VLVT[tier]))
                    .recipeType(DUMMY_RECIPES)
                    .modelProperty(GTMachineModelProperties.IS_RANDOM_TICK_MODE, true)
                    .modelProperty(GTMachineModelProperties.IS_WORKING_ENABLED, true)
                    .modelProperty(GTMachineModelProperties.IS_ACTIVE, false)
                    .model(createWorldAcceleratorModel(GTCEu.id("block/machines/world_accelerator_te"),
                            GTCEu.id("block/machines/world_accelerator")))
                    .tooltip(t -> {
                        int randTickWorkingArea = 3 + (tier - 1) * 2;
                        t.tooltip(Component.translatable("machine.gtceu.world_accelerator.description"));

                        t.tooltip(GTCommonComponents.Tooltips.voltage(IO.IN, tier));
                        t.tooltip(GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64));

                        t.tooltip(Component.translatable("machine.gtceu.world_accelerator.working_area"));
                        t.tooltip(Component.translatable("machine.gtceu.world_accelerator.working_area_tile"));
                        t.tooltip(Component.translatable("machine.gtceu.world_accelerator.working_area_random",
                                randTickWorkingArea, randTickWorkingArea));
                    })
                    .register(),
            LV, MV, HV, EV, IV, LuV, ZPM, UV);

    public static final MachineEntry<MachineDefinition>[] ITEM_COLLECTOR = registerTieredMachines(REGISTRATE,
            "item_collector",
            ItemCollectorMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.NONE)
                    .lang("%s Item Collector %s".formatted(VLVH[tier], VLVT[tier]))
                    .recipeType(DUMMY_RECIPES)
                    .modelProperty(GTMachineModelProperties.IS_ACTIVE, false)
                    .modelProperty(GTMachineModelProperties.IS_WORKING_ENABLED, false)
                    .model(createItemCollectorModel(GTCEu.id("block/machines/item_collector")))
                    .tooltips(
                            Component.translatable("machine.gtceu.item_collector.tooltip"),
                            Component.translatable("machine.gtceu.item_collector.gui.collect_range",
                                    2 * IntMath.pow(2, tier + 2) + 1, 2 * IntMath.pow(2, tier + 2) + 1),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.energyCapacity(GTValues.V[tier] * 64))
                    .register(),
            LV, MV, HV, EV);

    //////////////////////////////////////
    // ********* Storage *********//
    //////////////////////////////////////

    public static final MachineEntry<MachineDefinition>[] BUFFER = registerTieredMachines(REGISTRATE, "buffer",
            BufferMachine::new,
            (tier, builder) -> builder
                    .lang("%s Buffer %s".formatted(VLVH[tier], VLVT[tier]))
                    .rotationState(RotationState.NONE)
                    .model(createSingleOverlayTieredHullMachineModel(GTCEu.id("block/overlay/machine/overlay_buffer"),
                            GTCEu.id("block/overlay/machine/overlay_buffer_emissive")))
                    .tooltips(
                            Component.translatable("machine.gtceu.buffer.tooltip"),
                            GTCommonComponents.Tooltips.itemSlots(BufferMachine.getInventorySize(tier)),
                            GTCommonComponents.Tooltips.fluidStorageCapacity(BufferMachine.TANK_SIZE,
                                    BufferMachine.getTankSize(tier)))
                    .register(),
            LV, MV, HV);

    public static final BiConsumer<ItemStack, List<Component>> CREATIVE_TOOLTIPS = (stack, list) -> list.add(
            Component.translatable("gui.gtceu.machine.creative_tooltip.1")
                    .append(Component.translatable("gui.gtceu.machine.creative_tooltip.2")
                            .withStyle(TooltipHelper.RAINBOW_HSL_SLOW))
                    .append(Component.translatable("gui.gtceu.machine.creative_tooltip.3")));

    public static final MachineEntry<MachineDefinition> CREATIVE_ENERGY = REGISTRATE
            .machine("creative_energy", CreativeEnergyContainerMachine::new)
            .rotationState(RotationState.NONE)
            .model(createSingleOverlayTieredHullMachineModel(GTModels.BLANK_TEXTURE,
                    GTCEu.id("block/overlay/machine/overlay_energy_emitter")))
            .tooltips(GTCommonComponents.CREATIVE_NEEDED)
            .tier(MAX)
            .register();

    public static final MachineEntry<MachineDefinition> CREATIVE_COMPUTATION_PROVIDER = REGISTRATE
            .machine("creative_computation_provider", CreativeComputationProviderMachine::new)
            .rotationState(RotationState.NONE)
            .model(createSingleOverlayTieredHullMachineModel(
                    GTCEu.id("block/overlay/machine/overlay_data_hatch_optical"),
                    GTCEu.id("block/overlay/machine/overlay_data_hatch_optical_emissive")))
            .tooltips(GTCommonComponents.CREATIVE_NEEDED)
            .tier(MAX)
            .register();

    public static final MachineEntry<MachineDefinition> CREATIVE_FLUID = REGISTRATE
            .machine("creative_tank", CreativeTankMachine::new)
            .rotationState(RotationState.ALL)
            .allowExtendedFacing(true)
            .tooltip(t -> t.tooltip(GTCommonComponents.CREATIVE_NEEDED))
            .model(createBasicMachineModel(GTCEu.id("block/machine/template/quantum/creative_container"))
                    .andThen(b -> b.addDynamicRenderer(DynamicRenderHelper::createQuantumTankRender)))
            .hasBER(true)
            .register();

    public static final MachineEntry<MachineDefinition> CREATIVE_ITEM = REGISTRATE
            .machine("creative_chest", CreativeChestMachine::new)
            .rotationState(RotationState.ALL)
            .allowExtendedFacing(true)
            .tooltip(t -> t.tooltip(GTCommonComponents.CREATIVE_NEEDED))
            .model(createBasicMachineModel(GTCEu.id("block/machine/template/quantum/creative_container"))
                    .andThen(b -> b.addDynamicRenderer(DynamicRenderHelper::createQuantumChestRender)))
            .hasBER(true)
            .register();

    public static final MachineEntry<MachineDefinition>[] SUPER_CHEST = registerQuantumChests(REGISTRATE, "super_chest",
            LOW_TIERS);
    public static final MachineEntry<MachineDefinition>[] QUANTUM_CHEST = registerQuantumChests(REGISTRATE,
            "quantum_chest",
            HIGH_TIERS);

    public static final MachineEntry<MachineDefinition>[] SUPER_TANK = registerQuantumTanks(REGISTRATE, "super_tank",
            LOW_TIERS);
    public static final MachineEntry<MachineDefinition>[] QUANTUM_TANK = registerQuantumTanks(REGISTRATE,
            "quantum_tank", HIGH_TIERS);

    public static final MachineEntry<MachineDefinition> WOODEN_CRATE = registerCrate(REGISTRATE, GTMaterials.Wood, true,
            27,
            9, "Wooden Crate");
    public static final MachineEntry<MachineDefinition> BRONZE_CRATE = registerCrate(REGISTRATE, GTMaterials.Bronze, 54,
            9, "Bronze Crate");
    public static final MachineEntry<MachineDefinition> STEEL_CRATE = registerCrate(REGISTRATE, GTMaterials.Steel, 72,
            9, "Steel Crate");
    public static final MachineEntry<MachineDefinition> ALUMINIUM_CRATE = registerCrate(REGISTRATE,
            GTMaterials.Aluminium, 90, 10,
            "Aluminium Crate");
    public static final MachineEntry<MachineDefinition> STAINLESS_STEEL_CRATE = registerCrate(REGISTRATE,
            GTMaterials.StainlessSteel, 108,
            12,
            "Stainless Steel Crate");
    public static final MachineEntry<MachineDefinition> TITANIUM_CRATE = registerCrate(REGISTRATE, GTMaterials.Titanium,
            126, 14,
            "Titanium Crate");
    public static final MachineEntry<MachineDefinition> TUNGSTENSTEEL_CRATE = registerCrate(REGISTRATE,
            GTMaterials.TungstenSteel, 144, 16,
            "Tungstensteel Crate");

    public static final MachineEntry<MachineDefinition> WOODEN_DRUM = registerDrum(REGISTRATE, GTMaterials.Wood, true,
            (16 * FluidType.BUCKET_VOLUME),
            "Wooden Barrel");
    public static final MachineEntry<MachineDefinition> BRONZE_DRUM = registerDrum(REGISTRATE, GTMaterials.Bronze,
            (32 * FluidType.BUCKET_VOLUME),
            "Bronze Drum");
    public static final MachineEntry<MachineDefinition> STEEL_DRUM = registerDrum(REGISTRATE, GTMaterials.Steel,
            (64 * FluidType.BUCKET_VOLUME),
            "Steel Drum");
    public static final MachineEntry<MachineDefinition> ALUMINIUM_DRUM = registerDrum(REGISTRATE, GTMaterials.Aluminium,
            (128 * FluidType.BUCKET_VOLUME), "Aluminium Drum");
    public static final MachineEntry<MachineDefinition> STAINLESS_STEEL_DRUM = registerDrum(REGISTRATE,
            GTMaterials.StainlessSteel,
            (256 * FluidType.BUCKET_VOLUME), "Stainless Steel Drum");
    public static final MachineEntry<MachineDefinition> GOLD_DRUM = registerDrum(REGISTRATE, GTMaterials.Gold,
            (32 * FluidType.BUCKET_VOLUME),
            "Gold Drum");
    public static final MachineEntry<MachineDefinition> TITANIUM_DRUM = registerDrum(REGISTRATE, GTMaterials.Titanium,
            (512 * FluidType.BUCKET_VOLUME), "Titanium Drum");
    public static final MachineEntry<MachineDefinition> TUNGSTENSTEEL_DRUM = registerDrum(REGISTRATE,
            GTMaterials.TungstenSteel,
            (1024 * FluidType.BUCKET_VOLUME), "Tungstensteel Drum");

    //////////////////////////////////////
    // ********** Part **********//
    //////////////////////////////////////
    public static final MachineEntry<MachineDefinition>[] ITEM_IMPORT_BUS = registerTieredMachines(REGISTRATE,
            "input_bus",
            (holder, tier) -> new ItemBusPartMachine(holder, tier, IN),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " Input Bus")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.IMPORT_ITEMS)
                    .modelProperty(IS_FORMED, false)
                    .colorOverlayTieredHullModel(OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive")
                    .tooltips(Component.translatable("machine.gtceu.item_bus.import.tooltip"),
                            GTCommonComponents.Tooltips.itemSlots((1 + Math.min(9, tier)) * (1 + Math.min(9, tier))))
                    .allowCoverOnFront(true)
                    .register(),
            ALL_TIERS);

    public static final MachineEntry<MachineDefinition>[] ITEM_EXPORT_BUS = registerTieredMachines(REGISTRATE,
            "output_bus",
            (holder, tier) -> new ItemBusPartMachine(holder, tier, OUT),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " Output Bus")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.EXPORT_ITEMS)
                    .modelProperty(IS_FORMED, false)
                    .colorOverlayTieredHullModel(OVERLAY_ITEM_HATCH_OUTPUT, "overlay_pipe", "overlay_pipe_out_emissive")
                    .tooltips(Component.translatable("machine.gtceu.item_bus.export.tooltip"),
                            GTCommonComponents.Tooltips.itemSlots((1 + Math.min(9, tier)) * (1 + Math.min(9, tier))))
                    .allowCoverOnFront(true)
                    .register(),
            ALL_TIERS);

    public static final MachineEntry<MachineDefinition>[] FLUID_IMPORT_HATCH = registerFluidHatches(REGISTRATE,
            "input_hatch", "Input Hatch", "fluid_hatch.import",
            IN, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1,
            ALL_TIERS, PartAbility.IMPORT_FLUIDS,
            PartAbility.IMPORT_FLUIDS_1X);

    public static final MachineEntry<MachineDefinition>[] FLUID_IMPORT_HATCH_4X = registerFluidHatches(REGISTRATE,
            "input_hatch_4x", "Quadruple Input Hatch", "fluid_hatch.import",
            IN, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_4X, 4,
            MULTI_HATCH_TIERS, PartAbility.IMPORT_FLUIDS,
            PartAbility.IMPORT_FLUIDS_4X);

    public static final MachineEntry<MachineDefinition>[] FLUID_IMPORT_HATCH_9X = registerFluidHatches(REGISTRATE,
            "input_hatch_9x", "Nonuple Input Hatch", "fluid_hatch.import",
            IN, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_9X, 9,
            MULTI_HATCH_TIERS, PartAbility.IMPORT_FLUIDS,
            PartAbility.IMPORT_FLUIDS_9X);

    public static final MachineEntry<MachineDefinition>[] FLUID_EXPORT_HATCH = registerFluidHatches(REGISTRATE,
            "output_hatch", "Output Hatch", "fluid_hatch.export",
            OUT, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1,
            ALL_TIERS, PartAbility.EXPORT_FLUIDS,
            PartAbility.EXPORT_FLUIDS_1X);

    public static final MachineEntry<MachineDefinition>[] FLUID_EXPORT_HATCH_4X = registerFluidHatches(REGISTRATE,
            "output_hatch_4x", "Quadruple Output Hatch", "fluid_hatch.export",
            OUT, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_4X, 4,
            MULTI_HATCH_TIERS, PartAbility.EXPORT_FLUIDS,
            PartAbility.EXPORT_FLUIDS_4X);

    public static final MachineEntry<MachineDefinition>[] FLUID_EXPORT_HATCH_9X = registerFluidHatches(REGISTRATE,
            "output_hatch_9x", "Nonuple Output Hatch", "fluid_hatch.export",
            OUT, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_9X, 9,
            MULTI_HATCH_TIERS, PartAbility.EXPORT_FLUIDS,
            PartAbility.EXPORT_FLUIDS_9X);

    public static final MachineEntry<MachineDefinition>[] ENERGY_INPUT_HATCH = registerTieredMachines(REGISTRATE,
            "energy_input_hatch",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, IN, 2),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " Energy Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.INPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.energy_hatch.input.tooltip"),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.amperage(IN, 2),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 2)))
                    .overlayTieredHullModel("energy_input_hatch")
                    .register(),
            ALL_TIERS);

    public static final MachineEntry<MachineDefinition>[] ENERGY_OUTPUT_HATCH = registerTieredMachines(REGISTRATE,
            "energy_output_hatch",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, OUT, 2),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " Dynamo Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.OUTPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(
                            Component.translatable("machine.gtceu.energy_hatch.output.tooltip"),
                            GTCommonComponents.Tooltips.voltage(OUT, tier),
                            GTCommonComponents.Tooltips.amperage(OUT, 2),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 2)))
                    .overlayTieredHullModel("energy_output_hatch")
                    .register(),
            ALL_TIERS);

    public static final MachineEntry<MachineDefinition>[] ENERGY_INPUT_HATCH_4A = registerTieredMachines(REGISTRATE,
            "energy_input_hatch_4a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, IN, 4),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 4A Energy Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.INPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.energy_hatch.input_hi_amp.tooltip"),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.amperage(IO.IN, 4),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 4)))
                    .overlayTieredHullModel("energy_input_hatch_4a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] ENERGY_OUTPUT_HATCH_4A = registerTieredMachines(REGISTRATE,
            "energy_output_hatch_4a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, OUT, 4),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 4A Dynamo Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.OUTPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.energy_hatch.output_hi_amp.tooltip"),
                            GTCommonComponents.Tooltips.voltage(OUT, tier),
                            GTCommonComponents.Tooltips.amperage(OUT, 4),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 4)))
                    .overlayTieredHullModel("energy_output_hatch_4a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] ENERGY_INPUT_HATCH_16A = registerTieredMachines(REGISTRATE,
            "energy_input_hatch_16a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, IN, 16),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 16A Energy Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.INPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.energy_hatch.input_hi_amp.tooltip"),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.amperage(IN, 16),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 16)))
                    .overlayTieredHullModel("energy_input_hatch_16a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] ENERGY_OUTPUT_HATCH_16A = registerTieredMachines(REGISTRATE,
            "energy_output_hatch_16a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, OUT, 16),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 16A Dynamo Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.OUTPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.energy_hatch.output_hi_amp.tooltip"),
                            GTCommonComponents.Tooltips.voltage(OUT, tier),
                            GTCommonComponents.Tooltips.amperage(OUT, 16),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 16)))
                    .overlayTieredHullModel("energy_output_hatch_16a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] SUBSTATION_ENERGY_INPUT_HATCH = registerTieredMachines(
            REGISTRATE,
            "substation_input_hatch_64a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, IN, 64),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 64A Substation Energy Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.SUBSTATION_INPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.substation_hatch.input.tooltip"),
                            GTCommonComponents.Tooltips.voltage(IO.IN, tier),
                            GTCommonComponents.Tooltips.amperage(IO.IN, 64),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 64)))
                    .overlayTieredHullModel("energy_input_hatch_64a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] SUBSTATION_ENERGY_OUTPUT_HATCH = registerTieredMachines(
            REGISTRATE,
            "substation_output_hatch_64a",
            (holder, tier) -> new EnergyHatchPartMachine(holder, tier, OUT, 64),
            (tier, builder) -> builder
                    .lang(VNF[tier] + " 64A Substation Dynamo Hatch")
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.SUBSTATION_OUTPUT_ENERGY)
                    .modelProperty(IS_FORMED, false)
                    .tooltips(Component.translatable("machine.gtceu.substation_hatch.output.tooltip"),
                            GTCommonComponents.Tooltips.voltage(OUT, tier),
                            GTCommonComponents.Tooltips.amperage(OUT, 64),
                            GTCommonComponents.Tooltips.energyCapacity(EnergyHatchPartMachine.getHatchEnergyCapacity(tier, 64)))
                    .overlayTieredHullModel("energy_output_hatch_64a")
                    .register(),
            GTValues.tiersBetween(EV, GTCEuAPI.isHighTier() ? MAX : UHV));

    public static final MachineEntry<MachineDefinition>[] MUFFLER_HATCH = registerTieredMachines(REGISTRATE,
            "muffler_hatch",
            MufflerPartMachine::new,
            (tier, builder) -> builder
                    .lang("Muffler Hatch " + VNF[tier])
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.MUFFLER)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("muffler_hatch")
                    .tooltips(LangUtil.getFromMultiLang("machine.gtceu.muffler_hatch.tooltip", 0),
                            Component.translatable("gui.gtceu.machine.muffler.recovery_chance", Math.max(1, tier * 10)),
                            LangUtil.getFromMultiLang("machine.gtceu.muffler_hatch.tooltip", 1)
                                    .withStyle(ChatFormatting.DARK_RED))
                    .register(),
            ELECTRIC_TIERS);

    public static final MachineEntry<MachineDefinition> STEAM_IMPORT_BUS = REGISTRATE
            .machine("steam_input_bus", holder -> new SteamItemBusPartMachine(holder, IN))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.STEAM_IMPORT_ITEMS)
            .modelProperty(IS_FORMED, false)
            .colorOverlaySteamHullModel(OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive")
            .themeId(GTGuiTheme.BRONZE.getId())
            .lang("Steam Input Bus")
            .tooltips(Component.translatable("machine.gtceu.item_bus.import.tooltip"),
                    Component.translatable("machine.gtceu.steam_bus.tooltip"),
                    GTCommonComponents.Tooltips.itemSlots(4))
            .allowCoverOnFront(true)
            .register();

    public static final MachineEntry<MachineDefinition> STEAM_EXPORT_BUS = REGISTRATE
            .machine("steam_output_bus", holder -> new SteamItemBusPartMachine(holder, OUT))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.STEAM_EXPORT_ITEMS)
            .modelProperty(IS_FORMED, false)
            .colorOverlaySteamHullModel(OVERLAY_ITEM_HATCH_OUTPUT, "overlay_pipe", "overlay_pipe_out_emissive")
            .themeId(GTGuiTheme.BRONZE.getId())
            .lang("Steam Output Bus")
            .tooltips(Component.translatable("machine.gtceu.item_bus.export.tooltip"),
                    Component.translatable("machine.gtceu.steam_bus.tooltip"),
                    GTCommonComponents.Tooltips.itemSlots(4))
            .allowCoverOnFront(true)
            .register();

    public static final MachineEntry<MachineDefinition> STEAM_HATCH = REGISTRATE
            .machine("steam_input_hatch", SteamHatchPartMachine::new)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.STEAM)
            .modelProperty(IS_FORMED, false)
            .overlaySteamHullModel("steam_hatch")
            .themeId(GTGuiTheme.BRONZE.getId())
            .tooltips(GTCommonComponents.Tooltips.fluidStorageCapacity(SteamHatchPartMachine.INITIAL_TANK_CAPACITY),
                    Component.translatable("machine.gtceu.steam.steam_hatch.tooltip"))
            .allowCoverOnFront(true)
            .register();

    public static final MachineEntry<MachineDefinition> COKE_OVEN_HATCH = REGISTRATE
            .machine("coke_oven_hatch", CokeOvenHatch::new)
            .rotationState(RotationState.ALL)
            .modelProperty(IS_FORMED, false)
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .simpleModel(GTCEu.id("block/machine/part/coke_oven_hatch"))
            .themeId(GTGuiTheme.PRIMITIVE.getId())
            .tooltipLang("Allows automation access for the Coke Oven.")
            .defaultTooltip()
            .register();

    public static final MachineEntry<MachineDefinition> PUMP_HATCH = REGISTRATE
            .machine("pump_hatch", PumpHatchPartMachine::new)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.PUMP_FLUID_HATCH)
            .modelProperty(IS_FORMED, false)
            .model(createBasicReplaceableTextureMachineModel(GTCEu.id("block/machine/part/pump_hatch"))
                    .andThen(builder -> {
                        // UV lock the model so the plank texture doesn't rotate weirdly
                        builder.replaceForAllStates((state, models) -> {
                            for (int i = 0; i < models.length; i++) {
                                models[i] = ConfiguredModel.builder()
                                        .modelFile(models[i].model).uvLock(true)
                                        .buildLast();
                            }
                            return models;
                        });
                    }))
            .themeId(GTGuiTheme.PRIMITIVE.getId())
            .tooltipLang("Primitive Fluid Output for Water Pump")
            .defaultTooltip()
            .register();

    public static final MachineEntry<MachineDefinition> MAINTENANCE_HATCH = REGISTRATE
            .machine("maintenance_hatch", (blockEntity) -> new MaintenanceHatchPartMachine(blockEntity, false))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .modelProperty(IS_FORMED, false)
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .modelProperty(GTMachineModelProperties.IS_TAPED, false)
            .model(createMaintenanceModel(GTCEu.id("block/machine/part/maintenance_hatch")))
            .tier(LV)
            .register();

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_MAINTENANCE_HATCH = REGISTRATE
            .machine("configurable_maintenance_hatch",
                    (blockEntity) -> new MaintenanceHatchPartMachine(blockEntity, true))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .modelProperty(IS_FORMED, false)
            .modelProperty(GTMachineModelProperties.IS_TAPED, false)
            .model(createMaintenanceModel(GTCEu.id("block/machine/part/configurable_maintenance_hatch")))
            .tier(HV)
            .register();

    public static final MachineEntry<MachineDefinition> CLEANING_MAINTENANCE_HATCH = REGISTRATE
            .machine("cleaning_maintenance_hatch",
                    holder -> new CleaningMaintenanceHatchPartMachine(holder, CleanroomType.CLEANROOM))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .modelProperty(IS_FORMED, false)
            .tooltips(Component.translatable("machine.gtceu.maintenance_hatch_cleanroom_auto.tooltip.0"),
                    Component.translatable("machine.gtceu.maintenance_hatch_cleanroom_auto.tooltip.1"),
                    Component.literal("  ").append(Component
                            .translatable(CleanroomType.CLEANROOM.getTranslationKey()).withStyle(ChatFormatting.GREEN)),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel(GTCEu.id("block/machine/part/cleaning_maintenance_hatch"))
            .tier(HV)
            .register();

    public static final MachineEntry<MachineDefinition> AUTO_MAINTENANCE_HATCH = REGISTRATE
            .machine("auto_maintenance_hatch", AutoMaintenanceHatchPartMachine::new)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .modelProperty(IS_FORMED, false)
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel(GTCEu.id("block/machine/part/auto_maintenance_hatch"))
            .tier(HV)
            .register();

    public static final MachineEntry<MachineDefinition>[] ITEM_PASSTHROUGH_HATCH = registerTieredMachines(REGISTRATE,
            "item_passthrough_hatch",
            (holder, tier) -> new ItemBusPartMachine(holder, tier, IO.BOTH),
            (tier, builder) -> builder
                    .lang("%s Item Passthrough Hatch".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.PASSTHROUGH_HATCH)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("item_passthrough_hatch")
                    .tooltips(
                            GTCommonComponents.Tooltips.itemSlots((1 + Math.min(9, tier)) * (1 + Math.min(9, tier))))
                    .register(),
            ELECTRIC_TIERS);

    public static final MachineEntry<MachineDefinition>[] FLUID_PASSTHROUGH_HATCH = registerTieredMachines(REGISTRATE,
            "fluid_passthrough_hatch",
            (holder, tier) -> new FluidHatchPartMachine(holder, tier, IO.BOTH,
                    FluidHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1),
            (tier, builder) -> builder
                    .lang("%s Fluid Passthrough Hatch".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.PASSTHROUGH_HATCH)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("fluid_passthrough_hatch")
                    .tooltips(
                            GTCommonComponents.Tooltips.fluidStorageCapacity(
                                    FluidHatchPartMachine.getTankCapacity(8, tier) * (long) FluidType.BUCKET_VOLUME))
                    .register(),
            ELECTRIC_TIERS);

    public static final MachineEntry<MachineDefinition> RESERVOIR_HATCH = REGISTRATE
            .machine("reservoir_hatch", ReservoirHatchPartMachine::new)
            .lang("Reservoir Hatch")
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_FLUIDS)
            .modelProperty(IS_FORMED, false)
            .tooltips(GTCommonComponents.Tooltips.fluidStorageCapacity(ReservoirHatchPartMachine.FLUID_AMOUNT))
            .overlayTieredHullModel("reservoir_hatch")
            .register();

    public static final MachineEntry<MachineDefinition>[] DUAL_IMPORT_HATCH = registerTieredMachines(REGISTRATE,
            "dual_input_hatch",
            (holder, tier) -> new DualHatchPartMachine(holder, tier, IN),
            (tier, builder) -> builder
                    .lang("%s Dual Input Hatch".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(DUAL_INPUT_HATCH_ABILITIES)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("dual_input_hatch")
                    .tooltips(
                            Component.translatable("machine.gtceu.dual_hatch.import.tooltip"),
                            GTCommonComponents.Tooltips.itemSlots((int) Math.pow((tier - 4), 2)),
                            GTCommonComponents.Tooltips.fluidStorageCapacity(
                                    DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY,
                                            tier),
                                    tier - 4))
                    .register(),
            DUAL_HATCH_TIERS);

    public static final MachineEntry<MachineDefinition>[] DUAL_EXPORT_HATCH = registerTieredMachines(REGISTRATE,
            "dual_output_hatch",
            (holder, tier) -> new DualHatchPartMachine(holder, tier, OUT),
            (tier, builder) -> builder
                    .lang("%s Dual Output Hatch".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(DUAL_OUTPUT_HATCH_ABILITIES)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("dual_output_hatch")
                    .tooltips(
                            Component.translatable("machine.gtceu.dual_hatch.export.tooltip"),
                            GTCommonComponents.Tooltips.itemSlots((int) Math.pow((tier - 4), 2)),
                            GTCommonComponents.Tooltips.fluidStorageCapacity(
                                    DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY,
                                            tier),
                                    tier - 4))
                    .register(),
            DUAL_HATCH_TIERS);

    public static final MachineEntry<MachineDefinition>[] DIODE = registerTieredMachines(REGISTRATE, "diode",
            DiodePartMachine::new,
            (tier, builder) -> builder
                    .lang("%s Diode".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.PASSTHROUGH_HATCH)
                    .modelProperty(IS_FORMED, false)
                    .modelProperty(GTMachineModelProperties.DIODE_AMP_MODE, DiodePartMachine.AmpMode.MODE_1A)
                    .model(createDiodeModel())
                    .tooltips(
                            Component.translatable("machine.gtceu.diode.tooltip_general"),
                            Component.translatable("machine.gtceu.diode.tooltip_starts_at"),
                            GTCommonComponents.Tooltips.voltage(BOTH, tier),
                            GTCommonComponents.Tooltips.amperageUpTo(BOTH, DiodePartMachine.MAX_AMPS))
                    .register(),
            ELECTRIC_TIERS);

    public static final MachineEntry<MachineDefinition>[] ROTOR_HOLDER = registerTieredMachines(REGISTRATE,
            "rotor_holder",
            RotorHolderPartMachine::new,
            (tier, builder) -> builder
                    .lang("%s Rotor Holder".formatted(VNF[tier]))
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.ROTOR_HOLDER)
                    .modelProperty(IS_FORMED, false)
                    .modelProperty(HAS_ROTOR, false)
                    .modelProperty(IS_ROTOR_SPINNING, false)
                    .modelProperty(IS_EMISSIVE_ROTOR, false)
                    .model(createRotorHolderModel())
                    .tooltips(LangUtil.getFromMultiLang("machine.gtceu.rotor_holder.tooltip", 0),
                            LangUtil.getFromMultiLang("machine.gtceu.rotor_holder.tooltip", 1),
                            GTCommonComponents.PART_SHARING_DISABLED)
                    .register(),
            GTValues.tiersBetween(HV, GTCEuAPI.isHighTier() ? OpV : UV));

    public static final MachineEntry<MachineDefinition>[] LASER_INPUT_HATCH_256 = registerLaserHatch(REGISTRATE, IN,
            256,
            PartAbility.INPUT_LASER);
    public static final MachineEntry<MachineDefinition>[] LASER_OUTPUT_HATCH_256 = registerLaserHatch(REGISTRATE, OUT,
            256,
            PartAbility.OUTPUT_LASER);
    public static final MachineEntry<MachineDefinition>[] LASER_INPUT_HATCH_1024 = registerLaserHatch(REGISTRATE, IN,
            1024,
            PartAbility.INPUT_LASER);
    public static final MachineEntry<MachineDefinition>[] LASER_OUTPUT_HATCH_1024 = registerLaserHatch(REGISTRATE, OUT,
            1024,
            PartAbility.OUTPUT_LASER);
    public static final MachineEntry<MachineDefinition>[] LASER_INPUT_HATCH_4096 = registerLaserHatch(REGISTRATE, IN,
            4096,
            PartAbility.INPUT_LASER);
    public static final MachineEntry<MachineDefinition>[] LASER_OUTPUT_HATCH_4096 = registerLaserHatch(REGISTRATE, OUT,
            4096,
            PartAbility.OUTPUT_LASER);
    public static final MachineEntry<MachineDefinition> MONITOR = REGISTRATE.machine("monitor", MonitorPartMachine::new)
            .rotationState(RotationState.ALL)
            .model(createOverlayCasingMachineModel(GTCEu.id("block/casings/solid/machine_casing_frost_proof"),
                    GTCEu.id("block/machine/part/computer_monitor")))
            .tier(MV)
            .register();
    public static final MachineEntry<MachineDefinition> ADVANCED_MONITOR = REGISTRATE
            .machine("advanced_monitor", AdvancedMonitorPartMachine::new)
            .rotationState(RotationState.ALL)
            .model(createOverlayCasingMachineModel(GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                    GTCEu.id("block/machine/part/computer_monitor")))
            .tier(HV)
            .allowExtendedFacing(true)
            .register();

    public static final MachineEntry<MachineDefinition> MUI_TEST = REGISTRATE
            .machine("test_mui", TestMuiMachine::new)
            .rotationState(RotationState.ALL)
            .model(createOverlayCasingMachineModel(GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                    GTCEu.id("block/machine/part/computer_monitor")))
            .register();

    public static final MachineEntry<MachineDefinition> EQUIPMENT_FOUNDRY = REGISTRATE
            .machine("equipment_foundry", EquipmentFoundryMachine::new)
            .rotationState(RotationState.NONE)
            .themeId(GTGuiTheme.EQUIPMENT_FOUNDRY.getId())
            .model(createBasicMachineModel(GTCEu.id("block/machine/equipment_foundry/base")))
            .register();

    public static void init() {
        GTMultiMachines.init();
        GCYMMachines.init();
        GTResearchMachines.init();

        if (GTCEu.Mods.isAE2Loaded()) {
            GTAEMachines.init();
        }

        // Dev-only test machines
        if (GTCEu.isDev()) {
            GTDevMachines.init();
        }
    }

    public static MachineDefinition get(String name) {
        return GTRegistries.MACHINES.get(GTCEu.id(name));
    }
}
