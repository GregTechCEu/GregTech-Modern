package com.gregtechceu.gtceu.integration.recipeviewer.jei;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.core.mixins.mui.ModularUIJeiRecipeAccessor;
import com.gregtechceu.gtceu.integration.recipeviewer.widgets.MultiblockPreviewWidget;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.integration.jei.recipe.ModularUIJeiCategory;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class MultiblockInfoJeiCategory extends ModularUIJeiCategory<MultiblockMachineDefinition> {

    public final static RecipeType<MultiblockMachineDefinition> RECIPE_TYPE = new RecipeType<>(
            GTCEu.id("multiblock_info"),
            MultiblockMachineDefinition.class);

    public static final int WIDTH = 300;
    public static final int HEIGHT = 230;
    public static final int SCHEMA_WIDTH = 150;
    public static final int SCHEMA_HEIGHT = 150;

    private final IDrawable icon;

    public MultiblockInfoJeiCategory(IJeiHelpers helpers) {
        super(v -> new MultiblockPreviewWidget(v, null, SCHEMA_WIDTH, SCHEMA_HEIGHT, false), MachineDefinition::getId);
        IGuiHelper guiHelper = helpers.getGuiHelper();
        this.icon = guiHelper.createDrawableItemStack(GTMultiMachines.ELECTRIC_BLAST_FURNACE.asStack());
    }

    public static void registerRecipes(IRecipeRegistration registry) {
        registry.addRecipes(RECIPE_TYPE, GTRegistries.MACHINES.values().stream()
                .filter(MultiblockMachineDefinition.class::isInstance)
                .map(MultiblockMachineDefinition.class::cast)
                .filter(MultiblockMachineDefinition::isRenderXEIPreview)
                .toList());
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(MultiblockMachineDefinition recipe) {
        return recipe.getId();
    }

    @Override
    public RecipeType<MultiblockMachineDefinition> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public int getMaxWidth() {
        return WIDTH;
    }

    @Override
    public int getMaxHeight() {
        return HEIGHT;
    }

    @Override
    public void setupRecipeIngredients(IRecipeLayoutBuilder builder, MultiblockMachineDefinition definition,
                                       IFocusGroup focuses) {
        List<ItemStack> containedBlocks = new ArrayList<>();

        builder.addSlot(RecipeIngredientRole.OUTPUT).addIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(definition.getBlock()));

        var recipeUI = ((MultiblockPreviewWidget)((Function<MultiblockMachineDefinition, IWidget>) ((ModularUIJeiRecipeAccessor) this)
                .getRecipeUI()).apply(definition));
        if (recipeUI.getMultiblockSchemaInfo() == null) return;
        recipeUI.getMultiblockSchemaInfo().refreshSchema(definition, Direction.NORTH, Direction.UP, false, null);
        var blockCounts = recipeUI.getMultiblockSchemaInfo().getBlockCounts();
        blockCounts.forEach((block, count) -> containedBlocks.add(new ItemStack(block.asItem(), count)));

        for (var stack : containedBlocks) {
            builder.addSlot(RecipeIngredientRole.INPUT).addIngredient(VanillaTypes.ITEM_STACK, stack);
        }
    }

    @Override
    public Component getTitle() {
        return Component.translatable("recipeviewer.gtceu.category.multiblock_info");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }
}
