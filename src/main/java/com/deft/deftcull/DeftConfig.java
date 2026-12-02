package com.deft.deftcull;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DeftConfig {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ENABLED_V, OCCLUSION_V, CULL_PLAYERS_V, VIGNETTE_V,
            APPLY_SETTINGS_V, TUNE_OPTIFINE_V;
    private static final ForgeConfigSpec.IntValue MAX_DIST_V, ALWAYS_V, RAYS_V, INTERVAL_V, TARGET_RD_V,
            PARTICLE_V, BLOCK_ENTITY_V, ITEM_V, HANGING_V, NAME_V, FAR_TICK_V, LAYER_V, SCALE_V;
    private static final ForgeConfigSpec.BooleanValue LEAVES_V, AMBIENT_V, SKY_V;

    // cached values (config .get() is slow, entity render is hot)
    public static volatile boolean cullLeaves = true, halveAmbient = true, skipSky = false;
    public static volatile int layerDist = 24, renderScale = 100;
    public static volatile boolean enabled = true, occlusion = true, cullPlayers = true, noVignette = true;
    public static volatile double maxDist = 64, alwaysRadius = 10;
    public static volatile int raysPerTick = 24, interval = 5;
    public static volatile int particleDist = 40, blockEntityDist = 48, itemDist = 32, hangingDist = 48, nameplateDist = 24, farTickDist = 72;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("culling");
        ENABLED_V = b.comment("Master switch for entity culling.").define("enabled", true);
        OCCLUSION_V = b.comment("Hide entities that are behind solid blocks (cheap cached raycasts).").define("occlusionCulling", true);
        CULL_PLAYERS_V = b.comment("Also cull other players (distance/occlusion).").define("cullPlayers", true);
        MAX_DIST_V = b.comment("Max render distance in blocks for a ~2 block tall mob. Smaller mobs vanish sooner, big ones later.")
                .defineInRange("maxEntityDistance", 64, 8, 512);
        ALWAYS_V = b.comment("Entities closer than this (blocks) are never culled.").defineInRange("alwaysRenderRadius", 10, 2, 64);
        RAYS_V = b.comment("Max occlusion raycast batches per tick (lower = lighter on old CPUs).").defineInRange("raysPerTick", 24, 1, 256);
        INTERVAL_V = b.comment("Ticks between visibility re-checks per entity.").defineInRange("recheckTicks", 5, 1, 40);
        b.pop();
        b.push("mixin_culling");
        PARTICLE_V = b.comment("(needs Mixin) Don't spawn particles farther than this many blocks. 0 = off.").defineInRange("particleMaxDistance", 40, 0, 256);
        BLOCK_ENTITY_V = b.comment("(needs Mixin) Don't render chests/signs/banners/etc farther than this. 0 = off.").defineInRange("blockEntityMaxDistance", 48, 0, 256);
        ITEM_V = b.comment("(needs Mixin) Don't render dropped items / XP orbs farther than this. 0 = off.").defineInRange("itemMaxDistance", 32, 0, 256);
        HANGING_V = b.comment("(needs Mixin) Don't render item frames / paintings farther than this. 0 = off.").defineInRange("hangingMaxDistance", 48, 0, 256);
        FAR_TICK_V = b.comment("(needs Mixin) Skip client-side ticking of mobs farther than this (they are culled anyway). Big CPU saving with crowded mob farms / servers. 0 = off.")
                .defineInRange("farEntityTickDistance", 72, 0, 512);
        LAYER_V = b.comment("(needs Mixin) Skip armor/cape/held-item layers on mobs and players farther than this. 0 = off.")
                .defineInRange("entityLayerMaxDistance", 24, 0, 256);
        SCALE_V = b.comment("(needs Mixin, EXPERIMENTAL) Render the game at this percent of window size and stretch it. 100 = off. Applies after toggling fullscreen (F11 twice). Big gain when the iGPU is the limit, blurrier picture.")
                .defineInRange("renderScalePercent", 100, 40, 100);
        SKY_V = b.comment("(needs Mixin) Don't draw sky dome / sun / moon / stars (sky becomes fog colour). Small gain.")
                .define("skipSky", false);
        AMBIENT_V = b.comment("(needs Mixin) Run the ambient block effect scan (torch/lava/water drip particles, ~667 random block checks) every 2nd tick instead of every tick. Cheaper in block-heavy areas.")
                .define("halveAmbientScan", true);
        LEAVES_V = b.comment("(needs Mixin) Don't draw faces between two leaf blocks. Big FPS win in forests/block-heavy areas; trees look slightly hollow through leaf holes. Reload chunks (F3+A) after changing.")
                .define("cullLeafFaces", true);
        b.pop();
        b.push("extras");
        NAME_V = b.comment("Don't draw name tags farther than this many blocks (text rendering is slow with many players). 0 = off.")
                .defineInRange("nameplateMaxDistance", 24, 0, 256);
        VIGNETTE_V = b.comment("Skip drawing the vignette overlay.").define("disableVignette", true);
        APPLY_SETTINGS_V = b.comment("Apply fast video settings ONCE on next launch, then set this to false automatically.")
                .define("applyFastSettingsOnce", true);
        TARGET_RD_V = b.comment("Render distance cap used by applyFastSettingsOnce.").defineInRange("targetRenderDistance", 6, 2, 32);
        TUNE_OPTIFINE_V = b.comment("If OptiFine is installed, also enable its fast options (Fast Render, Fast Math, Smart Animations, Render Regions, 1 chunk update). Applied once with applyFastSettingsOnce.")
                .define("tuneOptiFine", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean applySettings() { return APPLY_SETTINGS_V.get(); }
    public static boolean tuneOptiFine() { return TUNE_OPTIFINE_V.get(); }
    public static int targetRenderDistance() { return TARGET_RD_V.get(); }

    public static void clearApplyFlag() {
        try {
            APPLY_SETTINGS_V.set(false);
            SPEC.save();
        } catch (Throwable t) {
            DeftCull.LOGGER.warn("Could not save config", t);
        }
    }

    public static void refresh() {
        try {
            enabled = ENABLED_V.get();
            occlusion = OCCLUSION_V.get();
            cullPlayers = CULL_PLAYERS_V.get();
            noVignette = VIGNETTE_V.get();
            maxDist = MAX_DIST_V.get();
            alwaysRadius = ALWAYS_V.get();
            raysPerTick = RAYS_V.get();
            interval = INTERVAL_V.get();
            nameplateDist = NAME_V.get();
            farTickDist = FAR_TICK_V.get();
            cullLeaves = LEAVES_V.get();
            halveAmbient = AMBIENT_V.get();
            skipSky = SKY_V.get();
            layerDist = LAYER_V.get();
            renderScale = SCALE_V.get();
            particleDist = PARTICLE_V.get();
            blockEntityDist = BLOCK_ENTITY_V.get();
            itemDist = ITEM_V.get();
            hangingDist = HANGING_V.get();
        } catch (Throwable ignored) {
            // config not loaded yet -> keep defaults
        }
    }

    private DeftConfig() {}
}
