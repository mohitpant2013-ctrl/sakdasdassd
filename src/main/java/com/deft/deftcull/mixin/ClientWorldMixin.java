package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Far mobs are not rendered anyway: skip their client-side tick (AI-less animation/lerp work). */
@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Unique private static int deftcull$ambientCounter;

    @Inject(method = "animateTick(III)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$animateTick(int x, int y, int z, CallbackInfo ci) {
        if (DeftConfig.enabled && DeftConfig.halveAmbient && (deftcull$ambientCounter++ & 1) == 1) ci.cancel();
    }

    @Inject(method = "tickNonPassenger(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$tick(Entity e, CallbackInfo ci) {
        int d = DeftConfig.farTickDist;
        if (!DeftConfig.enabled || d <= 0) return;
        if (!(e instanceof LivingEntity) || e instanceof PlayerEntity) return;
        if (e.isPassenger() || e.isVehicle()) return;
        ClientPlayerEntity p = Minecraft.getInstance().player;
        if (p != null && e.distanceToSqr(p) > (double) d * d) ci.cancel();
    }
}
