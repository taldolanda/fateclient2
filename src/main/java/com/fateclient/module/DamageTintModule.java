package com.fateclient.module;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class DamageTintModule extends Module {
    private final Setting color = add(Setting.color("Cor", 0xB0FF0000));
    private final Setting thickness = add(Setting.number("Largura da borda", 0.25, 0.05, 0.5, 0.05));

    public DamageTintModule() { super("Damage Tint", "Visual", false); }

    // Prioridade baixa: desenha depois do motion blur
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !isEnabled()) return;
        if (mc.thePlayer == null || mc.thePlayer.hurtTime <= 0 || mc.thePlayer.maxHurtTime <= 0) return;
        int c = color.argb();
        int alpha = (c >>> 24) * mc.thePlayer.hurtTime / mc.thePlayer.maxHurtTime;
        double w = event.resolution.getScaledWidth_double(), h = event.resolution.getScaledHeight_double();
        double e = Math.min(w, h) * thickness.get();

        mc.entityRenderer.setupOverlayRendering();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer b = t.getWorldRenderer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        // Quatro trapezios: opacos na borda da tela, transparentes para dentro
        side(b, c, alpha, 0, 0, w, 0, w - e, e, e, e);
        side(b, c, alpha, w, h, 0, h, e, h - e, w - e, h - e);
        side(b, c, alpha, 0, h, 0, 0, e, e, e, h - e);
        side(b, c, alpha, w, 0, w, h, w - e, h - e, w - e, e);
        t.draw();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private static void side(WorldRenderer b, int c, int a, double x1, double y1, double x2, double y2,
                             double x3, double y3, double x4, double y4) {
        int r = c >> 16 & 255, g = c >> 8 & 255, bl = c & 255;
        b.pos(x1, y1, 0).color(r, g, bl, a).endVertex();
        b.pos(x2, y2, 0).color(r, g, bl, a).endVertex();
        b.pos(x3, y3, 0).color(r, g, bl, 0).endVertex();
        b.pos(x4, y4, 0).color(r, g, bl, 0).endVertex();
    }
}
