package pl.dcplugins.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;

/**
 * Logger pluginu z poziomami INFO / DEBUG / WARN włączanymi w config.yml (sekcja logging).
 * Błędy krytyczne ({@link #error(String)}) są wypisywane zawsze.
 */
public final class PluginLogger {

    private final ComponentLogger logger;
    private volatile boolean info = true;
    private volatile boolean debug = false;
    private volatile boolean warn = true;

    public PluginLogger(ComponentLogger logger) {
        this.logger = logger;
    }

    /** Ustawia, które poziomy są aktualnie wypisywane do konsoli. */
    public void configure(boolean info, boolean debug, boolean warn) {
        this.info = info;
        this.debug = debug;
        this.warn = warn;
    }

    public void info(String message) {
        if (info) logger.info(message);
    }

    /** Kolorowa linia INFO (np. {@code Detected: ...}). */
    public void info(Component message) {
        if (info) logger.info(message);
    }

    public void debug(String message) {
        if (debug) logger.info("[DEBUG] " + message);
    }

    public void warn(String message) {
        if (warn) logger.warn(message);
    }

    public void error(String message) {
        logger.error(message);
    }
}
