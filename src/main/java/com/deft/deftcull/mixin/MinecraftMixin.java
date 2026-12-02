package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** EXPERIMENTAL render scale: shrink the main framebuffer, vanilla blit stretches it back to the window. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Redirect(method = "resizeDisplay()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/shader/Framebuffer;resize(IIZ)V"),
            require = 0)
    private void deftcull$resize(Framebuffer fb, int w, int h, boolean mac) {
        int s = DeftConfig.renderScale;
        if (DeftConfig.enabled && s < 100) {
            w = Math.max(1, w * s / 100);
            h = Math.max(1, h * s / 100);
        }
        fb.resize(w, h, mac);
    }
}
