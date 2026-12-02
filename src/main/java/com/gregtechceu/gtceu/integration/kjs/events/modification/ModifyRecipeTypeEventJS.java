package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.EventJS;

public class ModifyRecipeTypeEventJS extends EventJS {

    private final ContentModificationEvent.ModifyRecipeType event;

    public ModifyRecipeTypeEventJS(ContentModificationEvent.ModifyRecipeType event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public GTRecipeType getRecipeType() {
        return this.event.getRecipeType();
    }
}
