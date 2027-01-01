package com.gregtechceu.gtceu.utils.lang;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.client.util.TooltipHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import brachy.modularui.api.drawable.Text;

public final class GTCommonComponents {

    private GTCommonComponents() {}

    public static final Component EMPTY = Component.translatable("common.gtceu.empty");

    public static final Component PART_SHARING_ENABLED = Component.translatable("gui.gtceu.multiblock.part_sharing.enabled");
    public static final Component PART_SHARING_DISABLED = Component.translatable("gui.gtceu.multiblock.part_sharing.disabled");

    public static final Component CAN_PARALLEL = Component.translatable("gui.gtceu.supports_parallel").withStyle(ChatFormatting.AQUA);

    public static final Component COMMA_SPACE = Component.literal(", ");
    public static final Component COLON_SPACE = Component.literal(": ");

    public static final Component HOLD_SHIFT_FOR_INFO = Component.translatable("common.gtceu.tooltip.hold_shift")
            .withStyle(ChatFormatting.GRAY);

    public static final Component HOLD_CTRL_FOR_INFO = Component.translatable("common.gtceu.tooltip.hold_ctrl")
            .withStyle(ChatFormatting.GRAY);

    public static final Component FLUID_AMOUNT = Component.translatable("common.gtceu.fluid_amount");

    public static final Component CREATIVE_NEEDED = Text.dynamic(() -> Component.translatable("gui.gtceu.machine.creative_tooltip.1")
            .append(Component.translatable("gui.gtceu.machine.creative_tooltip.2").withStyle(TooltipHelper.RAINBOW_HSL_SLOW))
            .append(Component.translatable("gui.gtceu.machine.creative_tooltip.3")));

    public static final Component SINGLE_ENERGY_HATCH_ONLY = Component.translatable("gui.gtceu.machine.single_energy_hatch_only.tooltip");

    private static final Component OPENING_PARENTHESIS = Component.literal(" (");
    private static final Component CLOSING_PARENTHESIS = Component.literal(")");

    public static MutableComponent parenthesize(Component c) {
        return Component.empty()
                .append(OPENING_PARENTHESIS).append(c).append(CLOSING_PARENTHESIS);
    }

    // Common units and amount components

    public static MutableComponent formattedNumber(int value) {
        return Component.literal(FormattingUtil.formatNumbers(value));
    }

    public static MutableComponent formattedNumber(long value) {
        return Component.literal(FormattingUtil.formatNumbers(value));
    }

    public static MutableComponent formattedNumber(float value) {
        return Component.literal(FormattingUtil.formatNumbers(value));
    }

    public static MutableComponent formattedNumber(double value) {
        return Component.literal(FormattingUtil.formatNumbers(value));
    }

    public static MutableComponent temperature(int tempKelvin) {
        return Component.literal(FormattingUtil.formatTemperature(tempKelvin));
    }

    public static MutableComponent seconds(long amount) {
        return Component.translatable("common.gtceu.seconds", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent minutes(long amount) {
        return Component.translatable("gui.minutes", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent hours(long amount) {
        return Component.translatable("gui.hours", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent milliBuckets(long amount) {
        return FormattingUtil.prepend("common.gtceu.millibucket", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent buckets(long amount) {
        return FormattingUtil.prepend("common.gtceu.bucket", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent mbPerTick(long amount) {
        return FormattingUtil.prepend("common.gtceu.mb_per_tick", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent mbPerSecond(long amount) {
        return FormattingUtil.prepend("common.gtceu.mb_per_second", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent mbPerHour(long amount) {
        return FormattingUtil.prepend("common.gtceu.mb_per_hour", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent amps(long amount) {
        return Component.literal(FormattingUtil.formatNumbers(amount)).append(Component.translatable("common.gtceu.amperage"));
    }

    public static MutableComponent eu(long amount) {
        return FormattingUtil.prepend("common.gtceu.eu", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent euPerTick(long amount) {
        return FormattingUtil.prepend("common.gtceu.eu_per_tick", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent euPerSecond(long amount) {
        return FormattingUtil.prepend("common.gtceu.eu_per_second", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent computation(long amount) {
        return FormattingUtil.prepend("common.gtceu.cwu", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent computationPerTick(long amount) {
        return FormattingUtil.prepend("common.gtceu.cwu_per_tick", FormattingUtil.formatNumbers(amount));
    }

    public static MutableComponent percent(long amount) {
        return Component.literal(FormattingUtil.formatNumbers(amount)).append(Component.literal("requested changes%"));
    }

    /**
     * Common tooltips used for machine stats, cover stats, etc
     */
    public static class Tooltips {

        // Energy

        /**
         * Creates a voltage tooltip in the format {@code Voltage [IN/OUT]: [tier EU/t] EU/t ([tier name])}<br>
         * Colour formatting is applied to the label & tier name.
         *
         * @param io   The voltage IO. Can be import/export/both.
         * @param tier The voltage tier.
         */
        public static MutableComponent voltage(IO io, int tier) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.tooltip.voltage_" + io.lowercaseName).withStyle(ChatFormatting.GREEN))
                    .append(euPerTick(GTValues.VEX[tier]).withStyle(ChatFormatting.WHITE))
                    .append(CommonComponents.SPACE)
                    .append(FormattingUtil.wrap(GTValues.VNC[tier], "(", ")"));
        }

        /**
         * Creates a max voltage tooltip in the format {@code Max Voltage [IN/OUT]: [tier EU/t] EU/t ([tier name])}<br>
         * Colour formatting is applied to the label & tier name.
         *
         * @param io   The voltage IO. Can be import/export/both.
         * @param tier The voltage tier.
         */
        public static MutableComponent maxVoltage(IO io, int tier) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.tooltip.max_voltage_" + io.lowercaseName).withStyle(ChatFormatting.GREEN))
                    .append(euPerTick(GTValues.VEX[tier]).withStyle(ChatFormatting.WHITE))
                    .append(parenthesize(GTValues.VNC[tier]));
        }

        /**
         * Creates an amperage tooltip in the format {@code Amperage [IN/OUT]: [amps]A}<br>
         * Colour formatting is applied to the label.
         *
         * @param io       The voltage IO. Can be import/export/both.
         * @param amperage The number of amps.
         */
        public static MutableComponent amperage(IO io, long amperage) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.tooltip.amperage_" + io.lowercaseName).withStyle(ChatFormatting.YELLOW))
                    .append(amps(amperage).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates an amperage limit tooltip in the format {@code Amperage [IN/OUT] up to: [amps]A}<br>
         * Colour formatting is applied to the label.
         *
         * @param io       The voltage IO. Can be import/export/both.
         * @param amperage The number of amps.
         */
        public static MutableComponent amperageUpTo(IO io, long amperage) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.tooltip.amperage_up_to_" + io.lowercaseName)
                            .withStyle(ChatFormatting.YELLOW))
                    .append(amps(amperage).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates an energy capacity tooltip in the format {@code Energy Capacity: [eu]}<br>
         * Colour formatting is applied to the label.
         *
         * @param eu The EU value.
         */
        public static MutableComponent energyCapacity(long eu) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.energy_capacity").withStyle(ChatFormatting.RED))
                    .append(eu(eu).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates an energy capacity tooltip in the format {@code Energy Capacity: [currentEU] / [maxEU]}<br>
         * Colour formatting is applied to the label.
         *
         * @param current The current EU value.
         * @param max     The max EU value.
         */
        public static MutableComponent energyCapacity(long current, long max) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.energy_capacity").withStyle(ChatFormatting.GREEN))
                    .append(eu(current).withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" / "))
                    .append(eu(max).withStyle(ChatFormatting.GRAY));
        }

        /// Item Storage / Capacity

        /**
         * Creates an item slot capacity tooltip in the format {@code Item Slots: [slots]}<br>
         * Colour formatting is applied to the label.
         *
         * @param slots The number of slots.
         */
        public static MutableComponent itemSlots(int slots) {
            return Component.empty().append(Component.translatable("common.gtceu.item_slots")
                    .withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(FormattingUtil.formatNumbers(slots)).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates an item capacity tooltip in the format {@code Item Capacity: [capacity]}<br>
         * Colour formatting is applied to the label.
         *
         * @param capacity The item capacity.
         */
        public static MutableComponent itemCapacity(long capacity) {
            return Component.empty().append(Component.translatable("common.gtceu.item_capacity")
                    .withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(FormattingUtil.formatNumbers(capacity)).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates an item stored tooltip in the format {@code Item Stored: [item name], [count] items}<br>
         * Colour formatting is applied to the label.
         *
         * @param stack The stored stack.
         */
        public static MutableComponent itemStored(ItemStack stack) {
            return Component.empty().append(Component.translatable("common.gtceu.item_stored")
                    .withStyle(ChatFormatting.LIGHT_PURPLE))
                    .append(stack.getDisplayName())
                    .append(GTCommonComponents.COMMA_SPACE)
                    .append(Component.translatable("common.gtceu.tooltip.item_stored",
                            FormattingUtil.formatNumbers(stack.getCount())));
        }

        /**
         * Creates an item stored tooltip in the format {@code Item Stored: [item name], [count] items}<br>
         * Colour formatting is applied to the label.
         *
         * @param item   The stored item.
         * @param amount The amount of items stored.
         */
        public static MutableComponent itemStored(Item item, long amount) {
            return Component.empty().append(Component.translatable("common.gtceu.item_stored")
                    .withStyle(ChatFormatting.LIGHT_PURPLE))
                    .append(item.getDefaultInstance().getDisplayName())
                    .append(GTCommonComponents.COMMA_SPACE)
                    .append(Component.translatable("common.gtceu.tooltip.item_stored",
                            FormattingUtil.formatNumbers(amount)));
        }

        public static MutableComponent itemTransferRate(int items) {
            String itemStr = items > Item.MAX_STACK_SIZE ? FormattingUtil.formatNumber2Places((double) items / Item.MAX_STACK_SIZE) :
                    String.valueOf(items);

            var rateKey = items > Item.MAX_STACK_SIZE ? "common.gtceu.stacks_per_second" : "common.gtceu.items_per_second";

            return Component.empty()
                    .append(Component.translatable("common.gtceu.transfer_rate").withStyle(ChatFormatting.AQUA))
                    .append(FormattingUtil.prepend(rateKey, itemStr).withStyle(ChatFormatting.WHITE));
        }

        /// Fluid Storage / Capacity

        /**
         * Creates a fluid capacity tooltip in the format {@code Fluid Capacity: [capacity] mB}<br>
         * Colour formatting is applied to the label.
         *
         * @param capacityMillibuckets The capacity in mB.
         */
        public static MutableComponent fluidStorageCapacity(long capacityMillibuckets) {
            return fluidStorageCapacity(capacityMillibuckets, 1);
        }

        /**
         * Creates a fluid capacity tooltip in the format {@code Fluid Capacity: [capacity] mB}<br>
         * For multiple tanks, the format is {@code Fluid Capacity: [tanks] tanks, [capacity] mB each}
         * Colour formatting is applied to the label.
         *
         * @param capacityMillibuckets The capacity in mB.
         */
        public static MutableComponent fluidStorageCapacity(long capacityMillibuckets, int tanks) {
            MutableComponent comp = Component.translatable("common.gtceu.fluid_capacity").withStyle(ChatFormatting.BLUE);

            if (tanks == 1) {
                return Component.empty().append(comp).append(milliBuckets(capacityMillibuckets).withStyle(ChatFormatting.WHITE));
            } else {
                return Component.empty().append(comp)
                        .append(Component.translatable("common.gtceu.tooltip.fluid_storage_capacity_mult",
                                GTCommonComponents.formattedNumber(tanks).withStyle(ChatFormatting.WHITE),
                                GTCommonComponents.milliBuckets(capacityMillibuckets).withStyle(ChatFormatting.WHITE)));
            }
        }

        /**
         * Creates a fluid stored tooltip in the format {@code Fluid Stored: [fluid name], [count] mB}<br>
         * Colour formatting is applied to the label.
         *
         * @param stack The stored fluid stack.
         */
        public static MutableComponent fluidStored(FluidStack stack) {
            return Component.empty().append(Component.translatable("common.gtceu.fluid_stored")
                    .withStyle(ChatFormatting.DARK_GREEN))
                    .append(stack.getDisplayName())
                    .append(GTCommonComponents.COMMA_SPACE)
                    .append(milliBuckets(stack.getAmount()).withStyle(ChatFormatting.WHITE));
        }

        /**
         * Creates a fluid stored tooltip in the format {@code Fluid Stored: [fluid name], [count] mB}<br>
         * Colour formatting is applied to the label.
         *
         * @param fluid  The stored fluid.
         * @param amount The stored amount.
         */
        public static MutableComponent fluidStored(Fluid fluid, long amount) {
            return Component.empty().append(Component.translatable("common.gtceu.fluid_stored")
                    .withStyle(ChatFormatting.DARK_GREEN))
                    .append(new FluidStack(fluid, 1).getDisplayName())
                    .append(GTCommonComponents.COMMA_SPACE)
                    .append(milliBuckets(amount).withStyle(ChatFormatting.WHITE));
        }

        public static MutableComponent fluidTransferRate(int mb) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.transfer_rate").withStyle(ChatFormatting.AQUA))
                    .append(milliBuckets(mb).withStyle(ChatFormatting.WHITE));
        }

        /// Materials

        public static MutableComponent durability(long current, long max) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.durability").withStyle(ChatFormatting.AQUA))
                    .append(FormattingUtil.formatNumbers(current))
                    .append(Component.literal(" / "))
                    .append(FormattingUtil.formatNumbers(max));
        }

        public static MutableComponent material(Material material) {
            return Component.empty()
                    .append(Component.translatable("common.gtceu.material").withStyle(ChatFormatting.AQUA))
                    .append(material.getLocalizedName().withStyle(ChatFormatting.GRAY));
        }
    }
}
