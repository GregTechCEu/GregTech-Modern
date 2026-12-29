package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import lombok.Getter;

public enum ManualIOMode implements DescriptiveEnum {

    DISABLED("disabled"),
    FILTERED("filtered"),
    UNFILTERED("unfiltered");

    public static final ManualIOMode[] VALUES = values();

    public final String localeName;
    @Getter
    private final Component name;
    @Getter
    private final Component description;

    ManualIOMode(String localeName) {
        this.localeName = localeName;
        this.name = Component.translatable("cover.gtceu.manual_io_mode." + localeName);
        this.description = Component.translatable("cover.gtceu.manual_io_mode." + localeName + ".description")
                .withStyle(ChatFormatting.GRAY);
    }

    public Component getTitle() {
        return Component.translatable("cover.gtceu.manual_io_mode.title");
    }
}
