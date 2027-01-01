package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.events.RegisterSpoilablesEvent;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.core.config.GTEarlyConfig;
import com.gregtechceu.gtceu.core.mixins.GTMixinPlugin;
import com.gregtechceu.gtceu.integration.kjs.helpers.GTKubeJSEventHooks;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public class SpoilUtils {

    public static final Map<Item, SpoilableItemBehavior> SPOILABLES = new Reference2ObjectArrayMap<>();

    /**
     * How often block entities should be checked for spoilage updates.
     */
    public static int BLOCK_ENTITY_UPDATE_FREQUENCY = 20;
    /**
     * How often entities should be checked for spoilage updates.
     */
    public static int ENTITY_UPDATE_FREQUENCY = 20;
    /**
     * How often the player should be checked for spoilage updates.
     */
    public static int PLAYER_UPDATE_FREQUENCY = 5;

    /**
     * The maximum number of block entities to be ticked per update, the MC tick scheduler will automatically spread ticks out if over this
     * limit.
     */
    public static int MAX_BE_TICKS_PER_UPDATE = 64;
    public static final long INITIAL_TICK_DELAY = 5;

    private static final Set<Class<? extends BlockEntity>> BLACKLISTED_BLOCK_ENTITIES = ReferenceOpenHashSet.of(MetaMachine.class);
    private static final Set<Class<? extends Entity>> WHITELISTED_ENTITIES = ReferenceOpenHashSet.of(ItemEntity.class);

    /**
     * Blacklists a block entity class (and it's subclasses) from being ticked for spoilage updates.
     *
     * @param clazz The block entity class to blacklist.
     */
    public static void blacklistBlockEntityClass(Class<? extends BlockEntity> clazz) {
        BLACKLISTED_BLOCK_ENTITIES.add(clazz);
    }

    public static boolean shouldTickBlockEntity(Class<? extends BlockEntity> clazz) {
        return BLACKLISTED_BLOCK_ENTITIES.stream().noneMatch(v -> v.isAssignableFrom(clazz));
    }

    /**
     * Whitelists an entity class (and it's subclasses) to be ticked for spoilage updates.
     *
     * @param clazz The entity class to whitelist.
     */
    public static void whitelistEntityClass(Class<? extends Entity> clazz) {
        WHITELISTED_ENTITIES.add(clazz);
    }

    public static boolean shouldTickEntity(Class<? extends Entity> clazz) {
        return WHITELISTED_ENTITIES.stream().anyMatch(v -> v.isAssignableFrom(clazz));
    }

    public static boolean spoilageEnabled() {
        return GTMixinPlugin.isOptionEnabled(GTEarlyConfig.SPOILAGE);
    }

    public static void initSpoilage(IEventBus modBus) {
        if (!SpoilUtils.spoilageEnabled()) return;

        SpoilageEventListeners.init(modBus);
    }

    public static void registerSpoilables() {
        if (!SpoilUtils.spoilageEnabled()) return;

        RegisterSpoilablesEvent event = new RegisterSpoilablesEvent();
        ModLoader.get().postEvent(event);
        if (GTCEu.Mods.isKubeJSLoaded()) {
            GTKubeJSEventHooks.registerSpoilables();
        }
    }

    public static void mergeSpoilables(ItemStack stack, ItemStack other) {
        if (stack.isEmpty() || other.isEmpty() || !stack.hasTag() || !other.hasTag() ||
                stack.getOrCreateTag().equals(other.getOrCreateTag()))
            return;
        var cap1 = GTCapabilityHelper.getSpoilable(stack);
        var cap2 = GTCapabilityHelper.getSpoilable(other);
        if (cap1 != null && cap2 != null) {
            cap1.prepareForComparisonWith(cap2);
        }
    }

    /**
     * Checks if an item and tags are the same, with support for spoilage
     * 
     * @return If the item stacks and their non-spoilage data are the same, and checks that the spoilage items are
     *         compatible.
     */
    public static boolean isSameItemSameTagsSpoilable(ItemStack a, ItemStack b) {
        if (!ItemStack.isSameItem(a, b)) return false; // both have same item
        if (a.isEmpty() != b.isEmpty()) return false; // only one is empty, the other isn't
        if ((!a.hasTag() || a.getOrCreateTag().isEmpty()) || (!b.hasTag() || b.getOrCreateTag().isEmpty())) {
            return ItemStack.isSameItemSameTags(a, b); // at least one doesn't have any NBT tags, fall back to vanilla
        }

        var aCap = a.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);
        var bCap = b.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);

        if (!aCap.isPresent() || !bCap.isPresent()) return ItemStack.isSameItemSameTags(a, b); // at least one doesn't
                                                                                               // have the capability,
                                                                                               // fall back to vanilla

        CompoundTag aTag = a.getOrCreateTag().copy();
        aTag.remove(SpoilableItemStack.FROZEN_TICKS_KEY);
        aTag.remove(SpoilableItemStack.CREATION_TICK_KEY);
        CompoundTag bTag = b.getOrCreateTag().copy();
        bTag.remove(SpoilableItemStack.FROZEN_TICKS_KEY);
        bTag.remove(SpoilableItemStack.CREATION_TICK_KEY);

        return aTag.equals(bTag);
    }

    /**
     * Initializes this ItemStack's spoilage timer if it wasn't initialized before.
     * Should be called when it finishes crafting, for example.
     */
    public static void update(ItemStack stack, SpoilContext spoilContext) {
        ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
        if (spoilable != null) spoilable.updateFreshness(spoilContext, true);
    }

    public static void updateBlock(Level level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be == null) return;
        updateBlock(be);
    }

    public static void updateBlock(BlockEntity blockEntity) {
        for (Direction side : GTUtil.DIRECTIONS) updateBlock(blockEntity, side);
        updateBlock(blockEntity, null);
    }

    public static void updateBlock(BlockEntity blockEntity, @Nullable Direction side) {
        blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, side)
                .resolve()
                .ifPresent(
                        handler -> updateBlockItemHandler(handler, blockEntity.getLevel(), blockEntity.getBlockPos()));
    }

    public static void updateBlockItemHandler(IItemHandler handler, @Nullable Level level, @Nullable BlockPos pos) {
        if (!(handler instanceof IItemHandlerModifiable modifiable)) return;

        for (int slot = 0; slot < modifiable.getSlots(); slot++) {
            ItemStack stack = modifiable.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
            if (spoilable != null) {
                spoilable.updateFreshness(new SpoilContext(level, pos, modifiable, slot), true);
            }
        }
    }

    public static void updateEntity(Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            SpoilUtils.update(itemEntity.getItem(),
                    new SpoilContext(entity.level(), entity.blockPosition(), entity, itemEntity::setItem));
        }

        updateEntity(entity, null);
    }

    public static void updateEntity(Entity entity, @Nullable Direction context) {
        entity.getCapability(ForgeCapabilities.ITEM_HANDLER, context)
                .ifPresent(handler -> updateEntityItemHandler(handler, entity));
    }

    public static void updateEntityItemHandler(IItemHandler handler, Entity entity) {
        if (!(handler instanceof IItemHandlerModifiable modifiable)) return;

        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = modifiable.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
            if (spoilable != null) {
                spoilable.updateFreshness(new SpoilContext(entity, modifiable, slot), true);
            }
        }
    }

    public static void spawnEntity(SpoilContext spoilContext, EntityType<?> type, int count) {
        if (!(spoilContext.level() instanceof ServerLevel level)) return;

        BlockPos pos = spoilContext.pos();
        if (pos == null) return;

        if (level.getBlockState(pos).isSuffocating(level, pos)) {
            for (Direction side : GTUtil.DIRECTIONS) {
                BlockPos relative = pos.relative(side);
                if (!level.getBlockState(relative).isSuffocating(level, relative)) {
                    pos = relative;
                    break;
                }
            }
        }
        for (int i = 0; i < count; i++) {
            type.spawn(level, pos, MobSpawnType.CONVERSION);
        }
    }
}
