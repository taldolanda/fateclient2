package com.fateclient.mixin;

import com.fateclient.module.ChatModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiNewChat.class)
public abstract class MixinGuiNewChat {
    @Shadow @Final private List<ChatLine> drawnChatLines;
    @Shadow private int scrollPos;

    @Shadow public abstract boolean getChatOpen();
    @Shadow public abstract float getChatScale();
    @Shadow public abstract int getChatWidth();
    @Shadow public abstract int getLineCount();

    @Inject(method = "drawChat", at = @At("HEAD"), cancellable = true)
    private void fateclient$draw(int counter, CallbackInfo ci) {
        if (!ChatModule.active()) return;
        ChatModule.draw(counter, drawnChatLines, scrollPos, getChatOpen(), getLineCount(), getChatWidth(), getChatScale());
        ci.cancel();
    }

    // Clique no chat acompanha a posicao nova
    @ModifyVariable(method = "getChatComponent", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int fateclient$mouseX(int x) {
        return x - ChatModule.shiftX() * new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor();
    }

    @ModifyVariable(method = "getChatComponent", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int fateclient$mouseY(int y) {
        return y - ChatModule.shiftY() * new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor();
    }
}
