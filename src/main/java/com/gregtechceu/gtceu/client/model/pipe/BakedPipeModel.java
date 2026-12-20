package com.gregtechceu.gtceu.client.model.pipe;

import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.pipenet.IPipeNode;
import com.gregtechceu.gtceu.api.pipenet.Node;
import com.gregtechceu.gtceu.client.model.BaseBakedModel;
import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.client.renderer.cover.ICoverableRenderer;
import com.gregtechceu.gtceu.client.util.RenderUtil;
import com.gregtechceu.gtceu.client.util.quad.transformers.GTQuadTransformers;
import com.gregtechceu.gtceu.common.blockentity.FluidPipeBlockEntity;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class BakedPipeModel extends BaseBakedModel implements ICoverableRenderer,
                            IBlockEntityRendererBakedModel<PipeBlockEntity<?, ?>> {

    public final static int ITEM_CONNECTIONS = 0b001100;

    private final Map<Direction, BakedModel> parts;
    private final Map<Direction, BakedModel> restrictors;
    private final Map<Direction, BakedModel> insulation;

    public BakedPipeModel(Map<Direction, BakedModel> parts, Map<Direction, BakedModel> restrictors,
                          Map<Direction, BakedModel> insulation) {
        this.parts = parts;
        this.restrictors = restrictors;
        this.insulation = insulation;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource rand, ModelData modelData, @Nullable RenderType renderType) {
        List<BakedQuad> quads = new ArrayList<>();

        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);
        Integer connectionMask = modelData.get(GTModelProperties.PIPE_CONNECTION_MASK);
        Integer blockedMask = modelData.get(GTModelProperties.PIPE_BLOCKED_MASK);

        if (state == null) {
            connectionMask = ITEM_CONNECTIONS;
            blockedMask = Node.ALL_CLOSED;
        }
        if (connectionMask == null || connectionMask != Node.ALL_OPENED) {
            BakedModel centerModel = parts.get(null);
            if (renderType == null ||
                    state != null && centerModel.getRenderTypes(state, rand, modelData).contains(renderType)) {
                quads.addAll(centerModel.getQuads(state, side, rand, modelData, renderType));
            }
            if (connectionMask == null) {
                // return unconnected base model if the model property isn't set
                return quads;
            }
        }
        for (Direction dir : GTUtil.DIRECTIONS) {
            if (PipeBlockEntity.isConnected(connectionMask, dir)) {
                BakedModel model = parts.get(dir);
                if (renderType == null ||
                        (state != null && model.getRenderTypes(state, rand, modelData).contains(renderType))) {
                    quads.addAll(model.getQuads(state, side, rand, modelData, renderType));
                }
                if (blockedMask != null && PipeBlockEntity.isFaceBlocked(blockedMask, dir)) {
                    model = restrictors.get(dir);
                    if (renderType == null ||
                            (state != null && model.getRenderTypes(state, rand, modelData).contains(renderType))) {
                        quads.addAll(model.getQuads(state, side, rand, modelData, renderType));
                    }
                }
            }
        }
        if (level == null || pos == null || !(level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipeNode)) {
            return quads;
        }
        ICoverableRenderer.super.renderCovers(quads, pipeNode.getCoverContainer(), pos, level, side, rand,
                modelData, renderType);

        // render insulation overlay if the pipe is insulated and insulation map is not empty
        Boolean insulated = modelData.get(GTModelProperties.PIPE_INSULATED);
        if (insulated != null && insulated && !insulation.isEmpty()) {
            renderInsulationOverlay(quads, connectionMask, state, side, rand, modelData, renderType);
        }

        if (pipeNode.getFrameMaterial() == null) {
            return quads;
        }
        var frameBlockEntry = ChemicalHelper.getBlock(TagPrefix.frameGt, pipeNode.getFrameMaterial());
        if (frameBlockEntry == null) {
            return quads;
        }
        BlockState frameState = frameBlockEntry.defaultBlockState();
        BakedModel frameModel = RenderUtil.getModelForState(frameState);

        modelData = frameModel.getModelData(level, pos, frameState, modelData);

        List<BakedQuad> frameQuads = new LinkedList<>();
        if (side == null || pipeNode.getCoverContainer().getCoverAtSide(side) == null) {
            frameQuads.addAll(frameModel.getQuads(state, side, rand, modelData, renderType));
        }

        if (side == null) {
            for (Direction face : GTUtil.DIRECTIONS) {
                if (pipeNode.getCoverContainer().getCoverAtSide(face) != null) {
                    continue;
                }
                frameQuads.addAll(frameModel.getQuads(state, face, rand, modelData, renderType));
            }
        }

        // bake all the quads' tint colors into the vertices
        BlockColors blockColors = Minecraft.getInstance().getBlockColors();
        for (BakedQuad frameQuad : frameQuads) {
            if (frameQuad.isTinted()) {
                int color = blockColors.getColor(frameState, level, pos, frameQuad.getTintIndex());
                frameQuad = GTQuadTransformers.setColor(frameQuad, color, true);
            }
            quads.add(frameQuad);
        }
        return quads;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        modelData = modelData.derive()
                .with(GTModelProperties.LEVEL, level)
                .with(GTModelProperties.POS, pos)
                .build();
        for (BakedModel part : this.parts.values()) {
            modelData = part.getModelData(level, pos, state, modelData);
        }
        for (BakedModel restrictor : this.restrictors.values()) {
            modelData = restrictor.getModelData(level, pos, state, modelData);
        }

        var builder = modelData.derive();

        if (level.getBlockEntity(pos) instanceof FluidPipeBlockEntity pipe) {
            builder.with(GTModelProperties.PIPE_INSULATED, pipe.isInsulated());
        }

        if (level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipeNode) {
            Map<Direction, ModelData> coverModelData = new EnumMap<>(Direction.class);
            for (Direction side : GTUtil.DIRECTIONS) {
                CoverBehavior coverBehavior = pipeNode.getCoverContainer().getCoverAtSide(side);
                if (coverBehavior == null) continue;

                // it won't ever be null on the client
                // noinspection DataFlowIssue
                ModelData data = coverBehavior.getCoverRenderer().get()
                        .getModelData(coverBehavior, pos, level, modelData);

                coverModelData.put(side, data);
            }
            builder.with(GTModelProperties.COVER_MODEL_DATA, coverModelData);
        }

        return builder.build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData modelData) {
        ChunkRenderTypeSet renderTypes = super.getRenderTypes(state, rand, modelData);

        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);

        if (level == null || pos == null || !(level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipeNode)) {
            return renderTypes;
        }

        ChunkRenderTypeSet coverRenderTypes = ICoverableRenderer.super.getCoverRenderTypes(pipeNode.getCoverContainer(),
                pos, level, rand, modelData);
        return ChunkRenderTypeSet.union(renderTypes, coverRenderTypes);
    }

    private void renderInsulationOverlay(List<BakedQuad> quads, @Nullable Integer connectionMask,
                                         @Nullable BlockState state,
                                         @Nullable Direction side, RandomSource rand, ModelData modelData,
                                         @Nullable RenderType renderType) {
        BakedModel overlayCenter = insulation.get(null);
        if (overlayCenter != null && (renderType == null ||
                (state != null && overlayCenter.getRenderTypes(state, rand, modelData).contains(renderType)))) {
            quads.addAll(overlayCenter.getQuads(state, side, rand, modelData, renderType));
        }
        if (connectionMask == null) return;
        for (Direction dir : GTUtil.DIRECTIONS) {
            if (PipeBlockEntity.isConnected(connectionMask, dir)) {
                BakedModel overlayArm = insulation.get(dir);
                if (overlayArm != null && (renderType == null ||
                        (state != null && overlayArm.getRenderTypes(state, rand, modelData).contains(renderType)))) {
                    quads.addAll(overlayArm.getQuads(state, side, rand, modelData, renderType));
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public TextureAtlasSprite getParticleIcon() {
        return parts.get(null).getParticleIcon();
    }

    @Override
    public @Nullable BlockEntityType<? extends PipeBlockEntity<?, ?>> getBlockEntityType() {
        return null;
    }

    @Override
    public void render(PipeBlockEntity<?, ?> blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {}
}
