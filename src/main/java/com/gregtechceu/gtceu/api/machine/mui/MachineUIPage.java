package com.gregtechceu.gtceu.api.machine.mui;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import java.util.function.BiFunction;

public record MachineUIPage(IDrawable tabButtonIcon, BiFunction<MetaMachine, PanelSyncManager, ParentWidget<?>> pageSupplier) {
}
