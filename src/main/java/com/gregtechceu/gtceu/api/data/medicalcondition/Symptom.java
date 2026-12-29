package com.gregtechceu.gtceu.api.data.medicalcondition;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.medicalcondition.MedicalConditionTracker;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

public final class Symptom {

    public static final float DAMAGE_THAT_WILL_SURELY_KILL_AND_HAS_SOME_PRECISION_LEFT = 1.0e+10f;
    public static final int MOB_EFFECT_DURATION = 100;

    @Getter
    private final int defaultStages;
    /**
     * The (relative) threshold this symptom will start occurring at.<br>
     * The range is [0.0,1.0], with 0.0 meaning "as soon as the player gains the condition"
     * and 1.0 meaning "at the condition's max progress value".
     * <p>
     * If this symptom's {@link #defaultStages} is >0, the symptom will start occurring at
     * {@code minThreshold} and the maximum stage will be reached at {@link #maxThreshold}.
     * </p>
     * <p>
     * For example: The relative minimum threshold of this symptom is 0.5 and
     * the condition's maximum progress is 200 seconds.
     * This symptom will start occurring when the player has had the condition for 100 seconds.
     * </p>
     */
    @Getter
    private final float minThreshold;
    /**
     * The (relative) threshold at which this symptom will be reach its maximum potential.<br>
     * The range is [0.0,1.0], with 0.0 meaning "as soon as the player gains the condition"
     * and 1.0 meaning "at the condition's max progress value".
     * <p>
     * If this symptom's {@link #defaultStages} is >0, the symptom will start occurring at
     * {@link #minThreshold} and the maximum stage will be reached at {@code maxThreshold}.
     * </p>
     * <p>
     * For example: tThe relative maximum threshold of this symptom is 0.75 and the
     * condition's maximum progress is 200 seconds.
     * This symptom will reach its peak when the player has had the condition for 150 seconds.
     * </p>
     */
    @Getter
    private final float maxThreshold;

    private final Effect progressionEffect;
    private final Effect tickEffect;

    private @Nullable Component description;

    public Symptom(int defaultStages, float minThreshold, float maxThreshold,
                   Effect progressionEffect, Effect tickEffect) {
        this.defaultStages = defaultStages;
        this.minThreshold = minThreshold;
        this.maxThreshold = maxThreshold;
        this.progressionEffect = progressionEffect;
        this.tickEffect = tickEffect;
    }

    public void applyProgression(MedicalConditionTracker tracker, MedicalCondition condition, ConfiguredSymptom symptom, int stage) {
        this.progressionEffect.apply(tracker, condition, symptom, this, stage);
    }

    public void tick(MedicalConditionTracker tracker, MedicalCondition condition, ConfiguredSymptom symptom, int stage) {
        this.tickEffect.apply(tracker, condition, symptom, this, stage);
    }

    public Component getDescription() {
        if (this.description == null) {
            this.description = Component.translatable(Util.makeDescriptionId("symptom", GTRegistries.SYMPTOMS.getKey(this)));
        }
        return this.description;
    }

    @Override
    public String toString() {
        return GTRegistries.SYMPTOMS.wrapAsHolder(this).getRegisteredName();
    }


    @FunctionalInterface
    public interface Effect {

        Effect NO_OP = (tracker, condition, configuredSymptom, baseSymptom, amplifier) -> {};

        /**
         * @param multiplier          amount added to effect every progression stage
         * @param attribute           the attribute to modify
         * @param attributeModifierId the attribute modifier's id
         */
        static Symptom.Effect attributeModifier(float multiplier, Holder<Attribute> attribute, ResourceLocation attributeModifierId) {
            return (tracker, condition, symptom, baseSymptom, stage) -> {
                Player player = tracker.getPlayer();
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance == null) {
                    return;
                }
                instance.removeModifier(attributeModifierId);

                if (stage != 0) {
                    instance.addPermanentModifier(new AttributeModifier(attributeModifierId,
                            -stage * multiplier, AttributeModifier.Operation.ADD_VALUE));
                }
            };
        }

        /**
         * @param effect              effect to apply
         * @param amplifierMultiplier amplifier added to effect every progression stage
         */
        static Symptom.Effect mobEffect(Holder<MobEffect> effect, int amplifierMultiplier) {
            return (tracker, condition, symptom, baseSymptom, stage) -> {
                tracker.applyMobEffect(new MobEffectInstance(effect, MOB_EFFECT_DURATION, amplifierMultiplier * stage), symptom);
            };
        }

        /**
         * @param effect effect to apply
         */
        static Symptom.Effect mobEffect(Holder<MobEffect> effect) {
            return mobEffect(effect, 1);
        }

        /**
         * If {@code stage} is 0, any effects should be removed.
         *
         * @param tracker           the medical condition tracker processing this effect
         * @param condition         the medical condition this symptom belongs to
         * @param configuredSymptom the symptom this effect belongs to
         * @param baseSymptom       the unconfigured symptom
         * @param stage             the stage of this symptom
         */
        void apply(MedicalConditionTracker tracker, MedicalCondition condition,
                   ConfiguredSymptom configuredSymptom, Symptom baseSymptom, int stage);
    }
}
