package com.gregtechceu.gtceu.integration.kjs.builders.material;

import com.gregtechceu.gtceu.api.block.MaterialBlock;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.DeferredMaterialStack;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.tag.TagType;
import com.gregtechceu.gtceu.api.item.MaterialBlockItem;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.registry.registrate.BuilderBase;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.google.common.collect.Table;
import dev.latvian.mods.kubejs.client.LangEventJS;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.*;

@SuppressWarnings({ "unused", "UnusedReturnValue" })
@Accessors(fluent = true)
public class TagPrefixBuilderJS extends BuilderBase<TagPrefix> {

    private final List<DeferredMaterialStack> secondaryMaterials = new ArrayList<>();
    private final Map<Material, List<ItemLike>> setIgnored = new Object2ObjectOpenHashMap<>();

    @Getter
    @Setter
    private String idPattern;

    @Setter
    @Getter
    public @Nullable String langValue;

    @Getter
    @Setter
    private long materialAmount = -1;

    @Setter
    @Getter
    private boolean unificationEnabled;
    @Setter
    @Getter
    private boolean generateRecycling = false;
    @Setter
    private boolean generateItem;
    @Getter
    @Setter
    private TagPrefix.ItemConstructor itemConstructor = TagPrefixItem::new;
    @Setter
    private boolean generateBlock;
    @Getter
    @Setter
    private TagPrefix.BlockConstructor blockConstructor = MaterialBlock::createAndAddModel;
    @Getter
    @Setter
    private TagPrefix.BlockItemConstructor blockItemConstructor = MaterialBlockItem::new;
    @Getter
    private TagPrefix.BlockProperties blockProperties = new TagPrefix.BlockProperties(() -> RenderType::translucent,
            UnaryOperator.identity());

    @Getter
    @Setter
    private @Nullable Predicate<Material> generationCondition;

    @Nullable
    @Getter
    @Setter
    protected MaterialIconType materialIconType;

    @Setter
    private @Nullable Supplier<Table<TagPrefix, Material, ? extends Supplier<? extends ItemLike>>> itemTable = null;

    @Nullable
    @Getter
    @Setter
    private BiConsumer<Material, List<Component>> tooltip;

    @Getter
    @Setter
    private int maxStackSize = Item.MAX_STACK_SIZE;

    @Getter
    protected final Set<TagKey<Block>> miningToolTag = new HashSet<>();
    protected final List<TagType> tags = new ArrayList<>();

    public TagPrefixBuilderJS(ResourceLocation id) {
        super(id);
        this.idPattern = "%s_" + id.getPath();
    }

    public TagPrefixBuilderJS enableRecycling() {
        this.generateRecycling = true;
        return this;
    }

    public TagPrefixBuilderJS defaultTagPath(String path) {
        return this.defaultTagPath(path, false);
    }

    public TagPrefixBuilderJS defaultTagPath(String path, boolean isVanilla) {
        this.tags.add(TagType.withDefaultFormatter(path, isVanilla));
        return this;
    }

    public TagPrefixBuilderJS prefixTagPath(String path) {
        this.tags.add(TagType.withPrefixFormatter(path));
        return this;
    }

    public TagPrefixBuilderJS prefixOnlyTagPath(String path) {
        this.tags.add(TagType.withPrefixOnlyFormatter(path));
        return this;
    }

    public TagPrefixBuilderJS unformattedTagPath(String path) {
        return unformattedTagPath(path, false);
    }

    public TagPrefixBuilderJS unformattedTagPath(String path, boolean isVanilla) {
        this.tags.add(TagType.withNoFormatter(path, isVanilla));
        return this;
    }

    public TagPrefixBuilderJS customTagPath(String path, BiFunction<TagPrefix, Material, TagKey<Item>> formatter) {
        this.tags.add(TagType.withCustomFormatter(path, formatter));
        return this;
    }

    public TagPrefixBuilderJS customTagPredicate(String path, boolean isVanilla,
                                                 Predicate<Material> materialPredicate) {
        this.tags.add(TagType.withCustomFilter(path, isVanilla, materialPredicate));
        return this;
    }

    public TagPrefixBuilderJS miningToolTag(ResourceLocation tag) {
        this.miningToolTag.add(TagKey.create(Registries.BLOCK, tag));
        return this;
    }

    public TagPrefixBuilderJS blockProperties(TagPrefix.BlockProperties blockProperties) {
        Objects.requireNonNull(blockProperties.renderType(),
                "Could not set blockProperties with null renderType in TagPrefix " + id);
        Objects.requireNonNull(blockProperties.properties(),
                "Could not set blockProperties with null properties in TagPrefix " + id);
        this.blockProperties = blockProperties;
        return this;
    }

    public TagPrefixBuilderJS blockProperties(Supplier<Supplier<RenderType>> renderType,
                                              UnaryOperator<BlockBehaviour.Properties> properties) {
        return this.blockProperties(new TagPrefix.BlockProperties(renderType, properties));
    }

    public TagPrefixBuilderJS addSecondaryMaterial(DeferredMaterialStack secondaryMaterial) {
        secondaryMaterials.add(secondaryMaterial);
        return this;
    }

    public TagPrefixBuilderJS setIgnored(Material material, ItemLike... items) {
        setIgnored.computeIfAbsent(material, $ -> new ObjectArrayList<>()).addAll(Arrays.stream(items).toList());
        return this;
    }

    public TagPrefix create(ResourceLocation id) {
        return new TagPrefix(id)
                .idPattern(idPattern)
                .materialAmount(materialAmount)
                .unificationEnabled(unificationEnabled)
                .generateRecycling(generateRecycling)
                .generateItem(generateItem)
                .itemConstructor(itemConstructor)
                .generateBlock(generateBlock)
                .blockConstructor(blockConstructor)
                .blockItemConstructor(blockItemConstructor)
                .blockProperties(blockProperties)
                .generationCondition(generationCondition)
                .materialIconType(materialIconType)
                .customLookupTable(itemTable)
                .tooltip(tooltip)
                .maxStackSize(maxStackSize);
    }

    @Override
    public void generateLang(LangEventJS lang) {
        if (langValue != null) lang.add(id.toLanguageKey("tag_prefix"), langValue);
    }

    @Override
    public TagPrefix register() {
        TagPrefix newPrefix = create(id);

        newPrefix.setTags(tags);
        newPrefix.miningToolTag().addAll(miningToolTag);
        for (var material : secondaryMaterials) {
            newPrefix.addSecondaryMaterial(material.toMatStack());
        }
        for (var entry : setIgnored.entrySet()) {
            entry.getValue().forEach(v -> newPrefix.setIgnored(entry.getKey(), v));
        }

        return value = newPrefix;
    }
}
