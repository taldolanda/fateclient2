package com.fateclient;

import com.fateclient.config.ConfigManager;
import com.fateclient.gui.ClickGUI;
import com.fateclient.gui.FateMainMenu;
import com.fateclient.hud.HudManager;
import com.fateclient.module.*;
import com.fateclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

@Mod(modid = "fateclient", name = "Fate Client", version = "1.0.0", clientSideOnly = true)
public class ClientMod {
    /** Mods que aparecem no menu. */
    public static final List<Module> MODULES = new ArrayList<Module>();
    /** MODULES + opcoes do client (salvos no config). */
    public static final List<Module> ALL = new ArrayList<Module>();

    private final KeyBinding menuKey = new KeyBinding("Abrir Fate Client", Keyboard.KEY_RSHIFT, "Fate Client");

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        CombatTracker tracker = new CombatTracker();
        Module[] modules = {
                new CpsModule(), new FpsModule(), new PingModule(), new ComboModule(tracker),
                new ReachModule(tracker), new ToggleModule(), new KeystrokesModule(), new PackDisplayModule(),
                new SidebarModule(), new CrosshairModule(), new MotionBlurModule(), new HurtCamModule(),
                new DamageTintModule(), new BlockOverlayModule(), new TimeChangerModule(), new ChatModule(),
                new AutoTextModule(), new PerspectiveModule(), new CullingModule(), new LowGraphicsModule(),
                new BossBarModule(), new AnimationsModule()
        };
        for (Module module : modules) MODULES.add(module);
        ALL.addAll(MODULES);
        ALL.add(new ClientSettings());
        ConfigManager.load("config");

        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(tracker);
        MinecraftForge.EVENT_BUS.register(new HudManager());
        for (Module module : MODULES) MinecraftForge.EVENT_BUS.register(module);

        Display.setTitle("Fate Client 1.8.9");
        setWindowIcon();
    }

    private static void setWindowIcon() {
        try (InputStream in = ClientMod.class.getResourceAsStream("/assets/fateclient/textures/logo.png")) {
            BufferedImage logo = ImageIO.read(in);
            Display.setIcon(new ByteBuffer[]{scaled(logo, 16), scaled(logo, 32), scaled(logo, 128)});
        } catch (Exception e) {
            // O icone e so enfeite
            e.printStackTrace();
        }
    }

    private static ByteBuffer scaled(BufferedImage source, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, size, size, null);
        g.dispose();
        ByteBuffer buffer = ByteBuffer.allocateDirect(size * size * 4);
        for (int argb : image.getRGB(0, 0, size, size, null, 0, size)) {
            buffer.putInt(argb << 8 | argb >>> 24);
        }
        buffer.flip();
        return buffer;
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (menuKey.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new ClickGUI());
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu && ClientSettings.instance.customMenu.isOn()) {
            event.gui = new FateMainMenu();
        }
    }
}
