package com.gregtechceu.gtceu.common.network.packets.hazard;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.EnvironmentalHazardClientHandler;
import com.gregtechceu.gtceu.common.medicalcondition.EnvironmentalHazardSavedData.HazardZone;

import net.minecraft.core.SectionPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;

@AllArgsConstructor
public class SPacketAddHazardZone implements CustomPacketPayload {

    public static final ResourceLocation ID = GTCEu.id("add_hazard_zone");
    public static final Type<SPacketAddHazardZone> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SPacketAddHazardZone> CODEC = StreamCodec
            .ofMember(SPacketAddHazardZone::encode, SPacketAddHazardZone::new);

    private SectionPos pos;
    private HazardZone zone;

    public SPacketAddHazardZone(RegistryFriendlyByteBuf buf) {
        this.pos = buf.readSectionPos();
        this.zone = HazardZone.STREAM_CODEC.decode(buf);
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeSectionPos(this.pos);
        HazardZone.STREAM_CODEC.encode(buf, this.zone);
    }

    public void execute(IPayloadContext context) {
        if (context.flow() == PacketFlow.CLIENTBOUND) {
            EnvironmentalHazardClientHandler.INSTANCE.addHazardZone(this.pos, this.zone);
        }
    }

    @Override
    public @NotNull Type<SPacketAddHazardZone> type() {
        return TYPE;
    }
}
