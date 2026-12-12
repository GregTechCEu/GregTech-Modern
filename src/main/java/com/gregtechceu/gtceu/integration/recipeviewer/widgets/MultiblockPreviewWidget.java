package com.gregtechceu.gtceu.integration.recipeviewer.widgets;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.mui.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTDimensionMarkers;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.config.ConfigHolder;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IGuiAction;
import brachy.modularui.drawable.*;
import brachy.modularui.drawable.schema.BlockHighlight;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.IntValue;
import brachy.modularui.value.StringValue;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.*;
import brachy.modularui.widgets.dynamic.DynamicHandler;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.menu.ContextMenuButton;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Accessors(chain = true)
public class MultiblockPreviewWidget extends ParentWidget<MultiblockPreviewWidget> {

    private final MultiblockMachineDefinition multiblockDefinition;

    // schema stuff
    private final DynamicHandler partsHandler = new DynamicHandler();
    private final DynamicHandler selectedBlockHandler = new DynamicHandler();
    private final DynamicHandler structureErrorHandler = new DynamicHandler();

    @Getter
    @Setter
    private MultiblockSchemaInfo multiblockSchemaInfo;

    @Getter
    private final SchemaRenderer renderer;
    @Getter
    private final SchemaWidget schema;

    @Getter
    @Setter
    private boolean isFlipped = false;
    @Setter
    private Direction frontFacing;
    @Setter
    private Direction upFacing;
    @Setter
    private @Nullable BlockPos controllerPos;
    private SelectionInfo selectionInfo = SelectionInfo.empty();

    private int yLevel = Integer.MAX_VALUE;

    private @Nullable MultiPredicate hoveredMultiPredicate = null;

    @Setter
    private @Nullable Runnable onSchemaRefresh;
    @Getter
    private boolean clearMulti = false;
    @Getter
    private boolean clearPreferences = false;

    public MultiblockPreviewWidget(MultiblockMachineDefinition definition, MultiblockSchemaInfo schemaInfo, int width,
                                   int height, boolean terminal) {
        this.multiblockDefinition = definition;
        this.frontFacing = definition.getRotationState().defaultDirection;
        this.upFacing = switch (definition.getRotationState()) {
            case Y_AXIS -> Direction.NORTH;
            case ALL, NON_Y_AXIS, NONE -> Direction.UP;
        };
        this.multiblockSchemaInfo = schemaInfo == null ? new MultiblockSchemaInfo(definition) : schemaInfo;
        refreshSchema();

        if (!GTCEu.isClientThread()) {
            this.renderer = null;
            this.schema = null;
            return;
        }

        this.renderer = new SchemaRenderer(this.multiblockSchemaInfo.getMapSchema())
                .highlightRenderer(new BlockHighlight(Color.withAlpha(Color.GREEN.brighter(1), 0.9f), 1 / 32f))
                .renderAdditional(this::highlightHoveredKey);
        this.renderer.updateRenderFilter((pos, state) -> {
            if (yLevel == Integer.MAX_VALUE) {
                return true;
            }
            return pos.getY() <= yLevel;
        });

        IGuiAction.MouseReleased setBlockOnClick = (ctx, m) -> {
            if (m == InputConstants.MOUSE_BUTTON_LEFT) {
                BlockHitResult rayTrace = renderer.lastRayTrace();
                if (rayTrace != null && rayTrace.getType() == HitResult.Type.BLOCK) {
                    BlockState state = this.multiblockSchemaInfo.getMapSchema().getLevel()
                            .getBlockState(rayTrace.getBlockPos());
                    this.selectionInfo = SelectionInfo.of(rayTrace, state);
                    this.selectedBlockHandler.notifyUpdate();
                    return true;
                }
            }
            return false;
        };

        this.partsHandler.widgetProvider(() -> Flow.col()
                .name("wrapping_parts_col")
                // NOTE wrapped flows require a fixed size in their axis, relative/coverChildren does not work
                .wrap()
                .coverChildrenWidth()
                .childPadding(1)
                .margin(3)
                .height(height)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .children(this.multiblockSchemaInfo.getBlockCounts().reference2IntEntrySet(), e -> {
                    ItemStack stack = new ItemStack(e.getKey(), e.getIntValue());
                    return RecipeViewerSlotWidget.create(ItemStack.class)
                            .recipeSlotRole(RecipeSlotRole.OUTPUT)
                            .value(stack)
                            .background(IDrawable.EMPTY)
                            .size(18)
                            .tooltip(r -> r.addFromItem(stack));
                })
                .horizontalCenter());

        this.selectedBlockHandler.widgetProvider(() -> {
            ItemStack selected = this.selectionInfo.stack();
            if (selected.isEmpty()) return null;

            IBlockPattern pattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();
            if (pattern instanceof BlockPattern blockPattern) {
                @SuppressWarnings("DataFlowIssue") // realistically it can't be null here
                MultiPredicate predicate = this.multiblockSchemaInfo.getStructureHelper().getPredicateFromPos(
                        blockPattern, this.selectionInfo.pos(), frontFacing, upFacing, isFlipped);

                return createSelectedBlockMenu(predicate);
            } else if (pattern instanceof ExpandablePattern expandablePattern) {
                @SuppressWarnings("DataFlowIssue") // realistically it can't be null here
                MultiPredicate predicate = this.multiblockSchemaInfo.getStructureHelper().getPredicateFromPos(
                        expandablePattern, this.selectionInfo.pos(), frontFacing, upFacing, isFlipped);

                return createSelectedBlockMenu(predicate);
            }
            return null;
        });

        this.structureErrorHandler.widgetProvider(() -> {
            var schema = this.multiblockSchemaInfo.getMapSchema();
            var controllerPos = schema.getControllerPos();
            if (schema.getLevel().getBlockEntity(controllerPos) instanceof MultiblockControllerMachine controller) {
                if (controller.isFormed()) {
                    return new EmptyWidget();
                }
                return new Icon(GTGuiTextures.INFO).asWidget()
                        .tooltip(r -> {
                            var patternState = controller
                                    .getPatternState(MultiblockControllerMachine.DEFAULT_STRUCTURE);
                            if (!patternState.hasErrors()) return;
                            Flow col = Flow.col();
                            for (var error : patternState.getErrors()) {
                                error.getPatternErrorUIModifier().apply(col);
                            }
                            col.getChildren().forEach(child -> {
                                if (child instanceof IDrawable drawableChild) r.addDrawableLine(drawableChild);
                                else if (child instanceof TextWidget<?> textWidget) r.addLine(textWidget.getKey());
                            });
                            // r.addLine(Component.literal("Structure is unformed"));
                        });
            }
            return new EmptyWidget();
        });

        List<Map.Entry<String, IBlockPattern>> patterns = multiblockDefinition.getStructurePatterns()
                .entrySet().stream().map(e -> Map.entry(e.getKey(), e.getValue().get())).toList();

        renderer.camera().setPosAndLookAt(0, 0, 0,
                this.multiblockSchemaInfo.getMapSchema().getCenter());
        PredicateContext context = new PredicateContext(null);
        this.schema = renderer.asWidget()
                .listenGuiAction(setBlockOnClick)
                .tooltipDynamic(text -> {
                    BlockHitResult hit = renderer.lastRayTrace();
                    if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
                        BlockState state = this.getMultiblockSchemaInfo().getMapSchema().getLevel()
                                .getBlockState(hit.getBlockPos());
                        ItemStack pickedItem = state.getCloneItemStack(hit,
                                this.getMultiblockSchemaInfo().getMapSchema().getLevel(), hit.getBlockPos(),
                                this.getContext().getMC().player);
                        text.addFromItem(pickedItem);
                        IBlockPattern value = patterns.get(0).getValue();
                        context.updateLevel(this.multiblockSchemaInfo.getMapSchema().getLevel());
                        context.updatePos(hit.getBlockPos());
                        MultiPredicate root = Objects.requireNonNull(this.multiblockSchemaInfo.getStructureHelper())
                                .getPredicateFromPos(value, hit.getBlockPos(), frontFacing, upFacing, isFlipped);
                        root.resetLogic();
                        BasePredicate predicate = root.getPredicateAtPos(context).match();
                        if (predicate != null) {
                            predicate.getRecipeViewerTooltips(root).forEach(t -> text.add(t).newLine());
                        }
                    }
                }).tooltipAutoUpdate(true)
                .size(width, height);

        this.coverChildren()
                .padding(7)
                .childIf(terminal, () -> new ButtonWidget<>()
                        .overlay(new ItemDrawable(GTDimensionMarkers.OVERWORLD.getIcon()).asIcon())
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.display_in_world")))
                        .rightRel(1.0f)
                        .size(20)
                        .onMousePressed((c, b) -> {
                            if (controllerPos != null && !this.getMultiblockSchemaInfo().getStructureBlocks().isEmpty()) {
                                BlockPos origin = controllerPos.offset(
                                        this.getMultiblockSchemaInfo().getMapSchema().getControllerPos().multiply(-1));
                                PatternPreviewRenderer.INSTANCE.showPreview(origin,
                                        this.getMultiblockSchemaInfo().getMapSchema(),
                                        this.renderer.renderFilter(),
                                        ConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
                            }
                            return true;
                        }))
                // todo serialize these values as part of the schema nbt
                .child(new ToggleButton()
                        .overlay(GTGuiTextures.PROGRESS_MIXER[1].asIcon().size(18))
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.flip_structure")))
                        .left(28)
                        .size(20)
                        .value(new BoolValue.Dynamic(() -> isFlipped, v -> {
                            setFlipped(!isFlipped);
                            refreshSchema();
                            notifyWidgetHandlers();
                        })))
                .child(new ButtonWidget<>()
                        .overlay(new DynamicDrawable(() -> Text.dynamic(
                                () -> Component.literal(yLevel == Integer.MAX_VALUE ? "A" : String.valueOf(yLevel)))
                                .asIcon()))
                        .tooltip(r -> r.addLine(Text.lang("gui.gtceu.multi_preview.layer_selection")))
                        .left(49)
                        .size(20)
                        .onMousePressed((c, b) -> {
                            var bounds = multiblockSchemaInfo.getMapSchema().getBounds();
                            int min = bounds.getFirst().getY();
                            int max = bounds.getSecond().getY();

                            if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                                if (yLevel == Integer.MAX_VALUE) yLevel = min - 1;
                                yLevel += 1;
                            } else if (b == InputConstants.MOUSE_BUTTON_RIGHT) {
                                if (yLevel == Integer.MAX_VALUE) yLevel = max;
                                yLevel -= 1;
                            } else if (b == InputConstants.MOUSE_BUTTON_MIDDLE) {
                                yLevel = Integer.MAX_VALUE;
                            }
                            if (yLevel >= max) {
                                yLevel = Integer.MAX_VALUE;
                            }
                            if (yLevel < min) {
                                yLevel = Integer.MAX_VALUE;
                            }
                            refreshSchema();
                            Reference2IntMap<Block> newBlockCounts = new Reference2IntOpenHashMap<>();
                            for (var entry : this.multiblockSchemaInfo.getStructureBlocks().entrySet()) {
                                if (entry.getKey().getY() <= yLevel) {
                                    newBlockCounts.merge(entry.getValue().getBlockState().getBlock(), 1, Integer::sum);
                                }
                            }
                            this.multiblockSchemaInfo.setBlockCounts(newBlockCounts);
                            notifyWidgetHandlers();
                            return true;
                        }))
                .child(Flow.col()
                        .name("main")
                        .coverChildren()
                        .child(new ListWidget<>()
                                .name("structure_patterns")
                                .widthRel(1f)
                                .coverChildrenHeight()
                                .children(patterns, e -> {
                                    Flow patternColumn = Flow.col()
                                            .coverChildren();
                                    Flow predicatesRow = Flow.row()
                                            .name("predicates")
                                            .height(20)
                                            .coverChildrenWidth();

                                    if (e.getValue() instanceof BlockPattern blockPattern) {
                                        createSliceSliders(patternColumn, blockPattern);
                                        createPredicateMenus(predicatesRow, blockPattern);
                                    } else if (e.getValue() instanceof ExpandablePattern expandablePattern) {
                                        createConstraintSliders(patternColumn, expandablePattern);
                                        createPredicateMenus(predicatesRow, expandablePattern);
                                    }

                                    patternColumn.child(predicatesRow);
                                    return patternColumn;
                                }))
                        .child(Flow.row()
                                .name("schema_widgets")
                                .crossAxisAlignment(Alignment.CrossAxis.START)
                                .coverChildren()
                                .childPadding(2)
                                .child(new DynamicWidget<>()
                                        .name("selected_block")
                                        .coverChildren(20)
                                        .clientOnlyHandler(this.selectedBlockHandler))
                                .child(new ParentWidget<>()
                                        .coverChildren()
                                        .background(GTGuiTextures.BACKGROUND_INVERSE)
                                        .padding(3)
                                        .child(this.schema))
                                .child(new DynamicWidget<>()
                                        .background(GTGuiTextures.BACKGROUND)
                                        .coverChildrenWidth()
                                        .heightRel(1f)
                                        .name("parts_view")
                                        .clientOnlyHandler(partsHandler))))
                .childIf(terminal, () -> new ButtonWidget<>()
                        .right(5)
                        .overlay(new DrawableStack(new ItemDrawable(GTMultiMachines.ELECTRIC_BLAST_FURNACE.asStack()), new ItemDrawable(Items.BARRIER))
                                .asIcon().size(18))
                        .size(20)
                        .onMousePressed((guiContext, button) -> {
                            clearMulti = true;
                            ((ModularGuiContext) guiContext).getScreen().getMainPanel().closeIfOpen();
                            return true;
                        })
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.clear_multiblock"))))
                .childIf(terminal, () -> new ButtonWidget<>()
                        .right(26)
                        .size(20)
                        .overlay(new DrawableStack(new ItemDrawable(GTBlocks.COIL_CUPRONICKEL), new ItemDrawable(Items.BARRIER)).asIcon().size(18))
                        .onMousePressed((guiContext, button) -> {
                            clearPreferences = true;
                            ((ModularGuiContext) guiContext).getScreen().getMainPanel().closeIfOpen();
                            return true;
                        })
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.clear_preferences"))))
                .childIf(terminal, () -> new ToggleButton()
                        .right(47)
                        .size(20)
                        .overlay(new DrawableStack(new ItemDrawable(GTMachines.ITEM_EXPORT_BUS[0].asStack()),
                                new ItemDrawable(Items.BARRIER)).asIcon().size(18))
                        .value(new BoolValue.Dynamic(() -> this.multiblockSchemaInfo.isIgnorePreviewCount(), value -> {
                            this.multiblockSchemaInfo.setIgnorePreviewCount(value);
                            refreshSchema();
                            notifyWidgetHandlers();
                        }))
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.multi_preview.clear_preferences"))))
                .child(new DynamicWidget<>()
                        .right(-20)
                        .clientOnlyHandler(structureErrorHandler));
    }

    private ContextMenuButton<?> createSelectedBlockMenu(MultiPredicate predicate) {
        List<BasePredicate> basePredicates = predicate.expand().stream()
                .filter(f -> !f.getCandidates().isEmpty()).toList();

        // TODO this can throw invalid state exception when
        // opening after clicking on a block twice
        return new ContextMenuButton<>(this.selectionInfo.pos().toString())
                .size(20)
                .overlay(new ItemDrawable(this.selectionInfo.stack()).asIcon().center())
                .tooltip(text -> text.addFromItem(this.selectionInfo.stack()))
                .requiresClick()
                .menuList(l -> l
                        .maxSize(80)
                        .coverChildrenWidth()
                        .collapseDisabledChildren()
                        .childSeparator(Icon.EMPTY_2PX)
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
                                        .overlay(new ItemDrawable(
                                                candidates.get(0).getItemStackForm()))
                                        .requiresClick()
                                        .openRightDown()
                                        .menuList(l1 -> l1
                                                .maxSize(80)
                                                .coverChildrenWidth()
                                                .childSeparator(Icon.EMPTY_2PX)
                                                .children(candidates, blockInfo -> {
                                                    Component stackName = blockInfo
                                                            .getItemStackForm().getHoverName();
                                                    return new ToggleButton()
                                                            .value(new BoolValue.Dynamic(
                                                                    () -> false,
                                                                    (b) -> setUserDefinedBlockInfo(
                                                                            this.selectionInfo.pos(),
                                                                            blockInfo)))
                                                            .size(16)
                                                            .tooltip(r -> r.add(stackName))
                                                            .overlay(new ItemDrawable(
                                                                    blockInfo.getItemStackForm()));
                                                }));
                            } else {
                                return new ToggleButton()
                                        .value(new BoolValue.Dynamic(() -> false,
                                                (b) -> setUserDefinedBlockInfo(this.selectionInfo.pos(),
                                                        candidates.get(0))))
                                        .size(16)
                                        .tooltip(r -> r.add(
                                                basePredicate.getCandidates().get(0).getItemStackForm().getHoverName()))
                                        .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()));
                            }
                        }));
    }

    private void createPredicateMenus(Flow predicatesRow, IBlockPattern blockPattern) {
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
                    BlockInfo info = multiblockSchemaInfo.getBlockPreferences().get(entry.getCharKey());
                    return new ItemDrawable(info == null ?
                            predicate.getCandidates().get(0).get(0).getItemStackForm() :
                            info.getItemStackForm())
                            .asIcon()
                            .size(16);
                });
                // overlay = Text.str(String.valueOf(entry.getCharKey())).asIcon().size(8).center();
            }

            List<BasePredicate> basePredicates = predicate.expand().stream()
                    .filter(f -> !f.getCandidates().isEmpty()).toList();


            var menu = new ContextMenuButton<>(String.valueOf(entry.getCharKey()))
                    .overlay(overlay)
                    .tooltip(text -> {
                        text.addLine(Text.str("Multiblock Key: %s", String.valueOf(entry.getCharKey())));
                    })
                    .size(20)
                    .requiresClick()
                    .onMouseStartHover(ctx -> hoveredMultiPredicate = entry.getValue())
                    .onMouseEndHover((ctx, i) -> hoveredMultiPredicate = null)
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
                                    return new ToggleButton()
                                            .value(new BoolValue.Dynamic(() -> false,
                                                    (b) -> setPredicateDefaultBlock(key,
                                                            candidates.get(0))))
                                            .size(16)
                                            .tooltip(r -> r.add(basePredicate.getCandidates().get(0).getItemStackForm().getHoverName()))
                                            .overlay(new ItemDrawable(candidates.get(0).getItemStackForm()));
                                }
                            }));

            predicatesRow.child(menu);
        }
    }

    private ContextMenuButton<?> createInnerPredicateMenu(char predicateKey, @NotNull BasePredicate basePredicate, List<BlockInfo> candidates) {
        return new ContextMenuButton<>(basePredicate.toString())
                .size(16)
                .tooltip(r -> r.add(basePredicate.getTypeName()))
                .overlay(new ItemDrawable(
                        candidates.get(0).getItemStackForm()))
                .requiresClick()
                .openRightDown()
                .menuList(l1 -> l1
                        .maxSize(80)
                        .coverChildrenWidth()
                        .childSeparator(Icon.EMPTY_2PX)
                        .children(candidates, blockInfo -> {
                            Component stackName = blockInfo.getItemStackForm().getHoverName();
                            return new ToggleButton()
                                    .value(new BoolValue.Dynamic(
                                            () -> false,
                                            (b) -> setPredicateDefaultBlock(predicateKey, blockInfo)))
                                    .size(16)
                                    .tooltip(r -> r.add(stackName))
                                    .overlay(new ItemDrawable(blockInfo.getItemStackForm()));
                        }));
    }

    /// ==== Schema setup ====
    @ApiStatus.Internal
    public void refreshSchema() {
        this.multiblockSchemaInfo.refreshSchema(multiblockDefinition, frontFacing, upFacing, isFlipped,
                onSchemaRefresh);
    }

    private void notifyWidgetHandlers() {
        if (partsHandler != null) {
            partsHandler.notifyUpdate();
        }
        if (structureErrorHandler != null) {
            structureErrorHandler.notifyUpdate();
        }
        if (renderer != null) {
            renderer.notifyRecompile();
        }
    }

    /// ==== User Preference UI ======
    private void setPredicateDefaultBlock(char predicate,
                                          BlockInfo blockInfo) {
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

    private void createConstraintSliders(Flow parent, ExpandablePattern pattern) {
        if (pattern.getBoundsConstraints() == null) {
            return;
        }
        List<IntIntPair> constraints = pattern.getBoundsConstraints().apply();
        Flow topRow = Flow.row()
                .coverChildren();
        Flow bottomRow = Flow.row()
                .coverChildren();

        for (int i = 0; i < constraints.size(); i++) {
            IntIntPair value = constraints.get(i);
            if (value.leftInt() != value.rightInt()) {
                final int index = i;
                IntValue.Dynamic syncValue = new IntValue.Dynamic(
                        () -> this.getMultiblockSchemaInfo().getUserDimensions().getInt(index), v -> {
                            int oldValue = this.getMultiblockSchemaInfo().getUserDimensions().getInt(index);
                            if (oldValue == v) return;
                            this.getMultiblockSchemaInfo().getUserDimensions().set(index, v);
                            refreshSchema();
                            notifyWidgetHandlers();
                        });

                var textField = new TextFieldWidget() {

                    @Override
                    public boolean onMouseScrolled(double delta) {
                        int inc = (int) delta;
                        int val = Mth.clamp(syncValue.getIntValue() + inc, value.leftInt(),
                                value.rightInt());
                        syncValue.setIntValue(val);
                        return true;
                    }
                };

                textField.tooltip(r -> r.addLine(Component.literal(RelativeDirection.values()[index].name())))
                        .value(new StringValue.Dynamic(() -> String.valueOf(syncValue.getIntValue()), $ -> {}));

                (i < 3 ? topRow : bottomRow).child(textField.width(20));
                // parent.child(textField);

                /*
                 * parent.child(new SliderWidget()
                 * .background(GTGuiTextures.FLUID_SLOT)
                 * .bounds(value.leftInt(), value.rightInt())
                 * .height(16)
                 * .width(value.rightInt() * 12)
                 * .stopper(1.0f)
                 * .value(new IntValue.Dynamic(
                 * () -> this.getMultiblockSchemaInfo().getUserDimensions().getInt(index), v -> {
                 * int oldValue = this.getMultiblockSchemaInfo().getUserDimensions().getInt(index);
                 * if (oldValue == v) return;
                 * this.getMultiblockSchemaInfo().getUserDimensions().set(index, v);
                 * refreshSchema();
                 * refreshViewWidget();
                 * })));
                 */
            }
        }

        parent.child(topRow);
        parent.child(bottomRow);
    }

    private void createSliceSliders(Flow col, BlockPattern blockPattern) {
        int repeatSliceIndex = 0;
        for (var patternSlice : blockPattern.getSlices()) {
            if (patternSlice.getMinRepeats() == 1 && patternSlice.getMaxRepeats() == 1) {
                repeatSliceIndex++;
                continue;
            }
            if (!this.multiblockSchemaInfo.getUserSliceRepeats().containsKey(repeatSliceIndex)) {
                this.multiblockSchemaInfo.getUserSliceRepeats().put(repeatSliceIndex, patternSlice.getMinRepeats());
            }
            if (patternSlice.getMinRepeats() != patternSlice.getMaxRepeats()) {
                final int index = repeatSliceIndex;
                IntValue.Dynamic syncValue = new IntValue.Dynamic(() -> {
                    if (!this.multiblockSchemaInfo.getUserSliceRepeats().containsKey(index)) return 0;
                    return this.multiblockSchemaInfo.getUserSliceRepeats().get(index);
                }, v -> {
                    int oldValue = this.multiblockSchemaInfo.getUserSliceRepeats().getOrDefault(index, 0);
                    if (oldValue == v) return;
                    this.multiblockSchemaInfo.getUserSliceRepeats().put(index, v);
                    refreshSchema();
                    notifyWidgetHandlers();
                });

                var textField = new TextFieldWidget() {

                    @Override
                    public boolean onMouseScrolled(double delta) {
                        int inc = (int) delta;
                        int val = Mth.clamp(syncValue.getIntValue() + inc, patternSlice.getMinRepeats(),
                                patternSlice.getMaxRepeats());
                        syncValue.setIntValue(val);
                        return true;
                    }
                };

                textField.value(new StringValue.Dynamic(() -> String.valueOf(syncValue.getIntValue()), $ -> {}));

                col.child(textField.width(20).setNumbers(patternSlice.getMinRepeats(), patternSlice.getMaxRepeats()));
                /*
                 * col.child(new SliderWidget()
                 * .background(GTGuiTextures.FLUID_SLOT)
                 * .height(16)
                 * .width(patternSlice.getMaxRepeats() * 12)
                 * .stopper(1.0f)
                 * .bounds(patternSlice.getMinRepeats(), patternSlice.getMaxRepeats())
                 * );
                 */
            }
            repeatSliceIndex++;
        }
    }

    private void highlightHoveredKey(PoseStack stack) {
        if (hoveredMultiPredicate == null) return;
        BlockHighlight multiPredicateHighlight = new BlockHighlight(Color.RED.main, true);

        IBlockPattern pattern = multiblockDefinition.getStructurePatterns().get(MultiblockControllerMachine.DEFAULT_STRUCTURE).get();

        multiblockSchemaInfo.getMapSchema().getLevel().getFilledBlocks().forEach(pos -> {
            MultiPredicate predicate = Objects.requireNonNull(multiblockSchemaInfo.getStructureHelper()).getPredicateFromPos(pattern, pos, frontFacing, upFacing, isFlipped);
            if (predicate == hoveredMultiPredicate) {
                multiPredicateHighlight.renderHighlight(stack, pos, Direction.UP, renderer.camera().pos());
            }
        });
    }

    protected record SelectionInfo(BlockPos pos, BlockInfo info) {

        protected static SelectionInfo empty() {
            return new SelectionInfo(BlockPos.ZERO, BlockInfo.EMPTY);
        }

        protected static SelectionInfo of(BlockHitResult result, BlockState state) {
            return new SelectionInfo(result.getBlockPos(), BlockInfo.fromBlockState(state));
        }

        public Block block() {
            return state().getBlock();
        }

        public BlockState state() {
            return info().getBlockState();
        }

        public ItemStack stack() {
            return info().getItemStackForm();
        }
    }
}
