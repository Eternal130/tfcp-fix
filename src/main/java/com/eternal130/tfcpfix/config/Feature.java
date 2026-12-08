package com.eternal130.tfcpfix.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * One player-facing feature backed by one or more Mixin classes. Instances are
 * immutable and deliberately use only the Java standard library so they can be
 * read before Minecraft classes exist.
 */
public final class Feature {
    private final String key;
    private final String category;
    private final String description;
    private final List<String> requires;
    private final List<String> mixins;

    public Feature(String key, String category, String description, String[] requires, String[] mixins) {
        this.key = key;
        this.category = category;
        this.description = description;
        this.requires = copy(requires);
        this.mixins = copy(mixins);
    }

    /**
     * Convenience factory for a feature that has no requirements.
     */
    public static Feature of(String key, String category, String description, String... mixins) {
        return new Feature(key, category, description, new String[0], mixins);
    }

    public String key() {
        return key;
    }

    public String category() {
        return category;
    }

    public String description() {
        return description;
    }

    /**
     * Keys of other features that must stay enabled for this one to make
     * sense. The list is never null and cannot be modified.
     */
    public List<String> requires() {
        return requires;
    }

    /**
     * Fully qualified Mixin class names. The list is never null and cannot be
     * modified.
     */
    public List<String> mixins() {
        return mixins;
    }

    public boolean containsMixin(String fullyQualifiedName) {
        return mixins.contains(fullyQualifiedName);
    }

    private static List<String> copy(String[] values) {
        return Collections.unmodifiableList(new ArrayList<String>(Arrays.asList(values)));
    }
}
