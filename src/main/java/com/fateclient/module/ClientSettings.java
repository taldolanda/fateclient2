package com.fateclient.module;

/** Opcoes gerais do client (aba Configuracoes). */
public class ClientSettings extends Module {
    public static ClientSettings instance;
    public final Setting accent = add(Setting.color("Cor de destaque", 0xFF9B30FF));
    public final Setting customMenu = add(Setting.toggle("Menu inicial Fate", true));

    public final Setting modernFont = add(Setting.toggle("Fonte moderna", true));

    public ClientSettings() {
        super("Fate Client", "Client", true);
        instance = this;
    }
}
