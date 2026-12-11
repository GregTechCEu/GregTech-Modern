package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.blockentity.IPaintable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.misc.FilteredFluidTank;
import com.gregtechceu.gtceu.api.misc.LockableFluidTank;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.FluidSlot;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FluidHatchPartMachine extends TieredIOPartMachine implements IMuiMachine, IPaintable {

    public static final int INITIAL_TANK_CAPACITY_1X = 8 * FluidType.BUCKET_VOLUME;
    public static final int INITIAL_TANK_CAPACITY_4X = 2 * FluidType.BUCKET_VOLUME;
    public static final int INITIAL_TANK_CAPACITY_9X = FluidType.BUCKET_VOLUME;

    @SaveField
    public final NotifiableFluidTank tank;
    private final int slots;
    @Nullable
    protected TickableSubscription autoIOSubs;
    @Nullable
    protected ISubscription tankSubs;
    @Getter
    @SaveField
    @SyncToClient
    protected boolean circuitSlotEnabled;

    @SaveField
    protected final ProgrammableCircuitSlotTrait circuitSlot;

    public FluidHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io, int initialCapacity, int slots) {
        super(info, tier, io);
        this.slots = slots;
        this.tank = attachTrait(createTank(initialCapacity, slots));

        this.circuitSlot = attachTrait(new ProgrammableCircuitSlotTrait());
        circuitSlot.setEnabled(io == IO.IN);
    }

    public FluidHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io, NotifiableFluidTank fluidTank) {
        super(info, tier, io);
        this.slots = fluidTank.getTanks();
        this.tank = attachTrait(fluidTank);

        this.circuitSlot = attachTrait(new ProgrammableCircuitSlotTrait());
        circuitSlot.setEnabled(io == IO.IN);
    }

    //////////////////////////////////////
    // ***** Initialization ******//
    //////////////////////////////////////

    protected NotifiableFluidTank createTank(int initialCapacity, int slots) {
        int tankCapacity = getTankCapacity(initialCapacity, getTier());
        if (io.support(IO.OUT)) {
            return hasMultipleTanks() ? new FilteredFluidTank(slots, tankCapacity, io) :
                    new LockableFluidTank(slots, tankCapacity, io);
        }
        return new NotifiableFluidTank(slots, tankCapacity, io);
    }

    public boolean hasMultipleTanks() {
        return slots > 1;
    }

    public static int getTankCapacity(int initialCapacity, int tier) {
        return initialCapacity * (1 << Math.min(9, tier));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleForNextServerTick(this::updateTankSubscription);
        getHandlerList().setColor(getPaintingColor());
        tankSubs = tank.addChangedListener(this::updateTankSubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (tankSubs != null) {
            tankSubs.unsubscribe();
            tankSubs = null;
        }
    }

    @Override
    public void onPaintingColorChanged(int color) {
        getHandlerList().setColor(color, true);
    }

    @Override
    public int tintColor(int index) {
        if (index == 9) return getRealColor();
        return -1;
    }

    public void setCircuitSlotEnabled(boolean enabled) {
        circuitSlotEnabled = enabled;
        syncDataHolder.markClientSyncFieldDirty("circuitSlotEnabled");
    }

    //////////////////////////////////////
    // ******** Auto IO *********//
    //////////////////////////////////////

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateTankSubscription();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        updateTankSubscription(newFacing);
    }

    protected void updateTankSubscription() {
        updateTankSubscription(getFrontFacing());
    }

    protected void updateTankSubscription(Direction newFacing) {
        if (isWorkingEnabled() && ((io.support(IO.OUT) && !tank.isEmpty()) || io.support(IO.IN)) &&
                GTTransferUtils.hasAdjacentFluidHandler(getLevel(), getBlockPos(), newFacing)) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    protected void autoIO() {
        if (getOffsetTimer() % 5 == 0) {
            if (isWorkingEnabled()) {
                if (io == IO.OUT) {
                    tank.exportToNearby(getFrontFacing());
                } else if (io == IO.IN) {
                    tank.importFromNearby(getFrontFacing());
                } else if (io == IO.BOTH) {
                    tank.importFromNearby(getFrontFacing());
                    tank.exportToNearby(getFrontFacing().getOpposite());
                }
            }
            updateTankSubscription();
        }
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        super.setWorkingEnabled(workingEnabled);
        updateTankSubscription();
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        InteractionResult superResult = super.onScrewdriverClick(context);
        if (superResult != InteractionResult.PASS) return superResult;
        if (io == IO.BOTH) return InteractionResult.PASS;
        if (context.getPlayer().isShiftKeyDown()) {
            if (swapIO()) {
                return InteractionResult.sidedSuccess(getLevel().isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    public boolean swapIO() {
        BlockPos blockPos = getBlockPos();
        MachineDefinition newDefinition = null;

        if (io == IO.IN) {
            if (this.slots == 1) newDefinition = GTMachines.FLUID_EXPORT_HATCH[this.getTier()];
            else if (this.slots == 4) newDefinition = GTMachines.FLUID_EXPORT_HATCH_4X[this.getTier()];
            else if (this.slots == 9) newDefinition = GTMachines.FLUID_EXPORT_HATCH_9X[this.getTier()];
        } else if (io == IO.OUT) {
            if (this.slots == 1) newDefinition = GTMachines.FLUID_IMPORT_HATCH[this.getTier()];
            else if (this.slots == 4) newDefinition = GTMachines.FLUID_IMPORT_HATCH_4X[this.getTier()];
            else if (this.slots == 9) newDefinition = GTMachines.FLUID_IMPORT_HATCH_9X[this.getTier()];
        }
        if (newDefinition == null) return false;

        BlockState newBlockState = newDefinition.getBlock().defaultBlockState();

        getLevel().setBlockAndUpdate(blockPos, newBlockState);

        if (getLevel().getBlockEntity(blockPos) instanceof FluidHatchPartMachine newMachine) {
            newMachine.setFrontFacing(this.getFrontFacing());
            newMachine.setUpwardsFacing(this.getUpwardsFacing());
            newMachine.setPaintingColor(this.getPaintingColor());
            for (int i = 0; i < this.tank.getTanks(); i++) {
                newMachine.tank.setFluidInTank(i, this.tank.getFluidInTank(i));
            }
        }
        return true;
    }

    private Component getFluidNameText() {
        return this.tank.getFluidInTank(0).isEmpty() ?
                GTCommonComponents.EMPTY :
                this.tank.getFluidInTank(0).getDisplayName();
    }

    private Component getFluidAmountText() {
        return Component.literal(FormattingUtil.formatBuckets(this.tank.getFluidInTank(0).getAmount()));
    }

    private Component getFluidText() {
        return getFluidNameText().copy().append("\n").append(getFluidAmountText());
    }

    public String getFormattedFluidAmount(FluidStack fluidStack) {
        return String.format("%,d", fluidStack.isEmpty() ? 0 : fluidStack.getAmount());
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        mainWidget.child(hasMultipleTanks() ? createMultiSlotUI(guiData, syncManager, settings) :
                createSingleSlotUI(syncManager));
    }

    protected Flow createSingleSlotUI(PanelSyncManager syncManager) {
        Supplier<IWidget> lockedFluidSlotSupplier = null;
        Supplier<IWidget> lockButtonSupplier = null;

        if (tank instanceof LockableFluidTank lockableFluidTank) {
            BooleanSyncValue locked = new BooleanSyncValue(lockableFluidTank::isLocked,
                    lockableFluidTank::setLocked).allowC2S();
            syncManager.syncValue("locked", locked);

            lockedFluidSlotSupplier = () -> new FluidSlot()
                    .name("lockedFluid")
                    .syncHandler(new FluidSlotSyncHandler(lockableFluidTank.getLockedFluid()).controlsAmount(false).phantom(true))
                    .alwaysShowFull(true)
                    .tooltipDynamic(t -> {
                        t.addLine(Text.lang("gui.gtceu.fluid_locking.selected_fluid"));
                        t.addLine(Text.lang("gui.gtceu.fluid_locking.selected_fluid_info").withStyle(ChatFormatting.GRAY));
                    });

            lockButtonSupplier = () -> new ToggleButton()
                    .syncHandler("locked")
                    .tooltipDynamic(t -> {
                        t.addLine(Component.translatable("gui.gtceu.fluid_locking." +
                                (locked.getBoolValue() ? "enabled" : "disabled")));
                        t.addLine(Text.lang("gui.gtceu.fluid_locking.info").withStyle(ChatFormatting.GRAY));
                    })
                    .overlay(false, GTGuiTextures.BUTTON_LOCK)
                    .overlay(true, GTGuiTextures.BUTTON_LOCK)
                    .background(GuiTextures.MC_BUTTON)
                    .background(true, GuiTextures.MC_BUTTON_PRESSED);
        }

        return Flow.col()
                .width(MachineUIPanel.DEFAULT_CONTENT_WIDTH)
                .height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
                .mainAxisAlignment(Alignment.MainAxis.CENTER)
                .childPadding(4)
                .child(new TextWidget<>(Text.dynamic(this::getFluidNameText))
                        .horizontalCenter())
                .child(new TextWidget<>(Text.dynamic(this::getFluidAmountText))
                        .horizontalCenter())
                .child(Flow.row()
                        .childPadding(2)
                        .coverChildren()
                        .childIf(lockedFluidSlotSupplier != null, lockedFluidSlotSupplier)
                        .childIf(lockButtonSupplier != null, lockButtonSupplier)
                        .child(new FluidSlot()
                                .name("regularFluid")
                                .syncHandler(new FluidSlotSyncHandler(tank.getStorages()[0])
                                        .canFillSlot(io.support(IO.IN)))));
    }

    protected Flow createMultiSlotUI(PosGuiData guiData, PanelSyncManager syncManager, UISettings settings) {
        var slotsWidget = GTMuiMachineUtil.createSlotGroupFromInventory(
                syncManager,
                tank, "fluid_inv",
                slots, 'F', GTMuiMachineUtil.createSquareMatrix(slots, 'F'));

        Supplier<IWidget> filterWidgetSupplier = null;
        if (tank instanceof FilteredFluidTank filteredFluidTank) {
            Flow row = Flow.row().width(9 * 18).coverChildrenHeight().childPadding(2);
            filterWidgetSupplier = () -> GTMuiWidgets.createFilterRow(row, filteredFluidTank.getFilterHandler(), guiData, syncManager,
                    settings,
                    s -> s.tooltip(r -> r.addLine(Text.lang("gui.gtceu.fluid_hatch.output_filter_slot").withStyle(ChatFormatting.GRAY))));
        }

        return Flow.col()
                .width(MachineUIPanel.DEFAULT_CONTENT_WIDTH)
                .height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .childPadding(2)
                .child(Flow.col()
                        .expanded()
                        .widthRel(1f)
                        .mainAxisAlignment(Alignment.MainAxis.CENTER)
                        .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                        .child(slotsWidget))
                .childIf(filterWidgetSupplier != null, filterWidgetSupplier);
    }
}
