package com.gregtechceu.gtceu.api.events;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.function.UnaryOperator;

public class RegisterSpoilablesEvent extends Event implements IModBusEvent {

    public void add(Item item, UnaryOperator<SpoilableItemBehavior.Builder> builderUnaryOperator) {
        SpoilUtils.SPOILABLES.put(item, builderUnaryOperator.apply(SpoilableItemBehavior.builder()).build());
    }
}
