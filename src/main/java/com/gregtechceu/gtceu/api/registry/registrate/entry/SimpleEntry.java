package com.gregtechceu.gtceu.api.registry.registrate.entry;

import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;

public class SimpleEntry<T> extends RegistryEntry<T, T> {

    public SimpleEntry(AbstractRegistrate<?> owner, DeferredHolder<T, T> key) {
        super(owner, key);
    }
}
