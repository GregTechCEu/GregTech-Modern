package com.gregtechceu.gtceu.data.conditions;

import com.gregtechceu.gtceu.config.ConfigHolder;

import net.neoforged.neoforge.common.conditions.ICondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.toma.configuration.config.value.IConfigValue;
import lombok.Getter;

import java.util.Optional;
import java.util.function.BooleanSupplier;

public class ConfigEnabledCondition implements ICondition {

    // spotless:off
    public static MapCodec<ConfigEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Codec.STRING.fieldOf("config_field").forGetter(ConfigEnabledCondition::getConfigField)
    ).apply(builder, ConfigEnabledCondition::new));
    // spotless:on

    @Getter
    private final String configField;
    private final BooleanSupplier configValueGetter;

    public ConfigEnabledCondition(String configField) {
        this.configField = configField;

        Optional<IConfigValue<Boolean>> configEntry = ConfigHolder.INTERNAL_INSTANCE
                .getConfigValue(configField, Boolean.class);
        this.configValueGetter = () -> configEntry.map(IConfigValue::get).orElse(false);
    }

    @Override
    public boolean test(IContext context) {
        return configValueGetter.getAsBoolean();
    }

    @Override
    public MapCodec<ConfigEnabledCondition> codec() {
        return CODEC;
    }

    @Override
    public String toString() {
        return "gtceu_config_enabled(\"" + configField + "\")";
    }
}
