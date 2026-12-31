package com.gregtechceu.gtceu.utils.lang;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;

@FunctionalInterface
public interface CustomTooltipProvider<T> {

    void addTooltips(T stack, Item.TooltipContext context, List<Component> tooltips);
}
