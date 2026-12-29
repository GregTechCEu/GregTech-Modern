package com.gregtechceu.gtceu.api.registry.registrate.builder.medicalcondition;

import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.SimpleEntry;

import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.AbstractBuilder;
import com.tterrag.registrate.builders.BuilderCallback;

public class SymptomBuilder<P> extends AbstractBuilder<Symptom, Symptom, P, SymptomBuilder<P>> {

    private int defaultStages = 1;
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
    private float minThreshold = 0.0f;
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
    private float maxThreshold = 1.0f;

    private Symptom.Effect progressionEffect = Symptom.Effect.NO_OP;
    private Symptom.Effect tickEffect = Symptom.Effect.NO_OP;

    public SymptomBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback) {
        super(owner, parent, name, callback, GTRegistries.Keys.SYMPTOM);
    }

    public SymptomBuilder<P> defaultStages(int defaultStages) {
        this.defaultStages = defaultStages;
        return this;
    }

    public SymptomBuilder<?> minThreshold(float minRelative) {
        this.minThreshold = minRelative;
        return this;
    }

    public SymptomBuilder<?> maxThreshold(float maxRelative) {
        this.maxThreshold = maxRelative;
        return this;
    }

    public SymptomBuilder<P> defaultThreshold(float minRelative, float maxRelative) {
        this.minThreshold = minRelative;
        this.maxThreshold = maxRelative;
        return this;
    }

    public SymptomBuilder<P> progressionEffect(Symptom.Effect progressionEffect) {
        this.progressionEffect = progressionEffect;
        return this;
    }

    public SymptomBuilder<P> tickEffect(Symptom.Effect tickEffect) {
        this.tickEffect = tickEffect;
        return this;
    }

    public SymptomBuilder<P> effects(Symptom.Effect progressionEffect, Symptom.Effect tickEffect) {
        this.progressionEffect = progressionEffect;
        this.tickEffect = tickEffect;
        return this;
    }

    @Override
    protected Symptom createEntry() {
        return new Symptom(defaultStages, minThreshold, maxThreshold, progressionEffect, tickEffect);
    }

    @Override
    protected SimpleEntry<Symptom> createEntryWrapper(DeferredHolder<Symptom, Symptom> delegate) {
        return new SimpleEntry<>(getOwner(), delegate);
    }

    @Override
    public SimpleEntry<Symptom> register() {
        return (SimpleEntry<Symptom>) super.register();
    }
}
