package com.fateclient.mixin;

import com.fateclient.module.AnimationsModule;
import com.fateclient.module.HurtCamModule;
import com.fateclient.module.LowGraphicsModule;
import com.fateclient.module.PerspectiveModule;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {
    @ModifyConstant(method = "hurtCameraEffect", constant = @Constant(floatValue = 14.0F))
    private float fateclient$hurtCam(float vanilla) {
        return HurtCamModule.scale(vanilla);
    }

    @Redirect(method = "updateCameraAndRender", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"))
    private void fateclient$turn(EntityPlayerSP player, float yaw, float pitch) {
        if (PerspectiveModule.active()) PerspectiveModule.turn(yaw, pitch);
        else player.setAngles(yaw, pitch);
    }

    @Redirect(method = "orientCamera", require = 0, at = @At(value = "FIELD", opcode = 180,
            target = "Lnet/minecraft/entity/Entity;rotationYaw:F"))
    private float fateclient$yaw(Entity e) {
        return PerspectiveModule.yaw(e, e.rotationYaw);
    }

    @Redirect(method = "orientCamera", require = 0, at = @At(value = "FIELD", opcode = 180,
            target = "Lnet/minecraft/entity/Entity;prevRotationYaw:F"))
    private float fateclient$prevYaw(Entity e) {
        return PerspectiveModule.yaw(e, e.prevRotationYaw);
    }

    @Redirect(method = "orientCamera", require = 0, at = @At(value = "FIELD", opcode = 180,
            target = "Lnet/minecraft/entity/Entity;rotationPitch:F"))
    private float fateclient$pitch(Entity e) {
        return PerspectiveModule.pitch(e, e.rotationPitch);
    }

    @Redirect(method = "orientCamera", require = 0, at = @At(value = "FIELD", opcode = 180,
            target = "Lnet/minecraft/entity/Entity;prevRotationPitch:F"))
    private float fateclient$prevPitch(Entity e) {
        return PerspectiveModule.pitch(e, e.prevRotationPitch);
    }

    @Redirect(method = "orientCamera", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getEyeHeight()F"))
    private float fateclient$sneak(Entity e) {
        return AnimationsModule.eyeHeight(e.getEyeHeight());
    }

    @Inject(method = "renderRainSnow", at = @At("HEAD"), cancellable = true)
    private void fateclient$rain(float partialTicks, CallbackInfo ci) {
        if (LowGraphicsModule.noRain()) ci.cancel();
    }

    @Inject(method = "addRainParticles", at = @At("HEAD"), cancellable = true)
    private void fateclient$rainParticles(CallbackInfo ci) {
        if (LowGraphicsModule.noRain()) ci.cancel();
    }
}
