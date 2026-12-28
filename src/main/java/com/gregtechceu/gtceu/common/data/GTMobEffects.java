package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.effect.PoisonLikeEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GTMobEffects {

    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT,
            GTCEu.MOD_ID);

    public static final DeferredHolder<MobEffect, PoisonLikeEffect> WEAK_POISON = MOB_EFFECTS.register("weak_poison",
            () -> new PoisonLikeEffect(MobEffectCategory.HARMFUL, 0x6D7917, NeoForgeMod.POISON_DAMAGE,
                    amplifier -> amplifier / 10.0f, false));

    public static void init(IEventBus modBus) {
        MOB_EFFECTS.register(modBus);
    }
}
