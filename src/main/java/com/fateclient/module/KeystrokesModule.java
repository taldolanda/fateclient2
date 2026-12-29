package com.fateclient.module;

import com.fateclient.gui.Fonts;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeystrokesModule extends HudModule {
    private final Setting mouse = add(Setting.toggle("Mostrar mouse", true));
    private final Setting space = add(Setting.toggle("Mostrar espaco", true));
    private final Setting cps = add(Setting.toggle("CPS no mouse", true));
    private final Setting pressed = add(Setting.color("Cor pressionada", 0xC09B30FF));
    private final Setting size = add(Setting.number("Tamanho da tecla", 20, 14, 32, 1));
    private final Setting gap = add(Setting.number("Espacamento", 2, 0, 6, 1));

    public KeystrokesModule() {
        super("Keystrokes", true, 4, 124);
    }

    private static boolean down(KeyBinding key) {
        int code = key.getKeyCode();
        if (code < 0) return Mouse.isButtonDown(code + 100);
        return code > 0 && Keyboard.isKeyDown(code);
    }

    @Override
    protected int contentWidth() { return size.asInt() * 3 + gap.asInt() * 2; }

    @Override
    protected int contentHeight() {
        int s = size.asInt(), g = gap.asInt(), h = s * 2 + g;
        if (mouse.isOn()) h += s + g;
        if (space.isOn()) h += s / 2 + g;
        return h;
    }

    // O fundo vale por tecla, nao para a area toda
    @Override
    public void render() {
        int saved = background.argb();
        boolean savedBorder = border.isOn();
        background.set(0);
        border.set(0);
        keyColor = saved;
        keyBorder = savedBorder;
        super.render();
        background.set(saved & 0xFFFFFFFFL);
        border.set(savedBorder ? 1 : 0);
    }

    private int keyColor;
    private boolean keyBorder;

    @Override
    protected void drawContent() {
        boolean live = mc.currentScreen == null;
        int s = size.asInt(), g = gap.asInt();
        KeyBinding forward = mc.gameSettings.keyBindForward;
        key("W", s + g, 0, s, s, live && down(forward));
        key("A", 0, s + g, s, s, live && down(mc.gameSettings.keyBindLeft));
        key("S", s + g, s + g, s, s, live && down(mc.gameSettings.keyBindBack));
        key("D", (s + g) * 2, s + g, s, s, live && down(mc.gameSettings.keyBindRight));
        int y = (s + g) * 2;
        if (mouse.isOn()) {
            int w = (contentWidth() - g) / 2;
            String left = cps.isOn() ? "L " + CpsModule.cps(true) : "LMB";
            String right = cps.isOn() ? "R " + CpsModule.cps(false) : "RMB";
            key(left, 0, y, w, s, live && down(mc.gameSettings.keyBindAttack));
            key(right, w + g, y, contentWidth() - w - g, s, live && down(mc.gameSettings.keyBindUseItem));
            y += s + g;
        }
        if (space.isOn()) key("___", 0, y, contentWidth(), s / 2, live && down(mc.gameSettings.keyBindJump));
    }

    private void key(String label, int x, int y, int w, int h, boolean isDown) {
        box(x, y, w, h, isDown ? pressed.argb() : keyColor);
        if (keyBorder) outline(x, y, w, h, borderColor.argb());
        text(label, x + (w - Fonts.width(label)) / 2, y + (h - 8) / 2, textColor.argb());
    }
}
