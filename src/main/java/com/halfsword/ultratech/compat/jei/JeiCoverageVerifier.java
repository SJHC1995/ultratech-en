package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.UltraTech;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * Client-side registration ledger. It intentionally reports category counts
 * separately so a healthy JEI startup cannot hide an empty custom category.
 */
public final class JeiCoverageVerifier {
    private static final Logger LOGGER = LogUtils.getLogger();

    private JeiCoverageVerifier() {
    }

    public static void logRegistration(int crushing, int industrialProcess, int industrialLoop, int industrialLinks,
                                       int stationAssembly, int probeAssembly, int relayAssembly) {
        LOGGER.info("UltraTech JEI coverage: crushing={}, industrial_process={}, industrial_loop={}, links={}, "
                        + "station_assembly={}, probe_assembly={}, relay_assembly={}.",
                crushing, industrialProcess, industrialLoop, industrialLinks,
                stationAssembly, probeAssembly, relayAssembly);
        if (industrialProcess == 0) {
            LOGGER.error("UltraTech JEI coverage gap: industrial_process registered no recipes.");
        }
        if (industrialLinks == 0) {
            LOGGER.error("UltraTech JEI coverage gap: industrial links are not registered.");
        }
    }
}
