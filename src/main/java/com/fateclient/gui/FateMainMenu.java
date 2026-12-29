package com.fateclient.gui;

import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraftforge.fml.client.GuiModList;

import java.io.IOException;
import java.util.Random;

/** Tela inicial com ceu roxo animado, estrelas e montanhas em blocos. */
public class FateMainMenu extends GuiScreen {
    private static final String[] ICONS = {"Opcoes", "Packs", "Mods", "Idioma", "Sair"};
    private final int[] stars = new int[240];
    private final int[] hills = new int[128];

    public FateMainMenu() {
        Random random = new Random(7);
        for (int i = 0; i < stars.length; i++) stars[i] = random.nextInt(4096);
        int h = 30;
        for (int i = 0; i < hills.length; i++) {
            h = Math.max(12, Math.min(60, h + random.nextInt(3) * 6 - 6));
            hills[i] = h;
        }
    }

    private void background() {
        drawGradientRect(0, 0, width, height, 0xFF07040F, 0xFF34165C);
        long time = System.currentTimeMillis();
        for (int i = 0; i + 1 < stars.length; i += 2) {
            int x = (int) ((stars[i] + time / (60 + i % 5 * 20)) % (width + 4));
            int y = stars[i + 1] % Math.max(1, height - 50);
            drawRect(x, y, x + 1 + i % 3 / 2, y + 1 + i % 3 / 2, 0x90D8B8FF);
        }
        hillLayer(time / 90, 34, 0xFF1C0F33);
        hillLayer(time / 45, 0, 0xFF0B0614);
    }

    private void hillLayer(long shift, int lift, int color) {
        int offset = (int) (shift % 12);
        int first = (int) (shift / 12 % hills.length) + lift;
        for (int i = 0; i * 12 - offset < width; i++) {
            int h = hills[(first + i) % hills.length] + lift;
            drawRect(i * 12 - offset, height - h, i * 12 - offset + 12, height, color);
        }
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        background();
        int cx = width / 2, y = height / 2 - 44;
        Theme.logo(cx - 34, y - 70, 68);
        Theme.centered("FATE CLIENT", cx, y + 2, 0xFFFFFFFF);
        Theme.button("SINGLEPLAYER", cx - 80, y + 18, 160, 20, mx, my, 0xB0262232);
        Theme.button("MULTIPLAYER", cx - 80, y + 42, 160, 20, mx, my, 0xB0262232);
        Theme.button("FATE MODS", cx - 80, y + 66, 160, 20, mx, my, 0xD0000000 | Theme.accent() & 0xFFFFFF);

        Theme.panel(6, 6, 130, 30, 0xB0262232);
        String user = mc.getSession().getUsername();
        Theme.panel(10, 10, 22, 22, Theme.accent());
        Theme.centered(user.isEmpty() ? "?" : user.substring(0, 1).toUpperCase(), 21, 17, 0xFFFFFFFF);
        Fonts.shadow(user, 38, 12, 0xFFFFFF);
        Fonts.plain("Perfil atual", 38, 23, 0x999999);

        for (int i = 0; i < ICONS.length; i++) {
            Theme.button(ICONS[i], cx - 127 + i * 51, height - 24, 49, 18, mx, my, 0xC0262232);
        }
        Fonts.plain("Fate Client 1.8.9", 4, height - 36, 0x888888);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button != 0) return;
        int cx = width / 2, y = height / 2 - 44;
        GuiScreen next = null;
        if (Theme.inside(mx, my, cx - 80, y + 18, 160, 20)) next = new GuiSelectWorld(this);
        else if (Theme.inside(mx, my, cx - 80, y + 42, 160, 20)) next = new GuiMultiplayer(this);
        else if (Theme.inside(mx, my, cx - 80, y + 66, 160, 20)) next = new ClickGUI(this);
        for (int i = 0; i < ICONS.length; i++) {
            if (!Theme.inside(mx, my, cx - 127 + i * 51, height - 24, 49, 18)) continue;
            if (i == 0) next = new GuiOptions(this, mc.gameSettings);
            else if (i == 1) next = new GuiScreenResourcePacks(this);
            else if (i == 2) next = new GuiModList(this);
            else if (i == 3) next = new GuiLanguage(this, mc.gameSettings, mc.getLanguageManager());
            else mc.shutdown();
        }
        if (next != null) mc.displayGuiScreen(next);
    }

    @Override
    protected void keyTyped(char typed, int code) {}
}
