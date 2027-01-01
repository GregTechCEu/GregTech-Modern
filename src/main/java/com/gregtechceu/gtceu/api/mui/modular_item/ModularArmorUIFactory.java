package com.gregtechceu.gtceu.api.mui.modular_item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.IUIHolder;
import brachy.modularui.factory.*;

import java.util.ArrayList;
import java.util.List;

public class ModularArmorUIFactory extends AbstractUIFactory<ModularArmorUIFactory.ModularItemGuiData> {

    public static final ModularArmorUIFactory INSTANCE = new ModularArmorUIFactory();

    protected ModularArmorUIFactory() {
        super(GTCEu.id("modular_armor"));
    }

    public void open(Player player) {
        GuiManager.open(this, ModularItemGuiData.fillFrom(player), verifyServerSide(player));
    }

    @Override
    public IUIHolder<ModularItemGuiData> getGuiHolder(ModularItemGuiData data) {
        return new ModularArmorManagerUI();
    }

    @Override
    public boolean canInteractWith(Player player, ModularItemGuiData data) {
        return player == data.getPlayer() && player.isAlive();
    }

    @Override
    public void writeGuiData(ModularItemGuiData data, FriendlyByteBuf buffer) {
        buffer.writeInt(data.items.size());
        for (ItemStack stack : data.items) buffer.writeItem(stack);
    }

    @Override
    public ModularItemGuiData readGuiData(Player player, FriendlyByteBuf buffer) {
        ModularItemGuiData data = new ModularItemGuiData(player);
        int length = buffer.readInt();
        for (int i = 0; i < length; i++) {
            data.items.add(buffer.readItem());
        }
        return data;
    }

    public static class ModularItemGuiData extends GuiData {

        // Server-side references remain attached to the equipped items, clients receive display copies.
        final List<ItemStack> items = new ArrayList<>();

        ModularItemGuiData(Player player) {
            super(player);
        }

        public static ModularItemGuiData fillFrom(Player player) {
            ModularItemGuiData data = new ModularItemGuiData(player);
            for (int i = player.getInventory().getContainerSize() - 1; i >= 0; i--) {
                ItemStack stack = player.getInventory().getItem(i);
                if (GTCapabilityHelper.getModularItem(stack) != null) {
                    data.items.add(stack);
                }
            }
            return data;
        }
    }
}
