package com.gregtechceu.gtceu.api.recipe.category;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.lang.LangGenerationHandler;
import com.gregtechceu.gtceu.integration.recipeviewer.CategoryIcon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
public class GTRecipeCategory {

    // Placeholder category used if category isn't defined for a recipe for registration
    public static final GTRecipeCategory DEFAULT = new GTRecipeCategory("default", GTRecipeTypes.DUMMY_RECIPES);

    public final ResourceLocation registryKey;
    public final String name;
    @Getter
    private final GTRecipeType recipeType;
    @Getter
    private final String languageKey;
    @Nullable
    @Setter
    private CategoryIcon icon = null;
    @Getter
    @Setter
    private boolean isVisibleInRecipeViewer = true;

    @Getter
    private @Nullable String langValue;

    public GTRecipeCategory(@NotNull GTRecipeType recipeType) {
        this.recipeType = recipeType;
        this.name = recipeType.registryName.getPath();
        this.registryKey = recipeType.registryName;
        this.languageKey = "recipe_type.%s".formatted(recipeType.registryName.toLanguageKey());
    }

    public GTRecipeCategory(@NotNull ResourceLocation id, @NotNull GTRecipeType recipeType) {
        this.recipeType = recipeType;
        this.name = id.getPath();
        this.registryKey = id;
        this.languageKey = id.toLanguageKey("recipe_category");

        LangGenerationHandler.forNamespace(id.getNamespace()).add(p -> {
            if (langValue != null) p.add(languageKey, langValue);
        });
    }

    public GTRecipeCategory(@NotNull String id, @NotNull GTRecipeType recipeType) {
        this(GTCEu.id(id), recipeType);
    }

    public GTRecipeCategory langValue(String lang) {
        this.langValue = lang;
        return this;
    }

    public static GTRecipeCategory registerDefault(@NotNull GTRecipeType recipeType) {
        GTRecipeCategory category = new GTRecipeCategory(recipeType);
        GTRegistries.RECIPE_CATEGORIES.register(category.registryKey, category);
        return category;
    }

    public CategoryIcon getIcon() {
        if (icon == null) {
            if (recipeType.getIconSupplier() != null) {
                icon = new CategoryIcon(recipeType.getIconSupplier().get());
            } else {
                icon = new CategoryIcon(new ItemStack(Items.BARRIER));
            }
        }
        return icon;
    }

    public void addRecipe(GTRecipe recipe) {
        recipeType.addToCategoryMap(this, recipe);
    }

    public boolean shouldRegisterDisplays() {
        return (isVisibleInRecipeViewer() || GTCEu.isDev()) &&
                this != GTRecipeTypes.FURNACE_RECIPES.getCategory();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof GTRecipeCategory that)) return false;
        return this.registryKey.equals(that.registryKey);
    }

    @Override
    public int hashCode() {
        return registryKey.hashCode();
    }

    @Override
    public String toString() {
        return "GTRecipeCategory{%s}".formatted(name);
    }
}
