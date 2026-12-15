package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.common.cover.data.*;

import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.widgets.layout.Flow;

public class GTMuiCoverUtil {

    public static void addManualIORow(Flow column, EnumSyncValue<ManualIOMode> value) {
        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(ManualIOMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.MANUAL_IO_OVERLAY_IN)
                .build());
    }

    public static void addDistributionModeRow(Flow column, EnumSyncValue<DistributionMode> value) {
        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(DistributionMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.DISTRIBUTION_MODE_OVERLAY)
                .build());
    }

    public static void addFilterModeRow(Flow column, EnumSyncValue<FilterMode> value) {
        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(FilterMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.FILTER_MODE_OVERLAY)
                .build());
    }

    public static void addTransferModeRow(Flow column, EnumSyncValue<TransferMode> value) {
        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(TransferMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.TRANSFER_MODE_OVERLAY)
                .build());
    }

    public static void addVoidingModeRow(Flow column, EnumSyncValue<VoidingMode> value) {
        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(VoidingMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.VOIDING_MODES)
                .build());
    }
}
