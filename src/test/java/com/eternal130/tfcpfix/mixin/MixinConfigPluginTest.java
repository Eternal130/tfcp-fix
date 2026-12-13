package com.eternal130.tfcpfix.mixin;

import org.junit.Assert;
import org.junit.Test;

public class MixinConfigPluginTest {
    /**
     * The mixin config is prepared before FML adds regular mod jars to the
     * class loader. Probing an optional mod's API here makes LaunchClassLoader
     * cache the failed lookup, which later breaks mods that need that class.
     * The WAILA mixin must stay enabled and rely on its target class only
     * loading when WAILA is present.
     */
    @Test
    public void wailaMixinIsNotSkippedBeforeModsAreLoaded() {
        MixinConfigPlugin plugin = new MixinConfigPlugin();
        Assert.assertTrue(plugin.shouldApplyMixin(
                "com.dunk.tfc.WAILA.WAILAData",
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinWAILADataLocalization"));
    }
}
