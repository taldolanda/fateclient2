package com.fateclient.module;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CrosshairModule extends Module {
    private final Setting draw = add(Setting.toggle("Mira custom (off = sem mira)", true));
    private final Setting lines = add(Setting.toggle("Linhas", true));
    private final Setting size = add(Setting.number("Tamanho", 5, 1, 15, 1));
    private final Setting thickness = add(Setting.number("Espessura", 1, 1, 5, 1));
    private final Setting gap = add(Setting.number("Gap", 2, 0, 10, 1));
    private final Setting color = add(Setting.color("Cor", 0xFF00FF00));
    private final Setting outline = add(Setting.toggle("Contorno", true));
    private final Setting outlineColor = add(Setting.color("Cor do contorno", 0xFF000000));
    private final Setting dot = add(Setting.toggle("Ponto central", false));
    private final Setting dotSize = add(Setting.number("Tamanho do ponto", 1, 1, 5, 1));
    private final Setting dynamic = add(Setting.toggle("Dinamica", false));

    public CrosshairModule() { super("Crosshair", "PvP", true); }

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || !isEnabled()) return;
        event.setCanceled(true);

        if (draw.isOn()) {
            int cx = event.resolution.getScaledWidth() / 2;
            int cy = event.resolution.getScaledHeight() / 2;
            int s = size.asInt(), t = thickness.asInt(), g = gap.asInt();
            if (dynamic.isOn() && mc.thePlayer != null) {
                if (mc.thePlayer.moveForward != 0 || mc.thePlayer.moveStrafing != 0) g += 2;
                if (mc.thePlayer.isSprinting() || !mc.thePlayer.onGround) g += 2;
            }
            int left = cx - t / 2, top = cy - t / 2;
            if (lines.isOn()) {
                bar(left - g - s, top, left - g, top + t);
                bar(left + t + g, top, left + t + g + s, top + t);
                bar(left, top - g - s, left + t, top - g);
                bar(left, top + t + g, left + t, top + t + g + s);
            }
            if (dot.isOn()) {
                int d = dotSize.asInt();
                bar(cx - d / 2, cy - d / 2, cx - d / 2 + d, cy - d / 2 + d);
            }
        }

        // Devolve o estado que o resto da HUD vanilla espera
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(Gui.icons);
        GlStateManager.enableBlend();
    }

    private void bar(int x1, int y1, int x2, int y2) {
        if (outline.isOn()) Gui.drawRect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, outlineColor.argb());
        Gui.drawRect(x1, y1, x2, y2, color.argb());
    }
}
