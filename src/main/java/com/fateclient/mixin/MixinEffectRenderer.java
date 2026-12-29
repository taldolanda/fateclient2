package com.fateclient.mixin;

import com.fateclient.module.CullingModule;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public class MixinEffectRenderer {
    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void fateclient$limit(EntityFX effect, CallbackInfo ci) {
        if (CullingModule.skipParticle()) ci.cancel();
    }
}
