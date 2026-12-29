package com.fateclient.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Deixa de DESENHAR coisas distantes e limita particulas. Jogadores nunca sao escondidos. */
public class CullingModule extends Module {
    private static CullingModule instance;
    private final Setting mobs = add(Setting.number("Dist. mobs", 48, 16, 96, 4));
    private final Setting items = add(Setting.number("Dist. itens/XP", 24, 8, 64, 4));
    private final Setting stands = add(Setting.number("Dist. suportes/quadros", 40, 16, 96, 4));
    private final Setting tiles = add(Setting.number("Dist. baus/placas", 32, 16, 64, 4));
    private final Setting particles = add(Setting.number("Particulas por tick", 60, 0, 400, 10));
    private int spawned;

    public CullingModule() {
        super("Culling", "Util", true);
        instance = this;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) spawned = 0;
    }

    public static boolean skipParticle() {
        CullingModule m = instance;
        return m != null && m.isEnabled() && ++m.spawned > m.particles.asInt();
    }

    public static boolean skipEntity(Entity e) {
        CullingModule m = instance;
        if (m == null || !m.isEnabled() || m.mc.thePlayer == null) return false;
        if (e instanceof EntityPlayer || e instanceof IBossDisplayData) return false;
        double max;
        if (e instanceof EntityItem || e instanceof EntityXPOrb) max = m.items.get();
        else if (e instanceof EntityArmorStand || e instanceof EntityItemFrame) max = m.stands.get();
        else max = m.mobs.get();
        return e.getDistanceSqToEntity(m.mc.thePlayer) > max * max;
    }

    public static boolean skipTile(TileEntity tile) {
        CullingModule m = instance;
        if (m == null || !m.isEnabled() || m.mc.thePlayer == null || tile instanceof TileEntityBeacon) return false;
        double max = m.tiles.get();
        return tile.getDistanceSq(m.mc.thePlayer.posX, m.mc.thePlayer.posY, m.mc.thePlayer.posZ) > max * max;
    }
}
