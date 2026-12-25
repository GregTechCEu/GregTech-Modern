package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.component.*;
import com.gregtechceu.gtceu.common.data.GTDataMaps;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * This class is a basic implementation of the {@link ISpoilableItem} capability,
 * and uses spoilage behaviour from the spoilage data map.
 *
 * @see SpoilableItemBehavior
 */
public class SpoilableItemStack implements ISpoilableItem, IAddInformation {

    @Getter
    private final ItemStack stack;
    @Getter
    private final SpoilableItemBehavior spoilableBehavior;

    public SpoilableItemStack(ItemStack stack) {
        this.stack = stack;
        this.spoilableBehavior = Objects.requireNonNull(stack.getItemHolder().getData(GTDataMaps.SPOILABLE_BEHAVIOR),
                "Item passed to SpoilableItemStack has no spoilable behaviour.");
    }

    public long getCreationTick() {
        return this.stack.getOrDefault(GTDataComponents.SPOILABLE_CREATION_TIME, Long.MAX_VALUE);
    }

    public void setCreationTick(long creationTick) {
        this.stack.set(GTDataComponents.SPOILABLE_CREATION_TIME, creationTick);
    }

    public boolean isFrozen() {
        return this.stack.has(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);
    }

    public long getFrozenRemainingTicks() {
        return this.stack.getOrDefault(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME, Long.MAX_VALUE);
    }

    public void setFrozenRemainingTicks(long ticks) {
        this.stack.set(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME, ticks);
    }

    /**
     * Checks if this item should've already spoiled, and calls
     * {@link ISpoilableItem#getSpoilResult(SpoilContext, long, boolean)}
     * and replaces this item with its return value if so.<br>
     * <br>
     * If {@code createTag = true} and the spoilage tag did not exist, creates
     * the tag and sets the creation tick to this tick.<br>
     * If {@code createTag = false} and the spoilage tag isn't present, does nothing.
     *
     * @param startSpoiling Whether to create a spoilage tag if it wasn't present.
     *                      Usually {@code true} for stacks that are present in-world,
     *                      and {@code false} for stacks in recipe viewers, icons, quests, etc.
     *
     * @implNote This method is injected into all of {@link ItemStack}'s getters to
     *           be called with an empty {@link SpoilContext} and {@code createTag = false}.
     */
    public void updateFreshness(SpoilContext spoilContext, boolean startSpoiling) {
        if (isFrozen()) return;
        if (!startSpoiling && !this.stack.has(GTDataComponents.SPOILABLE_CREATION_TIME)) return;

        Level level = spoilContext.level() != null ? spoilContext.level() : SpoilContext.getDefaultLevel();
        if (level == null) return;

        if (startSpoiling && !this.stack.has(GTDataComponents.SPOILABLE_CREATION_TIME)) {
            setCreationTick(level.getGameTime());
        }
        if (!this.shouldSpoil()) return;

        long timeDifference = level.getGameTime() - this.getCreationTick() - this.getSpoilTicks();
        if (timeDifference < 0L) return;

        ItemStack newStack = this.getSpoilResult(spoilContext, timeDifference, GTCEu.isClientThread());
        spoilContext.setResultStack(newStack);

        ISpoilableItem newSpoilable = GTCapabilityHelper.getSpoilable(newStack);
        if (newSpoilable != null) {
            newSpoilable.setCreationTick(level.getGameTime() - timeDifference);
            try {
                newSpoilable.updateFreshness(spoilContext, false);
            } catch (StackOverflowError ignored) {
                // if items spoil in a giant chain or a loop
            }
        }
    }

    @Override
    public long getTicksUntilSpoiled() {
        if (this.isFrozen()) return getFrozenRemainingTicks();

        Level level = SpoilContext.getDefaultLevel();
        if (level == null) {
            return this.getSpoilTicks();
        }
        return this.getSpoilTicks() - level.getGameTime() + this.getCreationTick();
    }

    @Override
    public void setTicksUntilSpoiled(long value) {
        Level level = SpoilContext.getDefaultLevel();
        if (level != null) {
            setCreationTick(level.getGameTime() - this.getSpoilTicks() + value);
        }
    }

    private void setFreezeSpoiling(boolean freeze) {
        if (freeze == this.isFrozen()) return;
        Level level = SpoilContext.getDefaultLevel();

        if (!this.stack.has(GTDataComponents.SPOILABLE_CREATION_TIME) && level != null) {
            setCreationTick(level.getGameTime() - getSpoilTicks());
        }

        if (freeze) {
            setFrozenRemainingTicks(getTicksUntilSpoiled());
            this.stack.remove(GTDataComponents.SPOILABLE_CREATION_TIME);
        } else {
            setTicksUntilSpoiled(getFrozenRemainingTicks());
            this.stack.remove(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);
        }
    }

    @Override
    public void freezeSpoiling() {
        setFreezeSpoiling(true);
    }

    @Override
    public void unfreezeSpoiling() {
        setFreezeSpoiling(false);
    }

    @Override
    public boolean shouldSpoil() {
        return true;
    }

    @Override
    public long getSpoilTicks() {
        return spoilableBehavior.durationProvider().getTicks(this.stack, this.spoilableBehavior);
    }

    @Override
    public ItemStack getSpoilResult(SpoilContext spoilContext, long ticksOverdue, boolean simulate) {
        ItemStack currentResult = ItemStack.EMPTY;
        for (var resultProvider : spoilableBehavior.resultProviders()) {
            ItemStack newStack = resultProvider.getSpoilResult(stack, currentResult, spoilableBehavior,
                    spoilContext, ticksOverdue, simulate);
            if (newStack != null) currentResult = newStack;
        }
        return currentResult;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        long time;
        if (stack.has(GTDataComponents.SPOILABLE_CREATION_TIME)) {
            time = this.getTicksUntilSpoiled();
        } else {
            time = this.getSpoilTicks();
        }

        MutableComponent timeTooltip;

        if (time <= 0) {
            timeTooltip = Component.translatable("tooltip.gtceu.spoilage.spoil_imminent").withStyle(ChatFormatting.DARK_GREEN);
        } else {
            timeTooltip = Component.literal(FormattingUtil.formatTime(time)).withStyle(ChatFormatting.DARK_AQUA);
        }
        tooltipComponents.add(Component.translatable("tooltip.gtceu.spoilage.spoil_time_remaining", timeTooltip)
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.add(Component.translatable("tooltip.gtceu.spoilage.spoils_into").withStyle(ChatFormatting.GOLD));
        for (var resultProvider : spoilableBehavior.resultProviders()) {
            Component tooltip = resultProvider.getTooltip(this.stack, this.spoilableBehavior);
            if (tooltip != null) tooltipComponents.add(CommonComponents.space().append(" ").append(tooltip));
        }

        if (isAdvanced.isAdvanced()) {
            tooltipComponents.add(Component.translatable("tooltip.gtceu.spoilage.spoil_time_total",
                    Component.literal(FormattingUtil.formatTime(getSpoilTicks()))
                            .withStyle(ChatFormatting.GREEN)));
            if (getCreationTick() != Long.MAX_VALUE) {
                tooltipComponents.add(Component.translatable("tooltip.gtceu.spoilage.creation_tick", getCreationTick()));
            }
        }
    }
}
