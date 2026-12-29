package com.fateclient.module;

import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CpsModule extends TextModule {
    // Buffers circulares estaticos: o Keystrokes usa os mesmos cliques
    private static final long[] LEFT = new long[64];
    private static final long[] RIGHT = new long[64];
    private static int leftIndex, rightIndex;

    private final Setting format = add(Setting.text("Formato", "LMB: {l} | RMB: {r}"));

    public CpsModule() { super("CPS", true, 20, "", ""); }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) LEFT[leftIndex++ & 63] = System.currentTimeMillis();
        else if (event.button == 1) RIGHT[rightIndex++ & 63] = System.currentTimeMillis();
    }

    public static int cps(boolean left) {
        long now = System.currentTimeMillis();
        int total = 0;
        for (long time : left ? LEFT : RIGHT) if (now - time < 1000) total++;
        return total;
    }

    @Override
    protected String value() {
        return format.str().replace("{l}", String.valueOf(cps(true))).replace("{r}", String.valueOf(cps(false)));
    }
}
