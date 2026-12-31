package com.gregtechceu.gtceu.api.registry.registrate.builder;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.sound.ConfiguredSoundEvent;
import com.gregtechceu.gtceu.api.sound.CustomSoundEntry;
import com.gregtechceu.gtceu.api.sound.SoundEntry;
import com.gregtechceu.gtceu.api.sound.WrappedSoundEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.AbstractBuilder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.util.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class SoundEntryBuilder<P> extends AbstractBuilder<SoundEntry, SoundEntry, P, SoundEntryBuilder<P>> {

    protected @Nullable String subtitleKey;
    protected @Nullable String subtitleLang = null;
    protected SoundSource category = SoundSource.BLOCKS;
    protected List<ConfiguredSoundEvent> wrappedEvents;
    protected List<ResourceLocation> variants;
    protected int attenuationDistance;

    public SoundEntryBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback) {
        super(owner, parent, name, callback, GTRegistries.Keys.SOUND);
        wrappedEvents = new ArrayList<>();
        variants = new ArrayList<>();
        this.subtitleKey = ResourceLocation.fromNamespaceAndPath(owner.getModid(), name)
                .toLanguageKey("subtitle");
    }

    public SoundEntryBuilder<P> subtitleKey(String subtitle) {
        this.subtitleKey = subtitle;
        return this;
    }

    public SoundEntryBuilder<P> attenuationDistance(int distance) {
        this.attenuationDistance = distance;
        return this;
    }

    public SoundEntryBuilder<P> noSubtitle() {
        this.subtitleKey = null;
        return this;
    }

    public SoundEntryBuilder<P> category(SoundSource category) {
        this.category = category;
        return this;
    }

    public SoundEntryBuilder<P> subtitleLang(String lang) {
        lang(e -> Objects.requireNonNull(e.getSubtitleKey(), "Cannot generate subtitle lang for subtitle without a subtitle lang key"),
                lang);
        return this;
    }

    public SoundEntryBuilder<P> addVariant(String name) {
        return addVariant(GTCEu.id(name));
    }

    public SoundEntryBuilder<P> addVariant(ResourceLocation id) {
        variants.add(id);
        return this;
    }

    public SoundEntryBuilder<P> playExisting(Supplier<SoundEvent> event, float volume, float pitch) {
        wrappedEvents.add(new ConfiguredSoundEvent(event, volume, pitch));
        return this;
    }

    public SoundEntryBuilder<P> playExisting(SoundEvent event, float volume, float pitch) {
        return playExisting(() -> event, volume, pitch);
    }

    public SoundEntryBuilder<P> playExisting(SoundEvent event) {
        return playExisting(event, 1.0f, 1.0f);
    }

    @Override
    protected SoundEntry createEntry() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(getOwner().getModid(), getName());
        SoundEntry entry;
        if (wrappedEvents.isEmpty()) {
            entry = new CustomSoundEntry(id, variants, subtitleKey, category, attenuationDistance);
        } else {
            entry = new WrappedSoundEntry(id, subtitleKey, wrappedEvents, category, attenuationDistance);
        }
        entry.prepare();
        entry.register(soundEvent -> Registry.register(BuiltInRegistries.SOUND_EVENT, soundEvent.getLocation(), soundEvent));
        return entry;
    }

    @Override
    public RegistryEntry<SoundEntry, SoundEntry> register() {
        return super.register();
    }
}
