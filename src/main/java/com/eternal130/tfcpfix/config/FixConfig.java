package com.eternal130.tfcpfix.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads the addon's category switches. This class deliberately uses only the
 * Java standard library so it can be loaded before Minecraft classes exist.
 */
public final class FixConfig {
    public static final String FILE_NAME = "tfcpfix.properties";

    public static boolean crash = true;
    public static boolean performance = true;
    public static boolean gameplay = true;
    public static boolean assets = true;

    private FixConfig() {}

    public static void load(File configDir) {
        reset();
        if (configDir == null) {
            return;
        }
        File file = new File(configDir, FILE_NAME);
        if (!file.isFile()) {
            return;
        }
        Properties properties = new Properties();
        InputStream input = null;
        try {
            input = new FileInputStream(file);
            properties.load(input);
        } catch (IOException ignored) {
            return;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    // Nothing useful to do while closing a read-only file.
                }
            }
        }
        crash = read(properties, "crash", crash);
        performance = read(properties, "performance", performance);
        gameplay = read(properties, "gameplay", gameplay);
        assets = read(properties, "assets", assets);
    }

    public static boolean isEnabled(String category) {
        if ("crash".equals(category)) {
            return crash;
        }
        if ("performance".equals(category)) {
            return performance;
        }
        if ("gameplay".equals(category)) {
            return gameplay;
        }
        if ("assets".equals(category)) {
            return assets;
        }
        return true;
    }

    private static void reset() {
        crash = true;
        performance = true;
        gameplay = true;
        assets = true;
    }

    private static boolean read(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        return Boolean.parseBoolean(value.trim());
    }
}
