package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import lombok.Getter;

public enum DistributionMode implements DescriptiveEnum {

    ROUND_ROBIN_GLOBAL("round_robin_global"),
    ROUND_ROBIN_PRIO("round_robin_prio"),
    INSERT_FIRST("insert_first");

    public static final DistributionMode[] VALUES = values();
    private static final float OFFSET = 1.0f / VALUES.length;

    public final String localeName;
    @Getter
    private final Component name;
    @Getter
    private final Component description;

    DistributionMode(String localeName) {
        this.localeName = localeName;
        this.name = Component.translatable("cover.gtceu.conveyor.distribution_mode." + localeName);
        this.description = Component.translatable("cover.gtceu.conveyor.distribution_mode." + localeName + ".description")
                .withStyle(ChatFormatting.GRAY);
    }

    public Component getTitle() {
        return Component.translatable("cover.gtceu.conveyor.distribution_mode.title");
    }
}
