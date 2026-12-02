package com.deft.deftcull;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(DeftCull.MODID)
public class DeftCull {
    public static final String MODID = "deftcull";
    public static final Logger LOGGER = LogManager.getLogger("DeftCull");

    public DeftCull() {
        // client-only mod: allow joining servers that don't have it
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (remote, isServer) -> true));
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientInit::register);
    }
}
