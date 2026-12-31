package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.common.block.FluidPipeBlock;
import com.gregtechceu.gtceu.common.blockentity.FluidPipeBlockEntity;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.utils.BreadthFirstBlockSearch;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

import java.util.*;

public class InsulationWrapperBehaviour implements IInteractionItem {

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        var pos = context.getClickedPos();

        if (player == null || !player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(level.getBlockState(pos).getBlock() instanceof FluidPipeBlock)) {
            player.displayClientMessage(
                    Component.translatable("item.gtceu.insulation_wrapper.message.invalid_pipe").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        if (!(level.getBlockEntity(pos) instanceof FluidPipeBlockEntity first)) {
            player.displayClientMessage(
                    Component.translatable("item.gtceu.insulation_wrapper.message.invalid_pipe").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        // count available wrappers in inventory
        int available = player.isCreative() ? Integer.MAX_VALUE : player.getInventory().clearOrCountMatchingItems(
                itemStack -> itemStack.is(GTItems.INSULATION_WRAPPER.get()),
                0, player.inventoryMenu.getCraftSlots());

        if (!player.isCreative() && available == 0) {
            return InteractionResult.FAIL;
        }

        // get all pipes in the net with amount of available wrappers as the limit, functions similarly to spray cans
        Set<FluidPipeBlockEntity> toInsulate = BreadthFirstBlockSearch.conditionalBlockEntitySearch(FluidPipeBlockEntity.class, first,
                (parent, child, dir) -> !child.isInsulated() &&
                        (parent == null || (parent.isConnected(dir) && child.isConnected(dir.getOpposite()))),
                available, Integer.MAX_VALUE);

        if (toInsulate.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("item.gtceu.insulation_wrapper.message.already_insulated").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.FAIL;
        }

        // the returned set is ordered and its size should be limited to the first `available` entries
        // still, better safe than sorry
        int needed = Math.min(available, toInsulate.size());

        // insulate all pipes
        Iterator<FluidPipeBlockEntity> pipes = toInsulate.iterator();
        for (int i = 0; i < needed && pipes.hasNext(); i++) {
            FluidPipeBlockEntity pipe = pipes.next();
            // check again just in case
            if (!pipe.isInsulated()) {
                pipe.setInsulated(true);
            }
        }

        // clear needed amount from inventory
        if (!player.isCreative()) {
            player.getInventory().clearOrCountMatchingItems(
                    itemStack -> itemStack.is(GTItems.INSULATION_WRAPPER.get()),
                    needed, player.inventoryMenu.getCraftSlots());
        }

        player.displayClientMessage(
                Component.translatable("item.gtceu.insulation_wrapper.message.success",
                        Component.literal(FormattingUtil.formatNumbers(needed)).withStyle(ChatFormatting.AQUA))
                        .withStyle(ChatFormatting.GREEN),
                true);
        return InteractionResult.CONSUME;
    }
}
