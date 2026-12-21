package com.gregtechceu.gtceu.common.mui.multi_preview;

import brachy.modularui.api.MCHelper;
import brachy.modularui.api.UIFactory;
import brachy.modularui.factory.GuiManager;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.factory.inventory.InventoryType;
import brachy.modularui.factory.inventory.InventoryTypes;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.mui.GTGuiScreen;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class TerminalUIFactory implements UIFactory<PlayerInventoryGuiData<?>> {

    public static final TerminalUIFactory INSTANCE = new TerminalUIFactory();

    @Override
    public @NotNull ResourceLocation getFactoryName() {
        return GTCEu.id("terminal_ui");
    }

    @SideOnly(Side.CLIENT)
    public void openFromHandClient(InteractionHand hand) {
        PlayerInventoryGuiData<?> data = PlayerInventoryGuiData.of(Objects.requireNonNull(MCHelper.getPlayer()), InventoryTypes.PLAYER, null,
                hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : MCHelper.getPlayer().getInventory().selected);

        GuiManager.openFromClient(this, data);
    }

    @Override
    public ModularPanel<?> createPanel(PlayerInventoryGuiData<?> guiData, PanelSyncManager syncManager, UISettings settings) {
        ItemStack stack = guiData.getUsedItemStack();
        InteractionHand hand = guiData.getSlotIndex() == Inventory.SLOT_OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

        var controllerInfo = TerminalBehavior.loadControllerInfo(stack);

        MultiblockSchemaInfo schemaInfo = TerminalBehavior.loadSchemaInfo(stack, Objects.requireNonNull(controllerInfo));

        TerminalPreviewWidget previewWidget = new TerminalPreviewWidget(controllerInfo.definition(), schemaInfo, 200, 200)
                .setControllerPos(controllerInfo.pos())
                .setFrontFacing(controllerInfo.facing()).setUpFacing(controllerInfo.upFace())
                .setFlipped(schemaInfo.isFlipped());
        previewWidget.refreshSchema();

        return ModularPanel.defaultPanel("terminal")
                .coverChildren()
                .child(previewWidget)
                .onCloseAction(w -> {
                    if (!syncManager.isClient()) return;
                    TerminalBehavior.writeMultiblockInfo(controllerInfo.definition(), hand, previewWidget);
                });
    }

    @Override
    public ModularScreen createScreen(PlayerInventoryGuiData<?> guiData, ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }

    @Override
    public void writeGuiData(PlayerInventoryGuiData<?> guiData, FriendlyByteBuf buffer) {
        guiData.getInventoryType().write(buffer);
        writeContext(buffer, guiData.getInventoryType(), guiData.getContext());
        buffer.writeVarInt(guiData.getSlotIndex());
    }

    private static <T> void writeContext(FriendlyByteBuf buffer, InventoryType<T> type, Object context) {
        type.writeContext(buffer, type.castContext(context));
    }

    @Override
    public @NotNull PlayerInventoryGuiData<?> readGuiData(Player player, FriendlyByteBuf buffer) {
        return readContext(player, buffer, InventoryType.read(buffer));
    }

    private static <T> PlayerInventoryGuiData<?> readContext(Player player, FriendlyByteBuf buffer,
                                                             InventoryType<T> inventoryType) {
        return PlayerInventoryGuiData.of(player, inventoryType, inventoryType.readContext(buffer), buffer.readVarInt());
    }
}
