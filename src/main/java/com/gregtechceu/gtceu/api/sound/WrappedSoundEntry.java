package com.gregtechceu.gtceu.api.sound;

import com.gregtechceu.gtceu.data.providers.SoundEntryProvider;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.data.SoundDefinition;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.data.providers.SoundEntryProvider.sound;

public class WrappedSoundEntry extends SoundEntry {

    private final List<ConfiguredSoundEvent> wrappedEvents;
    private final List<SoundEvent> compiledEvents;

    public WrappedSoundEntry(ResourceLocation id, @Nullable String subtitleKey,
                             List<ConfiguredSoundEvent> wrappedEvents, SoundSource category, int attenuationDistance) {
        super(id, subtitleKey, category, attenuationDistance);
        this.wrappedEvents = wrappedEvents;
        compiledEvents = new ArrayList<>();
    }

    @Override
    public void prepare() {
        for (int i = 0; i < wrappedEvents.size(); i++) {
            ResourceLocation location = getIdOf(i);
            compiledEvents.add(SoundEvent.createVariableRangeEvent(location));
        }
    }

    @Override
    public void register(Consumer<SoundEvent> registry) {
        for (SoundEvent compiledEvent : compiledEvents) {
            registry.accept(compiledEvent);
        }
    }

    @Override
    public SoundEvent getMainEvent() {
        return compiledEvents.getFirst();
    }

    protected ResourceLocation getIdOf(int i) {
        return id.withPath(path -> i == 0 ? path : path + "_compounded_" + i);
    }

    @Override
    public void createDefinitions(BiConsumer<ResourceLocation, SoundDefinition> provider) {
        for (int i = 0; i < wrappedEvents.size(); i++) {
            ConfiguredSoundEvent event = wrappedEvents.get(i);

            SoundDefinition definition = SoundEntryProvider.definition();
            {
                SoundDefinition.Sound entry = sound(event.event().get().getLocation(), SoundDefinition.SoundType.EVENT)
                        .volume(event.volume())
                        .pitch(event.pitch());
                if (this.attenuationDistance != 0) entry.attenuationDistance(this.attenuationDistance);
                definition.with(entry);
            }

            if (i == 0 && this.hasSubtitle()) {
                definition.subtitle(this.getSubtitleKey());
            }
            provider.accept(getIdOf(i), definition);
        }
    }

    @Override
    public void play(Level world, Player entity, double x, double y, double z, float volume, float pitch) {
        for (SoundEvent event : compiledEvents) {
            world.playSound(entity, x, y, z, event, category, volume, pitch);
        }
    }

    @Override
    public void playAt(Level world, double x, double y, double z, float volume, float pitch, boolean fade) {
        for (SoundEvent event : compiledEvents) {
            world.playLocalSound(x, y, z, event, category, volume, pitch, fade);
        }
    }

    private record CompiledSoundEvent(SoundEvent event) {}
}
