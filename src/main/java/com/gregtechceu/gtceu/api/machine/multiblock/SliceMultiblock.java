package com.gregtechceu.gtceu.api.machine.multiblock;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.state.BlockPatternState;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;

import java.util.List;
import java.util.StringJoiner;

public class SliceMultiblock extends WorkableElectricMultiblockMachine {

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SliceMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    private String getSliceCounts() {
        var slices = ((BlockPatternState) this.getDefaultPatternState()).getPatternSlices();
        var joiner = new StringJoiner(", ");
        for (var slice : slices) {
            joiner.add(String.valueOf(slice.getActualRepeats()));
        }
        return joiner.toString();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        BooleanSyncValue isFormed = syncManager.getOrCreateSyncHandler("isFormed", BooleanSyncValue.class,
                () -> new BooleanSyncValue(this::isFormed));
        StringSyncValue sliceNumbers = syncManager.getOrCreateSyncHandler("sliceCountString", StringSyncValue.class,
                () -> new StringSyncValue(this::getSliceCounts));
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(Text.dynamic(() -> Component.literal("Total slices: " + sliceNumbers.getStringValue())).asWidget()
                .setEnabledIf($ -> isFormed.getBoolValue()));
        return widgets;
    }
}
