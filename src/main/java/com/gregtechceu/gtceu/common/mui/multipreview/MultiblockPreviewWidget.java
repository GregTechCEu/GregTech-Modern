package com.gregtechceu.gtceu.common.mui.multipreview;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.*;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.BoolValue;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.*;
import brachy.modularui.widgets.dynamic.DynamicHandler;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.menu.ContextMenuButton;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Accessors(chain = true)
public class MultiblockPreviewWidget extends ParentWidget<MultiblockPreviewWidget> {

    public static final int MAX_WIDTH = 300;
    public static final int MAX_HEIGHT = 210;

    private final MultiblockMachineDefinition multiblockDefinition;

    // schema stuff
    private final DynamicHandler partsHandler = new DynamicHandler();
    private final DynamicHandler selectedBlockHandler = new DynamicHandler();
    private final DynamicHandler structureErrorHandler = new DynamicHandler();

    @Getter
    private final MultiblockSchemaInfo multiblockSchemaInfo;

    @Getter
    private final MultiblockSchemaWidget schema;

    private final Direction frontFacing;
    private final Direction upFacing;

    public MultiblockPreviewWidget(MultiblockMachineDefinition definition, @Nullable MultiblockSchemaInfo schemaInfo) {
        this.multiblockDefinition = definition;
        this.frontFacing = definition.getRotationState().defaultDirection;
        this.upFacing = definition.getRotationState() == RotationState.Y_AXIS ? Direction.NORTH : Direction.UP;
        this.multiblockSchemaInfo = schemaInfo == null ? new MultiblockSchemaInfo(definition) : schemaInfo;
        refreshSchema();

        if (!GTCEu.isClientThread()) {
            this.schema = null;
            return;
        }

        this.partsHandler.widgetProvider(() -> new ListWidget<>()
                .maxSizeRel(1f)
                .heightRel(1)
                .padding(3)
                .width(25)
                .childSeparator(Icon.EMPTY_2PX)
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .children(this.multiblockSchemaInfo.getBlockCounts().reference2IntEntrySet(), e -> {
                    ItemStack stack = new ItemStack(e.getKey(), e.getIntValue());
                    return RecipeViewerSlotWidget.create(ItemStack.class)
                            .recipeSlotRole(RecipeSlotRole.OUTPUT)
                            .value(stack)
                            .background(IDrawable.EMPTY)
                            .size(18)
                            .tooltip(r -> r.addFromItem(stack));
                }));

        this.selectedBlockHandler.widgetProvider(this::createSelectedBlockList);
        this.structureErrorHandler.widgetProvider(() -> MultiPreviewWidgets.createCurrentErrorWidget(multiblockSchemaInfo));

        StructurePattern mainPattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();

        this.schema = new MultiblockSchemaWidget(multiblockSchemaInfo, frontFacing, upFacing);
        schema.width(150).heightRel(1);
        this.schema.setOnSelectionChanged(selectedBlockHandler::notifyUpdate);

        schema.getSchemaRenderer().camera().setPosAndLookAt(0, 0, 0, this.multiblockSchemaInfo.getMapSchema().getCenter());

        this.coverChildrenWidth()
                .height(200)
                .padding(4)
                .child(Flow.col()
                        .name("main")
                        .coverChildrenWidth()
                        .child(Text.of(definition.getBlock().getName()).asWidget().marginBottom(2))
                        .child(Flow.row()
                                .widthRel(1f)
                                .marginBottom(2)
                                .coverChildrenHeight()
                                .child(createLeftSideButtons().leftRel(0))
                                .child(createPatternConfigurationWidgets(mainPattern).horizontalCenter()))
                        .child(Flow.row()
                                .name("schema_widgets")
                                .crossAxisAlignment(Alignment.CrossAxis.START)
                                .coverChildrenWidth()
                                .childPadding(2)
                                .expanded()
                                .child(new DynamicWidget<>()
                                        .name("selected_block")
                                        .background(GTGuiTextures.BACKGROUND)
                                        .heightRel(1)
                                        .width(25)
                                        .clientOnlyHandler(this.selectedBlockHandler))
                                .child(new ParentWidget<>()
                                        .heightRel(1)
                                        .coverChildrenWidth()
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
                                        .clientOnlyHandler(partsHandler))));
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
                .child(new ToggleButton()
                        .overlay(GTGuiTextures.PROGRESS_MIXER[1].asIcon().size(18))
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.flip_structure")))
                        .size(20)
                        .value(new BoolValue.Dynamic(multiblockSchemaInfo::isFlipped, v -> {
                            multiblockSchemaInfo.setFlipped(!multiblockSchemaInfo.isFlipped());
                            refreshSchema();
                            notifyWidgetHandlers();
                        })))
                .child(MultiPreviewWidgets.createLayerButtonWidget(schema::getYLevelFilter, schema::setYLevelFilter, multiblockSchemaInfo,
                        this::refreshSchema, this::notifyWidgetHandlers));
    }

    private @Nullable ListWidget<IWidget, ?> createSelectedBlockList() {
        ItemStack selected = this.schema.getSelectionInfo().stack();
        if (selected.isEmpty()) return null;

        StructurePattern pattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();
        MultiPredicate predicate = Objects.requireNonNull(this.multiblockSchemaInfo.getStructureHelper())
                .getPredicateFromPos(pattern, this.schema.getSelectionInfo().pos(), frontFacing, upFacing,
                        multiblockSchemaInfo.isFlipped());

        List<BasePredicate> basePredicates = predicate.expandUniqueCandidates();

        if (basePredicates.size() == 1) {
            return new ListWidget<>()
                    .maxSizeRel(1f)
                    .heightRel(1)
                    .coverChildrenWidth()
                    .collapseDisabledChildren()
                    .childSeparator(Icon.EMPTY_2PX)
                    .padding(4)
                    .children(basePredicates.getFirst().getCandidates(), v -> new ButtonWidget<>()
                            .size(20)
                            .onMousePressed((c, i) -> {
                                if (basePredicates.getFirst().getCandidates().size() == 1) return true;

                                setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), v);
                                return true;
                            })
                            .tooltip(r -> r.add(v.getItemStackForm().getHoverName()))
                            .overlay(new ItemDrawable(v.getItemStackForm()).asIcon().size(16)));
        }

        return new ListWidget<>()
                .maxSizeRel(1f)
                .heightRel(1)
                .width(25)
                .collapseDisabledChildren()
                .childSeparator(Icon.EMPTY_2PX)
                .padding(3)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .children(basePredicates, basePredicate -> {
                    List<BlockInfo> candidates = basePredicate.getCandidates();
                    if (candidates.isEmpty())
                        // This will cause a resizer failure as empty widgets have no size,
                        // but this should never happen due to the filtering on the basePredicates variable.
                        return new EmptyWidget();
                    if (candidates.size() > 1) {
                        return new ContextMenuButton<>(basePredicate.getTypeName())
                                .size(16)
                                .tooltip(r -> r.add(basePredicate.getTypeName()))
                                .overlay(new ItemDrawable(candidates.getFirst().getItemStackForm()))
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
                                                        setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), blockInfo);
                                                        return true;
                                                    })
                                                    .size(16)
                                                    .tooltip(r -> r.add(stackName))
                                                    .overlay(new ItemDrawable(blockInfo.getItemStackForm()));
                                        }));
                    } else {
                        return new ButtonWidget<>()
                                .onMouseTapped((ctx, i) -> {
                                    // No point setting the user defined block info if there is only one predicate with one candidate.
                                    if (basePredicates.size() == 1) return true;

                                    setUserDefinedBlockInfo(this.schema.getSelectionInfo().pos(), candidates.getFirst());
                                    return true;
                                })
                                .size(16)
                                .tooltip(r -> r.add(basePredicate.getCandidates().getFirst().getItemStackForm().getHoverName()))
                                .overlay(new ItemDrawable(candidates.getFirst().getItemStackForm()));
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
            if (predicate.hasNoCandidates() ||
                    (predicate.getCandidates().size() == 1 && predicate.getCandidates().getFirst().size() == 1)) {
                continue;
            } else {
                overlay = new DynamicDrawable(() -> {
                    if (!multiblockSchemaInfo.getBlockPreferences().containsKey(entry.getCharKey())) {
                        return new ItemDrawable(predicate.getCandidates().getFirst().getFirst().getItemStackForm()).asIcon().size(16);
                    }
                    BlockInfo info = multiblockSchemaInfo.getBlockPreferences().get(entry.getCharKey());
                    return new ItemDrawable(info.getItemStackForm())
                            .asIcon()
                            .size(16);
                });
                // overlay = Text.str(String.valueOf(entry.getCharKey())).asIcon().size(8).center();
            }

            List<BasePredicate> basePredicates = predicate.expandUniqueCandidates();
            if (basePredicates.size() == 1 && basePredicates.getFirst().getCandidates().size() == 1) continue;

            var menu = new ContextMenuButton<>(String.valueOf(entry.getCharKey()))
                    .overlay(overlay)
                    .size(20)
                    .requiresClick()
                    .onMouseStartHover(ctx -> schema.setHighlightPredicate(entry.getCharKey()))
                    .onMouseEndHover((ctx, i) -> {
                        if (!Objects.equals(schema.getHighlightPredicate(), entry.getCharKey())) return;
                        schema.setHighlightPredicate(null);
                    })
                    .menuList(l -> l
                            .maxSize(80)
                            .width(22)
                            .collapseDisabledChildren()
                            .childSeparator(Icon.EMPTY_2PX)
                            .children(basePredicates, basePredicate -> {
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
                                                setPredicateDefaultBlock(key, candidates.getFirst());
                                                return true;
                                            })
                                            .size(16)
                                            .tooltip(r -> r.add(basePredicate.getCandidates().getFirst().getItemStackForm().getHoverName()))
                                            .overlay(new ItemDrawable(candidates.getFirst().getItemStackForm()));
                                }
                            }));

            predicatesRow.child(menu);
        }
    }

    private ContextMenuButton<?> createInnerPredicateMenu(char predicateKey, BasePredicate basePredicate,
                                                          List<BlockInfo> candidates) {
        return new ContextMenuButton<>(basePredicate.toString())
                .size(16)
                .tooltip(r -> r.add(basePredicate.getTypeName()))
                .overlay(new ItemDrawable(
                        candidates.getFirst().getItemStackForm()))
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

    /// ==== Schema setup ====
    @ApiStatus.Internal
    public void refreshSchema() {
        this.multiblockSchemaInfo.refreshSchema(multiblockDefinition, frontFacing, upFacing, multiblockSchemaInfo.isFlipped(), null);
    }

    private void notifyWidgetHandlers() {
        partsHandler.notifyUpdate();
        structureErrorHandler.notifyUpdate();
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
}
