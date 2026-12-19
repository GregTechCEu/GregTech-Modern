package com.gregtechceu.gtceu.api.events;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.TagPrefixBuilder;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

import lombok.Getter;

import java.util.function.Consumer;

/**
 * Events fired to modify base GT content and other addon content.<br>
 *
 */
public abstract class ContentModificationEvent<T> extends Event implements IModBusEvent {

    /**
     * The ID of the content.
     */
    @Getter
    private final ResourceLocation id;
    /**
     * The registry it is being registered into.
     */
    @Getter
    private final ResourceKey<Registry<T>> registry;

    protected ContentModificationEvent(ResourceLocation id, ResourceKey<Registry<T>> registry) {
        this.id = id;
        this.registry = registry;
    }

    public static class Machine extends ContentModificationEvent<MachineDefinition> {

        @Getter
        private final MachineBuilder<?, ?, ?> builder;

        public Machine(MachineBuilder<?, ?, ?> builder) {
            super(builder.getOwner().makeResourceLocation(builder.getName()), GTRegistries.Keys.MACHINE);
            this.builder = builder;
        }

        /**
         * Add a callback to be run after the machine is created, useful for adding traits or performing other modification.
         * 
         * @param creationCallback The callback to run
         */
        @SuppressWarnings({ "unchecked", "rawtypes" })
        public void afterCreation(Consumer<? extends MetaMachine> creationCallback) {
            MachineInstanceFactory current = builder.instanceFactory();
            builder.instanceFactory(current.andThen(creationCallback));
        }
    }

    public static class TagPrefix extends ContentModificationEvent<com.gregtechceu.gtceu.api.data.tag.TagPrefix> {

        @Getter
        private final TagPrefixBuilder builder;

        public TagPrefix(TagPrefixBuilder builder) {
            super(builder.getOwner().makeResourceLocation(builder.getName()), GTRegistries.Keys.TAG_PREFIX);
            this.builder = builder;
        }
    }

    public static class RecipeType extends ContentModificationEvent<net.minecraft.world.item.crafting.RecipeType<?>> {

        @Getter
        private final GTRecipeTypeBuilder builder;

        public RecipeType(GTRecipeTypeBuilder builder) {
            super(builder.getOwner().makeResourceLocation(builder.getName()), Registries.RECIPE_TYPE);
            this.builder = builder;
        }
    }
}
