package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.filter.Filter;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.cover.data.TransferMode;
import com.gregtechceu.gtceu.common.mui.GTMuiCoverUtil;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.TotalTransferAmountLimiter;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import lombok.Getter;
import lombok.Setter;

import java.util.Iterator;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class RobotArmCover extends ConveyorCover {

    @Setter
    @SaveField
    @Getter
    protected TransferMode transferMode;
    @Setter
    @SaveField
    @Getter
    protected int globalTransferLimit;
    protected int itemsTransferBuffered;

    public RobotArmCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide, int tier,
                         int maxTransferRate) {
        super(definition, coverHolder, attachedSide, tier, maxTransferRate);
        setTransferMode(TransferMode.TRANSFER_ANY);
    }

    public RobotArmCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide, int tier) {
        this(definition, coverHolder, attachedSide, tier, CONVEYOR_SCALING.applyAsInt(tier));
    }

    @Override
    protected int doTransferItems(IItemHandler itemHandler, IItemHandler myItemHandler, int maxTransferAmount) {
        return switch (transferMode) {
            case TRANSFER_ANY -> moveInventoryItems(itemHandler, myItemHandler, maxTransferAmount);
            case TRANSFER_EXACT, TRANSFER_MULTIPLE -> doTransferExact(itemHandler, myItemHandler, maxTransferAmount);
            case KEEP_EXACT -> doKeepExact(itemHandler, myItemHandler, maxTransferAmount);
            case KEEP_MULTIPLE -> doKeepMultiple(itemHandler, myItemHandler, maxTransferAmount);
        };
    }

    protected int doTransferExact(IItemHandler sourceInventory, IItemHandler targetInventory, int maxTransferAmount) {
        Map<ItemStack, TypeItemInfo> sourceItemAmount = countInventoryItemsByType(sourceInventory);

        Iterator<ItemStack> iterator = sourceItemAmount.keySet().iterator();
        while (iterator.hasNext()) {
            TypeItemInfo sourceInfo = sourceItemAmount.get(iterator.next());
            int itemAmount = sourceInfo.totalCount;
            int itemToMoveAmount = getFilteredItemAmount(sourceInfo.itemStack);

            if (itemAmount >= itemToMoveAmount) {
                if (transferMode == TransferMode.TRANSFER_MULTIPLE) {
                    sourceInfo.totalCount = itemAmount - (itemAmount % itemToMoveAmount);
                } else {
                    sourceInfo.totalCount = itemToMoveAmount;
                }
            } else {
                iterator.remove();
            }
        }

        int itemsLeftToTransfer = maxTransferAmount;
        for (TypeItemInfo itemInfo : sourceItemAmount.values()) {
            if (itemsLeftToTransfer <= 0) break;

            int batchSize = itemInfo.totalCount;
            if (batchSize <= 0) continue;

            // can't afford a full batch yet, bank the leftover budget and stop
            if (itemsLeftToTransfer + itemsTransferBuffered < batchSize) {
                itemsTransferBuffered += itemsLeftToTransfer;
                itemsLeftToTransfer = 0;
                break;
            }

            // all-or-nothing move; if the target can't take the full batch, keep the buffer and try the next type
            if (!moveInventoryItemsExact(sourceInventory, targetInventory, itemInfo)) {
                continue;
            }

            itemsLeftToTransfer -= (batchSize - itemsTransferBuffered);
            itemsTransferBuffered = 0;
        }
        return maxTransferAmount - itemsLeftToTransfer;
    }

    protected int doKeepExact(IItemHandler sourceInventory, IItemHandler targetInventory, int maxTransferAmount) {
        return GTTransferUtils.stockInventoryItems(sourceInventory, targetInventory, maxTransferAmount, this::getFilteredItemAmount);
    }

    protected int doKeepMultiple(IItemHandler sourceInventory, IItemHandler targetInventory, int maxTransferAmount) {
        Map<ItemStack, GTTransferUtils.GroupItemInfo> targetItemAmounts = GTTransferUtils.countInventoryItemsByMatchSlot(targetInventory,
                stack -> true);
        Map<ItemStack, GTTransferUtils.GroupItemInfo> sourceItemAmounts = GTTransferUtils.countInventoryItemsByMatchSlot(sourceInventory,
                stack -> true);

        Iterator<ItemStack> iterator = sourceItemAmounts.keySet().iterator();
        while (iterator.hasNext()) {
            ItemStack filteredItem = iterator.next();
            GTTransferUtils.GroupItemInfo sourceInfo = sourceItemAmounts.get(filteredItem);
            int sourceAmount = sourceInfo.totalCount;
            int itemToKeepAmount = getFilteredItemAmount(sourceInfo.itemStack);

            int itemAmount = 0;
            if (targetItemAmounts.containsKey(filteredItem)) {
                GTTransferUtils.GroupItemInfo destItemInfo = targetItemAmounts.get(filteredItem);
                itemAmount = destItemInfo.totalCount;
            }
            int maxMultiple = ((sourceAmount + itemAmount) / itemToKeepAmount) * itemToKeepAmount;
            if (itemAmount < maxMultiple) {
                sourceInfo.totalCount = maxMultiple - itemAmount;
            } else if (itemAmount < itemToKeepAmount) {
                sourceInfo.totalCount = 0;
            } else {
                iterator.remove();
            }
        }

        TotalTransferAmountLimiter limiter = new TotalTransferAmountLimiter(maxTransferAmount);
        GTTransferUtils.moveInventoryItemGroups(sourceInventory, targetInventory, sourceItemAmounts, limiter, stack -> true);
        return maxTransferAmount - limiter.getTotalRemainingTransferAmount();
    }

    private int getFilteredItemAmount(ItemStack itemStack) {
        if (!filterHandler.isFilterPresent())
            return globalTransferLimit;

        Filter<ItemStack> filter = filterHandler.getFilter();
        if (!filter.test(itemStack))
            return 0;
        return filter.supportsAmounts() ? filter.testAmount(itemStack) : globalTransferLimit;
    }

    public int getBuffer() {
        return itemsTransferBuffered;
    }

    public void buffer(int amount) {
        itemsTransferBuffered += amount;
    }

    public void clearBuffer() {
        itemsTransferBuffered = 0;
    }

    //////////////////////////////////////
    // *********** GUI ***********//

    @Override
    public ModularPanel<?> buildUI(SidedPosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return super.buildUI(data, syncManager, settings)
                .height(192 + 18 + 20)
                .width(176 + 20);
    }

    @Override
    public void createCoverUIRows(Flow column, SidedPosGuiData data, PanelSyncManager syncManager,
                                  UISettings settings) {
        super.createCoverUIRows(column, data, syncManager, settings);

        var transferMode = new EnumSyncValue<>(TransferMode.class, this::getTransferMode, this::setTransferMode)
                .allowC2S();
        var transferSize = new IntSyncValue(this::getGlobalTransferLimit, this::setGlobalTransferLimit).allowC2S();

        syncManager.syncValue("transferMode", transferMode);
        syncManager.syncValue("transferSize", transferSize);

        GTMuiCoverUtil.addTransferModeRow(column, transferMode);

        ParentWidget<?> transferAmountInput = GTMuiWidgets
                .createIntInputWithButtons(transferSize, () -> 1, () -> getTransferMode().maxStackSize)
                .setEnabledIf($ -> shouldShowStackSize());
        transferAmountInput.visitChildren(w -> {
            if (!(w instanceof TextFieldWidget textFieldWidget)) return true;
            textFieldWidget.tooltipAutoUpdate(true).tooltipDynamic(r -> {
                if (transferMode.getValue() == TransferMode.TRANSFER_EXACT) {
                    r.addLine(Component.translatable("gui.gtceu.cover.robot_arm.transfer_exact_input").withStyle(ChatFormatting.GRAY));
                }
                if (transferMode.getValue() == TransferMode.KEEP_EXACT) {
                    r.addLine(Component.translatable("gui.gtceu.cover.robot_arm.keep_exact_input").withStyle(ChatFormatting.GRAY));
                }
            });
            return true;
        });

        column.child(transferAmountInput);
    }

    private boolean shouldShowStackSize() {
        if (this.transferMode == TransferMode.TRANSFER_ANY)
            return false;

        if (!this.filterHandler.isFilterPresent())
            return true;

        return !this.filterHandler.getFilter().supportsAmounts();
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        super.copyConfig(tag);
        tag.putInt("transferMode", transferMode.ordinal());
        tag.putInt("transferLimit", globalTransferLimit);
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        setTransferMode(TransferMode.values()[tag.getInt("transferMode")]);
        setGlobalTransferLimit(tag.getInt("transferLimit"));
        super.pasteConfig(player, tag);
    }
}
