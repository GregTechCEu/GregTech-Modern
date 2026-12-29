package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.util.FakeBlockTintGetter;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import com.mojang.serialization.Codec;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Objects;

public class BlockInfo {

    public static final Codec<BlockInfo> CODEC = BlockState.CODEC.xmap(BlockInfo::fromBlockState,
            BlockInfo::getBlockState);

    public static final FakeBlockTintGetter FAKE_LEVEL = new FakeBlockTintGetter();

    public static final BlockInfo EMPTY = new BlockInfo(Blocks.AIR);

    @Getter
    private final BlockState blockState;
    private final @Nullable ItemStack itemStack;
    private final @Nullable WeakReference<BlockEntity> cachedBlockEntity;

    public BlockInfo(Block block) {
        this(block.defaultBlockState());
    }

    public BlockInfo(Holder<Block> block) {
        this(block.value().defaultBlockState());
    }

    public BlockInfo(BlockState blockState) {
        this(blockState, null, null);
    }

    public BlockInfo(BlockState blockState, @Nullable WeakReference<BlockEntity> cachedBlockEntity) {
        this(blockState, null, cachedBlockEntity);
    }

    public BlockInfo(BlockState blockState, @Nullable ItemStack itemStack,
                     @Nullable WeakReference<BlockEntity> cachedBlockEntity) {
        this.blockState = blockState;
        this.itemStack = itemStack;
        this.cachedBlockEntity = cachedBlockEntity;

        FAKE_LEVEL.setState(blockState);
    }

    public BlockInfo withBlockState(BlockState state) {
        return state == this.blockState ? this : new BlockInfo(state, itemStack, cachedBlockEntity);
    }

    public static BlockInfo fromFluid(Fluid fluid) {
        return fromFluidState(fluid.defaultFluidState());
    }

    public static BlockInfo fromFluid(Holder<Fluid> fluid) {
        return fromFluidState(fluid.value().defaultFluidState());
    }

    public static BlockInfo fromFluidState(FluidState fluidState) {
        return fromBlockState(fluidState.createLegacyBlock());
    }

    public static BlockInfo fromBlockState(BlockState state) {
        return new BlockInfo(state);
    }

    public static BlockInfo fromBlock(Block block) {
        return fromBlockState(block.defaultBlockState());
    }

    public @Nullable BlockEntity getBlockEntity() {
        return cachedBlockEntity != null ? cachedBlockEntity.get() : null;
    }

    public @Nullable BlockEntity getBlockEntity(Level level, BlockPos pos) {
        BlockEntity blockEntity = getBlockEntity();
        if (blockEntity != null) {
            blockEntity.setLevel(level);
        }
        return blockEntity;
    }

    public ItemStack getItemStackForm() {
        if (GTCEu.isClientThread()) {
            Level level = Objects.requireNonNull(Minecraft.getInstance().level);
            return getItemStackForm(level, BlockPos.ZERO);
        }
        return this.itemStack == null ? new ItemStack(this.blockState.getBlock()) : this.itemStack;
    }

    public ItemStack getItemStackForm(BlockAndTintGetter level, BlockPos pos) {
        if (this.itemStack != null) return this.itemStack;

        BlockAndTintGetter oldParent = FAKE_LEVEL.parent;
        try {
            FAKE_LEVEL.setParent(level);
            FAKE_LEVEL.setState(this.blockState);
            FAKE_LEVEL.setPos(pos);
            return this.blockState.getBlock().getCloneItemStack(FAKE_LEVEL, pos, this.blockState);
        } finally {
            FAKE_LEVEL.setParent(oldParent);
        }
    }

    public void apply(Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, this.blockState);

        BlockEntity cachedBlockEntity = getBlockEntity();
        if (cachedBlockEntity != null) {
            level.setBlockEntity(cachedBlockEntity);
        }
    }

    public boolean isAir() {
        return this.blockState.isAir();
    }

    public boolean nonAir() {
        return !isAir();
    }

    @Override
    public String toString() {
        return "BlockInfo{" + this.getBlockState() + ", hasCachedBlockEntity=" + (this.cachedBlockEntity != null) + "}";
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BlockInfo blockInfo = (BlockInfo) o;
        return Objects.equals(this.blockState, blockInfo.blockState);
    }

    @Override
    public int hashCode() {
        return this.blockState.hashCode();
    }
}
