package com.gregtechceu.gtceu.common.medicalcondition;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.medicalcondition.*;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.effect.GTMobEffectUtil;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.function.OptionalFloat;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;

import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.*;
import lombok.Getter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.*;
import java.util.function.Function;

public class MedicalConditionTracker implements INBTSerializable<CompoundTag> {

    @Getter
    @VisibleForTesting
    final Reference2FloatOpenHashMap<MedicalCondition> medicalConditions = new Reference2FloatOpenHashMap<>();
    private final Set<MedicalCondition> permanentConditions = new ReferenceOpenHashSet<>();
    private final Object2IntMap<ConfiguredSymptom> activeSymptoms = new Object2IntOpenHashMap<>();
    // set of currently active mob effects (keyed by type for easy access; null values are removal markers)
    private final Reference2ObjectMap<Holder<MobEffect>, @Nullable MobEffectInstance> activeMobEffects = new Reference2ObjectOpenHashMap<>();
    private final Reference2ReferenceMap<Holder<MobEffect>, ConfiguredSymptom> mobEffectSources = new Reference2ReferenceOpenHashMap<>();

    private final Set<MedicalCondition> flaggedForRemoval = new ReferenceOpenHashSet<>();

    @Getter
    private final Player player;

    // empty value means it was removed
    private final Reference2ObjectMap<MedicalCondition, OptionalFloat> changedSinceLastSync = new Reference2ObjectOpenHashMap<>();

    @ApiStatus.Internal
    public static MedicalConditionTracker create(IAttachmentHolder holder) {
        if (holder instanceof Player player) {
            return new MedicalConditionTracker(player);
        } else {
            // its fineee
            // noinspection DataFlowIssue
            return null;
        }
    }

    private MedicalConditionTracker(Player player) {
        this.player = player;
    }

    public void removeMedicalCondition(MedicalCondition condition) {
        removeMedicalCondition(condition, false);
    }

    @ApiStatus.Internal
    public void serverTick() {
        for (var entry : this.activeMobEffects.entrySet()) {
            MobEffectInstance effect = entry.getValue();
            if (effect == null) {
                player.removeEffect(entry.getKey());
            } else {
                player.addEffect(GTMobEffectUtil.copyWithDuration(effect, Symptom.MOB_EFFECT_DURATION));
            }
        }

        for (MedicalCondition condition : medicalConditions.keySet()) {
            if (condition.idleProgressionType == IdleProgressionType.NONE ||
                    condition.idleProgressionRate == 0.0f) {
                continue;
            }
            if (permanentConditions.contains(condition) &&
                    condition.idleProgressionType == IdleProgressionType.HEAL) {
                // can't automatically heal permanent conditions.
                continue;
            }
            int multiplier = (condition.idleProgressionType == IdleProgressionType.HEAL) ? -1 : 1;
            medicalConditions.addTo(condition, condition.idleProgressionRate * multiplier);

            // removes MedicalConditions with <=0 progression
            if (medicalConditions.getFloat(condition) <= 0.0f) {
                removeMedicalCondition(condition);
            }
        }
        if (!medicalConditions.isEmpty()) {
            updateActiveSymptoms(true);
        }
    }

    public void clientTick() {
        if (!medicalConditions.isEmpty()) {
            updateActiveSymptoms(false);
        }
    }

    public void progressRelatedCondition(Either<Material, MaterialEntry> either, int count) {
        HazardProperty property = either.map(Function.identity(), MaterialEntry::material).getProperty(PropertyKey.HAZARD);
        if (property == null) return;
        int amount = either.map(m -> 1, e -> GTMath.saturatedCast(e.getMaterialAmount() / GTValues.M));

        float strength = count * amount * property.progressionMultiplier;
        progressCondition(property.condition.value(), strength);
    }

    /**
     * Progress a condition {@code condition} by {@code progression} counts.<br>
     * This is invoked with negative values on antidote/cure consumption.
     *
     * @param condition   MedicalCondition to heal
     * @param progression amount of progression to decrease
     */
    public void progressCondition(MedicalCondition condition, float progression) {
        // if progression is negative, remove zeroed conditions as well
        if (progression < 0.0f && -progression >= medicalConditions.getFloat(condition)) {
            removeMedicalCondition(condition, false);
        } else {
            if (player.isCreative()) return;

            medicalConditions.addTo(condition, progression);
            changedSinceLastSync.put(condition, OptionalFloat.of(medicalConditions.getFloat(condition)));
        }
        updateActiveSymptoms(true);
    }

    private void removeMedicalCondition(MedicalCondition condition, boolean isClientSide) {
        flaggedForRemoval.add(condition);
        permanentConditions.remove(condition);

        if (!isClientSide) {
            changedSinceLastSync.put(condition, OptionalFloat.empty());
        }
    }

    public @UnmodifiableView Object2IntMap<ConfiguredSymptom> getActiveSymptoms() {
        return Object2IntMaps.unmodifiable(this.activeSymptoms);
    }

    @VisibleForTesting
    void updateActiveSymptoms(final boolean applyEffects) {
        for (var entry : medicalConditions.reference2FloatEntrySet()) {
            MedicalCondition condition = entry.getKey();
            if (flaggedForRemoval.contains(condition)) {
                continue;
            }
            float progression = entry.getFloatValue();
            if (progression >= condition.maxProgression * 2) {
                // If condition has been applied for 2x the maximum time, make it permanent.
                permanentConditions.add(condition);
            }

            for (ConfiguredSymptom configured : condition.symptoms) {
                int stage = Math.max(calculateStage(condition, progression, configured), 0);
                Holder<Symptom> symptom = configured.getSymptom();
                if (applyEffects) {
                    symptom.value().tick(this, condition, configured, stage);
                }

                var existingEntry = activeSymptoms.object2IntEntrySet()
                        .stream()
                        .filter(s -> s.getKey().getSymptom() == symptom)
                        .findFirst().orElse(null);
                boolean shouldApplyProgressionEffects = false;
                if (existingEntry == null || existingEntry.getKey() == configured) {
                    shouldApplyProgressionEffects = true;
                } else if (stage != 0) {
                    ConfiguredSymptom existing = existingEntry.getKey();
                    // if stage == 0, the following condition can't ever be true. thus the stage != 0 above.
                    if (configured.getRelativeHarshness() * stage > existing.getRelativeHarshness() * existingEntry.getIntValue()) {
                        this.removeSymptom(existing);
                        shouldApplyProgressionEffects = true;
                    }
                }

                if (shouldApplyProgressionEffects) {
                    if (stage == 0) {
                        this.removeSymptom(configured);
                    } else {
                        activeSymptoms.put(configured, stage);
                    }

                    if (applyEffects) {
                        symptom.value().applyProgression(this, condition, configured, stage);
                    }
                }
            }
        }

        if (flaggedForRemoval.isEmpty()) {
            return;
        }
        for (MedicalCondition condition : flaggedForRemoval) {
            Set<ConfiguredSymptom> toRemove = new HashSet<>();
            this.activeSymptoms.keySet().stream()
                    .filter(condition.symptoms::contains)
                    .forEach(symptom -> {
                        // reset all symptom effects for this condition
                        if (applyEffects) {
                            symptom.getSymptom().value().applyProgression(this, condition, symptom, 0);
                        }
                        toRemove.add(symptom);
                    });
            for (ConfiguredSymptom symptom : toRemove) {
                this.removeSymptom(symptom);
            }

            medicalConditions.removeFloat(condition);
        }
        flaggedForRemoval.clear();
    }

    private int calculateStage(MedicalCondition condition, float progression, ConfiguredSymptom symptom) {
        float minThreshold = symptom.getMinThreshold();
        float maxThreshold = symptom.getMaxThreshold();

        if (progression < minThreshold) {
            return 0;
        }
        if (progression >= maxThreshold) {
            return symptom.getStages();
        }
        float delta = Mth.inverseLerp(Math.min(progression, condition.maxProgression), minThreshold, maxThreshold);
        return (int) (delta * symptom.getStages());
    }

    private void removeSymptom(ConfiguredSymptom symptom) {
        this.activeSymptoms.removeInt(symptom);

        var iter = Reference2ReferenceMaps.fastIterator(this.mobEffectSources);
        while (iter.hasNext()) {
            var entry = iter.next();
            if (entry.getValue() == symptom) {
                iter.remove();
            }
        }
    }

    @ApiStatus.Internal
    public void removeMobEffect(Holder<MobEffect> type, ConfiguredSymptom source) {
        ConfiguredSymptom currentSource = this.mobEffectSources.get(type);
        if (!this.activeSymptoms.containsKey(currentSource)) {
            // if the symptom is no longer active, act as if the effect doesn't have a source
            currentSource = null;
        }
        if (currentSource == null || currentSource == source) {
            this.activeMobEffects.put(type, null);
            this.mobEffectSources.remove(type);
        }
    }

    @ApiStatus.Internal
    public void applyMobEffect(MobEffectInstance effect, ConfiguredSymptom source) {
        Holder<MobEffect> type = effect.getEffect();

        if (effect.getAmplifier() <= 0) {
            this.removeMobEffect(type, source);
        } else {
            effect = GTMobEffectUtil.copyWithDuration(effect, Symptom.MOB_EFFECT_DURATION);
            MobEffectInstance currentValue = this.activeMobEffects.get(type);
            if (currentValue == null) {
                this.activeMobEffects.put(type, effect);
                this.mobEffectSources.put(type, source);
            } else if (currentValue.update(effect)) {
                this.mobEffectSources.put(type, source);
            }
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        ListTag conditionsTag = new ListTag();
        for (var entry : this.medicalConditions.reference2FloatEntrySet()) {
            CompoundTag medicalConditionTag = new CompoundTag();
            medicalConditionTag.putString("condition", entry.getKey().id.toString());
            medicalConditionTag.putFloat("progression", entry.getFloatValue());
            conditionsTag.add(medicalConditionTag);
        }
        tag.put("medical_conditions", conditionsTag);

        ListTag permanentsTag = new ListTag();
        for (MedicalCondition condition : this.permanentConditions) {
            permanentsTag.add(StringTag.valueOf(condition.id.toString()));
        }
        tag.put("permanent_conditions", permanentsTag);

        ListTag activeEffectsTag = new ListTag();
        for (var entry : this.activeMobEffects.reference2ObjectEntrySet()) {
            CompoundTag effectTag = new CompoundTag();

            Holder<MobEffect> type = entry.getKey();

            MobEffectInstance effect = entry.getValue();
            if (effect == null) {
                effectTag.put("id", MobEffect.CODEC.encodeStart(NbtOps.INSTANCE, type).getOrThrow());
                effectTag.putBoolean("remove", true);
            } else {
                effectTag.put("effect", effect.save());

                ConfiguredSymptom source = this.mobEffectSources.get(type);
                // noinspection ConstantValue -- it lies
                if (source != null && source.getSource() != null) {
                    CompoundTag sourceTag = new CompoundTag();
                    sourceTag.putString("condition", source.getSource().getId().toString());
                    sourceTag.putString("symptom", source.getSymptom().getRegisteredName());

                    effectTag.put("source", sourceTag);
                }
            }

            activeEffectsTag.add(effectTag);
        }
        tag.put("active_effects", activeEffectsTag);

        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        // ensure the medical condition map(s) is actually empty before loading.
        // IDK if this actually happens, but better be safe than sorry.
        this.medicalConditions.clear();
        this.permanentConditions.clear();
        this.activeMobEffects.clear();
        this.mobEffectSources.clear();

        ListTag medicalConditionsTag = tag.getList("medical_conditions", Tag.TAG_COMPOUND);
        for (int i = 0; i < medicalConditionsTag.size(); i++) {
            CompoundTag medicalConditionTag = medicalConditionsTag.getCompound(i);

            MedicalCondition condition = GTRegistries.MEDICAL_CONDITIONS.get(GTCEu.id(medicalConditionTag.getString("condition")));
            if (condition == null) continue;

            float progression = medicalConditionTag.getFloat("progression");

            this.medicalConditions.put(condition, progression);
        }

        ListTag permanentConditionsTag = tag.getList("permanent_conditions", Tag.TAG_STRING);
        for (int i = 0; i < permanentConditionsTag.size(); ++i) {
            MedicalCondition condition = GTRegistries.MEDICAL_CONDITIONS.get(GTCEu.id(permanentConditionsTag.getString(i)));
            if (condition == null) continue;

            this.permanentConditions.add(condition);
        }

        ListTag activeEffectsTag = tag.getList("active_effects", Tag.TAG_COMPOUND);
        for (int i = 0; i < activeEffectsTag.size(); i++) {
            CompoundTag effectTag = medicalConditionsTag.getCompound(i);

            if (effectTag.getBoolean("remove")) {
                var type = MobEffect.CODEC.parse(NbtOps.INSTANCE, effectTag.get("id")).resultOrPartial(GTCEu.LOGGER::error);
                if (type.isPresent()) {
                    this.activeMobEffects.put(type.get(), null);
                }
                continue;
            }

            MobEffectInstance effect = MobEffectInstance.load(effectTag.getCompound("effect"));
            if (effect == null) continue;

            Holder<MobEffect> type = effect.getEffect();
            this.activeMobEffects.put(type, effect);

            if (effectTag.contains("source", Tag.TAG_COMPOUND)) {
                CompoundTag sourceTag = effectTag.getCompound("source");
                MedicalCondition sourceCondition = GTRegistries.MEDICAL_CONDITIONS.get(GTCEu.id(sourceTag.getString("condition")));
                if (sourceCondition == null) continue;

                Holder<Symptom> symptom = GTRegistries.SYMPTOMS.getHolder(GTCEu.id(sourceTag.getString("symptom"))).orElse(null);
                if (symptom == null) continue;

                // TODO make this saner
                for (ConfiguredSymptom possibleSource : sourceCondition.getSymptoms()) {
                    if (possibleSource.getSymptom().equals(symptom)) {
                        this.mobEffectSources.put(type, possibleSource);
                        break;
                    }
                }
            }
        }
    }

    @ApiStatus.Internal
    public enum SyncHandler implements AttachmentSyncHandler<MedicalConditionTracker> {

        INSTANCE;

        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer player) {
            return holder == player;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buf, MedicalConditionTracker tracker, boolean initialSync) {
            buf.writeVarInt(tracker.changedSinceLastSync.size());
            for (var entry : tracker.changedSinceLastSync.entrySet()) {
                buf.writeById(GTRegistries.MEDICAL_CONDITIONS::getId, entry.getKey());

                boolean removed = entry.getValue().isEmpty();
                buf.writeBoolean(removed);
                if (!removed) {
                    buf.writeFloat(entry.getValue().getAsFloat());
                }
            }
            tracker.changedSinceLastSync.clear();
        }

        @Override
        public @Nullable MedicalConditionTracker read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf,
                                                      @Nullable MedicalConditionTracker tracker) {
            if (!(holder instanceof Player player)) {
                return null;
            }
            if (tracker == null) {
                // initial sync, create a new tracker instance for the client
                tracker = new MedicalConditionTracker(player);
            }

            int size = buf.readVarInt();
            for (int i = 0; i < size; i++) {
                MedicalCondition condition = buf.readById(GTRegistries.MEDICAL_CONDITIONS::byId);

                boolean removed = buf.readBoolean();
                if (removed) {
                    tracker.removeMedicalCondition(condition, true);
                } else {
                    tracker.medicalConditions.put(condition, buf.readFloat());
                }
            }
            // clear the change map in case something got in it somehow (shouldn't happen, but better safe than sorry)
            tracker.changedSinceLastSync.clear();

            return tracker;
        }
    }
}
