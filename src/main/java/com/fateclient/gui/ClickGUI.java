package com.fateclient.gui;

import com.fateclient.ClientMod;
import com.fateclient.config.ConfigManager;
import com.fateclient.module.ClientSettings;
import com.fateclient.module.Module;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends GuiScreen {
    private static final int W = 368, H = 232, SIDE = 86, CARD_W = 88, CARD_H = 62;
    private static final String[] TABS = {"Mods", "Configs", "Perfis"};
    private static final String[] CATEGORIES = {"Todos", "HUD", "PvP", "Visual", "Util"};
    private final GuiScreen parent;
    private String query = "";
    private int tab, category, scroll;
    private boolean confirmReset, typing;
    private long opened;

    public ClickGUI() { this(null); }

    public ClickGUI(GuiScreen parent) { this.parent = parent; }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        if (opened == 0) opened = System.currentTimeMillis();
    }

    private List<Module> filtered() {
        List<Module> list = new ArrayList<Module>();
        for (Module m : ClientMod.MODULES) {
            if (category > 0 && !m.category.equals(CATEGORIES[category])) continue;
            if (m.name.toLowerCase().contains(query.toLowerCase())) list.add(m);
        }
        return list;
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawDefaultBackground();
        int x = left(), y = top();
        float t = Math.min(1F, (System.currentTimeMillis() - opened) / 160F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0F, (1 - t) * (1 - t) * 14F, 0F);
        Theme.round(x, y, W, H, 8, 0xF2111116);
        Theme.round(x + 4, y + 4, SIDE - 6, H - 8, 6, 0xFF19191F);
        Theme.logo(x + SIDE / 2 - 17, y + 8, 34);
        Theme.centered("FATE CLIENT", x + SIDE / 2 + 1, y + 45, 0xFFFFFFFF);
        for (int i = 0; i < CATEGORIES.length; i++) {
            Theme.button(CATEGORIES[i], x + 10, y + 62 + i * 21, SIDE - 18, 18, mx, my,
                    tab == 0 && category == i ? Theme.accent() : 0xFF22222A);
        }
        Theme.button("HUD Editor", x + 10, y + H - 29, SIDE - 18, 20, mx, my, 0xFF2D2540);

        for (int i = 0; i < TABS.length; i++) {
            Theme.button(TABS[i], x + SIDE + 4 + i * 50, y + 6, 46, 16, mx, my, tab == i ? Theme.accent() : 0xFF22222A);
        }
        if (tab == 0) drawMods(x, y, mx, my);
        else if (tab == 1) {
            Theme.button("Opcoes do client", x + 140, y + 70, 170, 22, mx, my, 0xFF22222A);
            Theme.button(confirmReset ? "Clique de novo para confirmar" : "Resetar todos os mods",
                    x + 140, y + 98, 170, 22, mx, my, confirmReset ? 0xFFB03040 : 0xFF22222A);
        } else {
            for (int i = 0; i < 3; i++) {
                int ry = y + 50 + i * 30;
                String name = "Perfil " + (i + 1) + (ConfigManager.exists("perfil" + (i + 1)) ? "" : " (vazio)");
                Fonts.shadow(name, x + 104, ry + 6, 0xFFFFFFFF);
                Theme.button("Salvar", x + 232, ry, 52, 20, mx, my, 0xFF22222A);
                Theme.button("Carregar", x + 290, ry, 62, 20, mx, my, Theme.accent());
            }
        }
        GlStateManager.popMatrix();
    }

    private void drawMods(int x, int y, int mx, int my) {
        Theme.round(x + 248, y + 6, 114, 16, 5, typing ? 0xFF2F2A40 : 0xFF22222A);
        Fonts.plain(query.isEmpty() && !typing ? "Buscar..." : query + (typing ? "_" : ""), x + 254, y + 10,
                query.isEmpty() ? 0xFF777780 : 0xFFFFFFFF);
        List<Module> list = filtered();
        for (int i = 0; i < 9 && scroll * 3 + i < list.size(); i++) {
            Module m = list.get(scroll * 3 + i);
            int cx = x + SIDE + 4 + i % 3 * (CARD_W + 5), cy = y + 29 + i / 3 * (CARD_H + 5);
            boolean hover = Theme.inside(mx, my, cx, cy, CARD_W, CARD_H);
            Theme.round(cx, cy, CARD_W, CARD_H, 6, hover ? 0xFF25252E : 0xFF1C1C23);
            Theme.round(cx + CARD_W / 2 - 10, cy + 5, 20, 20, 10, m.isEnabled() ? Theme.accent() : 0xFF34343E);
            Theme.centered(m.name.substring(0, 1), cx + CARD_W / 2, cy + 11, 0xFFFFFFFF);
            Theme.centered(m.name, cx + CARD_W / 2, cy + 30, 0xFFFFFFFF);
            Theme.button("Opcoes", cx + 4, cy + 43, 36, 15, mx, my, 0xFF2D2D37);
            Theme.button(m.isEnabled() ? "Enabled" : "Disabled", cx + 43, cy + 43, CARD_W - 47, 15, mx, my,
                    m.isEnabled() ? 0xFF25A35A : 0xFFB03545);
        }
        int rows = (list.size() + 2) / 3;
        if (rows > 3) {
            int bar = 196 * 3 / rows;
            Theme.round(x + W - 5, y + 29 + (196 - bar) * scroll / (rows - 3), 2, bar, 1, 0x80FFFFFF);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button != 0) return;
        int x = left(), y = top();
        typing = tab == 0 && Theme.inside(mx, my, x + 248, y + 6, 114, 16);
        for (int i = 0; i < TABS.length; i++) {
            if (Theme.inside(mx, my, x + SIDE + 4 + i * 50, y + 6, 46, 16)) {
                tab = i;
                confirmReset = false;
                return;
            }
        }
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (Theme.inside(mx, my, x + 10, y + 62 + i * 21, SIDE - 18, 18)) {
                category = i;
                tab = 0;
                scroll = 0;
                return;
            }
        }
        if (Theme.inside(mx, my, x + 10, y + H - 29, SIDE - 18, 20)) {
            mc.displayGuiScreen(new HudEditor(this));
            return;
        }
        if (tab == 0) {
            List<Module> list = filtered();
            for (int i = 0; i < 9 && scroll * 3 + i < list.size(); i++) {
                Module m = list.get(scroll * 3 + i);
                int cx = x + SIDE + 4 + i % 3 * (CARD_W + 5), cy = y + 29 + i / 3 * (CARD_H + 5);
                if (Theme.inside(mx, my, cx + 43, cy + 43, CARD_W - 47, 15)) {
                    m.setEnabled(!m.isEnabled());
                    return;
                }
                if (Theme.inside(mx, my, cx, cy, CARD_W, CARD_H)) {
                    mc.displayGuiScreen(new SettingsScreen(this, m));
                    return;
                }
            }
        } else if (tab == 1) {
            if (Theme.inside(mx, my, x + 140, y + 70, 170, 22)) {
                mc.displayGuiScreen(new SettingsScreen(this, ClientSettings.instance));
            } else if (Theme.inside(mx, my, x + 140, y + 98, 170, 22)) {
                if (confirmReset) for (Module m : ClientMod.ALL) m.reset();
                confirmReset = !confirmReset;
            }
        } else {
            for (int i = 0; i < 3; i++) {
                if (Theme.inside(mx, my, x + 232, y + 50 + i * 30, 52, 20)) ConfigManager.save("perfil" + (i + 1));
                if (Theme.inside(mx, my, x + 290, y + 50 + i * 30, 62, 20)) ConfigManager.load("perfil" + (i + 1));
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || tab != 0) return;
        int rows = (filtered().size() + 2) / 3;
        scroll = Math.max(0, Math.min(Math.max(0, rows - 3), scroll + (wheel < 0 ? 1 : -1)));
    }

    @Override
    protected void keyTyped(char typed, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE || (code == Keyboard.KEY_RSHIFT && !typing)) {
            mc.displayGuiScreen(parent);
        } else if (typing) {
            if (code == Keyboard.KEY_BACK) {
                if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            } else if (typed >= 32 && typed < 127 && query.length() < 18) {
                query += typed;
            }
            scroll = 0;
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        ConfigManager.save();
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
