package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.KubeEvent;

import java.util.function.Consumer;

public class ModifyMachineEventJS implements KubeEvent {

    private final ContentModificationEvent.Machine event;

    public ModifyMachineEventJS(ContentModificationEvent.Machine event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public MachineBuilder<?, ?, ?> getBuilder() {
        return this.event.getBuilder();
    }

    public void afterCreation(Consumer<? extends MetaMachine> creationCallback) {
        this.event.afterCreation(creationCallback);
    }
}
