package com.gregtechceu.gtceu.common.effect;

import com.gregtechceu.gtceu.utils.function.IntToFloatFunction;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class PoisonLikeMobEffect extends MobEffect {

    private final ResourceKey<DamageType> damageType;
    private final IntToFloatFunction damagePerEffectTick;
    private final boolean canKill;

    public PoisonLikeMobEffect(MobEffectCategory category, int color,
                               ResourceKey<DamageType> damageType, IntToFloatFunction damagePerEffectTick, boolean canKill) {
        super(category, color);
        this.damageType = damageType;
        this.damagePerEffectTick = damagePerEffectTick;
        this.canKill = canKill;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (canKill || livingEntity.getHealth() > 1.0F) {
            var damageTypes = livingEntity.damageSources().damageTypes;
            Holder<DamageType> damageType = damageTypes.getHolder(this.damageType)
                    .orElse(damageTypes.getHolderOrThrow(DamageTypes.GENERIC));

            livingEntity.hurt(new DamageSource(damageType), damagePerEffectTick.applyAsFloat(amplifier));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int j = 25 >> amplifier;
        if (j > 0) {
            return duration % j == 0;
        } else {
            return true;
        }
    }
}
