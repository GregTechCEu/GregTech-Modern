package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import lombok.Getter;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public enum FilterMode implements DescriptiveEnum {

    FILTER_INSERT("filter_insert"),
    FILTER_EXTRACT("filter_extract"),
    FILTER_BOTH("filter_both");

    public static final FilterMode[] VALUES = values();

    @Getter
    private final Component name;
    @Getter
    private final Component description;

    public final String localeName;

    FilterMode(String localeName) {
        this.localeName = localeName;
        this.name = Component.translatable("cover.gtceu.filter_mode." + localeName);
        this.description = Component.translatable("cover.gtceu.filter_mode." + localeName + ".description")
                .withStyle(ChatFormatting.GRAY);
    }

    public Component getTitle() {
        return Component.translatable("cover.gtceu.filter_mode.title");
    }

    public boolean filters(IO io) {
        return (this == FILTER_INSERT && io.support(IO.IN)) || (this == FILTER_EXTRACT && io.support(IO.OUT)) ||
                (this == FILTER_BOTH);
    }
}
