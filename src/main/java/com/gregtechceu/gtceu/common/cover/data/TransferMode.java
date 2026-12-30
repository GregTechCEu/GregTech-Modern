package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import lombok.Getter;

public enum TransferMode implements DescriptiveEnum {

    TRANSFER_ANY("transfer_any", 1),
    TRANSFER_EXACT("transfer_exact", 1024),
    KEEP_EXACT("keep_exact", 1024),
    TRANSFER_MULTIPLE("transfer_multiple", 1024),
    KEEP_MULTIPLE("keep_multiple", 1024);

    public static final TransferMode[] VALUES = values();

    @Getter
    public final String localeName;
    public final int maxStackSize;
    @Getter
    private final Component name;
    @Getter
    private final Component description;

    TransferMode(String localeName, int maxStackSize) {
        this.localeName = localeName;
        this.maxStackSize = maxStackSize;
        this.name = Component.translatable("cover.gtceu.transfer_mode." + localeName);
        this.description = Component.translatable("cover.gtceu.transfer_mode." + localeName + ".description")
                .withStyle(ChatFormatting.GRAY);
    }

    public Component getTitle() {
        return Component.translatable("cover.gtceu.transfer_mode.title");
    }

    public static final int MAX_SIZE_STACK = 1024;
}
