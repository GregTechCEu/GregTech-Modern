package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.data.item.GTSpoilageProviders;
import com.gregtechceu.gtceu.core.config.GTEarlyConfig;
import com.gregtechceu.gtceu.core.mixins.GTMixinPlugin;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class SpoilUtils {

    /**
     * How often blocks should be checked for spoilage updates.
     */
    public static int BLOCK_UPDATE_FREQUENCY = 20;
    /**
     * How often entities should be checked for spoilage updates.
     */
    public static int ENTITY_UPDATE_FREQUENCY = 20;
    /**
     * How often the player should be checked for spoilage updates.
     */
    public static int PLAYER_UPDATE_FREQUENCY = 5;

    /**
     * The maximum number of blocks to be ticked per update, the MC tick scheduler will automatically spread ticks out if over this
     * limit.
     */
    public static int MAX_BLOCK_TICKS_PER_UPDATE = 64;
    public static final long INITIAL_TICK_DELAY = 5;

    private static final Set<Class<? extends Block>> BLACKLISTED_BLOCKS = ReferenceOpenHashSet.of(MetaMachineBlock.class);
    private static final Set<Class<? extends Entity>> WHITELISTED_ENTITIES = ReferenceOpenHashSet.of(ItemEntity.class);

    /**
     * Blacklists a block class (and it's subclasses) from being ticked for spoilage updates.
     *
     * @param clazz The block class to blacklist.
     */
    public static void blacklistBlockClass(Class<? extends Block> clazz) {
        BLACKLISTED_BLOCKS.add(clazz);
    }

    public static boolean shouldTickBlock(Block block) {
        if (BLACKLISTED_BLOCKS.stream().anyMatch(v -> v.isAssignableFrom(block.getClass()))) return false;

        return GTCapabilityHelper.isBlockRegistered(Capabilities.ItemHandler.BLOCK, block);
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

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean spoilageEnabled() {
        return GTMixinPlugin.isOptionEnabled(GTEarlyConfig.SPOILAGE);
    }

    public static void initSpoilage(IEventBus modBus) {
        GTSpoilageProviders.init();

        if (!SpoilUtils.spoilageEnabled()) return;
        SpoilageEventListeners.init(modBus);
    }

    public static void mergeSpoilables(ItemStack stack, ItemStack other) {
        if (stack.isEmpty() || other.isEmpty() || !ItemStack.isSameItem(stack, other)) return;

        var cap1 = GTCapabilityHelper.getSpoilable(stack);
        var cap2 = GTCapabilityHelper.getSpoilable(other);
        if (cap1 != null && cap2 != null) {
            cap1.prepareForComparisonWith(cap2);
        }
    }

    /**
     * Checks if two items and their components are the same, ignoring spoilage data
     * 
     * @return If the item stacks and their non-spoilage data are the same, and checks that the spoilage items are
     *         compatible.
     */
    public static boolean isSameItemSameComponentsIgnoringSpoilable(ItemStack a, ItemStack b) {
        if (!ItemStack.isSameItem(a, b)) return false; // both have same item
        if (a.isEmpty() != b.isEmpty()) return false; // only one is empty, the other isn't

        var aCap = a.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);
        var bCap = b.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);

        if (aCap == null || bCap == null) {
            // at least one doesn't have the capability, fall back to vanilla
            return ItemStack.isSameItemSameComponents(a, b);
        }

        ItemStack aCopy = a.copy();
        aCopy.remove(GTDataComponents.SPOILABLE_CREATION_TIME);
        aCopy.remove(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);

        ItemStack bCopy = b.copy();
        bCopy.remove(GTDataComponents.SPOILABLE_CREATION_TIME);
        bCopy.remove(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);

        return ItemStack.isSameItemSameComponents(aCopy, bCopy);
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
        for (Direction side : GTUtil.DIRECTIONS) updateBlock(level, pos, side);
        updateBlock(level, pos, null);
    }

    public static void updateBlock(Level level, BlockPos pos, @Nullable Direction side) {
        var cap = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        if (cap != null) updateBlockItemHandler(cap, level, pos);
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

        var cap = entity.getCapability(Capabilities.ItemHandler.ENTITY);
        if (cap != null) updateEntityItemHandler(cap, entity);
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
