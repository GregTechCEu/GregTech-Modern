package com.gregtechceu.gtceu.api.data.medicalcondition;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTMobEffects;
import com.gregtechceu.gtceu.common.medicalcondition.MedicalConditionTracker;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.StringJoiner;

public class Symptom {

    public static final float DAMAGE_THAT_WILL_SURELY_KILL_AND_HAS_SOME_PRECISION_LEFT = 1.0e+10f;
    public static final int MOB_EFFECT_DURATION = 100;

    // spotless:off
    public static final ResourceLocation SYMPTOM_HEALTH_DEBUFF_ID = GTCEu.id("health_debuff");
    public static final ResourceLocation SYMPTOM_MINING_FATIGUE_ID = GTCEu.id("attack_speed_debuff");
    public static final ResourceLocation SYMPTOM_WEAKNESS_ID = GTCEu.id("weakness_debuff");
    public static final ResourceLocation SYMPTOM_SLOWNESS_ID = GTCEu.id("slowness_debuff");

    public static final Symptom DEATH = new Symptom(GTCEu.id("death"), 1, 1.0f, 1.0f,
            (tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                if (stage > 0) {
                    Player player = tracker.getPlayer();
                    // this should replicate the logic in LivingEntity#kill, but
                    // with the medical condition's damage type instead of `generic_kill`.
                    DamageSources damageSources = player.damageSources();
                    player.hurt(damageSources.source(condition.getDamageType()), DAMAGE_THAT_WILL_SURELY_KILL_AND_HAS_SOME_PRECISION_LEFT);
                }
            });
    public static final Symptom RANDOM_DAMAGE = new Symptom(GTCEu.id("random_damage"), 10, 0.2f, 1.0f,
            Effect.NO_OP,
            (tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                int stages = configuredSymptom.getStages();
                Player player = tracker.getPlayer();
                if (stage > 0 && player.getRandom().nextInt(stages * 500 / stage) == 0) {
                    player.hurt(player.damageSources().source(condition.getDamageType()), 0.5f);
                }
            });
    // default is 20, stage 10 result will be 10
    // the health debuff stage is a special case because it has to resync the player's current health to the client
    public static final Symptom HEALTH_DEBUFF = new Symptom(GTCEu.id("health_debuff"), 10, 0.0f, 1.0f,
            (tracker, $1, $2, symptom, stage) -> {
                Player player = tracker.getPlayer();
                AttributeInstance instance = player.getAttribute(Attributes.MAX_HEALTH);
                if (instance == null) {
                    return;
                }
                instance.removeModifier(SYMPTOM_HEALTH_DEBUFF_ID);

                if (stage != 0) {
                    instance.addPermanentModifier(new AttributeModifier(SYMPTOM_HEALTH_DEBUFF_ID,
                            -stage, AttributeModifier.Operation.ADD_VALUE));
                }
                // reset the health data value so the max health change is applied immediately
                if (player.getHealth() > player.getMaxHealth()) {
                    player.setHealth(player.getHealth());
                }
            });
    // default is 4, stage 10 result will be 1.6
    public static final Symptom MINING_FATIGUE = Symptom.ofAttributeModifier(GTCEu.id("mining_fatigue"), 10, 0.0f, 1.0f,
            0.04f, Attributes.ATTACK_SPEED, SYMPTOM_MINING_FATIGUE_ID);
    // default is 2, stage 10 result will be 0.5
    public static final Symptom WEAKNESS = Symptom.ofAttributeModifier(GTCEu.id("weakness"), 10, 0.0f, 1.0f,
            0.025f, Attributes.ATTACK_DAMAGE, SYMPTOM_WEAKNESS_ID);
    // default is 0.1, stage 7 result will be 0.065
    // REMEMBER TO UPDATE TESTS IF YOU CHANGE THIS
    public static final Symptom SLOWNESS = Symptom.ofAttributeModifier(GTCEu.id("slowness"), 7, 0.0f, 1.0f,
            0.05f, Attributes.MOVEMENT_SPEED, SYMPTOM_SLOWNESS_ID);
    // default is 300, stage 10 result will be 200
    public static final Symptom AIR_SUPPLY_DEBUFF = new Symptom(GTCEu.id("air_supply_debuff"), 10, 0.0f, 1.0f,
            (tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                if (stage != 0) {
                    tracker.getPlayer().gtceu$setMaxAirSupply(tracker.getPlayer().gtceu$getOriginalMaxAirSupply() - 10 * stage);
                } else {
                    tracker.getPlayer().gtceu$setMaxAirSupply(-1);
                }
            });

    public static final Symptom BLINDNESS = Symptom.ofEffect(GTCEu.id("blindness"), 10, 0.0f, 1.0f, MobEffects.BLINDNESS);
    public static final Symptom DARKNESS = Symptom.ofEffect(GTCEu.id("darkness"), 10, 0.0f, 1.0f, MobEffects.DARKNESS);
    public static final Symptom NAUSEA = Symptom.ofEffect(GTCEu.id("nausea"), 1, 0.95f, 1.0f, MobEffects.CONFUSION);
    public static final Symptom WITHER = Symptom.ofEffect(GTCEu.id("wither"), 1, 1.0f, 1.0f, MobEffects.WITHER);
    public static final Symptom WEAK_POISONING = Symptom.ofEffect(GTCEu.id("weak_poisoning"), 10, 0.0f, 1.0f, GTMobEffects.WEAK_POISON);
    public static final Symptom POISONING = Symptom.ofEffect(GTCEu.id("poisoning"), 10, 0.0f, 1.0f, MobEffects.POISON);
    public static final Symptom HUNGER = Symptom.ofEffect(GTCEu.id("hunger"), 5, 0.0f, 1.0f, MobEffects.HUNGER);
    // spotless:on

    @Getter
    private final ResourceLocation id;
    @Getter
    private final Component description;
    private final int defaultStages;
    /**
     * The (relative) threshold this symptom will start occurring at.<br>
     * The range is [0.0,1.0], with 0.0 meaning "as soon as the player gains the condition"
     * and 1.0 meaning "at the condition's max progress value".
     * <p>
     * If this symptom's {@link #defaultStages} is >0, the symptom will start occurring at
     * {@link #minThreshold} and the maximum stage will be reached at {@link #maxThreshold}.
     * </p>
     * <p>
     * For example: The relative minimum threshold of this symptom is 0.5 and
     * the condition's maximum progress is 200 seconds.
     * This symptom will start occurring when the player has had the condition for 100 seconds.
     * </p>
     */
    private final float minThreshold;
    /**
     * The (relative) threshold at which this symptom will be reach its maximum potential.<br>
     * The range is [0.0,1.0], with 0.0 meaning "as soon as the player gains the condition"
     * and 1.0 meaning "at the condition's max progress value".
     * <p>
     * If this symptom's {@link #defaultStages} is >0, the symptom will start occurring at
     * {@link #minThreshold} and the maximum stage will be reached at {@link #maxThreshold}.
     * </p>
     * <p>
     * For example: tThe relative maximum threshold of this symptom is 0.75 and the
     * condition's maximum progress is 200 seconds.
     * This symptom will reach its peak when the player has had the condition for 150 seconds.
     * </p>
     */
    private final float maxThreshold;

    private final Effect progressionEffect;
    private final Effect tickEffect;

    public Symptom(ResourceLocation id, int defaultStages, float minThreshold, float maxThreshold,
                   Effect progressionEffect, Effect tickEffect) {
        this.id = id;
        this.description = Component.translatable(Util.makeDescriptionId("symptom", id));
        this.defaultStages = defaultStages;
        this.minThreshold = minThreshold;
        this.maxThreshold = maxThreshold;
        this.progressionEffect = progressionEffect;
        this.tickEffect = tickEffect;
    }

    public Symptom(ResourceLocation id, int defaultStages, float minThreshold, float maxThreshold, Effect progressionEffect) {
        this(id, defaultStages, minThreshold, maxThreshold, progressionEffect, Effect.NO_OP);
    }

    /**
     * @param multiplier multiplier for Attribute modification
     * @param attribute  Attribute to modify
     * @param id         AttributeModifier ID
     */
    public static Symptom ofAttributeModifier(ResourceLocation id, int defaultStages, float minThreshold, float maxThreshold,
                                              float multiplier, Holder<Attribute> attribute, ResourceLocation attributeModifierId) {
        return new Symptom(id, defaultStages, minThreshold, maxThreshold,
                (tracker, condition, symptom, baseSymptom, stage) -> {
                    Player player = tracker.getPlayer();
                    AttributeInstance instance = player.getAttribute(attribute);
                    if (instance == null) {
                        return;
                    }
                    instance.removeModifier(attributeModifierId);

                    if (stage != 0) {
                        instance.addPermanentModifier(new AttributeModifier(id,
                                -stage * multiplier, AttributeModifier.Operation.ADD_VALUE));
                    }
                });
    }

    /**
     * @param effect              effect to apply
     * @param amplifierMultiplier amplifier added to effect every progression tick
     */
    public static Symptom ofEffect(ResourceLocation id, int defaultStages, float minThreshold, float maxThreshold,
                                   Holder<MobEffect> effect, int amplifierMultiplier) {
        return new Symptom(id, defaultStages, minThreshold, maxThreshold,
                (tracker, $1, symptom, $3, stage) -> {
                    tracker.applyMobEffect(new MobEffectInstance(effect, MOB_EFFECT_DURATION, amplifierMultiplier * stage), symptom);
                });
    }

    /**
     * @param mobEffect effect to apply
     */
    public static Symptom ofEffect(ResourceLocation id, int defaultStages, float minThreshold, float maxThreshold,
                                   Holder<MobEffect> mobEffect) {
        return ofEffect(id, defaultStages, minThreshold, maxThreshold, mobEffect, 1);
    }

    public void applyProgression(MedicalConditionTracker subject, MedicalCondition condition,
                                 ConfiguredSymptom symptom, int stage) {
        progressionEffect.apply(subject, condition, symptom, this, stage);
    }

    public void tick(MedicalConditionTracker subject, MedicalCondition condition,
                     ConfiguredSymptom symptom, int stage) {
        tickEffect.apply(subject, condition, symptom, this, stage);
    }

    @Override
    public String toString() {
        return this.id.toString();
    }

    public static class ConfiguredSymptom {

        @Getter
        private final Symptom symptom;
        @Getter
        private @Nullable MedicalCondition source;
        @Getter
        private final int stages;
        @Getter
        private final float relativeHarshness;
        /**
         * The threshold this symptom will start occurring at.
         * <p>
         * If this symptom's {@link #stages} is >0, the symptom will start occurring at {@link #minThreshold}
         * and the maximum stage will be reached at {@link #maxThreshold}.
         * </p>
         * <p>
         * For example: The minimum threshold of this symptom is 100 and
         * the condition's maximum progress is 200 seconds.
         * This symptom will start occurring when the player has had the condition for 100 seconds.
         * </p>
         */
        @Getter
        private float minThreshold;
        /**
         * The threshold at which this symptom will be reach its maximum potential.
         * <p>
         * If this symptom's {@link #stages} is >0, the symptom will start occurring at {@link #minThreshold}
         * and the maximum stage will be reached at {@link #maxThreshold}.
         * </p>
         * <p>
         * For example: The maximum threshold of this symptom is 150 and
         * the condition's maximum progress is 200 seconds.
         * This symptom will reach its peak when the player has had the condition for 150 seconds.
         * </p>
         */
        @Getter
        private float maxThreshold;

        /**
         * Whether this {@code ConfiguredSymptom} uses the default progression thresholds for its {@link #symptom}
         * and should recalculate absolute progression values for the {@linkplain MedicalCondition} it's a part of
         */
        private boolean relativeThresholds = false;

        protected ConfiguredSymptom(Symptom symptom, int stages,
                                    float relativeMinThreshold, float relativeMaxThreshold) {
            this.symptom = symptom;
            this.stages = stages;
            this.relativeHarshness = (float) stages / symptom.defaultStages;

            this.minThreshold = relativeMinThreshold;
            this.maxThreshold = relativeMaxThreshold;
        }

        public ConfiguredSymptom(Symptom symptom, int stages, int absMinThreshold, int absMaxThreshold) {
            this(symptom, stages, (float) absMinThreshold, (float) absMaxThreshold);
        }

        public ConfiguredSymptom(Symptom symptom, int absMinThreshold, int absMaxThreshold) {
            this(symptom, symptom.defaultStages, absMinThreshold, absMaxThreshold);
        }

        public ConfiguredSymptom(Symptom symptom, int stages) {
            this(symptom, stages, symptom.minThreshold, symptom.maxThreshold);
            this.relativeThresholds = true;
        }

        public ConfiguredSymptom(Symptom symptom) {
            this(symptom, symptom.defaultStages);
        }

        /**
         * Update the stored progression threshold values based on the passed condition's
         * {@link MedicalCondition#maxProgression maxProgression} value
         *
         * @param condition the medical condition that the threshold values will be based on
         * @param index     the index in the condition's symptom list this symptom will be added to
         */
        public ConfiguredSymptom bindCondition(MedicalCondition condition, int index) {
            if (this.relativeThresholds) {
                this.relativeThresholds = false;
                this.minThreshold = this.minThreshold * condition.maxProgression;
                this.maxThreshold = this.maxThreshold * condition.maxProgression;
            }

            this.minThreshold = Mth.clamp(this.minThreshold, 0.0f, condition.maxProgression);
            this.maxThreshold = Mth.clamp(this.maxThreshold, 0.0f, condition.maxProgression);

            Preconditions.checkArgument(minThreshold <= maxThreshold,
                    "minThreshold must be <= maxThreshold for symptom %s (symptoms[%d]) of condition %s (%3f > %3f)",
                    symptom.id, index, condition.id, minThreshold, maxThreshold);
            this.source = condition;
            return this;
        }

        @Override
        public String toString() {
            StringJoiner stringJoiner = new StringJoiner(", ", "[", "]");
            stringJoiner.add("source=" + (this.source != null ? this.source.getId() : "<null>"));
            stringJoiner.add("stages=" + this.stages);
            stringJoiner.add("relativeHarshness=" + this.relativeHarshness);
            stringJoiner.add("minTreshold=" + this.minThreshold);
            stringJoiner.add("maxTreshold=" + this.maxThreshold);

            return this.symptom.toString() + stringJoiner;
        }
    }

    @FunctionalInterface
    public interface Effect {

        Effect NO_OP = (tracker, condition, configuredSymptom, baseSymptom, amplifier) -> {};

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
