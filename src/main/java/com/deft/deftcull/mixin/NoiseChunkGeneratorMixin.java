package com.deft.deftcull.mixin;

import com.deft.deftcull.DeftCull;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.palette.PalettedContainer;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.NoiseChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Noisium-style fast terrain fill: writes straight into the section palette/bit-storage
 * and fixes the section counters once, instead of the full ChunkSection#setBlockState path per block.
 */
@Mixin(NoiseChunkGenerator.class)
public abstract class NoiseChunkGeneratorMixin {
    @Unique private static boolean deftcull$logged;

    @Redirect(method = "fillFromNoise",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/chunk/ChunkSection;setBlockState(IIILnet/minecraft/block/BlockState;Z)Lnet/minecraft/block/BlockState;"),
            require = 0)
    private BlockState deftcull$directSet(ChunkSection section, int x, int y, int z, BlockState state, boolean useLocks) {
        if (!deftcull$logged) {
            deftcull$logged = true;
            DeftCull.LOGGER.info("Noisium-style fast chunk fill is active");
        }
        if (useLocks) section.acquire();
        try {
            BlockState old = section.getBlockState(x, y, z);
            if (old == state) return old;

            ChunkSectionAccessor sec = (ChunkSectionAccessor) section;
            short blocks = sec.deftcull$getNonEmptyBlockCount();
            short fluids = sec.deftcull$getTickingFluidCount();
            short ticking = sec.deftcull$getTickingBlockCount();
            FluidState oldF = old.getFluidState();
            FluidState newF = state.getFluidState();
            if (!old.isAir()) blocks--;
            if (!oldF.isEmpty()) fluids--;
            if (old.isRandomlyTicking()) ticking--;
            if (!state.isAir()) blocks++;
            if (!newF.isEmpty()) fluids++;
            if (state.isRandomlyTicking()) ticking++;
            sec.deftcull$setNonEmptyBlockCount(blocks);
            sec.deftcull$setTickingFluidCount(fluids);
            sec.deftcull$setTickingBlockCount(ticking);

            PalettedContainer<BlockState> container = sec.deftcull$getStates();
            @SuppressWarnings("unchecked")
            PalettedContainerAccessor<BlockState> acc = (PalettedContainerAccessor<BlockState>) (Object) container;
            // idFor may resize the container, so fetch the storage AFTER it
            int id = acc.deftcull$getPalette().idFor(state);
            acc.deftcull$getStorage().set((y << 8) | (z << 4) | x, id);
            return old;
        } finally {
            if (useLocks) section.release();
        }
    }
}
