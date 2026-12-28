package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTLangProvider;

public class HazardLang {

    public static void init(GTLangProvider provider) {
        generateHazardKeys(provider);
    }

    private static void generateHazardKeys(GTLangProvider provider) {
        provider.add("medical_condition.gtceu.tooltip.description", "HAZARDOUS");
        // Symptoms
        provider.add("symptom.gtceu.death", "Death");
        provider.add("symptom.gtceu.random_damage", "Occasional damage");
        provider.add("symptom.gtceu.health_debuff", "Lowered maximum health");
        provider.add("symptom.gtceu.air_supply_debuff", "Lowered lung capacity");
        provider.add("symptom.gtceu.mining_fatigue", "Fatigue");
        provider.add("symptom.gtceu.weakness", "Weakness");
        provider.add("symptom.gtceu.slowness", "Slowness");
        provider.add("symptom.gtceu.blindness", "Blindness");
        provider.add("symptom.gtceu.darkness", "Darkness");
        provider.add("symptom.gtceu.nausea", "Nausea");
        provider.add("symptom.gtceu.wither", "Necrosis");
        provider.add("symptom.gtceu.weak_poisoning", "Weak poisoning");
        provider.add("symptom.gtceu.poisoning", "Poisoning");
        provider.add("symptom.gtceu.hunger", "Increased appetite");

        // Hazard Triggers
        provider.add("tooltip.gtceu.hazard_trigger.caused_by", "Caused by:");
        provider.add("tooltip.gtceu.hazard_trigger.protection", "Protects from:");
        provider.add("tooltip.gtceu.hazard_trigger.inhalation", "Inhalation");
        provider.add("tooltip.gtceu.hazard_trigger.any", "Any contact");
        provider.add("tooltip.gtceu.hazard_trigger.skin_contact", "Skin contact");
        provider.add("tooltip.gtceu.hazard_trigger.none", "Nothing");

        // Antidote
        provider.add("antidote.gtceu.description", "§aAntidote §7Hold Shift to show details");
        provider.add("antidote.gtceu.description_shift", "§aCures these conditions:");
        provider.add("antidote.gtceu.description.effect_removed",
                "Removes %s%% of current conditions' effects");
        provider.add("antidote.gtceu.description.effect_removed.all",
                "Removes all of current conditions' effects");

        // Potion
        provider.add("potion.gtceu.tooltip.header", "§6Contains effects:");
        provider.add("potion.gtceu.tooltip.each", "%s %s §7for§r %s §7ticks with a§r %s%% §7chance of happening§r");

        // Poison
        provider.add("effect.gtceu.weak_poison", "Weak Poison");

        // Medical Deaths
        provider.add("death.attack.medical_condition.gtceu.asbestosis", "%1$s succumbed to mesothelioma");
        provider.add("death.attack.medical_condition.gtceu.silicosis", "%1$s didn't die of tuberculosis. It was silicosis");
        provider.add("death.attack.medical_condition.gtceu.arsenicosis", "%1$s got arsenic poisoning");
        provider.add("death.attack.medical_condition.gtceu.berylliosis", "%1$s mined emeralds a bit too greedily");
        provider.add("death.attack.medical_condition.gtceu.carcinogen", "%1$s got leukemia");
        provider.add("death.attack.medical_condition.gtceu.irritant", "%1$s got a §n§lREALLY§r bad rash");
        provider.add("death.attack.medical_condition.gtceu.methanol_poisoning", "%1$s tried to drink moonshine during the prohibition");
        provider.add("death.attack.medical_condition.gtceu.nausea", "%1$s spun until their head exploded");
        provider.add("death.attack.medical_condition.gtceu.none", "%1$s died of... nothing?");
        provider.add("death.attack.medical_condition.gtceu.carbon_monoxide_poisoning", "%1$s left the stove on");

        provider.add("death.attack.gtceu.poison", "%1$s was poisoned");
        provider.add("death.attack.gtceu.poison.player", "%1$s was poisoned by %2$s");
        provider.add("death.attack.gtceu.poison.item", "%1$s was poisoned by %2$s using %3$s");
    }
}
