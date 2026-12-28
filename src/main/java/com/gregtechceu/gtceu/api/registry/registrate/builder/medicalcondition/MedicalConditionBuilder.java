package com.gregtechceu.gtceu.api.registry.registrate.builder.medicalcondition;

import com.gregtechceu.gtceu.api.data.medicalcondition.ConfiguredSymptom;
import com.gregtechceu.gtceu.api.data.medicalcondition.IdleProgressionType;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.builder.datapack.DamageTypeBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MedicalConditionEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.AbstractBuilder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.providers.ProviderType;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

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

    private Consumer<DamageTypeBuilder> damageTypeBuilder;
    private @Nullable ResourceKey<DamageType> damageType;
    private boolean usesExistingDamageType;

    public MedicalConditionBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback) {
        super(owner, parent, name, callback, GTRegistries.Keys.MEDICAL_CONDITION);
        this.defaultLang();
        this.defaultDamageType();
    }

    public MedicalConditionBuilder<P> defaultLang() {
        return lang(v -> Util.makeDescriptionId("medical_condition", v.id));
    }

    public MedicalConditionBuilder<P> lang(String name) {
        return lang(v -> Util.makeDescriptionId("medical_condition", v.id), name);
    }

    public MedicalConditionBuilder<P> lang(String name, String affectedName) {
        return setData(ProviderType.LANG, (ctx, prov) -> {
            String descriptionId = Util.makeDescriptionId("medical_condition", ctx.getId());
            prov.add(descriptionId, name);
            prov.add(descriptionId + MedicalCondition.AFFECTED_SUFFIX, affectedName);
        });
    }

    public MedicalConditionBuilder<P> symptom(ConfiguredSymptom.Unresolved... symptoms) {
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

    public MedicalConditionBuilder<P> defaultDamageType() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(getOwner().getModid(), getName());

        this.damageType = ResourceKey.create(Registries.DAMAGE_TYPE, id.withPrefix("medical_condition/"));
        this.damageTypeBuilder = b -> b
                .msgId(Util.makeDescriptionId("medical_condition", id))
                .scaling(DamageScaling.NEVER)
                .exhaustion(0.0f)
                .tag(DamageTypeTags.BYPASSES_ARMOR, DamageTypeTags.BYPASSES_SHIELD, DamageTypeTags.BYPASSES_INVULNERABILITY,
                        DamageTypeTags.BYPASSES_COOLDOWN, Tags.DamageTypes.IS_PHYSICAL);
        this.usesExistingDamageType = false;
        return this;
    }

    public MedicalConditionBuilder<P> damageType(Consumer<DamageTypeBuilder> builderConsumer) {
        this.damageTypeBuilder = this.damageTypeBuilder.andThen(builderConsumer);
        return this;
    }

    public MedicalConditionBuilder<P> useExistingDamageType(@Nullable ResourceKey<DamageType> damageType) {
        this.damageType = damageType;
        // disable default damage type tag addition if we're using an existing damage type
        this.damageTypeBuilder = b -> {};
        this.usesExistingDamageType = true;
        return this;
    }

    public MedicalConditionBuilder<P> noDamageType() {
        return useExistingDamageType(null);
    }

    @Override
    protected MedicalCondition createEntry() {
        return new MedicalCondition(ResourceLocation.fromNamespaceAndPath(getOwner().getModid(), getName()),
                color, maxProgression, progressionType, progressionRate, canBePermanent, recipeModifier, damageType,
                symptoms.stream().map(ConfiguredSymptom.Unresolved::resolve).toArray(ConfiguredSymptom[]::new));
    }

    @Override
    protected MedicalConditionEntry createEntryWrapper(DeferredHolder<MedicalCondition, MedicalCondition> delegate) {
        return new MedicalConditionEntry(getOwner(), delegate, damageTypeBuilder, damageType, usesExistingDamageType);
    }

    @Override
    public MedicalConditionEntry register() {
        return (MedicalConditionEntry) super.register();
    }
}
