package com.gregtechceu.gtceu.integration.recipeviewer.emi.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;

import brachy.modularui.integration.emi.EmiStackConverter;
import brachy.modularui.integration.emi.recipe.ModularUIEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectFloatPair;

import java.util.List;
import java.util.function.UnaryOperator;

public class GTEmiRecipe extends ModularUIEmiRecipe {

    final EmiRecipeCategory category;
    final GTRecipe recipe;

    public GTEmiRecipe(GTRecipe recipe, EmiRecipeCategory category) {
        super(recipe.getId(), () -> new GTRecipeViewerWidget(recipe));
        this.category = category;
        this.recipe = recipe;
        calculateSize();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        List<EmiIngredient> ingredients = new ObjectArrayList<>();

        for (var entry : recipe.inputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            ingredients.addAll(entry.getValue().stream()
                    .flatMap(content -> cap.getRecipeViewerStacks(content).stream()
                            .map(entryList -> ObjectFloatPair.of(entryList, (float) content.chance() / content.maxChance())))
                    .map(pair -> EmiStackConverter.convertToEmiEntry(pair.left(), pair.rightFloat(), UnaryOperator.identity()))
                    .toList());
        }

        return ingredients;
    }

    @Override
    public List<EmiStack> getOutputs() {
        List<EmiStack> outputs = new ObjectArrayList<>();

        for (var entry : recipe.outputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            outputs.addAll(entry.getValue().stream()
                    .flatMap(content -> cap.getRecipeViewerStacks(content).stream()
                            .map(entryList -> ObjectFloatPair.of(entryList, (float) content.chance() / content.maxChance())))
                    .map(pair -> EmiStackConverter.convertToEmiEntry(pair.left(), pair.rightFloat(), UnaryOperator.identity()))
                    .map(EmiIngredient::getEmiStacks)
                    .flatMap(List::stream)
                    .toList());
        }

        return outputs;
    }
}
