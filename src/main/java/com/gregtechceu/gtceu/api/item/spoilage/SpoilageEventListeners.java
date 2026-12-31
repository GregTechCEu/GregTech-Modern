package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.common.data.GTDataMaps;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@ApiStatus.Internal
public class SpoilageEventListeners {

    public static void init(IEventBus eventBus) {
        if (!SpoilUtils.spoilageEnabled()) return;
        eventBus.addListener(SpoilageEventListeners::addSpoilTransferModifier);
        NeoForge.EVENT_BUS.register(SpoilageEventListeners.class);
    }

    @SubscribeEvent
    public static void addSpoilageTooltips(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltips = event.getToolTip();
        TooltipFlag flag = event.getFlags();

        ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
        if (spoilable instanceof IAddInformation withTooltip) {
            withTooltip.appendHoverText(stack, event.getContext(), tooltips, flag);
        }
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (BuiltInRegistries.ITEM.getDataMap(GTDataMaps.SPOILABLE_BEHAVIOR).isEmpty()) return;

        BlockSpoilTicker.get(level).tick();

        for (Entity entity : level.getAllEntities()) {
            if (!SpoilUtils.shouldTickEntity(entity.getClass())) continue;
            if (entity.tickCount % SpoilUtils.ENTITY_UPDATE_FREQUENCY != 0) continue;
            // process spoilage updates for all loaded entities
            SpoilUtils.updateEntity(entity);
        }
    }

    @SubscribeEvent
    public static void chunkLoaded(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            // the event is only given level chunks by forge, so something's gone funny
            return;
        }
        if (!(chunk.getLevel() instanceof ServerLevel level)) return;

        BlockSpoilTicker.get(level).chunkLoaded(chunk);
    }

    @SubscribeEvent
    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        if (!(chunk.getLevel() instanceof ServerLevel level)) return;

        BlockSpoilTicker.get(level).chunkUnloaded(chunk);
    }

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (BuiltInRegistries.ITEM.getDataMap(GTDataMaps.SPOILABLE_BEHAVIOR).isEmpty()) return;

        if (player.tickCount % SpoilUtils.PLAYER_UPDATE_FREQUENCY == 0) {
            SpoilUtils.updateEntity(player);
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (BuiltInRegistries.ITEM.getDataMap(GTDataMaps.SPOILABLE_BEHAVIOR).isEmpty()) return;

        for (var slot : event.getContainer().slots) {
            AtomicReference<ItemStack> current = new AtomicReference<>(slot.getItem().copy());
            SpoilUtils.update(current.get(), new SpoilContext(player.level(), player.blockPosition(), null, current::set));

            if (!ItemStack.isSameItemSameComponents(current.get(), slot.getItem())) {
                slot.set(current.get());
            }
        }

        event.getContainer().broadcastChanges();
    }

    private static void addSpoilTransferModifier(ContentModificationEvent.Machine event) {
        event.getBuilder().addRecipeModifier(GTRecipeModifiers.SPOILAGE_TRANSFER);
    }
}
