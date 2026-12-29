package com.fateclient.module;

import net.minecraft.client.Minecraft;

public class FpsModule extends TextModule {
    public FpsModule() { super("FPS", true, 4, "", " FPS"); }

    @Override
    protected String value() { return String.valueOf(Minecraft.getDebugFPS()); }
}
