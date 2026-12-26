package com.gregtechceu.gtceu.api.sound;

import com.gregtechceu.gtceu.data.providers.SoundEntryProvider;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.data.SoundDefinition;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.data.providers.SoundEntryProvider.*;

public class CustomSoundEntry extends SoundEntry {

    protected List<ResourceLocation> variants;
    protected SoundEvent event;

    public CustomSoundEntry(ResourceLocation id, List<ResourceLocation> variants, String subtitleKey,
                            SoundSource category, int attenuationDistance) {
        super(id, subtitleKey, category, attenuationDistance);
        this.variants = variants;
    }

    @Override
    public void prepare() {
        event = SoundEvent.createVariableRangeEvent(id);
    }

    @Override
    public void register(Consumer<SoundEvent> registry) {
        registry.accept(event);
    }

    @Override
    public SoundEvent getMainEvent() {
        return event;
    }

    @Override
    public void createDefinitions(BiConsumer<ResourceLocation, SoundDefinition> provider) {
        SoundDefinition definition = SoundEntryProvider.definition();
        {
            SoundDefinition.Sound mainEntry = sound(this.id);
            if (this.attenuationDistance != 0) mainEntry.attenuationDistance(this.attenuationDistance);
            definition.with(mainEntry);
        }
        for (ResourceLocation variantId : variants) {
            SoundDefinition.Sound entry = sound(variantId);
            if (this.attenuationDistance != 0) entry.attenuationDistance(this.attenuationDistance);
            definition.with(entry);
        }
        if (this.hasSubtitle()) {
            definition.subtitle(this.getSubtitleKey());
        }
        provider.accept(this.id, definition);
    }

    @Override
    public void play(Level world, Player entity, double x, double y, double z, float volume, float pitch) {
        world.playSound(entity, x, y, z, event, category, volume, pitch);
    }

    @Override
    public void playAt(Level world, double x, double y, double z, float volume, float pitch, boolean fade) {
        world.playLocalSound(x, y, z, event, category, volume, pitch, fade);
    }
}
