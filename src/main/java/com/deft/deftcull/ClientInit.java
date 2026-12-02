package com.deft.deftcull;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientInit {
    public static final KeyBinding TOGGLE = new KeyBinding("key.deftcull.toggle", GLFW.GLFW_KEY_F6, "key.categories.deftcull");

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, DeftConfig.SPEC, "deftcull-client.toml");
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientInit::setup);
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        MinecraftForge.EVENT_BUS.register(EntityCuller.class);
    }

    private static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(TOGGLE);
            DeftConfig.refresh();
            OptimalSettings.applyOnce();
        });
    }

    private ClientInit() {}
}
