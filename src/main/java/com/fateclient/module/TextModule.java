package com.fateclient.module;

import com.fateclient.gui.Fonts;
/** HUD de uma linha com prefixo e sufixo. O texto e refeito no maximo 10x por segundo. */
public abstract class TextModule extends HudModule {
    private final Setting prefix, suffix;
    private String cached = "";
    private int cachedWidth;
    private long nextUpdate;

    protected TextModule(String name, boolean enabled, int y, String before, String after) {
        super(name, enabled, 4, y);
        prefix = add(Setting.text("Prefixo", before));
        suffix = add(Setting.text("Sufixo", after));
    }

    protected abstract String value();

    protected int color() { return textColor.argb(); }

    private void refresh() {
        long now = System.currentTimeMillis();
        if (now < nextUpdate) return;
        nextUpdate = now + 100;
        String s = prefix.str() + value() + suffix.str();
        if (!s.equals(cached)) {
            cached = s;
            cachedWidth = Fonts.width(s);
        }
    }

    @Override
    public void changed(Setting setting) { nextUpdate = 0; }

    @Override
    protected int contentWidth() {
        refresh();
        return cachedWidth + 6;
    }

    @Override
    protected int contentHeight() { return 13; }

    @Override
    protected void drawContent() { text(cached, 3, 3, color()); }
}
