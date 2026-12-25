package com.gregtechceu.gtceu.api.fluids;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

import lombok.Getter;

public enum MaterialFluidState {

    LIQUID("material.gtceu.fluid_state.liquid", CustomTags.LIQUID_FLUIDS),
    GAS("material.gtceu.fluid_state.gas", Tags.Fluids.GASEOUS),
    PLASMA("material.gtceu.fluid_state.plasma", CustomTags.PLASMA_FLUIDS),
    ;

    @Getter
    private final String translationKey;
    @Getter
    private final TagKey<Fluid> tagKey;

    MaterialFluidState(String translationKey, TagKey<Fluid> tagKey) {
        this.translationKey = translationKey;
        this.tagKey = tagKey;
    }
}
