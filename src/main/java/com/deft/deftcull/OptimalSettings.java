package com.deft.deftcull;

import net.minecraft.client.GameSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.AmbientOcclusionStatus;
import net.minecraft.client.settings.CloudOption;
import net.minecraft.client.settings.GraphicsFanciness;
import net.minecraft.client.settings.ParticleStatus;

import java.lang.reflect.Field;

/** One-time fast video settings. OptiFine options are set by reflection only if they exist. */
public final class OptimalSettings {

    static void applyOnce() {
        try {
            if (!DeftConfig.applySettings()) return;
            GameSettings o = Minecraft.getInstance().options;

            o.graphicsMode = GraphicsFanciness.FAST;
            o.renderClouds = CloudOption.OFF;
            o.particles = ParticleStatus.MINIMAL;
            o.ambientOcclusion = AmbientOcclusionStatus.OFF;
            o.entityShadows = false;
            o.biomeBlendRadius = 0;
            o.mipmapLevels = 0;
            o.framerateLimit = 260;
            o.renderDistance = Math.min(o.renderDistance, DeftConfig.targetRenderDistance());
            o.entityDistanceScaling = Math.min(o.entityDistanceScaling, 0.75F);

            if (DeftConfig.tuneOptiFine()) {
                boolean of = setOf(o, "ofFastMath", true);
                setOf(o, "ofSmartAnimations", true);
                // Render Regions / Fast Render are NOT forced: they need newer GL and can crash old Intel iGPUs
                setOf(o, "ofSmoothFps", false);
                setOf(o, "ofChunkUpdates", 1);
                setOf(o, "ofChunkUpdatesDynamic", false);
                setOf(o, "ofLazyChunkLoading", true);
                setOf(o, "ofAfLevel", 1);
                setOf(o, "ofAaLevel", 0);
                setOf(o, "ofAnimatedTerrain", false);
                setOf(o, "ofAnimatedTextures", false);
                setOf(o, "ofSwampColors", false);
                setOf(o, "ofSmoothBiomes", false);
                setOf(o, "ofCustomColors", false);
                setOf(o, "ofCustomSky", false);
                setOf(o, "ofNaturalTextures", false);
                setOf(o, "ofCustomItems", false);
                setOf(o, "ofShowCapes", false);
                setOf(o, "ofLagometer", false);
                setOf(o, "ofAoLevel", 0.0F);
                if (of) DeftCull.LOGGER.info("OptiFine detected: fast options enabled");
            }

            o.save();
            DeftConfig.clearApplyFlag();
        } catch (Throwable t) {
            DeftCull.LOGGER.warn("Could not apply fast settings", t);
        }
    }

    private static boolean setOf(GameSettings o, String name, Object val) {
        try {
            Field f = o.getClass().getField(name);
            Class<?> type = f.getType();
            if (type == boolean.class && val instanceof Boolean) f.setBoolean(o, (Boolean) val);
            else if (type == int.class && val instanceof Integer) f.setInt(o, (Integer) val);
            else if (type == float.class && val instanceof Float) f.setFloat(o, (Float) val);
            else return false;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private OptimalSettings() {}
}
