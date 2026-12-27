package com.gregtechceu.gtceu.common.network.packets;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.utils.codec.GTStreamCodecUtils;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import it.unimi.dsi.fastutil.ints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.jspecify.annotations.NonNull;

@Accessors(fluent = true)
@Getter(AccessLevel.PRIVATE)
public class CPacketTerminalSettings implements CustomPacketPayload {

    public static final ResourceLocation ID = GTCEu.id("terminal_settings");
    public static final Type<CPacketTerminalSettings> TYPE = new Type<>(ID);

    private final InteractionHand hand;
    private final MultiblockSchemaInfo info;
    private final boolean isClearMulti;
    private final boolean isClearPreferences;

    // spotless:off
    public static final StreamCodec<RegistryFriendlyByteBuf, CPacketTerminalSettings> CODEC = StreamCodec.composite(
            GTStreamCodecUtils.enumStreamCodec(InteractionHand.class), CPacketTerminalSettings::hand,
            MultiblockSchemaInfo.STREAM_CODEC, CPacketTerminalSettings::info,
            ByteBufCodecs.BOOL, CPacketTerminalSettings::isClearMulti,
            ByteBufCodecs.BOOL, CPacketTerminalSettings::isClearPreferences,
            CPacketTerminalSettings::new);
    // spotless:on

    public CPacketTerminalSettings(InteractionHand hand,
                                   MultiblockSchemaInfo info,
                                   boolean isClearMulti,
                                   boolean isClearPreferences) {
        this.hand = hand;
        this.info = info;
        this.isClearMulti = isClearMulti;
        this.isClearPreferences = isClearPreferences;
    }

    public void execute(IPayloadContext context) {
        if (context.flow() == PacketFlow.SERVERBOUND) {
            ServerPlayer sender = (ServerPlayer) context.player();

            ItemStack held = sender.getItemInHand(this.hand);
            if (!GTItems.TERMINAL.isIn(held)) return;

            TerminalBehavior.applyUserPreferences(held, info, this.isClearMulti, this.isClearPreferences);
        }
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
