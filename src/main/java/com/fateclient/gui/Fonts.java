package com.fateclient.gui;

import com.fateclient.module.ClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/** Fonte Poppins desenhada de um atlas. Simbolos fora do Latin-1 usam a fonte do Minecraft. */
public final class Fonts {
    private static final int CELL = 64, BASE = 46, PAD = 8, SIZE = 1024;
    private static final int[] COLORS = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
            0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    private static final float[] ADVANCE = new float[256];
    private static DynamicTexture texture;
    private static boolean failed;

    private static boolean modern(String s) {
        if (failed || ClientSettings.instance == null || !ClientSettings.instance.modernFont.isOn()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c > 255 && c != '\u00a7') return false;
        }
        if (texture == null) build();
        return !failed;
    }

    private static void build() {
        try (InputStream in = Fonts.class.getResourceAsStream("/assets/fateclient/fonts/poppins.ttf")) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(34F);
            BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setFont(font);
            g.setColor(Color.WHITE);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            FontMetrics metrics = g.getFontMetrics();
            for (int c = 32; c < 256; c++) {
                int i = c - 32;
                g.drawString(String.valueOf((char) c), i % 16 * CELL + PAD, i / 16 * CELL + BASE);
                ADVANCE[c] = metrics.charWidth((char) c) * 0.25F;
            }
            g.dispose();
            texture = new DynamicTexture(image);
            GlStateManager.bindTexture(texture.getGlTextureId());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        } catch (Exception e) {
            e.printStackTrace();
            failed = true;
        }
    }

    public static int width(String s) {
        if (!modern(s)) return Minecraft.getMinecraft().fontRendererObj.getStringWidth(s);
        float w = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u00a7') i++;
            else w += ADVANCE[c];
        }
        return (int) Math.ceil(w);
    }

    public static void shadow(String s, float x, float y, int color) { draw(s, x, y, color, true); }

    public static void plain(String s, float x, float y, int color) { draw(s, x, y, color, false); }

    public static void draw(String s, float x, float y, int color, boolean shadow) {
        if ((color & 0xFC000000) == 0) color |= 0xFF000000;
        if (!modern(s)) {
            GlStateManager.enableBlend();
            Minecraft.getMinecraft().fontRendererObj.drawString(s, x, y, color, shadow);
            return;
        }
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.bindTexture(texture.getGlTextureId());
        if (shadow) pass(s, x + 0.6F, y + 0.6F, color, true);
        pass(s, x, y, color, false);
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private static void pass(String s, float x, float y, int color, boolean dark) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getWorldRenderer();
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        int alpha = color >>> 24, rgb = color & 0xFFFFFF;
        float top = y + 7F - BASE * 0.25F;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < s.length()) {
                char code = Character.toLowerCase(s.charAt(++i));
                int index = "0123456789abcdef".indexOf(code);
                if (index >= 0) rgb = COLORS[index];
                else if (code == 'r') rgb = color & 0xFFFFFF;
                continue;
            }
            if (c < 32 || c > 255) continue;
            int col = dark ? (rgb & 0xFCFCFC) >> 2 : rgb;
            int r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255;
            float wide = ADVANCE[c] + PAD * 2 * 0.25F, left = x - PAD * 0.25F;
            double u = (c - 32) % 16 * CELL / (double) SIZE, v = (c - 32) / 16 * CELL / (double) SIZE;
            double du = wide * 4 / SIZE, dv = CELL / (double) SIZE;
            w.pos(left, top + CELL * 0.25F, 0).tex(u, v + dv).color(r, g, b, alpha).endVertex();
            w.pos(left + wide, top + CELL * 0.25F, 0).tex(u + du, v + dv).color(r, g, b, alpha).endVertex();
            w.pos(left + wide, top, 0).tex(u + du, v).color(r, g, b, alpha).endVertex();
            w.pos(left, top, 0).tex(u, v).color(r, g, b, alpha).endVertex();
            x += ADVANCE[c];
        }
        t.draw();
    }
}
