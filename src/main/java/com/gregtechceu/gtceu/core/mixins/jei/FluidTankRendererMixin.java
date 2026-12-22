package com.gregtechceu.gtceu.core.mixins.jei;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.fluids.FluidStack;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mezz.jei.library.render.FluidTankRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = FluidTankRenderer.class, remap = false)
public class FluidTankRendererMixin {

    @Shadow
    @Final
    private int width;
    @Shadow
    @Final
    private int height;

    @WrapMethod(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Ljava/lang/Object;II)V", remap = false)
    private void gtceu$drawFreezingIndicator(GuiGraphics graphics, Object ingredient, int x, int y,
                                             Operation<Void> original) {
        original.call(graphics, ingredient, x, y);
        if (!(ingredient instanceof FluidStack stack) || stack.isEmpty() || width < 6 || height < 6) return;
        var fluid = stack.getFluid();
        var material = ChemicalHelper.getMaterial(fluid);
        if (material == null || !material.requiresMetalFreezing() ||
                !fluid.isSame(material.getFluid(FluidStorageKeys.LIQUID)))
            return;
        graphics.pose().pushPose();
        graphics.pose().translate(x + width - 5, y, 200);
        graphics.pose().scale(0.75f, 0.75f, 1.0f);
        graphics.blit(GTCEu.id("textures/gui/fluid_overlay/flame.png"), 0, 0, 0, 0, 8, 8, 8, 8);
        graphics.pose().popPose();
    }
}
