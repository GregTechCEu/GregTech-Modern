package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class CommonLang {

    public static void init(GTLangProvider provider) {
        generateEnumLang(provider);
        generateCommonLang(provider);
        generateCommonTooltips(provider);
        generateKeybindKeys(provider);
    }

    public static void generateEnumLang(GTLangProvider provider) {
        // Working status
        provider.add("common.gtceu.workable.enabled", "Working Enabled");
        provider.add("common.gtceu.workable.disabled", "Working Disabled");
        provider.add("common.gtceu.workable.cannot_disable", "Cannot be disabled");
        provider.add("common.gtceu.workable.disabled_next_cycle", "Working disabled after current cycle");

        // IO
        provider.add("common.gtceu.io.title", "IO Mode");
        provider.add("common.gtceu.io.import", "Import");
        provider.add("common.gtceu.io.export", "Export");
        provider.add("common.gtceu.io.both", "Both");
        provider.add("common.gtceu.io.none", "None");

        // Directions
        provider.add("common.gtceu.direction.up", "Up");
        provider.add("common.gtceu.direction.down", "Down");
        provider.add("common.gtceu.direction.north", "North");
        provider.add("common.gtceu.direction.south", "South");
        provider.add("common.gtceu.direction.east", "East");
        provider.add("common.gtceu.direction.west", "West");

        provider.add("common.gtceu.direction.relative.front", "Front");
        provider.add("common.gtceu.direction.relative.back", "Back");
        provider.add("common.gtceu.direction.relative.left", "Left");
        provider.add("common.gtceu.direction.relative.right", "Right");

        // Voiding Mode
        provider.add("common.gtceu.voiding_mode", "Voiding Mode:");
        provider.add("common.gtceu.voiding_mode.item", "Voiding §6Items");
        provider.add("common.gtceu.voiding_mode.fluid", "Voiding §9Fluids");
        provider.add("common.gtceu.voiding_mode.all", "Voiding §cAll");
        provider.add("common.gtceu.voiding_mode.none", "Voiding Nothing");
        provider.add("common.gtceu.voiding_mode.info",
                "Allows for recipe outputs to be voided if there isn't enough space in output hatches.");
    }

    public static void generateCommonLang(GTLangProvider provider) {
        provider.add("common.gtceu.disabled", "Disabled");
        provider.add("common.gtceu.enabled", "Enabled");

        provider.add("common.gtceu.min", "Min");
        provider.add("common.gtceu.max", "Max");

        provider.add("common.gtceu.false", "False");
        provider.add("common.gtceu.true", "True");
        provider.add("common.gtceu.unknown", "Unknown");

        provider.add("common.gtceu.empty", "Empty");

        provider.add("common.gtceu.fluid_amount", "Fluid Amount: ");
        provider.add("common.gtceu.fluid_capacity", "Fluid Capacity: ");
        provider.add("common.gtceu.steam_capacity", "Steam Capacity: ");
        provider.add("common.gtceu.fluid_stored", "Fluid Stored: ");
        provider.add("common.gtceu.transfer_rate", "Transfer Rate: ");
        provider.add("common.gtceu.item_slots", "Item Slots: ");
        provider.add("common.gtceu.item_capacity", "Item Capacity: ");
        provider.add("common.gtceu.item_stored", "Item Stored: ");
        provider.add("common.gtceu.item_amount", "Item Amount: ");
        provider.add("common.gtceu.energy_capacity", "Energy Capacity: ");
        provider.add("common.gtceu.voltage_label", "Voltage: ");
        provider.add("common.gtceu.amperage_label", "Amperage: ");

        provider.add("common.gtceu.increment", "Increase by %s");
        provider.add("common.gtceu.decrement", "Decrease by %s");
        provider.add("common.gtceu.unit_select", "Displaying amount in %s");
        provider.add("common.gtceu.percent", "%%");

        // Units & Amounts

        provider.add("common.gtceu.millibucket", "mB");
        provider.add("common.gtceu.bucket", "B");
        provider.add("common.gtceu.mb_per_tick", "mB/t");
        provider.add("common.gtceu.mb_per_second", "mB/s");
        provider.add("common.gtceu.mb_per_hour", "mB/hr");

        provider.add("common.gtceu.amperage", "A");
        provider.add("common.gtceu.eu", "EU");
        provider.add("common.gtceu.eu_per_tick", "EU/t");
        provider.add("common.gtceu.eu_per_second", "EU/s");

        provider.add("common.gtceu.cwu", "CWU");
        provider.add("common.gtceu.cwu_per_tick", "CWU/t");

        provider.add("common.gtceu.items_per_second", "items/s");
        provider.add("common.gtceu.stacks_per_second", "stacks/s");

        provider.add("common.gtceu.durability", "Durability: ");
        provider.add("common.gtceu.material", "Material: ");

        // Base mc has gui.minutes/hours/days
        provider.add("common.gtceu.seconds", "%s second(s)");
        provider.add("common.gtceu.years", "%s year(s)");
        provider.add("common.gtceu.time_remaining", "Time Remaining: ");
    }

    private static void generateCommonTooltips(GTLangProvider provider) {
        // EU Tooltips

        provider.add("common.gtceu.tooltip.voltage_in", "Voltage IN: ");
        provider.add("common.gtceu.tooltip.voltage_out", "Voltage OUT: ");
        provider.add("common.gtceu.tooltip.voltage_both", "Voltage IN/OUT: ");

        provider.add("common.gtceu.tooltip.max_voltage_in", "Max Voltage IN: ");
        provider.add("common.gtceu.tooltip.max_voltage_out", "Max Voltage OUT: ");
        provider.add("common.gtceu.tooltip.max_voltage_both", "Max Voltage IN/OUT: ");

        provider.add("common.gtceu.tooltip.amperage_in", "Amperage IN: ");
        provider.add("common.gtceu.tooltip.amperage_out", "Amperage OUT: ");
        provider.add("common.gtceu.tooltip.amperage_both", "Amperage IN/OUT: ");

        provider.add("common.gtceu.tooltip.amperage_up_to_in", "Amperage IN up to: ");
        provider.add("common.gtceu.tooltip.amperage_up_to_out", "Amperage OUT up to: ");
        provider.add("common.gtceu.tooltip.amperage_up_to_both", "Amperage IN/OUT up to: ");

        // EU Storage
        provider.add("common.gtceu.tooltip.energy_storage_capacity", "§cEnergy Capacity: §r%s EU");
        provider.add("common.gtceu.tooltip.energy_tier_range", "§aAllowed Voltage Tiers: §f%s §f- %s");

        // Item Storage/Transfer
        provider.add("common.gtceu.tooltip.item_stored", "%s items");
        provider.add("common.gtceu.tooltip.item_transfer_rate", "§bTransfer Rate: §f%s items/s");
        provider.add("common.gtceu.tooltip.item_transfer_rate_stacks", "§bTransfer Rate: §f%s stacks/s");

        // Fluid Storage/Transfer
        provider.add("common.gtceu.tooltip.fluid_storage_capacity_mult",
                "%s Tanks, %s each");
        provider.add("common.gtceu.tooltip.steam_in", "Steam IN: ");
        provider.add("common.gtceu.tooltip.steam_out", "Steam OUT: ");

        // General Consumption
        provider.add("common.gtceu.tooltip.uses_per_tick", "Uses §f%s EU/t§r while working");
        provider.add("common.gtceu.tooltip.uses_per_tick_steam", "Uses §f%s mB/t§r of §fSteam§r while working");

        // General Production
        provider.add("common.gtceu.tooltip.base_production", "§eBase Production: %s");
        provider.add("common.gtceu.tooltip.base_production_fluid", "§eBase Production: §f%s mB/t");
        provider.add("common.gtceu.tooltip.produces_fluid", "§eProduces: §f%s mB/t");

        // Tooltip Keybinds
        provider.add("common.gtceu.tooltip.hold_shift", "Hold SHIFT for more info");
        provider.add("common.gtceu.tooltip.hold_ctrl", "Hold CTRL for more info");
        provider.add("common.gtceu.tooltip.hold_shift.fluid_pipe", "Hold SHIFT to show Fluid Containment Info");
        provider.add("common.gtceu.tooltip.hold_shift.tool_fluid",
                "Hold SHIFT to show Fluid Containment and Tool Info");
    }

    private static void generateKeybindKeys(GTLangProvider provider) {
        provider.add("keybind.gtceu.modular_item_gui", "Armor Configuration");
        provider.add("keybind.gtceu.armor_mode_switch", "Armor Mode Switch");
        provider.add("keybind.gtceu.armor_hover", "Armor Hover Toggle");
        provider.add("keybind.gtceu.enable_jetpack", "Enable Jetpack");
        provider.add("keybind.gtceu.enable_boots", "Enable Boosted Jump");
        provider.add("keybind.gtceu.armor_charging", "Armor Charging to Inventory Toggle");
        provider.add("keybind.gtceu.tool_aoe_change", "Tool AoE Mode Switch");
        provider.add("keybind.gtceu.enable_step_assist", "Enable StepAssist");
        provider.add("keybind.gtceu.enable_night_vision", "Enable Night Vision");
    }
}
