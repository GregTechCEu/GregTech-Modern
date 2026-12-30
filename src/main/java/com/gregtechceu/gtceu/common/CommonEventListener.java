package com.gregtechceu.gtceu.common;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.GTAttributeModifierIds;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.compat.EUToFEProvider;
import com.gregtechceu.gtceu.api.cosmetics.CapeRegistry;
import com.gregtechceu.gtceu.api.cosmetics.event.RegisterGTCapesEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.data.medicalcondition.Symptom;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.item.armor.ArmorComponentItem;
import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.module.AttributeItemModule;
import com.gregtechceu.gtceu.api.item.module.IModularItem;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.api.item.module.TieredAttributeItemModule;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilableItemStack;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.capability.EnvironmentalHazardSavedData;
import com.gregtechceu.gtceu.common.capability.LocalizedHazardSavedData;
import com.gregtechceu.gtceu.common.capability.MedicalConditionTracker;
import com.gregtechceu.gtceu.common.capability.WorldIDSaveData;
import com.gregtechceu.gtceu.common.commands.GTCommands;
import com.gregtechceu.gtceu.common.commands.HazardCommands;
import com.gregtechceu.gtceu.common.commands.MedicalConditionCommands;
import com.gregtechceu.gtceu.common.cosmetics.GTCapes;
import com.gregtechceu.gtceu.common.data.*;
import com.gregtechceu.gtceu.common.data.GTDamageTypes;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.fluid.potion.BottleItemFluidHandler;
import com.gregtechceu.gtceu.common.fluid.potion.PotionItemFluidHandler;
import com.gregtechceu.gtceu.common.item.armor.IJetpack;
import com.gregtechceu.gtceu.common.item.behavior.ToggleEnergyConsumerBehavior;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.gregtechceu.gtceu.common.module.AttackDamageItemModule;
import com.gregtechceu.gtceu.common.module.AttackSpeedItemModule;
import com.gregtechceu.gtceu.common.module.JetpackModule;
import com.gregtechceu.gtceu.common.module.JumpBoostItemModule;
import com.gregtechceu.gtceu.common.module.LiquidFuelJetpackModule;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.gregtechceu.gtceu.common.network.packets.SPacketSendWorldID;
import com.gregtechceu.gtceu.common.network.packets.SPacketSyncBedrockOreVeins;
import com.gregtechceu.gtceu.common.network.packets.SPacketSyncFluidVeins;
import com.gregtechceu.gtceu.common.network.packets.SPacketSyncOreVeins;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketAddHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketRemoveHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketSyncLevelHazards;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.loader.BedrockFluidLoader;
import com.gregtechceu.gtceu.data.loader.BedrockOreLoader;
import com.gregtechceu.gtceu.data.loader.GTOreLoader;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.integration.map.ClientCacheManager;
import com.gregtechceu.gtceu.integration.map.WaypointManager;
import com.gregtechceu.gtceu.integration.map.cache.server.ServerCache;
import com.gregtechceu.gtceu.utils.TaskHandler;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Either;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;

import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.gregtechceu.gtceu.utils.lang.FormattingUtil.toLowerCaseUnderscore;

@Mod.EventBusSubscriber(modid = GTCEu.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonEventListener {

    @SubscribeEvent
    public static void registerItemStackCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        final ItemStack itemStack = event.getObject();
        if (itemStack.getItem() instanceof PotionItem) {
            event.addCapability(GTCEu.id("potion_item_handler"), new PotionItemFluidHandler(itemStack));
        } else if (itemStack.is(Items.GLASS_BOTTLE)) {
            event.addCapability(GTCEu.id("bottle_item_handler"), new BottleItemFluidHandler(itemStack));
        }
        if (SpoilUtils.SPOILABLES.containsKey(itemStack.getItem())) {
            event.addCapability(GTCEu.id("spoilable_item"), new SpoilableItemStack(itemStack));
        }
    }

    @SubscribeEvent
    public static void registerEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player entity) {
            final MedicalConditionTracker tracker = new MedicalConditionTracker(entity);
            event.addCapability(GTCEu.id("medical_condition_tracker"), tracker);
        }
    }

    @SubscribeEvent
    public static void registerBlockEntityCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        event.addCapability(GTCEu.id("fe_capability"), new EUToFEProvider(event.getObject()));
    }

    @SubscribeEvent
    public static void registerCapes(RegisterGTCapesEvent event) {
        GTCapes.registerGTCapes(event);
        GTCapes.giveDevCapes(event);
    }

    @SubscribeEvent
    public static void tickPlayerHazards(TickEvent.PlayerTickEvent event) {
        if (event.side == LogicalSide.CLIENT || event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        // update the tracker every second, including clearing everything when the config changes.
        if (player.tickCount % 20 != 0) {
            return;
        }

        MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
        if (tracker == null) {
            return;
        }
        if (!ConfigHolder.INSTANCE.gameplay.hazardsEnabled) {
            for (MedicalCondition medicalCondition : tracker.getMedicalConditions().keySet()) {
                tracker.removeMedicalCondition(medicalCondition);
            }
            return;
        }

        IItemHandler inventory = player.getCapability(ForgeCapabilities.ITEM_HANDLER, null).resolve().orElse(null);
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
                continue;
            }
            hazardMaterial.ifLeft(m -> tracker.progressRelatedCondition(m, stack.getCount()));
            hazardMaterial.ifRight(m -> tracker.progressRelatedCondition(m, stack.getCount()));
        }
    }

    @SubscribeEvent
    public static void onItemUseFinished(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }

        ItemStack usedItem = event.getItem();
        if (!usedItem.isEdible()) {
            return;
        }
        MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
        if (tracker == null) {
            return;
        }

        var hazardMaterial = HazardProperty.getValidHazardMaterial(usedItem);
        if (hazardMaterial == null) {
            return;
        }

        var material = hazardMaterial.map(UnaryOperator.identity(), MaterialEntry::material);

        HazardProperty property = material.getProperty(PropertyKey.HAZARD);
        if (property.hazardTrigger == HazardProperty.HazardTrigger.CONSUMPTION) {
            hazardMaterial.ifLeft(m -> tracker.progressRelatedCondition(m, 1));
            hazardMaterial.ifRight(m -> tracker.progressRelatedCondition(m, 1));
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        var machine = MetaMachine.getMachine(event.getLevel(), event.getPos());
        if (machine != null)
            event.setCanceled(machine.onLeftClick(event.getEntity(), event.getHand(), event.getFace()));
    }

    @SubscribeEvent
    public static void onBreakEvent(BlockEvent.BreakEvent event) {
        var machine = MetaMachine.getMachine(event.getLevel(), event.getPos());
        if (machine != null) {
            if (!MachineOwner.canBreakOwnerMachine(event.getPlayer(), machine)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        GTCommands.register(event.getDispatcher(), event.getBuildContext());
        MedicalConditionCommands.register(event.getDispatcher(), event.getBuildContext());
        HazardCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void registerReloadListeners(AddReloadListenerEvent event) {
        GTRegistries.updateFrozenRegistry(event.getRegistryAccess());

        event.addListener(new GTOreLoader());
        event.addListener(new BedrockFluidLoader());
        event.addListener(new BedrockOreLoader());
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel) {
            TaskHandler.onTickUpdate(serverLevel);
            if (ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
                EnvironmentalHazardSavedData.getOrCreate(serverLevel).tick();
                LocalizedHazardSavedData.getOrCreate(serverLevel).tick();
            }
        }
    }

    @SubscribeEvent
    public static void worldLoad(LevelEvent.Load event) {
        if (event.getLevel().isClientSide()) {
            WaypointManager.updateDimension(event.getLevel());
        } else if (event.getLevel() instanceof ServerLevel serverLevel) {
            ServerCache.instance.maybeInitWorld(serverLevel);
        }
    }

    @SubscribeEvent
    public static void worldUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            TaskHandler.onWorldUnLoad(serverLevel);
            ServerCache.instance.invalidateWorld(serverLevel);
        } else if (event.getLevel().isClientSide()) {
            ClientCacheManager.saveCaches();
        }
    }

    @SubscribeEvent
    public static void serverStarting(ServerStartingEvent event) {
        ServerLevel mainLevel = event.getServer().overworld();
        WorldIDSaveData.init(mainLevel);
        CapeRegistry.registerToServer(mainLevel);
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        ServerCache.instance.clear();
    }

    @SubscribeEvent
    public static void onPlayerJoinServer(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            GTNetwork.sendToPlayer(serverPlayer, new SPacketSendWorldID());

            if (ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
                ServerLevel level = serverPlayer.serverLevel();
                var data = EnvironmentalHazardSavedData.getOrCreate(level);
                GTNetwork.sendToPlayer(serverPlayer, new SPacketSyncLevelHazards(data.getHazardZones()));
            }
            CapeRegistry.detectNewCapes(serverPlayer);
            CapeRegistry.loadCurrentCapesOnLogin(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null) {
            // if player == null, the /reload command was ran. sync to all players.
            GTNetwork.sendToAll(new SPacketSyncOreVeins(GTRegistries.ORE_VEINS.registry()));
            GTNetwork.sendToAll(new SPacketSyncFluidVeins(GTRegistries.BEDROCK_FLUID_DEFINITIONS.registry()));
            GTNetwork.sendToAll(new SPacketSyncBedrockOreVeins(GTRegistries.BEDROCK_ORE_DEFINITIONS.registry()));
        } else {
            // else it's a player logging in. sync to only that player.
            GTNetwork.sendToPlayer(player, new SPacketSyncOreVeins(GTRegistries.ORE_VEINS.registry()));
            GTNetwork.sendToPlayer(player,
                    new SPacketSyncFluidVeins(GTRegistries.BEDROCK_FLUID_DEFINITIONS.registry()));
            GTNetwork.sendToPlayer(player,
                    new SPacketSyncBedrockOreVeins(GTRegistries.BEDROCK_ORE_DEFINITIONS.registry()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEntityLivingFallEvent(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.getItemBySlot(EquipmentSlot.FEET).is(CustomTags.FALL_IMMUNE_WEARABLES)) {
            entity.fallDistance = 0;
            event.setCanceled(true);
            return;
        }
        if (entity instanceof ServerPlayer player) {
            if (player.fallDistance < 3.2f) {
                return;
            }

            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

            if (chest.getItem() instanceof ArmorComponentItem armor &&
                    armor.getArmorLogic() instanceof IJetpack jetpack &&
                    jetpack.canUseEnergy(chest, jetpack.getEnergyPerUse()) &&
                    player.fallDistance >= player.getHealth() + 3.2f) {
                IJetpack.performEHover(chest, player);
                player.fallDistance = 0;
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(CustomTags.FIRE_IMMUNE_WEARABLES)) {
            entity.clearFire();
        }

        for (ItemStack stack : entity.getArmorSlots()) {
            IModularItem modularItem = GTCapabilityHelper.getModularItem(stack);
            if (modularItem == null) continue;
            if (entity.level().isClientSide() && entity instanceof Player player && player.isLocalPlayer())
                modularItem.runForEachModule((m, a) -> m.clientSideArmorTick(a, player));
            else if (!entity.level().isClientSide()) modularItem.runForEachModule((m, a) -> m.onArmorTick(a, entity));
        }

        if (entity instanceof Player player && !entity.level().isClientSide()) {
            var inv = player.getInventory();
            for (var group : ImmutableList.of(inv.items, inv.armor, inv.offhand)) {
                for (ItemStack stack : group) {
                    IModularItem modularItem = GTCapabilityHelper.getModularItem(stack);
                    if (modularItem == null) continue;
                    modularItem.runForEachModule((m, a) -> {
                        if (m.isEnabled(a)) m.onInventoryTick(a, player);
                        m.onTickRaw(a, player, player.level(), player.getOnPos());
                    });
                }
            }
        }
    }

    @SubscribeEvent
    public static void playerTickEvent(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase == TickEvent.Phase.START && !player.level().isClientSide) {
            var speedAttrib = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttrib == null) return;
            var speedMod = speedAttrib.getModifier(GTAttributeModifierIds.BLOCK_SPEED_BOOST);

            float speedBoost = 0.0f;
            if (!player.onGround() || player.isInWater() || player.isCrouching()) {
                speedBoost = 0.0f;
            } else {
                var state = player.level().getBlockState(player.getOnPos());
                if (state.is(CustomTags.VERY_FAST_WALKABLE_BLOCKS)) {
                    speedBoost = 0.6f; // value that is added to the base MC speed
                } else if (state.is(CustomTags.FAST_WALKABLE_BLOCKS)) {
                    speedBoost = 0.25f; // slower to walk on studs
                } else if (state.is(CustomTags.SLOW_WALKABLE_BLOCKS)) {
                    speedBoost = -0.20f; // slower on frames
                }
            }
            if (speedMod != null) {
                if (speedBoost == speedMod.getAmount()) {
                    return;
                } else {
                    speedAttrib.removeModifier(GTAttributeModifierIds.BLOCK_SPEED_BOOST);
                }
            } else {
                if (speedBoost == 0.0f) return;
            }
            if (speedBoost != 0.0f) {
                speedAttrib.addTransientModifier(
                        new AttributeModifier(GTAttributeModifierIds.BLOCK_SPEED_BOOST, "GT Block Speed Boost",
                                speedBoost, AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!event.getSlot().isArmor()) return;

        final LivingEntity entity = event.getEntity();
        final ItemStack old = event.getFrom();
        final ItemStack current = event.getTo();

        if (IModularItem.isSameItemSameModules(old, current)) return;

        if (entity instanceof Player player) {
            if (!event.getFrom().isEmpty() && event.getFrom().getItem() instanceof ArmorComponentItem armor &&
                    armor.getArmorLogic() != null) {
                armor.getArmorLogic().onUnequip(player);
            }
            if (!event.getTo().isEmpty() && event.getTo().getItem() instanceof ArmorComponentItem armor &&
                    armor.getArmorLogic() != null) {
                armor.getArmorLogic().onEquip(player);
            }
        }

        if (!old.isEmpty()) {
            IModularItem modularItem = GTCapabilityHelper.getModularItem(old);
            if (modularItem != null) modularItem.runForEachModule((m, a) -> m.onUnequip(a, entity));
        }

        if (!current.isEmpty()) {
            IModularItem modularItem = GTCapabilityHelper.getModularItem(current);
            if (modularItem != null) modularItem.runForEachModule((m, a) -> m.onEquip(a, entity));
        }
    }

    @SubscribeEvent
    public static void onItemStackAttributeQuery(ItemAttributeModifierEvent modifierEvent) {
        var modular = GTCapabilityHelper.getModularItem(modifierEvent.getItemStack());
        if (modular == null) return;

        var equipable = Equipable.get(modifierEvent.getItemStack());
        if (equipable != null && equipable.getEquipmentSlot() != modifierEvent.getSlotType()) return;

        for (var ctx : modular.getAllModuleInstances()) {
            if (ctx.getModule() instanceof AttributeItemModule attributeModule) {
                var attribute = attributeModule.getAttribute(ctx);
                var modifier = attributeModule.getModifierToAdd(ctx);
                if (modifier != null) {
                    modifierEvent.addModifier(attribute, modifier);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onModuleJump(LivingEvent.LivingJumpEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide) return;
        for (var stack : entity.getArmorSlots()) {
            var modular = GTCapabilityHelper.getModularItem(stack);
            if (modular == null) continue;
            for (var context : modular.getAllModuleInstances()) {
                if (context.getModule() instanceof JumpBoostItemModule jump && jump.isEnabled(context)) {
                    ArmorUtils.useModuleEnergy(stack, ArmorUtils.toModuleEnergyCredits(jump.getEnergyCost(context)),
                            false);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onModuleMeleeHit(LivingDamageEvent event) {
        var source = event.getSource();
        if (!(source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) ||
                source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)) ||
                !(source.getDirectEntity() instanceof LivingEntity attacker))
            return;
        for (var stack : attacker.getArmorSlots()) {
            var modular = GTCapabilityHelper.getModularItem(stack);
            if (modular == null) continue;
            for (var context : modular.getAllModuleInstances()) {
                if (!(context.getModule() instanceof AttackDamageItemModule ||
                        context.getModule() instanceof AttackSpeedItemModule))
                    continue;
                var module = (TieredAttributeItemModule) context.getModule();
                if (module.getModifierToAdd(context) != null) {
                    ArmorUtils.useModuleEnergy(stack, ArmorUtils.toModuleEnergyCredits(module.getEnergyCost(context)),
                            false);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        final LivingEntity entity = event.getEntity();
        final DamageSource source = event.getSource();
        // GT heat also has the fire tag; hot ingots use a separate insulation multiplier.
        if (source.is(DamageTypeTags.IS_FIRE) && !source.is(GTDamageTypes.HEAT.key) &&
                entity.getItemBySlot(EquipmentSlot.CHEST).is(CustomTags.FIRE_IMMUNE_WEARABLES)) {
            entity.clearFire();
            event.setCanceled(true);
            return;
        }

        for (final ItemStack stack : entity.getArmorSlots()) {
            float amount = event.getAmount();
            IModularItem modularItem = GTCapabilityHelper.getModularItem(stack);
            if (modularItem == null) continue;
            for (ModuleContext data : modularItem.getAllModuleInstances()) {
                if (!data.getModule().isEnabled(data)) continue;
                amount = data.getModule().changeDamage(data, entity, amount, source);
            }
            event.setAmount(amount);
        }
    }

    @SubscribeEvent
    public static void onLivingDie(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
            if (tracker == null) {
                return;
            }
            for (MedicalCondition condition : tracker.getMedicalConditions().keySet()) {
                tracker.removeMedicalCondition(condition);
            }
        }
    }

    @SubscribeEvent
    public static void onEntitySpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob entity = event.getEntity();
        Difficulty difficulty = entity.level().getDifficulty();
        if (difficulty == Difficulty.HARD && entity.getRandom().nextFloat() <= 0.03f) {
            if (entity instanceof Zombie zombie && ConfigHolder.INSTANCE.tools.nanoSaber.zombieSpawnWithSabers) {
                ItemStack itemStack = GTItems.NANO_SABER.get().getInfiniteChargedStack();
                ToggleEnergyConsumerBehavior.setItemActive(itemStack, true);
                entity.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
                zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLevelChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        ServerLevel newLevel = event.getEntity().getServer().getLevel(event.getTo());
        var data = EnvironmentalHazardSavedData.getOrCreate(newLevel);
        GTNetwork.sendToPlayer((ServerPlayer) event.getEntity(), new SPacketSyncLevelHazards(data.getHazardZones()));
    }

    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        ChunkPos pos = event.getPos();
        ServerPlayer player = event.getPlayer();
        var data = EnvironmentalHazardSavedData.getOrCreate(event.getLevel());

        var zone = data.getZoneByPos(pos);
        if (zone != null) {
            GTNetwork.sendToPlayer(player, new SPacketAddHazardZone(pos, zone));
        }
    }

    @SubscribeEvent
    public static void onChunkUnWatch(ChunkWatchEvent.UnWatch event) {
        ChunkPos pos = event.getPos();
        ServerPlayer player = event.getPlayer();
        var data = EnvironmentalHazardSavedData.getOrCreate(event.getLevel());

        var zone = data.getZoneByPos(pos);
        if (zone != null) {
            GTNetwork.sendToPlayer(player, new SPacketRemoveHazardZone(pos));
        }
    }

    @SubscribeEvent
    public static void modifyBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        for (ItemStack stack : player.getArmorSlots()) {
            boolean removesPenalty = stack.getItem() instanceof ArmorComponentItem componentItem &&
                    componentItem.getArmorLogic() instanceof IJetpack jetpack && jetpack.removeMiningSpeedPenalty();
            var modular = GTCapabilityHelper.getModularItem(stack);
            if (modular != null) {
                removesPenalty |= modular.getAllModuleInstances().stream()
                        .anyMatch(context -> context.getModule().isEnabled(context) &&
                                (context.getModule() instanceof JetpackModule ||
                                        context.getModule() instanceof LiquidFuelJetpackModule));
            }
            if (!removesPenalty) continue;
            // undo flight mining speed debuff
            if (!player.onGround()) {
                event.setNewSpeed(event.getNewSpeed() * 5);
            }
            // and also underwater debuff
            if (player.isEyeInFluidType(ForgeMod.WATER_TYPE.get()) && !EnchantmentHelper.hasAquaAffinity(player)) {
                event.setNewSpeed(event.getNewSpeed() * 5);
            }
            break;
        }

        MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
        if (tracker == null || !ConfigHolder.INSTANCE.gameplay.hazardsEnabled) {
            return;
        }
        if (player.getAttributes().hasModifier(Attributes.ATTACK_SPEED, Symptom.SYMPTOM_MINING_FATIGUE_UUID)) {
            float miningFatigueModifier = (float) player.getAttributes()
                    .getModifierValue(Attributes.ATTACK_SPEED, Symptom.SYMPTOM_MINING_FATIGUE_UUID);
            // mimic how AttributeInstance handles MULTIPLY_BASE modifiers
            event.setNewSpeed(event.getNewSpeed() + event.getNewSpeed() * miningFatigueModifier);
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (!event.shouldUpdateStaticData()) return;

        IllegalStateException error = null;
        for (var def : GTRegistries.MACHINES.values()) {
            if (!(def instanceof MultiblockMachineDefinition multiDef)) continue;
            try {
                multiDef.resolvePatterns();
            } catch (Exception e) {
                if (error == null) error = new IllegalStateException("Invalid multiblock patterns");
                error.addSuppressed(new IllegalStateException(multiDef.getId().toString(), e));
            }
        }
        if (error != null) throw error;
    }

    /** Migrate Legacy GT Molten fluids, strictly blind to addons to allow them to fail loudly. */
    private static final Set<String> LEGACY_MOLTEN_MATERIALS = Set.of(
            "bismuth_bronze",
            "black_bronze",
            "black_steel",
            "blue_steel",
            "enriched_naquadah_trinium_europium_duranide",
            "gallium_arsenide",
            "hastelloy_c_276",
            "hastelloy_x",
            "hsla_steel",
            "hsse",
            "hssg",
            "hsss",
            "incoloy_ma_956",
            "indium_tin_barium_titanium_cuprate",
            "kanthal",
            "magnesium_diboride",
            "manganese_phosphide",
            "maraging_steel_300",
            "mercury_barium_calcium_cuprate",
            "molybdenum_disilicide",
            "naquadah_alloy",
            "nichrome",
            "niobium_nitride",
            "niobium_titanium",
            "osmiridium",
            "red_steel",
            "rhodium_plated_palladium",
            "rose_gold",
            "rtm_alloy",
            "ruridit",
            "ruthenium_trinium_americium_neutronate",
            "samarium_iron_arsenic_oxide",
            "stainless_steel",
            "stellite_100",
            "sterling_silver",
            "tantalum_carbide",
            "titanium_carbide",
            "titanium_tungsten_carbide",
            "tungsten_carbide",
            "tungsten_steel",
            "ultimet",
            "uranium_rhodium_dinaquadide",
            "uranium_triplatinum",
            "vanadium_gallium",
            "vanadium_steel",
            "watertight_steel",
            "yttrium_barium_cuprate",
            "zeron_100");

    private static void remapLegacyMoltenFluids(MissingMappingsEvent event) {
        event.getMappings(Registries.FLUID, GTCEu.MOD_ID).forEach(mapping -> {
            String path = mapping.getKey().getPath();
            boolean flowing = path.startsWith("flowing_");
            String materialName = legacyMoltenMaterial(flowing ? path.substring("flowing_".length()) : path);
            if (materialName == null) return;
            var liquid = GTMaterials.get(materialName).getFluid(FluidStorageKeys.LIQUID);
            if (flowing && liquid instanceof FlowingFluid fluid) {
                mapping.remap(fluid.getFlowing());
            } else if (!flowing && liquid != null) {
                mapping.remap(liquid);
            } else {
                mapping.warn();
            }
        });
        event.getMappings(Registries.ITEM, GTCEu.MOD_ID).forEach(mapping -> {
            String path = mapping.getKey().getPath();
            if (!path.endsWith("_bucket")) return;
            String materialName = legacyMoltenMaterial(path.substring(0, path.length() - "_bucket".length()));
            if (materialName == null) return;
            var liquid = GTMaterials.get(materialName).getFluid(FluidStorageKeys.LIQUID);
            if (liquid != null && liquid.getBucket() != Items.AIR) {
                mapping.remap(liquid.getBucket());
            } else {
                mapping.warn();
            }
        });
        event.getMappings(ForgeRegistries.Keys.FLUID_TYPES, GTCEu.MOD_ID).forEach(mapping -> {
            String materialName = legacyMoltenMaterial(mapping.getKey().getPath());
            if (materialName == null) return;
            var liquid = GTMaterials.get(materialName).getFluid(FluidStorageKeys.LIQUID);
            if (liquid != null) mapping.remap(liquid.getFluidType());
            else mapping.warn();
        });
        // We never defined placable moltens, no need to handle them!
    }

    private static String legacyMoltenMaterial(String path) {
        if (!path.startsWith("molten_")) return null;
        String materialName = path.substring("molten_".length());
        return LEGACY_MOLTEN_MATERIALS.contains(materialName) ? materialName : null;
    }

    @SubscribeEvent
    public static void remapIds(MissingMappingsEvent event) {
        remapLegacyMoltenFluids(event);
        event.getMappings(Registries.BLOCK, GTCEu.MOD_ID).forEach(mapping -> {
            if (mapping.getKey().equals(GTCEu.id("tungstensteel_coil_block"))) {
                mapping.remap(GTBlocks.COIL_RTMALLOY.get());
            }
            if (mapping.getKey().equals(GTCEu.id("steam_miner"))) {
                mapping.remap(GTMachines.STEAM_MINER.first().getBlock());
            }
        });
        event.getMappings(Registries.ITEM, GTCEu.MOD_ID).forEach(mapping -> {

            if (mapping.getKey().equals(GTCEu.id("nanomuscle_helmet"))) {
                mapping.remap(GTItems.NANO_HELMET.get());
            }

            if (mapping.getKey().equals(GTCEu.id("nanomuscle_chestplate"))) {
                mapping.remap(GTItems.NANO_CHESTPLATE.get());
            }

            if (mapping.getKey().equals(GTCEu.id("advanced_nanomuscle_chestplate"))) {
                mapping.remap(GTItems.NANO_CHESTPLATE.get());
            }

            if (mapping.getKey().equals(GTCEu.id("nanomuscle_leggings"))) {
                mapping.remap(GTItems.NANO_LEGGINGS.get());
            }

            if (mapping.getKey().equals(GTCEu.id("nanomuscle_boots"))) {
                mapping.remap(GTItems.NANO_BOOTS.get());
            }

            if (mapping.getKey().equals(GTCEu.id("quarktech_helmet"))) {
                mapping.remap(GTItems.QUANTUM_HELMET.get());

            }

            if (mapping.getKey().equals(GTCEu.id("quarktech_chestplate"))) {
                mapping.remap(GTItems.QUANTUM_CHESTPLATE.get());
            }

            if (mapping.getKey().equals(GTCEu.id("advanced_quarktech_chestplate"))) {
                mapping.remap(GTItems.QUANTUM_CHESTPLATE.get());
            }

            if (mapping.getKey().equals(GTCEu.id("quarktech_leggings"))) {
                mapping.remap(GTItems.QUANTUM_LEGGINGS.get());
            }

            if (mapping.getKey().equals(GTCEu.id("quarktech_boots"))) {
                mapping.remap(GTItems.QUANTUM_BOOTS.get());
            }

            if (mapping.getKey().equals(GTCEu.id("tungstensteel_coil_block"))) {
                mapping.remap(GTBlocks.COIL_RTMALLOY.get().asItem());
            }
            if (mapping.getKey().equals(GTCEu.id("steam_miner"))) {
                mapping.remap(GTMachines.STEAM_MINER.first().getItem());
            }
            if (mapping.getKey().equals(GTCEu.id("tungstensteel_fluid_cell"))) {
                mapping.remap(GTItems.FLUID_CELL_LARGE_TUNGSTEN_STEEL.get().asItem());
            }
            String path = mapping.getKey().getPath();
            if (path.matches("[lhi]v_.+_wirecutter")) {
                String suffix = "_wirecutter";
                String typeString = path.substring(0, 2) + suffix; // [lhi]v_wirecutter -- tooltype name
                String matString = path.substring(3, path.length() - suffix.length()); // material name

                GTToolType type = GTToolType.getTypes().get(typeString);
                Material material = GTMaterials.get(matString);
                if (type == null || material == null) {
                    mapping.warn();
                    return;
                }
                var tool = GTMaterialItems.TOOL_ITEMS.get(material, type);
                if (tool == null) {
                    mapping.warn();
                    return;
                }
                mapping.remap(tool.asItem());
            }
        });
        event.getMappings(Registries.BLOCK_ENTITY_TYPE, GTCEu.MOD_ID).forEach(mapping -> {
            if (mapping.getKey().equals(GTCEu.id("steam_miner"))) {
                mapping.remap(GTMachines.STEAM_MINER.first().getBlockEntityType());
            }
        });

        event.getMappings(Registries.BLOCK, "gregiceng").forEach(mapping -> {
            String path = mapping.getKey().getPath();
            switch (path) {
                case "stocking_bus", "adv_stocking_bus" -> mapping
                        .remap(GTAEMachines.STOCKING_IMPORT_BUS_ME.getBlock());
                case "stocking_hatch", "adv_stocking_hatch" -> mapping
                        .remap(GTAEMachines.STOCKING_IMPORT_HATCH_ME.getBlock());
                case "crafting_io_buffer" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER.getBlock());
                case "crafting_io_slave" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER_PROXY.getBlock());
            }
            if (path.contains("input_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("input_buffer", "dual_input_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_IMPORT_HATCH[GTValues.LuV].getBlock());
                }
            } else if (path.contains("output_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("output_buffer", "dual_output_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_EXPORT_HATCH[GTValues.LuV].getBlock());
                }
            }
        });
        event.getMappings(Registries.BLOCK_ENTITY_TYPE, "gregiceng").forEach(mapping -> {
            String path = mapping.getKey().getPath();
            switch (path) {
                case "stocking_bus", "adv_stocking_bus" -> mapping
                        .remap(GTAEMachines.STOCKING_IMPORT_BUS_ME.getBlockEntityType());
                case "stocking_hatch", "adv_stocking_hatch" -> mapping
                        .remap(GTAEMachines.STOCKING_IMPORT_HATCH_ME.getBlockEntityType());
                case "crafting_io_buffer" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER.getBlockEntityType());
                case "crafting_io_slave" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER_PROXY.getBlockEntityType());
            }
            if (path.contains("input_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("input_buffer", "dual_input_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_IMPORT_HATCH[GTValues.LuV].getBlockEntityType());
                }
            } else if (path.contains("output_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("output_buffer", "dual_output_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_EXPORT_HATCH[GTValues.LuV].getBlockEntityType());
                }
            }
        });
        event.getMappings(Registries.ITEM, "gregiceng").forEach(mapping -> {
            String path = mapping.getKey().getPath();
            switch (path) {
                case "stocking_bus", "adv_stocking_bus" -> mapping.remap(GTAEMachines.STOCKING_IMPORT_BUS_ME.getItem());
                case "stocking_hatch", "adv_stocking_hatch" -> mapping
                        .remap(GTAEMachines.STOCKING_IMPORT_HATCH_ME.getItem());
                case "crafting_io_buffer" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER.getItem());
                case "crafting_io_slave" -> mapping.remap(GTAEMachines.ME_PATTERN_BUFFER_PROXY.getItem());
            }
            if (path.contains("input_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("input_buffer", "dual_input_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_IMPORT_HATCH[GTValues.LuV].getItem());
                }
            } else if (path.contains("output_buffer")) {
                ResourceLocation newName = GTCEu.id(path.replace("output_buffer", "dual_output_hatch"));
                if (mapping.getRegistry().containsKey(newName)) {
                    mapping.remap(mapping.getRegistry().getValue(newName));
                } else {
                    mapping.remap(GTMachines.DUAL_EXPORT_HATCH[GTValues.LuV].getItem());
                }
            }
        });

        for (TagPrefix prefix : GTRegistries.TAG_PREFIXES) {
            String first = prefix.invertedName ? toLowerCaseUnderscore(prefix.name) : "(.+?)";
            String last = prefix.invertedName ? "(.+?)" : toLowerCaseUnderscore(prefix.name);
            Pattern idPattern = Pattern.compile(first + "_" + last);
            event.getMappings(Registries.BLOCK, GTCEu.MOD_ID).forEach(mapping -> {
                Matcher matcher = idPattern.matcher(mapping.getKey().getPath());
                if (matcher.matches()) {
                    BlockEntry<? extends Block> block = GTMaterialBlocks.MATERIAL_BLOCKS.get(prefix,
                            GTRegistries.MATERIALS.get(GTCEu.id(matcher.group(1))));
                    if (block != null && block.isPresent()) {
                        mapping.remap(block.get());
                    }
                }
            });
            event.getMappings(Registries.ITEM, GTCEu.MOD_ID).forEach(mapping -> {
                Matcher matcher = idPattern.matcher(mapping.getKey().getPath());
                if (matcher.matches()) {
                    Material material = GTRegistries.MATERIALS.get(GTCEu.id(matcher.group(1)));
                    if (material == null) return;
                    BlockEntry<? extends Block> block = GTMaterialBlocks.MATERIAL_BLOCKS.get(prefix, material);
                    if (block != null && block.isPresent()) {
                        mapping.remap(block.asItem());
                    } else {
                        ItemEntry<? extends Item> item = GTMaterialItems.MATERIAL_ITEMS.get(prefix, material);
                        if (item != null && item.isPresent()) mapping.remap(item.asItem());
                    }
                }
            });
        }
    }
}
