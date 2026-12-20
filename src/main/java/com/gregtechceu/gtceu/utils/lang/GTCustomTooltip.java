package com.gregtechceu.gtceu.utils.lang;

import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

@Accessors(fluent = true)
@SuppressWarnings({ "unused", "UnusedReturnValue" })
public class GTCustomTooltip<T> {

    protected final Map<DisplayType, List<TooltipEntry<T>>> tooltips = new Object2ObjectOpenHashMap<>();
    protected final Map<DisplayType, CustomTooltipProvider<T>> customTooltipProviders = new Object2ObjectOpenHashMap<>();

    /**
     * The default component style, applied to all components added by this tooltip if they don't have a style already.
     */
    @Getter
    @Setter
    private @Nullable Style defaultComponentStyle = Style.EMPTY.withColor(ChatFormatting.GRAY);

    /**
     * The prompt displayed when holding shift displays extra tooltips.
     */
    @Getter
    @Setter
    private @Nullable Component shiftInfoPrompt = GTCommonComponents.HOLD_SHIFT_FOR_INFO;

    /**
     * The prompt displayed when holding ctrl displays extra tooltips.
     */
    @Getter
    @Setter
    private @Nullable Component ctrlInfoPrompt = GTCommonComponents.HOLD_CTRL_FOR_INFO;

    /**
     * The prompt displayed when holding alt displays extra tooltips.
     */
    @Getter
    @Setter
    private @Nullable Component altInfoPrompt = null;

    /**
     * Adds a custom tooltip function which can add/modify all tooltips.
     * 
     * @param type                  The display type when this custom tooltip function should be called.
     * @param customTooltipProvider The custom tooltip provider.
     */
    public GTCustomTooltip<T> customTooltipProvider(DisplayType type, CustomTooltipProvider<T> customTooltipProvider) {
        customTooltipProviders.put(type, customTooltipProvider);
        return this;
    }

    /**
     * Adds a custom tooltip function which can add/modify all tooltips.
     * 
     * @param customTooltipProvider The custom tooltip builder.
     */
    public GTCustomTooltip<T> customTooltipProvider(CustomTooltipProvider<T> customTooltipProvider) {
        customTooltipProviders.put(DisplayType.NORMAL, customTooltipProvider);
        return this;
    }

    /**
     * Adds a tooltip entry
     * 
     * @param type    The display type of this tooltip line
     * @param tooltip The tooltip entry
     */
    public GTCustomTooltip<T> tooltip(DisplayType type, TooltipEntry<T> tooltip) {
        tooltips.computeIfAbsent(type, v -> new ObjectArrayList<>()).add(tooltip);
        return this;
    }

    /**
     * Adds a tooltip
     * 
     * @param type    The display type of this tooltip line
     * @param tooltip The tooltip component
     */
    public GTCustomTooltip<T> tooltip(DisplayType type, Component tooltip) {
        return tooltip(type, new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a dynamic tooltip
     * 
     * @param type    The display type of this tooltip line
     * @param tooltip The tooltip function
     */
    public GTCustomTooltip<T> tooltip(DisplayType type, Function<T, Component> tooltip) {
        return tooltip(type, new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a tooltip with normal display type.
     * 
     * @param tooltip The tooltip entry
     */
    public GTCustomTooltip<T> tooltip(TooltipEntry<T> tooltip) {
        return tooltip(DisplayType.NORMAL, tooltip);
    }

    /**
     * Adds a tooltip with normal display type.
     * 
     * @param tooltip The tooltip component
     */
    public GTCustomTooltip<T> tooltip(Component tooltip) {
        return tooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a dynamic tooltip with normal display type.
     * 
     * @param tooltip The tooltip function
     */
    public GTCustomTooltip<T> tooltip(Function<T, Component> tooltip) {
        return tooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a conditional tooltip with normal display type.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip component
     */
    public GTCustomTooltip<T> conditionalTooltip(Predicate<T> predicate, Component tooltip) {
        return tooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds a conditional dynamic tooltip with normal display type.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip function.
     */
    public GTCustomTooltip<T> conditionalTooltip(Predicate<T> predicate, Function<T, Component> tooltip) {
        return tooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds multiple components as tooltips with normal display type.
     * 
     * @param tooltips The components to add.
     */
    public GTCustomTooltip<T> tooltips(Component... tooltips) {
        for (var tooltip : tooltips) {
            tooltip(tooltip);
        }
        return this;
    }

    /**
     * Adds a tooltip displayed when shift is held.
     * 
     * @param tooltip The tooltip entry
     */
    public GTCustomTooltip<T> shiftTooltip(TooltipEntry<T> tooltip) {
        return tooltip(DisplayType.SHIFT, tooltip);
    }

    /**
     * Adds a tooltip displayed when shift is held.
     * 
     * @param tooltip The tooltip component
     */
    public GTCustomTooltip<T> shiftTooltip(Component tooltip) {
        return shiftTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a dynamic tooltip displayed when shift is held.
     * 
     * @param tooltip The tooltip function
     */
    public GTCustomTooltip<T> shiftTooltip(Function<T, Component> tooltip) {
        return shiftTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a conditional tooltip displayed when shift is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip component
     */
    public GTCustomTooltip<T> conditionalShiftTooltip(Predicate<T> predicate, Component tooltip) {
        return shiftTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds a conditional dynamic tooltip displayed when shift is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip function
     */
    public GTCustomTooltip<T> conditionalShiftTooltip(Predicate<T> predicate, Function<T, Component> tooltip) {
        return shiftTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds multiple components displayed when shift is held
     * 
     * @param tooltips The components to add.
     */
    public GTCustomTooltip<T> shiftTooltips(Component... tooltips) {
        for (var tooltip : tooltips) {
            shiftTooltip(tooltip);
        }
        return this;
    }

    /**
     * Adds a tooltip displayed when ctrl is held.
     * 
     * @param tooltip The tooltip entry
     */
    public GTCustomTooltip<T> ctrlTooltip(TooltipEntry<T> tooltip) {
        return tooltip(DisplayType.CTRL, tooltip);
    }

    /**
     * Adds a tooltip displayed when ctrl is held.
     *
     * @param tooltip The tooltip component
     */
    public GTCustomTooltip<T> ctrlTooltip(Component tooltip) {
        return ctrlTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a dynamic tooltip displayed when ctrl is held.
     * 
     * @param tooltip The tooltip function
     */
    public GTCustomTooltip<T> ctrlTooltip(Function<T, Component> tooltip) {
        return ctrlTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a conditional tooltip displayed when ctrl is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip component
     */
    public GTCustomTooltip<T> conditionalCtrlTooltip(Predicate<T> predicate, Component tooltip) {
        return ctrlTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds a conditional dynamic tooltip displayed when ctrl is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip function
     */
    public GTCustomTooltip<T> conditionalCtrlTooltip(Predicate<T> predicate, Function<T, Component> tooltip) {
        return ctrlTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds multiple components displayed when ctrl is held
     * 
     * @param tooltips The components to add.
     */
    public GTCustomTooltip<T> ctrlTooltips(Component... tooltips) {
        for (var tooltip : tooltips) {
            ctrlTooltip(tooltip);
        }
        return this;
    }

    /**
     * Adds a tooltip displayed when alt is held.
     * 
     * @param tooltip The tooltip entry
     */
    public GTCustomTooltip<T> altTooltip(TooltipEntry<T> tooltip) {
        return tooltip(DisplayType.ALT, tooltip);
    }

    /**
     * Adds a tooltip displayed when alt is held.
     * 
     * @param tooltip The tooltip component
     */
    public GTCustomTooltip<T> altTooltip(Component tooltip) {
        return altTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a dynamic tooltip displayed when alt is held.
     * 
     * @param tooltip The tooltip function
     */
    public GTCustomTooltip<T> altTooltip(Function<T, Component> tooltip) {
        return altTooltip(new TooltipEntry<>(tooltip));
    }

    /**
     * Adds a conditional tooltip displayed when alt is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip component
     */
    public GTCustomTooltip<T> conditionalAltTooltip(Predicate<T> predicate, Component tooltip) {
        return altTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds a conditional dynamic tooltip displayed when alt is held.
     * 
     * @param predicate A predicate determining if this tooltip should be displayed.
     * @param tooltip   The tooltip function
     */
    public GTCustomTooltip<T> conditionalAltTooltip(Predicate<T> predicate, Function<T, Component> tooltip) {
        return altTooltip(new TooltipEntry<>(tooltip, predicate));
    }

    /**
     * Adds multiple components displayed when alt is held
     * 
     * @param tooltips The components to add.
     */
    public GTCustomTooltip<T> altTooltips(Component... tooltips) {
        for (var tooltip : tooltips) {
            altTooltip(tooltip);
        }
        return this;
    }

    public Map<DisplayType, List<TooltipEntry<T>>> getTooltipEntries() {
        return tooltips;
    }

    public void addTooltips(T stack, Item.TooltipContext context, List<Component> tooltipList,
                            TooltipFlag flag) {
        addForType(DisplayType.NORMAL, stack, context, tooltipList);
        if (tooltips.containsKey(DisplayType.SHIFT) && !tooltips.get(DisplayType.SHIFT).isEmpty()) {
            if (GTUtil.isShiftDown()) {
                addForType(DisplayType.SHIFT, stack, context, tooltipList);
            } else if (shiftInfoPrompt != null) {
                tooltipList.add(shiftInfoPrompt);
            }
        }

        if (tooltips.containsKey(DisplayType.CTRL) && !tooltips.get(DisplayType.CTRL).isEmpty()) {
            if (GTUtil.isCtrlDown()) {
                addForType(DisplayType.CTRL, stack, context, tooltipList);
            } else if (ctrlInfoPrompt != null) {
                tooltipList.add(ctrlInfoPrompt);
            }
        }

        if (tooltips.containsKey(DisplayType.ALT) && !tooltips.get(DisplayType.ALT).isEmpty()) {
            if (GTUtil.isAltDown()) {
                addForType(DisplayType.ALT, stack, context, tooltipList);
            } else if (altInfoPrompt != null) {
                tooltipList.add(altInfoPrompt);
            }
        }

        if (flag.isAdvanced()) addForType(DisplayType.ADVANCED, stack, context, tooltipList);
    }

    protected void addForType(DisplayType type, T stack, Item.TooltipContext context, List<Component> tooltipList) {
        var tooltips = this.tooltips.computeIfAbsent(type, v -> new ObjectArrayList<>());

        for (var tooltip : tooltips) {
            var component = tooltip.get(stack);
            if (component == null) continue;
            if (component.getStyle().isEmpty() && defaultComponentStyle != null) {
                component = component.copy().withStyle(defaultComponentStyle);
            }
            tooltipList.add(component);
        }

        var customTooltipProvider = customTooltipProviders.get(type);
        if (customTooltipProvider != null) {
            customTooltipProvider.addTooltips(stack, context, tooltipList);
        }
    }

    public enum DisplayType {
        /**
         * Normal tooltip
         */
        NORMAL,
        /**
         * Tooltip displayed when shift is held
         */
        SHIFT,
        /**
         * Tooltip displayed when control is held
         */
        CTRL,
        /**
         * Tooltip displayed when alt is held.
         */
        ALT,
        /**
         * Tooltip displayed when advanced tooltips are enabled
         */
        ADVANCED
    }

    public record TooltipEntry<T>(Either<Component, Function<T, Component>> component, @Nullable Predicate<T> condition) {

        public TooltipEntry(Component component, @Nullable Predicate<T> condition) {
            this(Either.left(component), condition);
        }

        public TooltipEntry(Component component) {
            this(Either.left(component), null);
        }

        public TooltipEntry(Function<T, Component> componentFunc, @Nullable Predicate<T> condition) {
            this(Either.right(componentFunc), condition);
        }

        public TooltipEntry(Function<T, Component> componentFunc) {
            this(Either.right(componentFunc), null);
        }

        public @Nullable Component get(T stack) {
            if (this.condition != null && !this.condition.test(stack)) return null;
            return this.component.map(UnaryOperator.identity(), f -> f.apply(stack));
        }
    }
}
