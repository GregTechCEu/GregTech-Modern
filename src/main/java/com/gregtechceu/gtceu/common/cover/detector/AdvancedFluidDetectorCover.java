package com.gregtechceu.gtceu.common.cover.detector;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.cover.filter.Filter;
import com.gregtechceu.gtceu.api.cover.filter.FilterHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.lang.LangUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.utils.RedstoneUtil.computeLatchedRedstoneBetweenValues;
import static com.gregtechceu.gtceu.utils.RedstoneUtil.computeRedstoneBetweenValues;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AdvancedFluidDetectorCover extends FluidDetectorCover implements IMuiCover {

    private static final int DEFAULT_MIN = 64;
    private static final int DEFAULT_MAX = 512;
    @SaveField
    @Getter
    private int minValue, maxValue;

    @SaveField
    @SyncToClient
    @Getter
    private boolean isLatched;
    @SaveField
    @SyncToClient
    @Getter
    protected final FilterHandler<FluidStack> filterHandler;

    public AdvancedFluidDetectorCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);

        this.minValue = DEFAULT_MIN;
        this.maxValue = DEFAULT_MAX;

        filterHandler = new FilterHandler<>(this, FluidStack.class);
    }

    public void setLatched(boolean latched) {
        isLatched = latched;
        syncDataHolder.markClientSyncFieldDirty("isLatched");
    }

    @Override
    public List<ItemStack> getAdditionalDrops() {
        var list = super.getAdditionalDrops();
        if (!filterHandler.getFilterItem().isEmpty()) {
            list.add(filterHandler.getFilterItem());
        }
        return list;
    }

    @Override
    protected void update() {
        if (this.coverHolder.getOffsetTimer() % 20 != 0)
            return;

        Filter<FluidStack> filter = filterHandler.getFilter();
        IFluidHandler fluidHandler = getFluidHandler();
        if (fluidHandler == null)
            return;

        long storedFluid = 0;

        for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
            FluidStack content = fluidHandler.getFluidInTank(tank);

            if (!content.isEmpty() && filter.test(content))
                storedFluid += content.getAmount();
        }

        if (isLatched) {
            setRedstoneSignalOutput(computeLatchedRedstoneBetweenValues(storedFluid, maxValue, minValue,
                    isInverted(), redstoneSignalOutput));
        } else {
            setRedstoneSignalOutput(computeRedstoneBetweenValues(storedFluid, maxValue, minValue, isInverted()));
        }
    }

    public void setMinValue(int minValue) {
        this.minValue = Mth.clamp(minValue, 0, maxValue - 1);
        if (this.minValue < 0) this.minValue = 0;
    }

    public void setMaxValue(int maxValue) {
        this.maxValue = Math.max(maxValue, 0);
        setMinValue(this.getMinValue());
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////
    ///
    @Override
    public void createCoverUIRows(Flow column, SidedPosGuiData data, PanelSyncManager syncManager,
                                  UISettings settings) {
        var minValueSync = new IntSyncValue(this::getMinValue, this::setMinValue).allowC2S();
        var maxValueSync = new IntSyncValue(this::getMaxValue, this::setMaxValue).allowC2S();

        syncManager.syncValue("minValue", minValueSync);
        syncManager.syncValue("maxValue", maxValueSync);

        var buttonRow = coverUIRow()
                .child(new ToggleButton()
                        .value(new BooleanSyncValue(this::isInverted, this::setInverted).allowC2S())
                        .overlay(false, GTGuiTextures.OVERLAY_REDSTONE_OFF)
                        .overlay(true, GTGuiTextures.OVERLAY_REDSTONE_ON)
                        .tooltip(false, t -> {
                            t.addLine(Text.lang("cover.gtceu.detector_cover.redstone_output.normal"));
                            LangUtil.getListMultiLang("cover.gtceu.detector_cover.redstone_output.info")
                                    .forEach(l -> t.addLine(l.withStyle(ChatFormatting.GRAY)));
                        })
                        .tooltip(true, t -> {
                            t.addLine(Text.lang("cover.gtceu.detector_cover.redstone_output.inverted"));
                            LangUtil.getListMultiLang("cover.gtceu.detector_cover.redstone_output.info")
                                    .forEach(l -> t.addLine(l.withStyle(ChatFormatting.GRAY)));
                        }))
                .child(new ToggleButton()
                        .value(new BooleanSyncValue(this::isLatched, this::setLatched).allowC2S())
                        .overlay(false, GTGuiTextures.BUTTON_LOCK)
                        .overlay(true, GTGuiTextures.BUTTON_LOCK)
                        .tooltip(false, t -> {
                            t.addLine(Text.lang("cover.gtceu.advanced_detector.latch.disabled"));
                            LangUtil.getListMultiLang("cover.gtceu.advanced_detector.latch_info")
                                    .forEach(l -> t.addLine(l.withStyle(ChatFormatting.GRAY)));
                        })
                        .tooltip(true, t -> {
                            t.addLine(Text.lang("cover.gtceu.advanced_detector.latch.enabled"));
                            LangUtil.getListMultiLang("cover.gtceu.advanced_detector.latch_info")
                                    .forEach(l -> t.addLine(l.withStyle(ChatFormatting.GRAY)));
                        }));

        GTMuiWidgets.createFilterRow(buttonRow, filterHandler, data, syncManager, settings, w -> w
                .tooltip(r -> r.addLine(Component.translatable("cover.gtceu.detector_cover.filter_slot").withStyle(ChatFormatting.GRAY))));

        column.child(coverUIRow().child(Text.lang("cover.gtceu.advanced_fluid_detector.min").asWidget().width(50))
                .child(GTMuiWidgets.createIntInputWithButtons(minValueSync, () -> 0, this::getMaxValue).width(110)))
                .child(coverUIRow().child(Text.lang("cover.gtceu.advanced_fluid_detector.max").asWidget().width(50))
                        .child(GTMuiWidgets.createIntInputWithButtons(maxValueSync, () -> 0, () -> Integer.MAX_VALUE)
                                .width(110)))
                .child(buttonRow);
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        super.copyConfig(tag);
        tag.putInt("min", minValue);
        tag.putInt("max", maxValue);
        tag.putBoolean("latched", isLatched);
        tag.put("filter", filterHandler.getFilterItem().save(coverHolder.getLevel().registryAccess()));
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        setMinValue(tag.getInt("min"));
        setMaxValue(tag.getInt("max"));
        setLatched(tag.getBoolean("latched"));
        filterHandler.setFilterItem(ItemStack.parse(coverHolder.getLevel().registryAccess(), tag.getCompound("filter"))
                .orElse(ItemStack.EMPTY));
        super.pasteConfig(player, tag);
    }
}
