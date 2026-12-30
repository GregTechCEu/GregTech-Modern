package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class CoverLang {

    public static void init(GTLangProvider provider) {
        generateCoverLang(provider);
    }

    private static void generateCoverLang(GTLangProvider provider) {
        provider.add("cover.gtceu.direction", "Direction: %s");

        // todo uses
        provider.add("cover.gtceu.filter.blacklist.disabled", "Whitelist");
        provider.add("cover.gtceu.filter.blacklist.enabled", "Blacklist");

        // Filter IO
        provider.add("cover.gtceu.filter_mode.title", "Filter Mode");
        provider.add("cover.gtceu.filter_mode.filter_insert", "Filter Insert");
        provider.add("cover.gtceu.filter_mode.filter_insert.description", "Applies this filter to insertions only.");
        provider.add("cover.gtceu.filter_mode.filter_extract", "Filter Extract");
        provider.add("cover.gtceu.filter_mode.filter_extract.description", "Applies this filter to extractions only.");
        provider.add("cover.gtceu.filter_mode.filter_both", "Filter Insert/Extract");
        provider.add("cover.gtceu.filter_mode.filter_both.description", "Applies this filter to both insertions and extractions.");

        // Common cover key entries

        provider.add("cover.gtceu.manual_io_mode.title", "Manual I/O");
        provider.add("cover.gtceu.manual_io_mode.disabled", "§bDisabled§r");
        provider.add("cover.gtceu.manual_io_mode.filtered", "§bFiltered§r");
        provider.add("cover.gtceu.manual_io_mode.unfiltered", "§bUnfiltered§r");

        provider.add("cover.gtceu.manual_io_mode.disabled.description",
                "Items / Fluids will only move as specified by the cover and its filter.");
        provider.add("cover.gtceu.manual_io_mode.filtered.description",
                "Items / Fluids can be extracted and inserted independently of the cover mode, as long as its filter matches (if any)");
        provider.add("cover.gtceu.manual_io_mode.unfiltered.description",
                "Items / Fluids can be moved independently of the cover mode. The filter only applies to what is inserted or extracted by this cover itself.");

        provider.add("gui.gtceu.cover.filter_slot", "Filters what this cover transfers.");

        // Simple filter

        provider.add("gui.gtceu.simple_item_filter.blacklist", "Set if this filter should whitelist or blacklist the given items.");
        provider.add("gui.gtceu.simple_item_filter.ignore_nbt", "Set if this filter should ignore item NBT.");

        provider.add("gui.gtceu.simple_fluid_filter.blacklist", "Set if this filter should whitelist or blacklist the given fluids.");
        provider.add("gui.gtceu.simple_fluid_filter.ignore_nbt", "Set if this filter should ignore fluid NBT.");

        // Tag filter
        provider.addMultiLang("gui.gtceu.cover.tag_filter.info",
                "§bAccepts complex expressions",
                "§6a & b§r = AND",
                "§6a | b§r = OR",
                "§6a ^ b§r = XOR",
                "§6!a§r = NOT",
                "§6(a)§r for grouping",
                "§6*§r for wildcard",
                "§6$§r for untagged",
                "§bTags come in the form 'namespace:tag/subtype'.",
                "The 'forge:' namespace is assumed if one isn't provided.",
                "§bExample: §6*dusts/gold | (gtceu:circuits & !*lv)",
                "This matches all gold dusts or all circuits except LV ones");

        provider.add("gui.gtceu.cover.filter.test_slot",
                "Insert a item to test if it matches the filter expression");
        provider.add("gui.gtceu.cover.filter.test_slot.match", "Item matches");
        provider.add("gui.gtceu.cover.filter.test_slot.no_match", "Item does not match");

        // Smart filter
        provider.add("cover.gtceu.smart_item_filter.filtering_mode.electrolyzer", "Electrolyzer");
        provider.add("cover.gtceu.smart_item_filter.filtering_mode.centrifuge", "Centrifuge");
        provider.add("cover.gtceu.smart_item_filter.filtering_mode.sifter", "Sifter");
        provider.add("cover.gtceu.smart_item_filter.recipe_type", "Recipe Type");
        provider.addMultiLang("cover.gtceu.smart_item_filter.filtering_mode.description",
                "Select machine recipes to filter by.",
                "When in a robot arm, will automatically transfer batches containing the number of items required for a recipe.");

        // Voiding

        provider.add("cover.gtceu.voiding.voiding_mode.title", "Voiding Mode");
        provider.add("cover.gtceu.voiding.voiding_mode.void_any", "Void Matching");
        provider.add("cover.gtceu.voiding.voiding_mode.void_any.description", "Voids anything matching the filter.");
        provider.add("cover.gtceu.voiding.voiding_mode.void_overflow", "Void Overflow");
        provider.add("cover.gtceu.voiding.voiding_mode.void_overflow.description",
                "Voids anything matching the filter, keeping a specified amount.");

        provider.add("cover.gtceu.voiding.warning_tooltip",
                "§cWARNING!§r Setting this to \"Enabled\" means that fluids or items WILL be voided.");
        provider.add("cover.gtceu.voiding.message.disabled", "Voiding Cover Disabled");
        provider.add("cover.gtceu.voiding.message.enabled", "Voiding Cover Enabled");

        provider.add("cover.gtceu.item_voiding.amount_select", "The amount of items to keep.");
        provider.add("cover.gtceu.item_voiding.filter_slot", "Filters the items which are voided by this cover.");
        provider.add("cover.gtceu.fluid_voiding.amount_select", "The amount of fluid to keep (%s).");
        provider.add("cover.gtceu.fluid_voiding.filter_slot", "Filters the fluids which are voided by this cover.");

        // Conveyors

        provider.add("gui.gtceu.conveyor.transfer_rate", "Amount of items to transfer per second");
        provider.add("gui.gtceu.conveyor.distribution_mode.title", "Distribution Mode");

        provider.add("cover.gtceu.conveyor.distribution_mode.title", "Distribution Mode");

        provider.add("cover.gtceu.conveyor.distribution_mode.round_robin_global", "§bRound Robin");
        provider.add("cover.gtceu.conveyor.distribution_mode.round_robin_global.description",
                "Splits items equally across connected inventories");

        provider.add("cover.gtceu.conveyor.distribution_mode.round_robin_prio", "§bRound Robin with Restriction");
        provider.add("cover.gtceu.conveyor.distribution_mode.round_robin_prio.description",
                "Tries to split items equally across connected inventories. Will not send items down Restrictive item pipes unless no other paths are available.");

        provider.add("cover.gtceu.conveyor.distribution_mode.insert_first", "§bPriority");
        provider.add("cover.gtceu.conveyor.distribution_mode.insert_first.description",
                "Will insert into the first inventory with the highest priority it can find. Restrictive item pipes lower the priority of a path.");

        // Robot arm
        provider.add("cover.gtceu.transfer_mode.title", "Transfer Mode");
        provider.add("cover.gtceu.transfer_mode.transfer_any", "Transfer Any");
        provider.add("cover.gtceu.transfer_mode.transfer_any.description", "The cover will transfer as many items/fluids as possible.");
        provider.add("cover.gtceu.transfer_mode.transfer_exact", "Supply Exact");
        provider.add("cover.gtceu.transfer_mode.transfer_exact.description",
                "The cover will supply items/fluids in exact portions as specified by the filter.");
        provider.add("cover.gtceu.transfer_mode.keep_exact", "Keep Exact");
        provider.add("cover.gtceu.transfer_mode.keep_exact.description",
                "The cover will keep a specified amount of items/fluids in the destination inventory.");
        provider.add("cover.gtceu.transfer_mode.transfer_multiple", "Transfer Multiple");
        provider.add("cover.gtceu.transfer_mode.transfer_multiple.description",
                "Like supply exact, but can transfer a multiple of the specified amount in 1 operation (i.e. if the amount is 5, and there are 32 items in the input, 30 will be transferred).");
        provider.add("cover.gtceu.transfer_mode.keep_multiple", "Keep Multiple");
        provider.add("cover.gtceu.transfer_mode.keep_multiple.description",
                "The cover will transfer as many items as possible, such that the output will have a multiple of the specified amount of items (i.e. if the amount is 5, and there are 32 items in the input and 2 in the output, 28 will be transferred).");

        provider.add("gui.gtceu.cover.robot_arm.transfer_exact_input", "The amount of items to transfer per operation.");
        provider.add("gui.gtceu.cover.robot_arm.keep_exact_input", "The amount of items to stock in the destination inventory.");

        // Pump cover

        provider.add("gui.gtceu.pump.transfer_rate", "Amount of fluid to transfer per second (%s)");

        // Fluid regulator

        provider.add("gui.gtceu.cover.fluid_regulator.transfer_exact_input", "The amount of fluid to transfer per operation (%s).");
        provider.add("gui.gtceu.cover.fluid_regulator.keep_exact_input", "The amount of fluid to stock in the destination inventory (%s).");

        // Machine controller
        provider.add("gui.gtceu.cover.machine_controller.normal", "Normal");
        provider.add("gui.gtceu.cover.machine_controller.inverted", "Inverted");
        provider.add("gui.gtceu.cover.machine_controller.invert.enabled",
                "§eInverted§r - in this mode, the cover will require a signal stronger than the set redstone level to run");
        provider.add("gui.gtceu.cover.machine_controller.invert.disabled",
                "§eNormal§r - in this mode, the cover will require a signal weaker than the set redstone level to run");

        provider.add("gui.gtceu.cover.machine_controller.control_mode.title", "Control Mode");
        provider.add("gui.gtceu.cover.machine_controller.control_mode.enable", "Enable with Redstone");
        provider.add("gui.gtceu.cover.machine_controller.control_mode.enable_description",
                "Enables the machine when a redstone signal greater than the specified minimum is recieved.");
        provider.add("gui.gtceu.cover.machine_controller.control_mode.disable", "Disable with Redstone");
        provider.add("gui.gtceu.cover.machine_controller.control_mode.disable_description",
                "Enables the machine when a redstone signal greater than the specified minimum is recieved.");

        provider.add("gui.gtceu.cover.machine_controller.suspend_powerfail", "Prevent Power Failing");
        provider.addMultiLang("gui.gtceu.cover.machine_controller.suspend_powerfail_description",
                "Stops the machine from pausing when out of power.",
                "Use carefully, as this can cause a machine to drain large amounts of energy even when it doesn't have enough power.");

        provider.add("gui.gtceu.cover.machine_controller.min_redstone_strength", "Min Redstone Strength: %s");
        provider.add("gui.gtceu.cover.machine_controller.min_redstone_strength.description",
                "Sets the redstone signal threshold used by the selected control mode.");

        provider.add("gui.gtceu.cover.machine_controller.controller_target", "Controller Target");
        provider.addMultiLang("gui.gtceu.cover.machine_controller.controller_target.description",
                "Changes what this cover controls.",
                "Controller covers can control the machine they are attached to, or other covers attached to the machine.");
        provider.add("gui.gtceu.cover.machine_controller.cannot_control_cover", "Cannot control this cover");
        provider.add("gui.gtceu.cover.machine_controller.cannot_control_machine", "Cannot control this machine");

        provider.add("gui.gtceu.cover.machine_controller.mode.machine", "Control Machine");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_up", "Control Cover (Top)");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_down", "Control Cover (Bottom)");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_south", "Control Cover (South)");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_north", "Control Cover (North)");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_east", "Control Cover (East)");
        provider.add("gui.gtceu.cover.machine_controller.mode.cover_west", "Control Cover (West)");
        provider.add("gui.gtceu.cover.machine_controller.mode.null", "Control Nothing");

        // Ender link covers
        provider.add("gui.gtceu.cover.ender_link.channel_description", "Channel Description");
        provider.add("gui.gtceu.cover.ender_link.channel_name", "Channel Name (Hexadecimal)");
        provider.add("gui.gtceu.cover.ender_link.list_button", "Show channel list");
        provider.add("gui.gtceu.cover.ender_link.clear_button", "Remove Channel");
        provider.add("gui.gtceu.cover.ender_link.clear_button_info", "Removes the channel. Requires the ender storage to be empty.");
        provider.add("gui.gtceu.cover.ender_link.description_empty", "Empty Description");

        provider.add("gui.gtceu.cover.ender_link.upload", "Upload");
        provider.add("gui.gtceu.cover.ender_link.upload_info", "Uploads to the selected channel's ender storage.");

        provider.add("gui.gtceu.cover.ender_link.download", "Download");
        provider.add("gui.gtceu.cover.ender_link.download_info", "Downloads from the selected channel's ender storage.");

        provider.add("gui.gtceu.cover.ender_link.storage_slot", "Ender Storage Slot");
        provider.add("gui.gtceu.cover.ender_link.storage_slot.item", "The current item in this ender storage.");
        provider.add("gui.gtceu.cover.ender_link.storage_slot.fluid", "The current fluid in this ender storage.");

        provider.add("gui.gtceu.cover.ender_link.filter_slot", "Filters what this ender link will transfer.");

        provider.add("cover.gtceu.ender_link.public.tooltip", "Public mode: Accessible to all players");
        provider.add("cover.gtceu.ender_link.protected.tooltip", "Protected Mode: Accessible to players on the same team.");
        provider.add("cover.gtceu.ender_link.private.tooltip", "Private mode: Only accessible to the player who placed this cover");

        provider.add("cover.gtceu.ender_redstone_link.label", "Redstone power: %s");

        provider.addMultiLang("cover.gtceu.ender_link.private.tooltip.disabled",
                "Switch to private mode",
                "Private mode uses the player who originally placed the cover");
        provider.add("cover.gtceu.ender_link.private.tooltip.enabled", "Switch to public mode");

        provider.addMultiLang("cover.gtceu.ender_link.incomplete_hex",
                "Inputted color is incomplete!",
                "It will be applied once complete (all 8 hex digits)",
                "Closing the gui will lose edits!");

        // Detector
        provider.add("cover.gtceu.detector_cover.message_normal_state", "Monitoring Status: Normal");
        provider.add("cover.gtceu.detector_cover.message_inverted_state", "Monitoring Status: Inverted");

        provider.add("cover.gtceu.detector_cover.redstone_output.inverted", "Redstone Output: Inverted");
        provider.add("cover.gtceu.detector_cover.redstone_output.normal", "Redstone Output: Normal");
        provider.addMultiLang("cover.gtceu.detector_cover.redstone_output.info",
                "Inverts redstone output",
                "By default, redstone is emitted when less than the minimum, and stops emitting when greater than the maximum.");

        provider.add("cover.gtceu.detector_cover.filter_slot", "Filters what this detector cover detects.");

        provider.addMultiLang("cover.gtceu.advanced_detector.latch_info",
                "Change the redstone output behaviour.",
                "§eContinuous§r: Values less than the minimum output 0; values higher than the maximum output 15; values between min and max output between 0 and 15.",
                "§eLatched§r: Outputs 15 until above max, then output 0 until below min.");

        provider.add("cover.gtceu.advanced_detector.latch.enabled",
                "Behavior: Latched");
        provider.add("cover.gtceu.advanced_detector.latch.disabled",
                "Behavior: Continuous");

        // Advanced energy detector

        provider.add("cover.gtceu.advanced_energy_detector.use_percent_info",
                "Changes between measuring energy as a direct EU value, or as a percentage of the energy storage capacity.");

        provider.add("cover.gtceu.advanced_energy_detector.use_percent.enabled", "Mode: Percentage");
        provider.add("cover.gtceu.advanced_energy_detector.use_percent.disabled", "Mode: Discrete EU");

        // Advanced fluid detector

        provider.add("cover.gtceu.advanced_fluid_detector.max", "Max Fluid (mB)");
        provider.add("cover.gtceu.advanced_fluid_detector.min", "Min Fluid (mB)");

        // Advanced item detector

        provider.add("cover.gtceu.advanced_item_detector.max", "Max Items");
        provider.add("cover.gtceu.advanced_item_detector.min", "Min Items");

        // Shutter
        provider.add("cover.gtceu.shutter.enabled", "Closed shutter");
        provider.add("cover.gtceu.shutter.disabled", "Opened shutter");
    }
}
