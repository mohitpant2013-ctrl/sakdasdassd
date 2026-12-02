package com.deft.deftcull;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Cancels rendering of living entities that are too far away or hidden behind blocks.
 * Uses only the public Forge RenderLivingEvent -> no Mixins, no conflict with OptiFine.
 */
public final class EntityCuller {
    private static final class State {
        boolean visible = true;
        long nextCheck;
        long lastVisible;
        long lastSeen;
    }

    private static final Map<Integer, State> STATES = new HashMap<Integer, State>();
    private static long tick;
    private static int raysLeft;

    static void onTick() {
        tick++;
        raysLeft = DeftConfig.raysPerTick;
        if (tick % 200 == 0) {
            Iterator<State> it = STATES.values().iterator();
            while (it.hasNext()) {
                if (tick - it.next().lastSeen > 100) it.remove();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> e) {
        try {
            if (shouldCull(e.getEntity())) e.setCanceled(true);
        } catch (Throwable t) {
            // never let a culling bug crash rendering
        }
    }

    private static boolean shouldCull(LivingEntity ent) {
        if (!DeftConfig.enabled) return false;
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.level;
        if (p == null || w == null || ent == p || ent == mc.getCameraEntity()) return false;
        if (ent instanceof PlayerEntity && !DeftConfig.cullPlayers) return false;
        if (ent instanceof EnderDragonEntity || ent instanceof WitherEntity) return false;
        if (ent.isPassenger() || ent.isVehicle() || ent.isCurrentlyGlowing()) return false;

        double d2 = ent.distanceToSqr(p);
        double always = DeftConfig.alwaysRadius;
        if (d2 <= always * always) return false;

        double size = Math.max(ent.getBbWidth(), ent.getBbHeight());
        double scale = Math.min(1.5D, Math.max(0.4D, size / 2.0D));
        double max = DeftConfig.maxDist * scale;
        if (d2 > max * max) return true;

        if (!DeftConfig.occlusion) return false;

        State s = STATES.get(ent.getId());
        if (s == null) {
            s = new State();
            s.lastVisible = tick;
            STATES.put(ent.getId(), s);
        }
        s.lastSeen = tick;

        if (tick >= s.nextCheck && raysLeft > 0) {
            raysLeft--;
            s.nextCheck = tick + DeftConfig.interval;
            if (canSee(w, p, ent)) {
                s.visible = true;
                s.lastVisible = tick;
            } else {
                s.visible = false;
            }
        }
        // small grace period avoids pop-in at corners
        return !s.visible && tick - s.lastVisible > 6;
    }

    private static boolean canSee(ClientWorld w, ClientPlayerEntity p, LivingEntity ent) {
        Vector3d from = p.getEyePosition(1.0F);
        return clear(w, p, from, ent.getEyePosition(1.0F))
                || clear(w, p, from, new Vector3d(ent.getX(), ent.getY(0.5D), ent.getZ()))
                || clear(w, p, from, new Vector3d(ent.getX(), ent.getY(0.1D), ent.getZ()));
    }

    private static boolean clear(ClientWorld w, ClientPlayerEntity p, Vector3d from, Vector3d to) {
        BlockRayTraceResult r = w.clip(new RayTraceContext(from, to,
                RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, p));
        return r.getType() == RayTraceResult.Type.MISS || r.getLocation().distanceToSqr(to) < 0.64D;
    }

    private EntityCuller() {}
}
