package com.gregtechceu.gtceu.utils.lang;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;

import org.jetbrains.annotations.Nullable;

import java.util.List;

@FunctionalInterface
public interface CustomTooltipProvider<T> {

    void addTooltips(T stack, @Nullable BlockGetter level, List<Component> tooltips);
}
