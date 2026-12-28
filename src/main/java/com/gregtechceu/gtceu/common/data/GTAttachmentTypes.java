package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.item.spoilage.BlockSpoilTicker;
import com.gregtechceu.gtceu.common.medicalcondition.LevelEnvironmentalHazards.ChunkHazards;
import com.gregtechceu.gtceu.common.medicalcondition.MedicalConditionTracker;
import com.gregtechceu.gtceu.utils.codec.MoreAttachmentBuilders;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.tterrag.registrate.util.entry.RegistryEntry;
import org.jetbrains.annotations.ApiStatus;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class GTAttachmentTypes {

    public static final RegistryEntry<AttachmentType<?>, AttachmentType<MedicalConditionTracker>> MEDICAL_CONDITION_TRACKER = REGISTRATE
            .simple("hazard_tracker", NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                    () -> AttachmentType.serializable(MedicalConditionTracker::create)
                            .sync(MedicalConditionTracker.SyncHandler.INSTANCE)
                            .build());

    @ApiStatus.Internal
    public static final RegistryEntry<AttachmentType<?>, AttachmentType<LevelChunkTicks<Block>>> SPOILAGE_CHUNK_TICKS = REGISTRATE
            .simple("spoilage_chunk_ticks", NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                    () -> AttachmentType.builder(() -> new LevelChunkTicks<Block>())
                            .serialize(BlockSpoilTicker.ChunkTickSerializer.INSTANCE)
                            .build());

    @ApiStatus.Internal
    public static final RegistryEntry<AttachmentType<?>, AttachmentType<ChunkHazards>> CHUNK_HAZARDS = REGISTRATE
            .simple("chunk_hazards", NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                    () -> MoreAttachmentBuilders.serializableAndNetworkable(ChunkHazards::new)
                            .copyHandler(ChunkHazards::copy)
                            .build());

    public static void init() {}
}
