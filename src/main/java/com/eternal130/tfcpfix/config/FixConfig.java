package com.eternal130.tfcpfix.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Reads the addon's category and feature switches. This class deliberately
 * uses only the Java standard library so it can be loaded before Minecraft
 * classes exist.
 */
public final class FixConfig {
    public static final String FILE_NAME = "tfcpfix.properties";
    public static final String DISABLE_PROPERTY = "tfcpfix.disable";

    public static boolean crash = true;
    public static boolean performance = true;
    public static boolean gameplay = true;
    public static boolean assets = true;

    private static final Map<String, Boolean> FEATURES = new LinkedHashMap<String, Boolean>();

    private FixConfig() {}

    public static void load(File configDir) {
        reset();
        if (configDir != null) {
            loadFile(new File(configDir, FILE_NAME));
        }
        applyEnvironmentOverride();
        resolveRequirements();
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

    /**
     * Returns the effective state of a feature after the file, environment and
     * requirement checks. Unknown keys stay enabled.
     */
    public static boolean isFeatureEnabled(String key) {
        Boolean enabled = FEATURES.get(key);
        return enabled == null || enabled.booleanValue();
    }

    /**
     * Returns whether a Mixin should be applied. A registered Mixin is gated by
     * its category and feature; an unregistered Mixin falls back to its
     * category alone so a stale registry entry cannot crash the launch.
     */
    public static boolean isMixinEnabled(String fullyQualifiedMixinName) {
        Feature feature = ToggleRegistry.forMixin(fullyQualifiedMixinName);
        if (feature != null) {
            return isEnabled(feature.category()) && isFeatureEnabled(feature.key());
        }
        String category = categoryOf(fullyQualifiedMixinName);
        System.err.println("[tfcpfix] Unregistered mixin " + fullyQualifiedMixinName
                + "; falling back to the " + (category == null ? "unknown" : category)
                + " category switch.");
        return isEnabled(category);
    }

    private static void loadFile(File file) {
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
        for (Feature feature : ToggleRegistry.all()) {
            FEATURES.put(feature.key(), Boolean.valueOf(read(properties, feature.key(), true)));
        }
    }

    /**
     * Applies the {@code -Dtfcpfix.disable=...} override after the file so a
     * launch flag can disable a category or a single feature for one run, even
     * when the file enables it. Unknown and empty names are ignored.
     */
    private static void applyEnvironmentOverride() {
        String override = System.getProperty(DISABLE_PROPERTY);
        if (override == null) {
            return;
        }
        for (String name : override.split(",")) {
            String key = name.trim();
            if (ToggleRegistry.byKey(key) != null) {
                FEATURES.put(key, Boolean.FALSE);
            } else if ("crash".equals(key)) {
                crash = false;
            } else if ("performance".equals(key)) {
                performance = false;
            } else if ("gameplay".equals(key)) {
                gameplay = false;
            } else if ("assets".equals(key)) {
                assets = false;
            }
        }
    }

    /**
     * Propagates the {@code requires} graph after the file and environment
     * overrides. A feature stays effective only when it is enabled itself and
     * every required feature is effective. The visiting set only keeps a
     * malformed or cyclic graph from recursing forever.
     */
    private static void resolveRequirements() {
        Set<String> visiting = new HashSet<String>();
        for (Feature feature : ToggleRegistry.all()) {
            resolveFeature(feature, visiting);
        }
    }

    private static boolean resolveFeature(Feature feature, Set<String> visiting) {
        if (!isFeatureEnabled(feature.key())) {
            return false;
        }
        if (!visiting.add(feature.key())) {
            return true;
        }
        try {
            for (String requiredKey : feature.requires()) {
                Feature required = ToggleRegistry.byKey(requiredKey);
                // Unknown requirement keys cannot pass registry validation;
                // treat them as enabled so a bad entry cannot disable a feature.
                if (required != null && !resolveFeature(required, visiting)) {
                    FEATURES.put(feature.key(), Boolean.FALSE);
                    System.err.println("[tfcpfix] Disabled feature: " + feature.key()
                            + " (requires " + requiredKey + ")");
                    return false;
                }
            }
        } finally {
            visiting.remove(feature.key());
        }
        return true;
    }

    private static void reset() {
        crash = true;
        performance = true;
        gameplay = true;
        assets = true;
        FEATURES.clear();
        for (Feature feature : ToggleRegistry.all()) {
            FEATURES.put(feature.key(), Boolean.TRUE);
        }
    }

    private static String categoryOf(String fullyQualifiedMixinName) {
        for (String category : ToggleRegistry.categories()) {
            if (fullyQualifiedMixinName.contains(".mixin." + category + ".")) {
                return category;
            }
        }
        return null;
    }

    private static boolean read(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        return !"false".equalsIgnoreCase(value.trim());
    }
}
