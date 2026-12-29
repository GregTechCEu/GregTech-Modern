package com.gregtechceu.gtceu.common.medicalcondition;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTAttachmentTypes;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketAddHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketRemoveHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketSyncHazardZoneStrength;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.LevelAttached;
import com.gregtechceu.gtceu.utils.codec.ISyncableAttachment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Full-chunk environmental hazards. e.g. pollution.
 */
public class LevelEnvironmentalHazards {

    private static final LevelAttached<LevelEnvironmentalHazards> TICKERS = new LevelAttached<>(LevelEnvironmentalHazards::new);

    public static final float MIN_STRENGTH_FOR_SPREAD = 1000;

    public static LevelEnvironmentalHazards get(ServerLevel level) {
        return TICKERS.get(level);
    }

    private final ServerLevel level;

    private LevelEnvironmentalHazards(LevelAccessor levelAccessor) {
        if (!(levelAccessor instanceof ServerLevel serverLevel)) {
            throw new IllegalArgumentException("LevelEnvironmentalHazards only works on servers!");
        }
        this.level = serverLevel;
    }

    public void tick() {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        Map<SectionPos, HazardZone> zonesToSpread = new HashMap<>();

        for (ChunkHolder chunkHolder : this.level.getChunkSource().chunkMap.getChunks()) {
            LevelChunk chunk = chunkHolder.getTickingChunk();
            if (chunk == null) {
                continue;
            }
            tickChunkHazards(chunk, zonesToSpread);
        }

        for (var entry : zonesToSpread.entrySet()) {
            SectionPos pos = entry.getKey();
            ChunkHazards chunkHazards = getChunkHazards(pos);
            final HazardZone zone = entry.getValue();

            MutableFloat removedStrength = new MutableFloat(0.0f);
            SectionPos.cube(pos, 1).forEach(relativePos -> {
                chunkHazards.compute(relativePos, (v) -> {
                    HazardZone newZone;
                    if (v != null && v.condition() == zone.condition() && v.trigger() == zone.trigger()) {
                        newZone = v.addStrength(20);
                        sendSyncZonePacket(relativePos, newZone);
                    } else {
                        newZone = new HazardZone(relativePos.center(), 20, true, zone.trigger(), zone.condition());
                        sendAddZonePacket(relativePos, newZone);
                    }
                    return newZone;
                });
                removedStrength.add(20.0f);
            });
            HazardZone newZone = zone.removeStrength(removedStrength.floatValue());
            if (newZone == null) {
                removeZone(pos);
            }
        }
    }

    private void tickChunkHazards(LevelChunk chunk, Map<SectionPos, HazardZone> toSpread) {
        ChunkPos chunkPos = chunk.getPos();
        ChunkHazards chunkHazards = chunk.getData(GTAttachmentTypes.CHUNK_HAZARDS);
        var hazardsBySectionY = new Int2ObjectArrayMap<>(chunkHazards.hazardsBySectionY);
        for (var entry : hazardsBySectionY.int2ObjectEntrySet()) {
            int sectionY = entry.getIntKey();
            SectionPos pos = SectionPos.of(chunkPos, sectionY);

            HazardZone zone = entry.getValue();
            Stream<ServerPlayer> playersInZone = level.players()
                    .stream()
                    .filter(player -> SectionPos.of(BlockPos.containing(player.getEyePosition())).equals(pos));
            tickPlayerHazards(zone, playersInZone);

            zone = zone.removeStrength(ConfigHolder.INSTANCE.gameplay.environmentalHazardDecayRate);
            if (zone == null) {
                removeZone(chunkHazards, pos);
            } else if (zone.canSpread() && zone.strength() > MIN_STRENGTH_FOR_SPREAD) {
                toSpread.put(pos, zone);
            }
        }
    }

    public void tickPlayerHazards(final HazardZone zone, Stream<ServerPlayer> playerStream) {
        playerStream.forEach(player -> {
            if (zone.trigger().protectionType().isProtected(player)) {
                // entity has proper safety equipment, so damage it per material every 5 seconds.
                zone.trigger().protectionType().damageEquipment(player, 1);
                // don't progress this material condition if entity is protected
                return;
            }

            MedicalConditionTracker tracker = GTCapabilityHelper.getMedicalConditionTracker(player);
            tracker.progressCondition(zone.condition(), zone.strength() / 1000f);
        });
    }

    /**
     * {@return the hazard zone that's in the given section}
     */
    @Nullable
    public HazardZone getZoneByPos(SectionPos pos) {
        return getChunkHazards(pos).get(pos);
    }

    /**
     * {@return the hazard zone that contains the given block position}
     */
    @Nullable
    public HazardZone getZoneByContainedPos(BlockPos containedPos) {
        return getZoneByPos(SectionPos.of(containedPos));
    }

    /**
     * {@return a valid hazard zone that contains the given block position and the given condition}
     */
    @Nullable
    public HazardZone getZoneByContainedPosAndCondition(BlockPos containedPos, MedicalCondition condition) {
        HazardZone zone = getZoneByContainedPos(containedPos);
        return zone != null && zone.condition == condition ? zone : null;
    }

    public void removeZone(BlockPos blockPos) {
        this.removeZone(SectionPos.of(blockPos));
    }

    public void removeZone(BlockPos blockPos, MedicalCondition condition) {
        this.removeZone(SectionPos.of(blockPos), condition);
    }

    public void removeZone(SectionPos pos) {
        this.removeZone(getChunkHazards(pos), pos);
    }

    public void removeZone(SectionPos pos, MedicalCondition condition) {
        HazardZone zone = getZoneByPos(pos);
        if (zone != null && zone.condition() == condition) {
            removeZone(pos);
        }
    }

    private void removeZone(ChunkHazards chunkHazards, SectionPos pos) {
        chunkHazards.remove(pos);
        if (this.level.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.level, pos.chunk(), new SPacketRemoveHazardZone(pos));
        }
    }

    public void addZone(SectionPos source, HazardZone zone) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        ChunkHazards chunkHazards = getChunkHazards(source);

        HazardZone existing = chunkHazards.get(source);
        if (existing != null && existing.condition == zone.condition) {
            existing.addStrength(zone.strength());
            sendSyncZonePacket(source, existing);
        } else if (!chunkHazards.contains(source)) {
            chunkHazards.set(source, zone);
            sendAddZonePacket(source, zone);
        }
    }

    public void addZone(BlockPos source, float strength, boolean canSpread,
                        HazardProperty.HazardTrigger trigger, MedicalCondition condition) {
        addZone(SectionPos.of(source), new HazardZone(source, strength, canSpread, trigger, condition));
    }

    public void compute(SectionPos pos, UnaryOperator<@Nullable HazardZone> operator) {
        getChunkHazards(pos).compute(pos, operator);
    }

    private ChunkHazards getChunkHazards(SectionPos pos) {
        return this.level.getChunk(pos.x(), pos.z()).getData(GTAttachmentTypes.CHUNK_HAZARDS);
    }

    @Accessors(fluent = true, chain = true)
    @AllArgsConstructor
    public static class HazardZone {

        // spotless:off
        public static final Codec<HazardZone> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("source").forGetter(HazardZone::source),
                ExtraCodecs.POSITIVE_FLOAT.fieldOf("strength").forGetter(HazardZone::strength),
                Codec.BOOL.fieldOf("can_spread").forGetter(HazardZone::canSpread),
                HazardProperty.HazardTrigger.CODEC.fieldOf("trigger").forGetter(HazardZone::trigger),
                GTRegistries.MEDICAL_CONDITIONS.byNameCodec().fieldOf("condition").forGetter(HazardZone::condition)
        ).apply(instance, HazardZone::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, HazardZone> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, HazardZone::source,
                ByteBufCodecs.FLOAT, HazardZone::strength,
                ByteBufCodecs.BOOL, HazardZone::canSpread,
                HazardProperty.HazardTrigger.STREAM_CODEC, HazardZone::trigger,
                ByteBufCodecs.registry(GTRegistries.Keys.MEDICAL_CONDITION), HazardZone::condition,
                HazardZone::new
        );
        // spotless:on

        @Getter
        private final BlockPos source;
        @Getter
        @Setter
        private float strength;
        @Getter
        private final boolean canSpread;
        @Getter
        private final HazardProperty.HazardTrigger trigger;
        @Getter
        private final MedicalCondition condition;

        public HazardZone addStrength(float toAdd) {
            this.strength += toAdd;
            return this;
        }

        public @Nullable HazardZone removeStrength(float toRemove) {
            this.strength -= toRemove;
            if (this.strength <= 0) {
                return null;
            }
            return this;
        }

        private HazardZone copy() {
            return new HazardZone(this.source, this.strength, this.canSpread, this.trigger, this.condition);
        }
    }

    public void sendAddZonePacket(SectionPos pos, HazardZone zone) {
        if (this.level.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.level, pos.chunk(), new SPacketAddHazardZone(pos, zone));
        }
    }

    public void sendSyncZonePacket(SectionPos pos, HazardZone zone) {
        if (this.level.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.level, pos.chunk(),
                    new SPacketSyncHazardZoneStrength(pos, zone.strength()));
        }
    }

    @ApiStatus.Internal
    public static class ChunkHazards implements INBTSerializable<ListTag>, ISyncableAttachment {

        private final ChunkAccess chunk;
        private final Int2ObjectArrayMap<HazardZone> hazardsBySectionY = new Int2ObjectArrayMap<>();

        public ChunkHazards(IAttachmentHolder holder) {
            if (!(holder instanceof ChunkAccess chunkAccess)) {
                throw new IllegalArgumentException("chunk_hazards attachments can only be attached to chunks!");
            }
            this.chunk = chunkAccess;
        }

        public @Nullable HazardZone get(SectionPos pos) {
            checkSection(pos);
            return hazardsBySectionY.get(pos.y());
        }

        public void set(SectionPos pos, HazardZone value) {
            checkSection(pos);
            hazardsBySectionY.put(pos.y(), value);
        }

        public @Nullable HazardZone remove(SectionPos pos) {
            checkSection(pos);
            return hazardsBySectionY.remove(pos.y());
        }

        public boolean contains(SectionPos pos) {
            checkSection(pos);
            return hazardsBySectionY.containsKey(pos.y());
        }

        public void compute(SectionPos pos, UnaryOperator<@Nullable HazardZone> operator) {
            checkSection(pos);
            hazardsBySectionY.compute(pos.y(), (y, zone) -> operator.apply(zone));
        }

        private void checkSection(SectionPos pos) {
            if (pos.x() != chunk.getPos().x || pos.z() != chunk.getPos().z) {
                GTCEu.LOGGER.warn(
                        "Accessing hazard zone information for unrelated chunk. Check your code! attached pos={}, requested pos={}",
                        this.chunk.getPos(), pos);
            }
        }

        @Override
        public ListTag serializeNBT(HolderLookup.Provider provider) {
            var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
            ListTag listTag = new ListTag();
            for (var entry : hazardsBySectionY.int2ObjectEntrySet()) {
                CompoundTag zoneTag = new CompoundTag();

                zoneTag.putInt("y", entry.getIntKey());
                var realTag = HazardZone.CODEC.encode(entry.getValue(), ops, zoneTag).result();
                if (realTag.isEmpty()) {
                    continue;
                }
                // realTag also contains the initial zoneTag's contents, so we don't need to merge the two
                listTag.add(realTag.get());
            }
            return listTag;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider provider, ListTag listTag) {
            var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
            int size = listTag.size();
            for (int i = 0; i < size; i++) {
                CompoundTag tag = listTag.getCompound(i);
                var zone = HazardZone.CODEC.parse(ops, tag).result();
                if (zone.isEmpty()) {
                    continue;
                }
                int sectionY = tag.getInt("y");
                hazardsBySectionY.put(sectionY, zone.get());
            }
        }

        @Override
        public void write(RegistryFriendlyByteBuf buf, boolean initialSync) {
            buf.writeVarInt(hazardsBySectionY.size());
            for (var entry : hazardsBySectionY.int2ObjectEntrySet()) {
                buf.writeVarInt(entry.getIntKey());
                HazardZone.STREAM_CODEC.encode(buf, entry.getValue());
            }
        }

        @Override
        public boolean read(RegistryFriendlyByteBuf buf) {
            int size = buf.readVarInt();
            if (size <= 0) {
                return false;
            }
            for (int i = 0; i < size; i++) {
                int y = buf.readVarInt();
                HazardZone zone = HazardZone.STREAM_CODEC.decode(buf);
                if (zone.strength() <= 0) continue;
                hazardsBySectionY.put(y, zone);
            }
            return !hazardsBySectionY.isEmpty();
        }

        public ChunkHazards copy(IAttachmentHolder holder, HolderLookup.Provider provider) {
            ChunkHazards copied = new ChunkHazards(holder);
            for (var entry : hazardsBySectionY.int2ObjectEntrySet()) {
                copied.hazardsBySectionY.put(entry.getIntKey(), entry.getValue().copy());
            }
            return copied;
        }
    }
}
