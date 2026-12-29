package com.fateclient.module;

import com.fateclient.gui.Fonts;
import com.fateclient.gui.Theme;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Substitui a barra de boss. */
public class BossBarModule extends HudModule {
    private final Setting hide = add(Setting.toggle("Ocultar boss bar", false));
    private final Setting showName = add(Setting.toggle("Mostrar nome", true));
    private final Setting showBar = add(Setting.toggle("Mostrar barra", true));
    private final Setting percent = add(Setting.toggle("Mostrar porcentagem", false));
    private final Setting barWidth = add(Setting.number("Largura", 182, 60, 300, 2));
    private final Setting barHeight = add(Setting.number("Altura", 5, 2, 12, 1));
    private final Setting fill = add(Setting.color("Cor da barra", 0xFF9B30FF));
    private boolean live;

    public BossBarModule() {
        super("Boss Bar", true, -1, 2);
        external = true;
        background.set(0);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.BOSSHEALTH || !isEnabled()) return;
        event.setCanceled(true);
        if (BossStatus.bossName == null || BossStatus.statusBarTime <= 0) return;
        BossStatus.statusBarTime--;
        if (hide.isOn()) return;
        live = true;
        render();
        live = false;
    }

    private String label() {
        String name = live ? BossStatus.bossName : "Nome do boss";
        if (percent.isOn()) name += " " + Math.round((live ? BossStatus.healthScale : 0.7F) * 100) + "%";
        return showName.isOn() ? name : "";
    }

    @Override
    protected int autoX(ScaledResolution res) { return (res.getScaledWidth() - width()) / 2; }

    @Override
    protected int contentWidth() {
        return Math.max(showBar.isOn() ? barWidth.asInt() : 0, Fonts.width(label())) + 4;
    }

    @Override
    protected int contentHeight() {
        return 2 + (showName.isOn() ? 11 : 0) + (showBar.isOn() ? barHeight.asInt() + 2 : 0);
    }

    @Override
    protected void drawContent() {
        int w = contentWidth(), y = 2;
        if (showName.isOn()) {
            String s = label();
            text(s, (w - Fonts.width(s)) / 2, y, textColor.argb());
            y += 11;
        }
        if (showBar.isOn()) {
            int bw = barWidth.asInt(), bh = barHeight.asInt(), x = (w - bw) / 2;
            float health = Math.max(0F, Math.min(1F, live ? BossStatus.healthScale : 0.7F));
            Theme.round(x, y, bw, bh, bh / 2F, 0xB0000000);
            if (health > 0) Theme.round(x, y, bw * health, bh, bh / 2F, fill.argb());
        }
    }
}
