package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.sync.*;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.dynamic.DynamicHandler;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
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

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import brachy.modularui.drawable.UITexture;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Color;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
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
    /**
     * If buttons to access the cover UIs should be shown on the side of the machine panel.
     */
    private boolean showCovers = true;
    /**
     * If the machine in-world preview tab should be added.
     */
    private boolean hasPreviewWidget = true;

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
        if (hasPreviewWidget) {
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

        if (showCovers) {
            attachCoverSideButtons(panel, data, syncManager, settings);
        }

        return panel;
    }

    private void attachCoverSideButtons(MachineUIPanel machinePanel, PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        MachineCoverContainer coverContainer = machine.getCoverContainer();

        for (Direction direction: new Direction[] {Direction.UP}) {

            AtomicReference<@Nullable IPanelHandler> panelHandler = new AtomicReference<>();
            AtomicReference<@Nullable CoverBehavior> currentCover = new AtomicReference<>();

            syncManager.registerSyncedAction("recreate_cover_config_panel", buf -> {
                if (!buf.readBoolean()) {
                    panelHandler.set(null);
                    return;
                }

                panelHandler.set(syncManager.syncedPanel(
                        "cover_gui_" + direction.getSerializedName() + buf.readInt(), true,
                        (sm, sh) -> {
                            var cover = coverContainer.getCoverAtSide(direction);
                            if (cover instanceof IMuiCover muiCover) {
                                return muiCover.buildUI(new SidedPosGuiData(data.getPlayer(), data.getBlockPos(), cover.attachedSide), sm, settings)
                                        .closeOnOutOfBoundsClick(true);
                            }
                            // This shouldn't happen
                            return new ModularPanel<>("cover_" + direction + "_empty");
                        }));
            });

            DynamicHandler coverButtonHandler = new DynamicHandler()
                    .widgetProvider(() -> {
                        var cover = coverContainer.getCoverAtSide(direction);
                        if (!(cover instanceof IMuiCover)) return new EmptyWidget();

                        return new ButtonWidget<>()
                                .overlay(new ItemDrawable(cover.getAttachItem()).asIcon().size(14))
                                .tooltip(r -> {
                                    r.addLine(cover.getAttachItem().getHoverName());
                                    r.addLine(
                                            Component.translatable("gui.gtceu.cover.direction",
                                                            Component.translatable("gtceu.direction.tooltip." + cover.attachedSide.getSerializedName()))
                                                    .withStyle(ChatFormatting.DARK_PURPLE));
                                })
                                .onMousePressed((context, button) -> {
                                    var selectedPanel = panelHandler.get();
                                    if (selectedPanel != null) selectedPanel.togglePanel();
                                    return true;
                                });
                    });

            machinePanel.getLeftConfiguratorPanel().child(new DynamicWidget<>()
                    .clientOnlyHandler(coverButtonHandler)
                    .onUpdateListener(w -> {
                        var newCover = coverContainer.getCoverAtSide(direction);
                        if (currentCover.get() != coverContainer.getCoverAtSide(direction)) {
                            currentCover.set(coverContainer.getCoverAtSide(direction));
                            var selectedPanel = panelHandler.get();
                            if (selectedPanel != null) selectedPanel.closePanel();
                            coverButtonHandler.notifyUpdate();
                            syncManager.callSyncedAction("recreate_cover_config_panel", buf -> {
                                buf.writeBoolean(newCover != null);
                                if (newCover != null) buf.writeInt(newCover.hashCode());
                            });
                        }
                    })
                    .setEnabledIf($ -> coverContainer.getCoverAtSide(direction) instanceof IMuiCover));
        }
    }

    public static MachineUIPanelBuilder panelBuilder(MetaMachine machine) {
        return new MachineUIPanelBuilder(machine);
    }

    public static MachineUIPanelBuilder defaultSteamMachinePanelBuilder(MetaMachine machine) {
        return new MachineUIPanelBuilder(machine).addDefaultConfigurators(false)
                .addTraitConfigurators(false);
    }
}
