package com.gregtechceu.gtceu.api.registry.registrate.builder;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.AdditionalDisplayWidgetProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAppearanceProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.PartSorter;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.integration.kjs.helpers.GTKubeJSEventHooks;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.ModLoader;

import com.tterrag.registrate.builders.BuilderCallback;
import lombok.experimental.Accessors;
import lombok.experimental.Tolerate;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.function.*;

@Accessors(chain = true, fluent = true)
public class MultiblockMachineBuilder<MACHINE extends MultiblockControllerMachine> extends
                                     MachineBuilder<MultiblockMachineDefinition, MACHINE, MultiblockMachineBuilder<MACHINE>> {

    public MultiblockMachineBuilder(GTRegistrate registrate, String name,
                                    BuilderCallback callback,
                                    MachineInstanceFactory<MACHINE> blockEntityFactory) {
        super(registrate, name, callback, blockEntityFactory);
        allowExtendedFacing(true);
        allowCoverOnFront(true);
        // always add the formed property to multi controllers
        modelProperty(GTMachineModelProperties.IS_FORMED, false);
    }

    public MultiblockMachineBuilder<MACHINE> generator(boolean generator) {
        getProperties().generator(generator);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> pattern(Function<MultiblockMachineDefinition, StructurePattern> pattern) {
        getProperties().patterns().put(MultiblockControllerMachine.DEFAULT_STRUCTURE, pattern);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> pattern(String structureName,
                                                     Function<MultiblockMachineDefinition, StructurePattern> pattern) {
        getProperties().patterns().put(structureName, pattern);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> allowFlip(boolean allowFlip) {
        getProperties().allowFlip(allowFlip);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> partSorter(PartSorter partSorter) {
        getProperties().partSorter(partSorter);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> partAppearance(PartAppearanceProvider partAppearanceProvider) {
        getProperties().partAppearanceProvider(partAppearanceProvider);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> additionalDisplay(AdditionalDisplayWidgetProvider additionalDisplay) {
        getProperties().additionalDisplay(additionalDisplay);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> recoveryItems(Supplier<ItemLike[]> items) {
        getProperties().recoveryItems()
                .add(() -> Arrays.stream(items.get()).map(ItemLike::asItem).map(Item::getDefaultInstance)
                        .toArray(ItemStack[]::new));
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> recoveryStacks(Supplier<ItemStack[]> stacks) {
        getProperties().recoveryItems().add(stacks);
        return getThis();
    }

    @Tolerate
    public MultiblockMachineBuilder<MACHINE> partSorter(Comparator<MultiblockPartMachine> sorter) {
        getProperties().partSorter($ -> sorter);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> renderMultiblockWorldPreview(boolean renderMultiblockWorldPreview) {
        getProperties().renderMultiblockWorldPreview(renderMultiblockWorldPreview);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> renderMultiblockXEIPreview(boolean renderMultiblockXEIPreview) {
        getProperties().renderMultiblockXEIPreview(renderMultiblockXEIPreview);
        return getThis();
    }

    public MultiblockMachineBuilder<MACHINE> multiblockPreviewRenderer(boolean multiblockWorldPreview,
                                                                       boolean multiblockXEIPreview) {
        renderMultiblockWorldPreview(multiblockWorldPreview);
        renderMultiblockXEIPreview(multiblockXEIPreview);
        return getThis();
    }

    @Override
    protected MachineDefinition.Properties createProperties() {
        return new MultiblockMachineDefinition.Properties();
    }

    @Override
    public MultiblockMachineDefinition.Properties getProperties() {
        return (MultiblockMachineDefinition.Properties) super.getProperties();
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected @NonNull MultiblockMachineDefinition createEntry() {
        ContentModificationEvent.Machine event = new ContentModificationEvent.Machine(this);
        ModLoader.postEvent(event);
        if (GTCEu.Mods.isKubeJSLoaded()) {
            GTKubeJSEventHooks.machineModification(event);
        }

        getProperties().recipeTypes(unresolvedRecipeTypes);
        createAdditionalObjects();
        return new MultiblockMachineDefinition(getOwner().makeResourceLocation(getName()), getProperties());
    }
}
