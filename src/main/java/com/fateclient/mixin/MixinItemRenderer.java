package com.fateclient.mixin;

import com.fateclient.module.AnimationsModule;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {
    @ModifyArg(method = "renderItemInFirstPerson", require = 0, index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"))
    private float fateclient$swing(float swing) {
        return AnimationsModule.swing(swing);
    }

    @Inject(method = "transformFirstPersonItem", at = @At("HEAD"))
    private void fateclient$position(float equip, float swing, CallbackInfo ci) {
        AnimationsModule.beforeItem();
    }

    @Inject(method = "transformFirstPersonItem", at = @At("TAIL"))
    private void fateclient$scale(float equip, float swing, CallbackInfo ci) {
        AnimationsModule.afterItem();
    }
}
