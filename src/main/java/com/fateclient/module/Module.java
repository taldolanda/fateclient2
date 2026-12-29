package com.fateclient.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected final Minecraft mc = Minecraft.getMinecraft();
    public final String name, category;
    public final List<Setting> settings = new ArrayList<Setting>();
    private final boolean enabledByDefault;
    private boolean enabled;

    protected Module(String name, String category, boolean enabledByDefault) {
        this.name = name;
        this.category = category;
        this.enabled = this.enabledByDefault = enabledByDefault;
    }

    protected Setting add(Setting setting) {
        settings.add(setting);
        return setting;
    }

    protected Setting hidden(Setting setting) {
        setting.hidden = true;
        return add(setting);
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    /** Usado pelo config: muda o estado sem disparar efeitos. */
    public void restoreEnabled(boolean value) { enabled = value; }

    public void reset() {
        setEnabled(enabledByDefault);
        for (Setting s : settings) if (!s.hidden) {
            s.reset();
            changed(s);
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}
    /** Chamado quando uma opcao muda pelo menu. */
    public void changed(Setting setting) {}
}
