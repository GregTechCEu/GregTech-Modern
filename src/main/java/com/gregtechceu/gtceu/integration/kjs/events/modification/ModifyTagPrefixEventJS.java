package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.registry.registrate.builder.TagPrefixBuilder;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.KubeEvent;

public class ModifyTagPrefixEventJS implements KubeEvent {

    private final ContentModificationEvent.TagPrefix event;

    public ModifyTagPrefixEventJS(ContentModificationEvent.TagPrefix event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public TagPrefixBuilder getBuilder() {
        return this.event.getBuilder();
    }
}
