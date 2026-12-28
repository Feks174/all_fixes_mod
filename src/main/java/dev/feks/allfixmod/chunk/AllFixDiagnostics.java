package dev.feks.allfixmod.chunk;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AllFixDiagnostics {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private AllFixDiagnostics() {
    }

    public static void logOnce(String key, String message, Object... args) {
        if (LOGGED.add(key)) {
            LOGGER.info(message, args);
        }
    }
}
