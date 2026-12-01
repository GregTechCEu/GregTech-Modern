package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.drawable.schema.*;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.theme.WidgetTheme;
import brachy.modularui.utils.MatrixUtils;
import brachy.modularui.value.sync.ItemSlotSyncHandler;
import brachy.modularui.widget.sizer.Area;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.item.behavior.CoverPlaceBehavior;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IGuiAction;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SchemaWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fml.relauncher.Side;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

public class MachineInWorldPreview extends ParentWidget<MachineInWorldPreview> {

    private PreviewSchemaRenderer schemaRenderer;
    private final MetaMachine machine;
    private final PanelSyncManager psm;
    private final PosGuiData data;

    private @Nullable Direction selectedSide = null;
    private @Nullable BlockHitResult lastTraceHit = null;
    private int leftClickCount = 0;
    private int rightClickCount = 0;

    public MachineInWorldPreview(MetaMachine machine, PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        super();
        this.machine = machine;
        this.psm = syncManager;
        this.data = data;

        if (machine.getLevel().isClientSide()) {
            createSchemaWidget();
        }

        coverChildren();
        padding(2);
        background(GuiTextures.DISPLAY);

        CustomItemStackHandler coverHandler = new CustomItemStackHandler(GTUtil.DIRECTIONS.length) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };

        MachineCoverContainer coverContainer = machine.getCoverContainer();

        for (var direction: GTUtil.DIRECTIONS) {
            int i = direction.ordinal();

            CoverBehavior cover = coverContainer.getCoverAtSide(direction);
            coverHandler.setStackInSlot(i, cover != null ? cover.getAttachItem() : ItemStack.EMPTY);

            ModularSlot slot = new ModularSlot(coverHandler, i)
                    .singletonSlotGroup()
                    .filter(s -> isValidCover(direction, s))
                    .changeListener((oldStack, newStack, client, init) -> {
                        if (init) return;
                        if (ItemStack.isSameItemSameTags(oldStack, newStack)) return;
                        updateCover(direction, newStack);
                    });

            child(new ItemSlot()
                    .slot(slot)
                    .right(6)
                    .bottom(6)
                    .background(GTGuiTextures.SLOT_DARK, GTGuiTextures.OVERLAY_COVER_SLOT)
                    .setEnabledIf($ -> selectedSide == direction));
        }

        syncManager.registerSyncedAction("preview_modify_auto_output", Side.SERVER,packet -> {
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

    private boolean isValidCover(Direction side, ItemStack stack) {
        if (!(stack.getItem() instanceof ComponentItem item)) return false;

        MachineCoverContainer coverContainer = machine.getCoverContainer();
        CoverPlaceBehavior coverPlaceBehavior = null;

        for (var component: item.getComponents()) {
            if (component instanceof CoverPlaceBehavior c) {
                coverPlaceBehavior = c;
                break;
            }
        }

        if (coverPlaceBehavior == null) return false;
        var cover = coverPlaceBehavior.coverDefinition();
        if (!coverContainer.canPlaceCoverOnSide(cover, side)) return false;

        CoverBehavior coverBehavior = cover.createCoverBehavior(coverContainer, side);
        return coverBehavior.canAttach();
    }

    private void updateCover(Direction side, ItemStack newStack) {

        CoverPlaceBehavior coverPlaceBehavior = null;
        MachineCoverContainer coverContainer = machine.getCoverContainer();

        if (newStack.getItem() instanceof ComponentItem item) {
            for (var component: item.getComponents()) {
                if (component instanceof CoverPlaceBehavior c) {
                    coverPlaceBehavior = c;
                    break;
                }
            }
        }

        if (data.getPlayer() instanceof ServerPlayer sPlayer) {
            coverContainer.removeCover(false, side, sPlayer);
            if (coverPlaceBehavior != null) {
                coverContainer.placeCoverOnSide(side, newStack, coverPlaceBehavior.coverDefinition(), sPlayer);
            }
        } else {
            CoverBehavior behaviour = coverPlaceBehavior == null ? null : coverPlaceBehavior.coverDefinition().createCoverBehavior(coverContainer, side);
            coverContainer.setCoverAtSide(behaviour, side);
            schemaRenderer.notifyRecompile();
        }
    }

    private void sendUpdatePacket(boolean fluids, @Nullable Direction newSide, boolean toggleEnabled) {
        psm.callSyncedAction("preview_modify_auto_output", buf -> {
            buf.writeBoolean(fluids);
            buf.writeBoolean(newSide != null);
            if (newSide != null) buf.writeEnum(newSide);
            buf.writeBoolean(toggleEnabled);
        });
    }

    private void createSchemaWidget() {
        List<BlockPos> positions = new ArrayList<>();
        positions.add(machine.getBlockPos());

        for (var dir : Direction.values()) {
            positions.add(machine.getBlockPos().relative(dir));
        }

        this.schemaRenderer = new PreviewSchemaRenderer(new PosListSchema(machine.getLevel(), List.of(machine.getBlockPos())) {
            @Override
            public Vector3fc getFocus() {
                return machine.getBlockPos().getCenter().toVector3f();
            }

            @Override
            public BlockPos getOrigin() {
                return machine.getBlockPos();
            }
        });

        IGuiAction.MouseReleased selectSide = getAutoOutputHandler();

        var schemaWidget = new SchemaWidget(schemaRenderer)
                .listenGuiAction(selectSide)
                .size(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 2, MachineUIPanel.DEFAULT_CONTENT_HEIGHT - 2);

        child(schemaWidget.size(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 4, MachineUIPanel.DEFAULT_CONTENT_HEIGHT - 4));
    }

    private IGuiAction.MouseReleased getAutoOutputHandler() {
        return (ctx, m) -> {

            if (lastTraceHit != null && lastTraceHit.getType() == HitResult.Type.BLOCK && lastTraceHit.getDirection() != selectedSide) {
                selectedSide = lastTraceHit.getDirection();
                leftClickCount = 0;
                rightClickCount = 0;
                return false;
            }

            if (lastTraceHit == null || lastTraceHit.getType() != HitResult.Type.BLOCK) return false;

            var autoOutput = machine.getTrait(AutoOutputTrait.class);
            if (autoOutput == null) return false;

            if (m == InputConstants.MOUSE_BUTTON_LEFT) {
                leftClickCount += 1;

                if (leftClickCount == 1) {
                    sendUpdatePacket(false, selectedSide, false);
                    autoOutput.setItemOutputDirection(selectedSide);
                    schemaRenderer.notifyRecompile();
                } else if (leftClickCount >= 2) {
                    sendUpdatePacket(false, null, true);
                    autoOutput.setAutoOutputItems(!autoOutput.isAutoOutputItems());
                    schemaRenderer.notifyRecompile();
                }

            } else if (m == InputConstants.MOUSE_BUTTON_RIGHT) {
                rightClickCount += 1;

                if (rightClickCount == 1) {
                    sendUpdatePacket(true, selectedSide, false);
                    autoOutput.setFluidOutputDirection(selectedSide);
                    schemaRenderer.notifyRecompile();
                } else if (rightClickCount >= 2) {
                    sendUpdatePacket(true, null, true);
                    autoOutput.setAutoOutputFluids(!autoOutput.isAutoOutputFluids());
                    schemaRenderer.notifyRecompile();
                }
            }

            return false;
        };
    }

    private class PreviewSchemaRenderer extends BaseSchemaRenderer {

        private final BlockHighlight selectedHighlight = new BlockHighlight(Color.LIGHT_GREEN.main, false, 0.1f);
        private final BlockHighlight hoverHighlight = new BlockHighlight(Color.WHITE.main, false, 0.1f);

        public PreviewSchemaRenderer(ISchema schema) {
            super(schema);
        }

        @Override
        public boolean doRayTrace() {
            return true;
        }

        @Override
        protected void setupCamera(int width, int height) {
            // setup viewport and clear GL buffers
            int clearColor = getClearColor();
            RenderSystem.clearColor(Color.getRedF(clearColor), Color.getGreenF(clearColor), Color.getBlueF(clearColor), Color.getAlphaF(clearColor));
            RenderSystem.backupProjectionMatrix();

            float near = 0.05f;
            float far = 10000.0f;
            float fovY = 60.0f * Mth.DEG_TO_RAD; // Field of view in the Y direction
            float aspect = (float) width / height; // width and height are the dimensions of your window
            float top = -near * (float) Math.tan(fovY * 0.5);
            float bottom = -top;
            float left = aspect * bottom;
            float right = aspect * top;
            Matrix4f projection = new Matrix4f();
            if (isIsometric()) {
                projection.setOrtho(left, right, bottom, top, near, far);
                RenderSystem.setProjectionMatrix(projection, VertexSorting.ORTHOGRAPHIC_Z);
            } else {
                projection.setPerspective(fovY, aspect, near, far);
                RenderSystem.setProjectionMatrix(projection, VertexSorting.byDistance(camera().pos()));
            }

            // set up model view matrix
            PoseStack modelViewStack = RenderSystem.getModelViewStack();
            modelViewStack.pushPose();
            modelViewStack.setIdentity();

            if (isIsometric()) {
                // see GameRenderer:935
                // Vanilla uses a -2000 z translation for isometric rendering
                modelViewStack.translate(0.0f, 0.0f, -2000.0f);
            }
            MatrixUtils.lookAt(modelViewStack, this.camera().pos(), this.camera().lookAt());
            modelViewStack.translate(camera().pos().x, camera().pos().y, camera().pos().z);
            RenderSystem.applyModelViewMatrix();

            this.projection().set(RenderSystem.getModelViewMatrix());
            this.projection().translate(-this.camera().pos().x, -this.camera().pos().y, -this.camera().pos().z);
            RenderSystem.getProjectionMatrix().mul(this.projection(), this.projection());
        }

        @Override
        public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme widgetTheme) {
            int mouseX = context.getMouseX();
            int mouseY = context.getMouseY();

            context.getGraphics().flush();
            context.graphicsPose().pushPose();

            Matrix4f pose = context.getLastGraphicsPose();
            Vector3f min = pose.transformPosition(x, y, 0, new Vector3f());
            Vector3f max = pose.transformPosition(x + width, y + height, 0, new Vector3f());
            int vx = Mth.floor(Math.min(min.x, max.x));
            int vy = Mth.floor(Math.min(min.y, max.y));
            int vw = Mth.ceil(Math.abs(max.x - min.x));
            int vh = Mth.ceil(Math.abs(max.y - min.y));
            this.viewport.calculateOpenGLViewportFromRectangle(vx, vy, vw, vh);
            this.viewport.applyViewport();

            setupCamera(width, height);
            renderWorld(context.getGraphics().bufferSource(), context.getRenderPartialTicks());

            if (doRayTrace() || captureDebugInfo()) {
                BlockHitResult result = null;
                if (Area.isInside(x, y, width, height, mouseX, mouseY)) {
                    result = rayTrace(mouseX, mouseY, width, height);
                }
                if (result != null && result.getType() == HitResult.Type.BLOCK) {
                    hoverHighlight.renderHighlight(createWorldRenderPose(), result, camera().pos());
                }
                lastTraceHit = result;
            }

            if (selectedSide != null) {
                selectedHighlight.renderHighlight(createWorldRenderPose(), machine.getBlockPos(), selectedSide, camera().pos());
            }

            resetCamera();
            context.graphicsPose().popPose();
        }
    }
}
