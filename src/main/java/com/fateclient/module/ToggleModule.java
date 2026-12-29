package com.fateclient.module;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ToggleModule extends TextModule {
    private final Setting sprint = add(Setting.toggle("Toggle Sprint", true));
    private final Setting sneak = add(Setting.toggle("Toggle Sneak", false));
    private final Setting sprintText = add(Setting.text("Texto sprint", "[Sprint: ON]"));
    private final Setting sneakText = add(Setting.text("Texto sneak", "[Sneak: ON]"));
    private final Setting offText = add(Setting.text("Texto desligado", "[Sprint: OFF]"));
    private boolean sprinting, sneaking;

    public ToggleModule() { super("Toggle Sprint", true, 84, "", ""); }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) pressed(Keyboard.getEventKey());
    }

    @SubscribeEvent
    public void onMouse(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButtonState()) pressed(Mouse.getEventButton() - 100);
    }

    private void pressed(int code) {
        if (!isEnabled() || mc.currentScreen != null || code == 0) return;
        if (sprint.isOn() && code == mc.gameSettings.keyBindSprint.getKeyCode()) {
            sprinting = !sprinting;
            if (!sprinting) KeyBinding.setKeyBindState(code, false);
        }
        if (sneak.isOn() && code == mc.gameSettings.keyBindSneak.getKeyCode()) {
            sneaking = !sneaking;
            if (!sneaking) KeyBinding.setKeyBindState(code, false);
        }
    }

    // Roda antes da leitura de movimento do jogador. Com GUI aberta nao forca nada.
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player != mc.thePlayer) return;
        if (!isEnabled() || mc.currentScreen != null) return;
        if (sprinting && sprint.isOn()) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
        if (sneaking && sneak.isOn()) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
    }

    @Override
    protected void onDisable() {
        if (sprinting) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
        if (sneaking) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        sprinting = sneaking = false;
    }

    @Override
    protected String value() {
        if (sneaking && sneak.isOn()) return sneakText.str();
        return sprinting && sprint.isOn() ? sprintText.str() : offText.str();
    }
}
