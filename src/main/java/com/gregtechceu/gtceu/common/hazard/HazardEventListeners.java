package com.gregtechceu.gtceu.common.hazard;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.common.capability.MedicalConditionTracker;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;

import com.mojang.datafixers.util.Either;

import java.util.function.UnaryOperator;

@EventBusSubscriber(modid = GTCEu.MOD_ID)
public class HazardEventListeners {

    @SubscribeEvent
    public static void tickPlayerHazards(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        // update the tracker every second, including clearing everything when the config changes.
        if (player.tickCount % 20 != 0) {
            return;
        }

        MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
        if (!ConfigHolder.INSTANCE.gameplay.hazardsEnabled) {
            // clear everything if the config is disabled
            for (MedicalCondition medicalCondition : tracker.getMedicalConditions().keySet()) {
                tracker.removeMedicalCondition(medicalCondition);
            }
            return;
        }

        IItemHandler inventory = player.getCapability(Capabilities.ItemHandler.ENTITY, null);
        if (inventory == null) {
            return;
        }

        tracker.tick();

        for (int i = 0; i < inventory.getSlots(); ++i) {
            ItemStack stack = inventory.getStackInSlot(i);
            Either<Material, MaterialEntry> hazardMaterial = HazardProperty.getValidHazardMaterial(stack);
            if (hazardMaterial == null) {
                continue;
            }

            var material = hazardMaterial.map(UnaryOperator.identity(), MaterialEntry::material);
            HazardProperty property = material.getProperty(PropertyKey.HAZARD);
            if (property == null) continue;

            if (property.hazardTrigger.protectionType().isProtected(player)) {
                // entity has proper safety equipment, so damage it per material every 5 seconds.
                property.hazardTrigger.protectionType().damageEquipment(player, 1);
                // don't progress this material condition if entity is protected
            } else {
                hazardMaterial.ifLeft(m -> tracker.progressRelatedCondition(m, stack.getCount()));
                hazardMaterial.ifRight(m -> tracker.progressRelatedCondition(m, stack.getCount()));
            }
        }
    }

    @SubscribeEvent
    public static void onHazardousItemEaten(LivingEntityUseItemEvent.Finish event) {
        if (!ConfigHolder.INSTANCE.gameplay.hazardsEnabled) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }

        ItemStack usedItem = event.getItem();
        // TODO check if this is inverted
        if (usedItem.getFoodProperties(player) != null) {
            return;
        }
        MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);

        var hazardMaterial = HazardProperty.getValidHazardMaterial(usedItem);
        if (hazardMaterial == null) {
            return;
        }

        Material material = hazardMaterial.map(UnaryOperator.identity(), MaterialEntry::material);
        HazardProperty property = material.getProperty(PropertyKey.HAZARD);
        if (property != null && property.hazardTrigger == HazardProperty.HazardTrigger.CONSUMPTION) {
            hazardMaterial.ifLeft(m -> tracker.progressRelatedCondition(m, 1));
            hazardMaterial.ifRight(m -> tracker.progressRelatedCondition(m, 1));
        }
    }

    @SubscribeEvent
    public static void reduceMiningSpeedFromMiningFatigueSymptom(PlayerEvent.BreakSpeed event) {
        if (!ConfigHolder.INSTANCE.gameplay.hazardsEnabled) {
            return;
        }
        Player player = event.getEntity();

        if (!player.getAttributes().hasModifier(Attributes.ATTACK_SPEED, Symptom.SYMPTOM_MINING_FATIGUE_ID)) {
            return;
        }
        AttributeModifier miningFatigueModifier = player.getAttributes()
                .getInstance(Attributes.ATTACK_SPEED).getModifier(Symptom.SYMPTOM_MINING_FATIGUE_ID);
        assert miningFatigueModifier != null;

        // implicitly cast to float here so it's not done 4 times in the below switch statement
        double baseValue = event.getNewSpeed();
        // mimic how AttributeInstance handles modifiers
        event.setNewSpeed((float) switch (miningFatigueModifier.operation()) {
            case ADD_VALUE -> baseValue + miningFatigueModifier.amount();
            case ADD_MULTIPLIED_BASE -> baseValue + baseValue * miningFatigueModifier.amount();
            case ADD_MULTIPLIED_TOTAL -> baseValue * (1.0 + miningFatigueModifier.amount());
        });
    }
}
