package com.gregtechceu.gtceu.data.providers;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.sound.SoundEntry;
import com.gregtechceu.gtceu.data.GTProviderTypes;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.RegistrateProvider;

import java.util.function.Supplier;

public class SoundEntryProvider extends SoundDefinitionsProvider implements RegistrateProvider {

    private final AbstractRegistrate<?> owner;

    public SoundEntryProvider(AbstractRegistrate<?> owner, PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, owner.getModid(), exFileHelper);
        this.owner = owner;
    }

    @Override
    public void registerSounds() {
        owner.genData(GTProviderTypes.SOUND_ENTRY, this);

        for (SoundEntry sound : GTRegistries.SOUNDS) {
            ResourceLocation id = sound.getId();
            if (id.getNamespace().equals(owner.getModid())) {
                sound.createDefinitions(this::add);
            }
        }
    }

    @Override
    public String getName() {
        return "Sound Entries";
    }

    @Override
    public LogicalSide getSide() {
        return LogicalSide.CLIENT;
    }

    // Quick helpers

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#definition()}
     */
    public static SoundDefinition definition() {
        return SoundDefinitionsProvider.definition();
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#sound(ResourceLocation, SoundDefinition.SoundType)}
     */
    public static SoundDefinition.Sound sound(final ResourceLocation name, final SoundDefinition.SoundType type) {
        return SoundDefinitionsProvider.sound(name, type);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#sound(ResourceLocation)}
     */
    public static SoundDefinition.Sound sound(final ResourceLocation name) {
        return SoundDefinitionsProvider.sound(name);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#sound(String, SoundDefinition.SoundType)}
     */
    public static SoundDefinition.Sound sound(final String name, final SoundDefinition.SoundType type) {
        return SoundDefinitionsProvider.sound(name, type);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#sound(String)}
     */
    public static SoundDefinition.Sound sound(final String name) {
        return SoundDefinitionsProvider.sound(name);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#add(Supplier, SoundDefinition)}
     */
    public void add(final Supplier<SoundEvent> soundEvent, final SoundDefinition definition) {
        super.add(soundEvent, definition);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#add(SoundEvent, SoundDefinition)}
     */
    public void add(final SoundEvent soundEvent, final SoundDefinition definition) {
        super.add(soundEvent, definition);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#add(ResourceLocation, SoundDefinition)}
     */
    public void add(final ResourceLocation soundEvent, final SoundDefinition definition) {
        super.add(soundEvent, definition);
    }

    /**
     * override to expose protected method: {@link SoundDefinitionsProvider#add(String, SoundDefinition)}
     */
    public void add(final String soundEvent, final SoundDefinition definition) {
        super.add(soundEvent, definition);
    }
}
