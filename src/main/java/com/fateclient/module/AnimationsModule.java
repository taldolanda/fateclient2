package com.fateclient.module;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Animacoes no estilo 1.7 e ajuste do item na mao. Somente visual. */
public class AnimationsModule extends Module {
    private static AnimationsModule instance;
    private final Setting blockhit = add(Setting.toggle("Blockhit / arco / comida 1.7", true));
    private final Setting useSwing = add(Setting.toggle("Bater usando item", true));
    private final Setting armor = add(Setting.toggle("Armadura vermelha no dano", true));
    private final Setting sneak = add(Setting.toggle("Agachar suave", true));
    private final Setting rod = add(Setting.toggle("Vara 1.7", true));
    private final Setting x = add(Setting.number("Item X", 0, -0.5, 0.5, 0.02));
    private final Setting y = add(Setting.number("Item Y", 0, -0.5, 0.5, 0.02));
    private final Setting z = add(Setting.number("Item Z", 0, -0.5, 0.5, 0.02));
    private final Setting size = add(Setting.number("Item escala", 1, 0.4, 1.6, 0.05));
    private float eye = 1.62F;
    private long last;

    public AnimationsModule() {
        super("Animacoes 1.7", "Visual", true);
        instance = this;
    }

    private static boolean on() { return instance != null && instance.isEnabled(); }

    public static float swing(float vanilla) {
        if (!on() || !instance.blockhit.isOn() || vanilla != 0F) return vanilla;
        if (instance.mc.thePlayer == null || instance.mc.thePlayer.getItemInUseCount() <= 0) return vanilla;
        return instance.mc.thePlayer.getSwingProgress(Frame.partialTicks);
    }

    public static boolean redArmor() { return on() && instance.armor.isOn(); }

    public static void beforeItem() {
        if (on()) GlStateManager.translate(instance.x.get(), instance.y.get(), instance.z.get());
    }

    public static void afterItem() {
        if (!on()) return;
        double s = instance.size.get();
        GlStateManager.scale(s, s, s);
        ItemStack held = instance.mc.thePlayer == null ? null : instance.mc.thePlayer.getHeldItem();
        Item item = held == null ? null : held.getItem();
        if (instance.rod.isOn() && item instanceof ItemFishingRod) {
            GlStateManager.translate(0.08F, -0.03F, -0.33F);
            GlStateManager.scale(0.93F, 0.93F, 0.93F);
        }
    }

    public static float eyeHeight(float target) {
        if (!on() || !instance.sneak.isOn()) return target;
        long now = System.currentTimeMillis();
        float step = Math.min(1F, (now - instance.last) / 60F);
        instance.last = now;
        instance.eye += (target - instance.eye) * step;
        return instance.eye;
    }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) Frame.partialTicks = event.renderTickTime;
    }

    // Mostra o braco batendo enquanto usa item, mirando em bloco (nao envia nada ao servidor)
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isEnabled() || !useSwing.isOn() || mc.thePlayer == null) return;
        if (mc.currentScreen != null || !mc.thePlayer.isUsingItem() || !mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        if (!mc.thePlayer.isSwingInProgress || mc.thePlayer.swingProgressInt >= 3 || mc.thePlayer.swingProgressInt < 0) {
            mc.thePlayer.swingProgressInt = -1;
            mc.thePlayer.isSwingInProgress = true;
        }
    }

    private static final class Frame {
        static float partialTicks;
    }
}
