package com.gregtechceu.gtceu.integration.kjs.events;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.world.item.Item;

import dev.latvian.mods.kubejs.event.EventJS;

import java.util.function.UnaryOperator;

public class RegisterSpoilablesEventJS extends EventJS {

    public RegisterSpoilablesEventJS() {}

    public void add(Item item, UnaryOperator<SpoilableItemBehavior.Builder> builderUnaryOperator) {
        SpoilUtils.SPOILABLES.put(item, builderUnaryOperator.apply(SpoilableItemBehavior.builder()).build());
    }
}
