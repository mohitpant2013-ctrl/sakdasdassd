package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(method = "renderSky(Lcom/mojang/blaze3d/matrix/MatrixStack;F)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$sky(MatrixStack stack, float partialTicks, CallbackInfo ci) {
        if (DeftConfig.enabled && DeftConfig.skipSky) ci.cancel();
    }
}
