package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class StairShapeTest {
    @Test
    public void fullShapeHasEveryVoxel() {
        for (int x = 0; x < 8; x++)
            for (int y = 0; y < 8; y++)
                for (int z = 0; z < 8; z++)
                    Assert.assertTrue(StairShape.hasVoxel(0L, x, y, z));
    }

    @Test
    public void topNorthWestOctantCanBeRemoved() {
        Assert.assertFalse(StairShape.hasVoxel(4L, 0, 7, 0));
        Assert.assertTrue(StairShape.hasVoxel(4L, 4, 7, 0));
    }

    @Test
    public void bottomOctantUsesShiftedBits() {
        Assert.assertFalse(StairShape.hasVoxel(64L, 0, 0, 0));
        Assert.assertTrue(StairShape.hasVoxel(64L, 0, 4, 0));
    }
}
