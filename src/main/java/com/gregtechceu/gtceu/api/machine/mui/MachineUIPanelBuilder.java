package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.drawable.GuiTextures;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.steam.SimpleSteamMachine;
import com.gregtechceu.gtceu.api.machine.trait.feature.IAttachConfiguratorsTrait;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.common.mui.widgets.SteamDialWidget;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;

import brachy.modularui.drawable.UITexture;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.DoubleSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Accessors(fluent = true)
@Setter
public class MachineUIPanelBuilder {

    /**
     * Should the GregTech logo be drawn in the bottom right corner of the panel.
     */
    private boolean drawGTLogo = false;
    /**
     * The texture to use for the GregTech logo.
     */
    private UITexture gtLogoTexture = GTGuiTextures.GREGTECH_LOGO;
    /**
     * Should the player inventory be attached to the bottom of the panel.
     */
    private boolean attachInventory = true;
    /**
     * Should a fancy title bar be created for this panel.
     */
    private boolean addTitleBar = true;
    /**
     * If machine traits should be allowed to attach configurators to the sides of the panel.
     */
    private boolean addTraitConfigurators = true;
    /**
     * If the default configurators (circuit slot, battery slot, power button) should be added to this machine, provided
     * the machine supports them.
     */
    private boolean addDefaultConfigurators = true;

    private boolean hasEIOWidget = true;

    private final MetaMachine machine;

    private final List<MachineUIPage> pages = new ArrayList<>();

    @Getter
    private Consumer<Flow> leftConfigurators = (f) -> {};
    @Getter
    private Consumer<Flow> rightConfigurators = (f) -> {};
    private Consumer<ParentWidget<?>> mainContents = (p) -> {};

    protected MachineUIPanelBuilder(MetaMachine machine) {
        this.machine = machine;
    }

    /**
     * Adds a page to the machine UI
     */
    public MachineUIPanelBuilder uiPage(MachineUIPage page) {
        pages.add(page);
        return this;
    }

    public MachineUIPanel build(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        if (hasEIOWidget) {
            pages.add(0, new MachineUIPage(GuiTextures.GEAR, MachineInWorldPreview::new));
        }

        var panel = new MachineUIPanel(machine, data, syncManager, settings, attachInventory, addTitleBar, drawGTLogo,
                gtLogoTexture, pages);

        var attachLeft = panel.getLeftConfiguratorPanel();
        var attachRight = panel.getRightConfiguratorPanel();
        var attachMain = panel.getMainContents();

        if (addDefaultConfigurators) {
            if (machine instanceof WorkableMultiblockMachine workableMultiblockMachine) {
                attachRight.child(GTMuiWidgets.createPowerButton(workableMultiblockMachine));

                if (machine.getDefinition().getRecipeModifier() instanceof RecipeModifierList rml &&
                        Arrays.stream(rml.getModifiers()).anyMatch(m -> m == GTRecipeModifiers.BATCH_MODE) &&
                        machine instanceof WorkableElectricMultiblockMachine workableElectric) {
                    attachRight.child(GTMuiWidgets.createBatchModeButton(workableElectric));
                }

                attachRight.child(GTMuiWidgets.createVoidingButton(workableMultiblockMachine));

                if (machine.getDefinition().getRecipeTypes().length > 1 &&
                        machine instanceof WorkableElectricMultiblockMachine workableMachine) {
                    attachRight.child(GTMuiWidgets.createRecipeTypeButton(workableMachine, syncManager));
                }

            } else {
                if (machine instanceof IControllable controllable) {
                    attachRight.child(GTMuiWidgets.createPowerButton(controllable));
                }
                if (machine instanceof IDistinctPart distinctPart) {
                    attachRight.childIf(distinctPart.supportsDistinct(),
                            () -> GTMuiWidgets.createDistinctnessButton(distinctPart));
                }
            }
        }

        leftConfigurators.accept(attachLeft);
        rightConfigurators.accept(attachRight);
        mainContents.accept(attachMain);

        if (addTraitConfigurators) {
            for (var attachConfiguratorsTrait : machine.getTraitHolder()
                    .getTraitsByInterface(IAttachConfiguratorsTrait.class)) {
                attachConfiguratorsTrait.attachLeftConfigurators(attachLeft, panel, syncManager);
                attachConfiguratorsTrait.attachRightConfigurators(attachRight, panel, syncManager);
            }
        }

        if (machine instanceof SimpleSteamMachine steamMachine) {
            IntSyncValue steamAmount = syncManager.getOrCreateSyncHandler("steamTank", IntSyncValue.class,
                    () -> new IntSyncValue(() -> steamMachine.steamTank.getFluidInTank(0).getAmount()));
            IntSyncValue steamCapacity = syncManager.getOrCreateSyncHandler("steamCapacity", IntSyncValue.class,
                    () -> new IntSyncValue(() -> steamMachine.steamTank.getTankCapacity(0)));

            DoubleSyncValue steamProgress = syncManager.getOrCreateSyncHandler("steamTankRatio", DoubleSyncValue.class,
                    () -> new DoubleSyncValue(() -> steamMachine.steamTank.getFluidInTank(0).getAmount() /
                            (float) steamMachine.steamTank.getTankCapacity(0)));
            final int dialWidth = 4;
            final int dialHeight = 12;
            UITexture background = steamMachine.isHighPressure() ? GTGuiTextures.STEAM_DIAL_STEEL :
                    GTGuiTextures.STEAM_DIAL_BRONZE;
            attachMain.child(new ParentWidget<>()
                    .child(background.asWidget()
                            .size(32, 32)
                            .tooltipAutoUpdate(true)
                            .tooltipDynamic(r -> r.addLine(Component.translatable("gtceu.multiblock.steam.steam_stored",
                                    FormattingUtil.formatNumbers(steamAmount.getIntValue()),
                                    FormattingUtil.formatNumbers(steamCapacity.getIntValue())))))
                    .child(new SteamDialWidget(steamProgress)
                            .setMinAngle((float) Math.PI)
                            .setMaxAngle((float) 0.0f)
                            .setColor(Color.BLACK.brighterSafe(4))
                            .asWidget().decoration()

                            .size(dialHeight, dialWidth)
                            .left(16)
                            .top(16)
                            .tooltipAutoUpdate(true)
                            .tooltipDynamic(r -> r.addLine(Component.translatable("gtceu.multiblock.steam.steam_stored",
                                    FormattingUtil.formatNumbers(steamAmount.getIntValue()),
                                    FormattingUtil.formatNumbers(steamCapacity.getIntValue())))))
                    .leftRel(0.0f).left(-36).top(4)
                    .excludeAreaInRecipeViewer());
        }

        for (var cover : machine.getCoverContainer().getCovers()) {
            GTMuiWidgets.createCoverWidget(attachLeft, cover,
                    new SidedPosGuiData(data.getPlayer(), data.getBlockPos(), cover.attachedSide), syncManager,
                    settings);
        }

        return panel;
    }

    public static MachineUIPanelBuilder panelBuilder(MetaMachine machine) {
        return new MachineUIPanelBuilder(machine);
    }

    public static MachineUIPanelBuilder defaultSteamMachinePanelBuilder(MetaMachine machine) {
        return new MachineUIPanelBuilder(machine).addDefaultConfigurators(false)
                .addTraitConfigurators(false);
    }
}
