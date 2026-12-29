package com.fateclient.module;

import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * Camera livre. Os mixins trocam somente os angulos da CAMERA: a rotacao do
 * jogador (mira, movimento e o que o servidor recebe) nao e alterada.
 */
public class PerspectiveModule extends Module {
    private static PerspectiveModule instance;
    private final Setting key = add(Setting.key("Tecla", Keyboard.KEY_F));
    private final Setting hold = add(Setting.toggle("Segurar tecla", true));
    private final Setting invert = add(Setting.toggle("Inverter Y", false));
    private boolean active, wasDown;
    private int previousView;
    private float yaw, pitch;

    public PerspectiveModule() {
        super("Perspective", "Util", false);
        instance = this;
    }

    public static boolean active() { return instance != null && instance.active; }

    public static float yaw(Entity e, float real) { return active() && e == instance.mc.thePlayer ? instance.yaw : real; }

    public static float pitch(Entity e, float real) { return active() && e == instance.mc.thePlayer ? instance.pitch : real; }

    public static float cameraYaw() { return instance.yaw; }

    public static float cameraPitch() { return instance.pitch; }

    /** Recebe o movimento do mouse no lugar do jogador. */
    public static void turn(float dx, float dy) {
        instance.yaw += dx * 0.15F;
        float change = dy * 0.15F * (instance.invert.isOn() ? 1 : -1);
        instance.pitch = Math.max(-90F, Math.min(90F, instance.pitch + change));
        instance.mc.renderGlobal.setDisplayListEntitiesDirty();
    }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) {
            stop();
            return;
        }
        boolean down = key.asInt() > 0 && mc.currentScreen == null && Keyboard.isKeyDown(key.asInt());
        boolean want = hold.isOn() ? down : (down && !wasDown) != active;
        wasDown = down;
        if (!isEnabled() || mc.currentScreen != null) want = false;
        if (want && !active) {
            yaw = mc.thePlayer.rotationYaw;
            pitch = mc.thePlayer.rotationPitch;
            previousView = mc.gameSettings.thirdPersonView;
            mc.gameSettings.thirdPersonView = 1;
            active = true;
        } else if (!want) {
            stop();
        }
    }

    private void stop() {
        if (!active) return;
        active = false;
        mc.gameSettings.thirdPersonView = previousView;
        mc.renderGlobal.setDisplayListEntitiesDirty();
    }
}
