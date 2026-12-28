package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.common.effect.PoisonLikeMobEffect;
import com.gregtechceu.gtceu.common.medicalcondition.PoisonLikeMedicalConditionMobEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.common.NeoForgeMod;

import com.tterrag.registrate.util.entry.RegistryEntry;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class GTMobEffects {

    // spotless:off

    public static final RegistryEntry<MobEffect, PoisonLikeMobEffect> WEAK_POISON = REGISTRATE
            .simple("weak_poison", Registries.MOB_EFFECT,
                    () -> new PoisonLikeMobEffect(MobEffectCategory.HARMFUL, 0x6D7917, NeoForgeMod.POISON_DAMAGE,
                            amplifier -> amplifier / 10.0f, false));

    public static final RegistryEntry<MobEffect, PoisonLikeMedicalConditionMobEffect> POISON_LIKE_MEDICAL_CONDITION = REGISTRATE
            .simple("poison_like_medical_condition", Registries.MOB_EFFECT, PoisonLikeMedicalConditionMobEffect::new);

    // spotless:on

    public static void init() {}
}
