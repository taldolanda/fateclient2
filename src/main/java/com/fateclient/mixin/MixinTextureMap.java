package com.fateclient.mixin;

import com.fateclient.module.LowGraphicsModule;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureMap.class)
public class MixinTextureMap {
    @Inject(method = "updateAnimations", require = 0, at = @At("HEAD"), cancellable = true)
    private void fateclient$skip(CallbackInfo ci) {
        if (LowGraphicsModule.noAnimations()) ci.cancel();
    }
}
