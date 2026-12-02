package com.deft.deftcull;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderNameplateEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.opengl.GL11;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientEvents {
    private static int ticks;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        ticks++;
        EntityCuller.onTick();
        if (ticks % 40 == 0) DeftConfig.refresh();

        Minecraft mc = Minecraft.getInstance();
        while (ClientInit.TOGGLE.consumeClick()) {
            DeftConfig.enabled = !DeftConfig.enabled;
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        new StringTextComponent("DeftCull: " + (DeftConfig.enabled ? "ON" : "OFF")), true);
            }
        }
    }

    /** GL 2.1 fill-rate savers: dithering is on by default and useless on 24-bit color. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START || !DeftConfig.enabled) return;
        try {
            GL11.glDisable(GL11.GL_DITHER);
            GL11.glHint(GL11.GL_PERSPECTIVE_CORRECTION_HINT, GL11.GL_FASTEST);
            GL11.glHint(GL11.GL_FOG_HINT, GL11.GL_FASTEST);
        } catch (Throwable ignored) {
        }
    }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Pre e) {
        if (DeftConfig.noVignette && e.getType() == RenderGameOverlayEvent.ElementType.VIGNETTE) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onNameplate(RenderNameplateEvent e) {
        int d = DeftConfig.nameplateDist;
        if (!DeftConfig.enabled || d <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        Entity ent = e.getEntity();
        if (mc.player != null && ent != mc.player && ent.distanceToSqr(mc.player) > (double) d * d) {
            e.setResult(Event.Result.DENY);
        }
    }

    private ClientEvents() {}
}
