package com.gregtechceu.gtceu.api.multiblock.predicates;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockPreviewWidget;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

class TestablePredicate extends BasePredicate {

    private final ErrorHandler onError;
    private final List<BlockInfo> candidates;
    private final @Nullable Consumer<StringBuilder> contents;
    private final String name;
    private final Predicate<PredicateContext> predicate;

    /**
     * @param name       The debug name
     * @param predicate  The predicate function for being a valid block state or tile entity in a pattern
     * @param candidates The qualifying blocks or item stacks valid in this predicate based on information from
     *                   either the
     *                   {@link com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior#use(Item, Level, Player, InteractionHand)
     *                   Terminal Auto-Builder},
     *                   {@link com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer#draw(PoseStack, MultiBufferSource.BufferSource, Camera, RenderLevelStageEvent.Stage, float)
     *                   In-world Preview} or
     *                   {@link MultiblockPreviewWidget#MultiblockPreviewWidget(MultiblockMachineDefinition definition, MultiblockSchemaInfo schemaInfo, int width,int height)
     *                   recipe viewer preview}
     */
    TestablePredicate(String name, Predicate<PredicateContext> predicate,
                      List<BlockInfo> candidates,
                      @Nullable Consumer<StringBuilder> contents,
                      ErrorHandler onError) {
        this.name = name;
        this.predicate = predicate;
        this.candidates = candidates.stream()
                .sorted(Comparator.comparingInt(v -> Block.BLOCK_STATE_REGISTRY.getId(v.getBlockState()))).toList();

        this.contents = contents;
        this.onError = onError;
    }

    /// @param root the top-most multi predicate for this multi predicate
    /// @return a list of components to be displayed while hovering over a block in the Multiblock Preview
    @Override
    public List<Component> getRecipeViewerTooltips(MultiPredicate root) {
        List<Component> tooltips = new ArrayList<>(this.getAdditionalTooltips());
        int minCount = getMinCount();
        int maxCount = getMaxCount();
        if (minCount == maxCount && maxCount != -1) {
            tooltips.add(Component.translatable("multiblock.gtceu.predicate.count.exact", minCount)
                    .withStyle(ChatFormatting.RED));
        } else if (minCount != maxCount && minCount != -1 && maxCount != -1) {
            tooltips.add(Component.translatable("multiblock.gtceu.predicate.count.range", minCount, maxCount)
                    .withStyle(ChatFormatting.RED));
        } else {
            if (minCount > 0) {
                tooltips.add(Component.translatable("multiblock.gtceu.predicate.limit_min", minCount)
                        .withStyle(ChatFormatting.RED));
            }
            if (maxCount != -1) {
                tooltips.add(Component.translatable("multiblock.gtceu.predicate.limit_max", maxCount)
                        .withStyle(ChatFormatting.RED));
            }
        }
        if (root.isSingle()) {
            tooltips.add(Component.translatable("multiblock.gtceu.predicate.single"));
        }
        if (root.hasAir()) {
            tooltips.add(Component.translatable("multiblock.gtceu.predicate.replaceable_air")
                    .withStyle(ChatFormatting.GOLD));
        }
        return tooltips;
    }

    @Override
    public void onError(PredicateContext ctx) {
        this.onError.appendError(ctx, this);
    }

    @Override
    public boolean test(PredicateContext ctx) {
        return this.predicate.test(ctx);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TestablePredicate that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(contents, that.contents) &&
                Objects.equals(name, that.name) &&
                Objects.equals(predicate, that.predicate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contents, name, predicate);
    }

    @Override
    public BasePredicate copy() {
        TestablePredicate copy = new TestablePredicate(this.name, this.predicate, this.candidates, this.contents,
                this.onError);
        copyTo(copy);
        return copy;
    }

    @Override
    public List<BlockInfo> getCandidates() {
        return this.candidates;
    }

    @Override
    public String getTypeName() {
        return this.name;
    }

    @Override
    protected void appendContents(StringBuilder builder) {
        if (this.contents != null) {
            this.contents.accept(builder);
        }
    }
}
