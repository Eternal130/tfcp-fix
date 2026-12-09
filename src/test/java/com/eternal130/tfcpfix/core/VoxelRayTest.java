package com.eternal130.tfcpfix.core;

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class VoxelRayTest {
    @Test
    public void exactClosedSlabHitsAreNeverRejected() {
        Random random = new Random(20261204L);
        int missed = 0;
        for (int r = 0; r < 20000; r++) {
            double ox = random.nextDouble() * 1.5 - 0.25;
            double oy = random.nextDouble() * 1.5 - 0.25;
            double oz = random.nextDouble() * 1.5 - 0.25;
            double dx = random.nextDouble() * 1.5 - 0.25 - ox;
            double dy = random.nextDouble() * 1.5 - 0.25 - oy;
            double dz = random.nextDouble() * 1.5 - 0.25 - oz;
            int kind = r % 4;
            if (kind == 1) {
                dx = 0;
            } else if (kind == 2) {
                ox = Math.round(ox * 8) * 0.125;
                oy = Math.round(oy * 8) * 0.125;
            } else if (kind == 3) {
                dy = 0;
                oz = Math.round(oz * 8) * 0.125;
            }
            for (int x = 0; x < 8; x++) {
                for (int z = 0; z < 8; z++) {
                    for (int y = 0; y < 8; y++) {
                        if (exactTouch(x, y, z, ox, oy, oz, dx, dy, dz)
                                && !VoxelRay.touches(x, y, z, ox, oy, oz, dx, dy, dz)) {
                            missed++;
                        }
                    }
                }
            }
        }
        Assert.assertEquals("exact closed-slab hits must always be admitted", 0, missed);
    }

    @Test
    public void straightRayThroughColumnTouchesItsEightVoxels() {
        Assert.assertEquals(8, touching(-2, 0.0625, 0.0625, 5, 0, 0));
    }

    @Test
    public void zeroLengthSegmentsTouchEveryVoxelTheyMeet() {
        Assert.assertEquals(8, touching(0.5, 0.5, 0.5, 0, 0, 0));
        Assert.assertEquals(4, touching(0.5, 0.5, 0.0625, 0, 0, 0));
        Assert.assertEquals(1, touching(0.45, 0.55, 0.65, 0, 0, 0));
        Assert.assertTrue(VoxelRay.touches(3, 4, 5, 0.45, 0.55, 0.65, 0, 0, 0));
    }

    @Test
    public void segmentAlongABoundaryTouchesBothSides() {
        for (int y = 0; y < 8; y++) {
            Assert.assertTrue(VoxelRay.touches(3, y, 2, 0.5, 0, 0.3, 0, 1, 0));
            Assert.assertTrue(VoxelRay.touches(4, y, 2, 0.5, 0, 0.3, 0, 1, 0));
        }
    }

    @Test
    public void segmentOutsideTheBlockTouchesNothing() {
        Assert.assertEquals(0, touching(2, 2, 2, 1, 1, 1));
    }

    @Test
    public void endpointOnABoundaryTouchesBothVoxels() {
        Assert.assertTrue(VoxelRay.touches(0, 0, 0, 0.2, 0.0625, 0.0625, -0.075, 0, 0));
        Assert.assertTrue(VoxelRay.touches(1, 0, 0, 0.2, 0.0625, 0.0625, -0.075, 0, 0));
    }

    private static int touching(double ox, double oy, double oz, double dx, double dy, double dz) {
        int count = 0;
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                for (int y = 0; y < 8; y++) {
                    if (VoxelRay.touches(x, y, z, ox, oy, oz, dx, dy, dz)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    /**
     * An exact closed-slab intersection with no tolerance: the predicate that
     * VoxelRay may widen but must never narrow.
     */
    private static boolean exactTouch(int x, int y, int z, double ox, double oy, double oz,
            double dx, double dy, double dz) {
        double[] mins = {x * 0.125, y * 0.125, z * 0.125};
        double[] origins = {ox, oy, oz};
        double[] deltas = {dx, dy, dz};
        double lo = 0;
        double hi = 1;
        for (int axis = 0; axis < 3; axis++) {
            if (deltas[axis] == 0) {
                if (origins[axis] < mins[axis] || origins[axis] > mins[axis] + 0.125) {
                    return false;
                }
            } else {
                double t1 = (mins[axis] - origins[axis]) / deltas[axis];
                double t2 = (mins[axis] + 0.125 - origins[axis]) / deltas[axis];
                lo = Math.max(lo, Math.min(t1, t2));
                hi = Math.min(hi, Math.max(t1, t2));
                if (lo > hi) {
                    return false;
                }
            }
        }
        return true;
    }
}
