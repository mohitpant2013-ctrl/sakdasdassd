package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.HangingEntity;
import net.minecraft.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Short render range for dropped items, XP orbs, item frames and paintings. */
@Mixin(EntityRendererManager.class)
public abstract class EntityRendererManagerMixin {
    @Inject(method = "shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ClippingHelper;DDD)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$shouldRender(Entity e, ClippingHelper frustum, double cx, double cy, double cz,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (!DeftConfig.enabled) return;
        int d = 0;
        if (e instanceof ItemEntity || e instanceof ExperienceOrbEntity) d = DeftConfig.itemDist;
        else if (e instanceof HangingEntity) d = DeftConfig.hangingDist;
        if (d > 0 && e.distanceToSqr(cx, cy, cz) > (double) d * d) cir.setReturnValue(false);
    }
}
