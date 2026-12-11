package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class BranchTicksTest {
    @Test
    public void alwaysDuePreservesTheBranchPhase() {
        for (long ticks = 0; ticks <= 100; ticks++) {
            for (int z = -20; z <= 20; z++) {
                Assert.assertTrue("the branch gate must be removed for every tick",
                        BranchTicks.alwaysDue(ticks, z) % 10 == z % 10);
            }
        }
    }

    @Test
    public void leafSoundTickMatchesTheFloorModuloPhase() {
        for (long ticks = 0; ticks <= 100; ticks++) {
            for (int z = -20; z <= 20; z++) {
                Assert.assertEquals(ticks % 10 == Math.floorMod(z, 10),
                        BranchTicks.leafSoundTick(ticks, z) % 10 == z % 10);
            }
        }
    }
}
