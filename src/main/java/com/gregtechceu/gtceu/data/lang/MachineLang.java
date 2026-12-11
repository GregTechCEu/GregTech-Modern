package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class MachineLang {

    public static void init(GTLangProvider provider) {
        generateGeneralMachineLang(provider);
        generateCustomMachineLang(provider);

        generateGeneralMultiblockLang(provider);

        generateCustomMultiblockLang(provider);
        generateCustomMultiblockPartLang(provider);

        generateCentralMonitorGuiLang(provider);
    }

    private static void generateGeneralMachineLang(GTLangProvider provider) {
        // General Machine Behavior

        provider.add("gui.gtceu.machine.terrain_resist", "This Machine will not explode when exposed to the Elements");

        provider.add("machine.gtceu.basic.input_from_output_side.allow", "Allow Input from Output Side: ");
        provider.add("machine.gtceu.basic.input_from_output_side.disallow",
                "Disallow Input from Output Side: ");
        provider.add("machine.gtceu.muffle.on", "Sound Muffling: Enabled");
        provider.add("machine.gtceu.muffle.off", "Sound Muffling: Disabled");
        provider.add("machine.gtceu.perfect_oc", "Does not lose energy efficiency when overclocked.");

        provider.add("gui.gtceu.auto_output.fluid.tooltip.enabled", "Fluid Auto-Output Enabled");
        provider.add("gui.gtceu.auto_output.fluid.tooltip.disabled", "Fluid Auto-Output Disabled");
        provider.add("gui.gtceu.auto_input.fluid.tooltip.enabled", "Fluid Auto-Input Enabled");
        provider.add("gui.gtceu.auto_input.fluid.tooltip.disabled", "Fluid Auto-Input Disabled");

        provider.add("gui.gtceu.auto_output.item.tooltip.enabled", "Item Auto-Output Enabled");
        provider.add("gui.gtceu.auto_output.item.tooltip.disabled", "Item Auto-Output Disabled");
        provider.add("gui.gtceu.auto_input.item.tooltip.enabled", "Item Auto-Input Enabled");
        provider.add("gui.gtceu.auto_input.item.tooltip.disabled", "Item Auto-Input Disabled");

        provider.addMultiLang("gui.gtceu.machine.battery_slot",
                "Charger Slot",
                "Draws power from %s batteries.",
                "Charges %s tools & batteries.");

        provider.addMultiLang("gui.gtceu.configurator_slot.tooltip",
                "§fConfigurator Slot§r",
                "Place a §6Programmed Circuit§r in this slot to change its configured value.",
                "Hold §6Shift§r when clicking buttons to change by §65.",
                "§aA Programmed Circuit in this slot is valid for recipe inputs.");

        provider.add("gui.gtceu.machine.filter_edit_button", "Edit Filter Settings");
        provider.add("gui.gtceu.machine.item_filter_slot", "Item Filter Slot");
        provider.add("gui.gtceu.machine.fluid_filter_slot", "Fluid Filter Slot");

        provider.add("gui.gtceu.fluid_locking.enabled", "Fluid Locking Enabled");
        provider.add("gui.gtceu.fluid_locking.disabled", "Fluid Locking Disabled");
        provider.add("gui.gtceu.fluid_locking.info", "Locks this tank to a specific fluid.");
        provider.add("gui.gtceu.fluid_locking.selected_fluid", "Locked Fluid");
        provider.add("gui.gtceu.fluid_locking.selected_fluid_info", "The fluid this tank is locked to.");

        provider.add("gui.gtceu.fluid_voiding.enabled", "Fluid Voiding Enabled");
        provider.add("gui.gtceu.fluid_voiding.disabled", "Fluid Voiding Disabled");
        provider.add("gui.gtceu.fluid_voiding.info", "Voids excess fluid when this tank is at capacity.");

        provider.add("gui.gtceu.item_locking.enabled", "Item Locking Enabled");
        provider.add("gui.gtceu.item_locking.disabled", "Item Locking Disabled");
        provider.add("gui.gtceu.item_locking.info", "Locks this tank to a specific item.");
        provider.add("gui.gtceu.item_locking.selected_item", "Locked Item");
        provider.add("gui.gtceu.item_locking.selected_item_info", "The item this tank is locked to.");

        provider.add("gui.gtceu.item_voiding.enabled", "Item Voiding Enabled");
        provider.add("gui.gtceu.item_voiding.disabled", "Item Voiding Disabled");
        provider.add("gui.gtceu.item_voiding.info", "Voids excess items when this storage is at capacity.");

        // EIO style gui

        provider.add("gui.gtceu.cover_settings", "Cover Settings");
        provider.add("gui.gtceu.output_settings", "Output Settings");
        provider.add("gui.gtceu.circuit_settings", "Circuit Settings");
        provider.addMultiLang("gui.gtceu.output_settings_tune.tooltips", "left-click to tune the item auto output",
                "right-click to tune the fluid auto output.");

        provider.add("gui.gtceu.auto_output.item.enabled", "Item Auto Output: §aEnabled");
        provider.add("gui.gtceu.auto_output.item.disabled", "Item Auto Output: §cDisabled");

        provider.add("gui.gtceu.auto_output.item.allow_input.enabled", "Allow Item Input From Output Side: §aEnabled");
        provider.add("gui.gtceu.auto_output.item.allow_input.disabled", "Allow Item Input From Output Side: §cDisabled");

        provider.addMultiLang("gui.gtceu.auto_output.item.unselected",
                "Item Auto Output",
                "Select a side of the machine to configure its output.");

        provider.addMultiLang("gui.gtceu.auto_output.item.other_direction",
                "Item Auto Output: §6Other Direction",
                "The machine's item output is set to another direction.",
                "Click to move the output to the currently selected side.");

        provider.add("gui.gtceu.auto_output.fluid.enabled", "Fluid Auto Output: §aEnabled");
        provider.add("gui.gtceu.auto_output.fluid.disabled", "Fluid Auto Output: §cDisabled");

        provider.add("gui.gtceu.auto_output.fluid.allow_input.enabled", "Allow Fluid Input From Output Side: §aEnabled");
        provider.add("gui.gtceu.auto_output.fluid.allow_input.disabled", "Allow Fluid Input From Output Side: §cDisabled");

        provider.addMultiLang("gui.gtceu.auto_output.fluid.unselected",
                "Fluid Auto Output",
                "Select a side of the machine to configure its output.");
        provider.addMultiLang("gui.gtceu.auto_output.fluid.other_direction",
                "Fluid Auto Output: §6Other Direction",
                "The machine's fluid output is set to another direction.",
                "Click to move the output to the currently selected side.");
        provider.add("gui.gtceu.directional_setting.title", "Directional Setting");
        provider.add("gui.gtceu.directional_setting.tab_tooltip", "Change Directional Setting");
    }

    private static void generateCustomMachineLang(GTLangProvider provider) {
        // Steam Boilers

        provider.add("gui.gtceu.machine.steam.venting_blocked", "Venting Blocked!");

        provider.add("gui.gtceu.machine.boiler.heating_up", "Heating up");
        provider.add("gui.gtceu.machine.boiler.cooling_down", "Cooling down");
        provider.add("gui.gtceu.machine.boiler.production", "Producing %s mB/t");
        provider.add("gui.gtceu.machine.boiler.heat", "Heat Capacity: %s %%");

        // Machine Hull
        provider.add("machine.gtceu.hull.tooltip",
                "You just need §5I§dm§4a§cg§ei§an§ba§3t§7i§1o§5n§r to use this");

        // Transformer
        provider.add("machine.gtceu.transformer.tooltip", "Transforms Energy between voltage tiers");
        provider.add("machine.gtceu.transformer.tooltip_tool_usage",
                "Starts as §fTransform Down§r, use Screwdriver to change");
        provider.add("machine.gtceu.transformer.tooltip_transform_down",
                "§aTransform Down:§r %s (%s) -> %s (%s)");
        provider.add("machine.gtceu.transformer.message_transform_down",
                "Transforming Down, In: %s EU %sA, Out: %s EU %sA");
        provider.add("machine.gtceu.transformer.tooltip_transform_up",
                "§cTransform Up:§r %s (%s) -> %s (%s)");
        provider.add("machine.gtceu.transformer.message_transform_up",
                "Transforming Up, In: %s EU %sA, Out: %s EU %sA");

        // Diode
        provider.add("machine.gtceu.diode.message", "Max Amperage throughput: %s");
        provider.add("machine.gtceu.diode.tooltip_tool_usage",
                "Hit with a Soft Mallet to change Amperage flow.");
        provider.add("machine.gtceu.diode.tooltip_general",
                "Allows Energy Flow in one direction and limits Amperage");
        provider.add("machine.gtceu.diode.tooltip_starts_at", "Starts as §f1A§r, use Soft Mallet to change");

        // Energy Converter
        provider.add("machine.gtceu.energy_converter.description", "Converts Energy between EU and FE");
        provider.add("machine.gtceu.energy_converter.tooltip_tool_usage",
                "Starts as §fFE Converter§r, use Soft Mallet to change");
        provider.add("machine.gtceu.energy_converter.tooltip_conversion_native",
                "FE Conversion: %s §fFE§r -> %s (%s)");
        provider.add("machine.gtceu.energy_converter.tooltip_conversion_eu",
                "§aEU Conversion:§r %s (%s) -> %s §fFE§r");
        provider.add("machine.gtceu.energy_converter.message_conversion_native",
                "Converting FE Energy, In: %s FE, Out: %sA %s EU");
        provider.add("machine.gtceu.energy_converter.message_conversion_eu",
                "Converting EU, In: %sA %s EU, Out: %s FE");

        // Pump
        provider.add("machine.gtceu.pump.tooltip", "The best way to empty Oceans!");
        provider.add("machine.gtceu.pump.tooltip_buckets", "§f%s §rticks per Bucket");

        // Item Collector
        provider.add("machine.gtceu.item_collector.tooltip", "Collects Items around itself");
        provider.add("machine.gtceu.item_collector.gui.collect_range",
                "Collect within an area of %sx%s blocks");
        provider.add("gui.gtceu.machine.item_collector.range", "Range:");
        provider.add("gui.gtceu.machine.item_collector.filter_slot", "Filters the items which are picked up.");

        // Fisher
        provider.add("machine.gtceu.fisher.tooltip", "Costs string to fish. Consumes one string each time.");
        provider.add("machine.gtceu.fisher.speed", "Catches something every %s ticks");
        provider.add("machine.gtceu.fisher.requirement",
                "Requires a %sx%s centered square of water directly below.");

        // World Accelerator
        provider.add("machine.gtceu.world_accelerator.description",
                "Tick accelerates nearby blocks in one of 2 modes: §fBlock Entity§r or §fRandom Tick§r. Use Screwdriver to change mode.");
        provider.add("machine.gtceu.world_accelerator.working_area", "§bWorking Area:");
        provider.add("machine.gtceu.world_accelerator.working_area_tile",
                "  Block Entity Mode:§f Adjacent Blocks");
        provider.add("machine.gtceu.world_accelerator.working_area_random", "  Random Tick Mode:§f %sx%s");
        provider.add("machine.gtceu.world_accelerator.mode_tile", "Block Entity Mode");
        provider.add("machine.gtceu.world_accelerator.mode_entity", "Random Tick Mode");

        // Forming Press
        provider.add("gui.gtceu.machine.forming_press.naming.press", "Named Press");
        provider.add("gui.gtceu.machine.forming_press.naming.to_name", "Item to Name");
        provider.add("gui.gtceu.machine.forming_press.naming.named", "Named Item");

        // Scanner
        provider.add("gui.gtceu.machine.scanner.copy_stick_from", "Stick to Copy");
        provider.add("gui.gtceu.machine.scanner.copy_stick_empty", "Empty Stick");
        provider.add("gui.gtceu.machine.scanner.copy_stick_to", "Copy of Stick");

        /// Miners (& Large Miners)

        provider.add("gui.gtceu.machine.large_miner.silk_touch.enabled", "Silk Touch Enabled");
        provider.add("gui.gtceu.machine.large_miner.silk_touch.disabled", "Silk Touch Disabled");
        provider.add("gui.gtceu.machine.large_miner.chunk_mode.enabled", "Chunk-Aligned Mode Enabled");
        provider.add("gui.gtceu.machine.large_miner.chunk_mode.disabled", "Chunk-Aligned Mode Disabled");

        provider.add("gui.gtceu.machine.large_miner.requires_idle", "Switching requires an idle machine.");

        provider.add("machine.gtceu.miner.working_area", "§bWorking Area: §f%sx%s");
        provider.add("machine.gtceu.miner.working_area_chunks", "§bWorking Area: §f%sx%s Chunks");
        provider.add("machine.gtceu.miner.working_area_max", "§bMax Working Area: §f%sx%s");
        provider.add("machine.gtceu.miner.working_area_chunks_max", "§bMax Working Area: §f%sx%s Chunks");
        provider.add("machine.gtceu.miner.tooltip", "Mines ores below the Miner! Starts as §f%sx%s §rarea");

        provider.add("machine.gtceu.miner.per_block", "takes §f%ss §rper Block");

        provider.add("gui.gtceu.machine.miner.multi.modes", "Has Silk Touch and Chunk Aligned Modes.");
        provider.add("gui.gtceu.machine.miner.multi.production",
                "Produces §f3x§r more crushed ore than a §fMacerator§r.");
        provider.add("gui.gtceu.machine.miner.fluid_usage", "Uses §f%s mB/t §rof §f%s§r, doubled per overclock.");
        provider.add("gui.gtceu.machine.miner.multi.description",
                "A multiblock mining machine that covers a large area and produces huge quantity of ore.");

        provider.add("gui.gtceu.machine.miner.start_position", "Start Position: %s");
        provider.add("gui.gtceu.machine.miner.current_position", "Current Position: %s");
        provider.add("gui.gtceu.machine.miner.end_position", "End Position: %s");

        provider.add("gui.gtceu.machine.miner.progress", "Progress: %s/%s");
        provider.add("gui.gtceu.machine.miner.done", "Done!");
        provider.add("gui.gtceu.machine.miner.working", "Working...");
        provider.add("gui.gtceu.machine.miner.invfull", "Inventory Full!");
        provider.add("gui.gtceu.machine.miner.needs_power", "Needs Power!");
        provider.add("gui.gtceu.machine.large_miner.vent", "Venting Blocked!");
        provider.add("gui.gtceu.machine.steam_miner.needs_steam", "Needs Steam!");
        provider.add("gui.gtceu.machine.large_miner.error_radius", "Cannot change radius while working!");
        provider.add("gui.gtceu.machine.large_miner.needsfluid", "Needs Drilling Fluid");

        // Buffer
        provider.add("machine.gtceu.buffer.tooltip", "A Small Buffer to store Items and Fluids");

        /// Block Breaker

        provider.add("machine.gtceu.block_breaker.tooltip",
                "Mines block on front face and collects its drops");
        provider.add("machine.gtceu.block_breaker.speed_bonus", "§eSpeed Bonus: §f%s%%");

        /// Wireless charger

        provider.add("machine.gtceu.wireless_charger.tooltip",
                "Wirelessly charges EU and FE items carried by you and your team, including equipment.");
        provider.add("machine.gtceu.wireless_charger.tooltip.range.standard",
                "Standard: %s block range, §f1A§r input, charges each item once per second");
        provider.add("machine.gtceu.wireless_charger.tooltip.range.turbo",
                "Turbo: %s block range, §f4A§r input, charges each item every 4 ticks");
        provider.add("machine.gtceu.wireless_charger.tooltip.toggle", "Use a screwdriver to switch between standard and turbo mode");
        provider.add("machine.gtceu.wireless_charger.tooltip.mode.standard", "Standard charging mode: %s block range");
        provider.add("machine.gtceu.wireless_charger.tooltip.mode.turbo", "Turbo charging mode: %s block range");

        provider.add("gui.gtceu.machine.wireless_charger.enter_range", "§aYou have entered wireless charging range");
        provider.add("gui.gtceu.machine.wireless_charger.left_range", "§cYou have left wireless charging range");

        /// Creative Machines

        provider.add("gui.gtceu.machine.creative_tooltip.1", "You just need");
        provider.add("gui.gtceu.machine.creative_tooltip.2", " Creative Mode");
        provider.add("gui.gtceu.machine.creative_tooltip.3", " to use this");

        provider.add("machine.gtceu.quantum_chest.tooltip", "Better than Storage Drawers");
        provider.add("machine.gtceu.quantum_tank.tooltip", "Compact place to store all your fluids");

        provider.add("gui.gtceu.machine.creative_chest.item", "Item");
        provider.add("gui.gtceu.machine.creative_chest.ipc", "Items per Cycle");
        provider.add("gui.gtceu.machine.creative_chest.tpc", "Ticks per Cycle");
        provider.add("gui.gtceu.machine.creative_tank.fluid", "Fluid");
        provider.add("gui.gtceu.machine.creative_tank.mbpc", "mB per Cycle");
        provider.add("gui.gtceu.machine.creative_tank.tpc", "Ticks per Cycle");
        provider.add("gui.gtceu.machine.creative_energy.sink", "Sink");
        provider.add("gui.gtceu.machine.creative_energy.source", "Source");
        provider.add("gui.gtceu.machine.creative_computation.average", "Average Requested CWUt: %s");
        provider.add("gui.gtceu.machine.creative_computation.max_usage", "Max CWU/tick");
        provider.add("gui.gtceu.machine.creative.activity.on", "Active");
        provider.add("gui.gtceu.machine.creative.activity.off", "Not active");

        /// Fisher
        provider.addMultiLang("gui.gtceu.machine.fisher.toggle_junk",
                "Toggle Junk Items",
                "§7By default, the Fisher will sometimes collect junk items.",
                "§7Disabling junk costs 2 string per operation.");

        /// Drums
        provider.add("machine.gtceu.drum.enable_output", "Will drain Fluid to downward adjacent Tanks");
        provider.add("machine.gtceu.drum.disable_output", "Will not drain Fluid");

        // Long Distance Pipeline
        provider.addMultiLang("machine.gtceu.long_distance_pipe.tooltip",
                "Connect with §fLong Distance Pipe§r blocks to create a pipeline.",
                "Pipelines must have exactly §f1 Input§r and §f1 Output§r endpoint.",
                "Only pipeline endpoints need to be §fchunk-loaded§r.");
        provider.add("gui.gtceu.machine.ldpl.no_network", "No network found");
        provider.add("gui.gtceu.machine.ldpl.endpoint.input", "Input Endpoint");
        provider.add("gui.gtceu.machine.ldpl.endpoint.output", "Output Endpoint");
        provider.add("gui.gtceu.machine.ldpl.network_header", "Network:");
        provider.add("gui.gtceu.machine.ldpl.pipe_count", " - Pipes: %s");
        provider.add("gui.gtceu.machine.ldpl.pos.input", " - Input: %s");
        provider.add("gui.gtceu.machine.ldpl.pos.output", " - Output: %s");
        provider.add("machine.gtceu.long_distance_pipe.tooltip.min_length", "§bMinimum Endpoint Distance: §f%s Blocks");
    }

    private static void generateCustomMultiblockLang(GTLangProvider provider) {
        // Primitive Water Pump
        provider.add("machine.gtceu.primitive_pump.tooltip", "Endervoir at Home");
        provider.add("gui.gtceu.machine.primitive_water_pump.production", "Production: %s mB/s");
        provider.add("gui.gtceu.machine.primitive_water_pump.description",
                "The Primitive Water Pump is a pre-Steam Era multiblock that collects water once per second, depending on the Biome it is in. It can use a Pump, ULV, or LV Output Hatch, increasing the amount of water per tier. Follows the formula: Biome Coefficient * Hatch Multiplier.");

        // Electric Blast Furnace
        provider.add("gui.gtceu.machine.electric_blast_furnace.max_temp", "Heat Capacity: %s");

        // General Steam Multiblocks
        provider.add("gui.gtceu.machine.steam.low_steam", "Not enough Steam to run!");
        provider.add("gui.gtceu.machine.steam.steam_stored", "Steam: %s / %s mB");
        provider.add("gui.gtceu.machine.steam.duration_modifier",
                "Takes §f1.5x §rbase duration to process, not affected by number of items.");
        provider.add("machine.gtceu.steam.steam_hatch.tooltip", "§eAccepted Fluid: §fSteam");
        provider.add("machine.gtceu.steam_bus.tooltip", "Does not work with non-steam multiblocks");

        // Large Boiler
        provider.add("machine.gtceu.large_boiler.info_tooltip",
                "Max Temperature: %s, Steam Production: %s");
        provider.add("gui.gtceu.machine.large_boiler.efficiency", "Efficiency: %s");
        provider.add("gui.gtceu.machine.large_boiler.temperature", "Temperature: %s / %s");
        provider.add("gui.gtceu.machine.large_boiler.steam_output", "Steam Output: %s mB/t");
        provider.add("gui.gtceu.machine.large_boiler.throttle", "Throttle: %s");
        provider.add("gui.gtceu.machine.large_boiler.throttle.tooltip",
                "Boiler can output less Steam and consume less fuel (efficiency is not lost, does not affect heat-up time)");
        provider.add("gui.gtceu.machine.large_boiler.throttle_modify", "Modify Throttle:");
        provider.add("gui.gtceu.machine.large_boiler.heat_time_tooltip", "Takes %s to boil up");
        provider.add("gui.gtceu.machine.large_boiler.explosion_tooltip",
                "Will explode if provided Fuel with no Water");

        // Multi Smelter
        provider.add("machine.gtceu.multi_smelter.tooltip", "Just like the Oven at Home");
        provider.add("gui.gtceu.machine.multi_smelter.description",
                "The Multi Smelter is a multiblock structure used for smelting massive amounts of items at once. Different tiers of coils provide a speed boost and energy efficiency gain. 32 is the base value of items smelted per operation, and can be multiplied by using higher level coils.");
        provider.add("gui.gtceu.machine.multi_smelter.heating_coil_level", "Heating Coil Level: %s");
        provider.add("gui.gtceu.machine.multi_smelter.heating_coil_discount", "Heating Coil EU Boost: %sx");

        // Pyrolyse Oven
        provider.add("gui.gtceu.machine.pyrolyse_oven.processing_speed", "Processing Speed: %s%%");

        // Cracker
        provider.add("gui.gtceu.machine.cracking_unit.energy", "Energy Usage: %s%%");

        // Combustion Engine
        provider.add("machine.gtceu.large_combustion_engine.tooltip", "Fuel Ignition Chamber");
        provider.add("machine.gtceu.extreme_combustion_engine.tooltip", "Extreme Chemical Energy Releaser");

        provider.add("machine.gtceu.large_combustion_engine.tooltip.lubricant_use",
                "Uses %s of §6Lubricant§r while working");

        provider.add("machine.gtceu.large_combustion_engine.tooltip.boost_regular",
                "Supply §f20 mB/s§r of §bOxygen§r to produce up to %s at §f2x§r fuel consumption.");
        provider.add("machine.gtceu.large_combustion_engine.tooltip.boost_extreme",
                "Supply §f80 mB/s§r of §9Liquid Oxygen§r to produce up to %s at §f2x§r fuel consumption.");
        provider.add("gui.gtceu.machine.large_combustion_engine.description",
                "The Large Combustion Engine is a multiblock structure that acts as a Combustion Generator for EV power.");
        provider.add("gui.gtceu.machine.extreme_combustion_engine.description",
                "The Extreme Combustion Engine is a multiblock structure that acts as a Combustion Generator for IV power.");
        provider.add("gui.gtceu.machine.large_combustion_engine.oxygen_boosted", "Oxygen boosted.");
        provider.add("gui.gtceu.machine.large_combustion_engine.liquid_oxygen_boosted",
                "Liquid Oxygen boosted.");
        provider.add("gui.gtceu.machine.large_combustion_engine.supply_oxygen_to_boost",
                "Supply §bOxygen§r to boost.");
        provider.add("gui.gtceu.machine.large_combustion_engine.supply_liquid_oxygen_to_boost",
                "Supply §9Liquid Oxygen§r to boost.");
        provider.add("gui.gtceu.machine.large_combustion_engine.obstructed", "Engine Intakes Obstructed");
        provider.add("gui.gtceu.machine.large_combustion_engine.no_lubricant", "Lubricant Needed");
        provider.add("gui.gtceu.machine.large_combustion_engine.boost_disallowed",
                "§bUpgrade the Dynamo Hatch to enable Oxygen Boosting.");

        // Turbines

        provider.add("machine.gtceu.steam_large_turbine.tooltip", "Do not put your Head in it");
        provider.add("machine.gtceu.gas_large_turbine.tooltip", "Not a Jet Engine");
        provider.add("machine.gtceu.plasma_large_turbine.tooltip", "Plasma Energy Siphon");

        provider.add("gui.gtceu.machine.large_turbine.missing_rotor", "Missing Rotor");
        provider.add("gui.gtceu.machine.large_turbine.rotor_speed", "Rotor Speed: %s/%s RPM");
        provider.add("gui.gtceu.machine.large_turbine.rotor_durability", "Rotor Durability: %s%%");
        provider.add("gui.gtceu.machine.large_turbine.efficiency", "Turbine Efficiency: %s%%");
        provider.add("gui.gtceu.machine.large_turbine.energy_per_tick", "Energy Output: %s/%s EU/t");
        provider.add("gui.gtceu.machine.large_turbine.energy_per_tick_maxed", "Energy Output: %s EU/t");
        provider.add("gui.gtceu.machine.large_turbine.obstructed", "Turbine Face Obstructed");
        provider.add("gui.gtceu.machine.large_turbine.efficiency_tooltip",
                "Each Rotor Holder above %s adds §f10%% efficiency and multiplies EU/t by 2§r.");
        provider.add("gui.gtceu.machine.large_turbine.fuel_needed", "Consumes %s per %s ticks");

        // Fusion Reactor
        provider.add("machine.gtceu.fusion_reactor.capacity", "Maximum Energy Storage: §e%sM EU");
        provider.add("machine.gtceu.fusion_reactor.overclocking",
                "Overclocks double energy and halve duration.");
        provider.add("machine.gtceu.luv_fusion_reactor.description",
                "The Fusion Reactor MK 1 is a large multiblock structure used for fusing elements into heavier ones. It can only use LuV, ZPM, and UV Energy Hatches. For every Hatch it has, its buffer increases by 10M EU, and has a maximum of 160M.");
        provider.add("machine.gtceu.zpm_fusion_reactor.description",
                "The Fusion Reactor MK 2 is a large multiblock structure used for fusing elements into heavier ones. It can only use ZPM and UV Energy Hatches. For every Hatch it has, its buffer increases by 20M EU, and has a maximum of 320M.");
        provider.add("machine.gtceu.uv_fusion_reactor.description",
                "The Fusion Reactor MK 3 is a large multiblock structure used for fusing elements into heavier ones. It can only use UV Energy Hatches. For every Hatch it has, its buffer increases by 40M EU, and has a maximum of 640M.");
        provider.add("gui.gtceu.machine.fusion_reactor.heat", "Heat: %s EU");
        provider.add("gui.gtceu.machine.fusion_reactor.stored", "Stored: %s EU");
        provider.add("gui.gtceu.machine.fusion_reactor.capacity", "Capacity: %s EU");

        // Fluid Drilling Rig
        provider.add("machine.gtceu.fluid_drilling_rig.description",
                "Drills fluids from veins under bedrock.");
        provider.add("machine.gtceu.fluid_drilling_rig.production",
                "§eProduction Multiplier: §f%sx, %fx overclocked");
        provider.add("machine.gtceu.fluid_drilling_rig.depletion", "§bDepletion Rate: §f%s%%");
        provider.add("gui.gtceu.machine.fluid_rig.drilled_fluid", "Fluid: %s");
        provider.add("gui.gtceu.machine.fluid_rig.no_fluid_in_area", "None in Area.");
        provider.add("gui.gtceu.machine.fluid_rig.fluid_amount", "Pumping Rate: %s");
        provider.add("gui.gtceu.machine.fluid_rig.vein_depletion", "Vein Size: %s");
        provider.add("gui.gtceu.machine.fluid_rig.vein_depleted", "Vein Depleted.");

        // Bedrock Miner
        provider.add("machine.gtceu.bedrock_ore_miner.description", "Drills ores from veins under bedrock.");
        provider.add("machine.gtceu.bedrock_ore_miner.production",
                "§eProduction Multiplier: §f%sx, %fx overclocked");
        provider.add("machine.gtceu.bedrock_ore_miner.depletion", "§bDepletion Rate: §f%s%%");
        provider.add("gui.gtceu.machine.bedrock_miner.drilled_ores_list", "Ores:");
        provider.add("gui.gtceu.machine.bedrock_miner.drilled_ore_entry", " - %s");
        provider.add("gui.gtceu.machine.bedrock_miner.ore_amount", "Drilling Rate: %s");

        // Cleanroom
        provider.add("machine.gtceu.cleanroom.tooltip.hold_ctrl",
                "Hold CTRL to show additional Structure Information");
        provider.add("machine.gtceu.cleanroom.tooltip.ae2.channels",
                "Send up to §f8 AE2 Channels §rthrough §fHulls§r in the walls.");
        provider.add("machine.gtceu.cleanroom.tooltip.ae2.no_channels",
                "Send §rAE2 Networks§r through §fHulls§r in the walls.");
        provider.add("gui.gtceu.machine.cleanroom.clean_state", "Status: §aCLEAN");
        provider.add("gui.gtceu.machine.cleanroom.dirty_state", "Status: §4CONTAMINATED");
        provider.add("gui.gtceu.machine.cleanroom.clean_amount", "Cleanliness: §r%s%%");

        // Power Substation
        provider.add("gui.gtceu.machine.power_substation.stored", "Stored: %s §rEU");
        provider.add("gui.gtceu.machine.power_substation.capacity", "Capacity: %s §rEU");
        provider.add("gui.gtceu.machine.power_substation.passive_drain", "Passive Drain: %s §rEU/t");
        provider.add("gui.gtceu.machine.power_substation.average_in", "Avg. Input: %s §rEU/t");
        provider.add("gui.gtceu.machine.power_substation.average_in_hover",
                "The average inserted EU into the Power Substation's internal energy bank");
        provider.add("gui.gtceu.machine.power_substation.average_out", "Avg. Output: %s §rEU/t");
        provider.add("gui.gtceu.machine.power_substation.average_out_hover",
                "The average extracted EU out of the Power Substation's internal energy bank");
        provider.add("gui.gtceu.machine.power_substation.time_to_fill", "Time to fill: %s");
        provider.add("gui.gtceu.machine.power_substation.time_to_drain", "Time to drain: %s");
        provider.add("gui.gtceu.machine.power_substation.time_forever", "Forever");

        // Active Transformer
        provider.addMultiLang("machine.gtceu.active_transformer.tooltip",
                "Transformers: Lasers in Disguise",
                "Can combine any number of Energy §fInputs§r into any number of Energy §fOutputs§r.",
                "Can transmit power at incredible distance with",
                " Lasers.");
        provider.add("gui.gtceu.machine.active_transformer.average_in", "§bAvg. Input: %s");
        provider.add("gui.gtceu.machine.active_transformer.average_out", "§bAvg. Output: %s");
        provider.add("gui.gtceu.machine.active_transformer.max_input", "§aMax Input: %s");
        provider.add("gui.gtceu.machine.active_transformer.max_output", "§cMax Output: %s");
        provider.add("gui.gtceu.machine.active_transformer.danger_enabled", "§c§bDANGER: Explosive");

        // Research Station
        provider.add("machine.gtceu.research_station.description",
                "The Research Station is a multiblock structure used for researching much more complex Assembly Line Research Data. Any Research requiring a Data Orb or Data Module must be scanned in the Research Station. Requires Compute Work Units (CWU/t) to research recipes, which is supplied by High Performance Computing Arrays (HPCAs).");
        provider.add("gui.gtceu.machine.research_station.researching", "Researching.");

        // Data Bank
        provider.add("gui.gtceu.machine.data_bank.working", "Providing data.");
        provider.add("gui.gtceu.machine.data_bank.error_power", "Power low, no data provided!");
        // Computation
        provider.add("gui.gtceu.machine.network_switch.non_bridging", "Non-bridging connection found");
        provider.add("gui.gtceu.machine.network_switch.non_bridging.detailed",
                "A Reception Hatch is linked to a machine which cannot bridge");

        // HPCA
        provider.add("gui.gtceu.machine.hpca.computation", "Providing: %s");
        provider.add("gui.gtceu.machine.hpca.energy", "Using: %s / %s EU/t (%s)");
        provider.add("gui.gtceu.machine.hpca.temperature", "Temperature: %s");
        provider.add("gui.gtceu.machine.hpca.cooling_demand", "Cooling Demand: %s / %s");

        provider.add("gui.gtceu.machine.hpca.hover_for_info", "Hover for details");
        provider.add("gui.gtceu.machine.hpca.error_damaged", "Damaged component in structure!");
        provider.add("gui.gtceu.machine.hpca.error_temperature",
                "Temperature above 100C, components may be damaged!");
        provider.add("gui.gtceu.machine.hpca.warning_temperature",
                "Temperature above 50C, components may be damaged at 100C!");
        provider.add("gui.gtceu.machine.hpca.warning_temperature_active_cool", "Fully utilizing active coolers");
        provider.add("gui.gtceu.machine.hpca.warning_structure_header", "Structure Warnings:");
        provider.add("gui.gtceu.machine.hpca.warning_multiple_bridges",
                "- Multiple bridges in structure (provides no additional benefit)");
        provider.add("gui.gtceu.machine.hpca.warning_no_computation", "- No computation providers");
        provider.add("gui.gtceu.machine.hpca.warning_low_cooling", "- Not enough cooling");
        provider.add("gui.gtceu.machine.hpca.warning_power",
                "Power low, CWU generation halted!");
        provider.add("gui.gtceu.machine.hpca.info.max_computation", "Max CWU/t: %s");
        provider.add("gui.gtceu.machine.hpca.info.max_cooling_demand", "Cooling Demand: %s");
        provider.add("gui.gtceu.machine.hpca.info.max_cooling_available", "Cooling Available: %s");
        provider.add("gui.gtceu.machine.hpca.info.max_coolant_required", "Coolant Needed: %s");
        provider.add("gui.gtceu.machine.hpca.info.coolant_name", "PCB Coolant");
        provider.add("gui.gtceu.machine.hpca.info.bridging_enabled", "Bridging Enabled");
        provider.add("gui.gtceu.machine.hpca.info.bridging_disabled", "Bridging Disabled");

        // Multiblock Tanks
        provider.add("machine.gtceu.multiblock.tank.tooltip",
                "Fill and drain through the controller or tank valves.");
        provider.add("machine.gtceu.tank_valve.tooltip",
                "Use to fill and drain multiblock tanks. Auto outputs when facing down.");
        provider.add("machine.gtceu.fluid_tank.max_multiblock", "Max Multiblock Size: %sx%sx%s");
    }

    private static void generateCustomMultiblockPartLang(GTLangProvider provider) {
        // Maintenance Hatch
        provider.add("machine.gtceu.maintenance_hatch.tooltip", "For maintaining Multiblocks");
        provider.addMultiLang("machine.gtceu.maintenance_hatch_configurable.tooltip",
                "For finer control over Multiblocks", "Starts with no Maintenance problems!");
        provider.add("machine.gtceu.maintenance_hatch_full_auto.tooltip",
                "For automatically maintaining Multiblocks");
        provider.addMultiLang("machine.gtceu.maintenance_hatch_cleanroom_auto.tooltip",
                "For automatically maintaining Multiblocks with Cleaning!", "Cleans as:");
        provider.add("machine.gtceu.maintenance_hatch_tool_slot.tooltip",
                "Click slot with empty hand when required tools are in inventory to solve problems");
        provider.add("machine.gtceu.maintenance_hatch_tape_slot.tooltip", "Insert Tape to prevent problems");
        provider.add("gui.gtceu.machine.maintenance.configurable_duration", "Duration: %fx");
        provider.add("gui.gtceu.machine.maintenance.configurable_duration.unchanged_description",
                "Recipes will run at normal speed. Change configuration to update.");
        provider.add("gui.gtceu.machine.maintenance.configurable_duration.changed_description",
                "Recipes will run with %fx duration, applied before overclocking.");
        provider.add("gui.gtceu.machine.maintenance.configurable_duration.modify", "Modify Duration:");
        provider.add("gui.gtceu.machine.maintenance.configurable_time", "Time between maintenance: %sx");
        provider.add("gui.gtceu.machine.maintenance.configurable_time.unchanged_description",
                "Maintenance problems will occur at normal rate. Change configuration to update.");
        provider.add("gui.gtceu.machine.maintenance.configurable_time.changed_description",
                "Maintenance problems will occur at %sx the normal rate.");

        // Muffler Hatch
        provider.addMultiLang("machine.gtceu.muffler_hatch.tooltip", "Recovers waste from machines",
                "DO NOT OBSTRUCT THE OUTPUT!");
        provider.add("gui.gtceu.machine.muffler.recovery_chance", "§bRecovery Chance: §f%s%%");

        // Parallel Hatch
        provider.add("machine.gtceu.parallel_hatch.display", "Adjust the maximum parallel of the multiblock");
        provider.add("machine.gtceu.parallel_hatch.tooltip", "Allows running up to %s recipes in parallel.");
        provider.add("gui.gtceu.supports_parallel", "Can parallelize with Parallel Control Hatches.");
        provider.add("gui.gtceu.machine.parallel_hatch.parallels", "Parallels");

        // Item/Fluid Hatches
        provider.add("machine.gtceu.item_bus.import.tooltip", "Item Input for Multiblocks");
        provider.add("machine.gtceu.item_bus.export.tooltip", "Item Output for Multiblocks");
        provider.add("gui.gtceu.item_bus.output_filter_slot", "Filters the items which may be output into this bus.");

        provider.add("machine.gtceu.fluid_hatch.import.tooltip", "Fluid Input for Multiblocks");
        provider.add("machine.gtceu.fluid_hatch.export.tooltip", "Fluid Output for Multiblocks");
        provider.add("gui.gtceu.fluid_hatch.output_filter_slot", "Filters the fluids which may be output into this hatch.");

        /// ME linked machines

        provider.add("gui.gtceu.machine.me_part.network.online", "Network Status: §2Online");
        provider.add("gui.gtceu.machine.me_part.network.offline", "Network Status: §4Offline");
        provider.add("gui.gtceu.machine.me_output.waiting_list", "Sending Queue:");
        provider.add("gui.gtceu.machine.me_output.waiting_list_empty", "Sending Queue: §2Empty");
        provider.add("gui.gtceu.machine.me_input.config_slot", "§fConfig Slot");
        provider.add("gui.gtceu.machine.me_input.config_slot.set", "Click to §bset/select§r config slot.");
        provider.add("gui.gtceu.machine.me_input.config_slot.scroll", "Scroll wheel to §achange§r config amount.");
        provider.add("gui.gtceu.machine.me_input.config_slot.remove", "Right click to §4clear§r config slot.");
        provider.add("gui.gtceu.machine.me_input.config_slot.set_only", "Click to §bset§r config slot.");
        provider.add("gui.gtceu.machine.me_input.config_slot.auto_pull_managed", "§4Disabled:§r Managed by Auto-Pull");
        provider.add("gui.gtceu.machine.me_input.auto_pull", "Click to toggle automatic item pulling from ME");

        // Pattern Buffer/Proxy
        provider.add("gui.gtceu.machine.pattern_buffer.proxy_bind",
                "Binding to a Pattern Buffer at %s %s %s");

        provider.add("gui.gtceu.machine.pattern_buffer.shared_inventory.title", "Shared Item Inventory");
        provider.add("gui.gtceu.machine.pattern_buffer.shared_inventory.desc.0",
                "Shares inserted items with all patterns within buffer!");
        provider.add("gui.gtceu.machine.pattern_buffer.shared_inventory.desc.1",
                "Allows powerful automation by storing catalysts.");
        provider.add("gui.gtceu.machine.pattern_buffer.shared_tank.title", "Shared Tank Inventory");
        provider.add("gui.gtceu.machine.pattern_buffer.shared_tank.desc.0",
                "Shares inserted fluids with all patterns within buffer!");
        provider.add("gui.gtceu.machine.pattern_buffer.rename", "Rename Pattern Buffer");
        provider.add("gui.gtceu.machine.pattern_buffer.refund", "Return Stored Contents to AE2");

        // ME Hatches
        provider.add("machine.gtceu.me.item_export.tooltip", "Stores items directly into an ME network.");
        provider.add("machine.gtceu.me.fluid_export.tooltip", "Stores fluids directly into an ME network.");
        provider.add("machine.gtceu.me.fluid_import.tooltip",
                "Fetches fluids from an ME network automatically.");
        provider.add("machine.gtceu.me.item_import.tooltip", "Fetches items from an ME network automatically.");
        provider.add("machine.gtceu.me.export.tooltip",
                "Has infinite capacity before connecting to ME network.");

        provider.add("gui.gtceu.machine.me_hatch.request_slot", "Request Slot");
        provider.add("gui.gtceu.machine.me_hatch.slot_controls", "Left-click to modify amount, right-click to clear.");

        // ME Stocking
        provider.addMultiLang("machine.gtceu.me.stocking_item.tooltip", "Retrieves items directly from the ME network",
                "Keeps 16 item types in stock",
                "Auto-Pull from ME mode will automatically stock the first 16 items in the ME system, updated every 5 seconds.");
        provider.addMultiLang("machine.gtceu.me.stocking_fluid.tooltip",
                "Retrieves fluids directly from the ME network", "Keeps 16 fluid types in stock",
                "Auto-Pull from ME mode will automatically stock the first 16 fluids in the ME system, updated every 5 seconds.");

        provider.add("gui.gtceu.machine.me_stocking.auto_pull.toggle", "Toggle Auto-Pull");
        provider.add("gui.gtceu.me_stocking.auto_pull.info",
                "Auto-Pull will automatically stock the first 16 items/fluids in the ME system.");
        provider.add("gui.gtceu.machine.me_stocking.auto_pull.enabled",
                "Auto-Pull Enabled");
        provider.add("gui.gtceu.machine.me_stocking.auto_pull.disabled",
                "Auto-Pull Disabled");

        provider.add("gui.gtceu.machine.me.stocking.min_stack_size", "Min Stack Size");
        provider.add("gui.gtceu.machine.me.stocking.ticks_per_cycle_tooltip",
                "The minimum amount of an item/fluid required for it to be stocked.");
        provider.add("gui.gtceu.machine.me.stocking.ticks_per_cycle",
                "Ticks Per Cycle");
        provider.add("gui.gtceu.machine.me.stocking.ticks_per_cycle_tooltip",
                "How often the stocking hatch will attempt to pull more content.");

        provider.add("gui.gtceu.machine.me.stocking.stocking_settings", "Stocking Settings");

        provider.add("gui.gtceu.machine.me.stocking_adv.min_item_count_title",
                "Min. Item Count");
        provider.add("gui.gtceu.machine.me.stocking_adv.min_fluid_count_title",
                "Min. Fluid Count");
        provider.add("gui.gtceu.machine.me.stocking_adv.min_item_count",
                "Minimum Item Stack Size for Automated Pulling");
        provider.add("gui.gtceu.machine.me.stocking_adv.min_fluid_count",
                "Minimum Fluid Stack Size for Automated Pulling");
        provider.add("gui.gtceu.machine.me.stocking_adv.ticks_per_cycle",
                "Delay between item list updates");
        provider.add("gui.gtceu.machine.me.stocking_adv.title",
                "Configure Automatic Stocking");

        // ME Data Stick Behavior
        provider.add("machine.gtceu.me.copy_paste.tooltip",
                "Sneak right-click with Data Stick to copy settings, right-click to apply");
        provider.add("machine.gtceu.me.import_copy_settings",
                "Saved settings to Data Stick");
        provider.add("machine.gtceu.me.import_paste_settings",
                "Applied settings from Data Stick");
        provider.add("machine.gtceu.me.item_import.data_stick.name",
                "ME Input Bus Configuration Data");
        provider.add("machine.gtceu.me.fluid_import.data_stick.name",
                "ME Input Hatch Configuration Data");

        // Dual Hatch
        provider.add("machine.gtceu.dual_hatch.import.tooltip", "Item and Fluid Input for Multiblocks");
        provider.add("machine.gtceu.dual_hatch.export.tooltip", "Item and Fluid Output for Multiblocks");

        // Energy Hatch
        provider.add("machine.gtceu.energy_hatch.input.tooltip", "Energy Input for Multiblocks");
        provider.add("machine.gtceu.energy_hatch.input_hi_amp.tooltip",
                "Multiple Ampere Energy Input for Multiblocks");
        provider.add("machine.gtceu.substation_hatch.input.tooltip", "Energy Input for the Power Substation");
        provider.add("machine.gtceu.energy_hatch.output.tooltip", "Energy Output for Multiblocks");
        provider.add("machine.gtceu.energy_hatch.output_hi_amp.tooltip",
                "Multiple Ampere Energy Output for Multiblocks");
        provider.add("machine.gtceu.substation_hatch.output.tooltip", "Energy Output for the Power Substation");

        // Rotor Holder
        provider.addMultiLang("machine.gtceu.rotor_holder.tooltip", "Rotor Holder for Multiblocks",
                "Holds Rotor in place so it will not fly away");

        // Object Holder
        provider.addMultiLang("gui.gtceu.machine.object_holder.holder_slot", "Data Item Slot", "Accepts §6Data Items§r.");

        // Data Hatches
        provider.addMultiLang("machine.gtceu.data_access_hatch.tooltip", "Data Access for Multiblocks",
                "Adds §a%s§r slots for Data Items");
        provider.add("gui.gtceu.machine.data_access_hatch.missing_research", "Missing Required Research");
        provider.add("machine.gtceu.data_receiver_hatch.tooltip", "Research Data Input for Multiblocks");
        provider.add("machine.gtceu.data_transmitter_hatch.tooltip", "Research Data Output for Multiblocks");

        // Computation Hatches
        provider.add("machine.gtceu.computation_transmitter_hatch.tooltip",
                "Computation Data Output for Multiblocks");
        provider.add("machine.gtceu.computation_receiver_hatch.tooltip",
                "Computation Data Input for Multiblocks");

        // HPCA Parts
        provider.add("machine.gtceu.hpca_component.tooltip.upkeep_eut", "§eUpkeep Energy: %s");
        provider.add("machine.gtceu.hpca_component.tooltip.max_eut", "§6Max Energy: %s");
        provider.add("machine.gtceu.hpca_component.tooltip.cooler_passive", "§bCooler Type: §fPassive");
        provider.add("machine.gtceu.hpca_component.tooltip.cooler_active", "§bCooler Type: §fActive");
        provider.add("machine.gtceu.hpca_component.tooltip.cooler_cooling", "§aProvides: §f%s Cooling");
        provider.add("machine.gtceu.hpca_component.tooltip.cooler_active_coolant",
                "§cRequires up to: %s %s");
        provider.add("machine.gtceu.hpca_component.tooltip.computation_cwut", "§9Computation: %s");
        provider.add("machine.gtceu.hpca_component.tooltip.computation_cooling", "§cRequires up to: §f%s Cooling");
        provider.add("machine.gtceu.hpca_component.tooltip.bridge",
                "Allows §fHPCA§r to connect to §fNetwork Switches§r");
        provider.add("machine.gtceu.hpca_component.tooltip.damaged", "Can be damaged by HPCA overheating!");

        provider.add("machine.gtceu.hpca.empty_component.tooltip", "Just for filling space");
        provider.add("machine.gtceu.hpca.heat_sink_component.tooltip", "Free cooling! Is anything free?");
        provider.add("machine.gtceu.hpca.active_cooler_component.tooltip", "Less free, more effective cooling");
        provider.add("machine.gtceu.hpca.computation_component.tooltip", "Baby's first computation");
        provider.add("machine.gtceu.hpca.advanced_computation_component.tooltip", "Computation big leagues");
        provider.add("machine.gtceu.hpca.bridge_component.tooltip",
                "So that's where the \"Array\" in HPCA comes from");

        provider.add("machine.gtceu.hpca.computation_component.damaged.name",
                "Damaged HPCA Computation Component");
        provider.add("machine.gtceu.hpca.computation_component.damaged.tooltip", "Free recyclable materials");
        provider.add("machine.gtceu.hpca.advanced_computation_component.damaged.name",
                "Damaged HPCA Advanced Computation Component");
        provider.add("machine.gtceu.hpca.advanced_computation_component.damaged.tooltip",
                "It only cost an arm and a leg");

        // Passthrough Hatch
        provider.add("machine.gtceu.passthrough_hatch_item.tooltip", "Sends Items from one Side to the other");
        provider.add("machine.gtceu.passthrough_hatch_fluid.tooltip",
                "Sends Fluids from one Side to the other");

        // Laser Hatches
        provider.add("machine.gtceu.laser_hatch.source.tooltip", "Transmitting power at distance");
        provider.add("machine.gtceu.laser_hatch.target.tooltip", "Receiving power from distance");
        provider.add("machine.gtceu.laser_hatch.both.tooltip", "§cLaser Cables must be in a straight line!§r");
    }

    private static void generateCentralMonitorGuiLang(GTLangProvider provider) {
        provider.add("gui.gtceu.machine.central_monitor.low_power", "Low Power");
        provider.add("gui.gtceu.machine.central_monitor.height", "Screen Height:");
        provider.add("gui.gtceu.machine.central_monitor.width", "Screen Width: %s");
        provider.add("gui.gtceu.machine.central_monitor.height_modify", "Modify Height: %s");
        provider.add("machine.gtceu.central_monitor.tooltip", "But can it run Doom?");

        provider.add("gui.gtceu.machine.central_monitor.pause",
                "Pause placeholder execution. Text won't be updated, and code won't be run.");
        provider.add("gui.gtceu.machine.central_monitor.resume", "Unpause placeholder execution.");
        provider.add("gui.gtceu.machine.central_monitor.update_once",
                "Update text and run all placeholders in it exactly once.");

        provider.add("tooltip.gtceu.wireless_transmitter_bind",
                "Binding to a transmitter cover at %s %s %s facing %s in %s");
        provider.add("tooltip.gtceu.computer_monitor_config", "Storing computer monitor cover configuration data");
        provider.add("tooltip.gtceu.computer_monitor_data", "Storing data: %s");
        provider.addMultiLang("placeholder.gtceu.energy",
                "Returns the amount of energy stored.",
                "Usage:",
                "  {energy} -> the amount of energy stored");
        provider.addMultiLang("placeholder.gtceu.energyCapacity",
                "Returns the max amount of energy that can be stored",
                "Usage:",
                "{energyCapacity} -> the energy capacity");
        provider.addMultiLang("placeholder.gtceu.itemCount",
                "Returns the amount of items (can be filtered).",
                "Usage:",
                "  {itemCount} -> total item amount",
                "  {itemCount <item_id>} -> amount of items with ids equal to item_id",
                "  {itemCount filter <slot_id>} -> amount of items matching filter in specified slot of this cover");
        provider.addMultiLang("placeholder.gtceu.calc",
                "Returns the result of a math function or operation.",
                "Usage:",
                "  {calc <any_string>} -> any_string",
                "  {calc <round|floor|ceil|sqrt|~> <arg>} -> the result of the specified operation",
                "  {calc <first_arg> <+|-|*|/|//|>>|<<|%> <second_arg>} -> the result of the specified operation");
        provider.addMultiLang("placeholder.gtceu.if",
                "Returns one of the arguments depending on the condition. The condition is considered true if it is not an empty string and is not equal to 0.",
                "Usage:",
                "  {if <condition> <returned_if_true> [returned_if_false]}");
        provider.addMultiLang("placeholder.gtceu.obf",
                "Returns the text from the first argument, obfuscated.",
                "Usage:",
                "  {obf <text>} -> obfuscated text");
        provider.addMultiLang("placeholder.gtceu.underline",
                "Returns the text from the first argument, underlined",
                "Usage:",
                "  {underline <text>} -> underlined text");
        provider.addMultiLang("placeholder.gtceu.strike",
                "Returns the text from the first text, displaying it as if it was crossed out",
                "Usage:",
                "  {strike <text>} -> crossed-out text");
        provider.addMultiLang("placeholder.gtceu.color",
                "Returns the text from the second argument, colored with the color from the first argument. All default minecraft chat colors can be used.",
                "Usage:",
                "  {color <color> <text>} -> colored text");
        provider.addMultiLang("placeholder.gtceu.tick",
                "Returns the amount of ticks passed from when this cover was placed.",
                "Usage:",
                "  {tick} -> the amount of ticks");
        provider.addMultiLang("placeholder.gtceu.block", "Returns the block symbol (█).",
                "Usage:",
                "  {block} -> '█'");
        provider.addMultiLang("placeholder.gtceu.repeat",
                "Returns the text from the second arguments, repeated the amount of times specified in the first argument.",
                "Usage:",
                "  {repeat <amount> <text>} -> text repeated the specified amount of times");
        provider.addMultiLang("placeholder.gtceu.random",
                "Returns a random number in the specified interval (inclusive).",
                "Usage:",
                "  {random <min> <max>} -> a random number between min and max (inclusive)");
        provider.addMultiLang("placeholder.gtceu.select",
                "Returns the argument at the specified index (starting from 0)",
                "Usage:",
                "  {select <index> [arg1] [arg2] [arg3] ... -> argument at the specified index");
        provider.addMultiLang("placeholder.gtceu.redstone",
                "Returns the redstone signal strength or sets the redstone output strength",
                "Usage:",
                "  {redstone get <up|down|north|south|east|west>} -> redstone signal strength (0-15) at the specified side",
                "  {redstone get link <slot_index> <freq_slot_index>} -> redstone signal strength of a Create redstone link frequency specified by a linked controller in slot #slot_index. freq_slot_index is the index of the frequency inside the controller (from left to right, 0-6)",
                "  {redstone set <power>} -> empty string, sets the redstone output strength from this cover's side",
                "  {redstone set link <slot_index> <freq_slot_index> <power>} -> empty string, broadcasts the specified redstone power on the specified Create redstone link frequency");
        provider.addMultiLang("placeholder.gtceu.fluidCount",
                "Returns the amount of fluids (can be filtered).",
                "Usage:",
                "  {fluidCount [fluidId]} -> the amount of all fluids, or the fluid with fluidId if specified");
        provider.addMultiLang("placeholder.gtceu.displayTarget",
                "Returns the specified line that was transmitted to this cover using a display link.",
                "Usage:",
                "  {displayTarget <line_number>} -> the text on the specified line (line number is 1-100)");
        provider.addMultiLang("placeholder.gtceu.previousText",
                "Returns the text that was previously displayed by this cover at the specified line (before line-wrapping).",
                "Usage:",
                "  {previousText <line>} -> the text previously displayed on the specified line (index starts at 1)");
        provider.addMultiLang("placeholder.gtceu.ae2itemCount",
                "Same as itemCount, but counts items in the ME network of the block this cover is attached to.",
                "Note that counting by filter or all items may cause lag!",
                "Usage:",
                "  {itemCount} -> total item amount",
                "  {itemCount <item_id>} -> amount of items with ids equal to item_id",
                "  {itemCount filter <slot_id>} -> amount of items matching filter in specified slot of this cover");
        provider.addMultiLang("placeholder.gtceu.ae2fluidCount",
                "Same as fluidCount, but counts items in the ME network of the block this cover is attached to.",
                "Note that counting all fluids may cause lag!",
                "Usage:",
                "  {fluidCount [fluidId]} -> the amount of all fluids, or the fluid with fluidId if specified");
        provider.addMultiLang("placeholder.gtceu.progress",
                "Returns the progress of the currently running recipe of the block this cover is attached to.",
                "Note that progress is an integer between 0 and {maxProgress}",
                "Usage:",
                "  {progress} -> the progress of the currently running recipe");
        provider.addMultiLang("placeholder.gtceu.maxProgress",
                "Returns the maximum progress of the currently running recipe of the block this cover is attached to.",
                "Example: 'Progress: {calc {calc {progress} / {maxProgress}} * 100}%'",
                "Usage:",
                "  {maxProgress} -> the max progress of the currently running recipe");
        provider.addMultiLang("placeholder.gtceu.maintenance",
                "Returns a 1 if there are maintenance problems in the block the cover is attached to, 0 otherwise.",
                "Example: 'Maintenance status: {if {maintenance} FIXING\\ REQUIRED OK}'",
                "Usage:",
                "  {maintenance} -> whether there are maintenance problems");
        provider.addMultiLang("placeholder.gtceu.active",
                "Returns a 1 if the block the cover is attached to is currently running a recipe, 0 otherwise.",
                "Usage:",
                "  {active} -> whether there's a currently running recipe");
        provider.addMultiLang("placeholder.gtceu.voltage",
                "Returns the voltage in the wire/cable the cover is on.",
                "Usage:",
                "  {voltage} -> the voltage in the wire/cable");
        provider.addMultiLang("placeholder.gtceu.amperage",
                "Returns the amperage in the wire/cable the cover is on.",
                "Usage:",
                "  {amperage} -> the amperate in the wire/cable");
        provider.addMultiLang("placeholder.gtceu.ae2energy",
                "Returns the energy currently stored in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2energy} -> the energy in the ME network (in AE units)");
        provider.addMultiLang("placeholder.gtceu.ae2maxPower",
                "Returns the energy capacity of the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2maxPower} -> the energy capacity of the ME network");
        provider.addMultiLang("placeholder.gtceu.ae2powerUsage",
                "Returns the energy consumption of the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2powerUsage} -> the energy consumption of the ME network");
        provider.addMultiLang("placeholder.gtceu.ae2spatial",
                "Returns information about spatial I/O in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2spatial power} -> the amount of power required to initiate spatial I/O",
                "  {ae2spatial efficiency} -> the efficiency of the Spatial Containment Structure (SPS)",
                "  {ae2spatial size<X|Y|Z>} -> the size of the SPS along the specified axis (example: 'Size: {sizeX}x{sizeY}x{sizeZ}')");
        provider.addMultiLang("placeholder.gtceu.ae2crafting",
                "Returns information about auto-crafting in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2crafting get amount} -> the amount of crafting CPUs in the ME network",
                "  {ae2crafting get <index> storage} -> the amount of crafting storage the specified CPU has",
                "  {ae2crafting get <index> threads} -> the amount of co-processors the specified CPU has",
                "  {ae2crafting get <index> name} -> the name of the specified crafting CPU",
                "  {ae2crafting get <index> selectionMode} -> the selection mode of the specified crafting CPU (used for manual, automatic or both requests)",
                "  {ae2crafting get <index> amount} -> the amount of the item that was requested, or 0 if the CPU is idle",
                "  {ae2crafting get <index> item} -> the display name of the item that was requested, or 0 if the CPU is idle",
                "  {ae2crafting get <index> progress} -> the crafting job progress, or 0 if the CPU is idle",
                "  {ae2crafting get <index> time} -> the amount of time elapsed from the start of the craft (in nanoseconds), or 0 if the CPU is idle");
        provider.addMultiLang("placeholder.gtceu.count",
                "Returns how many of the provided arguments are equal to the first (compared as strings, so \"0\" != \"0.0\")",
                "Usage:",
                "  {count <arg1> [arg2] [arg3] [arg4] ...} -> the amount of arguments that are equal to the first");
        provider.addMultiLang("placeholder.gtceu.data",
                "Stores or retrieves some data from a data item (data stick/orb/module) in one of the slots.",
                "If you leave the <index> argument empty, it will be replaced with the value p (p is an integer from 0 to (capacity - 1) that is stored in the data item nbt).",
                "If the slot argument is equal to 0, this placeholder will manipulate the data stick that is currently targeted by this text module inside a data hatch.",
                "Usage:",
                "  {data get <slot> <index>} -> the data stored in the item in the specified slot",
                "  {data set <slot> <index> <value>} -> sets the data stored in the item in the specified slot, returns an empty string",
                "  {data getp <slot>} -> p",
                "  {data setp <slot> <value>} -> sets p, returns an empty string",
                "  {data inc <slot>} -> increments p by 1, if p becomes more than or equal to capacity, sets p to 0",
                "  {data dec <slot>} -> decrements p by 1, if p becomes less than 0, sets p to (capacity - 1)");
        provider.addMultiLang("placeholder.gtceu.combine",
                "Combines all of it's arguments into a single string (by escaping all spaces between the arguments)",
                "Example: {combine abc def ghi jkl mno} -> \"abc\\ def\\ ghi\\ jkl\\ mno\"",
                "Usage:",
                "  {combine [arg1] [arg2] [arg3] ...} -> a string that will be treated as a single argument in further placeholders");
        provider.addMultiLang("placeholder.gtceu.nbt",
                "Returns the nbt data of the item in the specified slot",
                "Usage:",
                "  {nbt <slot> [key1] [key2] [key3] ...} -> item_nbt[key1][key2][key3][...]");
        provider.addMultiLang("placeholder.gtceu.toChars",
                "Returns the characters of the provided string with spaces between them",
                "Example: {toChars example} -> 'e x a m p l e'",
                "Usage:",
                "  {toChars <arg>} -> characters");
        provider.addMultiLang("placeholder.gtceu.toAscii",
                "Returns the ASCII code of the provided character",
                "Usage:",
                "  {toAscii <character>} -> ASCII code of the character");
        provider.addMultiLang("placeholder.gtceu.fromAscii",
                "Returns the character represented by the provided ASCII code",
                "Usage:",
                "  {fromAscii <char_code>} -> a character");
        provider.addMultiLang("gui.gtceu.cover.computer_monitor.placeholder_reference",
                "All placeholders:",
                "(hover for more info)");
        provider.addMultiLang("placeholder.gtceu.subList",
                "Returns arguments from with indexes from l (inclusive) to r (exclusive) (starting from 0)",
                "Usage:",
                "  {subList <left> <right> [arg0] [arg1] ...} -> all arguments with indexes from l to r separated by spaces");
        provider.addMultiLang("placeholder.gtceu.cmp",
                "Returns a 1 or 0 based on the expression in it's arguments",
                "Usage:",
                "  {cmp <a> <operator> <b>} -> 1 or 0, operator is one of >, <, >=, <=, ==, !=");
        provider.addMultiLang("placeholder.gtceu.bf",
                "Usage:",
                "  {bf <data_item_slot_index> <code>} -> empty string");
        provider.addMultiLang("placeholder.gtceu.cmd",
                "Executes Minecraft commands and returns their output.",
                "Requires a data item bound to a player, bind any data item to yourself by right-clicking with it.",
                "Usage:",
                "  {cmd <slot_index> <command>} -> command output");
        provider.addMultiLang("placeholder.gtceu.tm",
                "Returns the ™ symbol",
                "Usage:",
                "  {tm} -> the ™ symbol");
        provider.addMultiLang("placeholder.gtceu.formatInt",
                "Returns a string representation of the provided integer",
                "Example: {formatInt 1236457} -> 1.24M",
                "Usage:",
                "  {formatInt <arg>} -> string representation of the int");
        provider.addMultiLang("placeholder.gtceu.click",
                "Returns whether the targeted advanced monitor was clicked before the current tick",
                "Usage:",
                "  {click} -> \"1\" if the targeted advanced monitor was clicked, \"0\" otherwise",
                "  {click x} -> the x position of the last click (between 0 and 1)",
                "  {click y} -> the y position of the last click (between 0 and 1)");
        provider.addMultiLang("placeholder.gtceu.ender",
                "Interacts with ender link covers",
                "Can interact with private channels if provided with a data item bound to a player",
                "Usage:",
                "  {ender item <channel> [player_data_item_slot]} -> item count",
                "  {ender itemPull <channel> [player_data_item_slot]} -> pull 1 item from the ender link's buffer",
                "  {ender itemPush <channel> [player_data_item_slot]} -> push 1 item to the ender link's buffer",
                "  {ender itemId <channel> [player_data_item_slot]} -> the id of the item in the ender link's buffer (ex. \"26 minecraft:dirt\")",
                "  {ender fluid <channel> [player_data_item_slot]} -> fluid count",
                "  {ender redstone <channel> [player_data_item_slot] -> redstone signal level",
                "  {ender redstone <channel> <player_data_item_slot> <signal> -> sets the redstone signal outputed to the ender redstone link, returns empty string",
                "The player_data_item_slot argument may be left empty (not 0, empty string)");
        provider.addMultiLang("placeholder.gtceu.eval",
                "Returns the result of evaluating the provided string which may placeholders",
                "Usage:",
                "  {eval abcdefg} -> abcdefg",
                "  {eval \"repeating a: {repeat 5 \\\"a \\\"}\" -> repeating a: a a a a a ",
                "  {eval \\\"\"{some random text}\"\\\" -> {some random text}",
                "  {eval \"text \"\\\"\"{something with spaces}\"\\\"\" more text\" -> text {something with spaces} more text");
        provider.addMultiLang("placeholder.gtceu.module",
                "Renders the module in the specified slot onto the central monitor (does not work in a cover)",
                "Usage:",
                "  {module <slot> <x> <y>} -> empty string");
        provider.addMultiLang("placeholder.gtceu.setImage",
                "Sets the image URL in an image module in the specified slot",
                "Usage:",
                "  {setImage <slot> <url>} -> empty string");
        provider.addMultiLang("placeholder.gtceu.rect",
                "Draws a rectangle at the specified position with the specified coordinates and size",
                "Usage:",
                "  {rect <x> <y> <width> <height> <colorARGB>} -> empty string",
                "  {rect 0.5 0.25 2 1 0xFFFFFFFF} -> draws a white rectangle at (0.5, 0.25) with the size (2, 1)");
        provider.addMultiLang("placeholder.gtceu.quad",
                "Draws a quad (must specify parameters for all 4 vertices)",
                "Usage:",
                "  {quad <x1> <y1> <x2> <y2> <x3> <y3> <x4> <y4> <color1> <color2> <color3> <color4>} -> empty string");
        provider.addMultiLang("placeholder.gtceu.item",
                "Returns the amount and id of the item in a specified slot",
                "Usage:",
                "  {item <slot>} -> \"31 minecraft:diamond\" (for example)");
        provider.addMultiLang("placeholder.gtceu.bufferText",
                "Returns the text from a buffer accessible by ComputerCraft",
                "Usage:",
                "  {bufferText <line>} -> text from the buffer on the specified line (line is 1-100)");
        provider.addMultiLang("placeholder.gtceu.blockNbt",
                "Returns the NBT of the block entity",
                "Usage:",
                "  {blockNbt} -> full block entity nbt",
                "  {blockNbt [key1] [key2] ...} -> part of the nbt");
        provider.addMultiLang("placeholder.gtceu.targetSlot",
                "Returns the index of the targeted data hatch slot",
                "Usage:",
                "  {targetSlot} -> <slot> (from 1 to 4/9/16)");
        provider.addMultiLang("placeholder.gtceu.setTargetSlot",
                "Sets the index of the targeted data hatch slot.",
                "The change will take effect immediately after this placeholder executes.",
                "(Further placeholders will reference the new target)",
                "Usage:",
                "  {setTargetSlot <slot>} -> empty string");

        provider.add("gui.gtceu.cover.computer_monitor.update_interval", "Update interval (in ticks)");
        provider.add("gui.gtceu.cover.computer_monitor.edit_blank_placeholders", "Edit blank placeholders");
        provider.add("gui.gtceu.cover.computer_monitor.edit_displayed_text", "Edit displayed text");
        provider.add("gui.gtceu.machine.central_monitor.text_scale", "Text scale");
        provider.add("gui.gtceu.machine.central_monitor.group", "Group: %s");
        provider.add("gui.gtceu.machine.central_monitor.group_default_name", "Group #%s");
        provider.add("gui.gtceu.machine.central_monitor.none", "none");
        provider.add("gui.gtceu.machine.central_monitor.size", "Size: (%s+1+%s)x(%s+1+%s)");
        provider.add("gui.gtceu.cover.computer_monitor.error.invalid_number", "Invalid number '%s'!");
        provider.add("gui.gtceu.cover.computer_monitor.error.wrong_number_of_args", "Expected %s args, got %s!");
        provider.add("gui.gtceu.cover.computer_monitor.error.not_enough_args", "Expected at least %s args, got %s!");
        provider.add("gui.gtceu.cover.computer_monitor.error.no_cover", "No cover!");
        provider.add("gui.gtceu.cover.computer_monitor.error.exception", "Unexpected exception occurred: %s");
        provider.add("gui.gtceu.cover.computer_monitor.error.not_in_range",
                "Expected %s to be between %s and %s (inclusive), got %s");
        provider.add("gui.gtceu.cover.computer_monitor.error.invalid_args", "Invalid arguments!");
        provider.add("gui.gtceu.cover.computer_monitor.error.missing_item", "Missing %s in slot %s!");
        provider.add("gui.gtceu.cover.computer_monitor.error.bf_invalid_num",
                "Invalid number at index %s when processing symbol number %s");
        provider.add("gui.gtceu.cover.computer_monitor.error.bf_invalid", "Invalid character at %s");
        provider.add("gui.gtceu.cover.computer_monitor.error.no_target",
                "No target selected for the monitor group");
        provider.addMultiLang("gui.gtceu.cover.computer_monitor.main_textbox_tooltip",
                "Input string to display on line %s here.",
                "It can have placeholders, for example: 'Energy: {energy}/{energyCapacity} EU'",
                "Placeholders can also be inside other placeholders.");
        provider.addMultiLang("gui.gtceu.cover.computer_monitor.slot_tooltip",
                "A slot for items that some placeholders can reference",
                "Slot number: %s");
        provider.addMultiLang("gui.gtceu.cover.computer_monitor.second_page_textbox_tooltip",
                "Input placeholder to be used in place of %s '{}' here.",
                "For example, you can have a string 'Energy: {}/{} EU' and 'energy' and 'energyCapacity' in these text boxes.");

        provider.add("gui.gtceu.cover.computer_monitor.error.no_placeholder", "No such placeholder: '%s'!");
        provider.add("gui.gtceu.cover.computer_monitor.error.unclosed_bracket", "Unclosed bracket!");
        provider.add("gui.gtceu.cover.computer_monitor.error.unexpected_bracket", "Unexpected closing bracket!");
        provider.add("gui.gtceu.cover.computer_monitor.error.no_ae", "Cover holder does not have an AE2 network!");
        provider.add("gui.gtceu.cover.computer_monitor.error.not_supported",
                "This feature is not supported by this block/cover!");

        provider.add("gui.gtceu.placeholder_editor.unclosed_bracket", "Unclosed bracket (\"}\")");
        provider.add("gui.gtceu.placeholder_editor.unclosed_brackets", "%s brackets (\"}\") are unclosed");
        provider.add("gui.gtceu.placeholder_editor.unclosed_escape", "Unclosed escape (\"']\")");
        provider.add("gui.gtceu.placeholder_editor.unclosed_escapes", "%s escapes (\"']\") are unclosed");
        provider.add("gui.gtceu.placeholder_editor.extra_closing_bracket", "Extra closing bracket");
        provider.add("gui.gtceu.placeholder_editor.no_placeholder", "Placeholder with name '%s' does not exist");

        provider.add("gui.gtceu.placeholder_editor.constant_value",
                "This expression always evaluates to '%s'.Consider replacing it with a constant.");

        provider.addMultiLang("gui.gtceu.placeholder_editor.write_in_if",
                "Placeholders inside {if} are executed regardless of the condition.",
                "This means that, for example, \"{if 0 {redstone set 15}}\" will produce redstone output.",
                "To avoid this, use \"{eval {if <condition> \"<code>\" \"<else_code>\"}}\".");

        provider.add("gui.gtceu.machine.central_monitor.left_click", "Select/unselect a monitor by left-clicking it");
        provider.add("gui.gtceu.machine.central_monitor.right_click",
                "Select a block by right-clicking it. Only 1 block can be a target.");
        provider.add("gui.gtceu.machine.central_monitor.in_group",
                "Monitors selected this way are added to the group, and will be used to display stuff");
        provider.add("gui.gtceu.machine.central_monitor.in_group_and_target",
                "The monitor selected this way is used for displaying and as a target at the same time.");
        provider.add("gui.gtceu.machine.central_monitor.data_hatch_target",
                "If you select a data hatch as a target, you will be prompted to enter a slot number. Then the block that the data stick in the specified slot is linked to (via right-clicking a wireless transmitter cover) will be considered the target instead.");
        provider.add("gui.gtceu.machine.central_monitor.group_name", "Name:");
        provider.add("gui.gtceu.machine.central_monitor.module_editor_button", "Edit module");
        provider.add("gui.gtceu.machine.central_monitor.group_editor", "Editing monitor group");
        provider.add("gui.gtceu.machine.central_monitor.monitor_groups", "Monitor Groups");
        provider.add("gui.gtceu.machine.central_monitor.create_group", "Create group");
        provider.add("gui.gtceu.machine.central_monitor.remove_from_group", "Remove from group");
        provider.add("gui.gtceu.machine.central_monitor.set_target", "Set target");
        provider.add("gui.gtceu.machine.central_monitor.currently_editing", "Currently editing: %s");
        provider.add("gui.gtceu.machine.central_monitor.data_slot", "Set slot number of data stick");
        provider.add("gui.gtceu.machine.central_monitor.gui_module_info",
                "To select a block to get the GUI from, select a target in the monitor group editor.");

        provider.addMultiLang("gui.gtceu.machine.central_monitor.text_module_help",
                "This module displays text that can have placeholders.",
                "Placeholders are strings like \"{energy}\" that when displayed, will display their value instead (in this case the amount of energy).",
                "They can also do some other things, such as set a redstone output/read redstone input, run calculations, etc.",
                "Some placeholders, like {energy} must have a target to function. A target is basically any block that can accept covers or is part of the",
                "central monitor multiblock. For example {energy} displays the amount of energy in its target block, usually a battery buffer or a PSS.",
                "Select a target in the monitor group editing window, check out the help page there for more info.",
                "Here's an example usage of placeholders, that displays some energy info and sends a redstone signal when energy is <50%:");

        provider.add("gui.gtceu.machine.central_monitor.image_url", "Input image URL:");
        provider.add("gui.gtceu.machine.central_monitor.image_url_tooltip", "Image URL: %s");
        provider.add("gui.gtceu.machine.central_monitor.target",
                "The block selected this way is considered a target, to be used with placeholders in a text module.");

        provider.addMultiLang("gui.gtceu.machine.central_monitor.info",
                "In order to use monitors, you have to split them into groups first. A group may only have 1 module in it.",
                "Select them by left-clicking, then click 'Create group'.",
                "Then in the settings page for the group you can insert a module, you can configure it in the same page.",
                "To delete a group, select all of it's components and click 'Remove from group'.",
                "You can quickly select all components of a group by clicking on it's name. Click again to unselect.",
                "Some modules may display things depending on the block they target, to set a target for a group select any component of that group and right-click on the target component.",
                "You may wish to select a target that is not in the multiblock, you have to use the wireless transmitter cover for that.",
                "Place the cover on the target block, right-click it with a data stick and put that data stick into a data access hatch in the multiblock.",
                "Then select the data access hatch as the target, and set the slot index of your data stick in the number field that appeared.");
        provider.add("tooltip.gtceu.player_bind", "Bound to player: %s");
    }

    public static void generateGeneralMultiblockLang(GTLangProvider provider) {
        // Distinctness
        provider.add("gui.gtceu.machine.distinct.title", "Distinct Buses:");

        provider.add("gui.gtceu.machine.distinct.enabled", "Distinct Buses: §eEnabled");
        provider.add("gui.gtceu.machine.distinct.disabled", "Distinct Buses: §eDisabled");

        provider.add("gui.gtceu.machine.distinct.info",
                "If enabled, each Item Input Bus will be treated as fully distinct from each other for recipe lookup. Useful for things like Programmed Circuits, Extruder Shapes, etc.");

        // Recipe Logic
        provider.add("gui.gtceu.machine.work_paused", "Work Paused.");
        provider.add("gui.gtceu.machine.running", "Running perfectly.");
        provider.add("gui.gtceu.machine.idling", "Idling.");

        // Energy Requirement
        provider.add("gui.gtceu.machine.low_energy", "WARNING: Machine needs more energy.");
        provider.add("gui.gtceu.machine.low_energy_output", "WARNING: Energy Dynamo Tier Too Low!");

        // Recipe Progress
        provider.add("gui.gtceu.machine.waiting", "WARNING: Machine is waiting.");
        provider.add("gui.gtceu.machine.progress_percent", "Progress: %s%%");
        provider.add("gui.gtceu.machine.progress", "Progress: %ss / %ss (%s%%)");

        // Recipe Outputs
        provider.add("gui.gtceu.machine.output_line.exact_each", "%s x §e%s§r (%ss/ea)");
        provider.add("gui.gtceu.machine.output_line.exact_per_sec", "%s x §e%s§r (%s/s)");
        provider.add("gui.gtceu.machine.output_line.rounded_each", "%s ≈ §e%s§r (%ss/ea)");
        provider.add("gui.gtceu.machine.output_line.rounded_per_sec", "%s ≈ §e%s§r (%s/s)");

        // Structure Validation
        provider.add("gui.gtceu.machine.invalid_structure", "Invalid structure.");
        provider.add("gui.gtceu.machine.invalid_structure.tooltip",
                "This block is a controller of the multiblock structure. For building help, see structure template in JEI.");

        // Hatch Limitation - Mostly for GCYM Multiblocks that are Hardcoded into GTCEU
        provider.add("gui.gtceu.machine.single_energy_hatch_only.tooltip", "§fAccepts Exactly §6One §fEnergy Hatch.");

        // Recipe Tier
        provider.add("gui.gtceu.machine.max_recipe_tier", "Max Recipe Tier: %s");
        provider.add("gui.gtceu.machine.max_recipe_tier_hover", "The maximum tier of recipes that can be run");

        // Energy Consumption/Generation
        provider.add("gui.gtceu.machine.max_eut", "Max EU/t: §a%s (%s)");
        provider.add("gui.gtceu.machine.max_eut_hover",
                "The maximum EU/t available for running recipes or overclocking");
        provider.add("gui.gtceu.machine.max_eut_amps", "Max EU/t: %s (%sA %s)");
        provider.add("gui.gtceu.machine.energy_consumption", "Energy Usage: %s EU/t (%s)");
        provider.add("gui.gtceu.machine.energy_generation", "Outputting: §a%s EU/t");
        provider.add("gui.gtceu.machine.energy_using", "Using %s");
        provider.add("gui.gtceu.machine.energy_producing", "Producing %s");
        provider.add("gui.gtceu.machine.energy_using_waiting", "Trying to Use %s");
        provider.add("gui.gtceu.machine.energy_producing_waiting", "Trying to Produce %s");

        // Maintenence

        provider.add("gui.gtceu.machine.maintenance.fixed", "Maintenance Fine");
        provider.add("gui.gtceu.machine.maintenance.broken", "Needs Maintenance");
        provider.add("gui.gtceu.machine.maintenance.wrench", "Pipe is loose");
        provider.add("gui.gtceu.machine.maintenance.screwdriver", "Screws are loose");
        provider.add("gui.gtceu.machine.maintenance.soft_mallet", "Something is stuck");
        provider.add("gui.gtceu.machine.maintenance.hard_hammer", "Plating is dented");
        provider.add("gui.gtceu.machine.maintenance.wire_cutter", "Wires burned out");
        provider.add("gui.gtceu.machine.maintenance.crowbar", "That doesn't belong there");

        // Muffler
        provider.add("gui.gtceu.machine.muffler_obstructed", "Muffler Hatch is Obstructed!");
        provider.add("gui.gtceu.machine.muffler_obstructed.tooltip",
                "Muffler Hatch must have a block of airspace in front of it.");

        // Rotor
        provider.add("gui.gtceu.machine.rotor_obstructed", "Rotor is Obstructed!");

        // Batching
        provider.add("machine.gtceu.batching.enabled", "Batching Enabled");
        provider.add("machine.gtceu.batching.disabled", "Batching Disabled");

        // Active RecipeMap
        provider.add("gui.gtceu.machine.machine_mode.header", "Machine Mode:");
        provider.add("gui.gtceu.machine.machine_mode.tooltip",
                "Screwdriver the controller to change which machine mode to use.");
        provider.add("gui.gtceu.machine.machine_mode.switch_message",
                "The machine must be off to switch modes!");
        provider.add("gui.gtceu.machine.active_machine_mode.title", "Active Machine Mode");
        provider.add("gui.gtceu.machine.active_machine_mode", "Active Machine Mode: %s");
        provider.add("gui.gtceu.machine.active_machine_mode.tab_tooltip", "Change active Machine Mode");
        provider.add("gui.gtceu.machine.available_recipe_types", "Available Recipe Types:");
    }
}
