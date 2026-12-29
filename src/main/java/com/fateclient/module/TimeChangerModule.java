package com.fateclient.module;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Muda so o ceu que VOCE ve. O servidor nao e afetado. */
public class TimeChangerModule extends Module {
    private final Setting mode = add(Setting.choice("Horario", 0, "Dia", "Meio-dia", "Por do sol", "Meia-noite", "Personalizado", "Ciclo"));
    private final Setting custom = add(Setting.number("Personalizado", 6000, 0, 24000, 250));
    private final Setting speed = add(Setting.number("Velocidade do ciclo", 5, 1, 100, 1));

    public TimeChangerModule() { super("Time Changer", "Visual", false); }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !isEnabled() || mc.theWorld == null) return;
        long time;
        switch (mode.asInt()) {
            case 0: time = 1000; break;
            case 1: time = 6000; break;
            case 2: time = 12500; break;
            case 3: time = 18000; break;
            case 4: time = custom.asInt(); break;
            default: time = (long) (System.currentTimeMillis() / 50.0 * speed.get()) % 24000; break;
        }
        mc.theWorld.setWorldTime(time);
    }
}
