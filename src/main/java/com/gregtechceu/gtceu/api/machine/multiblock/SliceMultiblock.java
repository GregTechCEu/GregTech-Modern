package com.gregtechceu.gtceu.api.machine.multiblock;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.CycleButtonWidget;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SliceMultiblock extends WorkableElectricMultiblockMachine {

    @Getter
    private int multiTier = 0;

    public void setMultiTier(int tier) {
        this.multiTier = tier;
        checkAndFormStructure();
    }

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SliceMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public Map<String, StructurePattern> getStructurePatterns() {
        return super.getStructurePatterns();
    }

    @Override
    public void formStructure(@NotNull String substructureName) {
        super.formStructure(substructureName);
        var patternState = getPatternState(substructureName);
    }

    @Override
    public void invalidateStructure(String name) {
        super.invalidateStructure(name);
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings) {
        var tierSyncField = syncManager.getOrCreateSyncHandler("tier", IntSyncValue.class,
                () -> new IntSyncValue(this::getMultiTier, this::setMultiTier)).allowC2S();
        mainWidget.child(
                new CycleButtonWidget()
                        .stateCount(3)
                        .value(tierSyncField));
    }
}
