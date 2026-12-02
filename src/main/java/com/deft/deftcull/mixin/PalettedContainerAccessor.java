package com.deft.deftcull.mixin;

import net.minecraft.util.BitArray;
import net.minecraft.util.palette.IPalette;
import net.minecraft.util.palette.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PalettedContainer.class)
public interface PalettedContainerAccessor<T> {
    @Accessor("storage") BitArray deftcull$getStorage();
    @Accessor("palette") IPalette<T> deftcull$getPalette();
}
