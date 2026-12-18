package com.gregtechceu.gtceu.common.network.packets.hazard;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.EnvironmentalHazardClientHandler;
import com.gregtechceu.gtceu.common.medicalcondition.EnvironmentalHazardSavedData.HazardZone;

import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class SPacketSyncLevelHazards implements CustomPacketPayload {

    public static final ResourceLocation ID = GTCEu.id("sync_level_hazards");
    public static final Type<SPacketSyncLevelHazards> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SPacketSyncLevelHazards> CODEC = StreamCodec
            .ofMember(SPacketSyncLevelHazards::encode, SPacketSyncLevelHazards::new);

    private Map<SectionPos, HazardZone> zones;

    public SPacketSyncLevelHazards(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        this.zones = new HashMap<>(size, 1.0f);
        for (int i = 0; i < size; i++) {
            zones.put(buf.readSectionPos(), HazardZone.STREAM_CODEC.decode(buf));
        }
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.zones.size());
        for (var entry : this.zones.entrySet()) {
            buf.writeSectionPos(entry.getKey());
            HazardZone.STREAM_CODEC.encode(buf, entry.getValue());
        }
    }

    public void execute(IPayloadContext context) {
        if (context.flow() == PacketFlow.CLIENTBOUND) {
            EnvironmentalHazardClientHandler.INSTANCE.updateHazardMap(this.zones);
        }
    }

    @Override
    public @NotNull Type<SPacketSyncLevelHazards> type() {
        return TYPE;
    }
}
