package com.fateclient.module;

import net.minecraft.client.network.NetworkPlayerInfo;

public class PingModule extends TextModule {
    private final Setting dynamic = add(Setting.toggle("Cor por latencia", true));
    private final Setting good = add(Setting.number("Verde ate (ms)", 80, 20, 200, 5));
    private final Setting medium = add(Setting.number("Amarelo ate (ms)", 150, 50, 400, 10));
    private int ping = -1;

    public PingModule() { super("Ping", true, 36, "", " ms"); }

    @Override
    protected String value() {
        ping = -1;
        if (mc.thePlayer != null && mc.getNetHandler() != null) {
            NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        return ping < 0 ? "--" : String.valueOf(ping);
    }

    @Override
    protected int color() {
        if (!dynamic.isOn() || ping < 0) return textColor.argb();
        if (ping <= good.asInt()) return 0xFF55FF55;
        return ping <= medium.asInt() ? 0xFFFFFF55 : 0xFFFF5555;
    }
}
