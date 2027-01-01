package com.gregtechceu.gtceu.integration.recipeviewer.emi.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;

import net.minecraft.world.item.crafting.Ingredient;

import brachy.modularui.integration.emi.EmiStackConverter;
import brachy.modularui.integration.emi.recipe.ModularUIEmiRecipe;
import dev.emi.emi.api.forge.ForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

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

        var items = recipe.getInputContents(ItemRecipeCapability.CAP);
        var fluids = recipe.getInputContents(FluidRecipeCapability.CAP);

        for (var itemContent : items) {
            float chance = (float) itemContent.chance() / itemContent.maxChance();

            var mapped = ItemRecipeCapability
                    .mapIngredientToEntryList(ItemRecipeCapability.CAP.of(itemContent.content()));

            ingredients.add(EmiStackConverter.ITEM.convertTo(mapped, chance, UnaryOperator.identity()));
        }

        for (var fluidContent : fluids) {
            float chance = (float) fluidContent.chance() / fluidContent.maxChance();

            var mapped = FluidRecipeCapability
                    .mapIngredientToEntryList(FluidRecipeCapability.CAP.of(fluidContent.content()));

            ingredients.add(EmiStackConverter.FLUID.convertTo(mapped, chance, UnaryOperator.identity()));
        }

        for (var entry : recipe.inputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            ingredients.addAll(entry.getValue().stream()
                    .map(cap::getRecipeViewerStacks)
                    .flatMap(List::stream)
                    .map(Ingredient::of)
                    .map(EmiIngredient::of)
                    .toList());
            ingredients.addAll(entry.getValue().stream()
                    .map(cap::getRecipeViewerFluidStacks)
                    .flatMap(List::stream)
                    .map(ForgeEmiStack::of)
                    .toList());
        }

        return ingredients;
    }

    @Override
    public List<EmiStack> getOutputs() {
        List<EmiStack> outputs = new ObjectArrayList<>();

        var items = recipe.getOutputContents(ItemRecipeCapability.CAP);
        var fluids = recipe.getOutputContents(FluidRecipeCapability.CAP);

        for (var itemContent : items) {
            float chance = (float) itemContent.chance() / itemContent.maxChance();

            var mapped = ItemRecipeCapability
                    .mapIngredientToEntryList(ItemRecipeCapability.CAP.of(itemContent.content()));

            outputs.add(EmiStack.of(mapped.getStacks().get(0)).setChance(chance));
        }

        for (var fluidContent : fluids) {
            float chance = (float) fluidContent.chance() / fluidContent.maxChance();

            var mapped = FluidRecipeCapability
                    .mapIngredientToEntryList(FluidRecipeCapability.CAP.of(fluidContent.content()));
            var fluid = mapped.getStacks().get(0);
            outputs.add(EmiStack.of(fluid.getFluid(), fluid.getAmount()).setChance(chance));
        }

        for (var entry : recipe.outputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            outputs.addAll(entry.getValue().stream()
                    .map(cap::getRecipeViewerStacks)
                    .flatMap(List::stream)
                    .map(EmiStack::of)
                    .toList());
            outputs.addAll(entry.getValue().stream()
                    .map(cap::getRecipeViewerFluidStacks)
                    .flatMap(List::stream)
                    .map(s -> EmiStack.of(s.getFluid(), s.getAmount()))
                    .toList());
        }

        return outputs;
    }
}
