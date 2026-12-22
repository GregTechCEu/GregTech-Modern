package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.cover.filter.FilterHandler;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.steam.SimpleSteamMachine;
import com.gregtechceu.gtceu.api.mui.DescriptiveEnum;
import com.gregtechceu.gtceu.common.cover.data.BucketMode;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.common.mui.widgets.SteamDialWidget;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidStack;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.*;
import brachy.modularui.drawable.text.TextRenderer;
import brachy.modularui.factory.GuiData;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.theme.ThemeAPI;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.utils.MouseData;
import brachy.modularui.utils.serialization.network.ByteBufAdapters;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.sync.*;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.*;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.FluidSlot;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.demonwav.mcdev.annotations.Translatable;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.*;

public class GTMuiWidgets {

    public static void addWrappedModuleDescription(RichTooltip tooltip,
                                                   Component description) {
        var minecraft = Minecraft.getInstance();
        int width = Math.max(1, Math.min(220, minecraft.getWindow().getGuiScaledWidth() - 24));
        for (var line : minecraft.font.getSplitter().splitLines(description, width,
                Style.EMPTY)) {
            var wrapped = Component.empty();
            line.visit((style, text) -> {
                wrapped.append(Component.literal(text).withStyle(style));
                return Optional.empty();
            }, Style.EMPTY);
            tooltip.addLine(wrapped);
        }
    }

    public static Flow createTitleBar(MachineDefinition definition, int panelWidth) {
        UITexture background = GTGuiTextures.BACKGROUND;
        if (!definition.getThemeId().equals(ThemeAPI.DEFAULT_ID)) {
            background = (UITexture) ThemeAPI.INSTANCE.getTheme(definition.getThemeId()).getPanelThemeEntry().theme()
                    .getBackground();
        }
        if (background == null) {
            background = GTGuiTextures.BACKGROUND;
        }

        return createTitleBar(definition, panelWidth, background);
    }

    public static Flow createTitleBar(MachineDefinition definition, int panelWidth, UITexture background) {
        return createTitleBar(definition::asStack, panelWidth, background);
    }

    public static Flow createTitleBar(Supplier<ItemStack> stackSupplier, int panelWidth, UITexture background) {
        return createTitleBarWithEnd(stackSupplier, panelWidth, background, null);
    }

    public static Flow createTitleBar(@Nullable Icon icon, Component title, int panelWidth, UITexture background) {
        return createTitleBarWithEnd(icon, title, panelWidth, background, null);
    }

    public static Flow createTitleBar(Component title, int panelWidth, UITexture background) {
        return createTitleBarWithEnd(null, title, panelWidth, background, null);
    }

    public static Flow createTitleBarWithEnd(Supplier<ItemStack> stackSupplier, int panelWidth, UITexture background,
                                             @Nullable Widget<?> end) {
        ItemStack stack = stackSupplier.get();
        return createTitleBarWithEnd(new ItemDrawable(stack).asIcon(), stack.getHoverName(), panelWidth, background,
                end);
    }

    public static Flow createTitleBarWithEnd(@Nullable Icon icon, Component text, int panelWidth, UITexture background,
                                             @Nullable Widget<?> end) {
        int sidePadding = 3;
        int topPadding = 3;

        int iconSize = 12;

        int endWidth = 0;
        if (end != null) {
            endWidth = end.resizer().getFixedPixelWidth() + sidePadding;
        }
        int minPanelWidth = (int) (panelWidth * 0.9f) - (iconSize + endWidth + (sidePadding * 3));
        int textTitleWidth = GTCEu.isClientThread() ? TextRenderer.getFont().width(text) : 1;

        int textRows = (int) Math.ceil((double) textTitleWidth / minPanelWidth);
        int textHeightPerRow = GTCEu.isClientThread() ? (int) (Text.renderer.getFontHeight()) : 9;
        int textHeight = textHeightPerRow * textRows + topPadding;

        int rowWidth = Math.min((int) (0.9 * panelWidth), (iconSize + endWidth + (sidePadding * 4) + textTitleWidth));

        return Flow.row()
                .decoration()
                .mainAxisAlignment(Alignment.MainAxis.CENTER)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .paddingTop(topPadding)
                .size(rowWidth, textHeight + topPadding)
                .childPadding(2)
                .top(-(textHeight + topPadding))
                .horizontalCenter()
                .background(background.getSubArea(0f, 0f, 1.0f, 0.75f))
                .childIf(icon != null, () -> Objects.requireNonNull(icon).size(iconSize).asWidget().size(iconSize))
                .child(Text.of(text).asWidget().size(Math.min(minPanelWidth, textTitleWidth), textHeight))
                .childIf(end != null, () -> Objects.requireNonNull(end).rightRel(0f));
    }

    public static ToggleButton createToggleButton(BooleanSupplier getter, BooleanConsumer setter, UITexture texture,
                                                  @Translatable(suffix = ".enabled") String langKey) {
        var value = new BooleanSyncValue(getter, setter).allowC2S();
        return new ToggleButton()
                .value(value)
                .overlay(texture)
                .tooltipAutoUpdate(true)
                .tooltipBuilder(
                        (r) -> r.addLine(Text.lang(langKey + (value.getBoolValue() ? ".enabled" : ".disabled"))));
    }

    public static ToggleButton createToggleButton(BooleanSupplier getter, BooleanConsumer setter, UITexture background,
                                                  UITexture selectedBackground,
                                                  @Translatable(suffix = ".enabled") String langKey) {
        var value = new BooleanSyncValue(getter, setter).allowC2S();
        return new ToggleButton()
                .value(value)
                .background(true, selectedBackground)
                .background(background)
                .tooltipAutoUpdate(true)
                .tooltipBuilder(
                        (r) -> r.addLine(Text.lang(langKey + (value.getBoolValue() ? ".enabled" : ".disabled"))));
    }

    public static ToggleButton createPowerButton(IRecipeLogicMachine recipeLogicMachine) {
        return createToggleButton(
                () -> recipeLogicMachine.getRecipeLogic().isWorkingEnabled(),
                recipeLogicMachine::setWorkingEnabled,
                GTGuiTextures.BUTTON_POWER[0],
                GTGuiTextures.BUTTON_POWER[1],
                "common.gtceu.workable");
    }

    public static ToggleButton createPowerButton(IControllable workable) {
        return createToggleButton(
                workable::isWorkingEnabled,
                workable::setWorkingEnabled,
                GTGuiTextures.BUTTON_POWER[0],
                GTGuiTextures.BUTTON_POWER[1],
                "common.gtceu.workable");
    }

    public static FluidSlot createTankWidget() {
        return new FluidSlot().size(20, 58).alwaysShowFull(false);
    }

    public static CycleButtonWidget createVoidingButton(IVoidable voidable) {
        var value = new EnumSyncValue<>(IVoidable.VoidingMode.class, voidable::getVoidingMode,
                voidable::setVoidingMode).allowC2S();

        return new CycleButtonWidget()
                .overlay(new DynamicDrawable(() -> GTGuiTextures.BUTTON_VOID_MULTIBLOCK[value.getIntValue()]))
                .value(value)
                .tooltipBuilder(
                        r -> {
                            r.addLine(Text.dynamic(() -> Component.translatable(value.getValue().getTooltip())));
                            r.addLine(Text.lang("common.gtceu.voiding_mode.info").withStyle(ChatFormatting.GRAY));
                        });
    }

    public static ToggleButton createDistinctnessButton(IDistinctPart distinct) {
        return createToggleButton(distinct::isDistinct, distinct::setDistinct, GTGuiTextures.BUTTON_DISTINCT[0],
                GTGuiTextures.BUTTON_DISTINCT[1],
                "gui.gtceu.machine.distinct");
    }

    public static ToggleButton createBatchModeButton(WorkableElectricMultiblockMachine workableElectricMultiblockMachine) {
        return createToggleButton(workableElectricMultiblockMachine::isBatchEnabled,
                workableElectricMultiblockMachine::setBatchEnabled,
                GTGuiTextures.BUTTON_BATCH[0], GTGuiTextures.BUTTON_BATCH[1], "machine.gtceu.batching");
    }

    public static ToggleButton createAutoOutputItemButton(AutoOutputTrait autoOutput) {
        return createToggleButton(autoOutput::isAutoOutputItems, autoOutput::setAutoOutputItems,
                GTGuiTextures.BUTTON_ITEM_OUTPUT, "gui.gtceu.auto_output.item");
    }

    public static ToggleButton createAutoOutputFluidButton(AutoOutputTrait autoOutput) {
        return createToggleButton(autoOutput::isAutoOutputFluids, autoOutput::setAutoOutputFluids,
                GTGuiTextures.BUTTON_FLUID_OUTPUT, "gui.gtceu.auto_output.fluid");
    }

    public static ToggleButton createInputFromOutputItem(AutoOutputTrait autoOutput) {
        return createToggleButton(autoOutput::allowsItemInputFromOutputSide,
                autoOutput::setAllowItemInputFromOutputSide, GTGuiTextures.BUTTON_ITEM_ALLOW_INPUT_OUTPUT,
                "gui.gtceu.auto_output.item.allow_input");
    }

    public static ToggleButton createInputFromOutputFluid(AutoOutputTrait autoOutput) {
        return createToggleButton(autoOutput::allowsFluidInputFromOutputSide,
                autoOutput::setAllowFluidInputFromOutputSide, GTGuiTextures.BUTTON_FLUID_ALLOW_INPUT_OUTPUT,
                "gui.gtceu.auto_output.fluid.allow_input");
    }

    public static ButtonWidget<?> createRecipeTypeButton(WorkableElectricMultiblockMachine workableMultiblock,
                                                         PanelSyncManager syncManager) {
        syncManager.registerSyncedAction("nextRecipeType", false, true, (buf) -> {
            workableMultiblock.cycleActiveRecipeType();
        });
        return new ButtonWidget<>()
                .onMousePressed((context, button) -> {
                    syncManager.callSyncedAction("nextRecipeType");
                    return true;
                })
                .backgroundOverlay(GTGuiTextures.PROGRESS_MIXER[0])
                .size(18)
                .tooltip((tooltip) -> tooltip
                        .add(Component.translatable("gui.gtceu.machine.active_machine_mode.tab_tooltip")))
                .setEnabledIf((W) -> workableMultiblock.getRecipeTypes().length > 0);
    }

    private static IntSyncValue createCircuitSlotSyncValue(Consumer<ItemStack> circuitSetter,
                                                           Supplier<ItemStack> circuitGetter) {
        return new IntSyncValue(() -> {
            if (circuitGetter.get().isEmpty()) return -1;
            return IntCircuitBehaviour.getCircuitConfiguration(circuitGetter.get());
        },
                (v) -> circuitSetter.accept(v < 0 ? ItemStack.EMPTY :
                        IntCircuitBehaviour.stack(v, Math.max(1, circuitGetter.get().getCount()))))
                .allowC2S();
    }

    public static ModularPanel<?> createCircuitSlotPanel(IntSyncValue circuitSyncValue, PanelSyncManager syncManager) {
        Grid buttonGrid = new Grid()
                .coverChildren()
                .gridOfSizeWidth(32, 8, (x, y, i) -> new ToggleButton()
                        .size(18)
                        .padding(1)
                        .overlay(new ItemDrawable().item(IntCircuitBehaviour.stack(i + 1)))
                        .value(new BoolValue.Dynamic(() -> (i + 1) == circuitSyncValue.getIntValue(),
                                (v) -> {
                                    if (v) circuitSyncValue.setValue(i + 1);
                                    else circuitSyncValue.setValue(0);
                                })));

        return new Dialog<>("circuit_panel")
                .disablePanelsBelow(false)
                .draggable(true)
                .closeOnOutOfBoundsClick(true)
                .height(105)
                .child(Flow.col()
                        .padding(2)
                        .fullHeight()
                        .coverChildren()
                        .childPadding(7)
                        .top(3)
                        .leftRel(0.5f)
                        .child(Text.lang("item.gtceu.circuit.integrated.gui").asWidget())
                        .child(buttonGrid));
    }

    public static ModularPanel<?> createCircuitSlotPanel(Consumer<ItemStack> circuitSetter,
                                                         Supplier<ItemStack> circuitGetter,
                                                         PanelSyncManager syncManager) {
        IntSyncValue circuitSyncValue = createCircuitSlotSyncValue(circuitSetter, circuitGetter);
        syncManager.syncValue("circuit_slot", circuitSyncValue);
        return createCircuitSlotPanel(circuitSyncValue, syncManager);
    }

    public static ButtonWidget<?> createCircuitSlotPanel(ProgrammableCircuitSlotTrait circuitTrait,
                                                         ModularPanel<?> parentPanel,
                                                         PanelSyncManager syncManager) {
        IntSyncValue circuitSyncValue = createCircuitSlotSyncValue(
                i -> circuitTrait.storage.setStackInSlot(0, i),
                () -> circuitTrait.storage.getStackInSlot(0));

        syncManager.syncValue("circuit_slot", circuitSyncValue);
        IPanelHandler circuitPanelHandler = syncManager.syncedPanel("circuit_panel", true,
                (sm, sh) -> createCircuitSlotPanel(circuitSyncValue, sm)
                        .relative(parentPanel)
                        .leftRel(0.0f, -4, 1f));

        return new ButtonWidget<>()
                .size(18)
                .onMousePressed((context, b) -> {
                    if (b == InputConstants.MOUSE_BUTTON_LEFT || b == InputConstants.MOUSE_BUTTON_RIGHT) {
                        circuitPanelHandler.openPanel();
                    } else if (b == InputConstants.MOUSE_BUTTON_MIDDLE) {
                        circuitSyncValue.setValue(0);
                    }
                    return true;
                })
                .onMouseScrolled((context, delta) -> {
                    int newValue = nextCircuitValue(circuitTrait.storage.getStackInSlot(0),
                            circuitSyncValue.getIntValue(), delta);
                    circuitSyncValue.setValue(newValue);
                    return true;
                })
                .overlay(new DynamicDrawable(() -> {
                    if (circuitTrait.storage.getStackInSlot(0).isEmpty()) {
                        return new DrawableStack(new ItemDrawable(IntCircuitBehaviour.stack(0)),
                                new ItemDrawable(Items.BARRIER)).asIcon().size(16);
                    }
                    return new ItemDrawable(circuitTrait.storage.getStackInSlot(0))
                            .asIcon().size(16);
                }))
                .tooltipAutoUpdate(true)
                .tooltipBuilder((r) -> r
                        .addLine(Text.lang("item.gtceu.circuit.integrated.gui")
                                .append(": " + circuitTrait.getCurrentCircuit())));
    }

    private static int nextCircuitValue(ItemStack stack, int current, double delta) {
        if (delta > 0) {
            if (current == IntCircuitBehaviour.CIRCUIT_MAX) {
                // if at max, loop around to no circuit
                return -1;
            } else if (stack.isEmpty()) {
                // if at no circuit, skip 0 and return 1
                return 1;
            } else {
                // normal case: increment by 1
                return current + 1;
            }
        } else {
            if (stack.isEmpty() ||
                    (current == 0 && !ConfigHolder.INSTANCE.machines.ghostCircuit)) {
                // if at no circuit, loop around to max
                return IntCircuitBehaviour.CIRCUIT_MAX;
            } else if (current == 1) {
                // if at 1, skip 0 and return no circuit
                return -1;
            } else {
                // normal case: decrement by 1
                return current - 1;
            }
        }
    }

    public static String[] createGrid(int amount, int rowSize, boolean output, char key) {
        int rows = (int) Math.ceil((float) amount / rowSize);
        String[] grid = new String[rows];
        for (int i = 0; i < rows; i++) {
            StringBuilder r = new StringBuilder();
            if (output) {
                for (int j = 0; j < rowSize; j++) {
                    if ((i * rowSize + j) > (amount - 1)) {
                        r.insert(0, " ");
                    } else {
                        r.insert(0, key);
                    }
                }
            } else {
                for (int j = 0; j < rowSize; j++) {
                    if ((i * rowSize + j) > (amount - 1)) {
                        r.append(" ");
                    } else {
                        r.append(key);
                    }
                }
            }
            grid[i] = r.toString();
        }

        return grid;
    }

    public static CycleButtonWidget createIOCycleButton(EnumSyncValue<IO> syncValue, boolean allowExtendedIO) {
        // Done so the cycle button doesn't create states for every IO enum entry

        IntSyncValue syncVal = new IntSyncValue(syncValue::getIntValue, syncValue::setIntValue).allowC2S();

        var cycleButton = new CycleButtonWidget()
                .stateCount(allowExtendedIO ? 4 : 2)
                .stateOverlay(IO.IN, IO.IN.getUiTexture())
                .stateOverlay(IO.OUT, IO.OUT.getUiTexture())
                .value(syncVal)
                .tooltipDynamic(
                        r -> r.addLine(Text.dynamic(() -> Component.translatable(syncValue.getValue().getTooltip()))));

        if (allowExtendedIO) {
            cycleButton.stateOverlay(IO.BOTH, IO.BOTH.getUiTexture());
            cycleButton.stateOverlay(IO.NONE, IO.NONE.getUiTexture());
        }

        return cycleButton;
    }

    public static <T> ParentWidget<?> createFilterRow(Flow existingRow,
                                                      FilterHandler<T> filterHandler,
                                                      GuiData data,
                                                      PanelSyncManager syncManager,
                                                      UISettings settings,
                                                      @Nullable Consumer<ItemSlot> slotConsumer) {
        var filterSlot = filterHandler.getFilterSlot();

        ModularSlot modSlot = new ModularSlot(filterSlot, 0)
                .singletonSlotGroup(0);

        ItemSlotSyncHandler filterSlotHandler = new ItemSlotSyncHandler(modSlot);
        syncManager.syncValue("filterSlotHandler", filterSlotHandler);

        IPanelHandler panelHandler = syncManager.syncedPanel(
                "filterPanel." + (data instanceof SidedPosGuiData pos ? pos.getSide().getSerializedName() : "null"), true,
                (sm, sh) -> filterHandler.getFilter().getPanel(data, sm, settings, false, sh));

        modSlot.changeListener((oldStack, newStack, client, init) -> {
            if (init || ItemStack.isSameItem(oldStack, newStack)) return;
            panelHandler.closePanel();
            panelHandler.deleteCachedPanel();
        });

        ItemSlot slot = new ItemSlot().syncHandler(filterSlotHandler)
                .background(GTGuiTextures.SLOT, GTGuiTextures.FILTER_SLOT_OVERLAY)
                .tooltip(r -> {
                    if (filterHandler.getFilterableType() == ItemStack.class) {
                        r.addLine(Component.translatable("gui.gtceu.machine.item_filter_slot"));
                    } else if (filterHandler.getFilterableType() == FluidStack.class) {
                        r.addLine(Component.translatable("gui.gtceu.machine.fluid_filter_slot"));
                    }
                });

        if (slotConsumer != null) slotConsumer.accept(slot);

        return existingRow
                .child(slot)
                .child(new ButtonWidget<>()
                        .background(GuiTextures.MC_BUTTON)
                        .overlay(GuiTextures.GEAR)
                        .size(16)
                        .onMousePressed((c, b) -> {
                            panelHandler.togglePanel();
                            return true;
                        })
                        .tooltip(r -> r.addLine(Component.translatable("gui.gtceu.machine.filter_edit_button")))
                        .setEnabledIf((w) -> !filterSlotHandler.getSlot().getItem().isEmpty()));
    }

    public static <T> ParentWidget<?> createFilterRow(Flow existingRow,
                                                      FilterHandler<T> filterHandler,
                                                      GuiData data,
                                                      PanelSyncManager syncManager,
                                                      UISettings settings) {
        return createFilterRow(existingRow, filterHandler, data, syncManager, settings, null);
    }

    public static <T> ParentWidget<?> createFilterRow(FilterHandler<T> filterHandler,
                                                      GuiData data,
                                                      PanelSyncManager syncManager,
                                                      UISettings settings) {
        Flow row = Flow.row().coverChildrenHeight().childPadding(2);
        return createFilterRow(row, filterHandler, data, syncManager, settings);
    }

    public static <T> ParentWidget<?> createFilterRow(FilterHandler<T> filterHandler,
                                                      GuiData data,
                                                      PanelSyncManager syncManager,
                                                      UISettings settings, @Nullable Consumer<ItemSlot> slotConsumer) {
        Flow row = Flow.row().coverChildrenHeight().childPadding(2);
        return createFilterRow(row, filterHandler, data, syncManager, settings, slotConsumer);
    }

    private static int getIncrementValue(MouseData data, int step) {
        int adjust = step;
        if (data.shift()) adjust *= 4;
        if (data.ctrl()) adjust *= 16;
        if (data.alt()) adjust *= 64;
        return adjust;
    }

    private static long getIncrementValue(MouseData data, long step) {
        long adjust = step;
        if (data.shift()) adjust *= 4;
        if (data.ctrl()) adjust *= 16;
        if (data.alt()) adjust *= 64;
        return adjust;
    }

    private static Text createAdjustOverlay(boolean increment) {
        return createAdjustOverlay(increment, 1);
    }

    private static Text createAdjustOverlay(boolean increment, long step) {
        final StringBuilder builder = new StringBuilder();
        builder.append(increment ? '+' : '-');
        builder.append(getIncrementValue(MouseData.create(-1), step));

        float scale = 1f;
        if (builder.length() == 3) {
            scale = 0.8f;
        } else if (builder.length() == 4) {
            scale = 0.6f;
        } else if (builder.length() > 4) {
            scale = 0.5f;
        }
        return Text.str(builder.toString())
                .color(Color.WHITE.main)
                .scale(scale);
    }

    public static ParentWidget<?> createIntInputWithButtons(IntSyncValue syncValue, IntSupplier minValue,
                                                            IntSupplier maxValue) {
        return createIntInputWithButtons(syncValue, minValue, maxValue, 1, GTGuiTextures.DISPLAY);
    }

    public static ParentWidget<?> createIntInputWithButtons(IntSyncValue syncValue, IntSupplier minValue,
                                                            IntSupplier maxValue, int step, IDrawable background) {
        StringSyncValue formattedValue = new StringSyncValue(syncValue::getStringValue,
                syncValue::setStringValue).allowC2S();

        var textField = new TextFieldWidget() {

            @Override
            public boolean onMouseScrolled(double delta) {
                int inc = (int) delta * getIncrementValue(MouseData.create(-1), 1);
                int val = Mth.clamp(syncValue.getIntValue() + inc, minValue.getAsInt(),
                        maxValue.getAsInt());
                syncValue.setIntValue(val, true, true);
                return true;
            }
        }.left(18).right(18)
                .setTextAlignment(Alignment.Center)
                .setTextColor(Color.WHITE.darker(1))
                .setNumbers(minValue, maxValue)
                .value(formattedValue)
                .background(background);

        return Flow.row()
                .coverChildrenHeight()
                .widthRel(1.0f)
                .child(new ButtonWidget<>()
                        .width(18)
                        .onMousePressed((context, button) -> {
                            int val = syncValue.getIntValue() - getIncrementValue(MouseData.create(button), step);
                            val = Mth.clamp(val, minValue.getAsInt(), maxValue.getAsInt());
                            syncValue.setIntValue(val, true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.decrement", createAdjustOverlay(false, step).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(false, step))))
                .child(textField)
                .child(new ButtonWidget<>()
                        .width(18).right(0)
                        .onMousePressed((context, button) -> {
                            int val = syncValue.getIntValue() + getIncrementValue(MouseData.create(button), step);
                            val = Mth.clamp(val, minValue.getAsInt(), maxValue.getAsInt());
                            syncValue.setIntValue(val, true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.increment", createAdjustOverlay(true, step).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(true, step))));
    }

    public static ParentWidget<?> createLongInputWithButtons(LongSyncValue syncValue, LongSupplier minValue,
                                                             LongSupplier maxValue) {
        return createLongInputWithButtons(syncValue, minValue, maxValue, 1, GTGuiTextures.DISPLAY);
    }

    public static ParentWidget<?> createLongInputWithButtons(LongSyncValue syncValue, LongSupplier minValue,
                                                             LongSupplier maxValue, long step, IDrawable background) {
        StringSyncValue formattedValue = new StringSyncValue(syncValue::getStringValue,
                syncValue::setStringValue).allowC2S();

        var textField = new TextFieldWidget() {

            @Override
            public boolean onMouseScrolled(double delta) {
                long inc = (long) delta * getIncrementValue(MouseData.create(-1), 1);
                long value = syncValue.getLongValue() + inc;
                syncValue.setLongValue(GTMath.clamp(value, minValue.getAsLong(), maxValue.getAsLong()),
                        true, true);
                return true;
            }
        }.left(18).right(18)
                .setTextAlignment(Alignment.Center)
                .setTextColor(Color.WHITE.darker(1))
                .setNumbersLong(minValue, maxValue)
                .value(formattedValue)
                .background(background);

        return Flow.row()
                .coverChildrenHeight()
                .widthRel(1.0f)
                .child(new ButtonWidget<>()
                        .width(18)
                        .onMousePressed((context, button) -> {
                            long value = syncValue.getLongValue() - getIncrementValue(MouseData.create(button), step);
                            syncValue.setLongValue(GTMath.clamp(value, minValue.getAsLong(), maxValue.getAsLong()),
                                    true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.decrement", createAdjustOverlay(false, step).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(false, step))))
                .child(textField)
                .child(new ButtonWidget<>()
                        .width(18).right(0)
                        .onMousePressed((context, button) -> {
                            long value = syncValue.getLongValue() + getIncrementValue(MouseData.create(button), step);
                            long min = minValue.getAsLong();
                            long max = maxValue.getAsLong();
                            syncValue.setLongValue(value < min ? min : Math.min(value, max), true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.increment", createAdjustOverlay(true, step).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(true, step))));
    }

    public static ParentWidget<?> createSteamGaugeWidget(SimpleSteamMachine steamMachine, PanelSyncManager syncManager) {
        IntSyncValue steamAmount = syncManager.getOrCreateSyncHandler("steamTank", IntSyncValue.class,
                () -> new IntSyncValue(() -> steamMachine.steamTank.getFluidInTank(0).getAmount()));
        IntSyncValue steamCapacity = syncManager.getOrCreateSyncHandler("steamCapacity", IntSyncValue.class,
                () -> new IntSyncValue(() -> steamMachine.steamTank.getTankCapacity(0)));

        DoubleSyncValue steamProgress = syncManager.getOrCreateSyncHandler("steamTankRatio", DoubleSyncValue.class,
                () -> new DoubleSyncValue(() -> steamMachine.steamTank.getFluidInTank(0).getAmount() /
                        (float) steamMachine.steamTank.getTankCapacity(0)));
        final int dialWidth = 4;
        final int dialHeight = 12;
        UITexture background = steamMachine.isHighPressure() ? GTGuiTextures.STEAM_DIAL_STEEL :
                GTGuiTextures.STEAM_DIAL_BRONZE;
        return new ParentWidget<>()
                .child(background.asWidget()
                        .size(32, 32)
                        .tooltipAutoUpdate(true)
                        .tooltipDynamic(r -> r.addLine(Component.translatable("gtceu.multiblock.steam.steam_stored",
                                FormattingUtil.formatNumbers(steamAmount.getIntValue()),
                                FormattingUtil.formatNumbers(steamCapacity.getIntValue())))))
                .child(new SteamDialWidget(steamProgress)
                        .setMinAngle((float) Math.PI)
                        .setMaxAngle((float) 0.0f)
                        .setColor(Color.BLACK.brighterSafe(4))
                        .asWidget().decoration()

                        .size(dialHeight, dialWidth)
                        .left(16)
                        .top(16)
                        .tooltipAutoUpdate(true)
                        .tooltipDynamic(r -> r.addLine(Component.translatable("gtceu.multiblock.steam.steam_stored",
                                FormattingUtil.formatNumbers(steamAmount.getIntValue()),
                                FormattingUtil.formatNumbers(steamCapacity.getIntValue())))))
                .leftRel(0.0f).left(-36).top(4)
                .excludeAreaInRecipeViewer();
    }

    public static DynamicWidget<?> createCoverSideButton(MachineUIPanel machinePanel, Direction direction, PosGuiData data,
                                                         PanelSyncManager syncManager, UISettings settings) {
        MachineCoverContainer coverContainer = machinePanel.getMachine().getCoverContainer();

        AtomicReference<@Nullable CoverBehavior> currentCover = new AtomicReference<>();
        AtomicReference<@Nullable IPanelHandler> panelHandler = new AtomicReference<>();

        GenericSyncValue<ItemStack> coverItemSync = new GenericSyncValue<>(ItemStack.class, () -> {
            var cover = coverContainer.getCoverAtSide(direction);
            if (cover == null) return ItemStack.EMPTY;
            return cover.getAttachItem();
        }, null, ByteBufAdapters.ITEM_STACK) {

            // Nasty way to add extra code to run each tick on the server.
            @Override
            public void detectAndSendChanges(boolean init) {
                var newCover = coverContainer.getCoverAtSide(direction);
                if (currentCover.get() != newCover) {
                    currentCover.set(newCover);
                    syncManager.callSyncedAction("recreate_cover_config_panel_" + direction.getSerializedName(), buf -> {
                        buf.writeBoolean(newCover != null);
                        if (newCover != null) buf.writeInt(newCover.hashCode());
                    });
                }

                super.detectAndSendChanges(init);
            }
        };

        syncManager.syncValue("cover_item_" + direction.getSerializedName(), coverItemSync);

        syncManager.registerSyncedAction("recreate_cover_config_panel_" + direction.getSerializedName(), buf -> {
            if (syncManager.isClient()) {
                var currentPanel = panelHandler.get();
                if (currentPanel != null) currentPanel.closePanel();
            }

            if (!buf.readBoolean()) {
                panelHandler.set(null);
                return;
            }

            panelHandler.set(syncManager.syncedPanel(
                    "cover_gui_" + direction.getSerializedName() + buf.readInt(), true,
                    (sm, sh) -> {
                        var cover = coverContainer.getCoverAtSide(direction);
                        if (cover instanceof IMuiCover muiCover) {
                            return muiCover
                                    .buildUI(new SidedPosGuiData(data.getPlayer(), data.getBlockPos(), cover.attachedSide), sm, settings)
                                    .closeOnOutOfBoundsClick(true);
                        }
                        // This shouldn't happen
                        return new ModularPanel<>("cover_" + direction + "_empty");
                    }));
        });

        DynamicLinkedSyncHandler<GenericSyncValue<ItemStack>> linkedHandler = new DynamicLinkedSyncHandler<>(coverItemSync)
                .widgetProvider((psm, v) -> new ButtonWidget<>()
                        .overlay(new ItemDrawable(v.getValue()).asIcon().size(14))
                        .tooltip(r -> {
                            r.addLine(v.getValue().getHoverName());
                            r.addLine(Component.translatable("gui.gtceu.cover.direction",
                                    Component.translatable("gtceu.direction.tooltip." + direction.getSerializedName()))
                                    .withStyle(ChatFormatting.DARK_PURPLE));
                        })
                        .onMousePressed((context, button) -> {
                            var selectedPanel = panelHandler.get();
                            if (selectedPanel != null) selectedPanel.togglePanel();
                            return true;
                        }));

        return new DynamicWidget<>()
                .syncHandler(linkedHandler)
                .setEnabledIf($ -> coverContainer.getCoverAtSide(direction) instanceof IMuiCover);
    }

    public static ParentWidget<?> createIntInputWithBucketMode(IntSyncValue intSyncValue,
                                                               EnumSyncValue<BucketMode> bucketModeSyncValue,
                                                               IntSupplier maxMB,
                                                               @Nullable BiConsumer<BucketMode, RichTooltip> tooltipFunction) {
        StringSyncValue formattedValue = new StringSyncValue(
                () -> formattedBucketValue(intSyncValue.getIntValue(), bucketModeSyncValue.getValue()),
                (v) -> intSyncValue.setValue(bucketsFromFormattedValue(v, bucketModeSyncValue.getValue()), true,
                        true))
                .allowC2S();

        var textField = new TextFieldWidget() {

            @Override
            public boolean onMouseScrolled(double delta) {
                int inc = (int) delta * (getIncrementValue(MouseData.create(-1), 1) *
                        bucketModeSyncValue.getValue().multiplier);
                int val = Mth.clamp(intSyncValue.getIntValue() + inc, 0, maxMB.getAsInt());
                intSyncValue.setIntValue(val, true, true);
                return true;
            }
        }.left(18).right(36)
                .setTextAlignment(Alignment.Center)
                .setTextColor(Color.WHITE.darker(1))
                .setNumbers(0, maxMB.getAsInt())
                .value(formattedValue)
                .background(GTGuiTextures.DISPLAY);

        if (tooltipFunction != null) textField.tooltipDynamic(r -> tooltipFunction.accept(bucketModeSyncValue.getValue(), r));

        return Flow.row()
                .coverChildrenHeight()
                .widthRel(1.0f)
                .child(new ButtonWidget<>()
                        .width(18)
                        .onMousePressed((context, button) -> {
                            int val = intSyncValue.getIntValue() - (getIncrementValue(MouseData.create(button), 1) *
                                    bucketModeSyncValue.getValue().multiplier);
                            val = Mth.clamp(val, 0, maxMB.getAsInt());
                            intSyncValue.setIntValue(val, true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.decrement", createAdjustOverlay(false, 1).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(false))))
                .child(textField)
                .child(new ButtonWidget<>()
                        .right(18)
                        .width(18)
                        .onMousePressed((context, button) -> {
                            int val = intSyncValue.getIntValue() + (getIncrementValue(MouseData.create(button), 1) *
                                    bucketModeSyncValue.getValue().multiplier);
                            val = Mth.clamp(val, 0, maxMB.getAsInt());
                            intSyncValue.setIntValue(val, true, true);
                            return true;
                        })
                        .tooltipDynamic(r -> r.addLine(Text.lang("common.gtceu.increment", createAdjustOverlay(true, 1).get())
                                .withStyle(ChatFormatting.GRAY)))
                        .onUpdateListener(w -> w.overlay(createAdjustOverlay(true))))
                .child(new CycleButtonWidget()
                        .right(0)
                        .width(18)
                        .value(bucketModeSyncValue)
                        .background(GTGuiTextures.BUTTON)
                        .stateOverlay(0, BucketMode.BUCKET.icon.asIcon().size(16))
                        .stateOverlay(1, BucketMode.MILLI_BUCKET.icon.asIcon().size(16))
                        .tooltipDynamic(
                                r -> r.addLine(Text.lang("common.gtceu.unit_select", Text.lang(bucketModeSyncValue.getValue().tooltip))
                                        .withStyle(ChatFormatting.GRAY))));
    }

    public static ParentWidget<?> createIntInputWithBucketMode(IntSyncValue intSyncValue,
                                                               EnumSyncValue<BucketMode> bucketModeSyncValue,
                                                               IntSupplier maxMB) {
        return createIntInputWithBucketMode(intSyncValue, bucketModeSyncValue, maxMB, null);
    }

    public static String formattedBucketValue(int millibuckets, BucketMode bucketMode) {
        if (bucketMode == BucketMode.MILLI_BUCKET) return String.valueOf(millibuckets);
        StringBuilder buckets = new StringBuilder(String.format("%04d", millibuckets));
        buckets.insert(buckets.length() - 3, '.');
        return buckets.toString();
    }

    public static int bucketsFromFormattedValue(String uiInput, BucketMode bucketMode) {
        if (bucketMode == BucketMode.MILLI_BUCKET) return Integer.parseInt(uiInput);
        if (!uiInput.contains(".")) return Integer.parseInt(uiInput) * 1000;
        String[] splitInput = uiInput.split("\\.");
        if (splitInput.length > 1 && splitInput[1].length() > 3) splitInput[1] = splitInput[1].substring(0, 3);
        return (Integer.parseInt(splitInput[0]) * 1000) + Integer.parseInt(splitInput[1]);
    }

    public static SlotGroupWidget verticalPlayerInventory(SlotGroupWidget.SlotConsumer slotConsumer) {
        SlotGroupWidget slotGroupWidget = new SlotGroupWidget();
        slotGroupWidget.coverChildren();
        slotGroupWidget.name("player_inventory");
        String key = "player";

        for (int i = 0; i < 9; ++i) {
            slotGroupWidget
                    .child(slotConsumer.apply(i, new ItemSlot()).syncHandler(key, i).pos(0, i * 18).name("slot_" + i));
        }

        for (int i = 0; i < 27; ++i) {
            slotGroupWidget.child(slotConsumer.apply(i + 9, new ItemSlot()).syncHandler(key, i + 9)
                    .pos(22 + i / 9 * 18, i % 9 * 18).name("slot_" + (i + 9)));
        }

        return slotGroupWidget;
    }

    public static class EnumRowBuilder<T extends Enum<T>> {

        private @Nullable EnumSyncValue<T> syncValue;
        private final Class<T> enumValue;
        private @Nullable Component title;
        private @Nullable Consumer<RichTooltip> titleTooltip;
        private @Nullable BiConsumer<T, RichTooltip> buttonTooltip;
        private IDrawable @Nullable [] background;
        private @Nullable IDrawable selectedBackground;
        private IDrawable @Nullable [] overlay;

        public EnumRowBuilder(Class<T> enumValue) {
            this.enumValue = enumValue;
        }

        public static <T extends Enum<T> & DescriptiveEnum> EnumRowBuilder<T> fromDescriptiveEnum(Class<T> descriptiveEnum) {
            EnumRowBuilder<T> rowBuilder = new EnumRowBuilder<>(descriptiveEnum);
            rowBuilder.title(descriptiveEnum.getEnumConstants()[0].getTitle().copy().withStyle(ChatFormatting.UNDERLINE));
            rowBuilder.buttonTooltip((t, r) -> {
                r.addLine(t.getName());
                // r.addLine(t.getDescription());
            });

            rowBuilder.titleTooltip(r -> {
                for (T enumVal : descriptiveEnum.getEnumConstants()) {
                    MutableComponent nameComp = enumVal.getName().copy();
                    if (nameComp.getStyle().getColor() == null) nameComp.withStyle(ChatFormatting.YELLOW);
                    r.addLine(Component.empty()
                            .append(nameComp)
                            .append(": ")
                            .append(enumVal.getDescription()));
                }
            });

            return rowBuilder;
        }

        public EnumRowBuilder<T> value(EnumSyncValue<T> syncValue) {
            this.syncValue = syncValue;
            return this;
        }

        public EnumRowBuilder<T> title(Component lang) {
            this.title = lang;
            return this;
        }

        public EnumRowBuilder<T> titleTooltip(Component... tooltips) {
            return titleTooltip(r -> Arrays.stream(tooltips).forEach(r::addLine));
        }

        public EnumRowBuilder<T> titleTooltip(Consumer<RichTooltip> tooltipConsumer) {
            this.titleTooltip = tooltipConsumer;
            return this;
        }

        public EnumRowBuilder<T> buttonTooltip(BiConsumer<T, RichTooltip> buttonTooltip) {
            this.buttonTooltip = buttonTooltip;
            return this;
        }

        public EnumRowBuilder<T> background(IDrawable... background) {
            this.background = background;
            return this;
        }

        public EnumRowBuilder<T> selectedBackground(IDrawable selectedBackground) {
            this.selectedBackground = selectedBackground;
            return this;
        }

        public EnumRowBuilder<T> overlay(IDrawable... overlay) {
            this.overlay = overlay;
            return this;
        }

        public EnumRowBuilder<T> overlay(int size, IDrawable... overlay) {
            this.overlay = new IDrawable[overlay.length];
            for (int i = 0; i < overlay.length; i++) {
                this.overlay[i] = overlay[i].asIcon().size(size);
            }
            return this;
        }

        private BoolValue.Dynamic boolValueOf(EnumSyncValue<T> syncValue, T value) {
            return new BoolValue.Dynamic(() -> syncValue.getValue() == value, $ -> syncValue.setValue(value));
        }

        public Flow build() {
            var row = Flow.row().coverChildrenHeight().widthRel(1f);
            if (syncValue != null) {
                for (var enumVal : enumValue.getEnumConstants()) {
                    var button = new ToggleButton().size(18).marginRight(2)
                            .value(boolValueOf(Objects.requireNonNull(syncValue), enumVal));

                    if (this.background != null && this.background.length > 0)
                        button.background(this.background);
                    else
                        button.background(GuiTextures.MC_BUTTON);

                    if (this.selectedBackground != null)
                        button.background(true, this.selectedBackground);
                    else
                        button.background(true, GuiTextures.MC_BUTTON_DISABLED);

                    if (this.overlay != null)
                        button.overlay(this.overlay[enumVal.ordinal()]);

                    if (this.buttonTooltip != null) {
                        button.tooltip(false, r -> buttonTooltip.accept(enumVal, r));
                        button.tooltip(true, r -> buttonTooltip.accept(enumVal, r));
                    }
                    row.child(button);
                }
            }

            if (this.title != null) {
                TextWidget<?> text = Text.comp(title)
                        .asWidget()
                        .verticalCenter()
                        .rightRel(0.f)
                        .height(18);
                if (this.titleTooltip != null) {
                    text.tooltip(titleTooltip);
                }
                row.child(text);
            }
            return row;
        }
    }
}
