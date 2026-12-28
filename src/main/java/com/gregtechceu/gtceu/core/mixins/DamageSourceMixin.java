package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.api.item.IGTTool;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public class DamageSourceMixin {

    @Inject(method = "getLocalizedDeathMessage",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z"))
    private void gtceu$replaceUsingItemDeathMessage(LivingEntity victim, CallbackInfoReturnable<Component> ci,
                                                    @Local ItemStack item,
                                                    @Local(ordinal = 0, name = "s") LocalRef<String> key) {
        String replacementMessage = IGTTool.toolDeathMessageOrNull(item);
        if (replacementMessage != null) {
            key.set(replacementMessage);
        }
    }

    @Definition(id = "translatable",
                method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;")
    @Definition(id = "s1", local = @Local(type = String.class, ordinal = 1, name = "s1"))
    @Expression("translatable(s1, ?)")
    @ModifyArg(method = "getLocalizedDeathMessage", at = @At("MIXINEXTRAS:EXPRESSION"), index = 0)
    private String gtceu$replaceUsingItemDeathMessage(String original,
                                                      @Local(ordinal = 1, name = "livingentity1") LivingEntity killCredit) {
        ItemStack usedItem = killCredit.getMainHandItem();
        String replacementMessage = IGTTool.toolDeathMessageOrNull(usedItem);
        if (replacementMessage != null) {
            return replacementMessage;
        } else {
            return original;
        }
    }
}
