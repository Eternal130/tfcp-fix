package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class WaterColorFallbackTest {
    @Test
    public void missingSurfaceWaterFallsBackToFreshWaterColor() {
        Assert.assertEquals(0x153045, WaterColorFallback.resolve(0));
        Assert.assertEquals(0x153045, WaterColorFallback.resolve(0x153045));
        Assert.assertEquals(0x354d35, WaterColorFallback.resolve(0x354d35));
        Assert.assertEquals(0xFFFFFF, WaterColorFallback.resolve(0xFFFFFF));
    }
}
