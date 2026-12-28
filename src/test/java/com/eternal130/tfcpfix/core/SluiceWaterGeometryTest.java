package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class SluiceWaterGeometryTest {
    private static final float EPSILON = 0.0001F;

    @Test
    public void metadataFlagsDecode() {
        Assert.assertTrue(SluiceWaterGeometry.isFlowing(4));
        Assert.assertFalse(SluiceWaterGeometry.isFlowing(3));
        Assert.assertTrue(SluiceWaterGeometry.isFlowing(15));
        Assert.assertTrue(SluiceWaterGeometry.isFoot(8));
        Assert.assertFalse(SluiceWaterGeometry.isFoot(7));
        Assert.assertEquals(0, SluiceWaterGeometry.direction(12));
        Assert.assertEquals(1, SluiceWaterGeometry.direction(5));
        Assert.assertEquals(2, SluiceWaterGeometry.direction(10));
        Assert.assertEquals(3, SluiceWaterGeometry.direction(7));
    }

    @Test
    public void headAndFootHeightRangesMeetAtHalfBlock() {
        Assert.assertEquals(0.03125F, SluiceWaterGeometry.CLEARANCE, 0.0F);
        Assert.assertEquals(1.03125F, SluiceWaterGeometry.highY(false), 0.0F);
        Assert.assertEquals(0.53125F, SluiceWaterGeometry.lowY(false), 0.0F);
        Assert.assertEquals(0.53125F, SluiceWaterGeometry.highY(true), 0.0F);
        Assert.assertEquals(0.03125F, SluiceWaterGeometry.lowY(true), 0.0F);
    }

    @Test
    public void quadRunsDownSlopeInEachDirection() {
        assertQuad(0, false, new float[] {
                0F, 0.53125F, 1F,
                1F, 0.53125F, 1F,
                1F, 1.03125F, 0F,
                0F, 1.03125F, 0F});
        assertQuad(1, false, new float[] {
                0F, 0.53125F, 0F,
                0F, 0.53125F, 1F,
                1F, 1.03125F, 1F,
                1F, 1.03125F, 0F});
        assertQuad(2, false, new float[] {
                1F, 0.53125F, 0F,
                0F, 0.53125F, 0F,
                0F, 1.03125F, 1F,
                1F, 1.03125F, 1F});
        assertQuad(3, false, new float[] {
                1F, 0.53125F, 1F,
                1F, 0.53125F, 0F,
                0F, 1.03125F, 0F,
                0F, 1.03125F, 1F});
    }

    @Test
    public void footBlockUsesLowerHalfHeights() {
        assertQuad(8, true, new float[] {
                0F, 0.03125F, 1F,
                1F, 0.03125F, 1F,
                1F, 0.53125F, 0F,
                0F, 0.53125F, 0F});
        assertQuad(11, true, new float[] {
                1F, 0.03125F, 1F,
                1F, 0.03125F, 0F,
                0F, 0.53125F, 0F,
                0F, 0.53125F, 1F});
    }

    @Test
    public void passRoutingSplitsWoodAndWater() {
        Assert.assertTrue(SluiceWaterGeometry.drawsWood(0));
        Assert.assertFalse(SluiceWaterGeometry.drawsWater(0));
        Assert.assertFalse(SluiceWaterGeometry.drawsWood(1));
        Assert.assertTrue(SluiceWaterGeometry.drawsWater(1));
        Assert.assertTrue(SluiceWaterGeometry.drawsWood(-1));
        Assert.assertTrue(SluiceWaterGeometry.drawsWater(-1));
        Assert.assertTrue(SluiceWaterGeometry.drawsWood(2));
        Assert.assertTrue(SluiceWaterGeometry.drawsWater(2));
    }

    @Test
    public void blendFallbackOnlyAppliesOutsideWorldPasses() {
        Assert.assertFalse(SluiceWaterGeometry.needsBlendFallback(0, false));
        Assert.assertFalse(SluiceWaterGeometry.needsBlendFallback(1, false));
        Assert.assertTrue(SluiceWaterGeometry.needsBlendFallback(-1, false));
        Assert.assertFalse(SluiceWaterGeometry.needsBlendFallback(-1, true));
        Assert.assertTrue(SluiceWaterGeometry.needsBlendFallback(2, false));
        Assert.assertFalse(SluiceWaterGeometry.needsBlendFallback(2, true));
    }

    private static void assertQuad(int meta, boolean foot, float[] expected) {
        float[] actual = new float[12];
        SluiceWaterGeometry.topCorners(meta, actual);
        for (int i = 0; i < expected.length; i++) {
            Assert.assertEquals("corner coordinate " + i, expected[i], actual[i], EPSILON);
        }

        float[] v0 = {actual[0], actual[1], actual[2]};
        float[] v1 = {actual[3], actual[4], actual[5]};
        float[] v2 = {actual[6], actual[7], actual[8]};
        float[] e1 = {v1[0] - v0[0], v1[1] - v0[1], v1[2] - v0[2]};
        float[] e2 = {v2[0] - v0[0], v2[1] - v0[1], v2[2] - v0[2]};
        float nx = e1[1] * e2[2] - e1[2] * e2[1];
        float ny = e1[2] * e2[0] - e1[0] * e2[2];
        float nz = e1[0] * e2[1] - e1[1] * e2[0];
        Assert.assertTrue("normal must face upward for meta " + meta, ny > 0F);

        int dir = SluiceWaterGeometry.direction(meta);
        float fx = dir == 1 ? -1F : dir == 3 ? 1F : 0F;
        float fz = dir == 0 ? 1F : dir == 2 ? -1F : 0F;
        Assert.assertTrue("normal must tilt downstream for meta " + meta, nx * fx + nz * fz > 0F);

        Assert.assertEquals(foot, SluiceWaterGeometry.isFoot(meta));
    }
}
