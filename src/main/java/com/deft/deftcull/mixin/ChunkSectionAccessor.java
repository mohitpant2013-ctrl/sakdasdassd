package com.deft.deftcull.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.util.palette.PalettedContainer;
import net.minecraft.world.chunk.ChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkSection.class)
public interface ChunkSectionAccessor {
    @Accessor("nonEmptyBlockCount") short deftcull$getNonEmptyBlockCount();
    @Accessor("nonEmptyBlockCount") void deftcull$setNonEmptyBlockCount(short v);
    @Accessor("tickingBlockCount") short deftcull$getTickingBlockCount();
    @Accessor("tickingBlockCount") void deftcull$setTickingBlockCount(short v);
    @Accessor("tickingFluidCount") short deftcull$getTickingFluidCount();
    @Accessor("tickingFluidCount") void deftcull$setTickingFluidCount(short v);
    @Accessor("states") PalettedContainer<BlockState> deftcull$getStates();
}
