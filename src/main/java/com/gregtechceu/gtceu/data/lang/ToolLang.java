package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class ToolLang {

    public static void init(GTLangProvider provider) {
        generateDeathMessages(provider);
        generateToolClassKeys(provider);
        generateTooltips(provider);
        generateEnchantKeys(provider);

        provider.add("item.gtceu.turbine_rotor_generic", "Turbine Rotor");
        provider.add("item.gtceu.tool_generic", "Non-electric tool");
        provider.add("item.gtceu.bucket", "%s Bucket");
    }

    public static void generateToolClassKeys(GTLangProvider provider) {
        // Tool Names
        provider.add("item.gtceu.tool.class.sword", "Sword");
        provider.add("item.gtceu.tool.class.pickaxe", "Pickaxe");
        provider.add("item.gtceu.tool.class.shovel", "Shovel");
        provider.add("item.gtceu.tool.class.axe", "Axe");
        provider.add("item.gtceu.tool.class.hoe", "Hoe");
        provider.add("item.gtceu.tool.class.mining_hammer", "Mining Hammer");
        provider.add("item.gtceu.tool.class.spade", "Spade");
        provider.add("item.gtceu.tool.class.saw", "Saw");
        provider.add("item.gtceu.tool.class.hammer", "Hammer");
        provider.add("item.gtceu.tool.class.mallet", "Soft Mallet");
        provider.add("item.gtceu.tool.class.wrench", "Wrench");
        provider.add("item.gtceu.tool.class.file", "File");
        provider.add("item.gtceu.tool.class.crowbar", "Crowbar");
        provider.add("item.gtceu.tool.class.screwdriver", "Screwdriver");
        provider.add("item.gtceu.tool.class.mortar", "Mortar");
        provider.add("item.gtceu.tool.class.wire_cutter", "Wire Cutter");
        provider.add("item.gtceu.tool.class.knife", "Knife");
        provider.add("item.gtceu.tool.class.butchery_knife", "Butchery Knife");
        provider.add("item.gtceu.tool.class.scythe", "Scythe");
        provider.add("item.gtceu.tool.class.plunger", "Plunger");
        provider.add("item.gtceu.tool.class.shears", "Shears");
        provider.add("item.gtceu.tool.class.drill", "Drill");
    }

    public static void generateTooltips(GTLangProvider provider) {
        // Generic Tool Behaviors
        provider.add("tool_behavior.gtceu.silk_ice", "§bIce Cutter: §fSilk Harvests Ice");
        provider.add("tool_behavior.gtceu.torch_place", "§eSpelunker: §fPlaces Torches on RIGHT CLICK");
        provider.add("tool_behavior.gtceu.tree_felling", "§4Lumberjack: §fTree Felling");
        provider.add("tool_behavior.gtceu.strip_log", "§5Artisan: §fStrips Logs");
        provider.add("tool_behavior.gtceu.scrape", "§bPolisher: §fRemoves Oxidation");
        provider.add("tool_behavior.gtceu.remove_wax", "§6Cleaner: §fRemoves Wax");
        provider.add("tool_behavior.gtceu.shield_disable", "§cBrute: §fDisables Shields");
        provider.add("tool_behavior.gtceu.relocate_mining", "§2Magnetic: §fRelocates Mined Blocks and Mob Drops");
        provider.add("tool_behavior.gtceu.aoe_mining", "§5Area-of-Effect: §f%sx%sx%s");
        provider.add("tool_behavior.gtceu.ground_tilling", "§eFarmer: §fTills Ground");
        provider.add("tool_behavior.gtceu.shears", "§aGardener: §fShears blocks and mobs");
        provider.add("tool_behavior.gtceu.grass_path", "§eLandscaper: §fCreates Grass Paths");
        provider.add("tool_behavior.gtceu.rail_rotation", "§eRailroad Engineer: §fRotates Rails");
        provider.add("tool_behavior.gtceu.crop_harvesting", "§aHarvester: §fHarvests Crops");
        provider.add("tool_behavior.gtceu.plunger", "§9Plumber: §fDrains Fluids");
        provider.add("tool_behavior.gtceu.block_rotation", "§2Mechanic: §fRotates Blocks");
        provider.add("tool_behavior.gtceu.dowse_campfire", "§6Firefighter: §fDowses Campfires");
        provider.add("tool_behavior.gtceu.damage_boost", "§4Damage Boost: §fExtra damage against %s");
        provider.add("tool_behavior.gtceu.prospecting.ore", "Found ore: %s");
        provider.add("tool_behavior.gtceu.prospecting.air", "Found an air pocket");
        provider.add("tool_behavior.gtceu.prospecting.water", "Found water");
        provider.add("tool_behavior.gtceu.prospecting.lava", "Found lava");
        provider.add("tool_behavior.gtceu.prospecting.changing", "Detected material change");

        // Tool Tooltips
        provider.add("item.gtceu.tool.hammer.tooltip", "§8Crushes Blocks when harvesting them");
        provider.addMultiLang("item.gtceu.tool.mallet.tooltip",
                "§8Sneak to Pause Machine After Current Recipe.",
                "§8Stops/Starts Machines");
        provider.add("item.gtceu.tool.wrench.tooltip", "§8Hold left click to dismantle Machines");
        provider.add("item.gtceu.tool.crowbar.tooltip", "§8Dismounts Covers");
        provider.add("item.gtceu.tool.screwdriver.tooltip", "§8Adjusts Covers and Machines");
        provider.add("item.gtceu.tool.butchery_knife.tooltip", "§8Has a slow Attack Rate");
        provider.add("item.gtceu.tool.scythe.tooltip", "§8Because a Scythe doesn't make Sense");
        provider.add("item.gtceu.tool.mining_hammer.tooltip",
                "§8Mines a large area at once (unless you're crouching)");
        provider.add("item.gtceu.tool.spade.tooltip", "§8Mines a large area at once (unless you're crouching)");
        provider.add("item.gtceu.tool.lv_wrench.tooltip", "§8Hold left click to dismantle Machines");
        provider.add("item.gtceu.tool.hv_wrench.tooltip", "§8Hold left click to dismantle Machines");
        provider.add("item.gtceu.tool.iv_wrench.tooltip", "§8Hold left click to dismantle Machines");
        provider.add("item.gtceu.tool.buzzsaw.tooltip", "§8Not suitable for harvesting Blocks");
        provider.add("item.gtceu.tool.lv_screwdriver.tooltip", "§8Adjusts Covers and Machines");
        provider.add("item.gtceu.tool.hv_screwdriver.tooltip", "§8Adjusts Covers and Machines");
        provider.add("item.gtceu.tool.iv_screwdriver.tooltip", "§8Adjusts Covers and Machines");
        provider.add("item.gtceu.tool.plunger.tooltip", "§8Removes Fluids from Machines");

        // Tool Stats Tooltips

        provider.add("tool.gtceu.tooltip.crafting_uses", "%s Crafting Uses");
        provider.add("tool.gtceu.tooltip.general_uses", "%s / %s Durability");
        provider.add("tool.gtceu.tooltip.attack_damage", "%s Attack Damage");
        provider.add("tool.gtceu.tooltip.attack_speed", "%s Attack Speed");
        provider.add("tool.gtceu.tooltip.mining_speed", "%s Mining Speed");
        provider.add("tool.gtceu.tooltip.harvest_level", "Harvest Level %s");
        provider.addMultiLang("tool.gtceu.tooltip.harvest_level_name",
                "§8Wood", "§7Stone", "§aIron", "§bDiamond",
                "§dNetherite", "§9Duranium", "§cNeutronium");

        // Repair Info
        provider.add("tool.gtceu.tooltip.show_repair_info", "Hold SHIFT to show Repair Info");
        provider.add("tool.gtceu.tooltip.repair_material", "Repair with: %s");
        provider.add("tool.gtceu.tooltip.innate_enchantments", "Innate Enchantments:");
        provider.add("tool.gtceu.tooltip.replace_tool_head", "Craft with a new Tool Head to replace it");
        provider.add("tool.gtceu.tooltip.usable_as", "Usable as: %s");

        // Rotors
        provider.add("item.gtceu.turbine_rotor.tooltip.primary_material", "Material: %s");
        provider.add("item.gtceu.turbine_rotor.tooltip.durability", "§fDurability: §a%s / %s");
        provider.add("item.gtceu.turbine_rotor.tooltip.efficiency", "Turbine Efficiency: §9%s%%");
        provider.add("item.gtceu.turbine_rotor.tooltip.power", "Turbine Power: §9%s%%");

        // AOE
        provider.add("gui.gtceu.tool_aoe.rows", "Rows");
        provider.add("gui.gtceu.tool_aoe.columns", "Columns");
        provider.add("gui.gtceu.tool_aoe.layers", "Layers");

        // Wrench Mode Switch
        provider.add("item.behavior.mode_switch.tooltip", "Use while sneaking to switch mode");
        provider.add("item.behavior.mode_switch.current_mode", "Mode: %s");

        provider.add("item.gtceu.wrench.tooltip.set_connections",
                "Use Wrench to set Connections, sneak to block Connections");
        provider.add("item.gtceu.wrench.wire_cutter.set_connections", "Use Wire Cutters to set Connections");
    }

    private static void generateDeathMessages(GTLangProvider provider) {
        // Death Messages
        provider.add("death.attack.gtceu.heat", "%1$s was boiled alive");
        provider.add("death.attack.gtceu.frost", "%1$s explored cryogenics");
        provider.add("death.attack.gtceu.chemical", "%1$s had a chemical accident");
        provider.add("death.attack.gtceu.chemical.player", "%1$s had a chemical accident while trying to escape %2$s");
        provider.add("death.attack.gtceu.chemical.item", "%1$s had a chemical accident while trying to escape %2$s wielding %3$s");
        provider.add("death.attack.gtceu.electric", "%1$s was electrocuted");
        provider.add("death.attack.gtceu.electric.player", "%1$s was electrocuted while trying to escape %2$s");
        provider.add("death.attack.gtceu.electric.item", "%1$s was electrocuted while trying to escape %2$s wielding %3$s");
        provider.add("death.attack.gtceu.radiation", "%1$s glows with joy now");
        provider.add("death.attack.gtceu.turbine", "%1$s put their head into a turbine");
        provider.add("death.attack.gtceu.turbine.player", "%1$s put their head into a turbine while trying to escape %2$s");
        provider.add("death.attack.gtceu.turbine.item", "%1$s put their head into a turbine while trying to escape %2$s wielding %3$s");
        provider.add("death.attack.gtceu.heat", "%1$s was boiled alive");
        provider.add("death.attack.gtceu.heat.player", "%1$s was boiled alive while trying to escape %2$s");
        provider.add("death.attack.gtceu.heat.item", "%1$s was boiled alive while trying to escape %2$s wielding %3$s");

        provider.add("death.attack.gtceu.pickaxe", "%1$s was mined by %2$s");
        provider.add("death.attack.gtceu.pickaxe.item", "%1$s was mined by %2$s using %3$s");
        provider.add("death.attack.gtceu.shovel", "%1$s was dug up by %2$s");
        provider.add("death.attack.gtceu.shovel.item", "%1$s was dug up by %2$s using %3$s");
        provider.add("death.attack.gtceu.axe", "%1$s was chopped by %2$s");
        provider.add("death.attack.gtceu.axe.item", "%1$s was chopped by %2$s using %3$s");
        provider.add("death.attack.gtceu.hoe", "%1$s had their head tilled by %2$s");
        provider.add("death.attack.gtceu.hoe.item", "%1$s had their head tilled by %2$s using %3$s");
        provider.add("death.attack.gtceu.hammer", "%1$s was squashed by %2$s");
        provider.add("death.attack.gtceu.hammer.item", "%1$s was squashed by %2$s using %3$s");
        provider.add("death.attack.gtceu.mallet", "%1$s was hammered to death by %2$s");
        provider.add("death.attack.gtceu.mallet.item", "%1$s was hammered to death by %2$s using %3$s");
        provider.add("death.attack.gtceu.mining_hammer", "%2$s mistook %1$s for ore");
        provider.add("death.attack.gtceu.mining_hammer.item", "%1$s was mistaken for ore by %2$s using %3$s");
        provider.add("death.attack.gtceu.spade", "%1$s was excavated by %2$s");
        provider.add("death.attack.gtceu.spade.item", "%1$s was excavated by %2$s using %3$s");
        provider.add("death.attack.gtceu.wrench", "%2$s gave %1$s a whack with the Wrench!");
        provider.add("death.attack.gtceu.wrench.item", "%2$s gave %1$s a whack with %3$s!");
        provider.add("death.attack.gtceu.file", "%1$s was filed smooth by %2$s");
        provider.add("death.attack.gtceu.file.item", "%1$s was filed smooth by %2$s using %3$s");
        provider.add("death.attack.gtceu.crowbar", "%1$s lost half a life to %2$s");
        provider.add("death.attack.gtceu.crowbar.item", "%1$s lost half a life to %2$s using %3$s");
        provider.add("death.attack.gtceu.screwdriver", "%1$s screwed with %2$s for the last time");
        provider.add("death.attack.gtceu.screwdriver.item", "%2$s screwed %1$s using %3$s");
        provider.add("death.attack.gtceu.mortar", "%1$s was ground to dust by %2$s");
        provider.add("death.attack.gtceu.mortar.item", "%1$s was ground to dust by %2$s using %3$s");
        provider.add("death.attack.gtceu.wire_cutter", "%1$s cut the cable for %2$s's life support machine");
        provider.add("death.attack.gtceu.wire_cutter.item", "%1$s cut the cable for %2$s's life support machine using %3$s");
        provider.add("death.attack.gtceu.scythe", "%1$s had their soul taken by %2$s");
        provider.add("death.attack.gtceu.scythe.item", "%1$s had their soul taken by %2$s using %3$s");
        provider.add("death.attack.gtceu.knife", "%1$s was gently poked by %2$s");
        provider.add("death.attack.gtceu.knife.item", "%1$s was gently poked by %2$s using %3$s");
        provider.add("death.attack.gtceu.butchery_knife", "%1$s was butchered by %2$s");
        provider.add("death.attack.gtceu.butchery_knife.item", "%1$s was butchered by %2$s using %3$s");

        provider.add("death.attack.gtceu.drill", "%1$s was drilled by %2$s");
        provider.add("death.attack.gtceu.chainsaw", "%1$s was massacred by %2$s");
        provider.add("death.attack.gtceu.lv_wrench", "%1$s's pipes were loosened by %2$s");
        provider.add("death.attack.gtceu.hv_wrench", "%1$s's pipes were loosened by %2$s");
        provider.add("death.attack.gtceu.iv_wrench", "%1$s had a wrench thrown into their plans by %2$s");
        provider.add("death.attack.gtceu.buzzsaw", "%1$s was buzzed by %2$s");
        provider.add("death.attack.gtceu.screwdriver", "%1$s had their screws removed by %2$s");
    }

    private static void generateEnchantKeys(GTLangProvider provider) {
        // Enchantments
        provider.add("enchantment.gtceu.disjunction", "Disjunction");
        provider.add("enchantment.gtceu.disjunction.description",
                "Applies Weakness and Slowness to Ender-related mobs.");

        provider.add("enchantment.gtceu.hard_hammer", "Hammering");
        provider.add("enchantment.gtceu.hard_hammer.description",
                "Breaks blocks as if they were mined with a GregTech Hammer.");
    }
}
