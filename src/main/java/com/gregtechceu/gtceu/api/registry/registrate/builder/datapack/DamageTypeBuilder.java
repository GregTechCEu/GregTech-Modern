package com.gregtechceu.gtceu.api.registry.registrate.builder.datapack;

import com.gregtechceu.gtceu.data.GTProviderTypes;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.Entity;

import com.tterrag.registrate.AbstractRegistrate;

public class DamageTypeBuilder extends DatapackObjectBuilder<DamageType, DamageTypeBuilder> {

    protected String msgId;
    protected DamageScaling scaling = DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER;
    protected float exhaustion = 0.0f;
    protected DamageEffects effects = DamageEffects.HURT;
    protected DeathMessageType deathMessageType = DeathMessageType.DEFAULT;

    public DamageTypeBuilder(AbstractRegistrate<?> owner, ResourceKey<DamageType> key) {
        super(owner, key, GTProviderTypes.DAMAGE_TYPE_TAGS);

        this.simpleMsgId();
    }

    /**
     * Set the message ID. this is used for death message lang keys.
     *
     * @see #deathMessageType(DeathMessageType)
     */
    public DamageTypeBuilder msgId(String msgId) {
        this.msgId = msgId;
        return this;
    }

    public DamageTypeBuilder simpleMsgId() {
        return msgId(key.location().toLanguageKey().replace('/', '.'));
    }

    /**
     * Set the scaling of this type. This determines whether damage is increased based on difficulty or not.
     */
    public DamageTypeBuilder scaling(DamageScaling scaling) {
        this.scaling = scaling;
        return this;
    }

    /**
     * Set the exhaustion of this type. This is the amount of hunger that will be consumed when an entity is damaged.
     */
    public DamageTypeBuilder exhaustion(float exhaustion) {
        this.exhaustion = exhaustion;
        return this;
    }

    /**
     * Set the effects of this type. This determines the sound that plays when damaged.
     */
    public DamageTypeBuilder effects(DamageEffects effects) {
        this.effects = effects;
        return this;
    }

    /**
     * Set the death message type of this damage type. This determines how a death message lang key is assembled.
     * <ul>
     * <li>{@link DeathMessageType#DEFAULT}: {@link DamageSource#getLocalizedDeathMessage}</li>
     * <li>{@link DeathMessageType#FALL_VARIANTS}: {@link CombatTracker#getFallMessage(CombatEntry, Entity)}</li>
     * <li>{@link DeathMessageType#INTENTIONAL_GAME_DESIGN}: "death.attack." + msgId, wrapped in brackets, linking to MCPE-28723</li>
     * </ul>
     */
    public DamageTypeBuilder deathMessageType(DeathMessageType deathMessageType) {
        this.deathMessageType = deathMessageType;
        return this;
    }

    @Override
    protected DamageType build() {
        return new DamageType(msgId, scaling, exhaustion, effects, deathMessageType);
    }
}
