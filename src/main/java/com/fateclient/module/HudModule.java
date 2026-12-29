package com.fateclient.module;

import com.fateclient.gui.Fonts;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

/** Elemento de HUD com posicao, escala, fundo, borda e sombra. X = -1 significa posicao automatica. */
public abstract class HudModule extends Module {
    public final Setting posX, posY, scale, textColor, background, border, borderColor, shadow;
    /** true: quem desenha e outra classe (ex.: a sidebar, via mixin). */
    public boolean external;

    protected HudModule(String name, boolean enabled, int x, int y) {
        super(name, "HUD", enabled);
        posX = add(Setting.number("X", x, -1, 4000, 1));
        posY = add(Setting.number("Y", y, -1, 4000, 1));
        scale = add(Setting.number("Escala", 1, 0.5, 3, 0.05));
        textColor = add(Setting.color("Cor do texto", 0xFFFFFFFF));
        background = add(Setting.color("Fundo", 0x80000000));
        border = add(Setting.toggle("Borda", false));
        borderColor = add(Setting.color("Cor da borda", 0xFF9B30FF));
        shadow = add(Setting.toggle("Sombra no texto", true));
    }

    protected abstract int contentWidth();
    protected abstract int contentHeight();
    protected abstract void drawContent();

    public int width() { return (int) Math.ceil(contentWidth() * scale.get()); }
    public int height() { return (int) Math.ceil(contentHeight() * scale.get()); }

    protected int autoX(ScaledResolution res) { return 4; }
    protected int autoY(ScaledResolution res) { return 4; }

    // Uma so instancia enquanto a janela nao muda (antes era criada varias vezes por quadro)
    private static ScaledResolution cachedResolution;
    private static long cachedKey;

    private ScaledResolution resolution() {
        long key = ((long) mc.displayWidth << 32) ^ ((long) mc.displayHeight << 8) ^ mc.gameSettings.guiScale;
        if (cachedResolution == null || key != cachedKey) {
            cachedResolution = new ScaledResolution(mc);
            cachedKey = key;
        }
        return cachedResolution;
    }

    public int screenX() {
        ScaledResolution res = resolution();
        int x = posX.asInt() < 0 ? autoX(res) : posX.asInt();
        return Math.max(0, Math.min(x, res.getScaledWidth() - width()));
    }

    public int screenY() {
        ScaledResolution res = resolution();
        int y = posY.asInt() < 0 ? autoY(res) : posY.asInt();
        return Math.max(0, Math.min(y, res.getScaledHeight() - height()));
    }

    public void render() {
        int w = contentWidth(), h = contentHeight();
        if (w <= 0) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) screenX(), (float) screenY(), 0F);
        GlStateManager.scale(scale.get(), scale.get(), 1D);
        box(0, 0, w, h, background.argb());
        if (border.isOn()) outline(0, 0, w, h, borderColor.argb());
        drawContent();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.popMatrix();
    }

    protected static void box(int x, int y, int w, int h, int color) {
        if (color >>> 24 != 0) Gui.drawRect(x, y, x + w, y + h, color);
    }

    protected static void outline(int x, int y, int w, int h, int color) {
        box(x, y, w, 1, color);
        box(x, y + h - 1, w, 1, color);
        box(x, y + 1, 1, h - 2, color);
        box(x + w - 1, y + 1, 1, h - 2, color);
    }

    protected void text(String s, int x, int y, int color) {
        Fonts.draw(s, x, y, color, shadow.isOn());
    }
}
