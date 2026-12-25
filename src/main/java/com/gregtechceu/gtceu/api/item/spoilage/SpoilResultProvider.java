package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * A spoil result provider adds a specific behavior to an item to be performed when it spoils.<br>
 * Custom spoil result providers should be immutable classes.
 */
public abstract class SpoilResultProvider {

    // spotless:off
    public static final Codec<SpoilResultProvider> DISPATCH_CODEC = GTRegistries.SPOIL_RESULT_PROVIDER_TYPES.byNameCodec()
            .dispatchStable(SpoilResultProvider::codec, Function.identity());
    // spotless:on

    /**
     * The number of times this spoil action should be performed.
     */
    @Getter
    protected final int count;

    public SpoilResultProvider(int count) {
        this.count = count;
    }

    public abstract MapCodec<? extends SpoilResultProvider> codec();

    /**
     * Returns a component describing the behaviour of this spoil result provider.
     * 
     * @param stack    The ItemStack to get the tooltip for.
     * @param behavior The spoilage behaviour for this item.
     * @return The tooltip to add.
     */
    public abstract @Nullable Component getTooltip(ItemStack stack, SpoilableItemBehavior behavior);

    /**
     * Returns the new item created when the item spoils.
     * 
     * @param originalStack The item which has spoiled.
     * @param currentResult The current spoilage result, based on any previously run SpoilResultProviders.
     * @param behavior      The spoilage behaviour for this item.
     * @param spoilContext  The current spoilage context.
     * @param ticksOverdue  The number of ticks since this item should have spoiled.
     * @param simulate      If item spoilage is only being simulated.
     *                      Side effects (e.g. spawning an entity) should only be performed when not simulating.
     * @return The new spoilage result, or null if this spoil result provider only produces side effects.
     *         Will override the current spoilage result if not null.
     */
    public abstract @Nullable ItemStack getSpoilResult(ItemStack originalStack, ItemStack currentResult, SpoilableItemBehavior behavior,
                                                       SpoilContext spoilContext, long ticksOverdue, boolean simulate);
}
