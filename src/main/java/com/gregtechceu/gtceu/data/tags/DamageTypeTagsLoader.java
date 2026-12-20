package com.gregtechceu.gtceu.data.tags;

import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTDamageTypes;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.Tags;

import com.tterrag.registrate.providers.RegistrateTagsProvider;

public class DamageTypeTagsLoader {
    
    public static void init(RegistrateTagsProvider.Impl<DamageType> provider) {
        provider.addTag(DamageTypeTags.IS_FIRE).add(GTDamageTypes.HEAT);
        provider.addTag(Tags.DamageTypes.IS_POISON).add(GTDamageTypes.CHEMICAL);
        provider.addTag(DamageTypeTags.IS_LIGHTNING).add(GTDamageTypes.ELECTRIC);
        provider.addTag(DamageTypeTags.WITHER_IMMUNE_TO).add(GTDamageTypes.RADIATION);

        provider.addTag(Tags.DamageTypes.IS_PHYSICAL)
                .add(GTDamageTypes.HEAT, GTDamageTypes.TURBINE);
        provider.addTag(Tags.DamageTypes.IS_ENVIRONMENT)
                .add(GTDamageTypes.RADIATION, GTDamageTypes.CHEMICAL, GTDamageTypes.ELECTRIC);

        var bypassesArmor = provider.addTag(DamageTypeTags.BYPASSES_ARMOR)
                .add(GTDamageTypes.HEAT, GTDamageTypes.CHEMICAL, GTDamageTypes.RADIATION, GTDamageTypes.TURBINE);
        for (MedicalCondition condition : GTRegistries.MEDICAL_CONDITIONS) {
            bypassesArmor.add(condition.getDamageType());
        }
    }
}
