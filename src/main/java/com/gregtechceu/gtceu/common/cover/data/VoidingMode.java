package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;
import com.gregtechceu.gtceu.utils.lang.LangUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum VoidingMode implements DescriptiveEnum {

    VOID_ANY("cover.gtceu.voiding.voiding_mode.void_any", "void_any", 1),
    VOID_OVERFLOW("cover.gtceu.voiding.voiding_mode.void_overflow", "void_overflow", 1024);

    private final Component name;
    private final Component description;
    public final int maxStackSize;

    VoidingMode(String name, String textureName, int maxStackSize) {
        this.name = Component.translatable(name);
        this.description = Component.translatable(name + ".description").withStyle(ChatFormatting.GRAY);
        this.maxStackSize = maxStackSize;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("cover.gtceu.voiding.voiding_mode.title");
    }

    @Override
    public Component getName() {
        return name;
    }

    @Override
    public Component getDescription() {
        return description;
    }
}
