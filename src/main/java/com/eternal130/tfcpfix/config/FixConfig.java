package com.eternal130.tfcpfix.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Reads, generates and upgrades the addon's category and feature switches.
 * This class deliberately uses only the Java standard library so it can be
 * loaded before Minecraft classes exist.
 */
public final class FixConfig {
    public static final String FILE_NAME = "tfcpfix.properties";
    public static final String DISABLE_PROPERTY = "tfcpfix.disable";

    private static final String CATEGORY_HEADER =
            "# Category master switches. false disables every feature in the category.";
    private static final String FEATURE_HEADER =
            "# Feature switches. false skips the feature's mixins before transformation.";

    public static boolean crash = true;
    public static boolean performance = true;
    public static boolean gameplay = true;
    public static boolean assets = true;

    private static final Map<String, Boolean> FEATURES = new LinkedHashMap<String, Boolean>();

    private FixConfig() {}

    /**
     * Loads the switches from {@code configDir}. A missing file is generated
     * with every key and comment; an existing file keeps every current line and
     * only receives missing keys. A null directory skips all file operations.
     */
    public static void load(File configDir) {
        reset();
        if (configDir != null) {
            File file = new File(configDir, FILE_NAME);
            if (file.isFile()) {
                Properties properties = loadFile(file);
                if (properties != null) {
                    appendMissingKeys(file, properties);
                }
            } else if (writeTemplate(file)) {
                loadFile(file);
            }
        }
        applyEnvironmentOverride();
        logDisabledSwitches();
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
     * requirement checks. A disabled category records its features as disabled
     * during {@code resolveRequirements}, so this also reflects the category
     * switch. Unknown keys stay enabled.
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

    private static Properties loadFile(File file) {
        Properties properties = new Properties();
        InputStream input = null;
        try {
            input = new FileInputStream(file);
            properties.load(input);
        } catch (IOException e) {
            System.err.println("[tfcpfix] Could not read " + file.getName() + ": " + e.getMessage());
            return null;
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
            FEATURES.put(feature.key(), Boolean.valueOf(
                    read(properties, feature.key(), isFeatureEnabled(feature.key()))));
        }
        return properties;
    }

    private static void appendMissingKeys(File file, Properties properties) {
        if (!hasMissingKeys(properties)) {
            return;
        }
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8);
            if (file.length() > 0) {
                writer.write('\n');
            }
            writeConfig(writer, properties);
            writer.flush();
        } catch (IOException e) {
            System.err.println("[tfcpfix] Could not append to " + file.getName() + ": " + e.getMessage());
        } finally {
            close(writer);
        }
    }

    private static boolean writeTemplate(File file) {
        if (!ensureParentDirectory(file)) {
            System.err.println("[tfcpfix] Could not create the directory for " + file.getName());
            return false;
        }
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writeConfig(writer, null);
            writer.flush();
            return true;
        } catch (IOException e) {
            System.err.println("[tfcpfix] Could not write " + file.getName() + ": " + e.getMessage());
            return false;
        } finally {
            close(writer);
        }
    }

    private static boolean ensureParentDirectory(File file) {
        File parent = file.getParentFile();
        if (parent == null || parent.isDirectory()) {
            return true;
        }
        return parent.mkdirs() || parent.isDirectory();
    }

    private static boolean hasMissingKeys(Properties properties) {
        for (String category : ToggleRegistry.categories()) {
            if (properties.getProperty(category) == null) {
                return true;
            }
        }
        for (Feature feature : ToggleRegistry.all()) {
            if (properties.getProperty(feature.key()) == null) {
                return true;
            }
        }
        return false;
    }

    private static void writeConfig(OutputStreamWriter writer, Properties existing) throws IOException {
        boolean wroteAnything = false;
        boolean wroteCategoryHeader = false;
        for (String category : ToggleRegistry.categories()) {
            if (!isMissing(existing, category)) {
                continue;
            }
            if (!wroteCategoryHeader) {
                writer.write(CATEGORY_HEADER);
                writer.write('\n');
                wroteCategoryHeader = true;
            }
            writer.write(category);
            writer.write("=true\n");
            wroteAnything = true;
        }

        boolean wroteFeatureHeader = false;
        for (Feature feature : ToggleRegistry.all()) {
            if (!isMissing(existing, feature.key())) {
                continue;
            }
            if (!wroteFeatureHeader) {
                if (wroteAnything) {
                    writer.write('\n');
                }
                writer.write(FEATURE_HEADER);
                writer.write('\n');
                wroteFeatureHeader = true;
            } else {
                writer.write('\n');
            }
            writer.write("# ");
            writer.write(feature.key());
            writer.write(": ");
            writer.write(feature.description());
            writer.write('\n');
            if (!feature.requires().isEmpty()) {
                writer.write("# Requires: ");
                writer.write(join(feature.requires()));
                writer.write('\n');
            }
            writer.write("# Mixins: ");
            writer.write(join(feature.mixins()));
            writer.write('\n');
            writer.write(feature.key());
            writer.write("=true\n");
        }
    }

    private static boolean isMissing(Properties existing, String key) {
        return existing == null || existing.getProperty(key) == null;
    }

    private static String join(List<String> values) {
        StringBuilder text = new StringBuilder();
        for (String value : values) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(value);
        }
        return text.toString();
    }

    private static void close(OutputStreamWriter writer) {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException ignored) {
                // The in-memory switch values are still usable.
            }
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
     * Reports every switch that is explicitly off after the file and the
     * environment override, so the startup log proves which mixins were
     * skipped. A disabled category is reported once here; its features are
     * recorded as disabled later by {@code resolveRequirements} and do not
     * print a second line. Features disabled by a missing requirement print
     * their own line with the requirement suffix.
     */
    private static void logDisabledSwitches() {
        for (String category : ToggleRegistry.categories()) {
            if (!isEnabled(category)) {
                System.err.println("[tfcpfix] Disabled category: " + category);
            }
        }
        for (Feature feature : ToggleRegistry.all()) {
            if (!isFeatureEnabled(feature.key())) {
                System.err.println("[tfcpfix] Disabled feature: " + feature.key());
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

    /**
     * Resolves one feature against its category and requirements. A disabled
     * category records the feature as disabled in the effective state even
     * when its own key is on. Returns whether the feature is effective.
     */
    private static boolean resolveFeature(Feature feature, Set<String> visiting) {
        if (!isEnabled(feature.category())) {
            FEATURES.put(feature.key(), Boolean.FALSE);
            return false;
        }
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
