package com.gregtechceu.gtceu.integration.kjs.helpers;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.events.RegisterSpoilablesEvent;
import com.gregtechceu.gtceu.integration.kjs.GTCEuStartupEvents;
import com.gregtechceu.gtceu.integration.kjs.events.CraftingComponentsEventJS;
import com.gregtechceu.gtceu.integration.kjs.events.RegisterSpoilablesEventJS;
import com.gregtechceu.gtceu.integration.kjs.events.modification.*;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class GTKubeJSEventHooks {

    public static void materialModification() {
        GTCEuStartupEvents.MATERIAL_MODIFICATION.post(new MaterialModificationEventJS());
    }

    public static void craftingComponentModification() {
        GTCEuStartupEvents.CRAFTING_COMPONENTS.post(new CraftingComponentsEventJS());
    }

    public static void registerSpoilables(RegisterSpoilablesEvent event) {
        GTCEuStartupEvents.REGISTER_SPOILABLES.post(new RegisterSpoilablesEventJS(event));
    }

    public static void machineModification(ContentModificationEvent.Machine event) {
        GTCEuStartupEvents.MACHINE_MODIFICATION.post(new ModifyMachineEventJS(event));
    }

    public static void tagPrefixModification(ContentModificationEvent.TagPrefix event) {
        GTCEuStartupEvents.TAG_PREFIX_MODIFICATION.post(new ModifyTagPrefixEventJS(event));
    }

    public static void recipeTypeModification(ContentModificationEvent.RecipeType event) {
        GTCEuStartupEvents.RECIPE_TYPE_MODIFICATION.post(new ModifyRecipeTypeEventJS(event));
    }

    public static void recipeCategoryModification(ContentModificationEvent.RecipeCategory event) {
        GTCEuStartupEvents.RECIPE_CATEGORY_MODIFICATION.post(new ModifyRecipeCategoryEventJS(event));
    }
}
