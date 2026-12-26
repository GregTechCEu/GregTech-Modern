package com.gregtechceu.gtceu.api.machine.multiblock;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.CycleButtonWidget;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.multiblock.error.SimplePatternError;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.integration.map.ButtonState;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import org.jetbrains.annotations.NotNull;

public class SliceMultiblock extends WorkableElectricMultiblockMachine {
    @Getter
    private int multiTier = 0;

    public void setMultiTier(int tier) {
        this.multiTier = tier;

        if (multiTier == 1) {
            structurePatterns.put(this.getDefinition(), DEFAULT_STRUCTURE, MultiblockPatternBuilder.start()
                    .slice("ACA")
                    .where('C', Predicates.controller(this.getDefinition()))
                    .where('A', Predicates.blocks(Blocks.COBBLESTONE))
                    .build());
        } else if (multiTier == 2) {
            structurePatterns.put(this.getDefinition(), DEFAULT_STRUCTURE, MultiblockPatternBuilder.start()
                    .slice("ACA")
                    .where('C', Predicates.controller(this.getDefinition()))
                    .where('A', Predicates.blocks(Blocks.DIRT))
                    .build());
        }

        checkAndFormStructure();
    }

    public SliceMultiblock(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public SliceMultiblock(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public IBlockPattern getDefaultStructurePattern() {


        return super.getDefaultStructurePattern();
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
