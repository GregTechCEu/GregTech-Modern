package com.gregtechceu.gtceu.api.machine.mui;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.theme.ThemeAPI;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MachineUIPanel extends ModularPanel<MachineUIPanel> {

    public static final int DEFAULT_CONTENT_WIDTH = 168;
    public static final int DEFAULT_CONTENT_HEIGHT = 76;

    @Getter
    private final MetaMachine machine;
    @Getter
    protected final Flow leftConfiguratorPanel, rightConfiguratorPanel;
    @Getter
    protected final @Nullable Flow tabTogglePanel;
    @Getter
    protected final ParentWidget<?> mainContents;

    protected final ParentWidget<?>[] pages;
    protected final IDrawable[] pageButtonTextures;
    protected int selectedPage = -1;

    public MachineUIPanel(MetaMachine machine, PosGuiData data, PanelSyncManager syncManager, UISettings settings,
                          boolean attachPlayerInventory,
                          boolean addTitleBar, boolean drawGTLogo, UITexture gtLogoTexture, List<MachineUIPage> pages) {
        super(machine.getDefinition().getId().getPath());
        this.machine = machine;

        UITexture themeBackground = null;
        if (!machine.getDefinition().getThemeId().equals(ThemeAPI.DEFAULT_ID)) {
            themeBackground = (UITexture) ThemeAPI.INSTANCE.getTheme(machine.getDefinition().getThemeId())
                    .getPanelThemeEntry()
                    .theme().getBackground();
        }

        if (themeBackground == null) {
            themeBackground = (UITexture) ThemeAPI.INSTANCE.getTheme(settings.getTheme()).getPanelThemeEntry()
                    .theme().getBackground();
        }

        if (themeBackground == null) themeBackground = GTGuiTextures.BACKGROUND;

        leftConfiguratorPanel = createLeftConfiguratorPanel(themeBackground);
        rightConfiguratorPanel = createRightConfiguratorBackground(themeBackground);

        this.pageButtonTextures = pages.stream().map(MachineUIPage::tabButtonIcon).toArray(IDrawable[]::new);
        this.pages = pages.stream().map(v -> v.pageSupplier().buildPage(this, machine, data, syncManager, settings))
                .toArray(ParentWidget[]::new);

        if (!pages.isEmpty()) {
            tabTogglePanel = createTabButtonPanel(themeBackground);
        } else {
            tabTogglePanel = null;
        }

        Flow panelContents = Flow.col().coverChildren().collapseDisabledChildren();
        panelContents.margin(4);
        mainContents = new ParentWidget<>()
                .coverChildren(DEFAULT_CONTENT_WIDTH, DEFAULT_CONTENT_HEIGHT)
                .setEnabledIf(v -> selectedPage == -1);

        panelContents.child(mainContents);

        for (int i = 0; i < this.pages.length; i++) {
            var page = this.pages[i];
            int finalI = i;
            page.setEnabledIf(w -> selectedPage == finalI);
            panelContents.child(page);
        }

        if (attachPlayerInventory) {
            panelContents.childPadding(2);
            var inventory = SlotGroupWidget.playerInventory((index, slot) -> slot)
                    .marginTop(1)
                    .marginBottom(3);
            panelContents.child(inventory);
        }

        if (addTitleBar) {
            child(GTMuiWidgets.createTitleBar(machine.getDefinition(), 172).decoration());
        }

        if (drawGTLogo) {
            mainContents.child(new IDrawable.DrawableWidget(gtLogoTexture)
                    .right(4).bottom(3).decoration());
        }

        coverChildren();
        child(leftConfiguratorPanel);
        if (tabTogglePanel != null) child(tabTogglePanel);
        child(rightConfiguratorPanel);
        child(createInfoButton());
        child(panelContents);
    }

    private Flow createTabButtonPanel(UITexture themeBackground) {
        var tabs = Flow.col()
                .coverChildren()
                .rightRel(1.0f)
                .padding(4, 2, 4, 4)
                .top(4)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .childPadding(2)
                .excludeAreaInRecipeViewer()
                .background(themeBackground.getSubArea(0f, 0f, 0.75f, 1.0f))
                .decoration();

        for (int i = 0; i < pages.length; i++) {
            int finalI = i;
            tabs.child(new ToggleButton()
                    .value(new BoolValue.Dynamic(
                            () -> selectedPage == finalI,
                            (b) -> {
                                if (b) selectedPage = finalI;
                                else selectedPage = -1;
                            }))
                    .size(16)
                    .overlay(pageButtonTextures[i]));
        }
        return tabs;
    }

    private Flow createLeftConfiguratorPanel(UITexture themeBackground) {
        return Flow.col()
                .coverChildren()
                .collapseDisabledChildren()
                .rightRel(1.0f)
                .reverseLayout(true)
                .padding(4, 2, 4, 4)
                .bottom(16)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .childPadding(2)
                .excludeAreaInRecipeViewer()
                .background(themeBackground.getSubArea(0f, 0f, 0.75f, 1.0f))
                .setEnabledIf(f -> !f.getChildren().isEmpty() || f.getChildren().stream().noneMatch(IWidget::isEnabled))
                .decoration();
    }

    private Flow createRightConfiguratorBackground(UITexture themeBackground) {
        return Flow.col()
                .coverChildren()
                .collapseDisabledChildren()
                .leftRel(1.0f)
                .reverseLayout(true)
                .padding(2, 4, 4, 4)
                .bottom(16)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .childPadding(2)
                .excludeAreaInRecipeViewer()
                .background(themeBackground.getSubArea(0.25f, 0f, 1.0f, 1.0f))
                .setEnabledIf(f -> !f.getChildren().isEmpty() || f.getChildren().stream().noneMatch(IWidget::isEnabled))
                .decoration();
    }

    private Flow createInfoButton() {
        return Flow.col()
                .coverChildren()
                .leftRel(1.0f)
                .reverseLayout(true)
                .padding(2, 0, 0, 0)
                .top(2)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .childPadding(2)
                .excludeAreaInRecipeViewer()
                .setEnabledIf(f -> !f.getChildren().isEmpty())
                .decoration()
                .child(GTGuiTextures.INFO.asWidget().tooltip(t -> {
                    List<Component> lines = new ArrayList<>();
                    lines.add(machine.getDefinition().asStack().getHoverName());
                    machine.getDefinition().getTooltip().addTooltips(machine.getDefinition().asStack(), machine.getLevel(), lines,
                            TooltipFlag.NORMAL);
                    lines.forEach(t::addLine);
                }));
    }
}
