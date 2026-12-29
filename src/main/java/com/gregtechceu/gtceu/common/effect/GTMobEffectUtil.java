package com.gregtechceu.gtceu.common.effect;

import net.minecraft.world.effect.MobEffectInstance;

public class GTMobEffectUtil {

    public static MobEffectInstance copyWithDuration(MobEffectInstance effect, int newDuration) {
        MobEffectInstance value = new MobEffectInstance(effect.getEffect(), newDuration, effect.getAmplifier(),
                effect.isAmbient(), effect.isVisible(), effect.showIcon());
        value.getCures().clear();
        value.getCures().addAll(effect.getCures());
        return value;
    }
}
