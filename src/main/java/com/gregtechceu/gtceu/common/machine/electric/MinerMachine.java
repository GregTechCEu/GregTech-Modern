package com.gregtechceu.gtceu.common.machine.electric;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.IMiner;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.IDataInfoProvider;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.machine.trait.BatterySlotTrait;
import com.gregtechceu.gtceu.common.machine.trait.miner.MinerLogic;
import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

import brachy.modularui.api.drawable.IIcon;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.serialization.network.ByteBufAdapters;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.MethodsReturnNonnullByDefault;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MinerMachine extends WorkableTieredMachine
                          implements IControllable, IMuiMachine, IDataInfoProvider, IMiner {

    private final long energyPerTick;

    @SaveField
    @SyncToClient
    public final AutoOutputTrait autoOutput;

    public MinerMachine(BlockEntityCreationInfo info, int tier, int speed, int maximumRadius, int fortune) {
        super(info, tier, new MinerLogic(fortune, speed, maximumRadius),
                0, (tier + 1) * (tier + 1), 0,
                0, false, ($) -> 0);

        this.energyPerTick = GTValues.V[tier - 1];

        attachPersistentTrait("batterySlot", new BatterySlotTrait(energyContainer));

        this.autoOutput = attachTrait(AutoOutputTrait.ofItems(exportItems));
        autoOutput.setItemOutputDirectionValidator(d -> d != Direction.DOWN);
        getRecipeLogic().resetRecipeLogic();
    }

    @Override
    public MinerLogic getRecipeLogic() {
        return (MinerLogic) super.getRecipeLogic();
    }

    @Override
    public boolean drainInput(boolean simulate) {
        long resultEnergy = energyContainer.getEnergyStored() - energyPerTick;
        if (resultEnergy >= 0L && resultEnergy <= energyContainer.getEnergyCapacity()) {
            if (!simulate)
                energyContainer.removeEnergy(energyPerTick);
            return true;
        }
        return false;
    }

    //////////////////////////////////////
    // ******* Interaction *******//
    //////////////////////////////////////
    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (isRemote()) return InteractionResult.SUCCESS;

        if (!this.isActive()) {
            int currentRadius = getRecipeLogic().getCurrentRadius();
            if (currentRadius == 1)
                getRecipeLogic().setCurrentRadius(getRecipeLogic().getMaximumRadius());
            else if (context.getPlayer().isShiftKeyDown())
                getRecipeLogic().setCurrentRadius(Math.max(1, Math.round(currentRadius / 2.0f)));
            else
                getRecipeLogic().setCurrentRadius(Math.max(1, currentRadius - 1));

            getRecipeLogic().resetArea(true);

            int workingArea = IMiner.getWorkingArea(getRecipeLogic().getCurrentRadius());
            context.getPlayer().sendSystemMessage(
                    Component.translatable("machine.gtceu.miner.working_area", workingArea, workingArea));
        } else {
            context.getPlayer().sendSystemMessage(Component.translatable("gui.gtceu.machine.large_miner.error_radius")
                    .withStyle(ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }

    @NotNull
    @Override
    public List<Component> getDataInfo(PortableScannerBehavior.DisplayMode mode) {
        if (mode == PortableScannerBehavior.DisplayMode.SHOW_ALL ||
                mode == PortableScannerBehavior.DisplayMode.SHOW_MACHINE_INFO) {
            int workingArea = IMiner.getWorkingArea(getRecipeLogic().getCurrentRadius());
            return Collections.singletonList(
                    Component.translatable("machine.gtceu.miner.working_area", workingArea, workingArea));
        }
        return new ArrayList<>();
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        MinerLogic logic = getRecipeLogic();

        GenericSyncValue<ByteBuf, BlockPos> startPos = GenericSyncValue.builder(BlockPos.class)
                .getter(() -> logic.checkCoordinatesInvalid() ? BlockPos.ZERO : logic.getStartPos())
                .adapter(ByteBufAdapters.BLOCKPOS)
                .build();

        GenericSyncValue<ByteBuf, BlockPos> currentPos = GenericSyncValue.builder(BlockPos.class)
                .getter(() -> logic.checkCoordinatesInvalid() ? BlockPos.ZERO : logic.getCurrentPos())
                .adapter(ByteBufAdapters.BLOCKPOS)
                .build();

        BooleanSyncValue isWorking = new BooleanSyncValue(logic::isWorking);
        BooleanSyncValue isDone = new BooleanSyncValue(logic::isDone);
        BooleanSyncValue needsPower = new BooleanSyncValue(() -> !drainInput(true));
        BooleanSyncValue inventoryFull = new BooleanSyncValue(logic::isInventoryFull);
        IntSyncValue workingArea = new IntSyncValue(() -> IMiner.getWorkingArea(getRecipeLogic().getCurrentRadius()));
        IntSyncValue mineProgress = new IntSyncValue(() -> getRecipeLogic().getProgress());
        IntSyncValue totalMine = new IntSyncValue(() -> getRecipeLogic().getMaxProgress());

        syncManager.syncValue("startPos", startPos);
        syncManager.syncValue("currentPos", currentPos);
        syncManager.syncValue("isWorking", isWorking);
        syncManager.syncValue("isDone", isDone);
        syncManager.syncValue("needsPower", needsPower);
        syncManager.syncValue("inventoryFull", inventoryFull);
        syncManager.syncValue("workingArea", workingArea);
        syncManager.syncValue("mineProgress", mineProgress);
        syncManager.syncValue("totalMine", totalMine);

        ListWidget<?, ?> textList = new ListWidget<>()
                .heightRel(1.0f)
                .collapseDisabledChildren()
                .coverChildrenWidth()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childSeparator(IIcon.EMPTY_2PX)
                .themeOverride(GTGuiTheme.MULTIBLOCK_DISPLAY.getId())
                .child(Text.dynamic(() -> Component.translatable("gui.gtceu.machine.miner.progress",
                        mineProgress.getIntValue(), totalMine.getIntValue())).asWidget())
                .child(Text.dynamic(() -> Component.translatable("gui.gtceu.machine.miner.start_position",
                        startPos.getValue().toShortString())).asWidget())
                .child(Text.dynamic(() -> Component.translatable("gui.gtceu.machine.miner.current_position",
                        currentPos.getValue().toShortString())).asWidget())
                .child(Text.dynamic(() -> Component.translatable("machine.gtceu.miner.working_area",
                        workingArea.getIntValue(), workingArea.getIntValue()))
                        .asWidget())
                .child(Text.lang("gui.gtceu.machine.miner.done").withStyle(ChatFormatting.GREEN).asWidget()
                        .setEnabledIf(w -> isDone.getValue()))
                .child(Text.lang("gui.gtceu.machine.miner.working").withStyle(ChatFormatting.GOLD).asWidget()
                        .setEnabledIf(w -> isWorking.getValue()))
                .child(Text.lang("gui.gtceu.machine.work_paused").asWidget()
                        .setEnabledIf(w -> !isWorkingEnabled()))
                .child(Text.lang("gui.gtceu.machine.miner.invfull")
                        .withStyle(ChatFormatting.RED).asWidget()
                        .setEnabledIf(w -> inventoryFull.getValue()))
                .child(Text.lang("gui.gtceu.machine.miner.needs_power")
                        .withStyle(ChatFormatting.RED).asWidget()
                        .setEnabledIf(w -> needsPower.getValue()));

        mainWidget
                .name("content")
                .coverChildrenWidth(170)
                .child(Flow.row()
                        .name("mainRow")
                        .coverChildrenWidth(170)
                        .childPadding(4)
                        .child(new ParentWidget<>()
                                .name("displayScreen")
                                .heightRel(1.0f)
                                .coverChildrenWidth()
                                .background(GuiTextures.DISPLAY)
                                .child(textList.heightRel(1.0f).padding(3)))
                        .child(GTMuiMachineUtil
                                .createSquareSlotGroupFromInventory(exportItems.storage, "export_inv", slot -> {
                                    slot.getSlot().accessibility(false, true);
                                    return slot;
                                }, syncManager)
                                .verticalCenter())
                        .padding(4, 0));
    }
}
