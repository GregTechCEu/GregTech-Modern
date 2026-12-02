package com.gregtechceu.gtceu.core.mixins.neoforge;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

/**
 * Because there's no {@link RegisterCapabilitiesEvent#isBlockRegistered(BlockCapability, Block)} in BlockCapability itself.
 */
@Mixin(value = BlockCapability.class, remap = false)
public interface BlockCapabilityAccessor<T, C extends @Nullable Object> {

    @Accessor("providers")
    Map<Block, List<IBlockCapabilityProvider<T, C>>> gtceu$getProviders();
}
