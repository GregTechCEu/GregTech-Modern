package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import brachy.modularui.drawable.UITexture;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * The capability can be input or output or both
 */
public enum IO implements DescriptiveEnum, StringRepresentable {

    IN("import"),
    OUT("export"),
    BOTH("both"),
    NONE("none");

    private final String localeName;
    @Getter
    public final UITexture uiTexture;
    public final String lowercaseName;
    private final Component tooltip;

    IO(String localeName) {
        this.localeName = localeName;
        this.lowercaseName = name().toLowerCase(Locale.ROOT);
        this.uiTexture = UITexture.fullImage("gtceu:textures/gui/icon/io_mode/" + localeName + ".png");
        this.tooltip = Component.translatable("common.gtceu.io." + localeName);
    }

    @Override
    public @NotNull String getSerializedName() {
        return localeName;
    }

    public Component getTitle() {
        return Component.translatable("common.gtceu.io.title");
    }

    @Override
    public Component getName() {
        return tooltip;
    }

    @Override
    public Component getDescription() {
        return tooltip;
    }

    public boolean support(IO io) {
        if (io == this) return true;
        if (io == NONE) return false;
        return this == BOTH;
    }
}
