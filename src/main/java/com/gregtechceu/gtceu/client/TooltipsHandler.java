package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.fluids.FluidConstants;
import com.gregtechceu.gtceu.api.fluids.FluidState;
import com.gregtechceu.gtceu.api.fluids.GTFluid;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTFluids;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.fluid.potion.PotionFluidHelper;
import com.gregtechceu.gtceu.common.item.datacomponents.FormatStringList;
import com.gregtechceu.gtceu.utils.GTStringUtils;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.GlobalPosWithRot;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.EmptyFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import com.mojang.datafixers.util.Either;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

@OnlyIn(Dist.CLIENT)
public class TooltipsHandler {

    public static void appendTooltips(ItemStack stack, TooltipFlag flag, List<Component> tooltips,
                                      Item.TooltipContext context) {
        // Formula
        var materialEntry = ChemicalHelper.getMaterialEntry(stack.getItem());
        if (materialEntry != null) {
            var formula = materialEntry.material().getChemicalFormula();
            if (!formula.isEmpty()) {
                tooltips.add(1, Component.literal(formula).withStyle(ChatFormatting.YELLOW));
            }
        }

        /*
         * // Make the advanced tooltips (durability, item registry name, nbt info) be displayed after the tooltips GT adds
         * Component advancedNBT = null;
         * Component advancedItemRegistryKey = null;
         * Component advancedDurability = null;
         * 
         * if (flag.isAdvanced()) {
         * if (stack.hasTag()) {
         * advancedNBT = tooltips.remove(tooltips.size() - 1);
         * }
         * advancedItemRegistryKey = tooltips.remove(tooltips.size() - 1);
         * if (stack.isDamaged()) {
         * advancedDurability = tooltips.remove(tooltips.size() - 1);
         * }
         * }
         */

        if (stack.getItem() instanceof BucketItem bucket) {
            var fluid = bucket.content;
            if (!(fluid instanceof EmptyFluid)) {
                appendFluidTooltips(new FluidStack(fluid, FluidType.BUCKET_VOLUME), tooltips::add, flag, context);
            }
        } else if (stack.getItem() instanceof MilkBucketItem) {
            appendFluidTooltips(GTMaterials.Milk.getFluid(FluidType.BUCKET_VOLUME), tooltips::add, flag, context);
        }

        Either<Material, MaterialEntry> material = HazardProperty.getValidHazardMaterial(stack);
        if (material != null) {
            GTUtil.appendHazardTooltips(material.map(UnaryOperator.identity(), MaterialEntry::material), tooltips);
        }

        // if (advancedDurability != null) tooltips.add(advancedDurability);
        // if (advancedItemRegistryKey != null) tooltips.add(advancedItemRegistryKey);
        // if (advancedNBT != null) tooltips.add(advancedNBT);
    }

    public static void appendAttributeTooltips(ItemStack stack, Consumer<Component> tooltips, AttributeTooltipContext context) {
        stack.addToTooltip(GTDataComponents.BINDING_DATA, context, tooltips, context.flag());
        stack.addToTooltip(GTDataComponents.COMPUTER_MONITOR_CONFIG, context, tooltips, context.flag());

        if (stack.has(GTDataComponents.MONITOR_TARGET)) {
            GlobalPosWithRot target = stack.get(GTDataComponents.MONITOR_TARGET);
            BlockPos pos = target.pos();
            tooltips.accept(Component.translatable(
                    "tooltip.gtceu.wireless_transmitter_bind",
                    Component.literal("" + pos.toShortString()).withStyle(ChatFormatting.GOLD),
                    Component.literal("" + pos.getY()).withStyle(ChatFormatting.GOLD),
                    Component.literal("" + pos.getZ()).withStyle(ChatFormatting.GOLD),
                    Component.translatable("gtceu.direction.tooltip." + target.side().getName())
                            .withStyle(ChatFormatting.DARK_PURPLE),
                    Component.translatable(target.dimension().location().toLanguageKey(Level.TRANSLATION_PREFIX))
                            .withStyle(ChatFormatting.DARK_PURPLE)));
        }
        if (!stack.has(GTDataComponents.RESEARCH_ITEM) && stack.has(GTDataComponents.DATA_COPY_POS)) {
            BlockPos pos = stack.get(GTDataComponents.DATA_COPY_POS);
            tooltips.accept(Component.translatable("gui.gtceu.machine.pattern_buffer.proxy_bind",
                    Component.literal("" + pos.getX()).withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.literal("" + pos.getY()).withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.literal("" + pos.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE)));
        }
        if (stack.has(GTDataComponents.COMPUTER_MONITOR_DATA)) {
            FormatStringList list = stack.getOrDefault(GTDataComponents.COMPUTER_MONITOR_DATA, FormatStringList.EMPTY);
            tooltips.accept(Component.translatable("tooltip.gtceu.computer_monitor_data",
                    GTStringUtils.toCompactedComponent(list.lines())));
        }
        if (!stack.has(GTDataComponents.DATA_COPY_POS)) {
            stack.addToTooltip(GTDataComponents.RESEARCH_ITEM, context, tooltips, context.flag());
        }
    }

    public static void appendFluidTooltips(FluidStack fluidStack, Consumer<Component> tooltips, TooltipFlag flag,
                                           Item.TooltipContext context) {
        Fluid fluid = fluidStack.getFluid();
        int amount = fluidStack.getAmount();
        FluidType fluidType = fluid.getFluidType();

        if (fluidType == GTFluids.POTION.getType()) {
            if (fluidStack.is(FluidTags.WATER)) {
                return;
            }
            PotionFluidHelper.addPotionTooltip(fluidStack, tooltips, context);
            return;
        }

        var material = ChemicalHelper.getMaterial(fluid);
        if (material != null) {
            if (material.requiresMetalFreezing() && fluid.isSame(material.getFluid(FluidStorageKeys.LIQUID))) {
                tooltips.accept(Component.translatable("material.gtceu.fluid_requires_metal_freezing")
                        .withStyle(ChatFormatting.GOLD));
            }
            var formula = material.getChemicalFormula();
            if (formula != null && !formula.isEmpty()) {
                tooltips.accept(Component.literal(formula).withStyle(ChatFormatting.YELLOW));
            }

            if (material.hasProperty(PropertyKey.INGOT)) {
                if (GTUtil.isShiftDown() && amount >= GTValues.L) {
                    long ingots = amount / GTValues.L;
                    long remainder = amount % GTValues.L;
                    String fluidAmount = String.format(" %,d mB = %,d * %d mB", amount, ingots, GTValues.L);
                    if (remainder != 0) {
                        fluidAmount += String.format(" + %d mB", remainder);
                    }
                    tooltips.accept(GTCommonComponents.FLUID_AMOUNT.copy().withStyle(ChatFormatting.GRAY)
                            .append(Component.literal(fluidAmount)));
                }
            }
        }

        if (fluid instanceof GTFluid attributedFluid) {
            FluidState state = attributedFluid.getState();
            tooltips.accept(Component.translatable(state.getTranslationKey()).withStyle(ChatFormatting.GREEN));
            attributedFluid.getAttributes().forEach(a -> a.appendFluidTooltips(tooltips));
        } else {
            String key = "material.gtceu.fluid_state." + (fluidType.isLighterThanAir() ? "gas" : "liquid");
            tooltips.accept(Component.translatable(key));
        }

        tooltips.accept(Component.translatable("material.gtceu.fluid_property.temperature",
                FormattingUtil.formatTemperature(fluidType.getTemperature())).withStyle(ChatFormatting.RED));
        if (fluidType.getTemperature() < FluidConstants.CRYOGENIC_FLUID_THRESHOLD) {
            tooltips.accept(
                    Component.translatable("material.gtceu.fluid_property.cryogenic").withStyle(ChatFormatting.AQUA));
        }
    }
}
