package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.drawable.schema.BaseSchemaRenderer;
import brachy.modularui.drawable.schema.ISchema;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.theme.WidgetTheme;
import brachy.modularui.widget.sizer.Area;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IGuiAction;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.schema.ArraySchema;
import brachy.modularui.drawable.schema.BlockHighlight;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SchemaWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fml.relauncher.Side;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class MachineInWorldPreview extends ParentWidget<MachineInWorldPreview> {

    private PreviewSchemaRenderer schemaRenderer;
    private SchemaWidget schemaWidget;
    private final MetaMachine machine;
    private final PanelSyncManager psm;

    private final Flow mainCol = Flow.col().coverChildren();

    private @Nullable Direction selectedSide = null;
    private @Nullable BlockHitResult lastTraceHit = null;
    private int leftClickCount = 0;
    private int rightClickCount = 0;

    public MachineInWorldPreview(MetaMachine machine, PanelSyncManager syncManager) {
        super();
        this.machine = machine;
        this.psm = syncManager;

        if (machine.getLevel().isClientSide()) {
            createSchemaWidget();
        }

        coverChildren();
        padding(2);
        background(GuiTextures.DISPLAY);
        child(mainCol);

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

        this.schemaRenderer = new PreviewSchemaRenderer(ArraySchema.of(machine.getLevel(), machine.getBlockPos(), 0));

        IGuiAction.MouseReleased selectSide = getAutoOutputHandler();

        var schemaWidget = new SchemaWidget(schemaRenderer)
                .listenGuiAction(selectSide)
                .size(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 2, MachineUIPanel.DEFAULT_CONTENT_HEIGHT - 2);

        mainCol.child(schemaWidget.size(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 4, MachineUIPanel.DEFAULT_CONTENT_HEIGHT - 4));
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

            if (m == InputConstants.MOUSE_BUTTON_LEFT) {
                leftClickCount += 1;

                if (leftClickCount == 1) {
                    sendUpdatePacket(false, selectedSide, false);
                } else if (leftClickCount >= 2) {
                    sendUpdatePacket(false, null, true);
                }

            } else if (m == InputConstants.MOUSE_BUTTON_RIGHT) {
                rightClickCount += 1;

                if (rightClickCount == 1) {
                    sendUpdatePacket(true, selectedSide, false);
                } else if (rightClickCount >= 2) {
                    sendUpdatePacket(true, null, true);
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
                selectedHighlight.renderHighlight(createWorldRenderPose(), BlockPos.ZERO, selectedSide, camera().pos());
            }

            resetCamera();
            context.graphicsPose().popPose();
        }
    }
}
