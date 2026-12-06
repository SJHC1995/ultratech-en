package com.halfsword.ultratech.integration;

import org.slf4j.Logger;

/** Emits one explicit startup decision instead of silently selecting recipes. */
public final class IntegrationDependencyVerifier {
    private IntegrationDependencyVerifier() {
    }

    public static void log(Logger logger) {
        IntegrationMode mode = IntegrationMode.current();
        if (mode == IntegrationMode.FULL_INTEGRATION) {
            logger.info("UltraTech Integration V: FULL_INTEGRATION enabled; AE2 contracts and three-domain recipes are active.");
        } else {
            logger.warn("UltraTech Integration V: CORE_COMPATIBILITY enabled; missing optional mods: {}. "
                            + "Core fallback recipes and migration recovery are active.",
                    String.join(", ", IntegrationMode.missingMods()));
        }
    }
}
