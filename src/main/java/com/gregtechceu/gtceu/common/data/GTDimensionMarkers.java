package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.data.DimensionMarker;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.tterrag.registrate.util.entry.BlockEntry;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

import java.util.Map;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
public class GTDimensionMarkers {

    static {
        REGISTRATE.resetCreativeModeTab();
    }

    private static final DeferredRegister<DimensionMarker> BASE_MC_DIMENSION_MARKERS = DeferredRegister
            .create(GTRegistries.Keys.DIMENSION_MARKER, "minecraft");

    private static final Map<ResourceKey<Level>, BlockEntry<Block>> MARKER_BLOCKS = new Reference2ObjectOpenHashMap<>();

    public static final BlockEntry<Block> OVERWORLD_MARKER = createMarkerBlock(Level.OVERWORLD);
    public static final BlockEntry<Block> NETHER_MARKER = createMarkerBlock(Level.NETHER);
    public static final BlockEntry<Block> END_MARKER = createMarkerBlock(Level.END);

    public static final Holder<DimensionMarker> OVERWORLD = createVanillaDimensionMarker(Level.OVERWORLD, 0);
    public static final Holder<DimensionMarker> NETHER = createVanillaDimensionMarker(Level.NETHER, 0);
    public static final Holder<DimensionMarker> END = createVanillaDimensionMarker(Level.END, 0);

    private static Holder<DimensionMarker> createVanillaDimensionMarker(ResourceKey<Level> dimension, int tier) {
        String name = dimension.location().getPath();
        BlockEntry<Block> markerBlock = MARKER_BLOCKS.get(dimension);
        return BASE_MC_DIMENSION_MARKERS.register(name, () -> new DimensionMarker(tier, markerBlock, null));
    }

    private static BlockEntry<Block> createMarkerBlock(ResourceKey<Level> dimension) {
        String name = dimension.location().getPath();
        BlockEntry<Block> entry = REGISTRATE.block("%s_marker".formatted(name), Block::new)
                .lang(FormattingUtil.toEnglishName(name))
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(), prov.models().cube(ctx.getName(),
                        prov.modLoc("block/dim_markers/%s/down".formatted(name)),
                        prov.modLoc("block/dim_markers/%s/up".formatted(name)),
                        prov.modLoc("block/dim_markers/%s/north".formatted(name)),
                        prov.modLoc("block/dim_markers/%s/south".formatted(name)),
                        prov.modLoc("block/dim_markers/%s/east".formatted(name)),
                        prov.modLoc("block/dim_markers/%s/west".formatted(name)))
                        .texture("particle", "#north")
                        .guiLight(BlockModel.GuiLight.FRONT)))
                .simpleItem()
                .register();
        MARKER_BLOCKS.put(dimension, entry);
        return entry;
    }

    public static void init(IEventBus modBus) {
        BASE_MC_DIMENSION_MARKERS.register(modBus);
    }
}
