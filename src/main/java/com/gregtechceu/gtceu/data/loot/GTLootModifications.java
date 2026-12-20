package com.gregtechceu.gtceu.data.loot;

import com.gregtechceu.gtceu.data.conditions.ConfigEnabledCondition;
import com.gregtechceu.gtceu.data.providers.GTLootModifierProvider;

import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.conditions.ICondition;

import static com.gregtechceu.gtceu.common.loot.condition.GTConfigValueCondition.addLootConfigEnabled;
import static com.gregtechceu.gtceu.data.loot.GTChestLoot.*;
import static net.minecraft.world.level.storage.loot.BuiltInLootTables.*;

public class GTLootModifications {

    private static final LootItemCondition[] LOOT_CONFIG_ENABLED = { addLootConfigEnabled().build() };

    public static void init(GTLootModifierProvider provider) {
        provider.addAddTableModifier(SPAWN_BONUS_CHEST, SPAWN_BONUS_CHEST_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(SIMPLE_DUNGEON, SIMPLE_DUNGEON_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(DESERT_PYRAMID, DESERT_PYRAMID_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(JUNGLE_TEMPLE, JUNGLE_TEMPLE_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(JUNGLE_TEMPLE_DISPENSER, JUNGLE_TEMPLE_DISPENSER_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(ABANDONED_MINESHAFT, ABANDONED_MINESHAFT_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(VILLAGE_WEAPONSMITH, VILLAGE_WEAPONSMITH_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(STRONGHOLD_CROSSING, STRONGHOLD_CROSSING_EXTRA, LOOT_CONFIG_ENABLED);
        provider.addAddTableModifier(STRONGHOLD_CORRIDOR, STRONGHOLD_CORRIDOR_EXTRA, LOOT_CONFIG_ENABLED);
    }
}
