package com.eternal130.tfcpfix.config;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FixConfigTest {
    private final File dir = new File("build/tmp/fixconfig-test");

    @After
    public void cleanup() {
        System.clearProperty(FixConfig.DISABLE_PROPERTY);
        File file = new File(dir, "tfcpfix.properties");
        if (file.exists()) file.delete();
        dir.delete();
    }

    @Test
    public void defaultsAreAllEnabled() {
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isEnabled("crash"));
        Assert.assertTrue(FixConfig.isEnabled("performance"));
        Assert.assertTrue(FixConfig.isEnabled("gameplay"));
        Assert.assertTrue(FixConfig.isEnabled("assets"));
        Assert.assertTrue(FixConfig.isEnabled("unknown"));
    }

    @Test
    public void fileCanDisableOneCategory() throws IOException {
        dir.mkdirs();
        FileWriter writer = new FileWriter(new File(dir, "tfcpfix.properties"));
        writer.write("performance=false\n");
        writer.close();
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isEnabled("crash"));
        Assert.assertFalse(FixConfig.isEnabled("performance"));
    }

    @Test
    public void environmentOverrideWinsOverFile() throws IOException {
        dir.mkdirs();
        FileWriter writer = new FileWriter(new File(dir, "tfcpfix.properties"));
        writer.write("crash=true\nperformance=true\ngameplay=true\nassets=true\n");
        writer.close();
        System.setProperty(FixConfig.DISABLE_PROPERTY, "performance,gameplay");
        try {
            FixConfig.load(dir);
            Assert.assertTrue(FixConfig.isEnabled("crash"));
            Assert.assertFalse(FixConfig.isEnabled("performance"));
            Assert.assertFalse(FixConfig.isEnabled("gameplay"));
            Assert.assertTrue(FixConfig.isEnabled("assets"));
        } finally {
            System.clearProperty(FixConfig.DISABLE_PROPERTY);
        }
    }
}
