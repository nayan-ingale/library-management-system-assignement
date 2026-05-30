package com.library.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central factory for SLF4J loggers so the rest of the codebase never touches
 * LoggerFactory directly. Keeps logging concerns in one place (SRP).
 */
public final class LoggerUtil {

    private LoggerUtil() {
        // Utility class — no instances.
    }

    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }
}
