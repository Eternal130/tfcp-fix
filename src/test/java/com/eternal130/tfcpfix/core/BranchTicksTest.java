package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class BranchTicksTest {
    @Test
    public void alwaysDuePreservesTheBranchPhase() {
        for (int z = -20; z <= 20; z++) {
            Assert.assertEquals(z % 10, BranchTicks.alwaysDue(1234L, z) % 10);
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
