package com.fateclient.gui;

import com.fateclient.ClientMod;
import com.fateclient.config.ConfigManager;
import com.fateclient.module.HudModule;
import com.fateclient.module.Module;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

public class HudEditor extends GuiScreen {
    private final GuiScreen parent;
    private HudModule dragging;
    private int offsetX, offsetY;

    public HudEditor(GuiScreen parent) { this.parent = parent; }

    private HudModule at(int mx, int my) {
        for (int i = ClientMod.MODULES.size() - 1; i >= 0; i--) {
            Module module = ClientMod.MODULES.get(i);
            if (!(module instanceof HudModule) || !module.isEnabled()) continue;
            HudModule hud = (HudModule) module;
            if (Theme.inside(mx, my, hud.screenX(), hud.screenY(), hud.width(), hud.height())) return hud;
        }
        return null;
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawRect(0, 0, width, height, 0x90000000);
        Theme.centered("Arraste. Roda do mouse: tamanho. Botao direito: opcoes.", width / 2, height / 2 - 30, 0xFFFFFFFF);
        for (Module module : ClientMod.MODULES) {
            if (!(module instanceof HudModule) || !module.isEnabled()) continue;
            HudModule hud = (HudModule) module;
            drawRect(hud.screenX() - 1, hud.screenY() - 1, hud.screenX() + hud.width() + 1,
                    hud.screenY() + hud.height() + 1, 0x80FFFFFF & Theme.accent());
            hud.render();
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        HudModule hud = at(mx, my);
        if (hud == null) return;
        if (button == 1) {
            mc.displayGuiScreen(new SettingsScreen(this, hud));
        } else if (button == 0) {
            dragging = hud;
            offsetX = mx - hud.screenX();
            offsetY = my - hud.screenY();
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging == null) return;
        dragging.posX.set(Math.max(0, Math.min(width - dragging.width(), mx - offsetX)));
        dragging.posY.set(Math.max(0, Math.min(height - dragging.height(), my - offsetY)));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) { dragging = null; }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        HudModule hud = at(Mouse.getEventX() * width / mc.displayWidth,
                height - Mouse.getEventY() * height / mc.displayHeight - 1);
        if (hud != null) hud.scale.set(hud.scale.get() + (wheel > 0 ? 0.05 : -0.05));
    }

    @Override
    protected void keyTyped(char typed, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
    }

    @Override
    public void onGuiClosed() { ConfigManager.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
