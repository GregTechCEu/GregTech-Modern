package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class MultiblockLang {

    public static void init(GTLangProvider provider) {
        provider.addMultiLang("multiblock.gtceu.dimensions",
                "Dimensions:",
                "  §c§lWidth§r: %s, §a§lHeight§r: %s, §9§lDepth§r: %s");

        provider.add("gui.gtceu.multiblock.part_sharing.disabled", "Multiblock Sharing §4Disabled");
        provider.add("gui.gtceu.multiblock.part_sharing.enabled", "Multiblock Sharing §aEnabled");

        // Pattern/Predicate Info

        provider.add("multiblock.gtceu.predicate.count.exact", "Exactly: %s");
        provider.add("multiblock.gtceu.predicate.count.range", "Between %s and %s");
        provider.add("multiblock.gtceu.predicate.limit_max", "Maximum: %s");
        provider.add("multiblock.gtceu.predicate.limit_min", "Minimum: %s");
        provider.add("multiblock.gtceu.predicate.limit_layer_max", "Maximum: %s per layer");
        provider.add("multiblock.gtceu.predicate.limit_layer_min", "Minimum: %s per layer");
        provider.add("multiblock.gtceu.predicate.single", "Only this block can be used");
        provider.add("multiblock.gtceu.predicate.tier_must_match", "Can only be of tier: %s");

        provider.add("multiblock.gtceu.pattern.clear_amount", "§6Must have a clear %sx%sx%s space in front§r");
        provider.add("multiblock.gtceu.pattern.location_end", "§cVery End§r");
        provider.add("multiblock.gtceu.predicate.replaceable_air", "Replaceable by Air");

        provider.add("multiblock.gtceu.pattern.coils_must_match", "All heating coils must be the same");
        provider.add("multiblock.gtceu.pattern.filters_must_match", "All filters must be the same");

        // Pattern Errors

        provider.add("gui.gtceu.multiblock_highlight_error", "Highlight Error");

        provider.add("multiblock.gtceu.pattern_error.block_match_error", "Error at X: %s, Y: %s, Z: %s");
        provider.add("multiblock.gtceu.pattern_error.mismatch_coils", "Mismatched coils: %s vs %s at (%s, %s, %s)");
        provider.add("multiblock.gtceu.pattern_error.mismatch_filters", "Mismatched filters: %s vs %s at (%s, %s, %s)");

        provider.add("multiblock.gtceu.pattern_error.limit_max", "§cMaximum:§r %s, §cHas:§r %s");
        provider.add("multiblock.gtceu.pattern_error.limit_min", "§cMinimum:§r %s, §cHas:§r %s");
        provider.add("multiblock.gtceu.pattern_error.limit_layer_max", "§cMaximum:§r %s per layer, §cHas:§r %s");
        provider.add("multiblock.gtceu.pattern_error.limit_layer_min", "§cMinimum:§r %s per layer, §cHas:§r %s");

        provider.add("multiblock.gtceu.pattern_error.active_transformer.missing_io",
                "Missing hatches: IN - %s | OUT - %s");
        provider.add("multiblock.gtceu.pattern_error.cleanroom.too_small", "Cleanroom must be at least 5x5x4.");
        provider.add(
                "multiblock.gtceu.pattern_error.cleanroom.not_centered",
                "Cleanroom controller must be centered.");
        provider.add("multiblock.gtceu.pattern_error.distillery.unexpected_hatch",
                "Fluid hatch at unexpected position (%s, %s, %s).");
        provider.add("multiblock.gtceu.pattern_error.distillery.missing_outputs", "Missing fluid output hatches.");
        provider.add("multiblock.gtceu.pattern_error.power_substation.missing_batteries", "Missing batteries.");
        provider.add("multiblock.gtceu.pattern_error.databank.missing_maintenance", "Missing maintenance hatch.");
        provider.add("multiblock.gtceu.pattern_error.object_holder.direction",
                "Object holder must face opposite the controller.");
        provider.add("multiblock.gtceu.pattern_error.research.missing_computation", "Missing computation hatch.");
        provider.add("multiblock.gtceu.pattern_error.research.missing_object_holder", "Missing object holder hatch.");
        provider.add("multiblock.gtceu.pattern_error.charcoal.walls", "Incorrect wall block at (%s, %s, %s).");
        provider.add("multiblock.gtceu.pattern_error.charcoal.logs", "Must be completely filled with logs.");
        provider.add("multiblock.gtceu.pattern_error.charcoal.too_small", "Charcoal Pile is too small.");
        provider.add("multiblock.gtceu.pattern_error.steam.missing_steam_hatch", "Missing steam hatch");

        // Autobuilding, Multiblock Preview & Terminal

        provider.add("gui.gtceu.multi_preview.display_in_world", "Press to display preview in world.");
        provider.add("gui.gtceu.multi_preview.flip_structure", "Press to flip structure.");
        provider.add("gui.gtceu.multi_preview.layer_selection", "Layer Selection");
        provider.add("gui.gtceu.multi_preview.clear_preferences", "Clear Preferences");
        provider.add("gui.gtceu.multi_preview.clear_multiblock", "Clear Multiblock");
        provider.add("gui.gtceu.multi_preview.ignore_preview_count", "Ignore Preview Count");

        provider.add("gui.gtceu.multi_preview.constraint_range", "Min: %s, Max: %s");

        provider.add("gui.gtceu.terminal.build_structure", "Build Structure");
        provider.add("gui.gtceu.terminal.build_anyway", "Build Anyway");
        provider.add("gui.gtceu.terminal.no_controller", "No controller information loaded");
        provider.add("gui.gtceu.terminal.controller_bound", "Loaded controller information");

        provider.add("gui.gtceu.terminal.invalid_target", "Autobuild target not valid");
        provider.add("gui.gtceu.terminal.out_of_range", "Out of autobuild range");
        provider.add("gui.gtceu.terminal.already_formed", "Multiblock is already formed");

        provider.add("gui.gtceu.terminal.bound_to_controller", "Bound to multiblock controller at (%s in %s).");
        provider.add("gui.gtceu.terminal.bound_to_me_network", "Bound to ME network. (%s in %s)");
        provider.add("gui.gtceu.terminal.not_bound_to_me_network", "Terminal is not bound to ME network.");

        provider.add("gui.gtceu.terminal.me_network_invalid", "Bound to invalid ME network.");
        provider.add("gui.gtceu.terminal.me_network_missing", "Cannot access ME network.");

        provider.add("gui.gtceu.terminal_autobuild.cannot_build", "Cannot build full structure.");
        provider.add("gui.gtceu.terminal_autobuild.build_preview", "Building %s at %s");
        provider.add("gui.gtceu.terminal_autobuild.obstructed", "Some build positions are obstructed.");
        provider.add("gui.gtceu.terminal_autobuild.show_obstructed", "Show obstructed positions");
        provider.add("gui.gtceu.terminal_autobuild.already_placed", "Already Placed");
        provider.add("gui.gtceu.terminal_autobuild.in_inventory", "In Inventory");
        provider.add("gui.gtceu.terminal_autobuild.in_ae2", "In ME Network");
        provider.add("gui.gtceu.terminal_autobuild.missing_blocks", "Missing Blocks");

        provider.add("gui.gtceu.autobuild.ae_blocks", "The following blocks are in AE:");
        provider.add("gui.gtceu.autobuild.placed_blocks", "The following blocks were placed:");
        provider.add("gui.gtceu.autobuild.missing_blocks", "The following blocks are missing:");
        provider.add("gui.gtceu.autobuild.unplaced_blocks",
                "Could not place some blocks. Obstructions are highlighted in the world.");
    }
}
