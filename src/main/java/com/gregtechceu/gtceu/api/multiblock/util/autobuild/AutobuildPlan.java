package com.gregtechceu.gtceu.api.multiblock.util.autobuild;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.PriorityQueue;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Record containing the data needed to build a multiblock as well as additional information about the items required and any potential
 * errors.
 *
 * @param player              The player who initiated this autobuild.
 * @param controller          The multiblock controller of the structure which is being built.
 * @param shouldSucceed       If all requirements to build this multiblock are satisfied.
 * @param steps               The order of construction for the multiblock.
 * @param alreadyPlaced       A map of block positions to block states where the block required for the structure has already been placed.
 * @param obstructedPositions A set of block positions which are obstructing the structure build.
 * @param toUseFromInventory  The items to be consumed from the player's inventory.
 * @param toUseFromAE2        The items to be consumed from the linked ME network.
 * @param missingItems        Items required for the build which are not in either the player's inventory or the ME network.
 * @param ae2LinkError        An error describing why the linked ae2 network could not be accessed.
 */
public record AutobuildPlan(ServerPlayer player,
                            MultiblockControllerMachine controller,
                            boolean shouldSucceed,
                            PriorityQueue<Long2ObjectMap<BlockState>> steps,
                            Long2ObjectMap<BlockState> alreadyPlaced,
                            LongSet obstructedPositions,
                            List<ItemStack> toUseFromInventory,
                            List<ItemStack> toUseFromAE2,
                            List<ItemStack> missingItems,
                            @Nullable Component ae2LinkError) {

    // The item stack serialiser writes stack count to a byte, which causes issues for large multiblocks.
    private static void writeStack(FriendlyByteBuf buf, ItemStack stack) {
        buf.writeId(BuiltInRegistries.ITEM, stack.getItem());
        buf.writeVarInt(stack.getCount());
    }

    private static ItemStack readStack(FriendlyByteBuf buf) {
        Item item = buf.readById(BuiltInRegistries.ITEM);
        if (item == null) return ItemStack.EMPTY;
        int count = buf.readVarInt();
        return new ItemStack(item, count);
    }

    public void writeToBuffer(FriendlyByteBuf buf) {
        buf.writeBoolean(shouldSucceed);
        buf.writeMap(alreadyPlaced, FriendlyByteBuf::writeLong, (b, v) -> b.writeId(Block.BLOCK_STATE_REGISTRY, v));
        buf.writeLongArray(obstructedPositions.toLongArray());
        buf.writeCollection(toUseFromInventory, AutobuildPlan::writeStack);
        buf.writeCollection(toUseFromAE2, AutobuildPlan::writeStack);
        buf.writeCollection(missingItems, AutobuildPlan::writeStack);
        buf.writeBoolean(ae2LinkError != null);
        if (ae2LinkError != null) {
            buf.writeComponent(ae2LinkError);
        }
    }

    public static AutobuildPlan fromBuffer(FriendlyByteBuf buf) {
        boolean success = buf.readBoolean();
        Long2ObjectMap<BlockState> alreadyPlaced = buf.readMap(Long2ObjectOpenHashMap::new, FriendlyByteBuf::readLong,
                b -> b.readById(Block.BLOCK_STATE_REGISTRY));
        LongSet obstructedPositions = LongSet.of(buf.readLongArray());
        List<ItemStack> toUseFromInventory = buf.readCollection(ObjectArrayList::new, AutobuildPlan::readStack);
        List<ItemStack> toUseFromAE2 = buf.readCollection(ObjectArrayList::new, AutobuildPlan::readStack);
        List<ItemStack> missingItems = buf.readCollection(ObjectArrayList::new, AutobuildPlan::readStack);
        Component ae2LinkError = null;
        if (buf.readBoolean()) {
            ae2LinkError = buf.readComponent();
        }

        return new AutobuildPlan(null, null, success, new ObjectArrayFIFOQueue<>(), alreadyPlaced, obstructedPositions, toUseFromInventory,
                toUseFromAE2, missingItems, ae2LinkError);
    }
}
