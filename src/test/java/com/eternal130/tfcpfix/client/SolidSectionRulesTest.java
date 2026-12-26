package com.eternal130.tfcpfix.client;

import org.junit.Assert;
import org.junit.Test;

public class SolidSectionRulesTest {
    @Test
    public void allowRulesAcceptOnlyOpaqueStandardCubesAndTfcOres() {
        for (int mask = 0; mask < 128; mask++) {
            boolean normalRenderType = (mask & 1) != 0;
            boolean opaque = (mask & 2) != 0;
            boolean normalCube = (mask & 4) != 0;
            boolean lightZero = (mask & 8) != 0;
            boolean passZero = (mask & 16) != 0;
            boolean hasTileEntity = (mask & 32) != 0;
            boolean tfcOre = (mask & 64) != 0;
            boolean expected = opaque && normalCube && lightZero && passZero
                    && ((normalRenderType && !hasTileEntity) || tfcOre);
            Assert.assertEquals("mask=" + mask, expected,
                    SolidSectionRules.isAllowedSolidCube(normalRenderType, opaque, normalCube,
                            lightZero, passZero, hasTileEntity, tfcOre));
        }
        Assert.assertTrue(SolidSectionRules.isAllowedSolidCube(true, true, true, true, true, false, false));
        Assert.assertTrue(SolidSectionRules.isAllowedSolidCube(false, true, true, true, true, true, true));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, true, true, true, true, true, false));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(false, true, true, true, true, false, false));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, false, true, true, true, false, true));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, true, true, true, false, false, true));
    }
}
