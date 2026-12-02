package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LatheRecipeLogic extends RecipeLogic {

    // Non-Rod recipes retain normal lathe behavior.
    public static final String BOOST_WITH_LUBRICANT = "boost_with_lubricant";
    public static final int LUBRICANT_AMOUNT = 25;

    public static final GTRecipeType.ICustomRecipeLogic REPRESENTATIVE_RECIPES = new GTRecipeType.ICustomRecipeLogic() {

        @Override
        public @Nullable GTRecipe createCustomRecipe(IRecipeCapabilityHolder holder) {
            // Recipe selection remains in the machine logic
            return null;
        }

        @Override
        public void buildRepresentativeRecipes() {
            var type = GTRecipeTypes.LATHE_RECIPES;
            for (var category : type.getCategories()) {
                for (var recipe : List.copyOf(type.getRecipesInCategory(category))) {
                    // Both viewers may use this hook, don't actually generate recipeDB entries for synth representative
                    // recipes.
                    if (recipe.id.getPath().startsWith("/")) continue;
                    var lubricated = createLubricatedRecipe(recipe);
                    if (lubricated == null) continue;
                    lubricated.id = recipe.id.withPrefix("/").withSuffix("_lubricated");
                    type.addToCategoryMap(category, lubricated);
                }
            }
        }
    };

    private static boolean useRodLogic(GTRecipe recipe) {
        return recipe.data.contains(BOOST_WITH_LUBRICANT);
    }

    private static @Nullable Item getRodItem(GTRecipe recipe) {
        if (!recipe.data.contains(BOOST_WITH_LUBRICANT)) return null;

        var rodId = ResourceLocation.tryParse(recipe.data.getString(BOOST_WITH_LUBRICANT));
        if (rodId != null && BuiltInRegistries.ITEM.containsKey(rodId)) {
            return BuiltInRegistries.ITEM.get(rodId);
        }
        return null;
    }

    @Override
    public boolean checkMatchedRecipeAvailable(GTRecipe match) {
        var prepared = createLubricatedRecipe(match);
        if (prepared == null) return super.checkMatchedRecipeAvailable(match);

        if (RecipeHelper.handleRecipe(getRLMachine(), match, IO.IN,
                Collections.singletonMap(FluidRecipeCapability.CAP, prepared.inputs.get(FluidRecipeCapability.CAP)),
                Collections.emptyMap(), false, true).isSuccess()) {
            return super.checkMatchedRecipeAvailable(prepared);
        }
        return super.checkMatchedRecipeAvailable(match);
    }

    /** Creates the lubricated variant shared by XEI's and logic. */
    public static @Nullable GTRecipe createLubricatedRecipe(GTRecipe match) {
        var rod = getRodItem(match);
        if (rod == null) return null;

        var wet = match.recipeType.recipeBuilder(match.id)
                .inputFluids(GTMaterials.Lubricant, LUBRICANT_AMOUNT)
                .outputItems(rod, 2).buildRawRecipe();
        // Handle before modifiers so lube is handled properly, eg. 2 parallel = 50mb lube.
        var prepared = match.copy();
        prepared.inputs.putAll(wet.inputs);
        prepared.outputs.put(ItemRecipeCapability.CAP, wet.outputs.get(ItemRecipeCapability.CAP));
        return prepared;
    }

    @Override
    public void findAndHandleRecipe() {
        // Recheck lubricant before reusing a cached rod recipe.
        if (lastUnrolledRecipe != null && useRodLogic(lastUnrolledRecipe)) markLastRecipeDirty();
        super.findAndHandleRecipe();
    }

    @Override
    public void onRecipeFinish() {
        // Finish the current operation unchanged, then recheck it.
        if (useRodLogic(Objects.requireNonNull(lastRecipe))) markLastRecipeDirty();
        super.onRecipeFinish();
    }

    public enum RodConfig {
        // Always output 1 rod + 2 small dust
        ONE,
        // Output 2 rods if lubricated
        LUBRICATED,
        // Always output 2 rods.
        TWO
    }
}
