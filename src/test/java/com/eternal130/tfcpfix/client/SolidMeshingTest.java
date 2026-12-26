package com.eternal130.tfcpfix.client;

import org.junit.Assert;
import org.junit.Test;

public class SolidMeshingTest {
    @Test
    public void shouldSkipOnlyFullyHiddenStandardCubes() {
        Assert.assertTrue(SolidMeshing.shouldSkip(false, true, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(true, true, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, false, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, false, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, true, false, 0));
        for (int bit = 0; bit < 6; bit++) {
            Assert.assertFalse("visible face bit " + bit,
                    SolidMeshing.shouldSkip(false, true, true, true, 1 << bit));
        }
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, true, true, 63));
    }

    @Test
    public void nullAccessIsNotSkipped() {
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(null, null, 0, 0, 0, false));
    }
}
