package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.BeaconTileEntity;
import net.minecraft.tileentity.EndGatewayTileEntity;
import net.minecraft.tileentity.EndPortalTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Distance-culls block entity renderers (chests, signs, banners, skulls...). */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class TileEntityRendererDispatcherMixin {
    @Inject(method = "render(Lnet/minecraft/tileentity/TileEntity;FLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void deftcull$render(TileEntity te, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, CallbackInfo ci) {
        int d = DeftConfig.blockEntityDist;
        if (!DeftConfig.enabled || d <= 0) return;
        if (te instanceof BeaconTileEntity || te instanceof EndGatewayTileEntity || te instanceof EndPortalTileEntity) return;
        ClientPlayerEntity p = Minecraft.getInstance().player;
        if (p == null) return;
        BlockPos pos = te.getBlockPos();
        if (p.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > (double) d * d) ci.cancel();
    }
}
