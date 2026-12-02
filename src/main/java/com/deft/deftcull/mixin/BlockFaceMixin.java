package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fewer faces per chunk mesh: skip faces between touching leaf blocks. */
@Mixin(Block.class)
public abstract class BlockFaceMixin {
    @Inject(method = "shouldRenderFace(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/IBlockReader;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/Direction;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void deftcull$face(BlockState state, IBlockReader world, BlockPos pos, Direction side,
                                      CallbackInfoReturnable<Boolean> cir) {
        if (!DeftConfig.enabled || !DeftConfig.cullLeaves) return;
        if (state.getBlock() instanceof LeavesBlock
                && world.getBlockState(pos.relative(side)).getBlock() instanceof LeavesBlock) {
            cir.setReturnValue(false);
        }
    }
}
