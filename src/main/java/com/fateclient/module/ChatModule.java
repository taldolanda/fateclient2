package com.fateclient.module;

import com.fateclient.gui.Fonts;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/** Chatting: desenha o chat inteiro com as opcoes abaixo. */
public class ChatModule extends Module {
    private static ChatModule instance;
    private final Setting background = add(Setting.color("Fundo", 0x60000000));
    private final Setting textShadow = add(Setting.toggle("Sombra no texto", true));
    private final Setting modern = add(Setting.toggle("Fonte moderna no chat", true));
    private final Setting stay = add(Setting.toggle("Mensagens nao somem", false));
    private final Setting times = add(Setting.toggle("Mostrar horario", false));
    private final Setting offsetX = add(Setting.number("Posicao X", 0, 0, 600, 2));
    private final Setting offsetY = add(Setting.number("Posicao Y (sobe)", 0, 0, 400, 2));
    private final Setting scale = add(Setting.number("Escala", 1, 0.3, 1, 0.05));
    private final Setting width = add(Setting.number("Largura", 1, 0, 1, 0.05));
    private final Setting height = add(Setting.number("Altura aberto", 1, 0, 1, 0.05));
    private final Setting smooth = add(Setting.toggle("Animacao", true));
    private final Setting scrollbar = add(Setting.toggle("Scrollbar", true));
    private final Setting copy = add(Setting.toggle("Copiar com botao direito", true));
    private final Setting clearKey = add(Setting.key("Tecla limpar chat", 0));
    private long lastMessage;

    public ChatModule() {
        super("Chatting", "Util", true);
        instance = this;
    }

    public static boolean active() { return instance != null && instance.isEnabled(); }

    public static int shiftX() { return active() ? instance.offsetX.asInt() : 0; }

    public static int shiftY() { return active() ? instance.offsetY.asInt() : 0; }

    public static void draw(int counter, List<ChatLine> lines, int scroll, boolean open, int visible,
                            int chatWidth, float chatScale) {
        ChatModule m = instance;
        if (m.mc.gameSettings.chatVisibility == EntityPlayer.EnumChatVisibility.HIDDEN || lines.isEmpty()) return;
        float opacity = m.mc.gameSettings.chatOpacity * 0.9F + 0.1F;
        int w = (int) Math.ceil(chatWidth / chatScale) + 4;
        GlStateManager.pushMatrix();
        GlStateManager.translate(2F, 20F, 0F);
        GlStateManager.scale(chatScale, chatScale, 1F);
        int drawn = 0;
        for (int i = 0; i + scroll < lines.size() && i < visible; i++) {
            ChatLine line = lines.get(i + scroll);
            int age = counter - line.getUpdatedCounter();
            double fade = 1;
            if (!open && !m.stay.isOn()) {
                if (age >= 200) continue;
                fade = Math.max(0, Math.min(1, (1 - age / 200.0) * 10));
                fade *= fade;
            }
            int alpha = (int) (255 * fade * opacity);
            if (alpha <= 3) continue;
            int y = -i * 9;
            int base = m.background.argb();
            int bg = (int) ((base >>> 24) * fade) << 24 | base & 0xFFFFFF;
            if (bg >>> 24 != 0) Gui.drawRect(-2, y - 9, w, y, bg);
            String text = line.getChatComponent().getFormattedText();
            GlStateManager.enableBlend();
            int color = alpha << 24 | 0xFFFFFF;
            // Linhas mais largas na fonte moderna caem na fonte normal para nao passar da caixa
            if (m.modern.isOn() && Fonts.width(text) <= w) Fonts.draw(text, 0, y - 8, color, m.textShadow.isOn());
            else m.mc.fontRendererObj.drawString(text, 0F, y - 8F, color, m.textShadow.isOn());
            drawn++;
        }
        if (open && m.scrollbar.isOn() && lines.size() > drawn && drawn > 0) {
            int total = lines.size() * 9, shown = drawn * 9;
            int top = -(scroll * 9 * shown / total);
            Gui.drawRect(-4, top - shown * shown / total, -3, top, 0xC0AAAAAA);
        }
        GlStateManager.popMatrix();
    }

    private void apply() {
        if (!isEnabled()) return;
        mc.gameSettings.chatScale = (float) scale.get();
        mc.gameSettings.chatWidth = (float) width.get();
        mc.gameSettings.chatHeightFocused = (float) height.get();
        mc.gameSettings.saveOptions();
        if (mc.ingameGUI != null) mc.ingameGUI.getChatGUI().refreshChat();
    }

    @Override
    public void changed(Setting setting) {
        if (setting == scale || setting == width || setting == height) apply();
    }

    @Override
    protected void onEnable() { apply(); }

    @SubscribeEvent
    public void onMessage(ClientChatReceivedEvent event) {
        if (event.type == 2) return;
        lastMessage = System.currentTimeMillis();
        if (isEnabled() && times.isOn()) {
            IChatComponent stamped = new ChatComponentText("\u00a77[" + new SimpleDateFormat("HH:mm").format(new Date()) + "]\u00a7r ");
            stamped.appendSibling(event.message);
            event.message = stamped;
        }
    }

    @SubscribeEvent
    public void onChatRender(RenderGameOverlayEvent.Chat event) {
        if (!isEnabled()) return;
        event.posX += offsetX.asInt();
        event.posY -= offsetY.asInt();
        long age = System.currentTimeMillis() - lastMessage;
        if (smooth.isOn() && age < 150) event.posY += (int) (9 * (150 - age) / 150);
    }

    @SubscribeEvent
    public void onClick(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (!isEnabled() || !copy.isOn() || !(event.gui instanceof GuiChat)) return;
        if (Mouse.getEventButton() != 1 || !Mouse.getEventButtonState()) return;
        IChatComponent part = mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
        if (part != null) GuiScreen.setClipboardString(part.getUnformattedText());
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (isEnabled() && mc.currentScreen == null && Keyboard.getEventKeyState()
                && clearKey.asInt() > 0 && Keyboard.getEventKey() == clearKey.asInt()) {
            mc.ingameGUI.getChatGUI().clearChatMessages();
        }
    }
}
