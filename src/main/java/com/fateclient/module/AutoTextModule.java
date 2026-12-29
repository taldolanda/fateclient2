package com.fateclient.module;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/** Uma tecla envia UMA mensagem, com intervalo minimo entre envios. */
public class AutoTextModule extends Module {
    private static final int SLOTS = 6;
    private final Setting cooldown = add(Setting.number("Cooldown (s)", 3, 1, 30, 0.5));
    private final Setting[] keys = new Setting[SLOTS];
    private final Setting[] texts = new Setting[SLOTS];
    private long lastSend;

    public AutoTextModule() {
        super("Auto Text", "Util", false);
        for (int i = 0; i < SLOTS; i++) {
            keys[i] = add(Setting.key("Tecla " + (i + 1), 0));
            texts[i] = add(Setting.text("Texto " + (i + 1), ""));
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!isEnabled() || mc.currentScreen != null || mc.thePlayer == null) return;
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) return;
        int code = Keyboard.getEventKey();
        long now = System.currentTimeMillis();
        if (code <= 0 || now - lastSend < cooldown.get() * 1000) return;
        for (int i = 0; i < SLOTS; i++) {
            String message = texts[i].str().trim();
            if (keys[i].asInt() != code || message.isEmpty()) continue;
            mc.thePlayer.sendChatMessage(message.length() > 100 ? message.substring(0, 100) : message);
            lastSend = now;
            return;
        }
    }
}
