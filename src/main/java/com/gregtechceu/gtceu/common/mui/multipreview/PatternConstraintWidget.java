package com.gregtechceu.gtceu.common.mui.multipreview;

import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import brachy.modularui.api.GuiAxis;
import brachy.modularui.value.IntValue;
import brachy.modularui.value.StringValue;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import lombok.Getter;

import java.util.List;

public class PatternConstraintWidget extends Flow {

    @Getter
    private final MultiblockSchemaInfo multiblockSchemaInfo;
    @Getter
    private final Runnable refreshCallback;

    public PatternConstraintWidget(StructurePattern pattern, MultiblockSchemaInfo info, Runnable refreshCallback) {
        super(GuiAxis.Y);
        coverChildren(0);

        this.multiblockSchemaInfo = info;
        this.refreshCallback = refreshCallback;

        if (pattern instanceof BlockPattern blockPattern) {
            createSliceMenu(blockPattern);
        } else if (pattern instanceof ExpandablePattern expandablePattern) {
            createConstraintMenu(expandablePattern);
        }
    }

    private void createConstraintMenu(ExpandablePattern pattern) {
        if (pattern.getBoundsConstraints() == null) {
            return;
        }
        List<IntIntPair> constraints = pattern.getBoundsConstraints().apply();
        Flow topRow = Flow.row()
                .coverChildren();
        Flow bottomRow = Flow.row()
                .coverChildren();

        for (int i = 0; i < constraints.size(); i++) {
            IntIntPair value = constraints.get(i);
            if (value.leftInt() != value.rightInt()) {
                final int index = i;
                IntValue.Dynamic syncValue = new IntValue.Dynamic(
                        () -> this.getMultiblockSchemaInfo().getUserDimensions().getInt(index), v -> {
                            int oldValue = this.getMultiblockSchemaInfo().getUserDimensions().getInt(index);
                            if (oldValue == v) return;
                            this.getMultiblockSchemaInfo().getUserDimensions().set(index, v);
                            refreshCallback.run();
                        });

                var textField = new TextFieldWidget() {

                    @Override
                    public boolean onMouseScrolled(double deltaX, double deltaY) {
                        int inc = (int) deltaY;
                        int val = Mth.clamp(syncValue.getIntValue() + inc, value.leftInt(),
                                value.rightInt());
                        syncValue.setIntValue(val);
                        return true;
                    }
                };

                textField
                        .setNumbers(value.leftInt(), value.rightInt())
                        .tooltipDynamic(r -> {
                            r.addLine(RelativeDirection.VALUES[index].getDescription());
                            r.addLine(Component.translatable("gui.gtceu.multi_preview.constraint_range",
                                    value.leftInt(), value.rightInt()));
                        })
                        .value(new StringValue.Dynamic(() -> String.valueOf(syncValue.getIntValue()),
                                s -> syncValue.setIntValue(Mth.clamp(Integer.parseInt(s), value.leftInt(), value.rightInt()))));

                (i < 3 ? topRow : bottomRow).child(textField.width(20));
            }
        }

        child(topRow);
        child(bottomRow);
    }

    private void createSliceMenu(BlockPattern blockPattern) {
        int repeatSliceIndex = 0;
        for (var patternSlice : blockPattern.getSlices()) {
            if (patternSlice.getMinRepeats() == 1 && patternSlice.getMaxRepeats() == 1) {
                repeatSliceIndex++;
                continue;
            }
            if (!this.multiblockSchemaInfo.getUserSliceRepeats().containsKey(repeatSliceIndex)) {
                this.multiblockSchemaInfo.getUserSliceRepeats().put(repeatSliceIndex, patternSlice.getMinRepeats());
            }
            if (patternSlice.getMinRepeats() != patternSlice.getMaxRepeats()) {
                final int index = repeatSliceIndex;
                IntValue.Dynamic syncValue = new IntValue.Dynamic(() -> {
                    if (!this.multiblockSchemaInfo.getUserSliceRepeats().containsKey(index)) return 0;
                    return this.multiblockSchemaInfo.getUserSliceRepeats().get(index);
                }, v -> {
                    int oldValue = this.multiblockSchemaInfo.getUserSliceRepeats().getOrDefault(index, 0);
                    if (oldValue == v) return;
                    this.multiblockSchemaInfo.getUserSliceRepeats().put(index, v);
                    refreshCallback.run();
                });

                var textField = new TextFieldWidget() {

                    @Override
                    public boolean onMouseScrolled(double deltaX, double deltaY) {
                        int inc = (int) deltaY;
                        int val = Mth.clamp(syncValue.getIntValue() + inc, patternSlice.getMinRepeats(),
                                patternSlice.getMaxRepeats());
                        syncValue.setIntValue(val);
                        return true;
                    }
                };

                textField.value(new StringValue.Dynamic(syncValue::getStringValue, syncValue::setStringValue));

                child(textField.width(20)
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.constraint_range",
                                patternSlice.getMinRepeats(), patternSlice.getMaxRepeats())))
                        .setNumbers(patternSlice.getMinRepeats(), patternSlice.getMaxRepeats()));
            }
            repeatSliceIndex++;
        }
    }
}
