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
        Set<String> declared = readMixinJsonEntries();
        Set<String> registered = new HashSet<String>();
        for (Feature feature : ToggleRegistry.all()) {
            for (String mixin : feature.mixins()) {
                String relative = mixin.substring("com.eternal130.tfcpfix.mixin.".length());
                Assert.assertTrue(relative + " is not declared in mixins.tfcpfix.json", declared.contains(relative));
                Assert.assertTrue(relative + " is registered more than once", registered.add(relative));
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

    private static Set<String> difference(Set<String> declared, Set<String> registered) {
        Set<String> missing = new TreeSet<String>(declared);
        missing.removeAll(registered);
        return missing;
    }
}
