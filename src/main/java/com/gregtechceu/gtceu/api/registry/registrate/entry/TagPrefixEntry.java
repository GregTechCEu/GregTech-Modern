package com.gregtechceu.gtceu.api.registry.registrate.entry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import dev.latvian.mods.rhino.util.HideFromJS;

@SuppressWarnings("unused")
public class TagPrefixEntry extends RegistryEntry<TagPrefix, TagPrefix> {

    public final String name;

    public TagPrefixEntry(AbstractRegistrate<?> owner, DeferredHolder<TagPrefix, TagPrefix> key) {
        super(owner, key);
        name = key.getKey().location().getPath();
    }

    public boolean isIgnored(Material material) {
        return value().isIgnored(material);
    }

    @HideFromJS
    public void setIgnored(Material material, Item... items) {
        value().setIgnored(material, items);
    }

    @HideFromJS
    public void setIgnored(Holder<Material> material, Item... items) {
        value().setIgnored(material, items);
    }

    @SafeVarargs
    @HideFromJS
    public final void setIgnored(Material material, Holder<Item>... items) {
        value().setIgnored(material, items);
    }

    @SafeVarargs
    public final void setIgnored(Holder<Material> material, Holder<Item>... items) {
        value().setIgnored(material, items);
    }

    @HideFromJS
    public void setIgnoredBlock(Material material, Block... blocks) {
        value().setIgnoredBlock(material, blocks);
    }

    @HideFromJS
    public void setIgnoredBlock(Holder<Material> material, Block... blocks) {
        value().setIgnoredBlock(material, blocks);
    }

    @SafeVarargs
    public final void setIgnoredBlock(Holder<Material> material, Holder<Block>... blocks) {
        value().setIgnoredBlock(material, blocks);
    }

    @HideFromJS
    public void setIgnored(Material material) {
        value().setIgnored(material);
    }

    public void setIgnored(Holder<Material> material) {
        value().setIgnored(material);
    }

    public void addSecondaryMaterial(MaterialStack secondaryMaterial) {
        value().addSecondaryMaterial(secondaryMaterial);
    }

    @HideFromJS
    public void modifyMaterialAmount(Material material, float amount) {
        value().modifyMaterialAmount(material, amount);
    }

    public void modifyMaterialAmount(Holder<Material> material, float amount) {
        value().modifyMaterialAmount(material.value(), amount);
    }

    public long materialAmount() {
        return value().materialAmount();
    }

    public long getMaterialAmount(Material material) {
        return value().getMaterialAmount(material);
    }

    public boolean doGenerateItem(Material material) {
        return value().doGenerateItem(material);
    }
}
