package com.gregtechceu.gtceu.api.multiblock.util.autobuild;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.StructureBlockMap;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.StructureTransform;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

import appeng.api.config.Actionable;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.util.Platform;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.*;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

public class AutobuildHelper {

    /**
     * @return An error message if autobuilding cannot be attempted
     */
    public static @Nullable Component checkCanAutobuild(ServerPlayer player, TerminalBehavior.ControllerInfo info) {
        if (!info.pos().dimension().equals(player.level().dimension()) ||
                !player.serverLevel().hasChunkAt(info.pos().pos())) {
            return Component.translatable("gui.gtceu.terminal.out_of_range");
        }
        if (!(MetaMachine.getMachine(player.level(),
                info.pos().pos()) instanceof MultiblockControllerMachine multiController)) {
            return Component.translatable("gui.gtceu.terminal.invalid_target");
        }

        if (info.definition() != multiController.getDefinition()) {
            return Component.translatable("gui.gtceu.terminal.invalid_target");
        }

        PatternState state = multiController.getDefaultPatternState();
        if (state.isFormed()) {
            return Component.translatable("gui.gtceu.terminal.already_formed");
        }
        return null;
    }

    public static boolean isInAutobuildRange(ServerPlayer player, TerminalBehavior.ControllerInfo info) {
        if (!player.level().dimension().equals(info.pos().dimension())) {
            return false;
        }

        return player.blockPosition().closerThan(info.pos().pos(), 64);
    }

    public static AutobuildPlan createBuildPlan(ServerPlayer player, ItemStack stack, MultiblockSchemaInfo schemaInfo,
                                                MultiblockControllerMachine controller) {
        PatternOrientation schemaOrientation = schemaInfo.getOrientation();
        PatternOrientation worldOrientation = PatternOrientation.of(controller, schemaInfo.isFlipped());

        StructurePattern pattern = controller.getStructurePatterns().get(DEFAULT_STRUCTURE);
        StructureHelper structureHelper = pattern.createStructureHelperFromSchemaInfo(schemaInfo);

        StructureBlockMap schemaStructure = structureHelper.populate(schemaInfo, pattern,
                schemaInfo.getUserGlobalBlockPreferences(), schemaOrientation);

        BlockPos schemaControllerPos = structureHelper.findControllerPos(schemaStructure);
        if (schemaControllerPos == null) schemaControllerPos = BlockPos.ZERO;

        BlockPos worldControllerPos = controller.getBlockPos();
        StructureTransform structureTransform = new StructureTransform(schemaControllerPos, schemaOrientation, worldControllerPos,
                worldOrientation);
        StructureBlockMap worldStructure = structureHelper.reorient(schemaStructure, structureTransform);

        return planBuild(player, controller, stack, pattern, worldStructure, structureTransform, structureHelper);
    }

    /*
     * iterate over every position in the structure
     * for each block
     * - if that block is part of the structure and valid in that predicate, add to alreadyPlaced
     * - if that block can be replaced(air, tall grass, etc? block property replaceable) add to replaceableBlocks
     * - if that block CANT be replaced and not valid, add to canNotPlace,
     * maybe add what already exists there to another list for reporting(invalidBlocks)?
     *
     *
     * for each replaceableBlock
     * - if that candidate from the predicate exists in the inventory, add to some blocksToRemove list
     * (small size for chunked building)
     * figure out the auto placement action
     * - if the candidate does not exist, add to blocksMissing(for later reporting)
     */

    private static AutobuildPlan planBuild(ServerPlayer player, MultiblockControllerMachine controller,
                                           ItemStack item,
                                           StructurePattern pattern,
                                           StructureBlockMap blocksToPlace,
                                           StructureTransform structureTransform,
                                           StructureHelper structureHelper) {
        Long2ObjectMap<BlockState> alreadyValidPlaced = new Long2ObjectOpenHashMap<>();
        Long2ObjectMap<BlockState> allPlacements = new Long2ObjectOpenHashMap<>();
        LongSet obstructedPositions = new LongArraySet();

        PredicateContext cxt = new PredicateContext(null);
        cxt.updateLevel(controller.getLevel());
        int checkedBlocks = 0;

        ObjectArrayFIFOQueue<Long2ObjectMap<BlockState>> steps = new ObjectArrayFIFOQueue<>();

        Long2ObjectMap<BlockState> currentStep = new Long2ObjectOpenHashMap<>();

        Reference2IntOpenHashMap<Item> whatWeWant = new Reference2IntOpenHashMap<>();

        // Step 1. Check for existing blocks and obstructions to placement.
        for (var entry : blocksToPlace.entrySet()) {
            if (checkedBlocks >= 32) {
                steps.enqueue(currentStep);
                currentStep = new Long2ObjectOpenHashMap<>();
                checkedBlocks = 0;
            }

            BlockPos pos = entry.getKey();
            BlockState blockStateToPlace = entry.getValue().getBlockState();;
            var existingBlockState = controller.getLevel().getBlockState(pos);

            if (existingBlockState.isAir()) {
                if (blockStateToPlace.isAir()) continue;

                currentStep.put(pos.asLong(), blockStateToPlace);
                allPlacements.put(pos.asLong(), blockStateToPlace);
                checkedBlocks++;
                whatWeWant.addTo(blockStateToPlace.getBlock().asItem(), 1);

                continue;
            }
            // world -> schema mapping to have predicate lookup relative to the pattern
            BlockPos schemaPos = structureTransform.toSource(pos);
            var predicate = structureHelper.getPredicateFromPos(pattern, schemaPos, structureTransform.getFrom());

            cxt.updatePos(pos);
            var innerPredicate = predicate.getPredicateAtPos(cxt);
            if (innerPredicate.hasMatched() && !(predicate.isAir() || predicate.isAny())) {
                alreadyValidPlaced.put(pos.asLong(), existingBlockState);
            } else {
                if (existingBlockState.canBeReplaced()) {
                    currentStep.put(pos.asLong(), blockStateToPlace);
                    allPlacements.put(pos.asLong(), blockStateToPlace);
                    whatWeWant.addTo(blockStateToPlace.getBlock().asItem(), 1);
                    checkedBlocks++;
                } else {
                    obstructedPositions.add(pos.asLong());
                }
            }
        }

        steps.enqueue(currentStep);

        // Step 3. Try to fetch from inventory
        Reference2IntOpenHashMap<Item> whatWeHave = new Reference2IntOpenHashMap<>();

        for (var entry : whatWeWant.reference2IntEntrySet()) {
            Item desiredItem = entry.getKey();
            int desiredAmount = entry.getIntValue();
            var slotIndex = player.getInventory().findSlotMatchingItem(new ItemStack(desiredItem));
            if (slotIndex == -1) continue;

            var playerSlotStack = player.getInventory().getItem(slotIndex);
            int toDeduct = Math.min(playerSlotStack.getCount(), desiredAmount);

            whatWeHave.put(desiredItem, toDeduct);
        }

        List<ItemStack> inInventory = whatWeHave.reference2IntEntrySet().stream()
                .map(e -> new ItemStack(e.getKey(), e.getIntValue()))
                .toList();

        // Step 3a. Calculate remaining items
        Reference2IntOpenHashMap<Item> whatWeDontHave = new Reference2IntOpenHashMap<>();
        for (var entry : whatWeWant.reference2IntEntrySet()) {
            Item item1 = entry.getKey();
            int count = whatWeHave.getOrDefault(item1, 0);
            if (count < entry.getIntValue()) {
                whatWeDontHave.put(item1, entry.getIntValue() - count);
            }
        }

        // Step 3b. Try to fetch from AE
        Reference2IntOpenHashMap<Item> whatWeHaveAE = new Reference2IntOpenHashMap<>();
        Component linkError = null;
        if (GTCEu.Mods.isAE2Loaded()) {
            linkError = AEWrapper.getLinkError(item, controller.getLevel());
            whatWeHaveAE = AEWrapper.tryGrid(whatWeDontHave, controller.getLevel(), item, player, true);
        }

        List<ItemStack> inAE2 = whatWeHaveAE.reference2IntEntrySet().stream()
                .map(e -> new ItemStack(e.getKey(), e.getIntValue())).toList();

        // Step 4. Calculate what is missing
        for (var entry : allPlacements.long2ObjectEntrySet()) {
            BlockState toPlace = entry.getValue();
            Item itemToUse = toPlace.getBlock().asItem();

            if (toPlace.isAir()) {
                continue;
            }

            whatWeHave.addTo(itemToUse, -1);
            int blocksLeft = whatWeHave.getInt(itemToUse);
            if (blocksLeft < 0) {
                whatWeHaveAE.addTo(itemToUse, -1);
                blocksLeft = whatWeHaveAE.getInt(itemToUse);
                if (blocksLeft < 0) continue;
            }
            whatWeWant.addTo(itemToUse, -1);
            int remainingNeeded = whatWeWant.getInt(itemToUse);
            if (remainingNeeded <= 0) {
                whatWeWant.removeInt(itemToUse);
            }
        }

        var missingItems = whatWeWant.reference2IntEntrySet().stream()
                .map(e -> new ItemStack(e.getKey(), e.getIntValue())).toList();

        return new AutobuildPlan(player, controller, obstructedPositions.isEmpty() && missingItems.isEmpty(),
                steps, alreadyValidPlaced, obstructedPositions, inInventory, inAE2, missingItems, linkError);
    }

    private static boolean placeAsPlayer(ServerPlayer player, BlockPos pos, BlockState state, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack)) return false;

        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) return false;
        if (ForgeEventFactory.onBlockPlace(player, snapshot, Direction.UP)) {
            snapshot.restore(true, false);
            return false;
        }

        BlockItem.updateCustomBlockEntityTag(level, player, pos, stack);
        state.getBlock().setPlacedBy(level, pos, state, player, stack);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        return true;
    }

    public static void printBlockList(Component firstMessage, List<ItemStack> blockList, Player player) {
        if (!blockList.isEmpty()) {
            player.displayClientMessage(
                    firstMessage, false);
            MutableComponent toPrint = Component.empty();
            boolean first = true;
            for (ItemStack stack : blockList) {
                if (stack.isEmpty()) continue;
                if (!first) toPrint = toPrint.append(",\n");
                toPrint = toPrint.append(stack.getCount() + "x ").append(stack.getHoverName());
                first = false;
            }
            player.displayClientMessage(toPrint, false);
        }
    }

    public static class AEWrapper {

        public static @Nullable Component getLinkError(ItemStack stack, Level level) {
            if (!(level instanceof ServerLevel serverLevel)) {
                return null;
            }

            var linkedPos = TerminalBehavior.getLinkedPos(stack);
            if (linkedPos == null) {
                return Component.translatable("gui.gtceu.terminal.not_bound_to_me_network");
            }

            var linkedLevel = serverLevel.getServer().getLevel(linkedPos.dimension());
            if (linkedLevel == null) {
                return Component.translatable("gui.gtceu.terminal.me_network_invalid");
            }

            var be = Platform.getTickingBlockEntity(linkedLevel, linkedPos.pos());
            if (!(be instanceof IWirelessAccessPoint accessPoint)) {
                return Component.translatable("gui.gtceu.terminal.me_network_invalid");
            }

            var grid = accessPoint.getGrid();
            if (grid == null) {
                return Component.translatable("gui.gtceu.terminal.me_network_missing");
            }
            return null;
        }

        @Nullable
        public static IGrid getLinkedGrid(ItemStack stack, Level level) {
            if (!(level instanceof ServerLevel serverLevel)) {
                return null;
            }

            var linkedPos = TerminalBehavior.getLinkedPos(stack);
            if (linkedPos == null) {
                return null;
            }

            var linkedLevel = serverLevel.getServer().getLevel(linkedPos.dimension());
            if (linkedLevel == null) {
                return null;
            }

            var be = Platform.getTickingBlockEntity(linkedLevel, linkedPos.pos());
            if (!(be instanceof IWirelessAccessPoint accessPoint)) {
                return null;
            }

            var grid = accessPoint.getGrid();
            if (grid == null) {
                return null;
            }
            return grid;
        }

        public static Reference2IntOpenHashMap<Item> tryGrid(Reference2IntOpenHashMap<Item> itemMap, Level level, ItemStack stack,
                                                             Player player, boolean simulate) {
            Reference2IntOpenHashMap<Item> ret = new Reference2IntOpenHashMap<>();

            var grid = getLinkedGrid(stack, level);
            if (grid == null) return ret;

            MEStorage storage = grid.getStorageService().getInventory();
            for (var entry : itemMap.reference2IntEntrySet()) {
                int value = (int) storage.extract(AEItemKey.of(entry.getKey()), entry.getIntValue(),
                        Actionable.ofSimulate(simulate), IActionSource.ofPlayer(player));
                if (value > 0) {
                    ret.put(entry.getKey(), value);
                }
            }
            return ret;
        }
    }
}
