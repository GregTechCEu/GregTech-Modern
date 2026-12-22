package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@ApiStatus.Internal
public class SpoilageEventListeners {

    public static void init(IEventBus eventBus) {
        if (!SpoilUtils.spoilageEnabled()) return;
        eventBus.addListener(SpoilageEventListeners::addSpoilTransferModifier);
        MinecraftForge.EVENT_BUS.register(SpoilageEventListeners.class);
    }

    @SubscribeEvent
    public static void addSpoilageTooltips(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        List<Component> tooltips = event.getToolTip();
        TooltipFlag flag = event.getFlags();

        ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
        if (spoilable instanceof IAddInformation withTooltip) {
            withTooltip.appendHoverText(stack, player == null ? null : player.level(), tooltips, flag);
        }
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (!SpoilableBehavior.ANY_SPOILABLE_REGISTERED) return;

        BlockEntitySpoilTicker.get(level).tick();

        for (Entity entity : level.getAllEntities()) {
            if (!SpoilUtils.shouldTickEntity(entity.getClass())) continue;
            if (entity.tickCount % SpoilUtils.ENTITY_UPDATE_FREQUENCY != 0) continue;
            // process spoilage updates for all loaded entities
            SpoilUtils.updateEntity(entity);
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!SpoilableBehavior.ANY_SPOILABLE_REGISTERED) return;

        if (player.tickCount % SpoilUtils.PLAYER_UPDATE_FREQUENCY == 0) {
            SpoilUtils.updateEntity(player);
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!SpoilableBehavior.ANY_SPOILABLE_REGISTERED) return;

        for (var slot : event.getContainer().slots) {
            AtomicReference<ItemStack> current = new AtomicReference<>(slot.getItem().copy());
            SpoilUtils.update(current.get(), new SpoilContext(player.level(), player.blockPosition(), null, current::set));

            if (!ItemStack.isSameItemSameTags(current.get(), slot.getItem())) {
                slot.set(current.get());
            }
        }

        event.getContainer().broadcastChanges();
    }

    private static void addSpoilTransferModifier(ContentModificationEvent.Machine event) {
        event.getBuilder().addRecipeModifier(GTRecipeModifiers.SPOILAGE_TRANSFER);
    }

    @SubscribeEvent
    public static void chunkLoaded(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            // the event is only given level chunks by forge, so something's gone funny
            return;
        }
        if (!(chunk.getLevel() instanceof ServerLevel level)) return;

        BlockEntitySpoilTicker.get(level).chunkLoaded(chunk);
    }

    @SubscribeEvent
    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        if (!(chunk.getLevel() instanceof ServerLevel level)) return;

        BlockEntitySpoilTicker.get(level).chunkUnloaded(chunk);
    }
}
