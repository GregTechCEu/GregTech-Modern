package com.gregtechceu.gtceu.api.registry.registrate.builder.medicalcondition;

import com.gregtechceu.gtceu.api.data.medicalcondition.ConfiguredSymptom;
import com.gregtechceu.gtceu.api.data.medicalcondition.IdleProgressionType;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.AbstractBuilder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.providers.ProviderType;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.Tolerate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Accessors(fluent = true)
@SuppressWarnings("FieldCanBeLocal") // no they cant???
public class MedicalConditionBuilder<P> extends AbstractBuilder<MedicalCondition, MedicalCondition, P, MedicalConditionBuilder<P>> {
    @Setter
    private int color = 0xffffff;
    @Setter
    private float maxProgression = 0.0f;
    @Setter
    private IdleProgressionType progressionType = IdleProgressionType.NONE;
    @Setter
    private float progressionRate = 0f;
    @Setter
    private boolean canBePermanent = false;
    @Setter
    private Consumer<GTRecipeBuilder> recipeModifier = $ -> {};
    private final List<ConfiguredSymptom.Unresolved> symptoms = new ArrayList<>();

    public MedicalConditionBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback) {
        super(owner, parent, name, callback, GTRegistries.Keys.MEDICAL_CONDITION);
        this.defaultLang();
    }

    public MedicalConditionBuilder<P> defaultLang() {
        return super.lang(v -> v.id.toLanguageKey("medical_condition"));
    }

    public MedicalConditionBuilder<P> lang(String name) {
        return super.lang(v -> v.id.toLanguageKey("medical_condition"), name);
    }

    public MedicalConditionBuilder<P> lang(String name, String affectedLang) {
        return setData(ProviderType.LANG, (ctx, prov) -> {
            prov.add(ctx.getId().toLanguageKey("medical_condition"), name);
            prov.add(ctx.getId().toLanguageKey("medical_condition") + MedicalCondition.AFFECTED_SUFFIX, affectedLang);
        });
    }

    @Tolerate
    public MedicalConditionBuilder<P> symptoms(ConfiguredSymptom.Unresolved... symptoms) {
        this.symptoms.addAll(Arrays.asList(symptoms));
        return this;
    }

    public MedicalConditionBuilder<P> symptom(ConfiguredSymptom.Unresolved symptom) {
        symptoms.add(symptom);
        return this;
    }

    public MedicalConditionBuilder<P> symptom(Holder<Symptom> symptom, int stages, int absMinThreshold, int absMaxThreshold) {
        return symptom(new ConfiguredSymptom.Unresolved(symptom, stages, absMinThreshold, absMaxThreshold));
    }

    public MedicalConditionBuilder<P> symptom(Holder<Symptom> symptom, int absMinThreshold, int absMaxThreshold) {
        return symptom(new ConfiguredSymptom.Unresolved(symptom, absMinThreshold, absMaxThreshold));
    }

    public MedicalConditionBuilder<P> symptom(Holder<Symptom> symptom, int stages) {
        return symptom(new ConfiguredSymptom.Unresolved(symptom, stages));
    }

    public MedicalConditionBuilder<P> symptom(Holder<Symptom> symptom) {
        return symptom(new ConfiguredSymptom.Unresolved(symptom));
    }

    @Override
    protected MedicalCondition createEntry() {
        return new MedicalCondition(ResourceLocation.fromNamespaceAndPath(getOwner().getModid(), getName()),
                color, maxProgression, progressionType, progressionRate, canBePermanent, recipeModifier,
                symptoms.stream().map(ConfiguredSymptom.Unresolved::resolve).toArray(ConfiguredSymptom[]::new));
    }
}
