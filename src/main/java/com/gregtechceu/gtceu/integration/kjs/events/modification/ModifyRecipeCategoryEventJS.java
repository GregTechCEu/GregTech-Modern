package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.EventJS;

public class ModifyRecipeCategoryEventJS extends EventJS {

    private final ContentModificationEvent.ModifyRecipeCategory event;

    public ModifyRecipeCategoryEventJS(ContentModificationEvent.ModifyRecipeCategory event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public GTRecipeCategory getRecipeCategory() {
        return this.event.getRecipeCategory();
    }
}
