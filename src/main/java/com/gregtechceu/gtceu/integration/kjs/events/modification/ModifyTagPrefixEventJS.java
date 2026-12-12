package com.gregtechceu.gtceu.integration.kjs.events.modification;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.events.ContentModificationEvent;

import net.minecraft.resources.ResourceLocation;

import dev.latvian.mods.kubejs.event.EventJS;

public class ModifyTagPrefixEventJS extends EventJS {

    private final ContentModificationEvent.TagPrefix event;

    public ModifyTagPrefixEventJS(ContentModificationEvent.TagPrefix event) {
        this.event = event;
    }

    public ResourceLocation getId() {
        return this.event.getId();
    }

    public TagPrefix getTagPrefix() {
        return this.event.getTagPrefix();
    }
}
