package com.gregtechceu.gtceu.common.data.materials;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.BlastProperty.GasTier;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class HigherDegreeMaterials {

    public static void register() {
        Electrotine = REGISTRATE.material("electrotine", builder -> builder
                .dust()
                .ore(5, 1, true).oreByproducts(Redstone, Electrum, Diamond)
                .color(0x83cbf5).secondaryColor(0x004585).iconSet(SHINY)
                .flags(DISABLE_DECOMPOSITION)
                .components(Redstone, 1, Electrum, 1));

        EnderEye = REGISTRATE.material("ender_eye", builder -> builder
                .gem(1)
                .color(0xb5e45a).secondaryColor(0x001430).iconSet(SHINY)
                .flags(GENERATE_PLATE, NO_SMASHING, NO_SMELTING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(EnderPearl, 1, Blaze, 1));

        Diatomite = REGISTRATE.material("diatomite", builder -> builder
                .dust(1)
                .ore().oreByproducts(Hematite, Sapphire)
                .color(0xfffafa)
                .components(Flint, 8, Hematite, 1, Sapphire, 1));

        RedSteel = REGISTRATE.material("red_steel", builder -> builder
                .ingot(3).fluid()
                .color(0xa09191).secondaryColor(0x500404).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_GEAR, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD)
                .components(RoseGold, 1, Brass, 1, Steel, 2, BlackSteel, 4)
                .toolStats(ToolProperty.Builder.of(7.0F, 6.0F, 2560, 3)
                        .attackSpeed(0.1F).enchantability(21).build())
                .blast(b -> b.temp(1813, GasTier.LOW)
                        .blastStats(VA[HV], 1000)));

        BlueSteel = REGISTRATE.material("blue_steel", builder -> builder
                .ingot(3).fluid()
                .color(0x779ac6).secondaryColor(0x191948).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_FRAME, GENERATE_GEAR, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD)
                .components(SterlingSilver, 1, BismuthBronze, 1, Steel, 2, BlackSteel, 4)
                .toolStats(ToolProperty.Builder.of(15.0F, 6.0F, 1024, 3)
                        .attackSpeed(0.1F).enchantability(33).build())
                .blast(b -> b.temp(1813, GasTier.LOW)
                        .blastStats(VA[HV], 1000)));

        Basalt = REGISTRATE.material("basalt", builder -> builder
                .dust(1)
                .color(0x5c5c5c).secondaryColor(0x1b2632).iconSet(ROUGH)
                .flags(NO_SMASHING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Olivine, 1, Calcite, 3, Flint, 8, DarkAsh, 4));

        GraniticMineralSand = REGISTRATE.material("granitic_mineral_sand", builder -> builder
                .langOverride(dust, "Granitic Mineral Sand")
                .langOverride(dustSmall, "Small Pile of Granitic Mineral Sand")
                .langOverride(dustTiny, "Tiny Pile of Granitic Mineral Sand")
                .dust(1)
                .ore().oreByproducts(Deepslate, Magnetite).separatedInto(Gold)
                .oreSmeltInto(Iron)
                .color(0xd69077).secondaryColor(0x71352c).iconSet(SAND)
                .components(Magnetite, 1, Deepslate, 1)
                .flags(BLAST_FURNACE_CALCITE_DOUBLE));

        Redrock = REGISTRATE.material("redrock", builder -> builder
                .dust(1)
                .color(0xffa49e).secondaryColor(0x52362a).iconSet(ROUGH)
                .flags(NO_SMASHING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Calcite, 2, Flint, 1));

        GarnetSand = REGISTRATE.material("garnet_sand", builder -> builder
                .langOverride(dust, "Garnet Sand")
                .langOverride(dustSmall, "Small Pile of Garnet Sand")
                .langOverride(dustTiny, "Tiny Pile of Garnet Sand")
                .dust(1).ore().oreByproducts(GarnetRed, GarnetYellow)
                .color(0xcc4c25).secondaryColor(0x510b04).iconSet(SAND)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(Almandine, 1, Andradite, 1, Grossular, 1, Pyrope, 1, Spessartine, 1, Uvarovite, 1));

        HSSG = REGISTRATE.material("hssg", builder -> builder
                .lang("HSS-G")
                .ingot(3).fluid()
                .color(0x9cbabe).secondaryColor(0x032550).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_SMALL_GEAR, GENERATE_FRAME, GENERATE_SPRING, GENERATE_FINE_WIRE,
                        GENERATE_FOIL, GENERATE_GEAR)
                .components(TungstenSteel, 5, Chromium, 1, Molybdenum, 2, Vanadium, 1)
                .rotorStats(205, 140, 5.5f, 4000)
                .cableProperties(GTValues.V[6], 4, 2)
                .blast(b -> b.temp(4200, GasTier.MID)
                        .blastStats(VA[GTValues.EV], 1300)
                        .vacuumStats(VA[HV])));

        RedAlloy = REGISTRATE.material("red_alloy", builder -> builder
                .ingot(0)
                .liquid(new FluidBuilder().temperature(1400))
                .color(0xc55252).secondaryColor(0xC80000).iconSet(METALLIC)
                .appendFlags(STD_METAL, GENERATE_FINE_WIRE, GENERATE_BOLT_SCREW, GENERATE_SPRING_SMALL,
                        DISABLE_DECOMPOSITION)
                .components(Copper, 1, Redstone, 4)
                .cableProperties(GTValues.V[0], 1, 0));

        BasalticMineralSand = REGISTRATE.material("basaltic_mineral_sand", builder -> builder
                .langOverride(dust, "Basaltic Mineral Sand")
                .langOverride(dustSmall, "Small Pile of Basaltic Mineral Sand")
                .langOverride(dustTiny, "Tiny Pile of Basaltic Mineral Sand")
                .dust(1).ore().oreByproducts(Basalt, Magnetite)
                .separatedInto(Gold).oreSmeltInto(Iron)
                .color(0x5c5c5c).secondaryColor(0x283228).iconSet(SAND)
                .components(Magnetite, 1, Basalt, 1)
                .flags(BLAST_FURNACE_CALCITE_DOUBLE));

        HSSE = REGISTRATE.material("hsse", builder -> builder
                .lang("HSS-E")
                .ingot(4).fluid()
                .color(0x9d9cbe).secondaryColor(0x2b0350).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_GEAR)
                .components(HSSG, 6, Cobalt, 1, Manganese, 1, Silicon, 1)
                .toolStats(ToolProperty.Builder.of(5.0F, 10.0F, 3072, 4)
                        .attackSpeed(0.3F).enchantability(33).build())
                .rotorStats(280, 140, 8.0f, 5120)
                .blast(b -> b.temp(5000, GasTier.HIGH)
                        .blastStats(VA[GTValues.EV], 1400)
                        .vacuumStats(VA[HV])));

        HSSS = REGISTRATE.material("hsss", builder -> builder
                .lang("HSS-S")
                .ingot(4).fluid()
                .color(0xa482bf).secondaryColor(0x66000e).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_SMALL_GEAR, GENERATE_RING, GENERATE_FRAME, GENERATE_ROTOR,
                        GENERATE_ROUND, GENERATE_FOIL, GENERATE_GEAR)
                .components(HSSG, 6, Iridium, 2, Osmium, 1)
                .rotorStats(250, 180, 7.0f, 3000)
                .blast(b -> b.temp(5000, GasTier.HIGH)
                        .blastStats(VA[GTValues.EV], 1500)
                        .vacuumStats(VA[EV], 200)));

        IridiumMetalResidue = REGISTRATE.material("iridium_metal_residue", builder -> builder
                .langOverride(dust, "Iridium Metal Residue")
                .langOverride(dustSmall, "Small Pile of Iridium Metal Residue")
                .langOverride(dustTiny, "Tiny Pile of Iridium Metal Residue")
                .dust()
                .color(0x484a5e).secondaryColor(0x3e1c38).iconSet(METALLIC)
                .flags(DISABLE_DECOMPOSITION)
                .components(Iridium, 1, Chlorine, 3, PlatinumSludgeResidue, 1));

        Granite = REGISTRATE.material("granite", builder -> builder
                .dust()
                .color(0xd69077).secondaryColor(0x71352c).iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(SiliconDioxide, 4, Redrock, 1));

        Brick = REGISTRATE.material("brick", builder -> builder
                .dust()
                .color(0xc76245).secondaryColor(0x2d1610).iconSet(ROUGH)
                .flags(EXCLUDE_BLOCK_CRAFTING_RECIPES, NO_SMELTING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Clay, 1));

        Fireclay = REGISTRATE.material("fireclay", builder -> builder
                .dust()
                .color(0xffeab6).secondaryColor(0x84581c).iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING, NO_SMELTING)
                .components(Clay, 1, Brick, 1));

        Diorite = REGISTRATE.material("diorite", builder -> builder
                .dust()
                .color(0xe9e9e9).secondaryColor(0x7b7b7b)
                .iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(Mirabilite, 2, Clay, 7));

        BlueAlloy = REGISTRATE.material("blue_alloy", builder -> builder
                .ingot()
                .liquid(new FluidBuilder().temperature(1400))
                .color(0x64B4FF).secondaryColor(0x3c7dba).iconSet(METALLIC)
                .flags(GENERATE_PLATE, GENERATE_BOLT_SCREW, DISABLE_DECOMPOSITION)
                .components(Electrotine, 4, Silver, 1)
                .cableProperties(GTValues.V[HV], 2, 1));

        RadAway = REGISTRATE.material("rad_away", builder -> builder
                .dust()
                .color(0xe3a1d7).secondaryColor(0x9845a3).iconSet(ROUGH)
                .flags(DISABLE_DECOMPOSITION)
                .components(PotassiumIodide, 5, PrussianBlue, 3, DiethylenetriaminepentaaceticAcid, 5));

        Blackstone = REGISTRATE.material("blackstone", builder -> builder
                .dust()
                .color(0x3c3947).secondaryColor(0x160f10).iconSet(ROUGH)
                .flags(NO_SMASHING)
                .components(DarkAsh, 2, Basalt, 1, Stone, 5));
    }
}
