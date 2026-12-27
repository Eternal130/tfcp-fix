package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

/**
 * Pins which faces a road layer may skip. The renderer sets the mask only
 * around one layer's draw and the block reads it back for
 * {@code shouldSideBeRendered}; a wrong bit shows up as a hole in the road.
 */
public class RoadFaceCullingTest {
    private static int mask(double bottom, double top, boolean topLayer, double below,
            double north, double south, double west, double east) {
        return RoadFaceCulling.layerMask(bottom, top, topLayer, below, north, south, west, east);
    }

    @Test
    public void openLayerKeepsEveryFace() {
        Assert.assertEquals(0, mask(0, 0.9, true, 0, 0, 0, 0, 0));
    }

    @Test
    public void bottomLayerOnTheGroundKeepsTheBottomFace() {
        Assert.assertEquals(0, mask(0, 0.9, true, 0.9, 0, 0, 0, 0) & (1 << 0));
    }

    @Test
    public void raisedLayerSkipsTheBottomFace() {
        Assert.assertEquals(1 << 0, mask(0.1, 0.6, false, 0, 0, 0, 0, 0) & (1 << 0));
    }

    @Test
    public void fullOpaqueBlockBelowSkipsTheBottomFace() {
        Assert.assertEquals(1 << 0, mask(0, 0.9, true, 1.0, 0, 0, 0, 0) & (1 << 0));
    }

    @Test
    public void coveredLayerAboveSkipsTheTopFace() {
        Assert.assertEquals(1 << 1, mask(0.1, 0.6, false, 0, 0, 0, 0, 0) & (1 << 1));
    }

    @Test
    public void neighbourAtLayerTopSkipsTheSideFace() {
        Assert.assertEquals((1 << 2) | (1 << 3) | (1 << 4) | (1 << 5),
                mask(0.1, 0.6, true, 0, 0.6, 0.6, 0.6, 0.6)
                        & ((1 << 2) | (1 << 3) | (1 << 4) | (1 << 5)));
    }

    @Test
    public void neighbourBelowLayerTopKeepsTheSideFace() {
        Assert.assertEquals(0, mask(0, 0.6, true, 0, 0.59, 0.59, 0.59, 0.59));
    }

    @Test
    public void fullyCoveredLayerCanBeSkippedEntirely() {
        Assert.assertEquals(63, mask(0.1, 0.6, false, 1.0, 1.0, 1.0, 1.0, 1.0));
    }

    @Test
    public void allFacesKeepsEveryFaceOfACoveredLayer() {
        Assert.assertEquals("an all-faces request must not cull any road face",
                0, RoadFaceCulling.layerMask(0.1, 0.6, false, 1.0, 1.0, 1.0, 1.0, 1.0, true));
        Assert.assertEquals("the normal mode must still cull a covered layer",
                63, RoadFaceCulling.layerMask(0.1, 0.6, false, 1.0, 1.0, 1.0, 1.0, 1.0));
    }

    @Test
    public void faceMaskIsRestoredAfterTheLayerDraw() {
        int old = RoadFaceCulling.swap(1 << 2);
        try {
            Assert.assertTrue(RoadFaceCulling.isCulled(2));
            Assert.assertFalse(RoadFaceCulling.isCulled(0));
        } finally {
            RoadFaceCulling.swap(old);
        }
        Assert.assertFalse(RoadFaceCulling.isCulled(2));
    }
}
