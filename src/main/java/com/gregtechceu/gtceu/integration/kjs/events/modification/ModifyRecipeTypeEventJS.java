package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.KubeEvent;

public class ModifyRecipeTypeEventJS implements KubeEvent {

    private final ContentModificationEvent.RecipeType event;

    public ModifyRecipeTypeEventJS(ContentModificationEvent.RecipeType event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public GTRecipeTypeBuilder getBuilder() {
        return this.event.getBuilder();
    }
}
