package com.gregtechceu.gtceu.core.mixins.registrate;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractRegistrate.class, remap = false)
public class AbstractRegistrateMixin {

    @Shadow
    @Final
    @Mutable
    private Multimap<Pair<String, ResourceKey<? extends Registry<?>>>, NonNullConsumer<?>> registerCallbacks;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gtceu$makeRegisterCallbacksOrdered(CallbackInfo ci) {
        this.registerCallbacks = ArrayListMultimap.create();
    }
}
