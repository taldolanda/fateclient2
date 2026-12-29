package com.fateclient.gui;

import com.fateclient.config.ConfigManager;
import com.fateclient.module.Module;
import com.fateclient.module.Setting;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Janela de opcoes de um mod. Cores abrem 4 barras: R, G, B e opacidade. */
public class SettingsScreen extends GuiScreen {
    private static final int W = 260, H = 210, ROW = 18, VISIBLE = 8;
    private static final String[] CHANNELS = {"Vermelho", "Verde", "Azul", "Opacidade"};
    private static final int[] SHIFTS = {16, 8, 0, 24};

    private static final class Row {
        final Setting setting;
        final int channel;

        Row(Setting setting, int channel) {
            this.setting = setting;
            this.channel = channel;
        }
    }

    private final GuiScreen parent;
    private final Module module;
    private Setting expanded, typing, binding;
    private Row dragging;
    private int scroll;

    public SettingsScreen(GuiScreen parent, Module module) {
        this.parent = parent;
        this.module = module;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void initGui() { Keyboard.enableRepeatEvents(true); }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<Row>();
        for (Setting s : module.settings) {
            if (s.hidden) continue;
            rows.add(new Row(s, -1));
            if (s == expanded) for (int i = 0; i < 4; i++) rows.add(new Row(s, i));
        }
        return rows;
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawDefaultBackground();
        int x = left(), y = top();
        Theme.panel(x, y, W, H, 0xF0121018);
        drawRect(x, y + 24, x + W, y + 25, Theme.accent());
        Fonts.shadow(module.name, x + 8, y + 8, 0xFFFFFF);
        Theme.button("Voltar", x + W - 52, y + 4, 46, 16, mx, my, 0xFF262232);

        List<Row> rows = rows();
        for (int i = 0; i < VISIBLE && scroll + i < rows.size(); i++) {
            drawRow(rows.get(scroll + i), x + 8, y + 30 + i * ROW);
        }
        if (rows.size() > VISIBLE) Fonts.plain("role para ver mais", x + 8, y + H - 16, 0x777777);
        Theme.button("Resetar padrao", x + W - 98, y + H - 22, 90, 16, mx, my, 0xFF262232);
    }

    private void drawRow(Row row, int x, int y) {
        Setting s = row.setting;
        if (row.channel >= 0) {
            int value = s.argb() >>> SHIFTS[row.channel] & 255;
            Fonts.plain("  " + CHANNELS[row.channel] + " " + value, x, y + 4, 0xBBBBBB);
            bar(x + 120, y, value / 255.0);
            return;
        }
        Fonts.plain(s.name, x, y + 4, 0xFFFFFF);
        int vx = x + 120;
        switch (s.type) {
            case BOOL:
                Theme.panel(vx, y + 1, 124, 14, s.isOn() ? 0xFF2E9E5B : 0xFFA83244);
                Theme.centered(s.isOn() ? "ON" : "OFF", vx + 62, y + 4, 0xFFFFFFFF);
                break;
            case NUMBER:
                bar(vx, y, (s.get() - s.min) / (s.max - s.min));
                String value = s.step >= 1 ? String.valueOf(s.asInt()) : String.format(Locale.US, "%.2f", s.get());
                Theme.centered(value, vx + 62, y + 4, 0xFFFFFFFF);
                break;
            case COLOR:
                drawRect(vx, y + 1, vx + 124, y + 15, 0xFF808080);
                drawRect(vx, y + 1, vx + 124, y + 15, s.argb());
                Theme.centered(s == expanded ? "fechar" : "editar", vx + 62, y + 4, 0xFFFFFFFF);
                break;
            case TEXT:
                Theme.panel(vx, y + 1, 124, 14, s == typing ? 0xFF453C62 : 0xFF262232);
                String shown = s.str();
                while (Fonts.width(shown) > 112) shown = shown.substring(1);
                if (s == typing && System.currentTimeMillis() / 500 % 2 == 0) shown += "_";
                Fonts.plain(shown, vx + 4, y + 4, 0xFFFFFF);
                break;
            case KEY:
                int code = s.asInt();
                String name = s == binding ? "aperte uma tecla..." : code > 0 ? Keyboard.getKeyName(code) : "NENHUMA";
                Theme.panel(vx, y + 1, 124, 14, 0xFF262232);
                Theme.centered(name, vx + 62, y + 4, 0xFFFFFFFF);
                break;
            default:
                Theme.panel(vx, y + 1, 124, 14, 0xFF262232);
                Theme.centered("< " + s.selected() + " >", vx + 62, y + 4, 0xFFFFFFFF);
                break;
        }
    }

    private void bar(int x, int y, double fill) {
        Theme.panel(x, y + 1, 124, 14, 0xFF262232);
        drawRect(x + 2, y + 3, x + 2 + (int) (120 * Math.max(0, Math.min(1, fill))), y + 13, Theme.accent());
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button != 0) return;
        int x = left(), y = top();
        typing = null;
        binding = null;
        if (Theme.inside(mx, my, x + W - 52, y + 4, 46, 16)) {
            mc.displayGuiScreen(parent);
            return;
        }
        if (Theme.inside(mx, my, x + W - 98, y + H - 22, 90, 16)) {
            module.reset();
            return;
        }
        List<Row> rows = rows();
        for (int i = 0; i < VISIBLE && scroll + i < rows.size(); i++) {
            if (!Theme.inside(mx, my, x + 128, y + 30 + i * ROW, 124, 16)) continue;
            Row row = rows.get(scroll + i);
            Setting s = row.setting;
            if (row.channel >= 0 || s.type == Setting.Type.NUMBER) {
                dragging = row;
                slide(mx);
                return;
            }
            if (s.type == Setting.Type.BOOL) s.set(s.isOn() ? 0 : 1);
            else if (s.type == Setting.Type.CHOICE) s.set((s.asInt() + 1) % s.options.length);
            else if (s.type == Setting.Type.COLOR) expanded = expanded == s ? null : s;
            else if (s.type == Setting.Type.TEXT) typing = s;
            else binding = s;
            module.changed(s);
            return;
        }
    }

    private void slide(int mx) {
        double f = Math.max(0, Math.min(1, (mx - left() - 130) / 120.0));
        Setting s = dragging.setting;
        if (dragging.channel < 0) {
            s.set(s.min + f * (s.max - s.min));
        } else {
            int shift = SHIFTS[dragging.channel];
            int color = s.argb() & ~(255 << shift) | (int) Math.round(f * 255) << shift;
            s.set(color & 0xFFFFFFFFL);
        }
        module.changed(s);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging != null) slide(mx);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) { dragging = null; }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll = Math.max(0, Math.min(Math.max(0, rows().size() - VISIBLE), scroll + (wheel < 0 ? 1 : -1)));
    }

    @Override
    protected void keyTyped(char typed, int code) throws IOException {
        if (binding != null) {
            binding.set(code == Keyboard.KEY_ESCAPE ? 0 : code);
            binding = null;
        } else if (typing != null) {
            String value = typing.str();
            if (code == Keyboard.KEY_ESCAPE || code == Keyboard.KEY_RETURN) {
                typing = null;
                return;
            }
            if (code == Keyboard.KEY_BACK) {
                if (!value.isEmpty()) value = value.substring(0, value.length() - 1);
            } else if (isKeyComboCtrlV(code)) {
                value += ChatAllowedCharacters.filterAllowedCharacters(getClipboardString());
            } else if (ChatAllowedCharacters.isAllowedCharacter(typed)) {
                value += typed;
            }
            if (value.length() > 100) value = value.substring(0, 100);
            typing.setText(value);
            module.changed(typing);
        } else if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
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
