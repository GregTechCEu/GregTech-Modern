package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.sound.SoundEntry;

import net.neoforged.neoforge.registries.DeferredHolder;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class GTSoundEntries {

    // Machine Sounds
    public static final DeferredHolder<SoundEntry, SoundEntry> FORGE_HAMMER = REGISTRATE.sound("forge_hammer")
            .subtitleLang("Forge Hammer thumping")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> MACERATOR = REGISTRATE.sound("macerator").subtitleLang("Macerator crushing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> CHEMICAL = REGISTRATE.sound("chemical").subtitleLang("Chemical bubbling")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> ASSEMBLER = REGISTRATE.sound("assembler")
            .subtitleLang("Assembler constructing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> CENTRIFUGE = REGISTRATE.sound("centrifuge")
            .subtitleLang("Centrifuge spinning")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> COMPRESSOR = REGISTRATE.sound("compressor")
            .subtitleLang("Compressor squeezing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> ELECTROLYZER = REGISTRATE.sound("electrolyzer")
            .subtitleLang("Electrolyzer sparking")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> MIXER = REGISTRATE.sound("mixer").subtitleLang("Mixer sloshing").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> REPLICATOR = REGISTRATE.sound("replicator")
            .subtitleLang("Replicator copying")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> ARC = REGISTRATE.sound("arc").subtitleLang("Arcs buzzing").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> BOILER = REGISTRATE.sound("boiler").subtitleLang("Boiler heating")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> FURNACE = REGISTRATE.sound("furnace").subtitleLang("Furnace heating")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> COOLING = REGISTRATE.sound("cooling").subtitleLang("Freezer humming")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> FIRE = REGISTRATE.sound("fire").subtitleLang("Fire crackling").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> BATH = REGISTRATE.sound("bath").subtitleLang("Bath fizzing").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> MOTOR = REGISTRATE.sound("motor").subtitleLang("Motor humming").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> CUT = REGISTRATE.sound("cut").subtitleLang("Cutter whirring").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> TURBINE = REGISTRATE.sound("turbine").subtitleLang("Turbine whizzing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> COMBUSTION = REGISTRATE.sound("combustion").subtitleLang("Combusting")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> COMPUTATION = REGISTRATE.sound("computation").subtitleLang("Computer beeps")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> MINER = REGISTRATE.sound("miner").subtitleLang("Miner excavating")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SCIENCE = REGISTRATE.sound("science").subtitleLang("s c i e n c e")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> JET_ENGINE = REGISTRATE.sound("jet_engine").subtitleLang("Jet roaring")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> WRENCH_TOOL = REGISTRATE.sound("wrench").subtitleLang("Wrench rattling")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SOFT_MALLET_TOOL = REGISTRATE.sound("soft_hammer").subtitleLang("Soft tap")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> DRILL_TOOL = REGISTRATE.sound("drill").subtitleLang("Drilling").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> PLUNGER_TOOL = REGISTRATE.sound("plunger").subtitleLang("Plunger popping")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> FILE_TOOL = REGISTRATE.sound("file").subtitleLang("File rasping").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SAW_TOOL = REGISTRATE.sound("saw").subtitleLang("Sawing").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SCREWDRIVER_TOOL = REGISTRATE.sound("screwdriver").subtitleLang("Screwing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> CHAINSAW_TOOL = REGISTRATE.sound("chainsaw").subtitleLang("Chainsaw revving")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> WIRECUTTER_TOOL = REGISTRATE.sound("wirecutter").subtitleLang("Wire snipped")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SPRAY_CAN_TOOL = REGISTRATE.sound("spray_can").subtitleLang("Spraying")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> PORTABLE_SCANNER = REGISTRATE.sound("portable_scanner")
            .subtitleLang("Scanning").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> MORTAR_TOOL = REGISTRATE.sound("mortar").subtitleLang("Mortar crushing")
            .register();
    public static final DeferredHolder<SoundEntry, SoundEntry> SUS_RECORD = REGISTRATE.sound("sus").subtitleLang("Sus...").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> PORTAL_OPENING = REGISTRATE.sound("portal_opening")
            .subtitleLang("Portal opens").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> PORTAL_CLOSING = REGISTRATE.sound("portal_closing")
            .subtitleLang("Portal closes").register();
    public static final DeferredHolder<SoundEntry, SoundEntry> METAL_PIPE = REGISTRATE.sound("metal_pipe")
            .subtitleLang("Destruction_Metal_Pole_L_Wave_2_0_0.wav").register();

    public static void init() {}
}
