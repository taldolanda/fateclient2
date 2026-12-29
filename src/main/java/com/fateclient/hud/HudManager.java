package com.fateclient.hud;

import com.fateclient.ClientMod;
import com.fateclient.gui.HudEditor;
import com.fateclient.module.HudModule;
import com.fateclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HudManager {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.gameSettings.showDebugInfo || mc.currentScreen instanceof HudEditor) return;
        for (int i = 0; i < ClientMod.MODULES.size(); i++) {
            Module module = ClientMod.MODULES.get(i);
            if (!(module instanceof HudModule) || !module.isEnabled()) continue;
            HudModule hud = (HudModule) module;
            if (!hud.external) hud.render();
        }
    }
}
