package com.gregtechceu.gtceu.api.machine;

import com.gregtechceu.gtceu.api.machine.multiblock.AdditionalDisplayWidgetProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAppearanceProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.PartSorter;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.utils.memoization.GTMemoizer;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.handler.codec.DecoderException;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class MultiblockMachineDefinition extends MachineDefinition {

    // spotless:off
    public static final Codec<MultiblockMachineDefinition> CODEC = GTRegistries.MACHINES.byNameCodec().comapFlatMap(def -> {
        if (def instanceof MultiblockMachineDefinition mDef) return DataResult.success(mDef);
        else return DataResult.error(() -> "%s is not a multiblock machine definition".formatted(def.getId()));
    }, v -> v);

    public static final StreamCodec<RegistryFriendlyByteBuf, MultiblockMachineDefinition> STREAM_CODEC = ByteBufCodecs.registry(GTRegistries.Keys.MACHINE)
            .map(v -> {
                if (v instanceof MultiblockMachineDefinition multiblockMachineDefinition) {
                    return multiblockMachineDefinition;
                }
                throw new DecoderException("%s is not a multiblock machine definition".formatted(v.getId()));
            }, UnaryOperator.identity());
    //spotless:on

    @Getter
    private final boolean generator;
    @Getter
    private final Map<String, Supplier<StructurePattern>> structurePatterns;
    @Getter
    private final boolean allowFlip;
    @Getter
    private final boolean renderXEIPreview;
    @Getter
    private final boolean renderWorldPreview;
    @Getter
    private final Supplier<ItemStack[]> recoveryItems;
    @Getter
    private final PartSorter partSorter;
    @Getter
    private final PartAppearanceProvider partAppearanceProvider;
    @Getter
    private final AdditionalDisplayWidgetProvider additionalDisplay;

    public MultiblockMachineDefinition(ResourceLocation id, Properties properties) {
        super(id, properties);
        this.generator = properties.generator;

        Map<String, Supplier<StructurePattern>> structurePatterns = new Object2ObjectOpenHashMap<>();
        if (properties.patterns().isEmpty()) {
            throw new IllegalStateException("Missing default structure pattern for " + getName());
        }
        for (Map.Entry<String, Function<MultiblockMachineDefinition, StructurePattern>> entry : properties.patterns
                .entrySet()) {
            structurePatterns.put(entry.getKey(), GTMemoizer.memoize(() -> entry.getValue().apply(this)));
        }
        this.structurePatterns = Collections.unmodifiableMap(structurePatterns);
        this.allowFlip = properties.allowFlip();
        this.renderXEIPreview = properties.renderMultiblockXEIPreview;
        this.renderWorldPreview = properties.renderMultiblockWorldPreview;
        this.recoveryItems = () -> properties.recoveryItems.stream().map(Supplier::get).flatMap(Arrays::stream)
                .toArray(ItemStack[]::new);
        this.partSorter = properties.partSorter();
        this.partAppearanceProvider = properties.partAppearanceProvider();
        this.additionalDisplay = properties.additionalDisplay();
    }

    @Accessors(fluent = true)
    @Getter
    @Setter
    public static class Properties extends MachineDefinition.Properties {

        private boolean generator = false;
        private final Map<String, Function<MultiblockMachineDefinition, StructurePattern>> patterns = new Object2ReferenceOpenHashMap<>();
        private boolean allowFlip = true;
        private final List<Supplier<ItemStack[]>> recoveryItems = new ArrayList<>();
        private PartSorter partSorter = PartSorter.DEFAULT;
        private PartAppearanceProvider partAppearanceProvider = PartAppearanceProvider.DEFAULT;
        private boolean renderMultiblockWorldPreview = true;
        private boolean renderMultiblockXEIPreview = true;
        private AdditionalDisplayWidgetProvider additionalDisplay = AdditionalDisplayWidgetProvider.DEFAULT;
    }
}
