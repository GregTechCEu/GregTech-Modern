package com.gregtechceu.gtceu.common.machine.steam;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.IMiner;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.*;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.steam.SteamWorkableMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.common.machine.trait.ExhaustVentMachineTrait;
import com.gregtechceu.gtceu.common.machine.trait.miner.MinerLogic;
import com.gregtechceu.gtceu.common.machine.trait.miner.SteamMinerLogic;
import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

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
import io.netty.buffer.ByteBuf;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SteamMinerMachine extends SteamWorkableMachine implements IControllable,
                               IDataInfoProvider, IMiner, IMuiMachine {

    @SaveField
    public final NotifiableItemStackHandler exportItems;
    private final int inventorySize;
    private final int energyPerTick;
    @Nullable
    protected TickableSubscription autoOutputSubs;
    @Nullable
    protected ISubscription exportItemSubs;

    @Getter
    private final ExhaustVentMachineTrait exhaustVentTrait;

    public SteamMinerMachine(BlockEntityCreationInfo info, boolean isHighPressure, int speed, int maximumRadius,
                             int fortune, int energyPerTick, NotifiableItemStackHandler exportItems) {
        super(info, isHighPressure, new SteamMinerLogic(fortune, speed, maximumRadius));

        this.inventorySize = 4;
        this.energyPerTick = energyPerTick;
        this.exportItems = attachTrait(exportItems);
        this.exhaustVentTrait = new ExhaustVentMachineTrait();
        attachPersistentTrait("exhaustVent", this.exhaustVentTrait);
        exhaustVentTrait.setVentingDamageAmount(isHighPressure() ? 12F : 6F);
        getRecipeLogic().resetRecipeLogic();
    }

    public SteamMinerMachine(BlockEntityCreationInfo info, boolean isHighPressure, int speed, int maximumRadius,
                             int fortune, int energyPerTick, int exportSlots) {
        this(info, isHighPressure, speed, maximumRadius, fortune, energyPerTick,
                new NotifiableItemStackHandler(exportSlots, IO.OUT));
    }

    public SteamMinerMachine(BlockEntityCreationInfo info, boolean isHighPressure, int speed, int maximumRadius,
                             int fortune, int energyPerTick) {
        this(info, isHighPressure, speed, maximumRadius, fortune, energyPerTick, 4);
    }

    @Override
    public SteamMinerLogic getRecipeLogic() {
        return (SteamMinerLogic) super.getRecipeLogic();
    }

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateAutoOutputSubscription();
        getRecipeLogic().updateTickSubscription();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        exhaustVentTrait.setVentingDirection(Direction.UP);
        scheduleForNextServerTick(this::updateAutoOutputSubscription);
        if (!isRemote()) {
            exportItemSubs = exportItems.addChangedListener(this::updateAutoOutputSubscription);
        }
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (exportItemSubs != null) {
            exportItemSubs.unsubscribe();
            exportItemSubs = null;
        }
    }

    //////////////////////////////////////
    // ********** LOGIC **********//
    //////////////////////////////////////
    protected void updateAutoOutputSubscription() {
        var outputFacingItems = getFrontFacing();
        if (!exportItems.isEmpty() &&
                GTTransferUtils.hasAdjacentItemHandler(getLevel(), getBlockPos(), outputFacingItems)) {
            autoOutputSubs = subscribeServerTick(autoOutputSubs, this::autoOutput);
        } else if (autoOutputSubs != null) {
            autoOutputSubs.unsubscribe();
            autoOutputSubs = null;
        }
    }

    protected void autoOutput() {
        if (getOffsetTimer() % 5 == 0) {
            exportItems.exportToNearby(getFrontFacing());
        }
        updateAutoOutputSubscription();
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return MachineUIPanelBuilder.defaultSteamMachinePanelBuilder(this);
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
                .child(Text.lang("gui.gtceu.machine.steam_miner.needs_steam")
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

    @Override
    public boolean drainInput(boolean simulate) {
        long resultSteam = steamTank.getFluidInTank(0).getAmount() - energyPerTick;
        if (!exhaustVentTrait.isVentingBlocked() && resultSteam >= 0L && resultSteam <= steamTank.getTankCapacity(0)) {
            if (!simulate)
                steamTank.drainInternal(energyPerTick, IFluidHandler.FluidAction.EXECUTE);
            return true;
        }
        return false;
    }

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
}
