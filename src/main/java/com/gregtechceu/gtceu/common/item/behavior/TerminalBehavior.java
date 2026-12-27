package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.multiblock.util.AutobuildHelper;
import com.gregtechceu.gtceu.common.mui.multi_preview.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.common.mui.multi_preview.TerminalPreviewWidget;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.gregtechceu.gtceu.common.network.packets.CPacketTerminalSettings;
import com.gregtechceu.gtceu.common.network.packets.SPacketAutobuildHighlight;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TerminalBehavior implements IInteractionItem, IAddInformation, IItemUIHolder {

    public static final String ACCESS_POINT_TAG = "access_pos";
    private static final String CONTROLLER_INFO_TAG = "controller";
    private static final String SCHEMA_INFO_TAG = "schema";

    // todo somewhere client panel warning if the structure to be built is invalid
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        var info = loadControllerInfo(stack);
        if (info == null) return InteractionResult.PASS;

        if (player == null || !player.isShiftKeyDown()) {
            return IItemUIHolder.super.useOn(context);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        if (!(MetaMachine.getMachine(level, pos) instanceof MultiblockControllerMachine controller)) {
            return IItemUIHolder.super.useOn(context);
        }

        ControllerInfo clickedInfo = new ControllerInfo(controller);

        if (clickedInfo.definition() != info.definition() || clickedInfo.flipped() != info.flipped() ||
                clickedInfo.facing() != info.facing() || clickedInfo.upFace() != info.upFace()) {
            serverPlayer.displayClientMessage(Component.translatable("gui.gtceu.terminal.invalid_target"), true);
            return InteractionResult.FAIL;
        }

        MultiblockSchemaInfo schemaInfo = loadSchemaInfo(stack, clickedInfo);

        if (!AutobuildHelper.isInAutobuildRange(serverPlayer, clickedInfo)) {
            player.displayClientMessage(Component.translatable("gui.gtceu.terminal.out_of_range"), true);
            return InteractionResult.FAIL;
        }

        Component error = AutobuildHelper.checkCanAutobuild(serverPlayer, clickedInfo);

        if (error != null) {
            player.displayClientMessage(error, true);
            return InteractionResult.FAIL;
        }

        var result = AutobuildHelper.tryBuildStructure(level, serverPlayer, context.getItemInHand(), schemaInfo, controller, false);

        if (!result.success() && result.ae2LinkError() != null) {
            serverPlayer.displayClientMessage(result.ae2LinkError(), true);
        }

        if (!result.consumedFromAE2().isEmpty()) {
            AutobuildHelper.printBlockList(Component.translatable("gui.gtceu.autobuild.ae_blocks").withStyle(ChatFormatting.AQUA),
                    result.consumedFromAE2(), player);
        }

        if (!result.missingItems().isEmpty()) {
            AutobuildHelper.printBlockList(Component.translatable("gui.gtceu.autobuild.missing_blocks").withStyle(ChatFormatting.RED),
                    result.missingItems(), player);
        }

        if (!result.obstructedPositions().isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable("gui.gtceu.autobuild.unplaced_blocks").withStyle(ChatFormatting.RED),
                    false);
            GTNetwork.sendToPlayer(serverPlayer, new SPacketAutobuildHighlight(result.obstructedPositions().toLongArray()));
        }

        if (result.success()) {
            SoundType soundType = controller.getBlockState().getSoundType();
            level.playSound(null, player.blockPosition(), soundType.getPlaceSound(), SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();

        if (!(MetaMachine.getMachine(level, blockPos) instanceof MultiblockControllerMachine controller)) {
            return InteractionResult.PASS;
        }

        if (player == null || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            player.displayClientMessage(Component.translatable("gui.gtceu.terminal.controller_bound"), true);
        } else {
            ControllerInfo oldInfo = loadControllerInfo(itemStack);
            // TODO make the schema be rotation agnostic so the real multi controller doesn't need the exact same rotation as the terminal
            // preview rotation
            if (oldInfo == null || oldInfo.definition() != controller.getDefinition() || oldInfo.facing() != controller.getFrontFacing() ||
                    oldInfo.upFace() != controller.getUpwardsFacing() || oldInfo.flipped() != controller.isFlipped()) {
                itemStack.removeTagKey(SCHEMA_INFO_TAG);
            }

            itemStack.removeTagKey(CONTROLLER_INFO_TAG);
            itemStack.getOrCreateTag().put(CONTROLLER_INFO_TAG,
                    ControllerInfo.CODEC.encodeStart(NbtOps.INSTANCE, new ControllerInfo(controller)).getOrThrow(false,
                            GTCEu.LOGGER::error));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public boolean shouldOpenUI(ItemStack item) {
        return item.getOrCreateTag().contains(CONTROLLER_INFO_TAG);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Item item, Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (!shouldOpenUI(stack)) {
            if (level.isClientSide()) player.displayClientMessage(Component.translatable("gui.gtceu.terminal.no_controller"), true);
            return InteractionResultHolder.pass(stack);
        }

        return IItemUIHolder.super.use(item, level, player, usedHand);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        ItemStack stack = data.getUsedItemStack();
        InteractionHand hand = data.getSlotIndex() == Inventory.SLOT_OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

        var controllerInfo = TerminalBehavior.loadControllerInfo(stack);

        // This shouldn't happen
        if (controllerInfo == null) return new ModularPanel<>("terminal");

        MultiblockSchemaInfo schemaInfo = TerminalBehavior.loadSchemaInfo(stack, controllerInfo);

        TerminalPreviewWidget previewWidget = new TerminalPreviewWidget(controllerInfo, schemaInfo, data, syncManager, 200, 200);

        return ModularPanel.defaultPanel("terminal")
                .coverChildren()
                .child(previewWidget)
                .onCloseAction(w -> {
                    if (!syncManager.isClient()) return;
                    TerminalBehavior.writeMultiblockInfo(hand, previewWidget);
                });
    }

    public static void writeMultiblockInfo(InteractionHand hand,
                                           TerminalPreviewWidget previewWidget) {
        MultiblockSchemaInfo schemaInfo = previewWidget.getMultiblockSchemaInfo();

        GTNetwork.sendToServer(
                new CPacketTerminalSettings(hand, schemaInfo, previewWidget.isClearMulti(), previewWidget.isClearPreferences()));
    }

    public static void applyUserPreferences(ItemStack item, MultiblockSchemaInfo schemaInfo,
                                            boolean isClearMulti,
                                            boolean isClearPreferences) {
        CompoundTag tag = item.getOrCreateTag();
        if (isClearMulti) {
            tag.remove(CONTROLLER_INFO_TAG);
        } else if (isClearPreferences) {
            var controllerInfo = ControllerInfo.CODEC
                    .parse(NbtOps.INSTANCE, tag.getCompound(CONTROLLER_INFO_TAG))
                    .getOrThrow(false, GTCEu.LOGGER::error);
            tag.put(SCHEMA_INFO_TAG,
                    MultiblockSchemaInfo.CODEC
                            .encodeStart(NbtOps.INSTANCE, defaultSchemaInfo(controllerInfo))
                            .getOrThrow(false, GTCEu.LOGGER::error));
        } else {
            tag.put(SCHEMA_INFO_TAG, MultiblockSchemaInfo.CODEC.encodeStart(NbtOps.INSTANCE, schemaInfo)
                    .getOrThrow(false, GTCEu.LOGGER::error));
        }
    }

    private static MultiblockSchemaInfo defaultSchemaInfo(ControllerInfo controllerInfo) {
        MultiblockSchemaInfo schemaInfo = new MultiblockSchemaInfo(controllerInfo.definition());
        schemaInfo.setFlipped(controllerInfo.flipped());
        return schemaInfo;
    }

    public static MultiblockSchemaInfo loadSchemaInfo(ItemStack stack, ControllerInfo controllerInfo) {
        CompoundTag tag = stack.getOrCreateTag();
        if (tag.contains(SCHEMA_INFO_TAG)) {
            try {
                return MultiblockSchemaInfo.CODEC
                        .parse(NbtOps.INSTANCE, tag.getCompound(SCHEMA_INFO_TAG))
                        .getOrThrow(false, GTCEu.LOGGER::error);
            } catch (Exception e) {
                return defaultSchemaInfo(controllerInfo);
            }
        } else {
            return defaultSchemaInfo(controllerInfo);
        }
    }

    public static @Nullable ControllerInfo loadControllerInfo(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(CONTROLLER_INFO_TAG)) return null;
        return ControllerInfo.CODEC
                .parse(NbtOps.INSTANCE, tag.getCompound(CONTROLLER_INFO_TAG))
                .getOrThrow(false, GTCEu.LOGGER::error);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        var info = loadControllerInfo(stack);
        if (info != null) {
            tooltipComponents.add(Component.translatable("gui.gtceu.terminal.bound_to_controller",
                    info.pos().pos().toShortString(), GTUtil.getDimensionName(info.pos().dimension()))
                    .withStyle(ChatFormatting.GOLD));
            tooltipComponents.add(info.definition().getBlock().getName());
        }

        GlobalPos aeBinding = getLinkedPos(stack);
        if (aeBinding != null) {
            tooltipComponents.add(Component.translatable("gui.gtceu.terminal.bound_to_me_network",
                    aeBinding.pos().toShortString(),
                    GTUtil.getDimensionName(aeBinding.dimension()))
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    @Nullable
    public static GlobalPos getLinkedPos(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(ACCESS_POINT_TAG)) {
            try {
                return GlobalPos.CODEC
                        .parse(NbtOps.INSTANCE, tag.get(ACCESS_POINT_TAG))
                        .getOrThrow(false, GTCEu.LOGGER::error);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    public record ControllerInfo(MultiblockMachineDefinition definition, GlobalPos pos, Direction facing,
                                 Direction upFace, boolean flipped) {

        // spotless:off
        public static final Codec<ControllerInfo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                MultiblockMachineDefinition.CODEC.fieldOf("definition").forGetter(ControllerInfo::definition),
                GlobalPos.CODEC.fieldOf("pos").forGetter(ControllerInfo::pos),
                Direction.CODEC.fieldOf("facing").forGetter(ControllerInfo::facing),
                Direction.CODEC.fieldOf("up").forGetter(ControllerInfo::upFace),
                Codec.BOOL.fieldOf("flipped").forGetter(ControllerInfo::flipped)
        ).apply(instance, ControllerInfo::new));
        //spotless:on

        public ControllerInfo(MultiblockControllerMachine machine) {
            this(machine.getDefinition(), GlobalPos.of(machine.getLevel().dimension(), machine.getBlockPos()), machine.getFrontFacing(),
                    machine.getUpwardsFacing(),
                    machine.isFlipped());
        }
    }
}
