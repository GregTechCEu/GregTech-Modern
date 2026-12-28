package com.gregtechceu.gtceu.api.registry.registrate.builder.datapack;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateTagsProvider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class DatapackObjectBuilder<T, S extends DatapackObjectBuilder<T, S>> {

    protected final AbstractRegistrate<?> owner;
    protected final ResourceKey<T> key;

    protected final ProviderType<? extends RegistrateTagsProvider<T>> tagProviderType;
    protected final List<TagKey<T>> tags = new ArrayList<>();
    private boolean addedTagsToProvider = false;

    public DatapackObjectBuilder(AbstractRegistrate<?> owner, ResourceKey<T> key,
                                 ProviderType<? extends RegistrateTagsProvider<T>> tagProviderType) {
        this.owner = owner;
        this.key = key;
        this.tagProviderType = tagProviderType;
    }

    @SuppressWarnings("unchecked")
    protected S self() {
        return (S) this;
    }

    @SafeVarargs
    public final S tag(TagKey<T>... tags) {
        if (!addedTagsToProvider) {
            owner.addDataGenerator(this.tagProviderType, (prov) -> this.tags.stream()
                    .map(prov::addTag)
                    .forEach(b -> b.add(asTag())));
            addedTagsToProvider = true;
        }
        this.tags.addAll(Arrays.asList(tags));
        return self();
    }

    @SafeVarargs
    public final S removeTag(TagKey<T>... tags) {
        this.tags.removeAll(Arrays.asList(tags));
        return self();
    }

    private TagEntry asTag() {
        return TagEntry.element(this.key.location());
    }

    protected abstract T build();

    public T register(BootstrapContext<T> ctx) {
        T type = build();
        ctx.register(key, type);
        return type;
    }
}
