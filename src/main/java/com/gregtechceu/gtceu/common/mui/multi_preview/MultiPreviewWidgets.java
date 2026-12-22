package com.gregtechceu.gtceu.common.mui.multi_preview;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.Icon;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class MultiPreviewWidgets {

    public static IWidget createCurrentErrorWidget(MultiblockSchemaInfo info) {
        var schema = info.getMapSchema();
        var controllerPos = schema.getControllerPos();
        if (schema.getLevel().getBlockEntity(controllerPos) instanceof MultiblockControllerMachine controller) {
            if (controller.isFormed()) {
                return new EmptyWidget();
            }
            return new Icon(GuiTextures.EXCLAMATION).asWidget()
                    .tooltip(r -> {
                        var patternState = controller
                                .getPatternState(MultiblockControllerMachine.DEFAULT_STRUCTURE);
                        if (!patternState.hasErrors()) return;
                        Flow col = Flow.col();
                        for (var error : patternState.getErrors()) {
                            error.getPatternErrorUIModifier().apply(col);
                        }
                        col.getChildren().forEach(child -> {
                            if (child instanceof IDrawable drawableChild) r.addDrawableLine(drawableChild);
                            else if (child instanceof TextWidget<?> textWidget) r.addLine(textWidget.getKey());
                        });
                    });
        }
        return new EmptyWidget();
    }

    public static ButtonWidget<?> createLayerButtonWidget(IntSupplier yLevelGetter, IntConsumer yLevelSetter,
                                                          MultiblockSchemaInfo multiblockSchemaInfo,
                                                          Runnable refreshSchema, Runnable notifyHandlers) {
        return new ButtonWidget<>()
                .overlay(new DynamicDrawable(() -> Text.dynamic(
                        () -> Component
                                .literal(yLevelGetter.getAsInt() == Integer.MAX_VALUE ? "A" : String.valueOf(yLevelGetter.getAsInt())))
                        .asIcon()))
                .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.layer_selection")))
                .size(20)
                .onMousePressed((c, b) -> {
                    var bounds = multiblockSchemaInfo.getMapSchema().getBounds();
                    int min = bounds.getFirst().getY();
                    int max = bounds.getSecond().getY();

                    int yLevel = yLevelGetter.getAsInt();

                    if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                        if (yLevel == Integer.MAX_VALUE) yLevel = min - 1;
                        yLevel += 1;
                    } else if (b == InputConstants.MOUSE_BUTTON_RIGHT) {
                        if (yLevel == Integer.MAX_VALUE) yLevel = max;
                        yLevel -= 1;
                    } else if (b == InputConstants.MOUSE_BUTTON_MIDDLE) {
                        yLevel = Integer.MAX_VALUE;
                    }
                    if (yLevel >= max) {
                        yLevel = Integer.MAX_VALUE;
                    }
                    if (yLevel < min) {
                        yLevel = Integer.MAX_VALUE;
                    }
                    yLevelSetter.accept(yLevel);
                    refreshSchema.run();

                    Reference2IntMap<Block> newBlockCounts = new Reference2IntOpenHashMap<>();
                    for (var entry : multiblockSchemaInfo.getStructureBlocks().entrySet()) {
                        if (entry.getKey().getY() <= yLevel) {
                            newBlockCounts.merge(entry.getValue().getBlockState().getBlock(), 1, Integer::sum);
                        }
                    }
                    multiblockSchemaInfo.setBlockCounts(newBlockCounts);
                    notifyHandlers.run();
                    return true;
                });
    }
}
