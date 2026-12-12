package com.eternal130.tfcpfix.assets;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Pins the fixed TFC+ language overlay. The two
 * files must stay in the jar under the TFC+ asset domain so the 0.89.1
 * localization fixes apply without rebuilding TFC+.
 */
public class TfcLanguageOverlayTest {
    private static final Path LANG = Paths.get(
            "src/main/resources/assets/terrafirmacraftplus/lang");

    @Test
    public void overlayContainsLocalizationFix() throws Exception {
        String en = read("en_US.lang");
        String zh = read("zh_CN.lang");

        assertContains(en, "gui.Inventory.Inventory=Inventory");
        assertContains(en, "gui.beehive=Beehive");
        assertContains(en, "gui.pierceWound2=Major Stab Wound");
        assertContains(en, "item.Corn Germ.name=Corn Malt");
        assertContains(en, "item.BeerPottery.name=Beer Jug");

        assertContains(zh, "gui.Inventory.Inventory=\u7269\u54c1\u680f");
        assertContains(zh, "gui.beehive=\u8702\u7bb1");
        assertContains(zh, "gui.pierceWound2=\u4e25\u91cd\u523a\u4f24");
        assertContains(zh, "item.Corn Germ.name=\u7389\u7c73\u9ea6\u82bd");
        assertContains(zh, "item.BeerPottery.name=\u9676\u74f7\u58f6(\u5564\u9152)");

        // The pre-fix Chinese file called the pottery beer vessel a water
        // bottle; the localization commit changes it to a pottery jug.
        Assert.assertFalse("old Chinese pottery beer label is still present",
                zh.contains("item.BeerPottery.name=\u6c34\u58f6(\u5564\u9152)"));
    }

    private static String read(String name) throws Exception {
        Path path = LANG.resolve(name);
        Assert.assertTrue(path + " is missing", Files.exists(path));
        String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        Assert.assertTrue(path + " is empty", text.length() > 0);
        return text;
    }

    private static void assertContains(String text, String expected) {
        Assert.assertTrue("missing language entry: " + expected, text.contains(expected));
    }
}
