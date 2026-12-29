package com.fateclient.mixin;

import com.fateclient.module.LowGraphicsModule;
import net.minecraft.client.renderer.entity.RenderItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public class MixinRenderItem {
    @Inject(method = "renderEffect", require = 0, at = @At("HEAD"), cancellable = true)
    private void fateclient$skip(CallbackInfo ci) {
        if (LowGraphicsModule.noGlint()) ci.cancel();
    }
}
