package com.gregtechceu.gtceu.common.network.packets;

import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.common.network.GTNetwork;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import it.unimi.dsi.fastutil.ints.*;

public class CPacketTerminalSettings implements GTNetwork.INetPacket {

    private final InteractionHand hand;
    private final MultiblockSchemaInfo info;
    private final boolean isClearMulti;
    private final boolean isClearPreferences;

    public CPacketTerminalSettings(InteractionHand hand, MultiblockSchemaInfo info,
                                   boolean isClearMulti, boolean isClearPreferences) {
        this.hand = hand;
        this.info = info;
        this.isClearMulti = isClearMulti;
        this.isClearPreferences = isClearPreferences;
    }

    public CPacketTerminalSettings(FriendlyByteBuf buf) {
        this.hand = buf.readEnum(InteractionHand.class);
        this.isClearMulti = buf.readBoolean();
        this.isClearPreferences = buf.readBoolean();
        this.info = MultiblockSchemaInfo.fromBuffer(buf);
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(this.hand);
        buf.writeBoolean(this.isClearMulti);
        buf.writeBoolean(this.isClearPreferences);
        info.writeToBuffer(buf);
    }

    @Override
    public void execute(NetworkEvent.Context context) {
        ServerPlayer sender = context.getSender();
        if (sender == null) return;

        ItemStack held = sender.getItemInHand(this.hand);
        if (!GTItems.TERMINAL.isIn(held)) return;

        TerminalBehavior.applyUserPreferences(held, info, this.isClearMulti, this.isClearPreferences);
    }
}
