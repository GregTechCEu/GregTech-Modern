package com.gregtechceu.gtceu.common.item.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilContext;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilResultProvider;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemBehavior;
import com.gregtechceu.gtceu.common.data.loot.GTLootContextParamSets;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * A spoil result that simply converts each item in the spoiled stack to a different item.
 * The spoil result stack's count will multiply the amount of spoilage produced by that factor.
 * A loot item function can also be provided to modify the produced item stack.
 */
public record ItemSpoilResult(ItemStack item, Optional<Holder<LootItemFunction>> modifier) implements SpoilResultProvider {

    // spotless:off
    public static final MapCodec<ItemSpoilResult> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(ItemSpoilResult::item),
            LootItemFunctions.CODEC.optionalFieldOf("modifier").forGetter(ItemSpoilResult::modifier)
    ).apply(instance, ItemSpoilResult::new));
    // spotless:on

    public ItemSpoilResult(ItemStack item, @Nullable Holder<LootItemFunction> modifier) {
        this(item, Optional.ofNullable(modifier));
    }

    public ItemSpoilResult(ItemStack item, LootItemFunction modifier) {
        this(item, Holder.direct(modifier));
    }

    public ItemSpoilResult(ItemStack item) {
        this(item, (Holder<LootItemFunction>) null);
    }

    @Override
    public MapCodec<? extends SpoilResultProvider> codec() {
        return CODEC;
    }

    private ItemStack applyModifier(ItemStack stack, SpoilContext context) {
        if (modifier.isEmpty()) return stack;
        if (context.pos() == null || !(context.level() instanceof ServerLevel serverLevel)) return stack;

        LootItemFunction modifierFunc = modifier.get().value();

        Entity entity = context.entity();
        Vec3 pos = entity != null ? entity.position() : context.pos().getCenter();
        BlockState blockState = entity == null ? serverLevel.getBlockState(context.pos()) : null;
        BlockEntity blockEntity = entity == null ? serverLevel.getBlockEntity(context.pos()) : null;
        LootParams lootParams = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, pos)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, entity)
                .withOptionalParameter(LootContextParams.BLOCK_STATE, blockState)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                .create(GTLootContextParamSets.SPOILAGE);

        LootContext lootContext = new LootContext.Builder(lootParams).create(Optional.empty());
        lootContext.pushVisitedElement(LootContext.createVisitedEntry(modifierFunc));
        ItemStack itemstack = modifierFunc.apply(stack, lootContext);
        itemstack.limitSize(itemstack.getMaxStackSize());
        return itemstack;
    }

    @Override
    public Component getTooltip(ItemStack stack, SpoilableItemBehavior behavior) {
        ItemStack result = item.copyWithCount(item.getCount() * stack.getCount());
        if (result.isEmpty()) {
            return Component.empty();
        } else if (result.getCount() == 1) {
            return result.getHoverName();
        }
        return Component.literal(result.getCount() + "x ").withStyle(ChatFormatting.GRAY).append(result.getHoverName());
    }

    @Override
    public ItemStack getSpoilResult(ItemStack originalStack, ItemStack currentResult, SpoilableItemBehavior behavior,
                                    SpoilContext spoilContext, long ticksOverdue, boolean simulate) {
        ItemStack result = item.copyWithCount(item.getCount() * originalStack.getCount());

        return applyModifier(result, spoilContext);
    }
}
