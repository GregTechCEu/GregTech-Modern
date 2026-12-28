package com.gregtechceu.gtceu.common.medicalcondition;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class PoisonLikeMedicalConditionMobEffect extends MobEffect {

    public PoisonLikeMedicalConditionMobEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFFFFF);
    }

    @Override
    public int getSortOrder(MobEffectInstance effectInstance) {
        return super.getSortOrder(effectInstance);
    }

    public enum ClientExtensions implements IClientMobEffectExtensions {

        INSTANCE;

        @Override
        public boolean isVisibleInGui(MobEffectInstance instance) {
            return false;
        }
    }
}
