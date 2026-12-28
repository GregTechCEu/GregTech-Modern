package com.gregtechceu.gtceu.api.registry.registrate.entry;

import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.datapack.DamageTypeBuilder;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;

import java.util.function.Consumer;

public class MedicalConditionEntry extends RegistryEntry<MedicalCondition, MedicalCondition> {

    /**
     * The damage type configurator. A damage type will not be registered if this is {@code null}.
     */
    private final Consumer<DamageTypeBuilder> damageTypeBuilder;
    private final boolean usesExistingDamageType;

    public MedicalConditionEntry(AbstractRegistrate<?> owner, DeferredHolder<MedicalCondition, MedicalCondition> key,
                                 Consumer<DamageTypeBuilder> damageTypeBuilder, boolean usesExistingDamageType) {
        super(owner, key);
        this.damageTypeBuilder = damageTypeBuilder;
        this.usesExistingDamageType = usesExistingDamageType;
    }

    public static class DamageTypeProvider {

        public static void registerDamageTypes(GTRegistrate registrate, BootstrapContext<DamageType> ctx) {
            registrate.getAll(GTRegistries.Keys.MEDICAL_CONDITION).forEach(e -> {
                if (!(e instanceof MedicalConditionEntry entry)) return;

                MedicalCondition condition = entry.value();
                // the condition doesn't have a damage type, skip it
                if (condition.getDamageType() == null) return;

                DamageTypeBuilder builder = new DamageTypeBuilder(registrate, condition.getDamageType());
                // always configure the damage type builder (even if it isn't registered) so people can add tags to existing damage types
                entry.damageTypeBuilder.accept(builder);
                // only register the damage type if the medical condition doesn't use an existing one
                if (!entry.usesExistingDamageType) builder.register(ctx);
            });
        }
    }
}
