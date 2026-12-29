package com.fateclient.module;

import com.fateclient.config.ConfigManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

/** FPS Boost: aplica opcoes de video leves e devolve as antigas ao desligar. */
public class LowGraphicsModule extends Module {
    private static LowGraphicsModule instance;
    private final Setting fast = add(Setting.toggle("Graficos rapidos", true));
    private final Setting clouds = add(Setting.toggle("Sem nuvens", true));
    private final Setting particles = add(Setting.toggle("Particulas minimas", true));
    private final Setting light = add(Setting.toggle("Sem iluminacao suave", true));
    private final Setting shadows = add(Setting.toggle("Sem sombras", true));
    private final Setting vsync = add(Setting.toggle("VSync desligado", true));
    private final Setting unlimited = add(Setting.toggle("FPS ilimitado", true));
    private final Setting vbo = add(Setting.toggle("Usar VBOs", true));
    private final Setting rain = add(Setting.toggle("Sem chuva/neve", true));
    private final Setting animations = add(Setting.toggle("Sem texturas animadas", true));
    private final Setting glint = add(Setting.toggle("Sem brilho de encantamento", true));
    private final Setting distance = add(Setting.number("Chunks (0 = manter)", 8, 0, 16, 1));

    private final Setting applied = hidden(Setting.toggle("aplicado", false));
    private final Setting oldFancy = hidden(Setting.toggle("oldFancy", true));
    private final Setting oldClouds = hidden(Setting.number("oldClouds", 2, 0, 2, 1));
    private final Setting oldParticles = hidden(Setting.number("oldParticles", 0, 0, 2, 1));
    private final Setting oldAo = hidden(Setting.number("oldAo", 2, 0, 2, 1));
    private final Setting oldShadows = hidden(Setting.toggle("oldShadows", true));
    private final Setting oldVsync = hidden(Setting.toggle("oldVsync", false));
    private final Setting oldLimit = hidden(Setting.number("oldLimit", 120, 10, 260, 1));
    private final Setting oldVbo = hidden(Setting.toggle("oldVbo", false));
    private final Setting oldDistance = hidden(Setting.number("oldDistance", 8, 2, 32, 1));

    public LowGraphicsModule() {
        super("FPS Boost", "Util", true);
        instance = this;
    }

    public static boolean noRain() { return instance != null && instance.isEnabled() && instance.rain.isOn(); }

    public static boolean noAnimations() { return instance != null && instance.isEnabled() && instance.animations.isOn(); }

    public static boolean noGlint() { return instance != null && instance.isEnabled() && instance.glint.isOn(); }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && isEnabled() && !applied.isOn() && mc.theWorld != null) {
            onEnable();
            ConfigManager.save();
        }
    }

    @Override
    protected void onEnable() {
        if (mc.theWorld == null) return;
        if (!applied.isOn()) {
            oldFancy.set(mc.gameSettings.fancyGraphics ? 1 : 0);
            oldClouds.set(mc.gameSettings.clouds);
            oldParticles.set(mc.gameSettings.particleSetting);
            oldAo.set(mc.gameSettings.ambientOcclusion);
            oldShadows.set(mc.gameSettings.entityShadows ? 1 : 0);
            oldVsync.set(mc.gameSettings.enableVsync ? 1 : 0);
            oldLimit.set(mc.gameSettings.limitFramerate);
            oldVbo.set(mc.gameSettings.useVbo ? 1 : 0);
            oldDistance.set(mc.gameSettings.renderDistanceChunks);
            applied.set(1);
        }
        mc.gameSettings.fancyGraphics = !fast.isOn() && oldFancy.isOn();
        mc.gameSettings.clouds = clouds.isOn() ? 0 : oldClouds.asInt();
        mc.gameSettings.particleSetting = particles.isOn() ? 2 : oldParticles.asInt();
        mc.gameSettings.ambientOcclusion = light.isOn() ? 0 : oldAo.asInt();
        mc.gameSettings.entityShadows = !shadows.isOn() && oldShadows.isOn();
        mc.gameSettings.enableVsync = !vsync.isOn() && oldVsync.isOn();
        mc.gameSettings.limitFramerate = unlimited.isOn() ? 260 : oldLimit.asInt();
        mc.gameSettings.useVbo = vbo.isOn() || oldVbo.isOn();
        mc.gameSettings.renderDistanceChunks = distance.asInt() > 1 ? distance.asInt() : oldDistance.asInt();
        commit();
    }

    @Override
    protected void onDisable() {
        if (!applied.isOn()) return;
        mc.gameSettings.fancyGraphics = oldFancy.isOn();
        mc.gameSettings.clouds = oldClouds.asInt();
        mc.gameSettings.particleSetting = oldParticles.asInt();
        mc.gameSettings.ambientOcclusion = oldAo.asInt();
        mc.gameSettings.entityShadows = oldShadows.isOn();
        mc.gameSettings.enableVsync = oldVsync.isOn();
        mc.gameSettings.limitFramerate = oldLimit.asInt();
        mc.gameSettings.useVbo = oldVbo.isOn();
        mc.gameSettings.renderDistanceChunks = oldDistance.asInt();
        applied.set(0);
        commit();
    }

    private void commit() {
        Display.setVSyncEnabled(mc.gameSettings.enableVsync);
        mc.gameSettings.saveOptions();
        if (mc.theWorld != null) mc.renderGlobal.loadRenderers();
    }

    @Override
    public void changed(Setting setting) {
        // Os tres abaixo sao lidos direto pelos mixins; o resto precisa ser reaplicado
        if (isEnabled() && applied.isOn() && setting != rain && setting != animations && setting != glint && !setting.hidden) onEnable();
    }
}
