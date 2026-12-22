package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.common.machine.storage.LongDistanceEndpointMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class LDPEndpointProvider extends MachineInfoProvider<LongDistanceEndpointMachine, CompoundTag> {

    public LDPEndpointProvider() {
        super(GTCEu.id("ldp_endpoint"), LongDistanceEndpointMachine.class);
    }

    @Override
    protected CompoundTag write(LongDistanceEndpointMachine machine) {
        var data = new CompoundTag();
        data.putBoolean("isFormed", machine.getLink() != null);
        data.putInt("ioType", machine.getIoType().ordinal());
        data.putString("outputDirection", machine.getOutputFacing().getName());
        return data;
    }

    @Override
    protected void addTooltip(CompoundTag data, ITooltip tooltip, Player player, BlockAccessor block,
                              BlockEntity blockEntity, IPluginConfig config) {
        boolean isFormed = data.getBoolean("isFormed");
        IO ioType = IO.values()[data.getInt("ioType")];
        String outputDirection = data.getString("outputDirection");

        tooltip.add(isFormed ?
                Component.translatable("integration.gtceu.jade.ldp_endpoint.is_formed")
                        .withStyle(ChatFormatting.GREEN) :
                Component.translatable("integration.gtceu.jade.ldp_endpoint.not_formed").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("integration.gtceu.jade.ldp_endpoint.io_type", ioType.getName().copy()
                .withStyle(ioType == IO.IN ? ChatFormatting.GREEN : ChatFormatting.RED)));
        tooltip.add(Component.translatable("integration.gtceu.jade.ldp_endpoint.output_direction",
                FormattingUtil.toEnglishName((outputDirection))));
    }
}
