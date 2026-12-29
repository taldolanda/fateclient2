package com.fateclient.mixin;

import com.fateclient.module.CullingModule;
import com.fateclient.module.PerspectiveModule;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderManager.class)
public class MixinRenderManager {
    @Shadow public float playerViewY;
    @Shadow public float playerViewX;

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void fateclient$cull(Entity entity, ICamera camera, double x, double y, double z,
                                 CallbackInfoReturnable<Boolean> cir) {
        if (CullingModule.skipEntity(entity)) cir.setReturnValue(false);
    }

    // Nomes e itens virados para a camera livre
    @Inject(method = "cacheActiveRenderInfo", at = @At("TAIL"))
    private void fateclient$view(CallbackInfo ci) {
        if (!PerspectiveModule.active()) return;
        playerViewY = PerspectiveModule.cameraYaw();
        playerViewX = PerspectiveModule.cameraPitch();
    }
}
