package com.fateclient.mixin;

import com.fateclient.module.LowGraphicsModule;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LayerArmorBase.class)
public class MixinArmorGlint {
    @Inject(method = "renderGlint", require = 0, at = @At("HEAD"), cancellable = true)
    private void fateclient$skip(CallbackInfo ci) {
        if (LowGraphicsModule.noGlint()) ci.cancel();
    }
}
