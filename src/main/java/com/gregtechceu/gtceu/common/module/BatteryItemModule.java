package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.armor.ModularArmorItem;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import com.gregtechceu.gtceu.api.item.component.ElectricStats;
import com.gregtechceu.gtceu.api.item.module.*;
import com.gregtechceu.gtceu.api.item.module.ui.ItemModuleSettingsBuilder;
import com.gregtechceu.gtceu.utils.GTStringUtils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.DoubleSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.SyncHandlers;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BatteryItemModule extends CapabilityProviderItemModule<IElectricItem> implements IHUDProviderItemModule {

    public BatteryItemModule(ResourceLocation id) {
        super(id);
    }

    @Override
    public Capability<IElectricItem> getCapability() {
        return GTCapability.CAPABILITY_ELECTRIC_ITEM;
    }

    @Override
    public void applyInitialCapabilityData(IElectricItem newCap, ModuleContext context) {
        var moduleItemData = context.getData().getModuleItem().getCapability(GTCapability.CAPABILITY_ELECTRIC_ITEM)
                .resolve();
        moduleItemData
                .ifPresent(iElectricItem -> newCap.charge(iElectricItem.getCharge(), newCap.getTier(), true, false));
    }

    @Override
    public ItemStack copyCapabilityDataToModuleItem(IElectricItem cap, ModuleContext context) {
        var newItem = context.getData().getModuleItem().copy();
        newItem.getOrCreateTag().putLong("Charge", cap.getCharge());
        newItem.getOrCreateTag().putLong("MaxCharge", cap.getMaxCharge());
        return newItem;
    }

    @Override
    public @Nullable IElectricItem createCapabilityForStack(ModuleContext context, ItemStack stack) {
        var batteryItem = context.getData().getModuleItem().getItem();
        if (!(batteryItem instanceof IComponentItem componentItem)) return null;
        for (var component : componentItem.getComponents()) {
            if (component instanceof ElectricStats stats) {
                return new ElectricItem(stack, stats.maxCharge, stats.tier, stats.chargeable,
                        stats.dischargeable && !(stack.getItem() instanceof ArmorItem));
            }
        }
        return null;
    }

    @Override
    public void clearCapabilityFromStack(ModuleContext context, ItemStack stack) {
        var tag = stack.getOrCreateTag();
        tag.remove("Charge");
        tag.remove("MaxCharge");
        tag.remove("Infinite");
    }

    @Override
    public Component getDisplayName(ModuleContext moduleContext) {
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        if (electricItem != null)
            return Component.translatable("module.gtceu.battery", GTValues.VNF[electricItem.getTier()]);
        else return super.getDisplayName(moduleContext);
    }

    @Override
    public Component getInfo() {
        return Component.translatable("module.gtceu.battery.description");
    }

    @Override
    public void appendHoverText(ModuleContext moduleContext, Level level, List<Component> tooltips,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(moduleContext, level, tooltips, isAdvanced);
        tooltips.add(
                Component.translatable("module.gtceu.battery",
                        moduleContext.getData().getModuleItem().getHoverName()));
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        if (electricItem != null)
            IElectricItem.addCurrentChargeTooltip(tooltips, electricItem.getCharge(), electricItem.getMaxCharge(),
                    electricItem.getTier(), false);
    }

    @Override
    public void drawHUD(ModuleContext moduleContext, ArmorUtils.ModularHUD hud, GuiGraphics graphics) {
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        if (electricItem == null) return;
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(moduleContext.getAppliedTo());
        Component displayName = moduleContext.getData().getModuleItem().getHoverName();
        switch (slot) {
            case HEAD -> hud.newLine(Component.translatable("module.gtceu.battery.hud.helmet", displayName));
            case CHEST -> hud.newLine(Component.translatable("module.gtceu.battery.hud.chestplate", displayName));
            case LEGS -> hud.newLine(Component.translatable("module.gtceu.battery.hud.leggings", displayName));
            case FEET -> hud.newLine(Component.translatable("module.gtceu.battery.hud.boots", displayName));
        }
        hud.newLine(Component.translatable("module.gtceu.battery.hud.info", electricItem.getCharge(),
                electricItem.getMaxCharge()));
    }

    @Override
    public ItemModuleSettingsBuilder getSettings(ModuleContext moduleContext, PanelSyncManager psm, int id) {
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        if (electricItem == null) return super.getSettings(moduleContext, psm, id);
        ItemModuleSettingsBuilder settings = super.getSettings(moduleContext, psm, id)
                .progress(Text.lang("gui.gtceu.item_module.charge"),
                        () -> (double) electricItem.getCharge() / electricItem.getMaxCharge(),
                        x -> GTStringUtils.formatInt((long) (x * electricItem.getMaxCharge())) + " EU");
        ItemStack stack = moduleContext.getAppliedTo();
        if (stack.getItem() instanceof ModularArmorItem armor && armor.getEquipmentSlot() == EquipmentSlot.CHEST) {
            settings.bool(Text.lang("gui.gtceu.modular_item_config.charge_inventory"),
                    () -> stack.getTag() != null && stack.getOrCreateTag().getBoolean("DischargeMode"),
                    v -> stack.getOrCreateTag().putBoolean("DischargeMode", v));
        }
        return settings;
    }

    @Override
    public @Nullable IWidget getShortSettings(ModuleContext moduleContext, PanelSyncManager psm, int id) {
        IElectricItem electricItem = GTCapabilityHelper.getElectricItem(moduleContext.getAppliedTo());
        if (electricItem == null) return super.getShortSettings(moduleContext, psm, id);
        DoubleSyncValue syncValue = SyncHandlers.doubleNumber(() -> (double) electricItem.getCharge() / electricItem.getMaxCharge(), null);
        psm.syncValue(id, syncValue);
        return Flow.row().coverChildren()
                .child(new ItemDisplayWidget().item(moduleContext.getData().getModuleItem()))
                .child(new TextWidget<>(() -> Component.literal("%6.2f%%".formatted(syncValue.getDoubleValue() * 100))));
    }
}
