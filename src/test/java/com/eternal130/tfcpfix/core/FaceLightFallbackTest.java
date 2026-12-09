package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class FaceLightFallbackTest {
    @Test
    public void unlitOnlyWhenEveryCornerIsZero() {
        Assert.assertTrue(FaceLightFallback.isUnlit(0, 0, 0, 0));
        Assert.assertFalse(FaceLightFallback.isUnlit(0xf00000, 0, 0, 0));
        Assert.assertFalse(FaceLightFallback.isUnlit(0, 0, 0, 0x10));
        Assert.assertFalse(FaceLightFallback.isUnlit(0x983055, 0x983055, 0x983055, 0x983055));
    }

    @Test
    public void shadeTableIsVanillas() {
        float[] expected = {0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F};
        for (int side = 0; side < 6; side++) {
            Assert.assertEquals("side " + side, expected[side], FaceLightFallback.shade(side), 0.0f);
        }
    }

    @Test
    public void colourIsTheMultiplierTimesTheFaceShade() {
        assertRgb(FaceLightFallback.colour(0xffffff, 3), 0.8F, 0.8F, 0.8F);
        assertRgb(FaceLightFallback.colour(0x8040c0, 0),
                0.5F * 128F / 255F, 0.5F * 64F / 255F, 0.5F * 192F / 255F);
        assertRgb(FaceLightFallback.colour(0xffffff, 1), 1.0F, 1.0F, 1.0F);
    }

    private static void assertRgb(float[] rgb, float red, float green, float blue) {
        Assert.assertNotNull(rgb);
        Assert.assertEquals(3, rgb.length);
        Assert.assertEquals("red", red, rgb[0], 1e-6F);
        Assert.assertEquals("green", green, rgb[1], 1e-6F);
        Assert.assertEquals("blue", blue, rgb[2], 1e-6F);
    }
}
