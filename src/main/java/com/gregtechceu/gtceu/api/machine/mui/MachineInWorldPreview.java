package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.api.widget.Interactable;
import com.gregtechceu.gtceu.api.cover.CoverInventoryItemHandler;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fml.relauncher.Side;

import brachy.modularui.api.widget.IGuiAction;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.SchemaRenderer;
import brachy.modularui.drawable.schema.*;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SchemaWidget;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class MachineInWorldPreview extends ParentWidget<MachineInWorldPreview> {

    private SchemaRenderer schemaRenderer;
    private final MetaMachine machine;
    private final PanelSyncManager psm;

    private @Nullable Direction selectedSide = null;
    private int leftClickCount = 0;
    private int rightClickCount = 0;

    public MachineInWorldPreview(MachineUIPanel panel, MetaMachine machine, PosGuiData data, PanelSyncManager syncManager,
                                 UISettings settings) {
        super();
        this.machine = machine;
        this.psm = syncManager;

        if (machine.getLevel().isClientSide()) {
           createSchemaWidget();
        }
        MachineCoverContainer coverContainer = machine.getCoverContainer();
        CoverInventoryItemHandler coverHandler = new CoverInventoryItemHandler(coverContainer, data.getPlayer());
        for (var direction : GTUtil.DIRECTIONS) {
            int i = direction.ordinal();

            ModularSlot slot = new ModularSlot(coverHandler, i)
                    .singletonSlotGroup()
                    .changeListener((oldStack, newStack, client, init) -> {
                        if (client) schemaRenderer.notifyRecompile();
                    });

            child(new ItemSlot()
                    .slot(slot)
                    .right(6)
                    .bottom(6)
                    .background(GTGuiTextures.SLOT_DARK, GTGuiTextures.OVERLAY_COVER_SLOT)
                    .setEnabledIf($ -> selectedSide == direction));
        }

        padding(2);
        size(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 4, MachineUIPanel.DEFAULT_CONTENT_HEIGHT - 4);
        background(GuiTextures.DISPLAY);

        syncManager.registerSyncedAction("preview_modify_auto_output", Side.SERVER, packet -> {
            boolean fluids = packet.readBoolean();
            boolean changeDirection = packet.readBoolean();
            Direction newDirection = changeDirection ? packet.readEnum(Direction.class) : null;
            boolean toggleEnabled = packet.readBoolean();

            var autoOutput = machine.getTrait(AutoOutputTrait.class);
            if (autoOutput == null) return;

            if (changeDirection) {
                if (fluids) autoOutput.setFluidOutputDirection(newDirection);
                else autoOutput.setItemOutputDirection(newDirection);
            }

            if (toggleEnabled) {
                if (fluids) autoOutput.setAutoOutputFluids(!autoOutput.isAutoOutputFluids());
                else autoOutput.setAutoOutputItems(!autoOutput.isAutoOutputItems());
            }
        });
    }

    private void sendUpdatePacket(boolean fluids, @Nullable Direction newSide, boolean toggleEnabled) {
        psm.callSyncedAction("preview_modify_auto_output", buf -> {
            buf.writeBoolean(fluids);
            buf.writeBoolean(newSide != null);
            if (newSide != null) buf.writeEnum(newSide);
            buf.writeBoolean(toggleEnabled);
        });
    }

    private final BlockHighlight selectedHighlight = new BlockHighlight(Color.LIGHT_GREEN.main, false, 0.1f);
    private final BlockHighlight hoverHighlight = new BlockHighlight(Color.WHITE.main, false, 0.1f);

    private void createSchemaWidget() {
        this.schemaRenderer = new SchemaRenderer(BoxSchema.of(machine.getLevel(), machine.getBlockPos(), 1)) {

            @Override
            protected boolean validateRayIntersection(BlockPos pos, BlockState blockState, @Nullable FluidState fluidState) {
                return super.validateRayIntersection(pos, blockState, fluidState) && pos.equals(machine.getBlockPos());
            }
        };

        schemaRenderer.highlightRenderer(hoverHighlight);
        schemaRenderer.renderAdditional(pose -> {
            if (selectedSide != null)
                selectedHighlight.renderHighlight(pose, machine.getBlockPos(), selectedSide, schemaRenderer.camera().pos());
        });


        AtomicReference<Direction> currentItemSide = new AtomicReference<>();
        AtomicReference<Direction> currentFluidSide = new AtomicReference<>();
        AtomicBoolean itemOutputEnabled = new AtomicBoolean(false);
        AtomicBoolean fluidOutputEnabled = new AtomicBoolean(false);
        AtomicBoolean itemInputEnabled = new AtomicBoolean(false);
        AtomicBoolean fluidInputEnabled = new AtomicBoolean(false);

        var schemaWidget = new SchemaWidget(schemaRenderer) {
            @Override
            public @NotNull Result onMouseTapped(int button) {
                return schemaClick(button);
            }
        };
        schemaWidget.onUpdateListener(s -> {
                    var autoOutput = machine.getTrait(AutoOutputTrait.class);
                    if (autoOutput == null) return;

                    if (currentItemSide.get() != autoOutput.getItemOutputDirection()
                            || currentFluidSide.get() != autoOutput.getFluidOutputDirection()
                            || itemOutputEnabled.get() != autoOutput.isAutoOutputItems()
                            || fluidOutputEnabled.get() != autoOutput.isAutoOutputFluids()
                            || itemInputEnabled.get() != autoOutput.allowsItemInputFromOutputSide()
                            || fluidInputEnabled.get() != autoOutput.allowsFluidInputFromOutputSide()) {
                        schemaRenderer.notifyRecompile();
                        currentItemSide.set(autoOutput.getItemOutputDirection());
                        currentFluidSide.set(autoOutput.getFluidOutputDirection());
                        itemOutputEnabled.set(autoOutput.isAutoOutputItems());
                        fluidOutputEnabled.set(autoOutput.isAutoOutputFluids());
                        itemInputEnabled.set(autoOutput.allowsItemInputFromOutputSide());
                        fluidInputEnabled.set(autoOutput.allowsFluidInputFromOutputSide());
                    }
                });

        child(schemaWidget.sizeRel(1));
    }

    private Interactable.Result schemaClick(int button) {
        BlockHitResult lastTraceHit = schemaRenderer.lastRayTrace();

            if (lastTraceHit == null) return Interactable.Result.IGNORE;

            if (lastTraceHit.getType() == HitResult.Type.MISS) {
                selectedSide = null;
                leftClickCount = 0;
                rightClickCount = 0;
                return Interactable.Result.STOP;
            }

            if (lastTraceHit.getType() == HitResult.Type.BLOCK && lastTraceHit.getDirection() != selectedSide) {
                selectedSide = lastTraceHit.getDirection();
                leftClickCount = 0;
                rightClickCount = 0;
                return Interactable.Result.STOP;
            }


            var autoOutput = machine.getTrait(AutoOutputTrait.class);
            if (autoOutput == null) return Interactable.Result.IGNORE;

            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                if (!autoOutput.isValidItemOutputDirection(selectedSide)) return Interactable.Result.STOP;
                leftClickCount += 1;

                if (leftClickCount == 1) {
                    sendUpdatePacket(false, selectedSide, false);
                } else if (leftClickCount >= 2) {
                    sendUpdatePacket(false, null, true);
                }

            } else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
                if (!autoOutput.isValidFluidOutputDirection(selectedSide)) return Interactable.Result.STOP;
                rightClickCount += 1;

                if (rightClickCount == 1) {
                    sendUpdatePacket(true, selectedSide, false);
                } else if (rightClickCount >= 2) {
                    sendUpdatePacket(true, null, true);
                }
            }

            return Interactable.Result.ACCEPT;
    }
}
