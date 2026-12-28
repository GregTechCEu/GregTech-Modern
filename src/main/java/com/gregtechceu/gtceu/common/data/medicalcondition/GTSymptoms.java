package com.gregtechceu.gtceu.common.data.medicalcondition;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.api.registry.registrate.entry.SimpleEntry;
import com.gregtechceu.gtceu.common.data.GTMobEffects;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.ApiStatus;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@ApiStatus.NonExtendable
public interface GTSymptoms {

    ResourceLocation SYMPTOM_HEALTH_DEBUFF_ID = GTCEu.id("health_debuff");
    ResourceLocation SYMPTOM_MINING_FATIGUE_ID = GTCEu.id("attack_speed_debuff");
    ResourceLocation SYMPTOM_WEAKNESS_ID = GTCEu.id("weakness_debuff");
    ResourceLocation SYMPTOM_SLOWNESS_ID = GTCEu.id("slowness_debuff");

    // spotless:off
    SimpleEntry<Symptom> DEATH = REGISTRATE.symptom("death")
            .defaultThreshold(1.0f, 1.0f)
            .progressionEffect((tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                if (stage > 0) {
                    Player player = tracker.getPlayer();
                    // this should replicate the logic in LivingEntity#kill, but
                    // with the medical condition's damage type instead of `generic_kill`.
                    DamageSources damageSources = player.damageSources();
                    ResourceKey<DamageType> damageType = condition.getDamageType();
                    DamageSource source = damageType != null ? damageSources.source(damageType) : damageSources.generic();
                    player.hurt(source, Symptom.DAMAGE_THAT_WILL_SURELY_KILL_AND_HAS_SOME_PRECISION_LEFT);
                }
            })
            .register();

    SimpleEntry<Symptom> RANDOM_DAMAGE = REGISTRATE.symptom("random_damage")
            .defaultStages(10)
            .defaultThreshold(0.2f, 1.0f)
            .tickEffect((tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                if (stage == 0) return;

                int stages = configuredSymptom.getStages();
                Player player = tracker.getPlayer();
                if (player.getRandom().nextInt(stages * 500 / stage) == 0) {
                    DamageSources damageSources = player.damageSources();
                    ResourceKey<DamageType> damageType = condition.getDamageType();
                    DamageSource source = damageType != null ? damageSources.source(damageType) : damageSources.generic();
                    player.hurt(source, 0.5f);
                }
            })
            .register();

    // default is 20, stage 10 result will be 10
    // the health debuff stage is a special case because it has to resync the player's current health to the client
    SimpleEntry<Symptom> HEALTH_DEBUFF = REGISTRATE.symptom("health_debuff")
            .defaultStages(10)
            .progressionEffect((tracker, $1, $2, symptom, stage) -> {
                Player player = tracker.getPlayer();
                AttributeInstance instance = player.getAttribute(Attributes.MAX_HEALTH);
                if (instance == null) {
                    return;
                }
                instance.removeModifier(SYMPTOM_HEALTH_DEBUFF_ID);

                if (stage != 0) {
                    instance.addPermanentModifier(new AttributeModifier(SYMPTOM_HEALTH_DEBUFF_ID,
                            -stage, AttributeModifier.Operation.ADD_VALUE));
                }
                // reset the health data value so the max health change is applied immediately
                if (player.getHealth() > player.getMaxHealth()) {
                    player.setHealth(player.getHealth());
                }
            })
            .register();

    // default is 4, stage 10 result will be 1.6
    SimpleEntry<Symptom> MINING_FATIGUE = REGISTRATE.symptom("mining_fatigue")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.attributeModifier(0.04f, Attributes.ATTACK_SPEED, SYMPTOM_MINING_FATIGUE_ID))
            .register();

    // default is 2, stage 10 result will be 0.5
    SimpleEntry<Symptom> WEAKNESS = REGISTRATE.symptom("weakness")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.attributeModifier(0.025f, Attributes.ATTACK_DAMAGE, SYMPTOM_WEAKNESS_ID))
            .register();

    // default is 0.1, stage 7 result will be 0.065
    // REMEMBER TO UPDATE TESTS IF YOU CHANGE THIS
    SimpleEntry<Symptom> SLOWNESS = REGISTRATE.symptom("slowness")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.attributeModifier(0.05f, Attributes.MOVEMENT_SPEED, SYMPTOM_SLOWNESS_ID))
            .register();

    // default is 300, stage 10 result will be 200
    SimpleEntry<Symptom> AIR_SUPPLY_DEBUFF = REGISTRATE.symptom("air_supply_debuff")
            .defaultStages(10)
            .progressionEffect((tracker, condition, configuredSymptom, baseSymptom, stage) -> {
                if (stage != 0) {
                    tracker.getPlayer().gtceu$setMaxAirSupply(tracker.getPlayer().gtceu$getOriginalMaxAirSupply() - 10 * stage);
                } else {
                    tracker.getPlayer().gtceu$setMaxAirSupply(-1);
                }
            })
            .register();

    SimpleEntry<Symptom> BLINDNESS = REGISTRATE.symptom("blindness")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.BLINDNESS))
            .register();
    SimpleEntry<Symptom> DARKNESS = REGISTRATE.symptom("darkness")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.DARKNESS))
            .register();
    SimpleEntry<Symptom> NAUSEA = REGISTRATE.symptom("nausea")
            .defaultThreshold(0.95f, 1.0f)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.CONFUSION))
            .register();
    SimpleEntry<Symptom> WITHER = REGISTRATE.symptom("wither")
            .defaultThreshold(1.0f, 1.0f)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.WITHER))
            .register();
    SimpleEntry<Symptom> WEAK_POISONING = REGISTRATE.symptom("weak_poisoning")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.mobEffect(GTMobEffects.WEAK_POISON))
            .register();
    SimpleEntry<Symptom> POISONING = REGISTRATE.symptom("poisoning")
            .defaultStages(10)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.POISON))
            .register();
    SimpleEntry<Symptom> HUNGER = REGISTRATE.symptom("hunger")
            .defaultStages(5)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.HUNGER))
            .register();
    SimpleEntry<Symptom> LEVITATION = REGISTRATE.symptom("levitation")
            .defaultThreshold(1.0f, 1.0f)
            .progressionEffect(Symptom.Effect.mobEffect(MobEffects.LEVITATION))
            .register();;

    // spotless:on

    static void init() {}
}
