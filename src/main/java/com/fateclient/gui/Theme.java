package com.fateclient.gui;

import com.fateclient.module.ClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Desenho comum dos menus. */
public final class Theme {
    public static final ResourceLocation LOGO = new ResourceLocation("fateclient", "textures/logo.png");

    public static int accent() { return ClientSettings.instance.accent.argb() | 0xFF000000; }

    public static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static void panel(int x, int y, int w, int h, int color) { round(x, y, w, h, 4, color); }

    /** Retangulo de cantos arredondados. */
    public static void round(float x, float y, float w, float h, float radius, int color) {
        float r = Math.min(radius, Math.min(w, h) / 2);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F,
                (color >>> 24) / 255F);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer buffer = t.getWorldRenderer();
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        float[] cx = {x + w - r, x + w - r, x + r, x + r};
        float[] cy = {y + r, y + h - r, y + h - r, y + r};
        for (int corner = 0; corner < 4; corner++) {
            for (int step = 0; step <= 6; step++) {
                double a = Math.toRadians(-90 + corner * 90 + step * 15);
                buffer.pos(cx[corner] + Math.cos(a) * r, cy[corner] + Math.sin(a) * r, 0).endVertex();
            }
        }
        t.draw();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    public static void button(String label, int x, int y, int w, int h, int mx, int my, int color) {
        panel(x, y, w, h, color);
        if (inside(mx, my, x, y, w, h)) panel(x, y, w, h, 0x28FFFFFF);
        centered(label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    public static void centered(String s, int x, int y, int color) {
        Fonts.shadow(s, x - Fonts.width(s) / 2, y, color);
    }

    public static void logo(int x, int y, int size) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.enableBlend();
        Minecraft.getMinecraft().getTextureManager().bindTexture(LOGO);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, size, size, size, size);
    }
}
