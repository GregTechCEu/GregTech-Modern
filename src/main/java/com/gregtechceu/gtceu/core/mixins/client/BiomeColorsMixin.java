package com.gregtechceu.gtceu.core.mixins.client;

import com.gregtechceu.gtceu.client.EnvironmentalHazardClientHandler;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BiomeColors.class)
public class BiomeColorsMixin {

    @ModifyReturnValue(method = "getAverageColor", at = @At("RETURN"))
    private static int gtceu$tweakBiomeTintWithHazards(int original, BlockAndTintGetter level, BlockPos blockPos) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return original;
        }
        return EnvironmentalHazardClientHandler.INSTANCE.colorZone(original, SectionPos.of(blockPos));
    }
}
