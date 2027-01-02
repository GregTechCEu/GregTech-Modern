package com.gregtechceu.gtceu.common.mui.multipreview;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.StructureBlockMap;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.StructureTransform;
import com.gregtechceu.gtceu.api.multiblock.util.autobuild.AutobuildHandler;
import com.gregtechceu.gtceu.api.multiblock.util.autobuild.AutobuildHelper;
import com.gregtechceu.gtceu.api.multiblock.util.autobuild.AutobuildPlan;
import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.client.renderer.AABBHighlightRenderer;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTDimensionMarkers;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import brachy.modularui.api.GuiAxis;
import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.*;
import brachy.modularui.drawable.schema.RenderFilter;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.utils.serialization.network.ByteBufAdapters;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.*;
import brachy.modularui.widgets.dynamic.DynamicHandler;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.menu.ContextMenuButton;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.gregtechceu.gtceu.api.cover.IMuiCover.UI_TEXT_COLOR;

@Accessors(chain = true)
public class TerminalPreviewWidget extends ParentWidget<TerminalPreviewWidget> {

    private final MultiblockMachineDefinition multiblockDefinition;
    private final TerminalBehavior.ControllerInfo controller;
    private final PlayerInventoryGuiData<?> guiData;
    private final PanelSyncManager syncManager;

    // schema stuff
    private final DynamicHandler partsHandler = new DynamicHandler();
    private final DynamicHandler selectedBlockHandler = new DynamicHandler();
    private final DynamicHandler structureErrorHandler = new DynamicHandler();

    @Getter
    @Setter
    private MultiblockSchemaInfo multiblockSchemaInfo;

    @Getter
    private final MultiblockSchemaWidget schema;

    private @Nullable IPanelHandler autobuildPanelHandler = null;
    private @Nullable GenericSyncValue<@Nullable Component> autobuildErrorSyncValue = null;

    @Setter
    private @Nullable Runnable onSchemaRefresh;
    @Getter
    private boolean clearMulti = false;
    @Getter
    private boolean clearPreferences = false;

    public TerminalPreviewWidget(TerminalBehavior.ControllerInfo controller, MultiblockSchemaInfo schemaInfo,
                                 PlayerInventoryGuiData<?> guiData,
                                 PanelSyncManager syncManager, int width, int height) {
        this.multiblockDefinition = schemaInfo.getDefinition();
        this.controller = controller;
        this.syncManager = syncManager;
        this.multiblockSchemaInfo = schemaInfo;
        this.guiData = guiData;

        createAutobuildSyncHandlers();

        DynamicLinkedSyncHandler<GenericSyncValue<@Nullable Component>> linkedSyncHandler = new DynamicLinkedSyncHandler<>(
                autobuildErrorSyncValue);

        if (!GTCEu.isClientThread()) {
            this.schema = null;
            return;
        }

        refreshSchema();

        this.partsHandler.widgetProvider(() -> Flow.col()
                .name("wrapping_parts_col")
                .wrap()
                .coverChildrenWidth()
                .childPadding(1)
                .padding(4, 2)
                .heightRel(1)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .children(this.multiblockSchemaInfo.getBlockCounts().reference2IntEntrySet(), e -> {
                    ItemStack stack = new ItemStack(e.getKey(), e.getIntValue());
                    return new ItemDisplayWidget()
                            .recipeSlotRole(RecipeSlotRole.OUTPUT)
                            .item(stack)
                            .background(IDrawable.EMPTY)
                            .hoverBackground(new Rectangle().color(Color.GREY.brighterSafe(2)))
                            .size(18)
                            .tooltip(r -> r.addFromItem(stack));
                })
                .horizontalCenter());

        this.selectedBlockHandler.widgetProvider(this::createSelectedBlockList);
        this.structureErrorHandler.widgetProvider(() -> MultiPreviewWidgets.createCurrentErrorWidget(multiblockSchemaInfo));

        StructurePattern mainPattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();

        this.schema = new MultiblockSchemaWidget(schemaInfo);
        this.schema.size(width, height);
        this.schema.setOnSelectionChanged(selectedBlockHandler::notifyUpdate);

        this.schema.resetCamera((float) width / height);

        Flow topRow = Flow.row()
                .widthRel(1f)
                .marginBottom(2)
                .coverChildrenHeight()
                .child(createLeftSideButtons().leftRel(0))
                .child(createPatternConfigurationWidgets(mainPattern).horizontalCenter())
                .child(createRightSideButtons().rightRel(0));

        Flow mainRow = Flow.row()
                .name("schema_widgets")
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .coverChildren()
                .childPadding(2)
                .marginBottom(2)
                .child(new DynamicWidget<>()
                        .name("selected_block")
                        .background(GTGuiTextures.BACKGROUND)
                        .heightRel(1)
                        .coverChildrenWidth(28)
                        .clientOnlyHandler(this.selectedBlockHandler))
                .child(new ParentWidget<>()
                        .coverChildren()
                        .background(GTGuiTextures.BACKGROUND_INVERSE)
                        .padding(3)
                        .child(this.schema)
                        .child(new DynamicWidget<>()
                                .posRel(Alignment.BottomCenter)
                                .clientOnlyHandler(structureErrorHandler)))
                .child(new DynamicWidget<>()
                        .background(GTGuiTextures.BACKGROUND)
                        .coverChildrenWidth()
                        .heightRel(1f)
                        .name("parts_view")
                        .clientOnlyHandler(partsHandler));

        linkedSyncHandler.widgetProvider((psm, v) -> {
            Component value = v.getValue();
            if (value == null) return new ButtonWidget<>()
                    .coverChildren().padding(4)
                    .child(Text.lang("gui.gtceu.terminal.build_structure").asWidget()
                            .color(Color.WHITE.main)
                            .shadow(true))
                    .onMouseTapped((ctx, b) -> {
                        if (guiData.getPlayer().isCreative()) {
                            autobuild();
                        } else {
                            openAutobuildPanel();
                        }
                        return true;
                    });

            return new TextWidget<>(value.copy().withStyle(ChatFormatting.RED))
                    .padding(4);
        });

        Flow buttonRow = Flow.row()
                .widthRel(1f)
                .coverChildrenHeight()
                .child(new DynamicWidget<>()
                        .syncHandler(linkedSyncHandler)
                        .coverChildren()
                        .rightRel(0));

        this.coverChildren()
                .padding(7)
                .child(Flow.col()
                        .name("main")
                        .coverChildren()
                        .child(topRow)
                        .child(mainRow)
                        .child(buttonRow));
    }

    private Flow createPatternConfigurationWidgets(StructurePattern pattern) {
        Flow patternColumn = Flow.col()
                .coverChildren();
        Flow predicatesRow = Flow.row()
                .name("predicates")
                .height(20)
                .coverChildrenWidth();

        patternColumn.child(new PatternConstraintWidget(pattern, multiblockSchemaInfo, () -> {
            refreshSchema();
            notifyWidgetHandlers();
        }));

        createPredicateMenus(predicatesRow, pattern);

        patternColumn.child(predicatesRow);
        return patternColumn;
    }

    private Flow createLeftSideButtons() {
        return Flow.row()
                .coverChildren()
                .childPadding(1)
                .child(new ButtonWidget<>()
                        .overlay(new ItemDrawable(GTDimensionMarkers.OVERWORLD.getIcon()).asIcon())
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.display_in_world")))
                        .size(20)
                        .onMousePressed((c, b) -> {
                            if (!guiData.getLevel().dimension().equals(controller.pos().dimension())) return false;
                            showInWorldPreview();
                            return true;
                        }))
                // todo serialize these values as part of the schema nbt
                .child(new ToggleButton()
                        .overlay(GTGuiTextures.PROGRESS_MIXER[1].asIcon().size(18))
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.flip_structure")))
                        .size(20)
                        .value(new BoolValue.Dynamic(() -> multiblockSchemaInfo.isFlipped(), v -> {
                            multiblockSchemaInfo.setFlipped(!multiblockSchemaInfo.isFlipped());
                            refreshSchema();
                            notifyWidgetHandlers();
                        })))
                .child(MultiPreviewWidgets.createLayerButtonWidget(this.schema::getYLevelFilter, this.schema::setYLevelFilter,
                        multiblockSchemaInfo,
                        this::refreshSchema, this::notifyWidgetHandlers));
    }

    private Flow createRightSideButtons() {
        return Flow.row()
                .coverChildren()
                .childPadding(1)
                .child(new ToggleButton()
                        .size(20)
                        .overlay(new DrawableStack(new ItemDrawable(GTMachines.ITEM_EXPORT_BUS[0].asStack()),
                                new ItemDrawable(Items.BARRIER)).asIcon().size(18))
                        .value(new BoolValue.Dynamic(() -> this.multiblockSchemaInfo.isIgnorePreviewCount(), value -> {
                            this.multiblockSchemaInfo.setIgnorePreviewCount(value);
                            refreshSchema();
                            notifyWidgetHandlers();
                        }))
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.ignore_preview_count"))))
                .child(new ButtonWidget<>()
                        .size(20)
                        .overlay(new DrawableStack(new ItemDrawable(GTBlocks.COIL_CUPRONICKEL), new ItemDrawable(Items.BARRIER)).asIcon()
                                .size(18))
                        .onMousePressed((guiContext, button) -> {
                            clearPreferences = true;
                            ((ModularGuiContext) guiContext).getScreen().getMainPanel().closeIfOpen();
                            return true;
                        }).tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.clear_preferences"))))
                .child(new ButtonWidget<>()
                        .overlay(new DrawableStack(new ItemDrawable(GTMultiMachines.ELECTRIC_BLAST_FURNACE.asStack()),
                                new ItemDrawable(Items.BARRIER))
                                .asIcon().size(18))
                        .size(20)
                        .onMousePressed((guiContext, button) -> {
                            clearMulti = true;
                            ((ModularGuiContext) guiContext).getScreen().getMainPanel().closeIfOpen();
                            return true;
                        })
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.clear_multiblock"))));
    }

    private ButtonWidget<?> makeBlockSetterBtn(BlockInfo blockInfo) {
        return new ButtonWidget<>()
                .size(20)
                .onMousePressed((c, i) -> {
                    setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), blockInfo);
                    return true;
                })
                .tooltip(r -> r.add(blockInfo.getItemStackForm().getHoverName()))
                .overlay(new ItemDrawable(blockInfo.getItemStackForm()).asIcon().size(16));
    }

    private @Nullable ListWidget<IWidget, ?> createSelectedBlockList() {
        ItemStack selected = this.schema.getSelectionInfo().stack();
        if (selected.isEmpty()) return null;

        StructurePattern pattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();
        MultiPredicate predicate = Objects.requireNonNull(this.multiblockSchemaInfo.getStructureHelper())
                .getPredicateFromPos(pattern, this.schema.getSelectionInfo().pos(), multiblockSchemaInfo.getOrientation());

        List<BasePredicate> basePredicates = predicate.expandUniqueCandidates();

        if (basePredicates.size() == 1) {
            return new ListWidget<>()
                    .maxSizeRel(1f)
                    .heightRel(1)
                    .coverChildrenWidth()
                    .collapseDisabledChildren()
                    .childSeparator(Icon.EMPTY_2PX)
                    .padding(4)
                    .children(basePredicates.get(0).getCandidates(), v -> new ButtonWidget<>()
                            .size(20)
                            .onMousePressed((c, i) -> {
                                if (basePredicates.get(0).getCandidates().size() == 1) return true;

                                setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), v);
                                return true;
                            })
                            .tooltip(r -> r.add(v.getItemStackForm().getHoverName()))
                            .overlay(new ItemDrawable(v.getItemStackForm()).asIcon().size(16)));
        }

        return new ListWidget<>()
                .maxSizeRel(1f)
                .heightRel(1)
                .coverChildrenWidth()
                .collapseDisabledChildren()
                .childSeparator(Icon.EMPTY_2PX)
                .padding(4)
                .children(basePredicates, basePredicate -> {
                    List<BlockInfo> candidates = basePredicate.getCandidates();
                    if (candidates.isEmpty())
                        // This will cause a resizer failure as empty widgets have no size,
                        // but this should never happen due to the filtering on the basePredicates variable.
                        return new EmptyWidget();
                    if (candidates.size() > 1) {
                        return new ContextMenuButton<>(basePredicate.getTypeName())
                                .size(20)
                                .tooltip(r -> r.add(basePredicate.getTypeName()))
                                .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()).asIcon().size(16))
                                .requiresClick()
                                .openRightDown()
                                .menuList(l1 -> l1
                                        .maxSize(200)
                                        .scrollDirection(GuiAxis.X)
                                        .coverChildrenHeight()
                                        .childSeparator(Icon.EMPTY.asIcon().width(2))
                                        .background(GuiTextures.MENU_BACKGROUND)
                                        .paddingLeft(2)
                                        .children(candidates, this::makeBlockSetterBtn));
                    } else {
                        return new ButtonWidget<>()
                                .onMousePressed((c, i) -> {
                                    // No point setting the user defined block info if there is only one predicate with one candidate.
                                    if (basePredicates.size() == 1) return true;

                                    setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), candidates.get(0));
                                    return true;
                                })
                                .size(20)
                                .tooltip(r -> r.add(basePredicate.getCandidates().get(0).getItemStackForm().getHoverName()))
                                .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()).asIcon().size(16));
                    }
                });
    }

    private void createPredicateMenus(Flow predicatesRow, StructurePattern blockPattern) {
        for (var entry : blockPattern.getPredicates().char2ObjectEntrySet()) {
            MultiPredicate predicate = entry.getValue();
            char key = entry.getCharKey();
            // todo figure out sliders needed for predicate min/max depending on base predicates in the
            // main predicate
            if (predicate.isAny() || predicate.isAir()) {
                continue;
            }
            IDrawable overlay;
            if (predicate.hasNoCandidates() || (predicate.getCandidates().size() == 1 && predicate.getCandidates().get(0).size() == 1)) {
                continue;
            } else {
                overlay = new DynamicDrawable(() -> {
                    if (!multiblockSchemaInfo.getBlockPreferences().containsKey(entry.getCharKey())) {
                        return new ItemDrawable(predicate.getCandidates().get(0).get(0).getItemStackForm()).asIcon().size(16);
                    }
                    BlockInfo info = multiblockSchemaInfo.getBlockPreferences().get(entry.getCharKey());
                    return new ItemDrawable(info.getItemStackForm())
                            .asIcon()
                            .size(16);
                });
            }

            List<BasePredicate> basePredicates = predicate.expandUniqueCandidates();
            if (basePredicates.size() == 1 && basePredicates.get(0).getCandidates().size() == 1) continue;

            var menu = new ContextMenuButton<>(String.valueOf(entry.getCharKey()))
                    .overlay(overlay)
                    .size(20)
                    .requiresClick()
                    .onMouseStartHover(ctx -> schema.setHighlightPredicate(entry.getCharKey()))
                    .onMouseEndHover((ctx, i) -> {
                        if (!Objects.equals(schema.getHighlightPredicate(), entry.getCharKey())) return;
                        schema.setHighlightPredicate(null);
                    })
                    .menuList(l -> {
                        l.maxSize(80)
                                .width(22)
                                .collapseDisabledChildren()
                                .childSeparator(Icon.EMPTY_2PX);
                        if (basePredicates.size() == 1) {
                            l.children(basePredicates.get(0).getCandidates(), blockInfo -> new ButtonWidget<>()
                                    .onMouseTapped((ctx, i) -> {
                                        setPredicateDefaultBlock(key, blockInfo);
                                        return true;
                                    })
                                    .size(16)
                                    .tooltip(r -> r.add(blockInfo.getItemStackForm().getHoverName()))
                                    .overlay(new ItemDrawable(blockInfo.getItemStackForm())));
                        } else l.children(basePredicates, basePredicate -> {
                            List<BlockInfo> candidates = basePredicate.getCandidates();
                            if (candidates.isEmpty()) {
                                // This will cause a resizer failure as empty widgets have no size,
                                // but this should never happen due to the filtering on the basePredicates variable.
                                return new EmptyWidget();
                            } else if (candidates.size() > 1) {
                                return createInnerPredicateMenu(key, basePredicate, candidates);
                            } else {
                                return new ButtonWidget<>()
                                        .onMouseTapped((ctx, i) -> {
                                            setPredicateDefaultBlock(key, candidates.get(0));
                                            return true;
                                        })
                                        .size(16)
                                        .tooltip(r -> r.add(basePredicate.getCandidates().get(0).getItemStackForm().getHoverName()))
                                        .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()));
                            }
                        });
                    });

            predicatesRow.child(menu);
        }
    }

    private ContextMenuButton<?> createInnerPredicateMenu(char predicateKey, BasePredicate basePredicate,
                                                          List<BlockInfo> candidates) {
        return new ContextMenuButton<>(basePredicate.toString())
                .size(16)
                .tooltip(r -> r.add(basePredicate.getTypeName()))
                .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()))
                .requiresClick()
                .openRightDown()
                .menuList(l1 -> l1
                        .maxSize(80)
                        .coverChildrenWidth()
                        .childSeparator(Icon.EMPTY_2PX)
                        .children(candidates, blockInfo -> {
                            Component stackName = blockInfo.getItemStackForm().getHoverName();
                            return new ButtonWidget<>()
                                    .onMouseTapped((ctx, i) -> {
                                        setPredicateDefaultBlock(predicateKey, blockInfo);
                                        return true;
                                    })
                                    .size(16)
                                    .tooltip(r -> r.add(stackName))
                                    .overlay(new ItemDrawable(blockInfo.getItemStackForm()));
                        }));
    }

    private void showInWorldPreview() {
        MultiblockSchemaInfo info = getMultiblockSchemaInfo();
        StructureHelper structureHelper = info.getStructureHelper();
        if (info.getStructureBlocks().isEmpty() || structureHelper == null) return;

        BlockPos controllerPos = controller.pos().pos();
        PatternOrientation schemaOrientation = info.getOrientation();
        PatternOrientation worldOrientation;
        if (MetaMachine.getMachine(guiData.getLevel(), controllerPos) instanceof MultiblockControllerMachine worldController) {
            worldOrientation = PatternOrientation.of(worldController, info.isFlipped());
        } else {
            worldOrientation = new PatternOrientation(controller.facing(), controller.upFace(), info.isFlipped());
        }
        BlockPos schemaControllerPos = info.getMapSchema().getControllerPos();

        StructureTransform structureTransform = new StructureTransform(schemaControllerPos, schemaOrientation,
                BlockPos.ZERO, worldOrientation);
        StructureBlockMap oriented = structureHelper.reorient(info.getStructureBlocks(), structureTransform);
        Long2ReferenceMap<BlockState> blocks = new Long2ReferenceOpenHashMap<>(oriented.size());
        oriented.forEach((pos, blockInfo) -> blocks.put(pos.asLong(), blockInfo.getBlockState()));

        RenderFilter schemaFilter = schema.getSchemaRenderer().renderFilter();
        RenderFilter worldFilter = (pos, state) -> schemaFilter.shouldRender(
                structureTransform.toSource(pos), state);

        PatternPreviewRenderer.INSTANCE.showPreview(controllerPos, new MutableSchema(blocks), worldFilter,
                ConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
    }

    /// ==== Schema setup ====
    @ApiStatus.Internal
    public void refreshSchema() {
        this.multiblockSchemaInfo.refreshSchema(onSchemaRefresh);
    }

    private void notifyWidgetHandlers() {
        partsHandler.notifyUpdate();
        structureErrorHandler.notifyUpdate();
        schema.refitCamera();
        schema.getSchemaRenderer().notifyRecompile();
    }

    /// ==== User Preference UI ======
    private void setPredicateDefaultBlock(char predicate, BlockInfo blockInfo) {
        this.multiblockSchemaInfo.getBlockPreferences().put(predicate, blockInfo);
        refreshSchema();
        notifyWidgetHandlers();
    }

    private void setUserDefinedBlockInfo(BlockPos pos, BlockInfo blockInfo) {
        // todo validation testing?
        this.multiblockSchemaInfo.getUserGlobalBlockPreferences().put(pos, blockInfo);
        refreshSchema();
        notifyWidgetHandlers();
    }

    private void createAutobuildSyncHandlers() {
        AtomicReference<@Nullable AutobuildPlan> currentPlan = new AtomicReference<>(null);

        GenericSyncValue<@Nullable AutobuildPlan> autobuildResultSyncValue = GenericSyncValue
                .builder(AutobuildPlan.class)
                .nullable()
                .copyImmutable()
                .getter(currentPlan::get)
                .serializer((b, v) -> v.writeToBuffer(b))
                .deserializer(AutobuildPlan::fromBuffer)
                .build();

        this.autobuildErrorSyncValue = GenericSyncValue.builder(Component.class)
                .nullable()
                .adapter(ByteBufAdapters.COMPONENT)
                .getter(() -> {
                    if (guiData.getPlayer() instanceof ServerPlayer sPlayer) {
                        return AutobuildHelper.checkCanAutobuild(sPlayer, controller);
                    }
                    return null;
                })
                .build();

        syncManager.syncValue("autobuildPlan", autobuildResultSyncValue);
        syncManager.syncValue("errorComponent", autobuildErrorSyncValue);

        var linkedSyncHandler = new DynamicLinkedSyncHandler<>(autobuildResultSyncValue)
                .widgetProvider((psm, r) -> {
                    if (r.getValue() == null) {
                        return new ParentWidget<>();
                    }
                    return createAutobuildPanelContent(r.getValue());
                });

        this.autobuildPanelHandler = syncManager.syncedPanel("autobuildPanel", true, (psm, h) -> new ModularPanel<>("autobuildPanel")
                .coverChildren()
                .closeOnOutOfBoundsClick(true)
                .child(new DynamicWidget<>()
                        .coverChildren()
                        .syncHandler(linkedSyncHandler)));

        syncManager.registerServerSyncedAction("autobuild", buf -> {
            boolean execute = buf.readBoolean();

            MultiblockSchemaInfo info = MultiblockSchemaInfo.fromBuffer(buf);
            if (!(guiData.getPlayer() instanceof ServerPlayer serverPlayer)) return;

            if (AutobuildHelper.checkCanAutobuild(serverPlayer, controller) != null) {
                return;
            }

            if (execute && !AutobuildHelper.isInAutobuildRange(serverPlayer, controller)) {
                serverPlayer.displayClientMessage(Component.translatable("gui.gtceu.terminal.out_of_range"), true);
                return;
            }

            if (!(MetaMachine.getMachine(guiData.getLevel(),
                    controller.pos().pos()) instanceof MultiblockControllerMachine multiController)) {
                return;
            }

            var plan = AutobuildHelper.createBuildPlan(serverPlayer, guiData.getUsedItemStack(), info,
                    multiController);

            if (!execute) {
                currentPlan.set(plan);
            } else {
                AutobuildHandler.get((ServerLevel) multiController.getLevel()).beginAutobuild(plan);
            }
        });
    }

    private ParentWidget<?> createAutobuildPanelContent(AutobuildPlan buildData) {
        ItemStack controllerItem = controller.definition().asStack();

        Flow col = Flow.col()
                .coverChildrenHeight()
                .width(250)
                .padding(5)
                .childPadding(2)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER);

        col.child(Text.lang("gui.gtceu.terminal_autobuild.build_preview", controllerItem.getHoverName())
                .asWidget()
                .marginBottom(1));

        col.child(Text.str(controller.pos().pos().toShortString()).asWidget().marginBottom(2));

        col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                .height(1).widthRel(0.9f).leftRel(0.5f));

        if (!buildData.shouldSucceed()) {
            col.child(Text.lang("gui.gtceu.terminal_autobuild.cannot_build").withStyle(ChatFormatting.DARK_RED)
                    .asWidget().margin(0, 2));

            col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                    .height(1).widthRel(0.9f).leftRel(0.5f));
        }

        if (!buildData.obstructedPositions().isEmpty()) {
            col.child(Flow.row()
                    .margin(0, 2)
                    .coverChildren().childPadding(4)
                    .child(Text.lang("gui.gtceu.terminal_autobuild.obstructed").withStyle(ChatFormatting.DARK_RED)
                            .asWidget())
                    .child(new ButtonWidget<>()
                            .size(18)
                            .overlay(GuiTextures.VISIBLE)
                            .tooltip(r -> r.addLine(Text.lang("gui.gtceu.terminal_autobuild.show_obstructed")))
                            .onMousePressed((ctx, i) -> {
                                for (long pos : buildData.obstructedPositions()) {
                                    AABBHighlightRenderer.INSTANCE.addHighlight(AABBHighlightRenderer.builder()
                                            .aabb(BlockPos.of(pos))
                                            .colorARGB(255, 180, 0, 0)
                                            .thickness(0.025)
                                            .durationMillis(10000)
                                            .phaseMillis(750)
                                            .build());
                                }
                                ClientCallWrapper.closePanels(((ModularGuiContext) ctx));
                                return true;
                            })));

            col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                    .height(1).widthRel(0.9f).leftRel(0.5f));
        }

        if (!buildData.missingItems().isEmpty()) {
            col.child(Text.lang("gui.gtceu.terminal_autobuild.missing_blocks").withStyle(ChatFormatting.DARK_RED, ChatFormatting.UNDERLINE)
                    .asWidget().marginTop(2).marginBottom(1));

            col.child(Flow.row()
                    .coverChildrenHeight()
                    .wrap()
                    .widthRel(1)
                    .childPadding(2)
                    .marginBottom(2)
                    .children(buildData.missingItems(), i -> new ItemDisplayWidget().item(i)
                            .tooltip(r -> r.addFromItem(i))));

            col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                    .height(1).widthRel(0.9f).leftRel(0.5f));
        }

        if (!buildData.alreadyPlaced().isEmpty()) {
            col.child(Text.lang("gui.gtceu.terminal_autobuild.already_placed").withStyle(ChatFormatting.UNDERLINE)
                    .asWidget().marginTop(2).marginBottom(1));

            var alreadyPlacedMerged = buildData.alreadyPlaced().values().stream()
                    .map(v -> v.getBlock().asItem())
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.summingInt($ -> 1)))
                    .entrySet().stream()
                    .map(v -> new ItemStack(v.getKey(), v.getValue()))
                    .toList();

            col.child(Flow.row()
                    .coverChildrenHeight()
                    .wrap()
                    .widthRel(1)
                    .childPadding(2)
                    .marginBottom(2)
                    .children(alreadyPlacedMerged,
                            i -> new ItemDisplayWidget().item(i)
                                    .tooltip(t -> t.addFromItem(i))));

            col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                    .height(1).widthRel(0.9f).leftRel(0.5f));
        }

        if (!buildData.toUseFromInventory().isEmpty()) {
            col.child(Text.lang("gui.gtceu.terminal_autobuild.in_inventory").withStyle(ChatFormatting.UNDERLINE)
                    .asWidget().marginTop(2).marginBottom(1));

            col.child(Flow.row()
                    .coverChildrenHeight()
                    .wrap()
                    .widthRel(1)
                    .childPadding(2)
                    .marginBottom(2)
                    .children(buildData.toUseFromInventory(), i -> new ItemDisplayWidget().item(i)
                            .tooltip(r -> r.addFromItem(i))));

            col.child(new Rectangle().color(UI_TEXT_COLOR).asWidget()
                    .height(1).widthRel(0.9f).leftRel(0.5f));
        }

        col.child(Text.lang("gui.gtceu.terminal_autobuild.in_ae2").withStyle(ChatFormatting.UNDERLINE).asWidget().marginTop(2));

        if (buildData.ae2LinkError() != null) {
            col.child(new TextWidget<>(buildData.ae2LinkError().copy().withStyle(ChatFormatting.DARK_GRAY))
                    .marginTop(2)
                    .marginBottom(2));
        } else if (!buildData.toUseFromAE2().isEmpty()) {
            col.child(Flow.row()
                    .coverChildrenHeight()
                    .wrap()
                    .widthRel(1)
                    .childPadding(2)
                    .children(buildData.toUseFromAE2(), i -> new ItemDisplayWidget().item(i)
                            .tooltip(t -> t.addFromItem(i))));
        }

        col.child(Flow.row().widthRel(1f)
                .coverChildrenHeight()
                .child(new ButtonWidget<>()
                        .padding(4)
                        .coverChildren()
                        .child(Text.lang("gui.cancel").asWidget().color(Color.WHITE.main).shadow(true))
                        .left(2)
                        .onMousePressed((ctx, b) -> {
                            Objects.requireNonNull(autobuildPanelHandler).closePanel();
                            return true;
                        }))
                .childIf(!(buildData.toUseFromInventory().isEmpty() && buildData.toUseFromAE2().isEmpty()),
                        () -> new ButtonWidget<>()
                                .padding(4)
                                .coverChildren()
                                .child(Text.lang("gui.gtceu.terminal.build_" + (buildData.shouldSucceed() ? "structure" : "anyway"))
                                        .asWidget().color(Color.WHITE.main).shadow(true))
                                .right(2)
                                .onMousePressed((ctx, b) -> {
                                    autobuild();
                                    return true;
                                })

                ));

        return col;
    }

    private void openAutobuildPanel() {
        syncManager.callSyncedAction("autobuild", buf -> {
            buf.writeBoolean(false);
            multiblockSchemaInfo.writeToBuffer(buf);
        });
        if (autobuildPanelHandler != null) {
            autobuildPanelHandler.openPanel();
        }
    }

    private void autobuild() {
        syncManager.callSyncedAction("autobuild", buf -> {
            buf.writeBoolean(true);
            multiblockSchemaInfo.writeToBuffer(buf);
        });
        ClientCallWrapper.closePanels(getContext());
    }

    private static class ClientCallWrapper {

        public static void closePanels(ModularGuiContext context) {
            var panelManager = context.getScreen().getPanelManager();
            Minecraft.getInstance().tell(panelManager::closePanelsAndScreen);
        }
    }
}
