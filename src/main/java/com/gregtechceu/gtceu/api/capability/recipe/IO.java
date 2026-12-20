package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.util.StringRepresentable;

import brachy.modularui.drawable.UITexture;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * The capability can be input or output or both
 */
public enum IO implements StringRepresentable {

    IN("import"),
    OUT("export"),
    BOTH("both"),
    NONE("none");

    private final String localeName;
    @Getter
    public final UITexture uiTexture;
    public final String lowercaseName;

    IO(String localeName) {
        this.localeName = localeName;
        this.lowercaseName = name().toLowerCase(Locale.ROOT);
        this.uiTexture = UITexture.fullImage(GTCEu.id("textures/gui/icon/io_mode/" + localeName + ".png"));
    }

    @Override
    public @NotNull String getSerializedName() {
        return localeName;
    }

    public static String getTitle() {
        return "common.gtceu.io.title";
    }

    public String getTooltip() {
        return "common.gtceu.io." + localeName;
    }

    public boolean support(IO io) {
        if (io == this) return true;
        if (io == NONE) return false;
        return this == BOTH;
    }
}
