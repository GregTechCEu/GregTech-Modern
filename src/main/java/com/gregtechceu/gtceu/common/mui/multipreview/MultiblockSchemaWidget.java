package com.gregtechceu.gtceu.common.mui.multipreview;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import brachy.modularui.drawable.SchemaRenderer;
import brachy.modularui.drawable.schema.BlockHighlight;
import brachy.modularui.drawable.schema.ISchema;
import brachy.modularui.utils.Color;
import brachy.modularui.widgets.SchemaWidget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class MultiblockSchemaWidget extends SchemaWidget {

    private static final BlockHighlight SELECTED_HIGHLIGHT = new BlockHighlight(Color.RED.main, true, 0.05f);

    private static final float DEFAULT_PITCH = 25 * Mth.DEG_TO_RAD;
    private static final float HALF_FOV = 30 * Mth.DEG_TO_RAD;

    @Getter
    private int yLevelFilter = Integer.MAX_VALUE;

    private final MultiblockSchemaInfo schemaInfo;

    @Getter
    private SelectionInfo selectionInfo = SelectionInfo.empty();

    @Setter
    private @Nullable Runnable onSelectionChanged = null;

    @Getter
    @Setter
    private @Nullable Character highlightPredicate = null;

    private float aspectRatio = 1;
    private float fitDistance;

    public MultiblockSchemaWidget(MultiblockSchemaInfo info) {
        super(new MultiblockSchemaRenderer(info.getMapSchema()));
        getSchemaRenderer().setSchema(this);
        this.schemaInfo = info;

        StructurePattern mainPattern = info.getDefinition().getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();

        PredicateContext context = new PredicateContext(null);

        tooltipAutoUpdate(true);
        tooltipDynamic(tooltip -> {
            BlockHitResult hit = getSchemaRenderer().lastRayTrace();
            if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
                BlockState state = schemaInfo.getMapSchema().getLevel().getBlockState(hit.getBlockPos());
                ItemStack pickedItem = state.getCloneItemStack(hit, schemaInfo.getMapSchema().getLevel(), hit.getBlockPos(),
                        this.getContext().getMC().player);

                tooltip.addFromItem(pickedItem);

                context.updateLevel(schemaInfo.getMapSchema().getLevel());
                context.updatePos(hit.getBlockPos());
                MultiPredicate root = Objects.requireNonNull(schemaInfo.getStructureHelper())
                        .getPredicateFromPos(mainPattern, hit.getBlockPos(), schemaInfo.getOrientation());
                root.resetLogic();
                BasePredicate predicate = root.getPredicateAtPos(context).match();
                if (predicate != null) {
                    predicate.getRecipeViewerTooltips(root).forEach(tooltip::addLine);
                }
            }
        });
    }

    public void resetCamera(float aspectRatio) {
        this.aspectRatio = aspectRatio;
        PatternOrientation orientation = schemaInfo.getOrientation();
        Direction front = orientation.front();
        boolean vertical = front.getAxis() == Direction.Axis.Y;
        Direction side = vertical ? orientation.upwards().getOpposite() : front;

        offset(0, 0, 0);
        yaw((float) Mth.atan2(side.getStepZ(), side.getStepX()));
        pitch(vertical ? front.getStepY() * Mth.HALF_PI : DEFAULT_PITCH);

        this.fitDistance = calculateFitDistance();
        scale(this.fitDistance);
    }

    public void refitCamera() {
        float newDistance = calculateFitDistance();
        if (Mth.equal(newDistance, this.fitDistance)) return;
        scale(getScale() * newDistance / this.fitDistance);
        this.fitDistance = newDistance;
    }

    private float calculateFitDistance() {
        Pair<BlockPos, BlockPos> bounds = schemaInfo.getMapSchema().getBounds();
        BlockPos size = bounds.getSecond().subtract(bounds.getFirst()).offset(1, 1, 1);
        float radius = Mth.sqrt(size.getX() * size.getX() + size.getY() * size.getY() + size.getZ() * size.getZ()) / 2;
        float halfAngle = (float) Math.atan(Math.tan(HALF_FOV) * Math.min(1, aspectRatio));
        return radius / Mth.sin(halfAngle);
    }

    public void setYLevelFilter(int yLevel) {
        this.yLevelFilter = yLevel;
        getSchemaRenderer().notifyRecompile();
    }

    @Override
    public MultiblockSchemaRenderer getSchemaRenderer() {
        return (MultiblockSchemaRenderer) super.getSchemaRenderer();
    }

    @Override
    public Result onMouseTapped(int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            BlockHitResult rayTrace = getSchemaRenderer().lastRayTrace();
            if (rayTrace != null && rayTrace.getType() == HitResult.Type.BLOCK) {
                BlockState state = schemaInfo.getMapSchema().getLevel().getBlockState(rayTrace.getBlockPos());
                selectionInfo = SelectionInfo.of(rayTrace, state);
                if (onSelectionChanged != null) onSelectionChanged.run();
                return Result.ACCEPT;
            }
        }
        return Result.IGNORE;
    }

    private void drawAdditional(PoseStack poseStack) {
        if (selectionInfo.info() != BlockInfo.EMPTY) {
            SELECTED_HIGHLIGHT.renderHighlight(poseStack, selectionInfo.pos, Direction.UP, getSchemaRenderer().camera().pos());
        }

        if (highlightPredicate == null) return;
        BlockHighlight multiPredicateHighlight = new BlockHighlight(Color.LIME.darker(1), true, 0.1f);

        StructurePattern pattern = schemaInfo.getDefinition().getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE)
                .get();

        PatternOrientation orientation = schemaInfo.getOrientation();
        schemaInfo.getMapSchema().getLevel().getFilledBlocks().forEach(pos -> {
            Character predicate = Objects.requireNonNull(schemaInfo.getStructureHelper())
                    .getPredicateCharFromPos(pattern, pos, orientation);
            if (Objects.equals(highlightPredicate, predicate)) {
                multiPredicateHighlight.renderHighlight(poseStack, pos, Direction.UP, getSchemaRenderer().camera().pos());
            }
        });
    }

    public static class MultiblockSchemaRenderer extends SchemaRenderer {

        @Setter
        private MultiblockSchemaWidget schema;

        public MultiblockSchemaRenderer(ISchema s) {
            super(s);

            highlightRenderer(new BlockHighlight(Color.withAlpha(Color.GREEN.brighter(1), 0.9f), 1 / 32f));

            updateRenderFilter((pos, state) -> {
                if (schema.yLevelFilter == Integer.MAX_VALUE) {
                    return true;
                }
                return pos.getY() <= schema.yLevelFilter;

            });
        }

        @Override
        protected void drawAdditional(PoseStack poseStack) {
            schema.drawAdditional(poseStack);
        }
    }

    public record SelectionInfo(BlockPos pos, BlockInfo info) {

        public static SelectionInfo empty() {
            return new SelectionInfo(BlockPos.ZERO, BlockInfo.EMPTY);
        }

        public static SelectionInfo of(BlockHitResult result, BlockState state) {
            return new SelectionInfo(result.getBlockPos(), BlockInfo.fromBlockState(state));
        }

        public Block block() {
            return state().getBlock();
        }

        public BlockState state() {
            return info().getBlockState();
        }

        public ItemStack stack() {
            return info().getItemStackForm();
        }
    }
}
