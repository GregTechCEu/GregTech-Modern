package com.gregtechceu.gtceu.common.data.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.MachineBuilder;
import com.gregtechceu.gtceu.client.util.TooltipHelper;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.GTMachineInstanceFactories;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.DataBankMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.HPCAMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.NetworkSwitchMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.ResearchStationMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DataAccessHatchMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ObjectHolderMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.OpticalComputationHatchMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.OpticalDataHatchMachine;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class GTResearchMachines {

    public static final MultiblockMachineDefinition RESEARCH_STATION = REGISTRATE
            .multiblock("research_station", ResearchStationMachine::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTRecipeTypes.RESEARCH_STATION_RECIPES)
            .appearanceBlock(ADVANCED_COMPUTER_CASING)
            .tooltipLang(
                    "More than just a Multiblock Scanner",
                    "Used to scan onto §fData Orbs§r and §fData Modules§r.",
                    "Requires §fComputation§r to work.",
                    "Providing more Computation allows the recipe to run faster.")
            .defaultTooltip()
            .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "VVV", "PPP", "PPP", "PPP", "VVV", "XXX")
                    .slice("XXX", "VAV", "AAA", "AAA", "AAA", "VAV", "XXX")
                    .slice("XXX", "VAV", "XAX", "XSX", "XAX", "VAV", "XXX")
                    .slice("XXX", "XAX", "---", "---", "---", "XAX", "XXX")
                    .slice(" X ", "XAX", "---", "---", "---", "XAX", " X ")
                    .slice(" X ", "XAX", "-A-", "-H-", "-A-", "XAX", " X ")
                    .slice("   ", "XXX", "---", "---", "---", "XXX", "   ")
                    .where('S', controller(definition))
                    .where('X', blocks(COMPUTER_CASING.get()))
                    .where(' ', any())
                    .where('-', air())
                    .where('V', blocks(COMPUTER_HEAT_VENT.get()))
                    .where('A', blocks(ADVANCED_COMPUTER_CASING.get()))
                    .where('P', blocks(COMPUTER_CASING.get())
                            .and(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2, 1))
                            .and(abilities(PartAbility.COMPUTATION_DATA_RECEPTION).setExactLimit(1))
                            .and(autoAbilities(true, false, false)))
                    .where('H', abilities(PartAbility.OBJECT_HOLDER))
                    .build())
            .sidedWorkableCasingModel(GTCEu.id("block/casings/hpca/advanced_computer_casing"),
                    GTCEu.id("block/multiblock/research_station"))
            .register();

    public static final MachineDefinition OBJECT_HOLDER = REGISTRATE.machine("object_holder", ObjectHolderMachine::new)
            .langValue("Object Holder")
            .tier(ZPM)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.OBJECT_HOLDER)
            .modelProperty(IS_FORMED, false)
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableTieredHullMachineModel(GTCEu.id("block/machines/object_holder"))
                    .andThen((ctx, prov, model) -> model.addReplaceableTextures("bottom", "top", "side")))
            .tooltipLang("Advanced Holding Mechanism for Research Station")
            .defaultTooltip()
            .register();

    public static final MultiblockMachineDefinition DATA_BANK = REGISTRATE.multiblock("data_bank", DataBankMachine::new)
            .langValue("Data Bank")
            .rotationState(RotationState.NON_Y_AXIS)
            .appearanceBlock(COMPUTER_CASING)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltipLang(
                    "Your Personal NAS",
                    "Bulk Data Storage. Transfer with Optical Cables.",
                    "Data Banks can be chained together.",
                    "Uses %s per Data/Optical Hatch normally.",
                    "Uses %s per Data/Optical Hatch when chained.")
            .tooltips(Component.translatable("machine.gtceu.data_bank.tooltip.0"),
                    Component.translatable("machine.gtceu.data_bank.tooltip.1"),
                    Component.translatable("machine.gtceu.data_bank.tooltip.2"),
                    Component.translatable("machine.gtceu.data_bank.tooltip.3",
                            GTCommonComponents.euPerTick(DataBankMachine.EUT_PER_HATCH).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.data_bank.tooltip.4",
                            GTCommonComponents.euPerTick(DataBankMachine.EUT_PER_HATCH_CHAINED).withStyle(ChatFormatting.WHITE)))
            .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XDDDX", "XDDDX", "XDDDX")
                    .slice("XDDDX", "XAAAX", "XDDDX")
                    .slice("XCCCX", "XCSCX", "XCCCX")
                    .where('S', controller(definition))
                    .where('X', blocks(COMPUTER_HEAT_VENT.get()))
                    .where('D', blocks(COMPUTER_CASING.get()).setMinGlobalLimited(3)
                            .and(abilities(PartAbility.DATA_ACCESS).setPreviewCount(3))
                            .and(abilities(PartAbility.OPTICAL_DATA_TRANSMISSION).setMinGlobalLimited(1, 1))
                            .and(abilities(PartAbility.OPTICAL_DATA_RECEPTION).setPreviewCount(1)))
                    .where('A', blocks(COMPUTER_CASING.get()))
                    .where('C', blocks(HIGH_POWER_CASING.get()).setMinGlobalLimited(4)
                            .and(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2, 1))
                            .and(autoAbilities(true, false, false)))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/hpca/high_power_casing"),
                    GTCEu.id("block/multiblock/data_bank"))
            .register();

    public static final MultiblockMachineDefinition NETWORK_SWITCH = REGISTRATE
            .multiblock("network_switch", NetworkSwitchMachine::new)
            .langValue("Network Switch")
            .rotationState(RotationState.NON_Y_AXIS)
            .appearanceBlock(COMPUTER_CASING)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltipLang("Ethernet Hub",
                    "Used to route and distribute §fComputation§r.",
                    "Can combine any number of Computation §fReceivers§r into any number of Computation §fTransmitters§r.",
                    "Uses %s per Computation Data Hatch.")
            .tooltips(Component.translatable("machine.gtceu.network_switch.tooltip.0"),
                    Component.translatable("machine.gtceu.network_switch.tooltip.1"),
                    Component.translatable("machine.gtceu.network_switch.tooltip.2"),
                    Component.translatable("machine.gtceu.network_switch.tooltip.3",
                            GTCommonComponents.euPerTick(NetworkSwitchMachine.EUT_PER_HATCH).withStyle(ChatFormatting.WHITE)))
            .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "XXX", "XXX")
                    .slice("XXX", "XAX", "XXX")
                    .slice("XXX", "XSX", "XXX")
                    .where('S', controller(definition))
                    .where('A', blocks(ADVANCED_COMPUTER_CASING.get()))
                    .where('X', blocks(COMPUTER_CASING.get()).setMinGlobalLimited(7)
                            .and(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2, 1))
                            .and(abilities(PartAbility.COMPUTATION_DATA_TRANSMISSION).setMinGlobalLimited(1, 1))
                            .and(abilities(PartAbility.COMPUTATION_DATA_RECEPTION).setMinGlobalLimited(1, 2))
                            .and(autoAbilities(true, false, false)))
                    .build())
            .sidedWorkableCasingModel(GTCEu.id("block/casings/hpca/computer_casing"),
                    GTCEu.id("block/multiblock/network_switch"))
            .register();

    public static final MultiblockMachineDefinition HIGH_PERFORMANCE_COMPUTING_ARRAY = REGISTRATE
            .multiblock("high_performance_computation_array", HPCAMachine::new)
            .langValue("High Performance Computation Array (HPCA)")
            .rotationState(RotationState.NON_Y_AXIS)
            // TODO : Make a controllerAppearanceBlock() so the controller CTM's to the correct casings - Also just a
            // good API addition for packdevs
            .appearanceBlock(COMPUTER_CASING)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltipLang("Just your average Supercomputer.",
                    "Used to generate §fComputation§r (and heat).",
                    "Requires HPCA components to generate §fCWU/t§r (Compute Work Units).")
            .defaultTooltip()
            .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("AA", "CC", "CC", "CC", "AA")
                    .slice("VA", "XV", "XV", "XV", "VA")
                    .slice("VA", "XV", "XV", "XV", "VA")
                    .slice("VA", "XV", "XV", "XV", "VA")
                    .slice("SA", "CC", "CC", "CC", "AA")
                    .where('S', controller(definition))
                    .where('A', blocks(ADVANCED_COMPUTER_CASING.get()))
                    .where('V', blocks(COMPUTER_HEAT_VENT.get()))
                    .where('X', abilities(PartAbility.HPCA_COMPONENT))
                    .where('C', blocks(COMPUTER_CASING.get()).setMinGlobalLimited(5)
                            .and(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2, 1))
                            .and(abilities(PartAbility.IMPORT_FLUIDS).setMaxGlobalLimited(1))
                            .and(abilities(PartAbility.COMPUTATION_DATA_TRANSMISSION).setExactLimit(1))
                            .and(autoAbilities(true, false, false)))
                    .build())
            .sidedWorkableCasingModel(GTCEu.id("block/casings/hpca/computer_casing"),
                    GTCEu.id("block/multiblock/hpca"))
            .register();

    ////////////////////////////////////////////
    // ******** MULTIBLOCK PARTS ********//
    ////////////////////////////////////////////

    public static final MachineDefinition COMPUTATION_HATCH_TRANSMITTER = registerDataHatch(
            "computation_transmitter_hatch", "Computation Data Transmission Hatch",
            ZPM, (holder) -> new OpticalComputationHatchMachine(holder, true),
            "computation_data_hatch", PartAbility.COMPUTATION_DATA_TRANSMISSION)
            .tooltipLang("Transmits §fComputation§r to other multiblocks using §fOptical Cables§r.")
            .defaultTooltip()
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    public static final MachineDefinition COMPUTATION_HATCH_RECEIVER = registerDataHatch(
            "computation_receiver_hatch", "Computation Data Reception Hatch",
            ZPM, (holder) -> new OpticalComputationHatchMachine(holder, false),
            "computation_data_hatch", PartAbility.COMPUTATION_DATA_RECEPTION)
            .tooltipLang("Receives §fComputation§r from other multiblocks using §fOptical Cables§r.")
            .defaultTooltip()
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    public static final MachineDefinition DATA_HATCH_TRANSMITTER = registerDataHatch(
            "data_transmitter_hatch", "Optical Data Transmission Hatch",
            LuV, (holder) -> new OpticalDataHatchMachine(holder, true),
            "optical_data_hatch", PartAbility.OPTICAL_DATA_TRANSMISSION)
            .tooltipLang("Transmits §fResearch Data§r to other multiblocks using §fOptical Cables§r.")
            .defaultTooltip()
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    public static final MachineDefinition DATA_HATCH_RECEIVER = registerDataHatch(
            "data_receiver_hatch", "Optical Data Reception Hatch",
            LuV, (holder) -> new OpticalDataHatchMachine(holder, false),
            "optical_data_hatch", PartAbility.OPTICAL_DATA_RECEPTION)
            .tooltipLang("Receives §fResearch Data§r from other multiblocks using §fOptical Cables§r.")
            .defaultTooltip()
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    public static final MachineDefinition BASIC_DATA_ACCESS_HATCH = REGISTRATE
            .machine("basic_data_access_hatch", (holder) -> new DataAccessHatchMachine(holder, HV, false))
            .langValue("Basic Data Access Hatch")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.DATA_ACCESS)
            .tooltips(Component.translatable("machine.gtceu.data_access_hatch.tooltip.0"),
                    Component.translatable("machine.gtceu.data_access_hatch.tooltip.1",
                            GTCommonComponents.formattedNumber(4).withStyle(ChatFormatting.WHITE)),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel("data_access_hatch")
            .register();

    public static final MachineDefinition DATA_ACCESS_HATCH = REGISTRATE
            .machine("data_access_hatch", (holder) -> new DataAccessHatchMachine(holder, EV, false))
            .langValue("Data Access Hatch")
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.DATA_ACCESS)
            .tooltips(Component.translatable("machine.gtceu.data_access_hatch.tooltip.0"),
                    Component.translatable("machine.gtceu.data_access_hatch.tooltip.1",
                            GTCommonComponents.formattedNumber(9).withStyle(ChatFormatting.WHITE)),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel("data_access_hatch")
            .register();

    public static final MachineDefinition ADVANCED_DATA_ACCESS_HATCH = REGISTRATE
            .machine("advanced_data_access_hatch", (holder) -> new DataAccessHatchMachine(holder, LuV, false))
            .langValue("Advanced Data Access Hatch")
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.DATA_ACCESS)
            .tooltips(Component.translatable("machine.gtceu.data_access_hatch.tooltip.0"),
                    Component.translatable("machine.gtceu.data_access_hatch.tooltip.1",
                            GTCommonComponents.formattedNumber(16).withStyle(ChatFormatting.WHITE)),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel("data_access_hatch")
            .register();

    public static final MachineDefinition CREATIVE_DATA_ACCESS_HATCH = REGISTRATE
            .machine("creative_data_access_hatch", (holder) -> new DataAccessHatchMachine(holder, MAX, true))
            .langValue("Creative Data Access Hatch")
            .tier(MAX)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.DATA_ACCESS)
            .modelProperty(IS_FORMED, false)
            .tooltips(Component.translatable("machine.gtceu.data_access_hatch.tooltip.0"),
                    GTCommonComponents.CREATIVE_NEEDED,
                    GTCommonComponents.PART_SHARING_DISABLED)
            .overlayTieredHullModel("data_access_hatch_creative")
            .register();

    //////////////////////////////////////
    // *********** HPCA ***********//
    //////////////////////////////////////

    public static final Component OVERHEAT_TOOLTIP = Component
            .translatable("machine.gtceu.hpca_component.tooltip.damaged")
            .withStyle(style -> style.withColor(TooltipHelper.BLINKING_ORANGE.getCurrent()));

    public static final MachineDefinition HPCA_EMPTY_COMPONENT = registerHPCAPart(
            "hpca_empty_component", "Empty HPCA Component",
            GTMachineInstanceFactories.HPCA_EMPTY, "empty", false)
            .tooltips(GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    public static final MachineDefinition HPCA_COMPUTATION_COMPONENT = registerHPCAPart(
            "hpca_computation_component", "HPCA Computation Component",
            GTMachineInstanceFactories.HPCA_COMPUTATION, "computation", false)
            .tooltips(
                    Component.translatable("machine.gtceu.hpca_component.tooltip.upkeep_eut",
                            GTCommonComponents.euPerTick(GTValues.VA[GTValues.EV]).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.max_eut",
                            GTCommonComponents.euPerTick(GTValues.VA[GTValues.LuV]).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.computation_cwut",
                            GTCommonComponents.computationPerTick(4).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.computation_cooling", 2),
                    OVERHEAT_TOOLTIP,
                    GTCommonComponents.PART_SHARING_DISABLED)
            .register();
    public static final MachineDefinition HPCA_ADVANCED_COMPUTATION_COMPONENT = registerHPCAPart(
            "hpca_advanced_computation_component", "HPCA Advanced Computation Component",
            GTMachineInstanceFactories.HPCA_COMPUTATION_ADVANCED, "advanced_computation", true)
            .tooltips(
                    Component.translatable("machine.gtceu.hpca_component.tooltip.upkeep_eut",
                            GTCommonComponents.euPerTick(GTValues.VA[IV]).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.max_eut",
                            GTCommonComponents.euPerTick(GTValues.VA[ZPM]).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.computation_cwut",
                            GTCommonComponents.computationPerTick(16).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.computation_cooling", 4),
                    OVERHEAT_TOOLTIP,
                    GTCommonComponents.PART_SHARING_DISABLED)
            .register();
    public static final MachineDefinition HPCA_HEAT_SINK_COMPONENT = registerHPCAPart(
            "hpca_heat_sink_component", "HPCA Heat Sink Component",
            GTMachineInstanceFactories.HPCA_HEAT_SINK, "heat_sink", false)
            .tooltips(Component.translatable("machine.gtceu.hpca_component.tooltip.cooler_passive"),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.cooler_cooling", 1),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .register();
    public static final MachineDefinition HPCA_ACTIVE_COOLER_COMPONENT = registerHPCAPart(
            "hpca_active_cooler_component", "HPCA Active Cooling Component",
            GTMachineInstanceFactories.HPCA_COOLER_ADVANCED, "active_cooler", true)
            .tooltips(Component.translatable("machine.gtceu.hpca_component.tooltip.max_eut",
                    GTCommonComponents.euPerTick(GTValues.VA[IV]).withStyle(ChatFormatting.WHITE)),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.cooler_active"),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.cooler_active_coolant",
                            GTCommonComponents.mbPerTick(8).withStyle(ChatFormatting.WHITE),
                            GTMaterials.PCBCoolant.getLocalizedName()).withStyle(ChatFormatting.WHITE),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.cooler_cooling", 2),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .register();
    public static final MachineDefinition HPCA_BRIDGE_COMPONENT = registerHPCAPart(
            "hpca_bridge_component", "HPCA Bridge Component",
            GTMachineInstanceFactories.HPCA_BRIDGE, "bridge", false)
            .tooltips(Component.translatable("machine.gtceu.hpca_component.tooltip.bridge"),
                    Component.translatable("machine.gtceu.hpca_component.tooltip.max_eut",
                            GTCommonComponents.euPerTick(GTValues.VA[IV]).withStyle(ChatFormatting.WHITE)),
                    GTCommonComponents.PART_SHARING_DISABLED)
            .register();

    private static <
            MACHINE extends MetaMachine> MachineBuilder<MachineDefinition, MACHINE, ?> registerDataHatch(String name,
                                                                                                         String displayName,
                                                                                                         int tier,
                                                                                                         MachineInstanceFactory<MACHINE> constructor,
                                                                                                         String model,
                                                                                                         PartAbility... abilities) {
        return REGISTRATE.machine(name, constructor)
                .langValue(displayName)
                .tier(tier)
                .rotationState(RotationState.ALL)
                .abilities(abilities)
                .overlayTieredHullModel(model);
    }

    private static <
            MACHINE extends MetaMachine> MachineBuilder<MachineDefinition, MACHINE, ?> registerHPCAPart(String name,
                                                                                                        String displayName,
                                                                                                        MachineInstanceFactory<MACHINE> constructor,
                                                                                                        String texture,
                                                                                                        boolean isAdvanced) {
        return REGISTRATE.machine(name, constructor)
                .langValue(displayName)
                .rotationState(RotationState.ALL)
                .abilities(PartAbility.HPCA_COMPONENT)
                .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                .modelProperty(GTMachineModelProperties.IS_HPCA_PART_DAMAGED, false)
                .modelProperty(GTMachineModelProperties.IS_ACTIVE, false)
                .model(createHPCAPartModel(isAdvanced,
                        GTCEu.id("block/overlay/machine/hpca/" + texture),
                        GTCEu.id("block/overlay/machine/hpca/damaged" + (isAdvanced ? "_advanced" : ""))));
    }

    public static void init() {}
}
