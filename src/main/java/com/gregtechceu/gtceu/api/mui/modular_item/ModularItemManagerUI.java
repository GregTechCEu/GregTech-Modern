package com.gregtechceu.gtceu.api.mui.modular_item;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.module.*;
import com.gregtechceu.gtceu.api.mui.GTGuiScreen;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.IUIHolder;
import brachy.modularui.api.drawable.IIcon;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.sync.*;
import brachy.modularui.widgets.*;
import brachy.modularui.widgets.layout.Flow;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ModularItemManagerUI implements IUIHolder<ModularItemUIFactory.ModularItemGuiData> {

    @Override
    public ModularPanel<?> buildUI(ModularItemUIFactory.ModularItemGuiData data, PanelSyncManager syncManager,
                                   UISettings settings) {
        ModularPanel<?> panel = new ModularPanel<>("modularItems")
                .size(284, 224)
                .background(GTGuiTextures.BACKGROUND);
        PagedWidget<?> pages = new PagedWidget<>().pos(52, 8).size(224, 208);
        pages.addPage(new TextWidget<>(Text.lang("gui.gtceu.modular_item_config.select")).textAlign(Alignment.CENTER)
                .width(216).horizontalCenter().verticalCenter());
        List<IPanelHandler> popouts = new ArrayList<>();
        ListWidget<ToggleButton, ?> armorList = new ListWidget<>();
        armorList.pos(8, 8).width(40).heightRelOffset(1, -8).childSeparator(IIcon.EMPTY_2PX.asIcon().height(6));
        for (int itemIndex = 0; itemIndex < data.items.size(); itemIndex++) {
            int pageIndex = itemIndex + 1;
            ItemStack stack = data.items.get(itemIndex);
            IModularItem modular = GTCapabilityHelper.getModularItem(stack);
            ToggleButton button = new ToggleButton().size(36)
                    .overlay(stack.isEmpty() ? Text.str("-") : new ItemDrawable(stack).asIcon().size(20))
                    .tooltipDynamic(tooltip -> {
                        tooltip.addFromItem(stack);
                        tooltip.autoUpdate(true);
                    })
                    .value(new BoolValue.Dynamic(() -> pages.getCurrentPageIndex() == pageIndex, selected -> {
                        if (!selected || modular == null) return;
                        popouts.forEach(IPanelHandler::closePanel);
                        pages.setPage(pageIndex);
                    }));
            armorList.child(button);
            Flow moduleList = Flow.col().size(224, 208).childPadding(2);
            moduleList.child(new TextWidget<>(Text.dynamic(stack::getHoverName))
                    .width(224).height(22).scale(0.75f));
            if (modular != null) {
                for (int slotIndex = 0; slotIndex < modular.getSlots().size(); slotIndex++) {
                    ModuleContext applied = modular.getModuleContextForSlot(slotIndex);
                    if (applied == null) continue;
                    int index = slotIndex;
                    String name = "item" + itemIndex + "_module" + index;
                    IPanelHandler handler = syncManager.syncedPanel(name, true,
                            (psm, h) -> createPanelForModule(psm, modular, index, pageIndex * 100 + index, name));
                    popouts.add(handler);
                    Flow row = Flow.row().width(224).coverChildrenHeight().marginBottom(2);
                    row.child(new ButtonWidget<>().expanded()
                            .overlay(Text.dynamic(() -> applied.getModule().getDisplayName(applied)).scale(0.75f))
                            .tooltipDynamic(tooltip -> GTMuiWidgets.addWrappedModuleDescription(tooltip,
                                    applied.getModule().getInfo()))
                            .onMousePressed((ctx, mouseButton) -> {
                                if (mouseButton != 0) return false;
                                for (IPanelHandler other : popouts) {
                                    if (other != handler) other.closePanel();
                                }
                                handler.togglePanel();
                                return true;
                            }));
                    IWidget shortSettings = applied.getModule().getShortSettings(applied, syncManager, 1_000_000 + pageIndex * 100 + index);
                    if (shortSettings != null) row.child(shortSettings);
                    row.child(new ItemDrawable(Items.BARRIER).asWidget()
                            .setEnabledIf(w -> !applied.getUpdated().getData().isEnabled())
                            .addTooltipLine(Text.lang("gui.gtceu.item_module.disabled")));
                    moduleList.child(row);
                }
                if (modular.getAllModuleInstances().isEmpty()) {
                    moduleList.child(new TextWidget<>(Text.lang("gui.gtceu.modular_item_config.no_modules")));
                }
            }
            pages.addPage(moduleList);
        }
        return panel.child(GTMuiWidgets.createTitleBar(null,
                Component.translatable("gui.gtceu.modular_item_config.title"), 284, GTGuiTextures.BACKGROUND))
                .child(armorList).child(pages);
    }

    private ModularPanel<?> createPanelForModule(PanelSyncManager psm, IModularItem modularItem, int index,
                                                 int settingsId,
                                                 String name) {
        ModuleContext initial = Objects.requireNonNull(modularItem.getModuleContextForSlot(index));
        ModuleContext appliedModule = new ModuleContext(initial.getAppliedTo(), modularItem, initial.getData()) {

            @Override
            public ModuleData getData() {
                return Objects.requireNonNull(modularItem.getData().getModuleDataForSlot(index));
            }

            @Override
            public <T extends ModuleData> T getData(Class<T> dataClass) {
                return dataClass.cast(getData());
            }
        };
        ItemModule module = appliedModule.getModule();
        ItemStack moduleItem = appliedModule.getData().getModuleItem();

        return new ModularPanel<>(name)
                .background(GTGuiTextures.BACKGROUND)
                .coverChildren()
                .closeOnOutOfBoundsClick(true)
                .child(Flow.col()
                        .margin(4)
                        .coverChildren()
                        .crossAxisAlignment(Alignment.CrossAxis.START)
                        .childIf(moduleItem == null || moduleItem.isEmpty(),
                                () -> new TextWidget<>(Text.dynamic(() -> module.getDisplayName(appliedModule)))
                                        .scale(0.75f)
                                        .horizontalCenter()
                                        .paddingBottom(2))
                        .childIf(moduleItem != null && !moduleItem.isEmpty(), () -> {
                            assert moduleItem != null;
                            return Flow.row()
                                    .coverChildren()
                                    .padding(4)
                                    .paddingLeft(0)
                                    .childPadding(4)
                                    .child(new ItemDisplayWidget().item(moduleItem))
                                    .child(Flow.col()
                                            .coverChildrenWidth()
                                            .childPadding(2)
                                            .heightRel(1)
                                            .child(new TextWidget<>(
                                                    Text.dynamic(() -> module.getDisplayName(appliedModule)))
                                                    .scale(0.75f)
                                                    .left(0))
                                            .child(new TextWidget<>(Text.dynamic(moduleItem::getHoverName))
                                                    .scale(0.6f)
                                                    .left(0)));
                        })
                        .children(module.getSettings(appliedModule, psm, settingsId)));
    }

    @Override
    public ModularScreen createScreen(ModularItemUIFactory.ModularItemGuiData data, ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }
}
