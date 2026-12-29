package com.fateclient.module;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class BlockOverlayModule extends Module {
    private final Setting outline = add(Setting.toggle("Contorno", true));
    private final Setting lineColor = add(Setting.color("Cor da linha", 0xFF9B30FF));
    private final Setting lineWidth = add(Setting.number("Espessura", 2, 1, 8, 0.5));
    private final Setting fill = add(Setting.toggle("Preencher", true));
    private final Setting fillColor = add(Setting.color("Cor do preenchimento", 0x409B30FF));

    public BlockOverlayModule() { super("Block Overlay", "Visual", false); }

    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent event) {
        if (!isEnabled() || event.target == null
                || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        BlockPos pos = event.target.getBlockPos();
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        if (block.getMaterial() == Material.air) return;
        event.setCanceled(true);

        EntityPlayer p = event.player;
        float pt = event.partialTicks;
        double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt;
        double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt;
        double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt;
        block.setBlockBoundsBasedOnState(mc.theWorld, pos);
        AxisAlignedBB box = block.getSelectedBoundingBox(mc.theWorld, pos).expand(0.002, 0.002, 0.002).offset(-x, -y, -z);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        if (fill.isOn()) faces(box, fillColor.argb());
        if (outline.isOn()) {
            GL11.glLineWidth((float) lineWidth.get());
            edges(box, lineColor.argb());
            GL11.glLineWidth(1F);
        }
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private static void v(WorldRenderer w, double x, double y, double z, int c) {
        w.pos(x, y, z).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).endVertex();
    }

    private static void faces(AxisAlignedBB b, int c) {
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getWorldRenderer();
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 2; i++) {
            v(w, xs[i], ys[0], zs[0], c); v(w, xs[i], ys[1], zs[0], c); v(w, xs[i], ys[1], zs[1], c); v(w, xs[i], ys[0], zs[1], c);
            v(w, xs[0], ys[i], zs[0], c); v(w, xs[1], ys[i], zs[0], c); v(w, xs[1], ys[i], zs[1], c); v(w, xs[0], ys[i], zs[1], c);
            v(w, xs[0], ys[0], zs[i], c); v(w, xs[1], ys[0], zs[i], c); v(w, xs[1], ys[1], zs[i], c); v(w, xs[0], ys[1], zs[i], c);
        }
        t.draw();
    }

    private static void edges(AxisAlignedBB b, int c) {
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getWorldRenderer();
        w.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                v(w, xs[0], ys[i], zs[j], c); v(w, xs[1], ys[i], zs[j], c);
                v(w, xs[i], ys[0], zs[j], c); v(w, xs[i], ys[1], zs[j], c);
                v(w, xs[i], ys[j], zs[0], c); v(w, xs[i], ys[j], zs[1], c);
            }
        }
        t.draw();
    }
}
