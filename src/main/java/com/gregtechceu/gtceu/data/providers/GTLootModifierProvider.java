package com.gregtechceu.gtceu.data.providers;

import com.gregtechceu.gtceu.data.GTProviderTypes;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.RegistrateProvider;
import org.apache.commons.lang3.ArrayUtils;

import java.util.concurrent.CompletableFuture;

public class GTLootModifierProvider extends GlobalLootModifierProvider implements RegistrateProvider {

    private final AbstractRegistrate<?> owner;

    public GTLootModifierProvider(AbstractRegistrate<?> owner, PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, owner.getModid());
        this.owner = owner;
    }

    @Override
    protected void start() {
        owner.genData(GTProviderTypes.GLOBAL_LOOT_MODIFIER, this);
    }

    @Override
    public LogicalSide getSide() {
        return LogicalSide.SERVER;
    }

    public void addAddTableModifier(ResourceKey<LootTable> targetLootTableId, ResourceKey<LootTable> addedLootTableId,
                                    LootItemCondition... conditions) {
        conditions = ArrayUtils.add(conditions, LootTableIdCondition.builder(targetLootTableId.location()).build());
        add(addedLootTableId.location().getPath(), new AddTableLootModifier(conditions, addedLootTableId));
    }
}
