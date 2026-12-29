package com.gregtechceu.gtceu.api.registry.registrate.entry;

import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.datapack.DamageTypeBuilder;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class MedicalConditionEntry extends RegistryEntry<MedicalCondition, MedicalCondition> {

    /**
     * The damage type builder. A damage type will not be registered if this
     * is {@code null} or {@link getDamageType()} returns {@code null} (which are the same thing).
     */
    private final @Nullable DamageTypeBuilder damageTypeBuilder;
    private final boolean usesExistingDamageType;

    public MedicalConditionEntry(AbstractRegistrate<?> owner, DeferredHolder<MedicalCondition, MedicalCondition> key,
                                 Consumer<DamageTypeBuilder> damageTypeBuilderConsumer,
                                 @Nullable ResourceKey<DamageType> damageType, boolean usesExistingDamageType) {
        super(owner, key);

        if (damageType != null) {
            this.damageTypeBuilder = new DamageTypeBuilder(owner, damageType);
            // always configure the damage type builder (even if it isn't registered) so people can add tags to existing damage types
            damageTypeBuilderConsumer.accept(this.damageTypeBuilder);
        } else {
            this.damageTypeBuilder = null;
        }
        this.usesExistingDamageType = usesExistingDamageType;
    }

    public @Nullable ResourceKey<DamageType> getDamageType() {
        return get().getDamageType();
    }

    public static class DamageTypeProvider {

        public static void registerDamageTypes(GTRegistrate registrate, BootstrapContext<DamageType> ctx) {
            registrate.getAll(GTRegistries.Keys.MEDICAL_CONDITION).forEach(e -> {
                if (!(e instanceof MedicalConditionEntry condition)) return;

                // the condition doesn't have a damage type, skip it
                if (condition.damageTypeBuilder == null || condition.getDamageType() == null) return;
                // only register the damage type if the medical condition doesn't use an existing one
                if (!condition.usesExistingDamageType) {
                    condition.damageTypeBuilder.register(ctx);
                }
            });
        }
    }
}
