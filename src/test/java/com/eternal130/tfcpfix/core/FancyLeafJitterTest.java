package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class FancyLeafJitterTest {
    @Test
    public void darkLightStaysInRange() {
        for (int x = -64; x <= 64; x += 7) {
            for (int y = -64; y <= 64; y += 11) {
                for (int z = -64; z <= 64; z += 13) {
                    int darkLight = FancyLeafJitter.darkLight(x, y, z);
                    Assert.assertTrue("darkLight " + darkLight + " at " + x + "," + y + "," + z,
                            darkLight >= -40 && darkLight <= 39);
                }
            }
        }
    }

    @Test
    public void darkLightIsDeterministic() {
        for (int i = 0; i < 50; i++) {
            int x = i * 31 - 700;
            int y = 70 - i * 17;
            int z = i * 13 + 3;
            Assert.assertEquals(FancyLeafJitter.darkLight(x, y, z), FancyLeafJitter.darkLight(x, y, z));
        }
    }

    @Test
    public void knownCoordinatesMatchTheFormula() {
        Assert.assertEquals(-40, FancyLeafJitter.darkLight(0, 0, 0));
        Assert.assertEquals(-27, FancyLeafJitter.darkLight(1, 0, 0));
        Assert.assertEquals(23, FancyLeafJitter.darkLight(0, 1, 0));
        Assert.assertEquals(31, FancyLeafJitter.darkLight(0, 0, 1));
        Assert.assertEquals(-2, FancyLeafJitter.darkLight(1, 2, 3));
        Assert.assertEquals(-37, FancyLeafJitter.darkLight(-5, 7, -13));
    }

    @Test
    public void channelsClampToByteRange() {
        Assert.assertEquals(0xFF000000, FancyLeafJitter.apply(0x000A0B0C, 0, 0, 0));
        Assert.assertEquals(0xFFFFFFFF, FancyLeafJitter.apply(0x00FFFFFF, 0, 0, 1));
        Assert.assertEquals(0xFF103254, FancyLeafJitter.apply(0x00123456, 1, 2, 3));
    }

    @Test
    public void resultAlwaysHasOpaqueAlpha() {
        Assert.assertEquals(0xFF, (FancyLeafJitter.apply(0x00123456, 1, 2, 3) >>> 24) & 255);
        Assert.assertEquals(0xFF, (FancyLeafJitter.apply(0x00000000, 0, 0, 0) >>> 24) & 255);
        Assert.assertEquals(0xFF, (FancyLeafJitter.apply(0xFFFFFFFF, -5, 7, -13) >>> 24) & 255);
    }
}
