package com.fateclient.module;

import com.fateclient.gui.Fonts;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.ResourcePackRepository;

import java.util.List;

public class PackDisplayModule extends HudModule {
    private final Setting icon = add(Setting.toggle("Mostrar icone", true));
    private final Setting maxLength = add(Setting.number("Max. caracteres", 24, 6, 60, 1));
    private final Setting format = add(Setting.text("Formato", "Pack: {nome}"));

    public PackDisplayModule() { super("Pack Display", false, 4, 100); }

    /** O ultimo pack da lista tem prioridade. */
    private ResourcePackRepository.Entry top() {
        List<ResourcePackRepository.Entry> packs = mc.getResourcePackRepository().getRepositoryEntries();
        return packs.isEmpty() ? null : packs.get(packs.size() - 1);
    }

    private String label() {
        ResourcePackRepository.Entry pack = top();
        String name = pack == null ? "Padrao" : pack.getResourcePackName().replaceAll("\u00a7.", "").replace(".zip", "");
        int max = maxLength.asInt();
        if (name.length() > max) name = name.substring(0, max) + "...";
        return format.str().replace("{nome}", name);
    }

    private int iconSpace() { return icon.isOn() && top() != null ? 18 : 0; }

    @Override
    protected int contentWidth() { return Fonts.width(label()) + 6 + iconSpace(); }

    @Override
    protected int contentHeight() { return 20; }

    @Override
    protected void drawContent() {
        int space = iconSpace();
        if (space > 0) {
            GlStateManager.color(1F, 1F, 1F, 1F);
            top().bindTexturePackIcon(mc.getTextureManager());
            Gui.drawModalRectWithCustomSizedTexture(2, 2, 0, 0, 16, 16, 16, 16);
        }
        text(label(), 3 + space, 6, textColor.argb());
    }
}
