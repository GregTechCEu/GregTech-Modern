package com.gregtechceu.gtceu.api.machine.mui;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;

public record MachineUIPage(IDrawable tabButtonIcon, Component pageName, PageFactory pageSupplier) {

    @FunctionalInterface
    public interface PageFactory {

        ParentWidget<?> buildPage(MachineUIPanel panel, MetaMachine machine, PosGuiData data, PanelSyncManager panelSyncManager,
                                  UISettings settings);
    }
}
