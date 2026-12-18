package com.gregtechceu.gtceu.common.medicalcondition;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketAddHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketRemoveHazardZone;
import com.gregtechceu.gtceu.common.network.packets.hazard.SPacketSyncHazardZoneStrength;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.util.ExtraCodecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Full-chunk environmental hazards. e.g. pollution.
 */
public class EnvironmentalHazardSavedData extends SavedData {

    public static final float MIN_STRENGTH_FOR_SPREAD = 1000;

    private final ServerLevel serverLevel;

    /**
     * Map of source position to a triple of (trigger, material).
     */
    @Getter
    private final Map<SectionPos, HazardZone> hazardZones = new HashMap<>();

    public static EnvironmentalHazardSavedData getOrCreate(ServerLevel serverLevel) {
        return serverLevel.getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(() -> new EnvironmentalHazardSavedData(serverLevel),
                        (tag, provider) -> new EnvironmentalHazardSavedData(serverLevel, tag)),
                        "gtceu_environmental_hazard_tracker");
    }

    public EnvironmentalHazardSavedData(ServerLevel serverLevel) {
        this.serverLevel = serverLevel;
    }

    public EnvironmentalHazardSavedData(ServerLevel serverLevel, CompoundTag tag) {
        this(serverLevel);
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }
        var ops = RegistryOps.create(NbtOps.INSTANCE, serverLevel.registryAccess());

        ListTag allHazardZones = tag.getList("zones", Tag.TAG_COMPOUND);
        for (int i = 0; i < allHazardZones.size(); ++i) {
            CompoundTag zoneTag = allHazardZones.getCompound(i);

            SectionPos source = SectionPos.of(zoneTag.getLong("pos"));
            var zone = HazardZone.CODEC.parse(ops, zoneTag).result();
            if (zone.isEmpty()) {
                continue;
            }
            this.hazardZones.put(source, zone.get());
        }
    }

    public void tick() {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        Set<SectionPos> zonesToSpread = new HashSet<>();
        Set<SectionPos> zonesToRemove = new HashSet<>();
        for (final var entry : hazardZones.entrySet()) {
            SectionPos pos = entry.getKey();
            HazardZone zone = entry.getValue();
            Stream<ServerPlayer> playersInZone = serverLevel.players()
                    .stream()
                    .filter(player -> SectionPos.of(BlockPos.containing(player.getEyePosition())).equals(pos));
            tickPlayerHazards(zone, playersInZone);

            zone = zone.removeStrength(ConfigHolder.INSTANCE.gameplay.environmentalHazardDecayRate);
            if (zone == null) {
                zonesToRemove.add(pos);
            } else if (zone.canSpread() && zone.strength() > MIN_STRENGTH_FOR_SPREAD) {
                zonesToSpread.add(pos);
            }
        }

        // remove empty zones
        for (SectionPos pos : zonesToRemove) {
            hazardZones.remove(pos);
            if (this.serverLevel.hasChunk(pos.x(), pos.z())) {
                PacketDistributor.sendToPlayersTrackingChunk(this.serverLevel, pos.chunk(), new SPacketRemoveHazardZone(pos));
            }
        }

        for (SectionPos pos : zonesToSpread) {
            final HazardZone zone = hazardZones.get(pos);
            MutableFloat removedStrength = new MutableFloat(0.0f);
            SectionPos.cube(pos, 1).forEach(relativePos -> {
                hazardZones.compute(relativePos, (p, v) -> {
                    HazardZone newZone;
                    if (v != null && v.condition() == zone.condition() && v.trigger() == zone.trigger()) {
                        newZone = v.addStrength(20);
                        sendSyncZonePacket(p, newZone);
                    } else {
                        newZone = new HazardZone(p.center(), 20, true, zone.trigger(), zone.condition());
                        sendAddZonePacket(p, newZone);
                    }
                    return newZone;
                });
                removedStrength.add(20.0f);
            });
            HazardZone newZone = zone.removeStrength(removedStrength.floatValue());
            if (newZone == null) {
                hazardZones.remove(pos);
                if (this.serverLevel.hasChunk(pos.x(), pos.z())) {
                    PacketDistributor.sendToPlayersTrackingChunk(this.serverLevel, pos.chunk(),
                            new SPacketRemoveHazardZone(pos));
                }
            }
            this.setDirty();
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
     * finds the hazard zone that's in the chunk pos.
     *
     * @param pos the position to find zones for.
     * @return all zones that were found.
     */
    @Nullable
    public HazardZone getZoneByPos(SectionPos pos) {
        return hazardZones.get(pos);
    }

    /**
     * finds the hazard zone that's in the chunk the block pos is in.
     *
     * @param containedPos the position to find zones for.
     * @return all zones that were found.
     */
    @Nullable
    public HazardZone getZoneByContainedPos(BlockPos containedPos) {
        return getZoneByPos(SectionPos.of(containedPos));
    }

    /**
     * finds all hazard zones that contain the given position and have the correct condition.
     *
     * @param containedPos the position to find zones for.
     * @return all zones that were found.
     */
    @Nullable
    public HazardZone getZoneByContainedPosAndCondition(BlockPos containedPos, MedicalCondition condition) {
        HazardZone zone = hazardZones.get(SectionPos.of(containedPos));
        return zone != null && zone.condition == condition ? zone : null;
    }

    public void removeZone(BlockPos blockPos) {
        this.removeZone(SectionPos.of(blockPos));
    }

    public void removeZone(BlockPos blockPos, MedicalCondition condition) {
        SectionPos pos = SectionPos.of(blockPos);
        if (this.hazardZones.get(pos).condition() == condition) {
            removeZone(pos);
        }
    }

    public void removeZone(SectionPos pos) {
        this.hazardZones.remove(pos);
        if (this.serverLevel.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.serverLevel, pos.chunk(), new SPacketRemoveHazardZone(pos));
        }
    }

    public void addZone(SectionPos source, HazardZone zone) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        HazardZone existing = this.hazardZones.get(source);
        if (existing != null && existing.condition == zone.condition) {
            existing.addStrength(zone.strength());
            sendSyncZonePacket(source, existing);
        } else if (!this.hazardZones.containsKey(source)) {
            this.hazardZones.put(source, zone);
            sendAddZonePacket(source, zone);
        }
        this.setDirty();
    }

    public void addZone(BlockPos source, float strength, boolean canSpread,
                        HazardProperty.HazardTrigger trigger, MedicalCondition condition) {
        addZone(SectionPos.of(source), new HazardZone(source, strength, canSpread, trigger, condition));
    }

    @NotNull
    @Override
    public CompoundTag save(@NotNull CompoundTag compoundTag, @NotNull HolderLookup.Provider provider) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, provider);

        ListTag hazardZonesTag = new ListTag();
        for (var entry : hazardZones.entrySet()) {
            CompoundTag zoneTag = new CompoundTag();

            zoneTag.putLong("pos", entry.getKey().asLong());

            var realTag = HazardZone.CODEC.encode(entry.getValue(), ops, zoneTag).result();
            if (realTag.isEmpty()) {
                continue;
            }
            // realTag also contains the initial zoneTag's contents, so we don't need to merge the two
            hazardZonesTag.add(realTag.get());
        }
        compoundTag.put("zones", hazardZonesTag);
        return compoundTag;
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

        public HazardZone removeStrength(float toRemove) {
            this.strength -= toRemove;
            if (this.strength <= 0) {
                return null;
            }
            return this;
        }
    }

    public void sendAddZonePacket(SectionPos pos, HazardZone zone) {
        if (this.serverLevel.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.serverLevel, pos.chunk(), new SPacketAddHazardZone(pos, zone));
        }
    }

    public void sendSyncZonePacket(SectionPos pos, HazardZone zone) {
        if (this.serverLevel.hasChunk(pos.x(), pos.z())) {
            PacketDistributor.sendToPlayersTrackingChunk(this.serverLevel, pos.chunk(),
                    new SPacketSyncHazardZoneStrength(pos, zone.strength()));
        }
    }
}
