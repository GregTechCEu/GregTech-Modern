package com.gregtechceu.gtceu.common.data.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.data.conditions.ConfigEnabledCondition;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.mojang.serialization.MapCodec;

public class GTDataConditions {

    // spotless:off
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, GTCEu.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<ConfigEnabledCondition>> CONFIG_ENABLED = CONDITION_CODECS.register("config_enabled", () -> ConfigEnabledCondition.CODEC);

    // spotless:on

    public static void init(IEventBus bus) {
        CONDITION_CODECS.register(bus);
    }
}
