package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.common.cover.data.*;
import com.gregtechceu.gtceu.utils.lang.LangUtil;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.widgets.layout.Flow;

public class GTMuiCoverUtil {

    public static void addManualIORow(Flow column, EnumSyncValue<ManualIOMode> value) {
        Component[] manualIODesc = {
                Component.translatable("cover.gtceu.manual_io_mode.description.0"),
                Component.translatable("cover.gtceu.manual_io_mode.description.1"),
                Component.translatable("cover.gtceu.manual_io_mode.description.2"),
        };
        column.child(new GTMuiWidgets.EnumRowBuilder<>(ManualIOMode.class)
                .value(value)
                .buttonTooltip((v, r) -> r.addLine(Component.translatable(v.getTooltip())))
                .overlay(16, GTGuiTextures.MANUAL_IO_OVERLAY_IN)
                .title(Text.comp(Component.translatable(ManualIOMode.getTitle())))
                .titleTooltip(manualIODesc)
                .build());
    }

    public static void addDistributionModeRow(Flow column, EnumSyncValue<DistributionMode> value) {
        Component[] distributionModeDesc = {
                Component.translatable("cover.gtceu.conveyor.distribution_mode.round_robin_global.0"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.round_robin_global.1"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.round_robin_prio.0"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.round_robin_prio.1"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.round_robin_prio.2"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.insert_first.0"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.insert_first.1"),
                Component.translatable("cover.gtceu.conveyor.distribution_mode.insert_first.2"),
        };
        column.child(new GTMuiWidgets.EnumRowBuilder<>(DistributionMode.class)
                .value(value)
                .buttonTooltip((v, r) -> r.addLine(Component.translatable(v.getTooltip())))
                .overlay(16, GTGuiTextures.DISTRIBUTION_MODE_OVERLAY)
                .title(Text.comp(Component.translatable(DistributionMode.getTitle())))
                .titleTooltip(distributionModeDesc)
                .build());
    }

    public static void addFilterModeRow(Flow column, EnumSyncValue<FilterMode> value) {
        Component[] filterModeDesc = {
                Component.translatable("cover.gtceu.manual_io_mode.description.0"),
                Component.translatable("cover.gtceu.manual_io_mode.description.1"),
                Component.translatable("cover.gtceu.manual_io_mode.description.2"),
        };
        column.child(new GTMuiWidgets.EnumRowBuilder<>(FilterMode.class)
                .value(value)
                .buttonTooltip((v, r) -> r.addLine(Component.translatable(v.getTooltip())))
                .overlay(16, GTGuiTextures.FILTER_MODE_OVERLAY)
                .title(Text.comp(Component.translatable(FilterMode.getTitle())))
                .titleTooltip(filterModeDesc)
                .build());
    }

    public static void addTransferModeRow(Flow column, EnumSyncValue<TransferMode> value) {
        Component[] transferModeDesc = LangUtil.getMultiLang("cover.gtceu.robot_arm.transfer_mode.description");
        column.child(new GTMuiWidgets.EnumRowBuilder<>(TransferMode.class)
                .value(value)
                .buttonTooltip((v, r) -> r.addLine(Component.translatable(v.getTooltip())))
                .overlay(16, GTGuiTextures.TRANSFER_MODE_OVERLAY)
                .title(Text.comp(Component.translatable(TransferMode.getTitle())))
                .titleTooltip(transferModeDesc)
                .build());
    }

    public static void addVoidingModeRow(Flow column, EnumSyncValue<VoidingMode> value) {

        column.child(GTMuiWidgets.EnumRowBuilder.fromDescriptiveEnum(VoidingMode.class)
                .value(value)
                .overlay(16, GTGuiTextures.VOIDING_MODES)
                .build()
                .marginTop(2));
    }
}
