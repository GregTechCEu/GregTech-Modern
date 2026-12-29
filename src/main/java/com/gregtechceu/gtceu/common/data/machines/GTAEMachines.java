package com.gregtechceu.gtceu.common.data.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.integration.ae2.machine.*;

import net.minecraft.network.chat.Component;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
public class GTAEMachines {

    public final static MachineEntry<MachineDefinition> ITEM_IMPORT_BUS_ME = REGISTRATE
            .machine("me_input_bus", MEInputBusPartMachine::new)
            .lang("ME Input Bus")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_bus"))
            .tooltips(
                    Component.translatable("machine.gtceu.item_bus.import.tooltip"),
                    Component.translatable("machine.gtceu.me.item_import.tooltip"),
                    Component.translatable("machine.gtceu.me.copy_paste.tooltip"))
            .register();

    public final static MachineEntry<MachineDefinition> STOCKING_IMPORT_BUS_ME = REGISTRATE
            .machine("me_stocking_input_bus", MEStockingBusPartMachine::new)
            .lang("ME Stocking Input Bus")
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_bus"))
            .tooltips(
                    Component.translatable("machine.gtceu.item_bus.import.tooltip"),
                    Component.translatable("machine.gtceu.me.stocking_item.tooltip.0"),
                    Component.translatable("machine.gtceu.me.stocking_item.tooltip.1"),
                    Component.translatable("machine.gtceu.me.copy_paste.tooltip"),
                    Component.translatable("machine.gtceu.me.stocking_item.tooltip.2"))
            .register();

    public final static MachineEntry<MachineDefinition> ITEM_EXPORT_BUS_ME = REGISTRATE
            .machine("me_output_bus", MEOutputBusPartMachine::new)
            .lang("ME Output Bus")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.EXPORT_ITEMS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_output_bus"))
            .tooltips(
                    Component.translatable("machine.gtceu.item_bus.export.tooltip"),
                    Component.translatable("machine.gtceu.me.item_export.tooltip"),
                    Component.translatable("machine.gtceu.me.export.tooltip"))
            .register();

    public final static MachineEntry<MachineDefinition> FLUID_IMPORT_HATCH_ME = REGISTRATE
            .machine("me_input_hatch", MEInputHatchPartMachine::new)
            .lang("ME Input Hatch")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_hatch"))
            .tooltips(
                    Component.translatable("machine.gtceu.fluid_hatch.import.tooltip"),
                    Component.translatable("machine.gtceu.me.fluid_import.tooltip"),
                    Component.translatable("machine.gtceu.me.copy_paste.tooltip"))
            .register();

    public final static MachineEntry<MachineDefinition> STOCKING_IMPORT_HATCH_ME = REGISTRATE
            .machine("me_stocking_input_hatch", MEStockingHatchPartMachine::new)
            .lang("ME Stocking Input Hatch")
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_hatch"))
            .tooltips(
                    Component.translatable("machine.gtceu.fluid_hatch.import.tooltip"),
                    Component.translatable("machine.gtceu.me.stocking_fluid.tooltip.0"),
                    Component.translatable("machine.gtceu.me.stocking_fluid.tooltip.1"),
                    Component.translatable("machine.gtceu.me.copy_paste.tooltip"),
                    Component.translatable("machine.gtceu.me.stocking_fluid.tooltip.2"))
            .register();

    public final static MachineEntry<MachineDefinition> FLUID_EXPORT_HATCH_ME = REGISTRATE
            .machine("me_output_hatch", MEOutputHatchPartMachine::new)
            .lang("ME Output Hatch")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.EXPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_output_hatch"))
            .tooltips(
                    Component.translatable("machine.gtceu.fluid_hatch.export.tooltip"),
                    Component.translatable("machine.gtceu.me.fluid_export.tooltip"),
                    Component.translatable("machine.gtceu.me.export.tooltip"))
            .register();

    public static final MachineEntry<MachineDefinition> ME_PATTERN_BUFFER = REGISTRATE
            .machine("me_pattern_buffer", MEPatternBufferPartMachine::new)
            .lang("ME Pattern Buffer")
            .tier(IV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .rotationState(RotationState.ALL)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_buffer_hatch"))
            .tooltipLang("Allows direct §6AE2 pattern storage§r for GregTech Multiblocks.",
                    "AE2 Patterns can utilize anything stored in the §6shared inventory§r widget.",
                    "Link §6Pattern Buffer Proxies§r with a §bdatastick§r to link machines together!")
            .defaultTooltip()
            .register();

    public static final MachineEntry<MachineDefinition> ME_PATTERN_BUFFER_PROXY = REGISTRATE
            .machine("me_pattern_buffer_proxy", MEPatternBufferProxyPartMachine::new)
            .lang("ME Pattern Buffer Proxy")
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .rotationState(RotationState.ALL)
            .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_buffer_hatch_proxy"))
            .tooltipLang("Allows linking many machines to a singular §6ME Pattern Buffer§r.",
                    "All connected proxies will share the patterns held within the §6original buffer§r.",
                    "Let the factory grow!")
            .defaultTooltip()
            .register();

    public static void init() {}
}
