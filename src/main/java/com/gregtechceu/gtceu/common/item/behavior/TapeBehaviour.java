package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.storage.CrateMachine;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;

public class TapeBehaviour implements IInteractionItem {

    public TapeBehaviour() {}

    @Override
    public boolean sneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        if (MetaMachine.getMachine(context.getLevel(), context.getClickedPos()) instanceof CrateMachine crate) {
            return crate.onUseWithItem(new ExtendedUseOnContext(
                    context.getPlayer(),
                    context.getHand(),
                    context.getHitResult()));
        }
        return InteractionResult.PASS;
    }
}
