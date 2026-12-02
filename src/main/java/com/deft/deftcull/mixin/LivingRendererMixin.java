package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Distant mobs/players: skip armor, capes, held items and other extra layers. */
@Mixin(LivingRenderer.class)
public abstract class LivingRendererMixin {
    @Redirect(method = "render(Lnet/minecraft/entity/LivingEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/LayerRenderer;render(Lcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;ILnet/minecraft/entity/Entity;FFFFFF)V"),
            require = 0)
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void deftcull$layer(LayerRenderer layer, MatrixStack ms, IRenderTypeBuffer buf, int light, Entity e,
                                float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
        int d = DeftConfig.layerDist;
        if (DeftConfig.enabled && d > 0) {
            ClientPlayerEntity p = Minecraft.getInstance().player;
            if (p != null && e.distanceToSqr(p) > (double) d * d) return;
        }
        layer.render(ms, buf, light, e, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);
    }
}
