package com.eternal130.tfcpfix.config;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ToggleRegistryTest {
    private static final Pattern MIXIN_ENTRY = Pattern.compile(
            "\"((?:crash|performance|gameplay|assets)\\.[^\"]+)\"");

    @Test
    public void everyMixinIsRegisteredExactlyOnce() throws Exception {
        Set<String> declared = new LinkedHashSet<String>();
        for (String relative : readMixinJsonEntries()) {
            declared.add("com.eternal130.tfcpfix.mixin." + relative);
        }
        declared.addAll(readLateMixinEntries());
        Set<String> registered = new HashSet<String>();
        for (Feature feature : ToggleRegistry.all()) {
            for (String mixin : feature.mixins()) {
                Assert.assertTrue(mixin + " is not declared in a mixin config or late loader",
                        declared.contains(mixin));
                Assert.assertTrue(mixin + " is registered more than once", registered.add(mixin));
            }
        }
        Assert.assertEquals("unregistered mixin entries: " + difference(declared, registered),
                declared.size(), registered.size());
    }

    @Test
    public void keysAndCategoriesAreValid() {
        Set<String> keys = new HashSet<String>();
        for (Feature feature : ToggleRegistry.all()) {
            Assert.assertTrue(feature.key(), !feature.key().isEmpty());
            Assert.assertTrue(feature.key(), ToggleRegistry.categories().contains(feature.category()));
            Assert.assertTrue(feature.key(), feature.key().startsWith(feature.category() + "."));
            Assert.assertFalse(feature.key(), feature.description().trim().isEmpty());
            Assert.assertFalse(feature.key(), feature.mixins().isEmpty());
            for (String required : feature.requires()) {
                Assert.assertNotNull(required + " is not a registered feature", ToggleRegistry.byKey(required));
            }
            Assert.assertTrue("duplicate key " + feature.key(), keys.add(feature.key()));
            Assert.assertSame(feature, ToggleRegistry.byKey(feature.key()));
            for (String mixin : feature.mixins()) {
                Assert.assertSame(feature, ToggleRegistry.forMixin(mixin));
                Path source = Paths.get("src/main/java/" + mixin.replace('.', '/') + ".java");
                Assert.assertTrue(source + " is missing", Files.exists(source));
            }
        }
    }

    private static Set<String> readMixinJsonEntries() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        Set<String> entries = new LinkedHashSet<String>();
        Matcher matcher = MIXIN_ENTRY.matcher(json);
        while (matcher.find()) {
            entries.add(matcher.group(1));
        }
        return entries;
    }

    /**
     * Late mixins are selected by the GTNHMixins loader at runtime rather than
     * listed in the early mixin JSON. Read the loader's mixin names and keep
     * only those that correspond to an actual mixin source file, so feature
     * keys in the same class are not mistaken for mixins.
     */
    private static Set<String> readLateMixinEntries() throws Exception {
        Path config = Paths.get("src/main/resources/mixins.tfcpfix.late.json");
        Assert.assertTrue(config + " is missing", Files.exists(config));
        String json = new String(Files.readAllBytes(config), StandardCharsets.UTF_8);
        Matcher packageMatcher = Pattern.compile("\"package\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        Assert.assertTrue("the late mixin config has no package", packageMatcher.find());
        String packageName = packageMatcher.group(1);
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/late/TFCPFixLateMixins.java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
        Set<String> entries = new LinkedHashSet<String>();
        Matcher matcher = Pattern.compile("\"([A-Za-z0-9_.$]+)\"").matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1);
            Path mixinSource = Paths.get("src/main/java/" + packageName.replace('.', '/') + "/"
                    + name.replace('.', '/') + ".java");
            if (Files.exists(mixinSource)) {
                entries.add(packageName + "." + name);
            }
        }
        return entries;
    }

    private static Set<String> difference(Set<String> declared, Set<String> registered) {
        Set<String> missing = new TreeSet<String>(declared);
        missing.removeAll(registered);
        return missing;
    }
}
