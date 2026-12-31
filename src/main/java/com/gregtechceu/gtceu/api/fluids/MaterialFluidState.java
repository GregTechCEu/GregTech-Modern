package com.gregtechceu.gtceu.api.fluids;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

import lombok.Getter;

public enum MaterialFluidState {

    LIQUID("gtceu.material.fluid_state.liquid", CustomTags.LIQUID_FLUIDS),
    GAS("gtceu.material.fluid_state.gas", Tags.Fluids.GASEOUS),
    PLASMA("gtceu.material.fluid_state.plasma", CustomTags.PLASMA_FLUIDS),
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
