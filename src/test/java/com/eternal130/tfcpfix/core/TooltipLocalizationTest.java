package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class TooltipLocalizationTest {
    @Test
    public void extractsStoneAndAlloyKeys() {
        Assert.assertEquals("Granite.name", TooltipLocalization.keyFor("\u00a78Granite"));
        Assert.assertEquals("Rock Salt.name", TooltipLocalization.keyFor("\u00a78Rock Salt"));
        Assert.assertEquals("Bismuth.name", TooltipLocalization.keyFor("\u00a78Bismuth \u00a7a25%"));
        Assert.assertEquals("Black Bronze.name",
                TooltipLocalization.keyFor("\u00a78Black Bronze \u00a7a25%"));
        Assert.assertEquals("Unknown.name", TooltipLocalization.keyFor("\u00a74Unknown"));
        Assert.assertEquals("(Silica).name", TooltipLocalization.keyFor("\u00a78(Silica)"));
    }

    @Test
    public void ignoresUnformattedOrEmptyLines() {
        Assert.assertNull(TooltipLocalization.keyFor("Granite"));
        Assert.assertNull(TooltipLocalization.keyFor("\u00a78"));
        Assert.assertNull(TooltipLocalization.keyFor(null));
    }
}
