package com.gregtechceu.gtceu.core.mixins.jei;

import com.gregtechceu.gtceu.client.TooltipsHandler;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.fluids.FluidStack;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mezz.jei.forge.platform.FluidHelper;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(FluidHelper.class)
public class FluidHelperMixin {

    @WrapMethod(method = "getTooltip(Ljava/util/List;Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraft/world/item/TooltipFlag;)V",
                remap = false,
                require = 0)
    private void gtceu$appendFluidTooltips(List<Component> tooltip, FluidStack ingredient, TooltipFlag tooltipFlag,
                                           Operation<Void> original) {
        original.call(tooltip, ingredient, tooltipFlag);
        TooltipsHandler.appendFluidTooltips(ingredient, tooltip::add, tooltipFlag);
    }
}
