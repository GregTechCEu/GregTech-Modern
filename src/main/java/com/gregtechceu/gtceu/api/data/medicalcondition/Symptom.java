package com.gregtechceu.gtceu.api.data.medicalcondition;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.medicalcondition.MedicalConditionTracker;
import com.gregtechceu.gtceu.utils.function.OptionalFloat;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;
import java.util.StringJoiner;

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


    public static final class ConfiguredSymptom {

        @Getter
        private final Holder<Symptom> symptom;
        @Getter
        private @Nullable MedicalCondition source;
        @Getter
        private final int stages;
        @Getter
        private final float relativeHarshness;
        /**
         * The threshold this symptom will start occurring at.
         * <p>
         * If this symptom's {@link #stages} is >0, the symptom will start occurring at {@code minThreshold}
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
         * and the maximum stage will be reached at {@code maxThreshold}.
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

        private ConfiguredSymptom(Holder<Symptom> symptom, int stages, float minThreshold, float maxThreshold) {
            this.symptom = symptom;
            this.stages = stages;
            this.relativeHarshness = (float) stages / symptom.value().getDefaultStages();

            this.minThreshold = minThreshold;
            this.maxThreshold = maxThreshold;
        }

        public ConfiguredSymptom(Holder<Symptom> symptom, int stages, int absMinThreshold, int absMaxThreshold) {
            this(symptom, stages, (float) absMinThreshold, (float) absMaxThreshold);
        }

        public ConfiguredSymptom(Holder<Symptom> symptom, int absMinThreshold, int absMaxThreshold) {
            this(symptom, symptom.value().getDefaultStages(), absMinThreshold, absMaxThreshold);
        }

        public ConfiguredSymptom(Holder<Symptom> symptom, int stages) {
            this(symptom, stages, symptom.value().getMinThreshold(), symptom.value().getMaxThreshold());
            this.relativeThresholds = true;
        }

        public ConfiguredSymptom(Holder<Symptom> symptom) {
            this(symptom, symptom.value().getDefaultStages());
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
                    symptom.getRegisteredName(), index, condition.id, minThreshold, maxThreshold);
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

        public record Unresolved(Holder<Symptom> symptom, OptionalInt stages,
                                 OptionalFloat absoluteMinThreshold, OptionalFloat absoluteMaxThreshold) {

            public Unresolved(Holder<Symptom> symptom) {
                this(symptom, OptionalInt.empty(), OptionalFloat.empty(), OptionalFloat.empty());
            }

            public Unresolved(Holder<Symptom> symptom, int stages) {
                this(symptom, OptionalInt.of(stages), OptionalFloat.empty(), OptionalFloat.empty());
            }

            public Unresolved(Holder<Symptom> symptom, float absoluteMinThreshold, float absoluteMaxThreshold) {
                this(symptom, OptionalInt.empty(), OptionalFloat.of(absoluteMaxThreshold), OptionalFloat.of(absoluteMaxThreshold));
            }

            public Unresolved(Holder<Symptom> symptom, int stages, float absoluteMinThreshold, float absoluteMaxThreshold) {
                this(symptom, OptionalInt.of(stages), OptionalFloat.of(absoluteMaxThreshold), OptionalFloat.of(absoluteMaxThreshold));
            }

            public ConfiguredSymptom resolve() {
                return new ConfiguredSymptom(symptom, stages.orElse(symptom.value().getDefaultStages()),
                        absoluteMinThreshold.orElse(symptom.value().getMinThreshold()),
                        absoluteMaxThreshold.orElse(symptom.value().getMaxThreshold()));
            }
        }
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
