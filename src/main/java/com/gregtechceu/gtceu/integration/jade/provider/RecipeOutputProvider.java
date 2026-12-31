package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.integration.jade.GTElementHelper;
import com.gregtechceu.gtceu.utils.codec.GTCodecUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.IElementHelper;
import snownee.jade.util.FluidTextHelper;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class RecipeOutputProvider extends MachineTraitProvider<RecipeLogic, CompoundTag> {

    public RecipeOutputProvider() {
        super(GTCEu.id("recipe_output_info"), RecipeLogic.class);
    }

    @Override
    protected CompoundTag write(RecipeLogic recipeLogic) {
        CompoundTag data = new CompoundTag();

        if (!recipeLogic.isWorking()) {
            return data;
        }
        data.putBoolean("Working", recipeLogic.isWorking());
        GTRecipe recipe = recipeLogic.getLastUnrolledRecipe();
        if (recipe == null) {
            return data;
        }
        var itemContents = recipe.getOutputContents(ItemRecipeCapability.CAP);
        var fluidContents = recipe.getOutputContents(FluidRecipeCapability.CAP);
        int runs = recipe.getTotalRuns();

        var ops = recipeLogic.getMachine().getLevel()
                .registryAccess().createSerializationContext(NbtOps.INSTANCE);

        ListTag itemTags = new ListTag();
        for (Content item : itemContents) {
            CompoundTag itemTag;
            SizedIngredient content = ItemRecipeCapability.CAP.of(item.content());
            if (content.ingredient().getCustomIngredient() instanceof IntProviderIngredient provider) {

                // don't roll for output but do copy for chance and batch
                IntProviderIngredient chanced = provider;
                if (item.chance() < item.maxChance()) {
                    double countD = ((double) runs * item.chance()) / item.maxChance();
                    chanced = ItemRecipeCapability.CAP.copyWithModifier(provider,
                            ContentModifier.multiplier(countD));
                }
                itemTag = (CompoundTag) GTCodecUtils.encodeMap(chanced, chanced.getType().codec(), ops)
                        .result().orElse(new CompoundTag());
            } else {
                ItemStack[] stacks = content.getItems();
                if (stacks.length == 0 || stacks[0].isEmpty()) continue;
                ItemStack stack = stacks[0];
                // A parallel recipe's output can exceed ItemStack.CODEC's limit of 99.
                itemTag = ItemStack.SINGLE_ITEM_CODEC.encodeStart(ops, stack)
                        .map(tag -> (CompoundTag) tag)
                        .getOrThrow();
                int count = stack.getCount();
                if (item.chance() < item.maxChance()) {
                    count = getChancedAmount(item, count, runs);
                }
                itemTag.putInt("count", count);
            }
            itemTags.add(itemTag);
        }

        if (!itemTags.isEmpty()) {
            data.put("OutputItems", itemTags);
        }

        ListTag fluidTags = new ListTag();
        for (var fluid : fluidContents) {
            FluidIngredient ingredient = FluidRecipeCapability.CAP.of(fluid.content()).ingredient();
            var fluidTag = new CompoundTag();
            if (ingredient instanceof IntProviderFluidIngredient provider) {
                // don't bother rolling output for nothing
                if (fluid.chance() < fluid.maxChance()) {
                    double countD = ((double) runs * fluid.chance()) / fluid.maxChance();
                    provider = FluidRecipeCapability.CAP.copyWithModifier(provider,
                            ContentModifier.multiplier(countD));
                }
                fluidTag = IntProviderFluidIngredient.CODEC.codec().encodeStart(ops, provider)
                        .map(tag -> (CompoundTag) tag)
                        .getOrThrow();
            } else {
                FluidStack[] stacks = FluidRecipeCapability.CAP.of(fluid.content()).getFluids();
                if (stacks.length == 0) continue;
                if (stacks[0].isEmpty()) continue;
                var stack = stacks[0];

                fluidTag = FluidStack.CODEC.encodeStart(ops, stack)
                        .map(tag -> (CompoundTag) tag)
                        .getOrThrow();
                if (fluid.chance() < fluid.maxChance()) {
                    fluidTag.putInt("amount", getChancedAmount(fluid, stack.getAmount(), runs));
                }
            }
            fluidTags.add(fluidTag);
        }

        if (!fluidTags.isEmpty()) {
            data.put("OutputFluids", fluidTags);
        }

        return data;
    }

    private static int getChancedAmount(Content output, int amount, int runs) {
        double expected = (double) amount * runs * output.chance() / output.maxChance();
        return Math.clamp(Math.round(expected), 1, Integer.MAX_VALUE);
    }

    @Override
    protected void addTooltip(CompoundTag capData, ITooltip tooltip, Player player, BlockAccessor block,
                              BlockEntity blockEntity, IPluginConfig config) {
        if (!capData.getBoolean("Working")) {
            return;
        }
        var ops = block.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);

        List<SizedIngredient> outputItems = new ArrayList<>();
        if (capData.contains("OutputItems", Tag.TAG_LIST)) {
            ListTag itemTags = capData.getList("OutputItems", Tag.TAG_COMPOUND);
            if (!itemTags.isEmpty()) {
                for (Tag tag : itemTags) {
                    if (tag instanceof CompoundTag tCompoundTag) {
                        if (tCompoundTag.contains("count_provider")) {
                            var ingredient = IntProviderIngredient.CODEC.codec()
                                    .parse(ops, tCompoundTag).getOrThrow();
                            outputItems.add(new SizedIngredient(ingredient.toVanilla(), 1));
                        } else {
                            ItemStack stack = ItemStack.SINGLE_ITEM_CODEC.parse(ops, tag).getOrThrow();
                            if (!stack.isEmpty()) {
                                int count = Math.max(1, tCompoundTag.getInt("count"));
                                outputItems.add(new SizedIngredient(RecipeHelper.makeItemIngredient(stack), count));
                            }
                        }
                    }
                }
            }
        }
        List<SizedFluidIngredient> outputFluids = new ArrayList<>();
        if (capData.contains("OutputFluids", Tag.TAG_LIST)) {
            ListTag fluidTags = capData.getList("OutputFluids", Tag.TAG_COMPOUND);
            for (Tag tag : fluidTags) {
                if (tag instanceof CompoundTag tCompoundTag) {
                    if (tCompoundTag.contains("count_provider")) {
                        var ingredient = IntProviderFluidIngredient.CODEC.codec()
                                .parse(ops, tCompoundTag).getOrThrow();
                        outputFluids.add(new SizedFluidIngredient(ingredient, 1));
                    } else {
                        FluidStack stack = FluidStack.CODEC.parse(ops, tag).getOrThrow();
                        if (!stack.isEmpty()) {
                            outputFluids.add(RecipeHelper.makeOutputSizedFluidIngredient(stack));
                        }
                    }
                }
            }
        }
        if (!outputItems.isEmpty() || !outputFluids.isEmpty()) {
            tooltip.add(Component.translatable("integration.gtceu.jade.recipe_output"));
        }
        addItemTooltips(tooltip, outputItems);
        addFluidTooltips(tooltip, outputFluids);
    }

    private void addItemTooltips(ITooltip iTooltip, List<SizedIngredient> outputItems) {
        IElementHelper helper = IElementHelper.get();
        for (SizedIngredient itemOutput : outputItems) {
            if (itemOutput == null || itemOutput.ingredient().hasNoItems()) {
                continue;
            }
            ItemStack icon = itemOutput.getItems()[0].copyWithCount(1);
            MutableComponent text = CommonComponents.space();
            if (itemOutput.ingredient().getCustomIngredient() instanceof IntProviderFluidIngredient provider) {
                text.append(Component.translatable("gui.gtceu.recipe_content.range",
                        provider.getCountProvider().getMinValue(),
                        provider.getCountProvider().getMaxValue()));
            } else {
                text.append(String.valueOf(itemOutput.count()));
            }
            text.append(Component.translatable("gui.gtceu.recipe_content.times_item",
                    getItemName(icon))
                    .withStyle(ChatFormatting.WHITE));

            iTooltip.add(helper.smallItem(icon));
            iTooltip.append(text);
        }
    }

    private void addFluidTooltips(ITooltip iTooltip, List<SizedFluidIngredient> outputFluids) {
        for (SizedFluidIngredient fluidOutput : outputFluids) {
            if (fluidOutput == null || fluidOutput.ingredient().hasNoFluids()) {
                continue;
            }
            FluidStack fluid = fluidOutput.getFluids()[0];
            MutableComponent text = CommonComponents.space();
            if (fluidOutput.ingredient() instanceof IntProviderFluidIngredient provider) {
                text.append(Component.translatable("gui.gtceu.recipe_content.range",
                        FluidTextHelper.getUnicodeMillibuckets(provider.getCountProvider().getMinValue(), true),
                        FluidTextHelper.getUnicodeMillibuckets(provider.getCountProvider().getMaxValue(), true)));
            } else {
                text.append(FluidTextHelper.getUnicodeMillibuckets(fluidOutput.amount(), true));
            }
            text.append(CommonComponents.space())
                    .append(getFluidName(fluid))
                    .withStyle(ChatFormatting.WHITE);

            iTooltip.add(GTElementHelper.smallFluid(getFluid(fluid)));
            iTooltip.append(text);
        }
    }

    private Component getItemName(ItemStack stack) {
        return stack.getHoverName().copy().withStyle(ChatFormatting.WHITE);
    }

    private Component getFluidName(FluidStack stack) {
        return ComponentUtils.wrapInSquareBrackets(stack.getHoverName()).withStyle(ChatFormatting.WHITE);
    }

    private JadeFluidObject getFluid(FluidStack stack) {
        return JadeFluidObject.of(stack.getFluid(), stack.getAmount());
    }
}
