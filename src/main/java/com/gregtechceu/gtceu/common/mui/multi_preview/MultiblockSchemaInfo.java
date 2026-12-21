package com.gregtechceu.gtceu.common.mui.multi_preview;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.sync_system.data_transformers.SyncSystemCodecs;
import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.utils.codec.GTCodecUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.google.common.collect.HashBasedTable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.chars.Char2ObjectArrayMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

public class MultiblockSchemaInfo {

    // spotless:off
    public static final Codec<MultiblockSchemaInfo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MultiblockMachineDefinition.CODEC.fieldOf("definition").forGetter(MultiblockSchemaInfo::getDefinition),
            GTCodecUtils.map(Codec.INT, Codec.INT).fieldOf("userSliceRepeats").forGetter(MultiblockSchemaInfo::getUserSliceRepeats),
            Codec.INT.listOf().fieldOf("userDimensions").forGetter(MultiblockSchemaInfo::getUserDimensions),
            GTCodecUtils.map(BlockPos.CODEC, BlockInfo.CODEC).fieldOf("userGlobalBlockPreferences").forGetter(MultiblockSchemaInfo::getUserGlobalBlockPreferences),
            GTCodecUtils.map(SyncSystemCodecs.CHAR, BlockInfo.CODEC).fieldOf("blockPreferences").forGetter(MultiblockSchemaInfo::getBlockPreferences),
            Codec.BOOL.fieldOf("flipped").forGetter(MultiblockSchemaInfo::isFlipped),
            Codec.BOOL.fieldOf("ignorePreviewCount").forGetter(MultiblockSchemaInfo::isIgnorePreviewCount)
    ).apply(instance, MultiblockSchemaInfo::new));
    //spotless:on

    @Getter
    private final MultiblockMachineDefinition definition;
    @Getter
    @Setter
    private MutableSchema mapSchema;
    @Getter
    @Setter
    private Reference2IntMap<Block> blockCounts = new Reference2IntOpenHashMap<>();
    @Getter
    private final Object2ObjectMap<BlockPos, BlockInfo> userGlobalBlockPreferences;
    @Getter
    @Setter
    private boolean flipped;
    @Getter
    @Setter
    private boolean ignorePreviewCount;
    @Getter
    protected final Char2ObjectMap<BlockInfo> blockPreferences = new Char2ObjectArrayMap<>();
    @Getter
    protected final HashBasedTable<MultiPredicate, BasePredicate, IntIntPair> minMaxPreferences = HashBasedTable
            .create();

    @Getter
    private Int2IntMap userSliceRepeats;
    @Getter
    private final IntList userDimensions;
    @Getter
    private final Map<BlockPos, BlockInfo> structureBlocks = new HashMap<>();

    @Getter
    private @Nullable AbstractStructureHelper structureHelper;

    public MultiblockSchemaInfo(MultiblockMachineDefinition definition) {
        this.definition = definition;
        this.userSliceRepeats = new Int2IntArrayMap();
        this.userDimensions = new IntArrayList();
        this.userGlobalBlockPreferences = new Object2ObjectOpenHashMap<>();
    }

    public MultiblockSchemaInfo(MultiblockMachineDefinition definition, Map<Integer, Integer> userSliceRepeats,
                                List<Integer> userDimensions,
                                Map<BlockPos, BlockInfo> userGlobalBlockPreferences,
                                Map<Character, BlockInfo> blockPreferenceMap,
                                boolean flipped,
                                boolean ignorePreviewCount) {
        this.definition = definition;
        this.flipped = flipped;
        this.ignorePreviewCount = ignorePreviewCount;
        this.userSliceRepeats = new Int2IntArrayMap(userSliceRepeats);
        this.userDimensions = new IntArrayList(userDimensions);
        this.userGlobalBlockPreferences = new Object2ObjectOpenHashMap<>(userGlobalBlockPreferences);
        this.blockPreferences.putAll(blockPreferenceMap);
    }

    @ApiStatus.Internal
    public void refreshSchema(MultiblockMachineDefinition multiblockDefinition, Direction frontFacing,
                              Direction upFacing, boolean isFlipped, @Nullable Runnable onSchemaRefresh) {
        Map<BlockPos, BlockInfo> resultStructure = new HashMap<>();
        IBlockPattern pattern = multiblockDefinition.getStructurePatterns().get(DEFAULT_STRUCTURE).get();

        if (this.structureHelper == null) {
            if (pattern instanceof BlockPattern blockPattern) {
                if (this.userSliceRepeats.isEmpty()) {
                    for (int i = 0; i < blockPattern.getSlices().length; i++) {
                        this.userSliceRepeats.put(i, blockPattern.getSlices()[i].getMinRepeats());
                    }
                }
                // reinterpret slider values as slice repeats?
                this.structureHelper = AbstractStructureHelper.blockPattern(this.userSliceRepeats);

            } else if (pattern instanceof ExpandablePattern expandablePattern) {
                if (this.userDimensions.isEmpty()) {
                    expandablePattern.getBoundsConstraints().apply().stream()
                            .mapToInt(Pair::left)
                            .forEach(this.userDimensions::add);
                }
                // reinterpret slider values as bounds?
                this.structureHelper = AbstractStructureHelper.expandable(this.userDimensions);

            } else {
                // throw? log?
                return;
            }
        }

        this.structureHelper.populate(this, resultStructure, pattern, this.userGlobalBlockPreferences,
                frontFacing, upFacing, isFlipped);

        Long2ReferenceMap<BlockState> schemaMap = new Long2ReferenceOpenHashMap<>();
        this.blockCounts.clear();
        for (var entry : resultStructure.entrySet()) {
            BlockState state = entry.getValue().getBlockState();
            schemaMap.put(entry.getKey().asLong(), state);
            if (state.isAir()) continue;
            this.blockCounts.merge(state.getBlock(), 1, Integer::sum);
        }
        if (this.mapSchema == null) {
            this.mapSchema = new MutableSchema(schemaMap);
        } else {
            this.mapSchema.setBlocks(schemaMap);
        }
        this.structureBlocks.clear();
        this.structureBlocks.putAll(resultStructure);

        if (onSchemaRefresh != null) {
            onSchemaRefresh.run();
        }
    }


    private static final FriendlyByteBuf.Reader<BlockInfo> blockInfoReader = (b) -> BlockInfo
            .fromBlockState(Block.stateById(b.readVarInt()));
    private static final FriendlyByteBuf.Writer<BlockInfo> blockInfoWriter = (b, v) -> b
            .writeVarInt(Block.getId(v.getBlockState()));

    public void writeToBuffer(FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.definition.getId());

        buf.writeMap(userSliceRepeats, FriendlyByteBuf::writeVarInt, FriendlyByteBuf::writeVarInt);
        buf.writeCollection(userDimensions, FriendlyByteBuf::writeVarInt);
        buf.writeMap(userGlobalBlockPreferences, FriendlyByteBuf::writeBlockPos, blockInfoWriter);
        buf.writeMap(blockPreferences, (b, v) -> b.writeChar(v), blockInfoWriter);

        buf.writeBoolean(this.flipped);
        buf.writeBoolean(this.ignorePreviewCount);
    }

    public static MultiblockSchemaInfo fromBuffer(FriendlyByteBuf buf) {

        ResourceLocation resLoc = buf.readResourceLocation();
        MultiblockMachineDefinition machineDefinition = (MultiblockMachineDefinition) GTRegistries.MACHINES.get(resLoc);
        if (machineDefinition == null) {
            throw new IllegalStateException("Unknown machine definition %s".formatted(resLoc));
        }

        Int2IntMap sliceRepeats = buf.readMap(Int2IntArrayMap::new, FriendlyByteBuf::readVarInt, FriendlyByteBuf::readVarInt);
        IntList dimensions = buf.readCollection(IntArrayList::new, FriendlyByteBuf::readVarInt);
        Map<BlockPos, BlockInfo> globalPreferences = buf.readMap(Object2ObjectOpenHashMap::new, FriendlyByteBuf::readBlockPos, blockInfoReader);
        Char2ObjectMap<BlockInfo> blockPreferences = buf.readMap(Char2ObjectArrayMap::new, FriendlyByteBuf::readChar, blockInfoReader);

        boolean isFlipped = buf.readBoolean();
        boolean ignorePreviewCount = buf.readBoolean();


        return new MultiblockSchemaInfo(machineDefinition, sliceRepeats, dimensions,
                globalPreferences, blockPreferences, isFlipped, ignorePreviewCount);

    }
}
