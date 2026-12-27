package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.integration.kjs.GTRegistryInfo;
import com.gregtechceu.gtceu.integration.kjs.helpers.GTKubeJSEventHooks;
import com.gregtechceu.gtceu.integration.recipeviewer.CategoryIcon;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModLoader;

import org.jetbrains.annotations.NotNull;

public class GTRecipeCategories {

    public static final GTRecipeCategory ORE_CRUSHING = register("ore_crushing", GTRecipeTypes.MACERATOR_RECIPES)
            .langValue("Ore Grinding");
    public static final GTRecipeCategory ORE_FORGING = register("ore_forging", GTRecipeTypes.FORGE_HAMMER_RECIPES)
            .langValue("Ore Crushing");
    public static final GTRecipeCategory ORE_BATHING = register("ore_bathing", GTRecipeTypes.CHEMICAL_BATH_RECIPES)
            .langValue("Ore Treating");
    public static final GTRecipeCategory CHEM_DYES = register("chem_dyes", GTRecipeTypes.CHEMICAL_BATH_RECIPES)
            .langValue("Chemical Dyeing");
    public static final GTRecipeCategory INGOT_MOLDING = register("ingot_molding", GTRecipeTypes.ALLOY_SMELTER_RECIPES)
            .langValue("Metal Molding");

    public static final GTRecipeCategory ARC_FURNACE_RECYCLING = register("arc_furnace_recycling",
            GTRecipeTypes.ARC_FURNACE_RECIPES)
            .langValue("Plasma Scrapping")
            .setIcon(new CategoryIcon(GTCEu.id("textures/gui/icon/category/arc_furnace_recycling.png")));

    public static final GTRecipeCategory MACERATOR_RECYCLING = register("macerator_recycling",
            GTRecipeTypes.MACERATOR_RECIPES)
            .langValue("Part Grinding")
            .setIcon(new CategoryIcon(GTCEu.id("textures/gui/icon/category/macerator_recycling.png")));

    public static final GTRecipeCategory EXTRACTOR_RECYCLING = register("extractor_recycling",
            GTRecipeTypes.EXTRACTOR_RECIPES)
            .langValue("Scrap Remelting")
            .setIcon(new CategoryIcon(GTCEu.id("textures/gui/icon/category/extractor_recycling.png")));

    private static GTRecipeCategory register(String categoryName, @NotNull GTRecipeType recipeType) {
        return register(GTCEu.id(categoryName), recipeType);
    }

    public static GTRecipeCategory register(ResourceLocation categoryId, @NotNull GTRecipeType recipeType) {
        GTRecipeCategory category = new GTRecipeCategory(categoryId, recipeType);
        GTRegistries.RECIPE_CATEGORIES.register(category.registryKey, category);
        return category;
    }

    public static void init() {
        if (GTCEu.Mods.isKubeJSLoaded()) {
            GTRegistryInfo.registerFor(GTRegistries.RECIPE_CATEGORIES.getRegistryName());
        }

        ModLoader.get()
                .postEvent(new GTCEuAPI.RegisterEvent<>(GTRegistries.RECIPE_CATEGORIES, GTRecipeCategory.class));

        for (GTRecipeCategory category : GTRegistries.RECIPE_CATEGORIES) {
            var event = new ContentModificationEvent.RecipeCategory(category);
            ModLoader.get().postEvent(event);
            if (GTCEu.Mods.isKubeJSLoaded()) {
                GTKubeJSEventHooks.recipeCategoryModification(event);
            }
        }

        GTRegistries.RECIPE_CATEGORIES.freeze();
    }

    public static GTRecipeCategory get(String name) {
        return GTRegistries.RECIPE_CATEGORIES.get(GTCEu.id(name));
    }
}
