package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.vector.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drops far-away particles before they ever tick or render. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$add(Particle particle, CallbackInfo ci) {
        int d = DeftConfig.particleDist;
        if (!DeftConfig.enabled || d <= 0) return;
        ClientPlayerEntity p = Minecraft.getInstance().player;
        if (p == null) return;
        Vector3d c = particle.getBoundingBox().getCenter();
        if (p.distanceToSqr(c.x, c.y, c.z) > (double) d * d) ci.cancel();
    }
}
