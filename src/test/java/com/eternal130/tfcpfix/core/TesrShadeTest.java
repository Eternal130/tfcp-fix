package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class TesrShadeTest {
    private static final float DELTA = 1.0E-4F;
    private static final float UNIT_DELTA = 1.0E-5F;

    @Test
    public void faceShadeConstantsMatchRenderBlocks() {
        Assert.assertEquals(1.0F, TesrShade.SHADE_TOP, 0.0F);
        Assert.assertEquals(0.8F, TesrShade.SHADE_Z, 0.0F);
        Assert.assertEquals(0.6F, TesrShade.SHADE_X, 0.0F);
        Assert.assertEquals(0.5F, TesrShade.SHADE_BOTTOM, 0.0F);
    }

    @Test
    public void axisAlignedHorizontalsUseTheRenderBlocksShades() {
        Assert.assertEquals(0.6F, TesrShade.shadeForXZ(1.0F, 0.0F), DELTA);
        Assert.assertEquals(0.6F, TesrShade.shadeForXZ(-1.0F, 0.0F), DELTA);
        Assert.assertEquals(0.8F, TesrShade.shadeForXZ(0.0F, 1.0F), DELTA);
        Assert.assertEquals(0.8F, TesrShade.shadeForXZ(0.0F, -1.0F), DELTA);
    }

    @Test
    public void diagonalNormalsBlendBetweenXAndZ() {
        Assert.assertEquals(0.7F, TesrShade.shadeForXZ(1.0F, 1.0F), DELTA);
        Assert.assertEquals(0.7F, TesrShade.shadeForXZ(-1.0F, -1.0F), DELTA);
        Assert.assertEquals(0.7F, TesrShade.shadeForXZ(1.0F, -1.0F), DELTA);
        Assert.assertEquals(0.7F, TesrShade.shadeForXZ(-1.0F, 1.0F), DELTA);
    }

    @Test
    public void zeroVectorUsesTheTopShade() {
        Assert.assertEquals(TesrShade.SHADE_TOP, TesrShade.shadeForXZ(0.0F, 0.0F), 0.0F);
        Assert.assertEquals(TesrShade.SHADE_TOP, TesrShade.shadeForXZ(1.0E-5F, -1.0E-5F), 0.0F);
    }

    @Test
    public void everyNonZeroHorizontalStaysBetweenTheFaceShades() {
        for (int degrees = 0; degrees < 360; degrees++) {
            double radians = Math.toRadians(degrees);
            float shade = TesrShade.shadeForXZ((float) Math.cos(radians), (float) Math.sin(radians));
            Assert.assertTrue("shade out of range at " + degrees + " degrees: " + shade,
                    shade >= TesrShade.SHADE_X - DELTA && shade <= TesrShade.SHADE_Z + DELTA);
        }
        Assert.assertEquals(TesrShade.SHADE_X, TesrShade.shadeForXZ(5.0F, 0.0F), DELTA);
        Assert.assertEquals(TesrShade.SHADE_Z, TesrShade.shadeForXZ(0.0F, -5.0F), DELTA);
    }

    @Test
    public void axisAlignedHandleSegmentsPointOutwardAtUnitLength() {
        assertVector(1.0F, 0.0F, 0.0F,
                TesrShade.handleNormal(0.8D, 0.5D, 0.9D, 0.5D, 0.5D));
        assertVector(-1.0F, 0.0F, 0.0F,
                TesrShade.handleNormal(0.1D, 0.5D, 0.2D, 0.5D, 0.5D));
        assertVector(0.0F, 0.0F, 1.0F,
                TesrShade.handleNormal(0.5D, 0.8D, 0.5D, 0.9D, 0.5D));
        assertVector(0.0F, 0.0F, -1.0F,
                TesrShade.handleNormal(0.5D, 0.1D, 0.5D, 0.2D, 0.5D));
    }

    @Test
    public void diagonalHandleSegmentsAreNormalized() {
        float[] normal = TesrShade.handleNormal(0.8D, 0.8D, 0.9D, 0.9D, 0.5D);
        assertUnitLength(normal);
        Assert.assertEquals(Math.sqrt(0.5D), normal[0], UNIT_DELTA);
        Assert.assertEquals(Math.sqrt(0.5D), normal[2], UNIT_DELTA);

        float[] opposite = TesrShade.handleNormal(0.1D, 0.2D, 0.2D, 0.1D, 0.5D);
        assertUnitLength(opposite);
        Assert.assertTrue(opposite[0] < 0.0F);
        Assert.assertTrue(opposite[2] < 0.0F);
    }

    @Test
    public void centredHandleSegmentsReturnNoNormal() {
        assertVector(0.0F, 0.0F, 0.0F,
                TesrShade.handleNormal(0.5D, 0.5D, 0.5D, 0.5D, 0.5D));
        assertVector(0.0F, 0.0F, 0.0F,
                TesrShade.handleNormal(0.4D, 0.5D, 0.6D, 0.5D, 0.5D));
        assertVector(0.0F, 0.0F, 0.0F,
                TesrShade.handleNormal(0.5D, 0.4D, 0.5D, 0.6D, 0.5D));
    }

    private static void assertVector(float x, float y, float z, float[] actual) {
        Assert.assertEquals(3, actual.length);
        Assert.assertEquals(x, actual[0], UNIT_DELTA);
        Assert.assertEquals(y, actual[1], UNIT_DELTA);
        Assert.assertEquals(z, actual[2], UNIT_DELTA);
    }

    private static void assertUnitLength(float[] normal) {
        Assert.assertEquals(3, normal.length);
        Assert.assertEquals(0.0F, normal[1], 0.0F);
        double length = Math.sqrt(normal[0] * normal[0] + normal[2] * normal[2]);
        Assert.assertEquals(1.0D, length, UNIT_DELTA);
    }
}
