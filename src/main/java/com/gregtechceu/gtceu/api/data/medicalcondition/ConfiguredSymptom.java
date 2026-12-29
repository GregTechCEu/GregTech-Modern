package com.gregtechceu.gtceu.api.data.medicalcondition;

import com.gregtechceu.gtceu.utils.function.OptionalFloat;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;
import java.util.StringJoiner;

public final class ConfiguredSymptom {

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
            this(symptom, OptionalInt.empty(), OptionalFloat.of(absoluteMinThreshold), OptionalFloat.of(absoluteMaxThreshold));
        }

        public Unresolved(Holder<Symptom> symptom, int stages, float absoluteMinThreshold, float absoluteMaxThreshold) {
            this(symptom, OptionalInt.of(stages), OptionalFloat.of(absoluteMinThreshold), OptionalFloat.of(absoluteMaxThreshold));
        }

        public ConfiguredSymptom resolve() {
            return new ConfiguredSymptom(symptom, stages.orElse(symptom.value().getDefaultStages()),
                    absoluteMinThreshold.orElse(symptom.value().getMinThreshold()),
                    absoluteMaxThreshold.orElse(symptom.value().getMaxThreshold()));
        }
    }
}
