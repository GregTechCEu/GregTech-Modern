package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.common.medicalcondition.EnvironmentalHazardSavedData.HazardZone;
import com.gregtechceu.gtceu.common.particle.HazardParticleOptions;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.core.mixins.client.ClientLevelAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import it.unimi.dsi.fastutil.floats.FloatIntPair;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static net.minecraft.util.FastColor.ARGB32.*;

@OnlyIn(Dist.CLIENT)
public class EnvironmentalHazardClientHandler {

    public static final int PARTICLE_THRESHOLD = 200;
    public static final int MAX_PARTICLE_DISTANCE = 96;
    public static final int MAX_PARTICLE_DISTANCE_SQR = MAX_PARTICLE_DISTANCE * MAX_PARTICLE_DISTANCE;

    public static final float COLORING_LOW = PARTICLE_THRESHOLD;
    public static final float COLORING_HIGH = 600;

    public static final EnvironmentalHazardClientHandler INSTANCE = new EnvironmentalHazardClientHandler();

    private EnvironmentalHazardClientHandler() {}

    /**
     * Map of source position to a triple of (trigger, material).
     */
    @Getter
    private final Map<SectionPos, HazardZone> hazardZones = new ConcurrentHashMap<>();
    private final Map<SectionPos, FloatIntPair> colorCache = new ConcurrentHashMap<>();

    public void onClientTick() {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RandomSource random = level.random;
        Vec3 playerPosition = Minecraft.getInstance().player.getEyePosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (var entry : hazardZones.entrySet()) {
            SectionPos pos = entry.getKey();
            if (!level.hasChunk(pos.x(), pos.z())) {
                continue;
            }
            HazardZone zone = entry.getValue();
            if (zone.strength() < PARTICLE_THRESHOLD) {
                continue;
            }
            BlockPos source = pos.center();
            if (source.distToCenterSqr(playerPosition) > MAX_PARTICLE_DISTANCE_SQR) {
                continue;
            }

            for (int i = 0; i < 32; ++i) {
                // random is slightly over 8 (half a chunk) so that the particles cover the chunk better.
                // in my testing this didn't spill over too much.
                int randX = source.getX() - random.nextInt(9) + random.nextInt(9);
                int randY = source.getY() - random.nextInt(9) + random.nextInt(9);
                int randZ = source.getZ() - random.nextInt(9) + random.nextInt(9);
                cursor.set(randX, randY, randZ);
                if (!level.getBlockState(cursor).isCollisionShapeFullBlock(level, cursor)) {
                    level.addParticle(
                            new HazardParticleOptions(zone.condition().color, zone.strength() / 250f),
                            cursor.getX() + random.nextDouble(),
                            cursor.getY() + random.nextDouble(),
                            cursor.getZ() + random.nextDouble(),
                            0, 0, 0);
                }
            }
        }
    }

    public void updateHazardMap(Map<SectionPos, HazardZone> newZones) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        this.hazardZones.clear();
        this.hazardZones.putAll(newZones);
        // must clear tint caches when block colors change
        for (var entry : newZones.entrySet()) {
            updateSection(entry.getKey());
        }
    }

    public void updateHazardStrength(SectionPos pos, float newStrength) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        HazardZone zone = hazardZones.get(pos);
        if (zone != null) {
            float oldStrength = zone.strength();
            zone.strength(newStrength);
            // must clear tint caches when block colors change
            if (oldStrength > COLORING_LOW || newStrength > COLORING_LOW) {
                updateSection(pos);
            }
        }
    }

    public void addHazardZone(SectionPos pos, HazardZone zone) {
        if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) {
            return;
        }

        HazardZone old = this.hazardZones.put(pos, zone);
        // must clear tint caches when block colors change
        if (old != null || zone.strength() > COLORING_LOW) {
            updateSection(pos);
        }
    }

    public void removeHazardZone(SectionPos pos) {
        this.hazardZones.remove(pos);

        updateSection(pos);
    }

    private void updateSection(SectionPos pos) {
        Minecraft.getInstance().levelRenderer.setSectionDirtyWithNeighbors(pos.x(), pos.y(), pos.z());

        ((ClientLevelAccessor) Minecraft.getInstance().level).getTintCaches()
                .forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateForChunk(pos.x(), pos.z()));
    }

    public int colorZone(int color, SectionPos pos) {
        HazardZone zone = hazardZones.get(pos);
        if (zone == null) {
            return color;
        }
        var entry = colorCache.get(pos);
        if (entry != null && (entry.firstFloat() > zone.strength() + 0.5f || entry.firstFloat() < zone.strength() - 0.5f)) {
            return entry.valueInt();
        }

        color = colorize(color, zone.strength(), zone.condition().color);
        colorCache.put(pos, FloatIntPair.of(zone.strength(), color));
        return color;
    }

    /**
     * @param color     the existing color to modify
     * @param pollution the amount of pollution present
     * @param newColor  the color to interpolate with
     * @return the new color
     */
    private static int colorize(int color, float pollution, int newColor) {
        if (pollution < COLORING_LOW) return color;

        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        float ratio = (pollution - COLORING_LOW) / COLORING_HIGH;
        if (ratio > 1) ratio = 1;

        float complement = 1 - ratio;

        r = ((int) (r * complement + ratio * FastColor.ARGB32.red(newColor))) & 0xFF;
        g = ((int) (g * complement + ratio * FastColor.ARGB32.green(newColor))) & 0xFF;
        b = ((int) (b * complement + ratio * FastColor.ARGB32.blue(newColor))) & 0xFF;

        return FastColor.ARGB32.color(0xFF, r, g, b);
    }
}
