package com.gregtechceu.gtceu.api.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.common.item.behavior.CoverPlaceBehavior;
import com.gregtechceu.gtceu.utils.GTUtil;
import lombok.Getter;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Item handler that wraps the cover slots of a coverable BE.
 */
public class CoverInventoryItemHandler implements IItemHandlerModifiable {

    @Getter
    private final ICoverable coverable;

    // The player interacting with these covers, should only be set if this handler is being used in a GUI.
    private final @Nullable Player player;

    public CoverInventoryItemHandler(ICoverable coverable, @Nullable Player player) {
        this.coverable = coverable;
        this.player = player;
    }

    public CoverInventoryItemHandler(ICoverable coverable) {
        this(coverable, null);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public int getSlots() {
        return GTUtil.DIRECTIONS.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        CoverBehavior cover = coverable.getCoverAtSide(GTUtil.DIRECTIONS[slot]);
        if (cover == null) return ItemStack.EMPTY;
        return cover.getAttachItem();
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            coverable.removeCover(false, GTUtil.DIRECTIONS[slot], player);
            return;
        }

        if (!isItemValid(slot, stack)) return;

        CoverDefinition definition = getCoverToPlace(stack);
        ServerPlayer sPlayer = player instanceof ServerPlayer s ? s : null;
        if (definition == null) return;

        coverable.placeCoverOnSide(GTUtil.DIRECTIONS[slot], stack.copyWithCount(1), definition, false, true, sPlayer);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        Direction direction = GTUtil.DIRECTIONS[slot];

        if (!isItemValid(slot, stack) || coverable.hasCover(direction)) return stack;

        CoverDefinition definition = getCoverToPlace(stack);
        ServerPlayer sPlayer = player instanceof ServerPlayer s ? s : null;
        if (definition == null) return stack;

        coverable.placeCoverOnSide(GTUtil.DIRECTIONS[slot], stack.copyWithCount(1), definition, false, true, sPlayer);

        if (stack.getCount() > 1) return stack.copyWithCount(stack.getCount() - 1);
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        Direction direction = GTUtil.DIRECTIONS[slot];

        CoverBehavior cover = coverable.getCoverAtSide(direction);
        if (cover == null) return ItemStack.EMPTY;
        ItemStack result = cover.getAttachItem();

        if (simulate) return result;
        coverable.removeCover(false, direction, player);


        return result;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (!(stack.getItem() instanceof ComponentItem item)) return false;

        CoverPlaceBehavior coverPlaceBehavior = null;

        for (var component : item.getComponents()) {
            if (component instanceof CoverPlaceBehavior c) {
                coverPlaceBehavior = c;
                break;
            }
        }

        if (coverPlaceBehavior == null) return false;
        var cover = coverPlaceBehavior.coverDefinition();
        if (!coverable.canPlaceCoverOnSide(cover, GTUtil.DIRECTIONS[slot])) return false;

        CoverBehavior coverBehavior = cover.createCoverBehavior(coverable, GTUtil.DIRECTIONS[slot]);
        return coverBehavior.canAttach();
    }

    private @Nullable CoverDefinition getCoverToPlace(ItemStack stack) {
        if (!(stack.getItem() instanceof ComponentItem item)) return null;
        for (var component : item.getComponents()) {
            if (component instanceof CoverPlaceBehavior c) {
                return c.coverDefinition();
            }
        }

        return null;
    }
}
