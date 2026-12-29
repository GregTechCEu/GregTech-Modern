package com.gregtechceu.gtceu.core.mixins.spoilage;

import com.gregtechceu.gtceu.api.item.spoilage.BlockSpoilTicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level implements WorldGenLevel {

    protected ServerLevelMixin(WritableLevelData levelData, ResourceKey<Level> dimension, RegistryAccess registryAccess,
                               Holder<DimensionType> dimensionTypeRegistration, Supplier<ProfilerFiller> profiler, boolean isClientSide,
                               boolean isDebug, long biomeZoomSeed, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionTypeRegistration, profiler, isClientSide,
                isDebug, biomeZoomSeed, maxChainedNeighborUpdates);
    }

    @Shadow
    public abstract @NotNull MinecraftServer getServer();

    @Inject(method = "onBlockStateChange", at = @At(value = "TAIL"))
    public void gtceu$updateSpoilageOnBlockStateChange(BlockPos pos, BlockState blockState, BlockState newState, CallbackInfo ci) {
        // skip adding ticks during worldgen, they'll be processed later
        if (!this.isLoaded(pos)) return;
        this.getServer().execute(() -> {
            BlockSpoilTicker ticker = BlockSpoilTicker.get((ServerLevel) (Object) this);
            ticker.scheduleInitialTick(newState, pos);
        });
    }

    @Inject(method = "startTickingChunk", at = @At("TAIL"))
    public void gtceu$startTickingBlockSpoilage(LevelChunk chunk, CallbackInfo ci) {
        // this is only called on the main thread so we can safely skip telling the main thread to do it for us
        BlockSpoilTicker ticker = BlockSpoilTicker.get((ServerLevel) (Object) this);
        ticker.unpackChunkTicks(chunk);
    }
}
